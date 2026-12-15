package org.delcom.u11s25008springbootcampuscomplaint.framework.view;

import org.delcom.u11s25008springbootcampuscomplaint.adapter.storage.FileStorage;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Category;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Complaint;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Urgency;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.User;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.DomainException;
import org.delcom.u11s25008springbootcampuscomplaint.usecase.AiAssistantUseCase;
import org.delcom.u11s25008springbootcampuscomplaint.usecase.ComplaintUseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.server.streams.UploadHandler;

/** Dialog tambah / ubah pengaduan, termasuk saran kategori dari AI dan unggah foto bukti. */
public class ComplaintFormDialog extends Dialog {

    private byte[] pendingBytes;
    private String pendingName;

    /** existing null = tambah baru; terisi = ubah pengaduan tersebut. */
    public ComplaintFormDialog(User actor, Complaint existing, ComplaintUseCase complaints,
                               AiAssistantUseCase ai, FileStorage storage, Runnable onSaved) {
        setHeaderTitle(existing == null ? "Buat Pengaduan Baru" : "Ubah Pengaduan #" + existing.getId());
        setWidth("640px");

        TextField title = new TextField("Judul");
        title.setMaxLength(Complaint.MAX_TITLE);
        TextArea description = new TextArea("Deskripsi masalah");
        description.setMinHeight("120px");
        TextField building = new TextField("Gedung");
        building.setMaxLength(Complaint.MAX_BUILDING);
        TextField room = new TextField("Ruangan (opsional)");
        room.setMaxLength(Complaint.MAX_ROOM);
        ComboBox<Category> category = new ComboBox<>("Kategori");
        category.setItems(Category.values());
        category.setItemLabelGenerator(Category::getLabel);
        category.setValue(Category.LAINNYA);
        ComboBox<Urgency> urgency = new ComboBox<>("Urgensi");
        urgency.setItems(Urgency.values());
        urgency.setItemLabelGenerator(Urgency::getLabel);
        urgency.setValue(Urgency.SEDANG);

        if (existing != null) {
            title.setValue(existing.getTitle());
            description.setValue(existing.getDescription());
            building.setValue(existing.getBuilding());
            room.setValue(existing.getRoom() == null ? "" : existing.getRoom());
            category.setValue(existing.getCategory());
            urgency.setValue(existing.getUrgency());
        }

        ProgressBar progress = AiTask.newBar();
        Button suggest = new Button("Sarankan kategori & urgensi (AI)", VaadinIcon.MAGIC.create());
        suggest.addClickListener(e -> AiTask.run(progress,
                () -> ai.suggest(title.getValue(), description.getValue()),
                s -> {
                    category.setValue(s.category());
                    urgency.setValue(s.urgency());
                    Notifier.success("Saran diterapkan oleh " + ai.providerName() + ". Mohon periksa kembali.");
                }));

        Upload upload = new Upload(UploadHandler.inMemory((meta, data) -> {
            pendingBytes = data;
            pendingName = meta.fileName();
        }));
        upload.setAcceptedFileTypes("image/png", "image/jpeg", "image/gif", "image/webp");
        upload.setMaxFiles(1);
        upload.setMaxFileSize(5 * 1024 * 1024);
        upload.setDropLabel(new Span("Seret foto bukti ke sini (opsional, maks. 5 MB)"));

        FormLayout form = new FormLayout(title, description, building, room, category, urgency);
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1), new FormLayout.ResponsiveStep("500px", 2));
        form.setColspan(title, 2);
        form.setColspan(description, 2);
        add(form, suggest, progress, upload);

        Button save = new Button(existing == null ? "Kirim Pengaduan" : "Simpan Perubahan", e -> {
            try {
                String photo = pendingBytes == null ? null : storage.save(pendingName, pendingBytes);
                if (existing == null) {
                    complaints.create(actor, title.getValue(), description.getValue(), building.getValue(),
                            room.getValue(), category.getValue(), urgency.getValue(), photo);
                    Notifier.success("Pengaduan berhasil dikirim");
                } else {
                    complaints.update(actor, existing.getId(), title.getValue(), description.getValue(),
                            building.getValue(), room.getValue(), category.getValue(), urgency.getValue(), photo);
                    if (photo != null && existing.getPhotoPath() != null) {
                        storage.delete(existing.getPhotoPath());
                    }
                    Notifier.success("Pengaduan diperbarui");
                }
                close();
                onSaved.run();
            } catch (DomainException ex) {
                Notifier.error(ex.getMessage());
            }
        });
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        getFooter().add(new Button("Batal", e -> close()), save);
    }
}
