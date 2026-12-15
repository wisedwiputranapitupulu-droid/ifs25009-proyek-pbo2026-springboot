package org.delcom.ifs25009springbootplantcare.framework.view.component;

import org.delcom.ifs25009springbootplantcare.adapter.presenter.GardenInsight;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.VaadinIcon;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class GardenPanel {
    private GardenPanel() {
    }

    public static Div build(GardenInsight insight, Runnable waterAll) {
        Div ring = new Div(new Span(String.valueOf(insight.score())));
        ring.addClassName("score-ring");
        ring.getStyle().set("--score", String.valueOf(insight.score()));
        Button water = new Button("Siram " + insight.dueToday().size() + " tanaman", VaadinIcon.DROP.create(),
                e -> waterAll.run());
        water.setEnabled(!insight.dueToday().isEmpty());
        Div score = new Div(new H3("Skor Kebun"), ring, new Paragraph(insight.mood()), water);
        score.addClassNames("plantcare-card", "score-card");

        Div days = new Div();
        days.addClassName("agenda");
        // Area yang bisa digulir harus dapat dijangkau keyboard dan punya nama.
        days.getElement().setAttribute("tabindex", "0");
        days.getElement().setAttribute("role", "group");
        days.getElement().setAttribute("aria-label", "Agenda siram 7 hari");
        var format = DateTimeFormatter.ofPattern("EEE d/M", Locale.forLanguageTag("id-ID"));
        for (var day : insight.agenda()) {
            Div column = new Div(new Span(day.date().format(format)));
            column.addClassName("agenda-day");
            if (!day.plants().isEmpty()) {
                column.addClassName("has-task");
            }
            day.plants().forEach(name -> column.add(new Div(new Span(name))));
            days.add(column);
        }
        Div agenda = new Div(new H3("Agenda siram 7 hari"), days);
        agenda.addClassName("plantcare-card");
        Div panel = new Div(score, agenda);
        panel.addClassName("insight-grid");
        return panel;
    }
}
