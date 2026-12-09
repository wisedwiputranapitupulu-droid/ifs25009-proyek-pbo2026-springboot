package org.delcom.ifs25009springbootplantcare.domain.entity;

import java.time.*;
public record Plant(Integer id, Integer userId, String name, String species, Placement placement, int wateringIntervalDays,
        LocalDate lastWateredDate, LocalDate nextWateringDate, HealthStatus healthStatus, String imagePath, LocalDateTime updatedAt) {
    public enum Placement { INDOOR, OUTDOOR, BALCONY }
    public enum HealthStatus { HEALTHY, NEEDS_WATER, SICK, CRITICAL }
}
