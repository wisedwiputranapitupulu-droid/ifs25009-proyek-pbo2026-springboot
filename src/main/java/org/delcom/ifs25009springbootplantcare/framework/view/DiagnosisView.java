package org.delcom.ifs25009springbootplantcare.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25009springbootplantcare.domain.entity.AiRecommendationItem;
import org.delcom.ifs25009springbootplantcare.domain.entity.LeafDiagnosis;
import org.delcom.ifs25009springbootplantcare.domain.entity.Plant;
import org.delcom.ifs25009springbootplantcare.domain.port.IFileStorage;
import org.delcom.ifs25009springbootplantcare.framework.auth.AuthSession;
import org.delcom.ifs25009springbootplantcare.framework.view.component.ImageUploadField;
import org.delcom.ifs25009springbootplantcare.framework.view.component.UiKit;
import org.delcom.ifs25009springbootplantcare.usecase.LeafDiagnosisUseCase;
import org.delcom.ifs25009springbootplantcare.usecase.PlantAiUseCase;
import org.delcom.ifs25009springbootplantcare.usecase.PlantUseCase;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Route(value = "diagnosis", layout = MainLayout.class)
@com.vaadin.flow.router.PageTitle("AI Diagnosis Daun | PlantCare AI")
public class DiagnosisView extends Div implements BeforeEnterObserver {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
    private final PlantUseCase plants;
    private final PlantAiUseCase ai;
    private final LeafDiagnosisUseCase diagnoses;
    private final IFileStorage storage;
    private final ComboBox<Plant> plant = new ComboBox<>("Tanaman");
    private final Div result = new Div();
    private final Grid<LeafDiagnosis> history = new Grid<>(LeafDiagnosis.class, false);

    public DiagnosisView(PlantUseCase plants, PlantAiUseCase ai, LeafDiagnosisUseCase diagnoses, IFileStorage storage) {
        this.plants = plants; this.ai = ai; this.diagnoses = diagnoses; this.storage = storage;
    }

    private void build(Integer userId, Integer preselect) {
        removeAll();
        List<Plant> mine = plants.list(userId);
        plant.setItems(mine);
        plant.setItemLabelGenerator(Plant::name);
        mine.stream().filter(p -> p.id().equals(preselect)).findFirst().ifPresent(plant::setValue);
        plant.setWidthFull();
        ImageUploadField upload = new ImageUploadField("Foto daun", null);
        TextArea symptoms = new TextArea("Deskripsi gejala visual");
        symptoms.setPlaceholder("Contoh: ujung daun menguning dan muncul bercak cokelat melingkar");
        symptoms.setWidthFull();
        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);
        Button analyze = new Button("Analisis Penyakit dengan AI");
        analyze.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        analyze.addClickListener(e -> {
            if (plant.getValue() == null) { Notification.show("Pilih tanaman terlebih dahulu"); return; }
            if (symptoms.getValue() == null || symptoms.getValue().isBlank()) { Notification.show("Gejala daun wajib diisi"); return; }
            progress.setVisible(true);
            analyze.setEnabled(false);
            result.removeAll();
            UI ui = UI.getCurrent();
            String text = symptoms.getValue();
            CompletableFuture.supplyAsync(() -> ai.preview(text)).whenComplete((items, error) -> ui.access(() -> {
                progress.setVisible(false);
                analyze.setEnabled(true);
                if (error != null) {
                    Throwable c = error.getCause() == null ? error : error.getCause();
                    String message = c.getMessage();
                    if (message == null || message.isBlank()) {
                        message = "layanan AI sedang tidak tersedia";
                    }
                    if (message.toLowerCase().contains("http 500")
                            || message.toLowerCase().contains("layanan ai gagal")) {
                        message = "layanan AI sedang tidak tersedia. Silakan coba lagi sebentar.";
                    }
                    Notification.show("Diagnosa gagal: " + message, 5000, Notification.Position.MIDDLE);
                    return;
                }
                if (items == null || items.isEmpty()) { Notification.show("AI tidak mengembalikan hasil"); return; }
                showResults(userId, items, upload);
            }));
        });
        VerticalLayout left = new VerticalLayout(new H3("Form Diagnosis"), plant, upload, symptoms, analyze, progress);
        left.setPadding(false);
        VerticalLayout right = new VerticalLayout(new H3("Hasil Analisis AI"), result);
        right.setPadding(false);
        result.add(muted("Hasil analisis akan tampil di sini. Status tanaman baru berubah setelah Anda menyimpan hasil."));

        configureHistory(mine);
        Div cols = new Div(UiKit.card(left), UiKit.card(right));
        cols.addClassName("two-col");
        add(UiKit.page(UiKit.header("AI Diagnosis Penyakit Daun", "Analisis gejala daun dengan bantuan AI"),
                cols, UiKit.card(new H3("Riwayat Diagnosis Daun"), history)));
        refreshHistory(mine);
    }

    private void showResults(Integer userId, List<AiRecommendationItem> items, ImageUploadField upload) {
        result.removeAll();
        result.add(muted("Catatan: ini prediksi AI dan bukan diagnosis ilmiah/medis yang pasti. Verifikasi dengan ahli tanaman bila perlu."));
        for (AiRecommendationItem item : items) {
            Div box = new Div();
            box.addClassName("result-box");
            box.getStyle().set("margin-top", ".75rem");
            Span name = new Span(item.diseaseName());
            name.getStyle().set("font-weight", "700").set("margin-right", ".5rem");
            Button save = new Button("Simpan Hasil Diagnosis & Update Status Tanaman");
            save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            save.addClickListener(e -> {
                try {
                    String path = upload.storeOrFallback(storage, null);
                    ai.apply(userId, plant.getValue().id(), path, item);
                    save.setEnabled(false);
                    Notification.show("Hasil diagnosis disimpan");
                    refreshHistory(plants.list(userId));
                } catch (RuntimeException ex) { Notification.show(ex.getMessage()); }
            });
            box.add(name, UiKit.severityBadge(item.severity()),
                    new Paragraph("Gejala: " + item.symptoms()),
                    new Paragraph("Rekomendasi: " + item.treatmentRecommendation()), save);
            result.add(box);
        }
    }

    private void configureHistory(List<Plant> mine) {
        history.addComponentColumn(d -> UiKit.thumbnail(d.leafImagePath(), d.diseaseName())).setHeader("Foto").setAutoWidth(true);
        history.addColumn(d -> mine.stream().filter(p -> p.id().equals(d.plantId())).map(Plant::name).findFirst().orElse("-")).setHeader("Tanaman");
        history.addColumn(LeafDiagnosis::diseaseName).setHeader("Penyakit");
        history.addComponentColumn(d -> UiKit.severityBadge(d.severity())).setHeader("Keparahan");
        history.addColumn(d -> d.createdAt().format(FMT)).setHeader("Waktu");
        history.setAllRowsVisible(true);
    }

    private void refreshHistory(List<Plant> mine) {
        List<LeafDiagnosis> all = new ArrayList<>();
        for (Plant p : mine) all.addAll(diagnoses.findByPlant(p.id()));
        all.sort((a, b) -> b.createdAt().compareTo(a.createdAt()));
        history.setItems(all);
    }

    private static Span muted(String s) { Span x = new Span(s); x.addClassName("muted"); return x; }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        AuthSession.guard(event);
        AuthSession.current().ifPresent(u -> {
            Integer pre = event.getLocation().getQueryParameters().getSingleParameter("plant")
                    .map(s -> { try { return Integer.valueOf(s); } catch (NumberFormatException ex) { return null; } }).orElse(null);
            build(u.id(), pre);
        });
    }
}
