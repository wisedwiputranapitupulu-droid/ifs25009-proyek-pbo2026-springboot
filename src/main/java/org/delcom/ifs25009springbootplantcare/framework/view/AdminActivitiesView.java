package org.delcom.ifs25009springbootplantcare.framework.view;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25009springbootplantcare.domain.entity.CareLog;
import org.delcom.ifs25009springbootplantcare.domain.entity.LeafDiagnosis;
import org.delcom.ifs25009springbootplantcare.framework.auth.AuthSession;
import org.delcom.ifs25009springbootplantcare.framework.view.component.UiKit;
import org.delcom.ifs25009springbootplantcare.usecase.CareLogUseCase;
import org.delcom.ifs25009springbootplantcare.usecase.LeafDiagnosisUseCase;

@Route(value = "user-movements", layout = MainLayout.class)
@com.vaadin.flow.router.PageTitle("Aktivitas Semua User | PlantCare AI")
public class AdminActivitiesView extends Div implements BeforeEnterObserver {
    private final CareLogUseCase logs;
    private final LeafDiagnosisUseCase diagnoses;

    public AdminActivitiesView(CareLogUseCase logs, LeafDiagnosisUseCase diagnoses) { this.logs = logs; this.diagnoses = diagnoses; }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        AuthSession.guardAdmin(event);
        if (AuthSession.current().isEmpty()) return;
        removeAll();
        Grid<CareLog> care = new Grid<>(CareLog.class, false);
        care.addColumn(CareLog::plantId).setHeader("Tanaman");
        care.addColumn(CareLog::userId).setHeader("User");
        care.addColumn(CareLog::activityType).setHeader("Aktivitas");
        care.addColumn(CareLog::createdAt).setHeader("Waktu");
        care.setItems(logs.findAll());
        care.setAllRowsVisible(true);
        Grid<LeafDiagnosis> diag = new Grid<>(LeafDiagnosis.class, false);
        diag.addColumn(LeafDiagnosis::plantId).setHeader("Tanaman");
        diag.addColumn(LeafDiagnosis::userId).setHeader("User");
        diag.addColumn(LeafDiagnosis::diseaseName).setHeader("Penyakit");
        diag.addComponentColumn(d -> UiKit.severityBadge(d.severity())).setHeader("Severity");
        diag.setItems(diagnoses.findAll());
        diag.setAllRowsVisible(true);
        add(UiKit.page(UiKit.header("Aktivitas Semua User", "Riwayat perawatan dan diagnosis (read-only)"),
                UiKit.card(new H3("Aktivitas Perawatan"), care), UiKit.card(new H3("Diagnosis Daun"), diag)));
    }
}
