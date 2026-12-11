package org.delcom.ifs25009springbootplantcare.framework.auth;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import com.vaadin.flow.server.VaadinRequest;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.server.VaadinService;
import jakarta.servlet.http.Cookie;

import org.delcom.ifs25009springbootplantcare.domain.entity.User;

public final class AuthSession {
    public static final String LOGGED_OUT_KEY = "plantcare.logged_out";
    private static final String SESSION_USER = "plantcare.user";

    private static final String REMEMBER_COOKIE = "plantcare.remember";
    private static final String FALLBACK_SECRET = UUID.randomUUID().toString();
    private static final AtomicReference<Function<Integer, Optional<User>>> USER_LOOKUP =
            new AtomicReference<>(id -> Optional.empty());

    private AuthSession() {}

    public static void setUserLookup(Function<Integer, Optional<User>> lookup) {
        USER_LOOKUP.set(lookup);
    }

    private static String secret() {
        String value = System.getenv("REMEMBER_SECRET");
        if (value == null) value = System.getProperty("REMEMBER_SECRET");
        if (value == null) value = System.getenv("ROOT_PASSWORD");
        if (value == null) value = System.getProperty("ROOT_PASSWORD");
        return value == null || value.isBlank() ? FALLBACK_SECRET : value + "|plantcare";
    }

    private static String sign(int userId) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret().getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(Integer.toString(userId).getBytes(StandardCharsets.UTF_8)));
        } catch (java.security.GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Mengembalikan login dari cookie bertanda tangan bila sesi baru (mis. browser lain / sesi kedaluwarsa). */
    private static Optional<User> restoreFromCookie(VaadinSession session) {
        VaadinRequest request = VaadinRequest.getCurrent();
        if (request == null || request.getCookies() == null || session.getAttribute(LOGGED_OUT_KEY) != null) {
            return Optional.empty();
        }
        return Arrays.stream(request.getCookies()).filter(c -> REMEMBER_COOKIE.equals(c.getName()))
                .map(Cookie::getValue).filter(v -> v.contains(".")).findFirst().flatMap(v -> {
                    String[] parts = v.split("\\.", 2);
                    try {
                        int id = Integer.parseInt(parts[0]);
                        if (!java.security.MessageDigest.isEqual(sign(id).getBytes(StandardCharsets.UTF_8),
                                parts[1].getBytes(StandardCharsets.UTF_8))) {
                            return Optional.<User>empty();
                        }
                        return USER_LOOKUP.get().apply(id);
                    } catch (NumberFormatException e) {
                        return Optional.<User>empty();
                    }
                }).map(user -> {
                    session.setAttribute(SESSION_USER, user);
                    return user;
                });
    }

    private static void writeRememberCookie(String value, int maxAge) {
        var response = VaadinService.getCurrentResponse();
        if (response != null) {
            Cookie cookie = new Cookie(REMEMBER_COOKIE, value);
            cookie.setPath("/");
            cookie.setHttpOnly(true);
            cookie.setMaxAge(maxAge);
            response.addCookie(cookie);
        }
    }

    public static Optional<User> current() {
        VaadinSession session = VaadinSession.getCurrent();
        if (session == null) {
            return Optional.empty();
        }
        User user = (User) session.getAttribute(SESSION_USER);
        return user != null ? Optional.of(user) : restoreFromCookie(session);
    }

    public static void login(User user) {
        VaadinSession.getCurrent().setAttribute(SESSION_USER, user);
        VaadinSession.getCurrent().setAttribute(LOGGED_OUT_KEY, null);
        writeRememberCookie(user.id() + "." + sign(user.id()), 60 * 60 * 24 * 7);
    }

    public static void logout() {
        VaadinSession.getCurrent().setAttribute(SESSION_USER, null);
        VaadinSession.getCurrent().setAttribute(LOGGED_OUT_KEY, true);
        writeRememberCookie("", 0);
        UI.getCurrent().getPage().setLocation("/login");
    }

    public static void guard(BeforeEnterEvent event) {
        var user = current();
        String route = event.getLocation().getPath();
        if (user.isEmpty() && !route.equals("login") && !route.equals("register")) {
            event.rerouteTo("login");
        } else if (user.isPresent() && (route.equals("login") || route.equals("register"))) {
            event.rerouteTo("");
        }
    }

    public static void guardAdmin(BeforeEnterEvent event) {
        guard(event);
        if (current().filter(u -> u.role() == User.Role.ADMIN).isEmpty()) {
            event.rerouteTo("");
        }
    }

    public static void setLoggedOutCookie(boolean loggedOut) {
        Cookie cookie = new Cookie(LOGGED_OUT_KEY, Boolean.toString(loggedOut));
        cookie.setPath("/");
        cookie.setMaxAge(loggedOut ? 60 * 60 * 24 : 0);
        VaadinService.getCurrentResponse().addCookie(cookie);
    }
}