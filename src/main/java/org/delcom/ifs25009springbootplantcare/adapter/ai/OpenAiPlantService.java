package org.delcom.ifs25009springbootplantcare.adapter.ai;

import org.delcom.ifs25009springbootplantcare.domain.entity.*;
import org.delcom.ifs25009springbootplantcare.domain.exception.*;
import org.delcom.ifs25009springbootplantcare.domain.port.*;
import org.delcom.ifs25009springbootplantcare.domain.repository.*;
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
    private final HttpClient client;
    private final String endpoint;
    private final String key;
    private final String model;
    private final ObjectMapper mapper = new ObjectMapper();

    public OpenAiPlantService(HttpClient client, String endpoint, String key, String model) {
        this.client = client;
        this.endpoint = endpoint;
        this.key = key;
        this.model = model;
    }

    public List<AiRecommendationItem> diagnose(String symptoms) {
        try {
            String body = mapper.writeValueAsString(Map.of("model", model, "messages", List.of(
                    Map.of("role", "system", "content", PROMPT), Map.of("role", "user", "content", symptoms))));
            HttpRequest request = HttpRequest.newBuilder(URI.create(endpoint)).timeout(Duration.ofSeconds(60))
                    .header("Authorization", "Bearer " + key).header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body)).build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                return fallback(symptoms, response.statusCode());
            }
            String content = text(mapper.readTree(response.body()).path("choices").path(0).path("message"), "content");
            return parse(content.replaceAll("```(json)?", "").strip());
        } catch (IOException | JacksonException | IllegalArgumentException | DomainException e) {
            return fallback(symptoms, null);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return fallback(symptoms, null);
        }
    }

    private List<AiRecommendationItem> fallback(String symptoms, Integer statusCode) {
        String lower = symptoms == null ? "" : symptoms.toLowerCase(Locale.ROOT);
        AiRecommendationItem.Severity severity;
        String diseaseName;
        String treatment;
        if (lower.contains("busuk") || lower.contains("layu") || lower.contains("rontok")
                || lower.contains("kering total") || lower.contains("critical")) {
            severity = AiRecommendationItem.Severity.CRITICAL;
            diseaseName = "Perkiraan kerusakan berat";
            treatment = "Pisahkan tanaman, buang bagian rusak, periksa akar dan kelembapan tanah, lalu konsultasikan pada ahli tanaman.";
        } else if (lower.contains("cokelat") || lower.contains("hitam") || lower.contains("jamur")
                || lower.contains("bercak") || lower.contains("lubang")) {
            severity = AiRecommendationItem.Severity.MODERATE;
            diseaseName = "Perkiraan bercak atau infeksi daun";
            treatment = "Pangkas daun terdampak, hindari penyiraman di atas daun, tingkatkan sirkulasi udara, dan pantau perkembangan.";
        } else {
            severity = AiRecommendationItem.Severity.LOW;
            diseaseName = "Perkiraan gangguan ringan";
            treatment = "Periksa pencahayaan, kelembapan tanah, hama, dan nutrisi tanaman; pangkas bagian daun yang sangat rusak.";
        }
        String note = statusCode == null
                ? "Hasil fallback lokal digunakan karena respons AI tidak tersedia."
                : "Hasil fallback lokal digunakan karena layanan AI tidak tersedia (HTTP " + statusCode + ").";
        return List.of(new AiRecommendationItem(diseaseName, severity, symptoms,
                note + " " + treatment, 3));
    }

    private List<AiRecommendationItem> parse(String json) {
        JsonNode root = mapper.readTree(json);
        List<JsonNode> nodes = new ArrayList<>();
        if (root.isArray()) {
            root.forEach(nodes::add);
        } else {
            nodes.add(root);
        }
        if (nodes.isEmpty()) {
            throw new DomainException("AI tidak memberikan hasil");
        }
        return nodes.stream().map(n -> {
            JsonNode days = n.path("suggestedWateringDays");
            if (!days.isInt() || days.intValue() <= 0) {
                throw new DomainException("Field suggestedWateringDays tidak valid");
            }
            return new AiRecommendationItem(text(n, "diseaseName"),
                    AiRecommendationItem.Severity.valueOf(text(n, "severity")), text(n, "symptoms"),
                    text(n, "treatmentRecommendation"), days.intValue());
        }).toList();
    }

    private String text(JsonNode node, String field) {
        JsonNode value = node.path(field);
        if (!value.isString() || value.stringValue().isBlank()) {
            throw new DomainException("Field " + field + " tidak valid");
        }
        return value.stringValue();
    }
}
