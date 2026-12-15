package org.delcom.ifs25009springbootplantcare.framework.view;

import org.delcom.ifs25009springbootplantcare.adapter.presenter.GardenInsight;
import org.delcom.ifs25009springbootplantcare.framework.view.component.CareTip;
import org.delcom.ifs25009springbootplantcare.framework.view.component.GardenPanel;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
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

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;

@Route(value = "", layout = MainLayout.class)
@com.vaadin.flow.router.PageTitle("Dashboard Tanaman | PlantCare AI")
public class DashboardView extends Div implements BeforeEnterObserver {
    private final Grid<Plant> grid = new Grid<>(Plant.class, false);
    private final TextField search = new TextField();
    private final ComboBox<Plant.HealthStatus> status = new ComboBox<>("Status Kesehatan");
    private final ComboBox<Plant.Placement> placement = new ComboBox<>("Penempatan");
    private final Span total = new Span("0"), healthy = new Span("0"), due = new Span("0"), sick = new Span("0");
    private final Div insight = new Div();
    private final PlantUseCase plantUseCase;
    private final CareLogUseCase careLogs;
    private final IFileStorage storage;

    public DashboardView(PlantUseCase plantUseCase, CareLogUseCase careLogs, IFileStorage storage) {
        this.plantUseCase = plantUseCase;
        this.careLogs = careLogs;
        this.storage = storage;
        Button add = new Button("Tambah Tanaman", VaadinIcon.PLUS.create(), e -> openEditor(null));
        add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        add.setId("add-plant");

        Div kpis = new Div(
                UiKit.kpi(VaadinIcon.DROP, "", total, "Total Tanaman"),
                UiKit.kpi(VaadinIcon.CHECK_CIRCLE, "", healthy, "Tanaman Sehat"),
                UiKit.kpi(VaadinIcon.DROP, "warning", due, "Jadwal Siram Hari Ini / Terlewat"),
                UiKit.kpi(VaadinIcon.WARNING, "danger", sick, "Sakit / Perlu Perhatian"));
        kpis.addClassName("kpi-grid");

        search.setPlaceholder("Cari nama atau spesies...");
        search.setPrefixComponent(new Icon(VaadinIcon.SEARCH));
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.setClearButtonVisible(true);
        status.setItems(Plant.HealthStatus.values());
        status.setPlaceholder("Semua");
        status.setClearButtonVisible(true);
        placement.setItems(Plant.Placement.values());
        placement.setPlaceholder("Semua");
        placement.setClearButtonVisible(true);
        search.addValueChangeListener(e -> refresh());
        status.addValueChangeListener(e -> refresh());
        placement.addValueChangeListener(e -> refresh());
        HorizontalLayout toolbar = new HorizontalLayout(search, status, placement);
        toolbar.setDefaultVerticalComponentAlignment(com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment.END);
        toolbar.getStyle().set("flex-wrap", "wrap");

        Span tip = new Span("Tips hari ini: " + CareTip.random());
        tip.addClassName("muted");

        configureGrid();
        grid.setAllRowsVisible(true);
        add(UiKit.page(
                UiKit.header("Dashboard Koleksi Tanaman",
                        "Pantau jadwal penyiraman, status kesehatan, dan perawatan tanaman Anda", add),
                kpis, tip, insight, UiKit.card(toolbar, grid)));
    }

    private void configureGrid() {
        grid.addComponentColumn(p -> UiKit.thumbnail(p.imagePath(), p.name())).setHeader("Foto").setAutoWidth(true).setFlexGrow(0);
        grid.addComponentColumn(p -> {
            Span n = new Span(p.name());
            n.getStyle().set("font-weight", "700");
            Span s = new Span(p.species());
            s.addClassName("muted");
            Div d = new Div(n, s);
            return d;
        }).setHeader("Tanaman").setAutoWidth(true);
        grid.addComponentColumn(p -> {
            Span b = new Span(p.placement().name());
            b.addClassNames("status-badge", "badge-healthy");
            return b;
        }).setHeader("Lokasi").setAutoWidth(true);
        grid.addComponentColumn(p -> scheduleLabel(p.nextWateringDate())).setHeader("Jadwal Siram").setAutoWidth(true);
        grid.addComponentColumn(p -> UiKit.statusBadge(p.healthStatus())).setHeader("Status").setAutoWidth(true);
        grid.addComponentColumn(p -> {
            Button water = iconButton(VaadinIcon.DROP, "Siram cepat", e -> quickWater(p));
            Button edit = iconButton(VaadinIcon.EDIT, "Edit tanaman", e -> openEditor(p));
            Button diag = iconButton(VaadinIcon.STETHOSCOPE, "Diagnosis daun AI",
                    e -> UI.getCurrent().navigate("diagnosis?plant=" + p.id()));
            Button del = iconButton(VaadinIcon.TRASH, "Hapus", e -> confirmDelete(p));
            del.addThemeVariants(ButtonVariant.LUMO_ERROR);
            return new HorizontalLayout(water, edit, diag, del);
        }).setHeader("Aksi").setAutoWidth(true);
    }

    private static Button iconButton(VaadinIcon icon, String tip, com.vaadin.flow.component.ComponentEventListener<com.vaadin.flow.component.ClickEvent<Button>> l) {
        Button b = new Button(icon.create(), l);
        b.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
        b.setTooltipText(tip);
        b.setAriaLabel(tip);
        return b;
    }

