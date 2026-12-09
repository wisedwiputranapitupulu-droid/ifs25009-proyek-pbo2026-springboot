package org.delcom.ifs25009springbootplantcare.framework.auth;

import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.springframework.stereotype.Component;

/** Menetapkan bahasa dokumen (aksesibilitas) pada halaman awal. */
@Component
public class PageSetup implements VaadinServiceInitListener {
    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.addIndexHtmlRequestListener(response -> response.getDocument().select("html").attr("lang", "id"));
    }
}
