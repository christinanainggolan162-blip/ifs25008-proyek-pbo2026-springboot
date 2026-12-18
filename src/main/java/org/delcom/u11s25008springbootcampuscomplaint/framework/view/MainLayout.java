package org.delcom.u11s25008springbootcampuscomplaint.framework.view;

import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.User;
import org.delcom.u11s25008springbootcampuscomplaint.framework.auth.AuthSession;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;

/** Kerangka halaman setelah login: header, menu samping, tombol keluar. */
public class MainLayout extends AppLayout {

    public MainLayout() {
        User user = AuthSession.current();

        H1 title = new H1("Pengaduan Fasilitas Kampus");
        title.getStyle().set("font-size", "var(--lumo-font-size-l)").set("margin", "0");

        Span who = new Span(user == null ? "" : user.getName() + " (" + user.getRole() + ")");
        Button logout = new Button("Keluar", VaadinIcon.SIGN_OUT.create(), e -> AuthSession.logout());

        Image logo = new Image("/icons/icon.svg", "Logo");
        logo.setHeight("28px");

        DrawerToggle toggle = new DrawerToggle();
        toggle.setAriaLabel("Buka menu navigasi");

        HorizontalLayout header = new HorizontalLayout(toggle, logo, title, who, logout);
        header.setWidthFull();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.expand(title);
        header.getStyle().set("padding-right", "var(--lumo-space-m)");
        addToNavbar(header);

        SideNav nav = new SideNav();
        nav.addItem(new SideNavItem("Pengaduan", ComplaintView.class, VaadinIcon.CLIPBOARD_TEXT.create()));
        if (user != null && user.isAdmin()) {
            nav.addItem(new SideNavItem("Dashboard", DashboardView.class, VaadinIcon.CHART.create()));
            nav.addItem(new SideNavItem("Pengguna", UsersView.class, VaadinIcon.USERS.create()));
            nav.addItem(new SideNavItem("Pengaduan Pengguna", UserComplaintsView.class, VaadinIcon.CLIPBOARD_USER.create()));
        }
        nav.addItem(new SideNavItem("Profil", ProfileView.class, VaadinIcon.USER.create()));
        addToDrawer(nav);
    }
}