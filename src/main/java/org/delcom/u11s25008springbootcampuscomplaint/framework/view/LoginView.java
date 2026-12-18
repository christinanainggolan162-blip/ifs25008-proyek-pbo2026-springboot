package org.delcom.u11s25008springbootcampuscomplaint.framework.view;

import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.User;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.DomainException;
import org.delcom.u11s25008springbootcampuscomplaint.framework.auth.AuthSession;
import org.delcom.u11s25008springbootcampuscomplaint.framework.auth.PublicView;
import org.delcom.u11s25008springbootcampuscomplaint.usecase.AuthUseCase;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.Autocomplete;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

@Route("login")
@PageTitle("Masuk | Pengaduan Fasilitas Kampus")
public class LoginView extends VerticalLayout implements PublicView {

    public LoginView(AuthUseCase auth) {
        setSizeFull();
        getElement().setAttribute("role", "main");
        setAlignItems(FlexComponent.Alignment.CENTER);
        setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);

        TextField username = new TextField("Username");
        PasswordField password = new PasswordField("Password");
        username.setWidthFull();
        password.setWidthFull();
        username.setAutocomplete(Autocomplete.USERNAME);
        password.setAutocomplete(Autocomplete.CURRENT_PASSWORD);
        // ID elemen uji ada di <input slot="input"> native
        NativeIds.set(username, "login-username");
        NativeIds.set(password, "login-password");

        ProgressBar progress = AiTask.newBar();

        Button login = new Button("Masuk");
        login.setId("login-submit");
        login.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        login.addClickShortcut(Key.ENTER);
        login.setWidthFull();
        login.addClickListener(e -> {
            progress.setVisible(true);
            try {
                User user = auth.login(username.getValue(), password.getValue());
                AuthSession.login(user);
                UI.getCurrent().navigate("");
            } catch (DomainException ex) {
                Notifier.error(ex.getMessage());
            } finally {
                progress.setVisible(false);
            }
        });

        Div card = new Div(new H1("Pengaduan Fasilitas Kampus"),
                new Paragraph("Silakan masuk untuk melanjutkan"),
                username, password, progress, login,
                new RouterLink("Belum punya akun? Daftar", RegisterView.class));
        card.addClassName("auth-card");
        add(card);
    }
}