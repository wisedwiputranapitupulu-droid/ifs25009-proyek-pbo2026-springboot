package org.delcom.ifs25009springbootplantcare.domain.entity;

import java.time.LocalDateTime;
public record LeafDiagnosis(Integer id, Integer plantId, Integer userId, String leafImagePath, String diseaseName,
        AiRecommendationItem.Severity severity, String symptoms, String treatmentRecommendation, LocalDateTime createdAt) {
}
