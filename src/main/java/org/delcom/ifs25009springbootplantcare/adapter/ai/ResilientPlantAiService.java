package org.delcom.ifs25009springbootplantcare.adapter.ai;

import org.delcom.ifs25009springbootplantcare.domain.entity.AiRecommendationItem;
import org.delcom.ifs25009springbootplantcare.domain.exception.DomainException;
import org.delcom.ifs25009springbootplantcare.domain.port.IPlantAiService;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Mencoba layanan AI utama; bila gagal, memakai layanan cadangan agar fitur tetap berjalan. */
public class ResilientPlantAiService implements IPlantAiService {
    private static final Logger LOG = Logger.getLogger(ResilientPlantAiService.class.getName());
    private final IPlantAiService primary;
    private final IPlantAiService fallback;

    public ResilientPlantAiService(IPlantAiService primary, IPlantAiService fallback) {
        this.primary = primary;
        this.fallback = fallback;
    }

    public List<AiRecommendationItem> diagnose(String symptoms) {
        try {
            return primary.diagnose(symptoms);
        } catch (DomainException e) {
            LOG.log(Level.WARNING, "Layanan AI utama gagal, memakai cadangan: {0}", e.getMessage());
            return fallback.diagnose(symptoms);
        }
    }
}
