package org.delcom.ifs25009springbootplantcare.adapter.presenter;

import org.delcom.ifs25009springbootplantcare.domain.entity.Plant;
import java.time.LocalDate;
import java.util.*;

/** Skor kesehatan kebun (0-100) dan proyeksi jadwal siram 7 hari. */
public record GardenInsight(int score, String mood, List<Plant> dueToday, List<Day> agenda) {
    public record Day(LocalDate date, List<String> plants) {
    }

    public static GardenInsight from(List<Plant> plants, LocalDate today) {
        int score = (int) Math.round(plants.stream().mapToInt(p -> switch (p.healthStatus()) {
            case HEALTHY -> 100;
            case NEEDS_WATER -> 65;
            case SICK -> 35;
            case CRITICAL -> 0;
        }).average().orElse(0));
        String mood;
        if (plants.isEmpty()) {
            mood = "Tambahkan tanaman pertama Anda";
        } else if (score >= 80) {
            mood = "Kebun Anda subur";
        } else if (score >= 50) {
            mood = "Ada tanaman yang perlu dicek";
        } else {
            mood = "Kebun butuh penanganan segera";
        }
        List<Plant> due = plants.stream()
                .filter(p -> p.nextWateringDate() != null && !p.nextWateringDate().isAfter(today)).toList();
        List<Day> agenda = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            agenda.add(new Day(today.plusDays(i), new ArrayList<>()));
        }
        for (Plant p : plants) {
            LocalDate next = p.nextWateringDate();
            if (next == null) {
                continue;
            }
            LocalDate date = next.isBefore(today) ? today : next;
            while (date.isBefore(today.plusDays(7))) {
                agenda.get((int) (date.toEpochDay() - today.toEpochDay())).plants().add(p.name());
                date = date.plusDays(p.wateringIntervalDays());
            }
        }
        return new GardenInsight(score, mood, due, agenda);
    }
}