    private Span scheduleLabel(LocalDate next) {
        if (next == null) return new Span("Belum dijadwalkan");
        long days = ChronoUnit.DAYS.between(LocalDate.now(), next);
        String text = days == 0 ? "Hari ini" : days < 0 ? "Terlewat " + (-days) + " hari" : days + " hari lagi";
        Span s = new Span(next + " · " + text);
        s.getStyle().set("color", days < 0 ? "#B91C1C" : days == 0 ? "#92400E" : "#166534").set("font-weight", "600");
        return s;
    }

    private void quickWater(Plant p) {
        try {
            var user = AuthSession.current().orElseThrow();
            careLogs.record(user.id(), p.id(), CareLog.Type.WATERING, "Siram cepat dari dashboard", null);
            refresh();
            Notification n = Notification.show("Tanaman " + p.name() + " berhasil disiram");
            n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        } catch (RuntimeException ex) { Notification.show(ex.getMessage()); }
    }

    private void waterAllDue() {
        var user = AuthSession.current().orElseThrow();
        try {
            var due = GardenInsight.from(plantUseCase.list(user.id()), LocalDate.now()).dueToday();
            due.forEach(p -> careLogs.record(user.id(), p.id(), CareLog.Type.WATERING, "Siram sekaligus", null));
            Notification.show(due.size() + " tanaman berhasil disiram");
        } catch (RuntimeException ex) { Notification.show(ex.getMessage()); }
        refresh();
    }

    private void refresh() {
        var user = AuthSession.current().orElseThrow();
        List<Plant> all = plantUseCase.list(user.id());
        String q = search.getValue() == null ? "" : search.getValue().trim().toLowerCase(Locale.ROOT);
        grid.setItems(all.stream()
                .filter(p -> q.isEmpty() || p.name().toLowerCase(Locale.ROOT).contains(q) || p.species().toLowerCase(Locale.ROOT).contains(q))
                .filter(p -> status.getValue() == null || p.healthStatus() == status.getValue())
                .filter(p -> placement.getValue() == null || p.placement() == placement.getValue())
                .toList());
        insight.removeAll();
        insight.add(GardenPanel.build(GardenInsight.from(all, LocalDate.now()), this::waterAllDue));
        total.setText(String.valueOf(all.size()));
        healthy.setText(String.valueOf(all.stream().filter(p -> p.healthStatus() == Plant.HealthStatus.HEALTHY).count()));
        due.setText(String.valueOf(all.stream().filter(p -> p.nextWateringDate() != null && !p.nextWateringDate().isAfter(LocalDate.now())).count()));
        sick.setText(String.valueOf(all.stream().filter(p -> p.healthStatus() == Plant.HealthStatus.SICK || p.healthStatus() == Plant.HealthStatus.CRITICAL).count()));
    }

    private void openEditor(Plant existing) {
        var user = AuthSession.current().orElseThrow();
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(existing == null ? "Tambah Tanaman" : "Edit Tanaman");
        dialog.setWidth("min(480px, 95vw)");
        TextField name = new TextField("Nama");
        TextField species = new TextField("Spesies");
        ComboBox<Plant.Placement> place = new ComboBox<>("Lokasi");
        place.setItems(Plant.Placement.values());
        ComboBox<Plant.HealthStatus> health = new ComboBox<>("Status");
        health.setItems(Plant.HealthStatus.values());
        IntegerField interval = new IntegerField("Interval siram (hari)");
        DatePicker last = new DatePicker("Terakhir disiram");
        ImageUploadField upload = new ImageUploadField("Foto tanaman", existing == null ? null : existing.imagePath());
        if (existing != null) {
            name.setValue(existing.name());
            species.setValue(existing.species());
            place.setValue(existing.placement());
            health.setValue(existing.healthStatus());
            interval.setValue(existing.wateringIntervalDays());
            last.setValue(existing.lastWateredDate());
        }
        VerticalLayout form = new VerticalLayout(name, species, place, interval, last, health, upload);
        form.setPadding(false);
        dialog.add(form);
        Button save = new Button("Simpan", e -> {
            try {
                String path = upload.storeOrFallback(storage, existing == null ? null : existing.imagePath());
                Plant input = new Plant(existing == null ? null : existing.id(), user.id(), name.getValue(), species.getValue(),
                        place.getValue(), interval.getValue() == null ? 0 : interval.getValue(), last.getValue(),
                        null, health.getValue(), path, null);
                plantUseCase.save(user.id(), input);
                dialog.close();
                refresh();
                Notification.show("Tanaman tersimpan");
            } catch (RuntimeException ex) { Notification.show(ex.getMessage()); }
        });
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        dialog.getFooter().add(new Button("Batal", e -> dialog.close()), save);
        dialog.open();
    }

    private void confirmDelete(Plant plant) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Hapus tanaman?");
        dialog.setText("Tanaman \"" + plant.name() + "\" beserta riwayat perawatan dan diagnosisnya akan dihapus.");
        dialog.setCancelable(true);
        dialog.setCancelText("Batal");
        dialog.setConfirmText("Hapus");
        dialog.setConfirmButtonTheme("error primary");
        dialog.addConfirmListener(e -> {
            plantUseCase.delete(AuthSession.current().orElseThrow().id(), plant.id());
            refresh();
            Notification.show("Tanaman dihapus");
        });
        dialog.open();
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        AuthSession.guard(event);
        if (AuthSession.current().isPresent()) refresh();
    }
}
