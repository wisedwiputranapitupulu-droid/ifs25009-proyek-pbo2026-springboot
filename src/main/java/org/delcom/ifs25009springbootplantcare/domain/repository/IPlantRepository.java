package org.delcom.ifs25009springbootplantcare.domain.repository;

import org.delcom.ifs25009springbootplantcare.domain.entity.*;
import java.util.List;
public interface IPlantRepository extends IRepository<Plant, Integer> {
    List<Plant> findByUserId(Integer userId);
}
