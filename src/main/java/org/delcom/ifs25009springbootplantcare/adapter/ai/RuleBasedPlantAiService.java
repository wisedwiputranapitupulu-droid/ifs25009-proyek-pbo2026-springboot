package org.delcom.ifs25009springbootplantcare.adapter.ai;

import org.delcom.ifs25009springbootplantcare.domain.entity.AiRecommendationItem;
import org.delcom.ifs25009springbootplantcare.domain.entity.AiRecommendationItem.Severity;
import org.delcom.ifs25009springbootplantcare.domain.port.IPlantAiService;
import java.util.List;

/** Diagnosis offline berbasis kata kunci; dipakai sebagai cadangan saat layanan AI eksternal gagal. */
public class RuleBasedPlantAiService implements IPlantAiService {
    private static final String NOTE = " (Analisis cadangan otomatis karena layanan AI sedang tidak tersedia; verifikasi dengan ahli tanaman.)";

    public List<AiRecommendationItem> diagnose(String symptoms) {
        String s = symptoms.toLowerCase();
        if (s.contains("bercak") || s.contains("jamur") || s.contains("bintik")) {
            return one("Bercak Daun (Jamur)", Severity.MODERATE, symptoms,
                    "Pangkas dan buang daun terdampak, kurangi kelembapan daun, siram di pangkal tanaman, dan semprot fungisida nabati bila menyebar.", 3);
        }
        if (s.contains("busuk") || s.contains("lembek") || s.contains("hitam")) {
            return one("Busuk Akar/Batang", Severity.HIGH, symptoms,
                    "Kurangi penyiraman, pastikan drainase baik, ganti media tanam, dan potong bagian yang busuk.", 7);
        }
        if (s.contains("kering") || s.contains("layu") || s.contains("kuning")) {
            return one("Stres Air / Kekurangan Nutrisi", Severity.LOW, symptoms,
                    "Periksa kelembapan media: siram bila kering, kurangi bila becek. Beri pupuk seimbang dan pastikan cahaya cukup.", 2);
        }
        return one("Gejala Umum Daun", Severity.LOW, symptoms,
                "Pantau perkembangan daun, jaga kelembapan dan cahaya yang cukup, dan pisahkan dari tanaman lain bila memburuk.", 3);
    }

    private static List<AiRecommendationItem> one(String name, Severity severity, String symptoms, String treatment, int days) {
        return List.of(new AiRecommendationItem(name, severity, symptoms, treatment + NOTE, days));
    }
}
