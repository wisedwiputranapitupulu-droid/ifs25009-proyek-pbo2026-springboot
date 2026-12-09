package org.delcom.ifs25009springbootplantcare.framework.view;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25009springbootplantcare.domain.entity.User;
import org.delcom.ifs25009springbootplantcare.framework.auth.AuthSession;
import org.delcom.ifs25009springbootplantcare.framework.view.component.UiKit;
import org.delcom.ifs25009springbootplantcare.usecase.UserUseCase;

@Route(value = "users", layout = MainLayout.class)
@com.vaadin.flow.router.PageTitle("Daftar Pengguna | PlantCare AI")
public class AdminUsersView extends Div implements BeforeEnterObserver {
    private final UserUseCase users;

    public AdminUsersView(UserUseCase users) { this.users = users; }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        AuthSession.guardAdmin(event);
        if (AuthSession.current().isEmpty()) return;
        removeAll();
        Grid<User> grid = new Grid<>(User.class, false);
        grid.addColumn(User::username).setHeader("Username");
        grid.addColumn(User::fullName).setHeader("Nama");
        grid.addComponentColumn(u -> UiKit.roleBadge(u.role().name())).setHeader("Role");
        grid.setItems(users.findAll());
        grid.setAllRowsVisible(true);
        add(UiKit.page(UiKit.header("Daftar Pengguna", "Seluruh akun terdaftar (hanya ADMIN)"), UiKit.card(grid)));
    }
}
