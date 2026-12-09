package org.delcom.ifs25009springbootplantcare.usecase;

import org.delcom.ifs25009springbootplantcare.domain.entity.*;
import org.delcom.ifs25009springbootplantcare.domain.exception.*;
import org.delcom.ifs25009springbootplantcare.domain.repository.*;
import java.time.*;
import java.util.*;
public class PlantUseCase {
    private final IPlantRepository plants;
    private final ICareLogRepository logs;
    private final ILeafDiagnosisRepository diagnoses;
    private final Clock clock;

    public PlantUseCase(IPlantRepository plants, ICareLogRepository logs, ILeafDiagnosisRepository diagnoses, Clock clock) {
        this.plants = plants;
        this.logs = logs;
        this.diagnoses = diagnoses;
        this.clock = clock;
    }

    public List<Plant> list(Integer userId) {
        return plants.findByUserId(userId).stream()
                .sorted(Comparator.comparing(Plant::updatedAt).reversed()).toList();
    }

    public Plant get(Integer userId, Integer plantId) {
        return plants.findById(plantId).filter(p -> p.userId().equals(userId))
                .orElseThrow(() -> new EntityNotFoundException("Tanaman tidak ditemukan"));
    }

    public Plant save(Integer userId, Plant input) {
        if (input.id() != null) {
            get(userId, input.id());
        }
        if (input.name() == null) {
            throw new ValidationException("Nama, spesies, lokasi, dan status wajib diisi");
        }
        if (input.name().isBlank()) {
            throw new ValidationException("Nama, spesies, lokasi, dan status wajib diisi");
        }
        if (input.species() == null) {
            throw new ValidationException("Nama, spesies, lokasi, dan status wajib diisi");
        }
        if (input.species().isBlank()) {
            throw new ValidationException("Nama, spesies, lokasi, dan status wajib diisi");
        }
        if (input.placement() == null) {
            throw new ValidationException("Nama, spesies, lokasi, dan status wajib diisi");
        }
        if (input.healthStatus() == null) {
            throw new ValidationException("Nama, spesies, lokasi, dan status wajib diisi");
        }
        if (input.wateringIntervalDays() <= 0) {
            throw new ValidationException("Interval siram harus lebih dari 0");
        }
        LocalDate last = input.lastWateredDate();
        if (last != null && last.isAfter(LocalDate.now(clock))) {
            throw new ValidationException("Tanggal siram tidak boleh di masa depan");
        }
        return plants.save(new Plant(input.id(), userId, input.name(), input.species(), input.placement(),
                input.wateringIntervalDays(), last,
                last == null ? null : last.plusDays(input.wateringIntervalDays()),
                input.healthStatus(), input.imagePath(), LocalDateTime.now(clock)));
    }

    public void delete(Integer userId, Integer plantId) {
        get(userId, plantId);
        logs.deleteByPlantId(plantId);
        diagnoses.deleteByPlantId(plantId);
        plants.deleteById(plantId);
    }
}
