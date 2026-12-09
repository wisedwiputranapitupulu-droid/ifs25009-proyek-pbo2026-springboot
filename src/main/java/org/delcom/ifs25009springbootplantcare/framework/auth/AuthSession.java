package org.delcom.ifs25009springbootplantcare.framework.auth;

import java.util.Optional;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.server.VaadinSession;
import com.vaadin.flow.server.VaadinService;
import jakarta.servlet.http.Cookie;

import org.delcom.ifs25009springbootplantcare.domain.entity.User;

public final class AuthSession {
    public static final String LOGGED_OUT_KEY = "plantcare.logged_out";
    private static final String SESSION_USER = "plantcare.user";

    private AuthSession() {}

    public static Optional<User> current() {
        VaadinSession session = VaadinSession.getCurrent();
        return session == null ? Optional.empty()
                : Optional.ofNullable((User) session.getAttribute(SESSION_USER));
    }

    public static void login(User user) {
        VaadinSession.getCurrent().setAttribute(SESSION_USER, user);
    }

    public static void logout() {
        VaadinSession.getCurrent().setAttribute(SESSION_USER, null);
        VaadinSession.getCurrent().setAttribute(LOGGED_OUT_KEY, true);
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
