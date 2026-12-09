package org.delcom.ifs25009springbootplantcare.adapter.repository;

import org.delcom.ifs25009springbootplantcare.domain.entity.*;
import org.delcom.ifs25009springbootplantcare.domain.exception.*;
import org.delcom.ifs25009springbootplantcare.domain.port.*;
import org.delcom.ifs25009springbootplantcare.domain.repository.*;
import java.util.*;
public class InMemoryCareLogRepository extends InMemoryRepository<CareLog> implements ICareLogRepository {
    public InMemoryCareLogRepository() {
        super(CareLog::id, (c, id) -> new CareLog(id, c.plantId(), c.userId(), c.activityType(), c.note(), c.proofPath(), c.createdAt()));
    }
    public List<CareLog> findByPlantId(Integer plantId) { return findAll().stream().filter(c -> c.plantId().equals(plantId)).toList(); }
    public void deleteByPlantId(Integer plantId) { findByPlantId(plantId).forEach(c -> deleteById(c.id())); }
}
