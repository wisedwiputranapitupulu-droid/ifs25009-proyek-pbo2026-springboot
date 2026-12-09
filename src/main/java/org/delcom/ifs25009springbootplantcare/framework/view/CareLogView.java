package org.delcom.ifs25009springbootplantcare.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25009springbootplantcare.domain.entity.CareLog;
import org.delcom.ifs25009springbootplantcare.domain.entity.Plant;
import org.delcom.ifs25009springbootplantcare.domain.port.IFileStorage;
import org.delcom.ifs25009springbootplantcare.framework.auth.AuthSession;
import org.delcom.ifs25009springbootplantcare.framework.view.component.ImageUploadField;
import org.delcom.ifs25009springbootplantcare.framework.view.component.UiKit;
import org.delcom.ifs25009springbootplantcare.usecase.CareLogUseCase;
import org.delcom.ifs25009springbootplantcare.usecase.PlantUseCase;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Route(value = "care-logs", layout = MainLayout.class)
@com.vaadin.flow.router.PageTitle("Catat Perawatan | PlantCare AI")
public class CareLogView extends Div implements BeforeEnterObserver {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
    private final PlantUseCase plants;
    private final CareLogUseCase careLogs;
    private final IFileStorage storage;
    private final Grid<CareLog> grid = new Grid<>(CareLog.class, false);

    public CareLogView(PlantUseCase plants, CareLogUseCase careLogs, IFileStorage storage) {
        this.plants = plants; this.careLogs = careLogs; this.storage = storage;
    }

    private void build(Integer userId) {
        removeAll();
        List<Plant> mine = plants.list(userId);
        ComboBox<Plant> plant = new ComboBox<>("Tanaman");
        plant.setItems(mine);
        plant.setItemLabelGenerator(Plant::name);
        ComboBox<CareLog.Type> type = new ComboBox<>("Jenis aktivitas");
        type.setItems(CareLog.Type.values());
        TextArea note = new TextArea("Catatan");
        ImageUploadField proof = new ImageUploadField("Foto bukti perawatan", null);
        Button save = new Button("Simpan", e -> {
            try {
                if (plant.getValue() == null) { Notification.show("Pilih tanaman terlebih dahulu"); return; }
                String path = proof.storeOrFallback(storage, null);
                careLogs.record(userId, plant.getValue().id(), type.getValue(), note.getValue(), path);
                Notification.show("Perawatan tersimpan");
                note.clear(); type.clear();
                refresh(userId, mine, null);
            } catch (RuntimeException ex) { Notification.show(ex.getMessage()); }
        });
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        VerticalLayout form = new VerticalLayout(new H3("Tambah Aktivitas Perawatan"), plant, type, note, proof, save);
        form.setPadding(false);

        ComboBox<Plant> filter = new ComboBox<>("Filter tanaman");
        filter.setItems(mine);
        filter.setItemLabelGenerator(Plant::name);
        filter.setClearButtonVisible(true);
        filter.addValueChangeListener(e -> refresh(userId, mine, e.getValue()));

        grid.removeAllColumns();
        grid.addComponentColumn(c -> UiKit.thumbnail(c.proofPath(), "Bukti perawatan")).setHeader("Bukti").setAutoWidth(true);
        grid.addColumn(c -> mine.stream().filter(p -> p.id().equals(c.plantId())).map(Plant::name).findFirst().orElse("-")).setHeader("Tanaman");
        grid.addColumn(CareLog::activityType).setHeader("Aktivitas");
        grid.addColumn(CareLog::note).setHeader("Catatan");
        grid.addColumn(c -> c.createdAt().format(FMT)).setHeader("Waktu");
        grid.setAllRowsVisible(true);
        add(UiKit.page(UiKit.header("Catat & Riwayat Perawatan", "Rekam penyiraman, pemupukan, pemangkasan, dan pengendalian hama"),
                UiKit.card(form), UiKit.card(new H3("Riwayat Perawatan"), filter, grid)));
        refresh(userId, mine, null);
    }

    private void refresh(Integer userId, List<Plant> mine, Plant filter) {
        grid.setItems(careLogs.findAll().stream()
                .filter(x -> x.userId().equals(userId))
                .filter(x -> filter == null || x.plantId().equals(filter.id()))
                .sorted((a, b) -> b.createdAt().compareTo(a.createdAt()))
                .toList());
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        AuthSession.guard(event);
        AuthSession.current().ifPresent(u -> build(u.id()));
    }
}
