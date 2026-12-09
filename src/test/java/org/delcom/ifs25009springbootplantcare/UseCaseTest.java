package org.delcom.ifs25009springbootplantcare;

import static org.junit.jupiter.api.Assertions.*;

import java.time.*;
import java.util.List;

import org.delcom.ifs25009springbootplantcare.adapter.repository.*;
import org.delcom.ifs25009springbootplantcare.adapter.security.BCryptPasswordHasher;
import org.delcom.ifs25009springbootplantcare.domain.entity.*;
import org.delcom.ifs25009springbootplantcare.domain.exception.*;
import org.delcom.ifs25009springbootplantcare.usecase.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UseCaseTest {
    private InMemoryUserRepository users;
    private InMemoryPlantRepository plants;
    private InMemoryCareLogRepository logs;
    private InMemoryLeafDiagnosisRepository diagnoses;
    private BCryptPasswordHasher hasher;
    private Clock clock;
    private AuthUseCase auth;
    private PlantUseCase plantUseCase;
    private UserUseCase userUseCase;
    private CareLogUseCase careUseCase;
    private PlantAiUseCase aiUseCase;

    @BeforeEach
    void setUp() {
        users = new InMemoryUserRepository();
        plants = new InMemoryPlantRepository();
        logs = new InMemoryCareLogRepository();
        diagnoses = new InMemoryLeafDiagnosisRepository();
        hasher = new BCryptPasswordHasher();
        clock = Clock.fixed(Instant.parse("2026-01-10T12:00:00Z"), ZoneOffset.UTC);
        auth = new AuthUseCase(users, hasher);
        plantUseCase = new PlantUseCase(plants, logs, diagnoses, clock);
        userUseCase = new UserUseCase(users, hasher);
        careUseCase = new CareLogUseCase(logs, plantUseCase, clock);
        aiUseCase = new PlantAiUseCase(new org.delcom.ifs25009springbootplantcare.adapter.ai.InMemoryPlantAiService(),
                diagnoses, plantUseCase, clock);
    }

    @Test void authRegistrationLoginAndValidation() {
        User user = auth.register("budi", "password123", "Budi");
        assertTrue(hasher.matches("password123", user.passwordHash()));
        assertEquals(user.id(), auth.login("budi", "password123").id());
        assertThrows(ValidationException.class, () -> auth.register("budi", "password123", "Budi"));
        assertThrows(ValidationException.class, () -> auth.register("", "12345678", ""));
        assertThrows(ValidationException.class, () -> auth.register("new", "123", "New"));
        assertThrows(ValidationException.class, () -> auth.login("budi", "salah"));
        assertThrows(ValidationException.class, () -> auth.login("missing", "password123"));
        assertEquals(User.Role.ADMIN, auth.seedAdmin("root", "password123", "Root").role());
        assertSame(users.findByUsername("root").orElseThrow(), auth.seedAdmin("root", "password123", "Root"));
    }

    @Test void profileAndPasswordUpdates() {
        User user = auth.register("budi", "password123", "Budi");
        assertEquals("Budiman", userUseCase.updateProfile(user.id(), "Budiman", null, "/photo.png").fullName());
        User updated = userUseCase.updateProfile(user.id(), "Budiman", "newpassword", null);
        assertTrue(hasher.matches("newpassword", updated.passwordHash()));
        assertThrows(ValidationException.class, () -> userUseCase.updateProfile(user.id(), " ", null, null));
        assertThrows(ValidationException.class, () -> userUseCase.updateProfile(user.id(), null, null, null));
        assertThrows(ValidationException.class, () -> userUseCase.updateProfile(user.id(), "Nama", "123", null));
        assertThrows(EntityNotFoundException.class, () -> userUseCase.get(999));
        assertEquals(1, userUseCase.findAll().size());
    }

    @Test void plantCrudValidationAndDelete() {
        User user = auth.register("budi", "password123", "Budi");
        Plant p = validPlant(null, user.id());
        Plant saved = plantUseCase.save(user.id(), p);
        assertEquals(saved.id(), plantUseCase.get(user.id(), saved.id()).id());
        assertEquals(1, plantUseCase.list(user.id()).size());
        assertThrows(EntityNotFoundException.class, () -> plantUseCase.get(user.id(), 999));
        assertThrows(EntityNotFoundException.class, () -> plantUseCase.get(999, saved.id()));
        assertThrows(ValidationException.class, () -> plantUseCase.save(user.id(), new Plant(null, user.id(), "", "x", Plant.Placement.INDOOR, 1, null, null, Plant.HealthStatus.HEALTHY, null, null)));
        assertThrows(ValidationException.class, () -> plantUseCase.save(user.id(), new Plant(null, user.id(), "x", "x", Plant.Placement.INDOOR, 0, null, null, Plant.HealthStatus.HEALTHY, null, null)));
        assertThrows(ValidationException.class, () -> plantUseCase.save(user.id(), new Plant(null, user.id(), "x", "x", Plant.Placement.INDOOR, 1, LocalDate.now(clock).plusDays(1), null, Plant.HealthStatus.HEALTHY, null, null)));
        assertThrows(EntityNotFoundException.class, () -> plantUseCase.save(user.id(), new Plant(999, user.id(), "x", "x", Plant.Placement.INDOOR, 1, null, null, Plant.HealthStatus.HEALTHY, null, null)));
        plantUseCase.delete(user.id(), saved.id());
        assertTrue(plants.findAll().isEmpty());
        assertThrows(EntityNotFoundException.class, () -> plantUseCase.delete(user.id(), saved.id()));
    }

    @Test void careLogAndWateringUpdate() {
        User user = auth.register("budi", "password123", "Budi");
        Plant saved = plantUseCase.save(user.id(), validPlant(null, user.id()));
        assertThrows(ValidationException.class, () -> careUseCase.record(user.id(), saved.id(), null, "x", null));
        CareLog log = careUseCase.record(user.id(), saved.id(), CareLog.Type.WATERING, "siram", "/proof.png");
        assertEquals(CareLog.Type.WATERING, log.activityType());
        Plant watered = plantUseCase.get(user.id(), saved.id());
        assertEquals(LocalDate.now(clock), watered.lastWateredDate());
        assertEquals(LocalDate.now(clock).plusDays(5), watered.nextWateringDate());
        assertEquals(Plant.HealthStatus.HEALTHY, watered.healthStatus());
        assertEquals(List.of(log), careUseCase.findAll());
        careUseCase.record(user.id(), saved.id(), CareLog.Type.PRUNING, "pangkas", null);
    }

    @Test void aiPreviewAndApplyUpdatesPlant() {
        User user = auth.register("budi", "password123", "Budi");
        Plant saved = plantUseCase.save(user.id(), validPlant(null, user.id()));
        assertThrows(ValidationException.class, () -> aiUseCase.preview(" "));
        var preview = aiUseCase.preview("daun kuning");
        assertFalse(preview.isEmpty());
        LeafDiagnosis diagnosis = aiUseCase.apply(user.id(), saved.id(), "/leaf.png", preview.getFirst());
        assertEquals(saved.id(), diagnosis.plantId());
        assertEquals(1, new LeafDiagnosisUseCase(diagnoses).findAll().size());
        assertEquals(1, new LeafDiagnosisUseCase(diagnoses).findByPlant(saved.id()).size());
        var low = new AiRecommendationItem("Low", AiRecommendationItem.Severity.LOW, "s", "t", 0);
        aiUseCase.apply(user.id(), saved.id(), null, low);
        var critical = new AiRecommendationItem("Critical", AiRecommendationItem.Severity.CRITICAL, "s", "t", 7);
        aiUseCase.apply(user.id(), saved.id(), "/leaf.png", critical);
        var moderate = new AiRecommendationItem("Moderate", AiRecommendationItem.Severity.MODERATE, "s", "t", 5);
        aiUseCase.apply(user.id(), saved.id(), null, moderate);
        var healthy = new AiRecommendationItem("Healthy", AiRecommendationItem.Severity.HEALTHY, "s", "t", 3);
        aiUseCase.apply(user.id(), saved.id(), null, healthy);
        assertThrows(ValidationException.class, () -> aiUseCase.preview(null));
    }

    @Test void passwordHelperBoundaryCases() throws Exception {
        var method = AuthUseCase.class.getDeclaredMethod("validPassword", String.class);
        method.setAccessible(true);
        assertEquals(false, method.invoke(auth, (String) null));
        assertEquals(false, method.invoke(auth, "1234567"));
        assertEquals(true, method.invoke(auth, "12345678"));
    }

    @Test void remainingValidationBranches() {
        assertThrows(ValidationException.class, () -> auth.register(null, "password123", "Nama"));
        assertThrows(ValidationException.class, () -> auth.register("x", null, "Nama"));
        assertThrows(ValidationException.class, () -> auth.login("missing", null));
        assertThrows(ValidationException.class, () -> auth.register("x", "password123", null));
        assertThrows(ValidationException.class, () -> auth.register("blank-fullname", "password123", ""));
        assertThrows(ValidationException.class, () -> auth.register("x", "short", "Nama"));
        assertThrows(ValidationException.class, () -> auth.register("x", "", "Nama"));
        assertThrows(ValidationException.class, () -> auth.register("tiny", "1234567", "Tiny"));
        assertNotNull(auth.register("eight", "12345678", "Eight"));
        assertThrows(ValidationException.class, () -> auth.register("zero", "", "Zero"));
        assertThrows(ValidationException.class, () -> auth.register("one", "1", "One"));
        assertThrows(ValidationException.class, () -> auth.seedAdmin("short-root", "1234567", "Short Root"));
        User user = auth.register("branches", "password123", "Branches");
        assertThrows(ValidationException.class, () -> auth.login("branches", null));
        assertEquals("Nama", userUseCase.updateProfile(user.id(), "Nama", "", "/photo.png").fullName());
        assertEquals("/photo.png", userUseCase.updateProfile(user.id(), "Nama", null, "/photo.png").photoPath());
        assertThrows(ValidationException.class, () -> plantUseCase.save(user.id(),
                new Plant(null, user.id(), null, "Species", Plant.Placement.INDOOR, 3, null, null,
                        Plant.HealthStatus.HEALTHY, null, null)));
        assertThrows(ValidationException.class, () -> plantUseCase.save(user.id(),
                new Plant(null, user.id(), "", "Species", Plant.Placement.INDOOR, 3, null, null,
                        Plant.HealthStatus.HEALTHY, null, null)));
        assertThrows(ValidationException.class, () -> plantUseCase.save(user.id(),
                new Plant(null, user.id(), "Name", null, Plant.Placement.INDOOR, 3, null, null,
                        Plant.HealthStatus.HEALTHY, null, null)));
        assertThrows(ValidationException.class, () -> plantUseCase.save(user.id(),
                new Plant(null, user.id(), "Name", "", Plant.Placement.INDOOR, 3, null, null,
                        Plant.HealthStatus.HEALTHY, null, null)));
        assertThrows(ValidationException.class, () -> plantUseCase.save(user.id(),
                new Plant(null, user.id(), "Name", "Species", null, 3, null, null,
                        Plant.HealthStatus.HEALTHY, null, null)));
        assertThrows(ValidationException.class, () -> plantUseCase.save(user.id(),
                new Plant(null, user.id(), "Name", "Species", Plant.Placement.INDOOR, 3, null, null,
                        null, null, null)));
        Plant p = plantUseCase.save(user.id(), validPlant(null, user.id()));
        careUseCase.record(user.id(), p.id(), CareLog.Type.FERTILIZING, "pupuk", null);
        careUseCase.record(user.id(), p.id(), CareLog.Type.WATERING, "siram sekali", null);
        careUseCase.record(user.id(), p.id(), CareLog.Type.WATERING, "siram lagi", null);
        assertNotNull(plantUseCase.save(user.id(),
                new Plant(null, user.id(), "NoLastWater", "Species", Plant.Placement.BALCONY, 4,
                        null, null, Plant.HealthStatus.HEALTHY, null, null)));
    }

    private Plant validPlant(Integer id, Integer userId) {
        return new Plant(id, userId, "Monstera", "Hias", Plant.Placement.INDOOR, 5,
                LocalDate.now(clock), LocalDate.now(clock).plusDays(5), Plant.HealthStatus.NEEDS_WATER, null, null);
    }
}
