package org.delcom.u11s25008springbootcampuscomplaint.framework.view;

import com.github.mvysny.kaributesting.v10.MockVaadin;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import org.delcom.u11s25008springbootcampuscomplaint.adapter.repository.InMemoryUserRepository;
import org.delcom.u11s25008springbootcampuscomplaint.adapter.security.BCryptPasswordHasher;
import org.delcom.u11s25008springbootcampuscomplaint.framework.auth.AuthSession;
import org.delcom.u11s25008springbootcampuscomplaint.usecase.AuthUseCase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.github.mvysny.kaributesting.v10.LocatorJ._click;
import static com.github.mvysny.kaributesting.v10.LocatorJ._find;
import static com.github.mvysny.kaributesting.v10.LocatorJ._get;
import static org.junit.jupiter.api.Assertions.*;

/** Tes UI tanpa browser (Karibu Testing). Folder view dikecualikan dari JaCoCo, tetapi tetap diuji. */
class AppTest {

    private InMemoryUserRepository repo;
    private AuthUseCase auth;

    @BeforeEach
    void setUp() throws Exception {
        com.github.mvysny.kaributesting.v10.Routes routes = new com.github.mvysny.kaributesting.v10.Routes();
        routes.getRoutes().add(LoginView.class);
        routes.getRoutes().add(RegisterView.class);
        MockVaadin.setup(routes);
        repo = new InMemoryUserRepository();
        auth = new AuthUseCase(repo, new BCryptPasswordHasher(4));
    }

    @AfterEach
    void tearDown() throws Exception {
        MockVaadin.tearDown();
    }

    @Test
    void loginKosongDitolakDanTombolPunyaId() throws Exception {
        UI.getCurrent().add(new LoginView(auth));
        Button submit = _get(Button.class);
        assertEquals("login-submit", submit.getId().orElseThrow());
        _click(submit);
        assertNull(AuthSession.current());
    }

    @Test
    void loginPasswordSalahDitolak() throws Exception {
        auth.register("budi", "Budi", "12345678");
        UI.getCurrent().add(new LoginView(auth));
        _find(TextField.class).get(0).setValue("budi");
        _get(PasswordField.class).setValue("salahsalah");
        _click(_get(Button.class));
        assertNull(AuthSession.current());
    }

    @Test
    void registerDenganPasswordBedaAtauPendekTidakMembuatAkun() throws Exception {
        UI.getCurrent().add(new RegisterView(auth));
        _find(TextField.class).get(0).setValue("budi");
        _find(TextField.class).get(1).setValue("Budi");
        _find(PasswordField.class).get(0).setValue("12345678");
        _find(PasswordField.class).get(1).setValue("beda");
        _click(_get(Button.class));
        assertTrue(repo.findAll().isEmpty());

        _find(PasswordField.class).get(0).setValue("pendek");
        _find(PasswordField.class).get(1).setValue("pendek");
        _click(_get(Button.class));
        assertTrue(repo.findAll().isEmpty());
    }
}
