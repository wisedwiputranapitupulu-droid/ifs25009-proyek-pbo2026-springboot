package org.delcom.ifs25009springbootplantcare.adapter.repository;

import org.delcom.ifs25009springbootplantcare.domain.entity.*;
import org.delcom.ifs25009springbootplantcare.domain.exception.*;
import org.delcom.ifs25009springbootplantcare.domain.port.*;
import org.delcom.ifs25009springbootplantcare.domain.repository.*;
import java.util.*;
public class InMemoryLeafDiagnosisRepository extends InMemoryRepository<LeafDiagnosis> implements ILeafDiagnosisRepository {
    public InMemoryLeafDiagnosisRepository() {
        super(LeafDiagnosis::id, (d, id) -> new LeafDiagnosis(id, d.plantId(), d.userId(), d.leafImagePath(), d.diseaseName(),
                d.severity(), d.symptoms(), d.treatmentRecommendation(), d.createdAt()));
    }
    public List<LeafDiagnosis> findByPlantId(Integer plantId) { return findAll().stream().filter(d -> d.plantId().equals(plantId)).toList(); }
    public void deleteByPlantId(Integer plantId) { findByPlantId(plantId).forEach(d -> deleteById(d.id())); }
}
