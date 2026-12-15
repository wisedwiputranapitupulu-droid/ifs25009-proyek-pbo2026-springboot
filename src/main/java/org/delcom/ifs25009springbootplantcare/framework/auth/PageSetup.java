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
    private static final String BOOT_CONTENT = """
            <main id="pc-boot" style="position:fixed;inset:0;display:grid;place-content:center;text-align:center">
              <h1>PlantCare AI</h1>
              <p>Memuat aplikasi…</p>
            </main>
            """;

    /** Menghapus konten sementara begitu tampilan asli muncul, agar main dan H1 tidak ganda. */
    private static final String BOOT_CLEANUP_SCRIPT = """
            (function () {
              var boot = document.getElementById('pc-boot');
              function done() {
                var real = Array.prototype.some.call(document.querySelectorAll('h1, [role="main"]'),
                    function (el) { return !boot.contains(el); });
                if (real) boot.remove();
                return real;
              }
              var observer = new MutationObserver(function () { if (done()) observer.disconnect(); });
              observer.observe(document.documentElement, { childList: true, subtree: true, attributes: true });
              setTimeout(function () { boot.remove(); observer.disconnect(); }, 15000);
            })();
            """;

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
            if (document.title().isBlank()) {
                document.title("PlantCare AI");
            }
            document.body().prepend(BOOT_CONTENT);
            document.body().appendElement("script").appendChild(new DataNode(BOOT_CLEANUP_SCRIPT));
            document.body().appendElement("script").appendChild(new DataNode(LANDMARK_SCRIPT));
        });
    }
}