package org.delcom.ifs25009springbootplantcare.usecase;

import org.delcom.ifs25009springbootplantcare.domain.entity.*;
import org.delcom.ifs25009springbootplantcare.domain.exception.*;
import org.delcom.ifs25009springbootplantcare.domain.repository.*;
import java.time.*;
import java.util.List;
public class CareLogUseCase {
    private final ICareLogRepository logs;
    private final PlantUseCase plants;
    private final Clock clock;

    public CareLogUseCase(ICareLogRepository logs, PlantUseCase plants, Clock clock) {
        this.logs = logs;
        this.plants = plants;
        this.clock = clock;
    }

    public List<CareLog> findAll() { return logs.findAll(); }

    public CareLog record(Integer userId, Integer plantId, CareLog.Type type, String note, String proofPath) {
        if (type == null) {
            throw new ValidationException("Jenis aktivitas wajib dipilih");
        }
        Plant p = plants.get(userId, plantId);
        CareLog saved = logs.save(new CareLog(null, plantId, userId, type, note, proofPath, LocalDateTime.now(clock)));
        if (type == CareLog.Type.WATERING) {
            Plant.HealthStatus status = p.healthStatus() == Plant.HealthStatus.NEEDS_WATER
                    ? Plant.HealthStatus.HEALTHY : p.healthStatus();
            plants.save(userId, new Plant(p.id(), userId, p.name(), p.species(), p.placement(), p.wateringIntervalDays(),
                    LocalDate.now(clock), null, status, p.imagePath(), null));
        }
        return saved;
    }
}
