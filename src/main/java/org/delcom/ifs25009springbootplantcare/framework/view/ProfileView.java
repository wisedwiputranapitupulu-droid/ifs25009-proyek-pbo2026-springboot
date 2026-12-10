package org.delcom.ifs25009springbootplantcare.framework.view;

import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25009springbootplantcare.domain.port.IFileStorage;
import org.delcom.ifs25009springbootplantcare.framework.auth.AuthSession;
import org.delcom.ifs25009springbootplantcare.framework.view.component.ImageUploadField;
import org.delcom.ifs25009springbootplantcare.framework.view.component.UiKit;
import org.delcom.ifs25009springbootplantcare.usecase.UserUseCase;

@Route(value = "profile", layout = MainLayout.class)
@com.vaadin.flow.router.PageTitle("Profil Saya | PlantCare AI")
public class ProfileView extends Div implements BeforeEnterObserver {
    private final UserUseCase users;
    private final IFileStorage storage;

    public ProfileView(UserUseCase users, IFileStorage storage) { this.users = users; this.storage = storage; }

    private void build() {
        removeAll();
        var user = AuthSession.current().orElseThrow();
        Avatar avatar = new Avatar(user.fullName());
        avatar.setHeight("96px"); avatar.setWidth("96px");
        boolean hasPhoto = user.photoPath() != null && !user.photoPath().isBlank();
        if (hasPhoto) {
            avatar.setImage(user.photoPath());
            avatar.getStyle().set("cursor", "pointer");
            avatar.getElement().addEventListener("click", e -> new ImagePreviewDialog("Foto Profil", user.photoPath()).open());
        }
        TextField fullName = new TextField("Nama lengkap", user.fullName(), "");
        fullName.setWidthFull();
        PasswordField password = new PasswordField("Password baru (minimal 8 karakter, kosongkan jika tidak diganti)");
        password.setWidthFull();
        ImageUploadField photo = new ImageUploadField("Foto profil", null);
        Button save = new Button("Simpan", e -> {
            try {
                String path = photo.storeOrFallback(storage, user.photoPath());
                var updated = users.updateProfile(user.id(), fullName.getValue(),
                        password.getValue().isBlank() ? null : password.getValue(), path);
                AuthSession.login(updated);
                Notification.show("Profil tersimpan");
                getUI().ifPresent(ui -> ui.getPage().reload());
            } catch (RuntimeException ex) { Notification.show(ex.getMessage()); }
        });
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        VerticalLayout form = new VerticalLayout(avatar, UiKit.roleBadge(user.role().name()), fullName, photo, password, save);
        form.setPadding(false);
        form.setMaxWidth("480px");
        add(UiKit.page(UiKit.header("Profil Saya", "Perbarui nama, foto, dan password"), UiKit.card(form)));
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        AuthSession.guard(event);
        if (AuthSession.current().isPresent()) build();
    }
}
