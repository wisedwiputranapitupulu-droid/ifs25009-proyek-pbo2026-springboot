package org.delcom.ifs25009springbootplantcare.usecase;

import org.delcom.ifs25009springbootplantcare.domain.entity.*;
import org.delcom.ifs25009springbootplantcare.domain.repository.*;
import java.util.List;
public class LeafDiagnosisUseCase {
    private final ILeafDiagnosisRepository diagnoses;

    public LeafDiagnosisUseCase(ILeafDiagnosisRepository diagnoses) {
        this.diagnoses = diagnoses;
    }

    public List<LeafDiagnosis> findAll() { return diagnoses.findAll(); }

    public List<LeafDiagnosis> findByPlant(Integer plantId) { return diagnoses.findByPlantId(plantId); }
}
