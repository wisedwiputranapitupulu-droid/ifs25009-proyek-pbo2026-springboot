package org.delcom.ifs25009springbootplantcare.framework.view.component;

import java.util.List;
import java.util.Random;

/** Tips perawatan singkat yang ditampilkan acak di dashboard (bukan untuk keperluan keamanan). */
public final class CareTip {
    private static final List<String> TIPS = List.of(
            "Siram di pagi hari agar air terserap sebelum matahari terik.",
            "Periksa bagian bawah daun secara rutin untuk mendeteksi hama sejak dini.",
            "Pastikan pot memiliki lubang drainase agar akar tidak busuk.",
            "Putar pot secara berkala supaya tanaman tumbuh merata.",
            "Bersihkan debu pada daun agar fotosintesis tetap optimal.");
    private static final Random RANDOM = new Random();

    private CareTip() {
    }

    public static String random() {
        return TIPS.get(RANDOM.nextInt(TIPS.size()));
    }
}
