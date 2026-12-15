package org.delcom.ifs25009springbootplantcare.framework.auth;

import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.jsoup.nodes.DataNode;
import org.springframework.stereotype.Component;

/** Menetapkan bahasa dokumen dan landmark (aksesibilitas) pada halaman awal. */
@Component
public class PageSetup implements VaadinServiceInitListener {
    /**
     * Indikator koneksi dibuat Vaadin di luar semua landmark (langsung di body),
     * sehingga dijadikan landmark "region" bernama begitu elemennya muncul.
     */
    private static final String LANDMARK_SCRIPT = """
            (function () {
              function apply() {
                var el = document.querySelector('vaadin-connection-indicator');
                if (!el) return false;
                el.setAttribute('role', 'region');
                el.setAttribute('aria-label', 'Status koneksi');
                return true;
              }
              if (!apply()) {
                new MutationObserver(function (_, observer) {
                  if (apply()) observer.disconnect();
                }).observe(document.documentElement, { childList: true, subtree: true });
              }
            })();
            """;

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.addIndexHtmlRequestListener(response -> {
            var document = response.getDocument();
            document.select("html").attr("lang", "id");
            document.body().appendElement("script").appendChild(new DataNode(LANDMARK_SCRIPT));
        });
    }
}
