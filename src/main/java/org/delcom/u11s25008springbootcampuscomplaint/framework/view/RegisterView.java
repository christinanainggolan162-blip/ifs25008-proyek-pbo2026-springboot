package org.delcom.u11s25008springbootcampuscomplaint.framework.view;

import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.DomainException;
import org.delcom.u11s25008springbootcampuscomplaint.framework.auth.PublicView;
import org.delcom.u11s25008springbootcampuscomplaint.usecase.AuthUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.Autocomplete;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

@Route("register")
@PageTitle("Daftar | Pengaduan Fasilitas Kampus")
public class RegisterView extends VerticalLayout implements PublicView {

    public RegisterView(AuthUseCase auth) {
        setSizeFull();
        getElement().setAttribute("role", "main");
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        TextField username = new TextField("Username");
        TextField name = new TextField("Nama lengkap");
        PasswordField password = new PasswordField("Password (min. " + AuthUseCase.MIN_PASSWORD + " karakter)");
        PasswordField confirm = new PasswordField("Ulangi password");
        username.setWidthFull();
        name.setWidthFull();
        password.setWidthFull();
        confirm.setWidthFull();
        username.setAutocomplete(Autocomplete.USERNAME);
        name.setAutocomplete(Autocomplete.NAME);
        password.setAutocomplete(Autocomplete.NEW_PASSWORD);
        confirm.setAutocomplete(Autocomplete.NEW_PASSWORD);
        NativeIds.set(username, "register-username");
        NativeIds.set(password, "register-password");

        ProgressBar progress = AiTask.newBar();

        Button register = new Button("Daftar");
        register.setId("register-submit");
        register.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        register.setWidthFull();
        register.addClickListener(e -> {
            if (!password.getValue().equals(confirm.getValue())) {
                Notifier.error("Konfirmasi password tidak sama");
                return;
            }
            progress.setVisible(true);
            try {
                auth.register(username.getValue(), name.getValue(), password.getValue());
                Notifier.success("Registrasi berhasil, silakan masuk");
                UI.getCurrent().navigate(LoginView.class);
            } catch (DomainException ex) {
                Notifier.error(ex.getMessage());
            } finally {
                progress.setVisible(false);
            }
        });

        Div card = new Div(new H1("Daftar Akun Mahasiswa"), username, name, password, confirm, progress, register,
                new RouterLink("Sudah punya akun? Masuk", LoginView.class));
        card.addClassName("auth-card");
        add(card);
    }
}