package org.delcom.ifs25009springbootplantcare.framework.view.component;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import org.delcom.ifs25009springbootplantcare.domain.entity.AiRecommendationItem;
import org.delcom.ifs25009springbootplantcare.domain.entity.Plant;
import org.delcom.ifs25009springbootplantcare.framework.view.ImagePreviewDialog;

public final class UiKit {
    private UiKit() {}

    public static Component thumbnail(String path, String title) {
        if (path == null || path.isBlank()) {
            Div box = new Div(new Icon(VaadinIcon.DROP));
            box.addClassName("thumb-placeholder");
            return box;
        }
        Image img = new Image(path, title == null ? "Foto" : title);
        img.addClassName("plant-thumbnail");
        img.addClickListener(e -> new ImagePreviewDialog(title, path).open());
        return img;
    }

    public static Span statusBadge(Plant.HealthStatus s) {
        Span b = new Span(s.name());
        b.addClassNames("status-badge", switch (s) {
            case HEALTHY -> "badge-healthy";
            case NEEDS_WATER -> "badge-needs-water";
            case SICK -> "badge-sick";
            case CRITICAL -> "badge-critical";
        });
        return b;
    }

    public static Span severityBadge(AiRecommendationItem.Severity s) {
        Span b = new Span(s.name());
        b.addClassNames("status-badge", switch (s) {
            case HEALTHY -> "badge-healthy";
            case LOW -> "badge-needs-water";
            case MODERATE, HIGH -> "badge-sick";
            case CRITICAL -> "badge-critical";
        });
        return b;
    }

    public static Span roleBadge(String role) {
        Span b = new Span(role);
        b.addClassNames("status-badge", "ADMIN".equals(role) ? "badge-role-admin" : "badge-role-user");
        return b;
    }

    public static Div header(String title, String subtitle, Component... actions) {
        Div left = new Div();
        H2 h = new H2(title);
        Span sub = new Span(subtitle);
        sub.addClassName("muted");
        left.add(h, sub);
        Div right = new Div(actions);
        right.getStyle().set("display", "flex").set("gap", ".5rem").set("flex-wrap", "wrap");
        Div header = new Div(left, right);
        header.addClassName("page-header");
        return header;
    }

    public static Div kpi(VaadinIcon icon, String variant, Span value, String label) {
        Icon i = new Icon(icon);
        Div wrap = new Div(i);
        wrap.addClassName("kpi-icon-wrapper");
        if (!variant.isEmpty()) wrap.addClassName(variant);
        value.addClassName("kpi-value");
        Span l = new Span(label);
        l.addClassName("muted");
        Div text = new Div(value, l);
        Div card = new Div(wrap, text);
        card.addClassNames("plantcare-card", "kpi-card");
        return card;
    }

    public static Div card(Component... children) {
        Div d = new Div(children);
        d.addClassName("plantcare-card");
        return d;
    }

    public static Div page(Component... children) {
        Div d = new Div(children);
        d.addClassName("page");
        return d;
    }
}
