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
    @Test void inMemoryRepositoriesAndEntities() {
        var users = new InMemoryUserRepository();
        var u = users.save(new User(null, "u", "h", "User", User.Role.USER, null));
        assertEquals(u, users.findById(u.id()).orElseThrow());
        assertTrue(users.findByUsername("u").isPresent());
        assertFalse(users.findByUsername("x").isPresent());
        users.save(new User(u.id(), "u", "h", "Baru", User.Role.ADMIN, null));
        users.deleteById(u.id());
        assertTrue(users.findAll().isEmpty());

        var plants = new InMemoryPlantRepository();
        var p = plants.save(new Plant(null, 1, "P", "S", Plant.Placement.INDOOR, 2,
                LocalDate.now(), null, Plant.HealthStatus.HEALTHY, null, LocalDateTime.now()));
        assertEquals(1, plants.findByUserId(1).size());
        plants.deleteById(p.id());

        var logs = new InMemoryCareLogRepository();
        var log = logs.save(new CareLog(null, 1, 1, CareLog.Type.PEST_CONTROL, "", null, LocalDateTime.now()));
        assertEquals(1, logs.findByPlantId(1).size());
        logs.deleteByPlantId(1);
        assertTrue(logs.findAll().isEmpty());

        var diagnoses = new InMemoryLeafDiagnosisRepository();
        var d = diagnoses.save(new LeafDiagnosis(null, 1, 1, "", "D",
                AiRecommendationItem.Severity.HEALTHY, "s", "t", LocalDateTime.now()));
        assertEquals(1, diagnoses.findByPlantId(1).size());
        diagnoses.deleteByPlantId(1);
        assertTrue(diagnoses.findAll().isEmpty());
    }

    @Test void inMemoryAiAndExceptions() {
        assertFalse(new InMemoryPlantAiService().diagnose("gejala").isEmpty());
        assertEquals("pesan", new DomainException("pesan").getMessage());
        assertEquals("pesan", new EntityNotFoundException("pesan").getMessage());
        assertEquals("pesan", new ValidationException("pesan").getMessage());
    }

    @Test void dotEnvLoadAndIgnoreMissing() throws Exception {
        Path file = Files.createTempFile("plantcare", ".env");
        Files.writeString(file, "# comment\nTEST_COPILOT_ALPHA=\"value\"\nPATH=ignored\nBADLINE\nSINGLE='single'\nSHORT=\nMISMATCH=\"value'\nMISMATCH2='value\"\n");
        DotEnv.load(file);
        assertEquals("value", System.getProperty("TEST_COPILOT_ALPHA"));
        assertEquals("single", System.getProperty("SINGLE"));
        assertNull(System.getProperty("PATH"));
        System.setProperty("TEST_PROPERTY_ALREADY_SET", "original");
        Path existing = Files.createTempFile("plantcare-existing", ".env");
        Files.writeString(existing, "TEST_PROPERTY_ALREADY_SET=new");
        DotEnv.load(existing);
        assertEquals("original", System.getProperty("TEST_PROPERTY_ALREADY_SET"));
        Files.deleteIfExists(existing);
        System.clearProperty("TEST_PROPERTY_ALREADY_SET");
        Path invalid = Files.createTempFile("plantcare-invalid", ".env");
        Files.write(invalid, new byte[]{(byte)0xff});
        assertThrows(java.io.UncheckedIOException.class, () -> DotEnv.load(invalid));
        Files.deleteIfExists(invalid);
        System.clearProperty("TEST_COPILOT_ALPHA");
        System.clearProperty("SINGLE");
        DotEnv.load(Path.of("missing-" + System.nanoTime()));
        Files.deleteIfExists(file);
    }

    @SuppressWarnings("unchecked")
    @Test void openAiValidAndErrorResponses() throws Exception {
        HttpClient client = mock(HttpClient.class);
        HttpResponse<String> response = mock(HttpResponse.class);
        when(response.statusCode()).thenReturn(200);
        when(response.body()).thenReturn("{\"choices\":[{\"message\":{\"content\":\"[{\\\"diseaseName\\\":\\\"Jamur\\\",\\\"severity\\\":\\\"LOW\\\",\\\"symptoms\\\":\\\"Bintik\\\",\\\"treatmentRecommendation\\\":\\\"Obat\\\",\\\"suggestedWateringDays\\\":4}]\"}}]}");
        when(client.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(response);
        OpenAiPlantService service = new OpenAiPlantService(client, "http://localhost/test", "key", "model");
        assertEquals("Jamur", service.diagnose("bintik").getFirst().diseaseName());

        when(response.statusCode()).thenReturn(500);
        assertThrows(DomainException.class, () -> service.diagnose("x"));
        when(response.statusCode()).thenReturn(200);
        when(response.body()).thenReturn("{bad");
        assertThrows(DomainException.class, () -> service.diagnose("x"));
        when(response.body()).thenReturn("{\"choices\":[{\"message\":{\"content\":\"[]\"}}]}");
        assertThrows(DomainException.class, () -> service.diagnose("x"));
        when(response.body()).thenReturn("{\"choices\":[{\"message\":{\"content\":\"[{\\\"diseaseName\\\":\\\"X\\\",\\\"severity\\\":\\\"LOW\\\",\\\"symptoms\\\":\\\"S\\\",\\\"treatmentRecommendation\\\":\\\"T\\\",\\\"suggestedWateringDays\\\":0}]\"}}]}");
        assertThrows(DomainException.class, () -> service.diagnose("x"));
        when(response.body()).thenReturn("{\"choices\":[{\"message\":{\"content\":\"```json\\n{\\\"diseaseName\\\":\\\"X\\\",\\\"severity\\\":\\\"LOW\\\",\\\"symptoms\\\":\\\"S\\\",\\\"treatmentRecommendation\\\":\\\"T\\\",\\\"suggestedWateringDays\\\":2}\\n```\"}}]}");
        assertEquals("X", service.diagnose("object").getFirst().diseaseName());
        when(response.body()).thenReturn("{\"choices\":[{\"message\":{\"content\":\"[{\\\"diseaseName\\\":\\\"\\\",\\\"severity\\\":\\\"LOW\\\",\\\"symptoms\\\":\\\"S\\\",\\\"treatmentRecommendation\\\":\\\"T\\\",\\\"suggestedWateringDays\\\":2}]\"}}]}");
        assertThrows(DomainException.class, () -> service.diagnose("blank field"));
        when(response.body()).thenReturn("{\"choices\":[{\"message\":{\"content\":\"[{\\\"diseaseName\\\":\\\"X\\\",\\\"severity\\\":\\\"UNKNOWN\\\",\\\"symptoms\\\":\\\"S\\\",\\\"treatmentRecommendation\\\":\\\"T\\\",\\\"suggestedWateringDays\\\":2}]\"}}]}");
        assertThrows(DomainException.class, () -> service.diagnose("bad enum"));
        when(response.body()).thenReturn("{\"choices\":[{\"message\":{\"content\":\"[{\\\"diseaseName\\\":\\\"X\\\",\\\"severity\\\":\\\"LOW\\\",\\\"symptoms\\\":\\\"\\\",\\\"treatmentRecommendation\\\":\\\"T\\\",\\\"suggestedWateringDays\\\":2}]\"}}]}");
        assertThrows(DomainException.class, () -> service.diagnose("blank symptoms"));
        when(response.body()).thenReturn("{\"choices\":[{\"message\":{\"content\":\"[{\\\"diseaseName\\\":\\\"X\\\",\\\"severity\\\":\\\"LOW\\\",\\\"symptoms\\\":\\\"S\\\",\\\"treatmentRecommendation\\\":42,\\\"suggestedWateringDays\\\":2}]\"}}]}");
        assertThrows(DomainException.class, () -> service.diagnose("numeric treatment"));
        when(response.body()).thenReturn("{\"choices\":[{\"message\":{\"content\":\"[{\\\"diseaseName\\\":\\\"X\\\",\\\"severity\\\":\\\"LOW\\\",\\\"symptoms\\\":\\\"S\\\",\\\"treatmentRecommendation\\\":\\\"T\\\",\\\"suggestedWateringDays\\\":\\\"4\\\"}]\"}}]}");
        assertThrows(DomainException.class, () -> service.diagnose("string days"));
    }

    @SuppressWarnings("unchecked")
    @Test void openAiInterruptedRequest() throws Exception {
        HttpClient client = mock(HttpClient.class);
        when(client.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new InterruptedException("stop"));
        OpenAiPlantService service = new OpenAiPlantService(client, "http://localhost/test", "key", "model");
        assertThrows(DomainException.class, () -> service.diagnose("x"));
        Thread.interrupted();
    }

    @Test void openAiRejectsInvalidEndpoint() {
        OpenAiPlantService service = new OpenAiPlantService(HttpClient.newHttpClient(), "://bad", "key", "model");
        assertThrows(DomainException.class, () -> service.diagnose("x"));
    }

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
