package org.delcom.ifs25009springbootplantcare.domain.repository;

import org.delcom.ifs25009springbootplantcare.domain.entity.*;
import java.util.List;
public interface ILeafDiagnosisRepository extends IRepository<LeafDiagnosis, Integer> {
    List<LeafDiagnosis> findByPlantId(Integer plantId);
    void deleteByPlantId(Integer plantId);
}
