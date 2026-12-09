package org.delcom.ifs25009springbootplantcare;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25009springbootplantcare.adapter.presenter.GardenInsight;
import org.delcom.ifs25009springbootplantcare.domain.entity.Plant;
import java.time.LocalDate;
import java.util.*;
import org.junit.jupiter.api.Test;

class GardenInsightTest {
    private final LocalDate today = LocalDate.of(2026, 12, 9);

    private Plant plant(Plant.HealthStatus status, LocalDate next) {
        return new Plant(1, 1, "Monstera", "Hias", Plant.Placement.INDOOR, 3, null, next, status, null, null);
    }

    @Test
    void scoresAndSchedules() {
        assertEquals(0, GardenInsight.from(List.of(), today).score());
        var good = GardenInsight.from(List.of(plant(Plant.HealthStatus.HEALTHY, today.minusDays(1))), today);
        assertEquals(100, good.score());
        assertEquals(1, good.dueToday().size());
        assertEquals(1, good.agenda().get(3).plants().size());
        var middle = GardenInsight.from(List.of(plant(Plant.HealthStatus.NEEDS_WATER, today.plusDays(2))), today);
        assertEquals(65, middle.score());
        assertTrue(middle.dueToday().isEmpty());
        var bad = GardenInsight.from(List.of(plant(Plant.HealthStatus.SICK, null),
                plant(Plant.HealthStatus.CRITICAL, today)), today);
        assertEquals(18, bad.score());
    }
}
