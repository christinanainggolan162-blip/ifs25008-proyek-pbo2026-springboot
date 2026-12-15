package org.delcom.u11s25008springbootcampuscomplaint.framework.view;

import org.delcom.u11s25008springbootcampuscomplaint.adapter.presenter.ComplaintPresenter;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Complaint;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.ComplaintStatus;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.User;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.DomainException;
import org.delcom.u11s25008springbootcampuscomplaint.usecase.AiAssistantUseCase;
import org.delcom.u11s25008springbootcampuscomplaint.usecase.ComplaintUseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextArea;

/** Detail pengaduan: info, foto, riwayat status, balasan. Admin bisa ubah status dan membalas. */
public class ComplaintDetailDialog extends Dialog {

    private final User actor;
    private final int complaintId;
    private final ComplaintUseCase complaints;
    private final AiAssistantUseCase ai;
    private final ComplaintPresenter presenter;
    private final Runnable onChanged;
    private final VerticalLayout content = new VerticalLayout();

    public ComplaintDetailDialog(User actor, int complaintId, ComplaintUseCase complaints, AiAssistantUseCase ai,
                                 ComplaintPresenter presenter, Runnable onChanged) {
        this.actor = actor;
        this.complaintId = complaintId;
        this.complaints = complaints;
        this.ai = ai;
        this.presenter = presenter;
        this.onChanged = onChanged;

        setWidth("680px");
        content.setPadding(false);
        add(content);
        getFooter().add(new Button("Tutup", e -> close()));
        render();
    }

    private void render() {
        content.removeAll();
        try {
            Complaint c = complaints.get(actor, complaintId);
            setHeaderTitle("Pengaduan #" + c.getId());

            content.add(new H4(c.getTitle()));
            content.add(new HorizontalLayout(Badges.status(c.getStatus()), Badges.urgency(c.getUrgency()),
                    new Span(c.getCategory().getLabel())));
            content.add(line("Lokasi", presenter.location(c)));
            content.add(line("Dibuat", presenter.date(c.getCreatedAt())));
            if (actor.isAdmin()) {
                content.add(line("Pelapor", complaints.reporterName(c.getUserId())));
            }
            content.add(new Paragraph(c.getDescription()));

            if (c.getPhotoPath() != null) {
                Image photo = ImageSupport.of(c.getPhotoPath(), "Foto bukti");
                photo.setMaxWidth("100%");
                photo.setMaxHeight("240px");
                photo.getStyle().set("cursor", "zoom-in");
                photo.addClickListener(e -> new ImagePreviewDialog(c.getPhotoPath()).open());
                content.add(photo);
            }

            content.add(new H4("Riwayat status"));
            complaints.history(actor, complaintId).forEach(h -> {
                Div item = new Div(presenter.historyLine(h));
                item.addClassName("history-item");
                content.add(item);
            });

            content.add(new H4("Balasan admin"));
            var replies = complaints.replies(actor, complaintId);
            if (replies.isEmpty()) {
                content.add(new Span("Belum ada balasan."));
            }
            replies.forEach(r -> {
                Div box = new Div(new Span(r.message()),
                        new Div(presenter.date(r.createdAt())));
                box.addClassName("reply-box");
                content.add(box);
            });

            if (actor.isAdmin()) {
                renderAdminControls(c);
            }
        } catch (DomainException ex) {
            Notifier.error(ex.getMessage());
            close();
        }
    }

    private void renderAdminControls(Complaint c) {
        content.add(new H4("Tindakan admin"));

        if (!c.getStatus().isFinal()) {
            ComboBox<ComplaintStatus> next = new ComboBox<>("Ubah status ke");
            next.setItems(c.getStatus().allowedNext());
            next.setItemLabelGenerator(ComplaintStatus::getLabel);
            Button apply = new Button("Terapkan", e -> {
                try {
                    complaints.changeStatus(actor, complaintId, next.getValue());
                    Notifier.success("Status diperbarui");
                    onChanged.run();
                    render();
                } catch (DomainException ex) {
                    Notifier.error(ex.getMessage());
                }
            });
            apply.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            HorizontalLayout row = new HorizontalLayout(next, apply);
            row.setAlignItems(com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment.END);
            content.add(row);
        } else {
            content.add(new Span("Status sudah final, tidak dapat diubah lagi."));
        }

        TextArea reply = new TextArea("Balasan untuk mahasiswa");
        reply.setWidthFull();
        reply.setMinHeight("110px");
        ProgressBar progress = AiTask.newBar();
        Button draft = new Button("Buat draf dengan AI", VaadinIcon.MAGIC.create());
        draft.addClickListener(e -> AiTask.run(progress, () -> ai.draftReply(actor, c), text -> {
            reply.setValue(text);
            Notifier.success("Draf dibuat oleh " + ai.providerName() + ". Silakan edit sebelum dikirim.");
        }));
        Button send = new Button("Kirim balasan", e -> {
            try {
                complaints.addReply(actor, complaintId, reply.getValue());
                Notifier.success("Balasan terkirim");
                render();
            } catch (DomainException ex) {
                Notifier.error(ex.getMessage());
            }
        });
        send.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        content.add(reply, new HorizontalLayout(draft, send), progress);
    }

    private Div line(String label, String value) {
        Span l = new Span(label + ": ");
        l.getStyle().set("font-weight", "600");
        return new Div(l, new Span(value));
    }
}
