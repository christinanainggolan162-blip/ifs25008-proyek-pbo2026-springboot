package org.delcom.u11s25008springbootcampuscomplaint.framework.view;

import org.delcom.u11s25008springbootcampuscomplaint.adapter.presenter.ComplaintPresenter;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Complaint;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.User;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.DomainException;
import org.delcom.u11s25008springbootcampuscomplaint.framework.auth.AdminOnly;
import org.delcom.u11s25008springbootcampuscomplaint.framework.auth.AuthSession;
import org.delcom.u11s25008springbootcampuscomplaint.usecase.ComplaintUseCase;
import org.delcom.u11s25008springbootcampuscomplaint.usecase.UserUseCase;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.List;

/** Admin: melihat pengaduan milik pengguna lain (read-only, tanpa tombol ubah/hapus). */
@Route(value = "user-complaints", layout = MainLayout.class)
@PageTitle("Pengaduan Pengguna | Pengaduan Fasilitas Kampus")
public class UserComplaintsView extends VerticalLayout implements AdminOnly {

    public UserComplaintsView(UserUseCase users, ComplaintUseCase complaints, ComplaintPresenter presenter) {
        User admin = AuthSession.current();
        setSizeFull();
        add(new H2("Pengaduan per Pengguna (read-only)"));

        ComboBox<User> picker = new ComboBox<>("Pilih pengguna");
        picker.setItemLabelGenerator(u -> u.getName() + " (" + u.getUsername() + ")");
        picker.setWidth("360px");

        Grid<Complaint> grid = new Grid<>();
        grid.addColumn(Complaint::getId).setHeader("ID").setAutoWidth(true);
        grid.addColumn(Complaint::getTitle).setHeader("Judul").setFlexGrow(2);
        grid.addColumn(presenter::location).setHeader("Lokasi").setAutoWidth(true);
        grid.addColumn(c -> c.getCategory().getLabel()).setHeader("Kategori").setAutoWidth(true);
        grid.addComponentColumn(c -> Badges.urgency(c.getUrgency())).setHeader("Urgensi").setAutoWidth(true);
        grid.addComponentColumn(c -> Badges.status(c.getStatus())).setHeader("Status").setAutoWidth(true);
        grid.addColumn(c -> presenter.date(c.getCreatedAt())).setHeader("Dibuat").setAutoWidth(true);
        grid.setSizeFull();

        try {
            List<User> all = users.listUsers(admin);
            picker.setItems(all);
        } catch (DomainException ex) {
            Notifier.error(ex.getMessage());
        }
        picker.addValueChangeListener(e -> {
            if (e.getValue() == null) {
                grid.setItems(List.of());
                return;
            }
            try {
                grid.setItems(complaints.listByUser(admin, e.getValue().getId()));
            } catch (DomainException ex) {
                Notifier.error(ex.getMessage());
            }
        });
        add(picker, grid);
    }
}
