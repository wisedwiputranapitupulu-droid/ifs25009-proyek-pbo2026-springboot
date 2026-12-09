package org.delcom.ifs25009springbootplantcare.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;

public class ImagePreviewDialog extends Dialog {
    private double zoom = 1.0;

    public ImagePreviewDialog(String src) { this("Pratinjau Gambar", src); }

    public ImagePreviewDialog(String title, String src) {
        setHeaderTitle(title == null || title.isBlank() ? "Pratinjau Gambar" : title);
        setWidth("min(720px, 95vw)");
        Image image = new Image(src == null || src.isBlank() ? "/icons/plant-placeholder.svg" : src, "Preview");
        Div box = new Div(image);
        box.addClassName("zoom-box");
        Button toggle = new Button("Zoom 1.0x / 1.8x");
        toggle.addClickListener(e -> {
            zoom = zoom == 1.0 ? 1.8 : 1.0;
            image.getStyle().set("transform", "scale(" + zoom + ")");
            image.getStyle().set("margin-bottom", zoom == 1.0 ? "0" : "80%");
        });
        Button close = new Button(new Icon(VaadinIcon.CLOSE), e -> close());
        close.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        close.setAriaLabel("Tutup");
        getHeader().add(close);
        add(box);
        getFooter().add(toggle);
    }
}
