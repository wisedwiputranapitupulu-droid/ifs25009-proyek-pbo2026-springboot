package org.delcom.ifs25009springbootplantcare.adapter.repository;

import org.delcom.ifs25009springbootplantcare.domain.entity.*;
import org.delcom.ifs25009springbootplantcare.domain.exception.*;
import org.delcom.ifs25009springbootplantcare.domain.port.*;
import org.delcom.ifs25009springbootplantcare.domain.repository.*;
import java.util.*;
public class InMemoryPlantRepository extends InMemoryRepository<Plant> implements IPlantRepository {
    public InMemoryPlantRepository() {
        super(Plant::id, (p, id) -> new Plant(id, p.userId(), p.name(), p.species(), p.placement(), p.wateringIntervalDays(),
                p.lastWateredDate(), p.nextWateringDate(), p.healthStatus(), p.imagePath(), p.updatedAt()));
    }
    public List<Plant> findByUserId(Integer userId) { return findAll().stream().filter(p -> p.userId().equals(userId)).toList(); }
}
