package org.delcom.ifs25009springbootplantcare;

import static org.junit.jupiter.api.Assertions.*;

import java.net.http.HttpClient;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.delcom.ifs25009springbootplantcare.adapter.ai.InMemoryPlantAiService;
import org.delcom.ifs25009springbootplantcare.adapter.ai.OpenAiPlantService;
import org.delcom.ifs25009springbootplantcare.adapter.repository.*;
import org.delcom.ifs25009springbootplantcare.domain.entity.*;
import org.delcom.ifs25009springbootplantcare.domain.exception.*;
import org.junit.jupiter.api.Test;

/** Mengembalikan test lama (repository in-memory, entity, exception, DotEnv) yang hilang dari AdapterAndDomainTest. */
class AdapterAndDomainExtraTest {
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

    @Test void openAiRejectsInvalidEndpoint() {
        OpenAiPlantService service = new OpenAiPlantService(HttpClient.newHttpClient(), "://bad", "key", "model");
        assertThrows(DomainException.class, () -> service.diagnose("x"));
    }
}
