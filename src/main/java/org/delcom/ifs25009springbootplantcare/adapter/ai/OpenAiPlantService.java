package org.delcom.ifs25009springbootplantcare.adapter.ai;

import org.delcom.ifs25009springbootplantcare.domain.entity.*;
import org.delcom.ifs25009springbootplantcare.domain.exception.*;
import org.delcom.ifs25009springbootplantcare.domain.port.*;
import java.util.*;
import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.*;

public class OpenAiPlantService implements IPlantAiService {
    private static final String PROMPT = "Anda ahli penyakit tanaman. Balas HANYA JSON array tanpa markdown: "
            + "[{\"diseaseName\":string,\"severity\":\"HEALTHY|LOW|MODERATE|HIGH|CRITICAL\",\"symptoms\":string,"
            + "\"treatmentRecommendation\":string,\"suggestedWateringDays\":int}]";
    private static final int MAX_ATTEMPTS = 3;
    private final HttpClient client;
    private final String endpoint;
    private final String key;
    private final String model;
    private final long retryDelayMs;
    private final ObjectMapper mapper = new ObjectMapper();

    public OpenAiPlantService(HttpClient client, String endpoint, String key, String model) {
        this(client, endpoint, key, model, 800);
    }

    public OpenAiPlantService(HttpClient client, String endpoint, String key, String model, long retryDelayMs) {
        this.retryDelayMs = retryDelayMs;
        this.client = client;
        this.endpoint = resolveEndpoint(endpoint);
        this.key = key == null ? "" : key.strip();
        this.model = model == null ? "" : model.strip();
    }

    /** Menerima base URL (mis. .../api/v1) maupun URL lengkap; selalu mengarah ke /chat/completions. */
    static String resolveEndpoint(String raw) {
        String url = raw.strip();
        while (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }
        return url.endsWith("/chat/completions") ? url : url + "/chat/completions";
    }

    private static boolean retryable(int status) {
        return status == 429 || status >= 500;
    }

    private static String detail(String body) {
        return body == null ? "" : " - " + body.substring(0, Math.min(300, body.length()));
    }

    public List<AiRecommendationItem> diagnose(String symptoms) {
        if (key.isBlank()) {
            throw new DomainException("Kunci layanan AI belum dikonfigurasi");
        }
        if (model.isBlank()) {
            throw new DomainException("Model layanan AI belum dikonfigurasi");
        }
        try {
            String body = mapper.writeValueAsString(Map.of("model", model, "messages", List.of(
                    Map.of("role", "system", "content", PROMPT), Map.of("role", "user", "content", symptoms))));
            HttpRequest request = HttpRequest.newBuilder(URI.create(endpoint)).timeout(Duration.ofSeconds(60))
                    .header("Authorization", "Bearer " + key).header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body)).build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            for (int attempt = 1; attempt < MAX_ATTEMPTS && retryable(response.statusCode()); attempt++) {
                Thread.sleep(retryDelayMs * attempt);
                response = client.send(request, HttpResponse.BodyHandlers.ofString());
            }
            if (response.statusCode() != 200) {
                throw new DomainException("Layanan AI gagal: HTTP " + response.statusCode() + detail(response.body()));
            }
            String content = text(mapper.readTree(response.body()).path("choices").path(0).path("message"), "content");
            return parse(content.replaceAll("```(json)?", "").strip());
        } catch (IOException | JacksonException | IllegalArgumentException e) {
            throw new DomainException("Respons AI tidak valid atau layanan gagal");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new DomainException("Permintaan AI terputus");
        }
    }

    private List<AiRecommendationItem> parse(String json) {
        JsonNode root = mapper.readTree(json);
        List<JsonNode> nodes = new ArrayList<>();
        if (root.isArray()) {
            root.forEach(nodes::add);
        } else {
            nodes.add(root);
        }
        List<AiRecommendationItem> items = nodes.stream().map(this::item).flatMap(Optional::stream).toList();
        if (items.isEmpty()) {
            throw new DomainException("AI tidak memberikan hasil yang valid");
        }
        return items;
    }

    private Optional<AiRecommendationItem> item(JsonNode n) {
        JsonNode days = n.path("suggestedWateringDays");
        if (!days.isInt() || days.intValue() <= 0) {
            return Optional.empty();
        }
        try {
            return Optional.of(new AiRecommendationItem(text(n, "diseaseName"),
                    AiRecommendationItem.Severity.valueOf(text(n, "severity")), text(n, "symptoms"),
                    text(n, "treatmentRecommendation"), days.intValue()));
        } catch (DomainException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    private String text(JsonNode node, String field) {
        JsonNode value = node.path(field);
        if (!value.isString() || value.stringValue().isBlank()) {
            throw new DomainException("Field " + field + " tidak valid");
        }
        return value.stringValue();
    }
}