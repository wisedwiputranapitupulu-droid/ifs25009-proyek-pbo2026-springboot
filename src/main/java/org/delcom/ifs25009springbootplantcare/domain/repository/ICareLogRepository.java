package org.delcom.ifs25009springbootplantcare.domain.repository;

import org.delcom.ifs25009springbootplantcare.domain.entity.*;
import java.util.List;
public interface ICareLogRepository extends IRepository<CareLog, Integer> {
    List<CareLog> findByPlantId(Integer plantId);
    void deleteByPlantId(Integer plantId);
}
