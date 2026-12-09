package org.delcom.ifs25009springbootplantcare.framework.view;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import org.delcom.ifs25009springbootplantcare.domain.entity.User;
import org.delcom.ifs25009springbootplantcare.framework.auth.AuthSession;
import org.delcom.ifs25009springbootplantcare.framework.view.component.UiKit;

public class MainLayout extends AppLayout {
    public MainLayout() {
        var userOpt = AuthSession.current();
        if (userOpt.isEmpty()) return; // guard di tiap view akan mengarahkan ke /login
        User user = userOpt.get();

        Icon leaf = new Icon(VaadinIcon.DROP);
        leaf.setColor("#2D6A4F");
        H1 title = new H1("PlantCare AI");
        title.getStyle().set("font-size", "1.2rem").set("margin", "0").set("color", "#1B4332");

        Avatar avatar = new Avatar(user.fullName());
        if (user.photoPath() != null && !user.photoPath().isBlank()) avatar.setImage(user.photoPath());
        Span name = new Span(user.fullName());
        name.getStyle().set("font-weight", "600");
        name.addClassName("hide-mobile");
        Button logout = new Button("Keluar", new Icon(VaadinIcon.SIGN_OUT), e -> AuthSession.logout());
        logout.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        HorizontalLayout right = new HorizontalLayout(avatar, name, UiKit.roleBadge(user.role().name()), logout);
        right.setAlignItems(FlexComponent.Alignment.CENTER);
        Button night = new Button("Mode malam", VaadinIcon.MOON.create(), e -> e.getSource().getElement().executeJs(
                "const r=document.documentElement;const d=r.getAttribute('theme')!=='dark';"
                + "r.setAttribute('theme',d?'dark':'');localStorage.setItem('pc-dark',d?'1':'')"));
        night.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        night.getElement().executeJs("if(localStorage.getItem('pc-dark'))document.documentElement.setAttribute('theme','dark')");
        right.addComponentAsFirst(night);

        HorizontalLayout bar = new HorizontalLayout(leaf, title);
        bar.setAlignItems(FlexComponent.Alignment.CENTER);
        Div spacer = new Div();
        spacer.getStyle().set("flex", "1");
        HorizontalLayout nav = new HorizontalLayout(bar, spacer, right);
        nav.setWidthFull();
        nav.setAlignItems(FlexComponent.Alignment.CENTER);
        nav.getStyle().set("padding", "0 1rem");
        com.vaadin.flow.component.html.Header header = new com.vaadin.flow.component.html.Header(new DrawerToggle(), nav);
        header.getStyle().set("display", "flex").set("align-items", "center").set("width", "100%");
        addToNavbar(header);

        SideNav side = new SideNav();
        side.addItem(new SideNavItem("Dashboard Tanaman", "", VaadinIcon.DASHBOARD.create()));
        side.addItem(new SideNavItem("Catat Perawatan", "care-logs", VaadinIcon.CLIPBOARD_CHECK.create()));
        side.addItem(new SideNavItem("AI Diagnosis Daun", "diagnosis", VaadinIcon.STETHOSCOPE.create()));
        side.addItem(new SideNavItem("Profil Saya", "profile", VaadinIcon.USER.create()));
        if (user.role() == User.Role.ADMIN) {
            side.addItem(new SideNavItem("Daftar Pengguna", "users", VaadinIcon.USERS.create()));
            side.addItem(new SideNavItem("Aktivitas Semua User", "user-movements", VaadinIcon.LIST_OL.create()));
        }
        com.vaadin.flow.component.html.Nav sideNav = new com.vaadin.flow.component.html.Nav(side);
        sideNav.getElement().setAttribute("aria-label", "Menu utama");
        addToDrawer(sideNav);
    }

    @Override
    public void showRouterLayoutContent(com.vaadin.flow.component.HasElement content) {
        super.showRouterLayoutContent(content);
        if (content != null) {
            content.getElement().setAttribute("role", "main");
        }
    }
}
