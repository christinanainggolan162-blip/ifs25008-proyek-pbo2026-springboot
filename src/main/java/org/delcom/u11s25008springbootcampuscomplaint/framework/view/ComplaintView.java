package org.delcom.u11s25008springbootcampuscomplaint.framework.view;

import org.delcom.u11s25008springbootcampuscomplaint.adapter.presenter.ComplaintPresenter;
import org.delcom.u11s25008springbootcampuscomplaint.adapter.storage.FileStorage;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Complaint;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.ComplaintStats;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.ComplaintStatus;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.SortOption;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.User;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.DomainException;
import org.delcom.u11s25008springbootcampuscomplaint.framework.auth.AuthSession;
import org.delcom.u11s25008springbootcampuscomplaint.usecase.AiAssistantUseCase;
import org.delcom.u11s25008springbootcampuscomplaint.usecase.ComplaintUseCase;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** Dashboard utama (/): kartu ringkasan + tabel pengaduan. USER melihat miliknya, ADMIN melihat semua. */
@Route(value = "", layout = MainLayout.class)
@PageTitle("Pengaduan | Pengaduan Fasilitas Kampus")
public class ComplaintView extends VerticalLayout {

    private final User user = AuthSession.current();
    private final ComplaintUseCase complaints;
    private final AiAssistantUseCase ai;
    private final ComplaintPresenter presenter;
    private final FileStorage storage;

    private final HorizontalLayout cards = new HorizontalLayout();
    private final Grid<Complaint> grid = new Grid<>();
    private final TextField search = new TextField();
    private final ComboBox<SortOption> sort = new ComboBox<>();
    private final ComboBox<ComplaintStatus> statusFilter = new ComboBox<>();

    public ComplaintView(ComplaintUseCase complaints, AiAssistantUseCase ai,
                         ComplaintPresenter presenter, FileStorage storage) {
        this.complaints = complaints;
        this.ai = ai;
        this.presenter = presenter;
        this.storage = storage;

        setSizeFull();
        cards.setWidthFull();
        cards.getStyle().set("flex-wrap", "wrap");
        add(new H2(user.isAdmin() ? "Semua Pengaduan" : "Pengaduan Saya"), cards, buildToolbar(), buildGrid());
        refresh();
    }

    private HorizontalLayout buildToolbar() {
        search.setLabel("Cari");
        search.setPlaceholder("Cari judul / gedung / ruangan");
        search.setPrefixComponent(VaadinIcon.SEARCH.create());
        search.setClearButtonVisible(true);
        search.setValueChangeMode(ValueChangeMode.LAZY);
        search.addValueChangeListener(e -> refresh());

        statusFilter.setLabel("Status");
        statusFilter.setPlaceholder("Semua status");
        statusFilter.setItems(ComplaintStatus.values());
        statusFilter.setItemLabelGenerator(ComplaintStatus::getLabel);
        statusFilter.setClearButtonVisible(true);
        statusFilter.addValueChangeListener(e -> refresh());

        sort.setLabel("Urutkan");
        sort.setItems(SortOption.values());
        sort.setItemLabelGenerator(SortOption::getLabel);
        sort.setValue(SortOption.NEWEST);
        sort.setAllowCustomValue(false);
        sort.addValueChangeListener(e -> refresh());

        Button create = new Button("Buat Pengaduan", VaadinIcon.PLUS.create(),
                e -> new ComplaintFormDialog(user, null, complaints, ai, storage, this::refresh).open());
        create.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button generate = new Button("Generate AI", VaadinIcon.MAGIC.create(),
                e -> new GenerateAiDialog(user, ai, complaints, this::refresh).open());

        HorizontalLayout bar = new HorizontalLayout(search, statusFilter, sort, create, generate);
        bar.setAlignItems(FlexComponent.Alignment.END);
        bar.setWidthFull();
        return bar;
    }

