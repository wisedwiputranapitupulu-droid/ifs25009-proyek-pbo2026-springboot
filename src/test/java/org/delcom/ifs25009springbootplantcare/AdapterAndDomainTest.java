package org.delcom.ifs25009springbootplantcare;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.net.http.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;

import org.delcom.ifs25009springbootplantcare.adapter.ai.InMemoryPlantAiService;
import org.delcom.ifs25009springbootplantcare.adapter.ai.OpenAiPlantService;
import org.delcom.ifs25009springbootplantcare.adapter.repository.*;
import org.delcom.ifs25009springbootplantcare.domain.entity.*;
import org.delcom.ifs25009springbootplantcare.domain.exception.*;
import org.junit.jupiter.api.Test;

class AdapterAndDomainTest {
    @SuppressWarnings("unchecked")
    @Test void openAiEndpointResolvedAndErrorDetailShown() throws Exception {
        HttpClient client = mock(HttpClient.class);
        HttpResponse<String> response = mock(HttpResponse.class);
        when(response.statusCode()).thenReturn(400);
        when(response.body()).thenReturn("x".repeat(500));
        when(client.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(response);
        var captor = org.mockito.ArgumentCaptor.forClass(HttpRequest.class);

        OpenAiPlantService base = new OpenAiPlantService(client, " http://h/api/v1/ ", " key ", " model ");
        DomainException ex = assertThrows(DomainException.class, () -> base.diagnose("x"));
        assertTrue(ex.getMessage().contains("HTTP 400 - xxx"));
        OpenAiPlantService full = new OpenAiPlantService(client, "http://h/api/v1/chat/completions", "key", "model");
        when(response.body()).thenReturn(null);
        assertThrows(DomainException.class, () -> full.diagnose("x"));
        verify(client, times(2)).send(captor.capture(), any(HttpResponse.BodyHandler.class));
        assertEquals("http://h/api/v1/chat/completions", captor.getAllValues().get(0).uri().toString());
        assertEquals("http://h/api/v1/chat/completions", captor.getAllValues().get(1).uri().toString());
    }

    @SuppressWarnings("unchecked")
    @Test void openAiRetriesServerErrorThenSucceeds() throws Exception {
        HttpClient client = mock(HttpClient.class);
        HttpResponse<String> fail = mock(HttpResponse.class);
        HttpResponse<String> ok = mock(HttpResponse.class);
        when(fail.statusCode()).thenReturn(500);
        when(ok.statusCode()).thenReturn(200);
        when(ok.body()).thenReturn("{\"choices\":[{\"message\":{\"content\":\"[{\\\"diseaseName\\\":\\\"Jamur\\\",\\\"severity\\\":\\\"LOW\\\",\\\"symptoms\\\":\\\"S\\\",\\\"treatmentRecommendation\\\":\\\"T\\\",\\\"suggestedWateringDays\\\":4}]\"}}]}");
        when(client.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(fail, ok);
        OpenAiPlantService service = new OpenAiPlantService(client, "http://h/v1", "k", "m", 0);
        assertEquals("Jamur", service.diagnose("x").getFirst().diseaseName());
        verify(client, times(2)).send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class));
    }

    @Test void ruleBasedAndResilientServices() {
        var rule = new org.delcom.ifs25009springbootplantcare.adapter.ai.RuleBasedPlantAiService();
        assertTrue(rule.diagnose("ada bercak cokelat").getFirst().diseaseName().contains("Jamur"));
        assertTrue(rule.diagnose("batang BUSUK").getFirst().diseaseName().contains("Busuk"));
        assertTrue(rule.diagnose("ujung daun kuning dan layu").getFirst().diseaseName().contains("Stres"));
        assertTrue(rule.diagnose("lain-lain").getFirst().diseaseName().contains("Umum"));
        var failing = (org.delcom.ifs25009springbootplantcare.domain.port.IPlantAiService) s -> { throw new DomainException("down"); };
        var resilient = new org.delcom.ifs25009springbootplantcare.adapter.ai.ResilientPlantAiService(failing, rule);
        assertEquals("Stres Air / Kekurangan Nutrisi", resilient.diagnose("layu").getFirst().diseaseName());
        var healthy = new org.delcom.ifs25009springbootplantcare.adapter.ai.ResilientPlantAiService(
                new InMemoryPlantAiService(), rule);
        assertEquals("Bercak Daun", healthy.diagnose("layu").getFirst().diseaseName());
    }
}