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

@Route("login")
@AnonymousAllowed
@com.vaadin.flow.router.PageTitle("Masuk | PlantCare AI")
public class LoginView extends Div implements BeforeEnterObserver {
    public LoginView(AuthUseCase auth) {
        getElement().setAttribute("role", "main");
        addClassName("login-bg");
        TextField username = new TextField("Username");
        username.getElement().executeJs("this.querySelector('input')?.setAttribute('id','login-username')");
        PasswordField password = new PasswordField("Password");
        password.getElement().executeJs("this.querySelector('input')?.setAttribute('id','login-password')");
        Button submit = new Button("Masuk", e -> {
            try {
                AuthSession.login(auth.login(username.getValue(), password.getValue()));
                AuthSession.setLoggedOutCookie(false);
                UI.getCurrent().navigate("");
            } catch (RuntimeException ex) {
                Notification.show(ex.getMessage(), 3000, Notification.Position.MIDDLE);
            }
        });
        submit.setId("login-submit");
        submit.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        submit.setWidthFull();
        Icon leaf = new Icon(VaadinIcon.DROP);
        leaf.setSize("64px");
        leaf.setColor("#2D6A4F");
        Button register = new Button("Daftar akun baru", e -> UI.getCurrent().navigate("register"));
        register.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        Div card = new Div(leaf, new H1("PlantCare AI"), username, password, submit, register);
        card.addClassNames("plantcare-card", "login-card");
        add(card);
    }
    @Override public void beforeEnter(BeforeEnterEvent event) { AuthSession.guard(event); }
}
