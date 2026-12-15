package org.delcom.u11s25008springbootcampuscomplaint.framework.auth;

import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.User;
import org.delcom.u11s25008springbootcampuscomplaint.framework.view.ComplaintView;
import org.delcom.u11s25008springbootcampuscomplaint.framework.view.LoginView;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.springframework.stereotype.Component;

/** Penjaga rute global: wajib login, halaman admin hanya untuk ADMIN. */
@Component
public class AuthGuard implements VaadinServiceInitListener {

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addUIInitListener(
                uiEvent -> uiEvent.getUI().addBeforeEnterListener(this::beforeEnter));
    }

    private void beforeEnter(BeforeEnterEvent event) {
        Class<?> target = event.getNavigationTarget();
        boolean isPublic = PublicView.class.isAssignableFrom(target);
        User user = AuthSession.current();

        if (!isPublic && user == null) {
            event.forwardTo(LoginView.class);
            return;
        }
        if (isPublic && user != null) {
            event.forwardTo(ComplaintView.class);
            return;
        }
        if (AdminOnly.class.isAssignableFrom(target) && (user == null || !user.isAdmin())) {
            event.forwardTo(ComplaintView.class);
        }
    }
}
