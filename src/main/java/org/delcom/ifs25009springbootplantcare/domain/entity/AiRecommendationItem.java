package org.delcom.ifs25009springbootplantcare.domain.entity;

public record AiRecommendationItem(String diseaseName, Severity severity, String symptoms, String treatmentRecommendation, int suggestedWateringDays) {
    public enum Severity { HEALTHY, LOW, MODERATE, HIGH, CRITICAL }
}
