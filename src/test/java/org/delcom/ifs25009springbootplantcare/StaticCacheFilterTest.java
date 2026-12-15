package org.delcom.ifs25009springbootplantcare;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.IOException;

import org.delcom.ifs25009springbootplantcare.config.StaticCacheFilter;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletResponse;

class StaticCacheFilterTest {

    private static final String LONG_CACHE = "public, max-age=31536000, immutable";

    private MockHttpServletResponse run(String uri, String version, FilterChain chain)
            throws ServletException, IOException {
        var request = new MockHttpServletRequest("GET", uri);
        if (version != null) request.addParameter("v", version);
        var response = new MockHttpServletResponse();
        new StaticCacheFilter().doFilter(request, response, chain);
        return response;
    }

    private final FilterChain oneHour = (req, res) -> {
        var http = (HttpServletResponse) res;
        http.setHeader("Cache-Control", "max-age=3600");
        http.addHeader("cache-control", "max-age=3600");
        http.setHeader("X-Other", "a");
        http.addHeader("X-More", "b");
    };

    @Test
    void asetBerversiDiCacheLama() throws Exception {
        var build = run("/VAADIN/build/app-abc.js", null, oneHour);
        assertEquals(LONG_CACHE, build.getHeader("Cache-Control"));
        assertEquals("a", build.getHeader("X-Other"));
        assertEquals("b", build.getHeader("X-More"));
        assertEquals(LONG_CACHE, run("/VAADIN/static/push/vaadinPush-min.js", "1", oneHour).getHeader("Cache-Control"));
    }

    @Test
    void halamanLainTidakDiubah() throws Exception {
        assertNull(run("/login", null, new MockFilterChain()).getHeader("Cache-Control"));
        assertEquals("max-age=3600",
                run("/VAADIN/static/push/vaadinPush-min.js", null, oneHour).getHeaders("Cache-Control").get(0));
    }

    @Test
    void responsGagalTidakDisimpan() throws Exception {
        var plain = run("/VAADIN/build/hilang.js", null, (req, res) -> ((HttpServletResponse) res).sendError(404));
        assertEquals("no-store", plain.getHeader("Cache-Control"));
        var withMessage = run("/VAADIN/build/hilang.js", null,
                (req, res) -> ((HttpServletResponse) res).sendError(404, "tidak ada"));
        assertEquals("no-store", withMessage.getHeader("Cache-Control"));
    }
}
