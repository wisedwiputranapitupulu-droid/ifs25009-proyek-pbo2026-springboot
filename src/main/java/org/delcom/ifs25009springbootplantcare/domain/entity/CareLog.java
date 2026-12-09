package org.delcom.ifs25009springbootplantcare.domain.entity;

import java.time.LocalDateTime;
public record CareLog(Integer id, Integer plantId, Integer userId, Type activityType, String note, String proofPath, LocalDateTime createdAt) {
    public enum Type { WATERING, FERTILIZING, PRUNING, PEST_CONTROL }
}
