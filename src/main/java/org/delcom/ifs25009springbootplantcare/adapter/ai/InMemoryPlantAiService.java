package org.delcom.ifs25009springbootplantcare.adapter.ai;

import org.delcom.ifs25009springbootplantcare.domain.entity.*;
import org.delcom.ifs25009springbootplantcare.domain.exception.*;
import org.delcom.ifs25009springbootplantcare.domain.port.*;
import org.delcom.ifs25009springbootplantcare.domain.repository.*;
import java.util.*;
public class InMemoryPlantAiService implements IPlantAiService {
    public List<AiRecommendationItem> diagnose(String symptoms) {
        return List.of(new AiRecommendationItem("Bercak Daun", AiRecommendationItem.Severity.LOW, symptoms,
                "Pangkas daun terdampak", 3));
    }
}
