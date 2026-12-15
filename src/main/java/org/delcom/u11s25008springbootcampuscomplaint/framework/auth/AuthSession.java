package org.delcom.u11s25008springbootcampuscomplaint.framework.auth;

import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.User;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.VaadinSession;

/** Menyimpan pengguna yang sedang login pada sesi Vaadin (bertahan setelah refresh). */
public final class AuthSession {

    private AuthSession() {
    }

    public static void login(User user) {
        VaadinSession.getCurrent().setAttribute(User.class, user);
    }

    public static User current() {
        VaadinSession session = VaadinSession.getCurrent();
        return session == null ? null : session.getAttribute(User.class);
    }

    public static void logout() {
        UI ui = UI.getCurrent();
        VaadinSession session = VaadinSession.getCurrent();
        session.setAttribute(User.class, null);
        ui.getPage().setLocation("/login");
        session.getSession().invalidate();
    }
}