    private Grid<Complaint> buildGrid() {
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);
        grid.addColumn(Complaint::getId).setHeader("ID").setAutoWidth(true).setSortable(true);
        grid.addComponentColumn(ComplaintView::photoCell).setHeader("Foto").setAutoWidth(true);
        grid.addColumn(Complaint::getTitle).setHeader("Judul").setFlexGrow(2).setSortable(true);
        grid.addColumn(presenter::location).setHeader("Lokasi").setAutoWidth(true);
        grid.addColumn(c -> c.getCategory().getLabel()).setHeader("Kategori").setAutoWidth(true);
        grid.addComponentColumn(c -> Badges.urgency(c.getUrgency())).setHeader("Urgensi").setAutoWidth(true);
        grid.addComponentColumn(c -> Badges.status(c.getStatus())).setHeader("Status").setAutoWidth(true);
        if (user.isAdmin()) {
            grid.addColumn(c -> complaints.reporterName(c.getUserId())).setHeader("Pelapor").setAutoWidth(true);
        }
        grid.addColumn(c -> presenter.date(c.getCreatedAt())).setHeader("Dibuat").setAutoWidth(true);
        grid.addComponentColumn(c -> {
            Button detail = new Button("Detail", VaadinIcon.EYE.create(), e -> openDetail(c));
            detail.addThemeVariants(ButtonVariant.LUMO_SMALL);
            Button edit = new Button(VaadinIcon.EDIT.create(),
                    e -> new ComplaintFormDialog(user, c, complaints, ai, storage, this::refresh).open());
            edit.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
            edit.setAriaLabel("Ubah");
            Button delete = new Button(VaadinIcon.TRASH.create(), e -> confirmDelete(c));
            delete.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
            delete.setAriaLabel("Hapus");
            return new HorizontalLayout(detail, edit, delete);
        }).setHeader("Aksi").setAutoWidth(true);
        grid.addItemDoubleClickListener(e -> openDetail(e.getItem()));
        grid.setSizeFull();
        return grid;
    }

    private void openDetail(Complaint c) {
        new ComplaintDetailDialog(user, c.getId(), complaints, ai, presenter, this::refresh).open();
    }

    private void confirmDelete(Complaint c) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Hapus pengaduan?");
        dialog.setText("Pengaduan \"" + c.getTitle() + "\" akan dihapus permanen.");
        dialog.setCancelable(true);
        dialog.setCancelText("Batal");
        dialog.setConfirmText("Hapus");
        dialog.setConfirmButtonTheme("error primary");
        dialog.addConfirmListener(e -> {
            try {
                complaints.delete(user, c.getId());
                if (c.getPhotoPath() != null) {
                    storage.delete(c.getPhotoPath());
                }
                Notifier.success("Pengaduan dihapus");
                refresh();
            } catch (DomainException ex) {
                Notifier.error(ex.getMessage());
            }
        });
        dialog.open();
    }

    private void refresh() {
        ComplaintStats stats = complaints.summary(user);
        cards.removeAll();
        cards.add(card("Total Pengaduan", stats.total()),
                card("Baru", stats.byStatus().get(ComplaintStatus.BARU)),
                card("Dalam Proses", stats.inProgress()),
                card("Selesai", stats.byStatus().get(ComplaintStatus.SELESAI)),
                card("Urgensi Tinggi Aktif", stats.urgentOpen()));
        grid.setItems(complaints.list(user, search.getValue(), statusFilter.getValue(), sort.getValue()));
    }

    private static Component photoCell(Complaint c) {
        return c.getPhotoPath() == null ? new Span("-") : ImageSupport.thumbnail(c.getPhotoPath());
    }

    private static Div card(String label, long value) {
        Div number = new Div(String.valueOf(value));
        number.addClassName("stat-number");
        Div text = new Div(label);
        text.addClassName("stat-label");
        Div card = new Div(number, text);
        card.addClassName("stat-card");
        return card;
    }
}