package org.delcom.ifs25009springbootplantcare.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import org.delcom.ifs25009springbootplantcare.framework.auth.AuthSession;
import org.delcom.ifs25009springbootplantcare.usecase.AuthUseCase;

@Route("register")
@AnonymousAllowed
@com.vaadin.flow.router.PageTitle("Daftar Akun | PlantCare AI")
public class RegisterView extends Div implements BeforeEnterObserver {
    public RegisterView(AuthUseCase auth) {
        getElement().setAttribute("role", "main");
        addClassName("login-bg");
        TextField username = new TextField("Username");
        TextField fullName = new TextField("Nama lengkap");
        PasswordField password = new PasswordField("Password");
        Button register = new Button("Daftar", e -> {
            try {
                AuthSession.login(auth.register(username.getValue(), password.getValue(), fullName.getValue()));
                UI.getCurrent().navigate("");
            } catch (RuntimeException ex) {
                Notification.show(ex.getMessage(), 3000, Notification.Position.MIDDLE);
            }
        });
        register.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        register.setWidthFull();
        Icon leaf = new Icon(VaadinIcon.DROP);
        leaf.setSize("64px");
        leaf.setColor("#2D6A4F");
        Button back = new Button("Ke halaman masuk", e -> UI.getCurrent().navigate("login"));
        back.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        Div card = new Div(leaf, new H1("Daftar PlantCare"), username, fullName, password, register, back);
        card.addClassNames("plantcare-card", "login-card");
        add(card);
    }
    @Override public void beforeEnter(BeforeEnterEvent event) { AuthSession.guard(event); }
}
