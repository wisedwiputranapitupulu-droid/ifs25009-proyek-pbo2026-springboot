package org.delcom.ifs25009springbootplantcare.usecase;

import org.delcom.ifs25009springbootplantcare.domain.entity.*;
import org.delcom.ifs25009springbootplantcare.domain.exception.*;
import org.delcom.ifs25009springbootplantcare.domain.port.*;
import org.delcom.ifs25009springbootplantcare.domain.repository.*;
import java.time.*;
import java.util.List;
public class PlantAiUseCase {
    private final IPlantAiService ai;
    private final ILeafDiagnosisRepository diagnoses;
    private final PlantUseCase plants;
    private final Clock clock;

    public PlantAiUseCase(IPlantAiService ai, ILeafDiagnosisRepository diagnoses, PlantUseCase plants, Clock clock) {
        this.ai = ai;
        this.diagnoses = diagnoses;
        this.plants = plants;
        this.clock = clock;
    }

    public List<AiRecommendationItem> preview(String symptoms) {
        if (symptoms == null || symptoms.isBlank()) {
            throw new ValidationException("Gejala daun wajib diisi");
        }
        return ai.diagnose(symptoms);
    }

    public LeafDiagnosis apply(Integer userId, Integer plantId, String imagePath, AiRecommendationItem item) {
        Plant p = plants.get(userId, plantId);
        LeafDiagnosis saved = diagnoses.save(new LeafDiagnosis(null, plantId, userId,
                imagePath == null ? "" : imagePath, item.diseaseName(), item.severity(), item.symptoms(),
                item.treatmentRecommendation(), LocalDateTime.now(clock)));
        Plant.HealthStatus status = switch (item.severity()) {
            case HEALTHY -> p.healthStatus();
            case CRITICAL -> Plant.HealthStatus.CRITICAL;
            case LOW, MODERATE, HIGH -> Plant.HealthStatus.SICK;
        };
        int interval = item.suggestedWateringDays() > 0 ? item.suggestedWateringDays() : p.wateringIntervalDays();
        plants.save(userId, new Plant(p.id(), userId, p.name(), p.species(), p.placement(), interval,
                p.lastWateredDate(), null, status, p.imagePath(), null));
        return saved;
    }
}
