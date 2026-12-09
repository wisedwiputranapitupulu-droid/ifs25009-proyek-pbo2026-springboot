package org.delcom.ifs25009springbootplantcare.domain.port;

import org.delcom.ifs25009springbootplantcare.domain.entity.*;
import java.util.List;
public interface IPlantAiService {
    List<AiRecommendationItem> diagnose(String symptoms);
}
