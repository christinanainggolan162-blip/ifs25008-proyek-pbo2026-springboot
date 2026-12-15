package org.delcom.u11s25008springbootcampuscomplaint.framework.view;

import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.User;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.DomainException;
import org.delcom.u11s25008springbootcampuscomplaint.framework.auth.AdminOnly;
import org.delcom.u11s25008springbootcampuscomplaint.framework.auth.AuthSession;
import org.delcom.u11s25008springbootcampuscomplaint.usecase.UserUseCase;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** Daftar seluruh pengguna (khusus admin). */
@Route(value = "users", layout = MainLayout.class)
@PageTitle("Pengguna | Pengaduan Fasilitas Kampus")
public class UsersView extends VerticalLayout implements AdminOnly {

    public UsersView(UserUseCase users) {
        setSizeFull();
        add(new H2("Daftar Pengguna"));
        Grid<User> grid = new Grid<>();
        grid.addColumn(User::getId).setHeader("ID").setAutoWidth(true);
        grid.addColumn(User::getUsername).setHeader("Username");
        grid.addColumn(User::getName).setHeader("Nama");
        grid.addColumn(u -> u.getRole().name()).setHeader("Role");
        grid.setSizeFull();
        try {
            grid.setItems(users.listUsers(AuthSession.current()));
        } catch (DomainException ex) {
            Notifier.error(ex.getMessage());
        }
        add(grid);
    }
}
