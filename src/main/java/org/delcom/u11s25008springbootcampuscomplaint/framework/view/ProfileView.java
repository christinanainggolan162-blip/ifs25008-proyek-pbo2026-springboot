package org.delcom.u11s25008springbootcampuscomplaint.framework.view;

import org.delcom.u11s25008springbootcampuscomplaint.adapter.storage.FileStorage;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.User;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.DomainException;
import org.delcom.u11s25008springbootcampuscomplaint.framework.auth.AuthSession;
import org.delcom.u11s25008springbootcampuscomplaint.usecase.AuthUseCase;
import org.delcom.u11s25008springbootcampuscomplaint.usecase.UserUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.Autocomplete;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.streams.UploadHandler;

/** Pengaturan profil: nama, password, foto. */
@Route(value = "profile", layout = MainLayout.class)
@PageTitle("Profil | Pengaduan Fasilitas Kampus")
public class ProfileView extends VerticalLayout {

    private byte[] pendingBytes;
    private String pendingName;

    public ProfileView(UserUseCase users, FileStorage storage) {
        User user = AuthSession.current();
        setMaxWidth("480px");
        add(new H2("Profil Saya"));

        if (user.getPhotoPath() != null) {
            Image avatar = ImageSupport.of(user.getPhotoPath(), "Foto profil");
            avatar.setWidth("120px");
            avatar.setHeight("120px");
            avatar.getStyle().set("border-radius", "50%").set("object-fit", "cover");
            add(avatar);
        }
        add(new Span("Username: " + user.getUsername() + "  \u2022  Role: " + user.getRole()));

        TextField name = new TextField("Nama");
        name.setValue(user.getName());
        name.setWidthFull();
        PasswordField password = new PasswordField("Password baru (min. " + AuthUseCase.MIN_PASSWORD + " karakter; kosongkan jika tidak diganti)");
        password.setWidthFull();
        name.setAutocomplete(Autocomplete.NAME);
        password.setAutocomplete(Autocomplete.NEW_PASSWORD);

        Upload upload = new Upload(UploadHandler.inMemory((meta, data) -> {
            pendingBytes = data;
            pendingName = meta.fileName();
        }));
        upload.setAcceptedFileTypes("image/png", "image/jpeg", "image/gif", "image/webp");
        upload.setMaxFiles(1);
        upload.setMaxFileSize(5 * 1024 * 1024);
        upload.setDropLabel(new Span("Seret foto profil baru (opsional)"));

        Button save = new Button("Simpan Perubahan", e -> {
            try {
                User updated = users.updateProfile(user.getId(), name.getValue(), password.getValue());
                if (pendingBytes != null) {
                    String old = updated.getPhotoPath();
                    String file = storage.save(pendingName, pendingBytes);
                    updated = users.updatePhoto(user.getId(), file);
                    if (old != null) {
                        storage.delete(old);
                    }
                }
                AuthSession.login(updated);
                Notifier.success("Profil diperbarui");
                UI.getCurrent().getPage().reload();
            } catch (DomainException ex) {
                Notifier.error(ex.getMessage());
            }
        });
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        add(name, password, upload, save);
    }
}