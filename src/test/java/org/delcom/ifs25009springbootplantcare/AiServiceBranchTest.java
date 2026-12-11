package org.delcom.ifs25009springbootplantcare;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.delcom.ifs25009springbootplantcare.adapter.ai.OpenAiPlantService;
import org.delcom.ifs25009springbootplantcare.adapter.ai.RuleBasedPlantAiService;
import org.delcom.ifs25009springbootplantcare.domain.exception.DomainException;
import org.junit.jupiter.api.Test;

/** Melengkapi cabang OpenAiPlantService dan RuleBasedPlantAiService yang belum tercover. */
class AiServiceBranchTest {

    private static final String VALID_ITEM =
            "{\"diseaseName\":\"Karat\",\"severity\":\"HIGH\",\"symptoms\":\"S\","
                    + "\"treatmentRecommendation\":\"T\",\"suggestedWateringDays\":3}";

    @SuppressWarnings("unchecked")
    private static HttpResponse<String> response(int status, String body) {
        HttpResponse<String> response = mock(HttpResponse.class);
        when(response.statusCode()).thenReturn(status);
        when(response.body()).thenReturn(body);
        return response;
    }

    private static String completion(String content) {
        String escaped = content.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
        return "{\"choices\":[{\"message\":{\"content\":\"" + escaped + "\"}}]}";
    }

    @SuppressWarnings("unchecked")
    private static HttpClient clientReturning(HttpResponse<String> response) throws Exception {
        HttpClient client = mock(HttpClient.class);
        when(client.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(response);
        return client;
    }

    private static OpenAiPlantService service(HttpClient client) {
        return new OpenAiPlantService(client, "http://h/v1", "k", "m", 0);
    }

    @SuppressWarnings("unchecked")
    @Test void retriesTooManyRequestsThenSucceeds() throws Exception {
        HttpResponse<String> limited = response(429, "limit");
        HttpResponse<String> ok = response(200, completion("[" + VALID_ITEM + "]"));
        HttpClient client = mock(HttpClient.class);
        when(client.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(limited, ok);
        assertEquals("Karat", service(client).diagnose("x").getFirst().diseaseName());
        verify(client, times(2)).send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class));
    }

    @SuppressWarnings("unchecked")
    @Test void givesUpAfterMaxAttemptsOnServerError() throws Exception {
        HttpClient client = clientReturning(response(500, "err"));
        DomainException ex = assertThrows(DomainException.class, () -> service(client).diagnose("x"));
        assertTrue(ex.getMessage().contains("HTTP 500"));
        verify(client, times(3)).send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class));
    }

    @Test void singleObjectInsideMarkdownFenceIsAccepted() throws Exception {
        HttpClient client = clientReturning(response(200, completion("```json\n" + VALID_ITEM + "\n```")));
        var items = service(client).diagnose("x");
        assertEquals(1, items.size());
        assertEquals("Karat", items.getFirst().diseaseName());
    }

    @Test void invalidItemsAreSkippedAndValidOnesKept() throws Exception {
        String invalidDays = "{\"diseaseName\":\"A\",\"severity\":\"LOW\",\"symptoms\":\"S\","
                + "\"treatmentRecommendation\":\"T\",\"suggestedWateringDays\":0}";
        HttpClient client = clientReturning(response(200, completion("[" + invalidDays + "," + VALID_ITEM + "]")));
        var items = service(client).diagnose("x");
        assertEquals(1, items.size());
        assertEquals("Karat", items.getFirst().diseaseName());
    }

    @Test void responseWithoutAnyValidItemIsRejected() throws Exception {
        String missingDays = "{\"diseaseName\":\"A\",\"severity\":\"LOW\",\"symptoms\":\"S\","
                + "\"treatmentRecommendation\":\"T\"}";
        String badSeverity = "{\"diseaseName\":\"A\",\"severity\":\"BAD\",\"symptoms\":\"S\","
                + "\"treatmentRecommendation\":\"T\",\"suggestedWateringDays\":2}";
        String blankSymptoms = "{\"diseaseName\":\"A\",\"severity\":\"LOW\",\"symptoms\":\" \","
                + "\"treatmentRecommendation\":\"T\",\"suggestedWateringDays\":2}";
        String missingName = "{\"severity\":\"LOW\",\"symptoms\":\"S\","
                + "\"treatmentRecommendation\":\"T\",\"suggestedWateringDays\":2}";
        String content = "[" + missingDays + "," + badSeverity + "," + blankSymptoms + "," + missingName + "]";
        HttpClient client = clientReturning(response(200, completion(content)));
        DomainException ex = assertThrows(DomainException.class, () -> service(client).diagnose("x"));
        assertTrue(ex.getMessage().contains("tidak memberikan hasil"));
    }

    @Test void responseWithoutContentIsRejected() throws Exception {
        HttpClient client = clientReturning(response(200, "{\"choices\":[]}"));
        assertThrows(DomainException.class, () -> service(client).diagnose("x"));
    }

    @Test void malformedJsonContentIsRejected() throws Exception {
        HttpClient client = clientReturning(response(200, completion("bukan json")));
        DomainException ex = assertThrows(DomainException.class, () -> service(client).diagnose("x"));
        assertTrue(ex.getMessage().contains("tidak valid"));
    }

    @SuppressWarnings("unchecked")
    @Test void networkErrorIsWrappedAsDomainException() throws Exception {
        HttpClient client = mock(HttpClient.class);
        when(client.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new IOException("boom"));
        assertThrows(DomainException.class, () -> service(client).diagnose("x"));
    }

    @SuppressWarnings("unchecked")
    @Test void interruptedRequestRestoresInterruptFlag() throws Exception {
        HttpClient client = mock(HttpClient.class);
        when(client.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new InterruptedException("stop"));
        DomainException ex = assertThrows(DomainException.class, () -> service(client).diagnose("x"));
        assertTrue(ex.getMessage().contains("terputus"));
        assertTrue(Thread.interrupted());
    }

    @Test void ruleBasedRecognisesEveryKeyword() {
        var rule = new RuleBasedPlantAiService();
        for (String word : new String[] {"bercak", "jamur", "bintik"}) {
            assertEquals("Bercak Daun (Jamur)", rule.diagnose("ada " + word).getFirst().diseaseName());
        }
        for (String word : new String[] {"busuk", "lembek", "hitam"}) {
            assertEquals("Busuk Akar/Batang", rule.diagnose("ada " + word).getFirst().diseaseName());
        }
        for (String word : new String[] {"kering", "layu", "kuning"}) {
            assertEquals("Stres Air / Kekurangan Nutrisi", rule.diagnose("ada " + word).getFirst().diseaseName());
        }
        assertEquals("Gejala Umum Daun", rule.diagnose("normal").getFirst().diseaseName());
    }
}
