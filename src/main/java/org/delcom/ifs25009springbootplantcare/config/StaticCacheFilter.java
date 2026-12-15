package org.delcom.ifs25009springbootplantcare.config;

import java.io.IOException;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;

/**
 * Cache satu tahun untuk aset yang URL-nya berubah setiap isinya berubah:
 * bundel ber-hash di /VAADIN/build/ dan skrip push yang memakai parameter versi.
 */
@Component
public class StaticCacheFilter extends OncePerRequestFilter {

    static final String LONG_CACHE = "public, max-age=31536000, immutable";
    private static final String CACHE_CONTROL = "Cache-Control";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (!isVersioned(request)) {
            chain.doFilter(request, response);
            return;
        }
        response.setHeader(CACHE_CONTROL, LONG_CACHE);
        // Servlet Vaadin menimpa header ini (1 jam), jadi penimpaan diabaikan.
        chain.doFilter(request, new HttpServletResponseWrapper(response) {
            @Override
            public void setHeader(String name, String value) {
                if (!CACHE_CONTROL.equalsIgnoreCase(name)) super.setHeader(name, value);
            }

            @Override
            public void addHeader(String name, String value) {
                if (!CACHE_CONTROL.equalsIgnoreCase(name)) super.addHeader(name, value);
            }

            @Override
            public void sendError(int status) throws IOException {
                // Jangan simpan respons gagal (mis. 404 saat deploy) selama setahun.
                super.setHeader(CACHE_CONTROL, "no-store");
                super.sendError(status);
            }

            @Override
            public void sendError(int status, String message) throws IOException {
                super.setHeader(CACHE_CONTROL, "no-store");
                super.sendError(status, message);
            }
        });
    }

    private static boolean isVersioned(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return path.startsWith("/VAADIN/build/")
                || (path.startsWith("/VAADIN/static/push/") && request.getParameter("v") != null);
    }
}
