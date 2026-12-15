package org.delcom.u11s25008springbootcampuscomplaint.framework.view;

import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;

/** Helper notifikasi seragam. */
final class Notifier {

    private Notifier() {
    }

    static void success(String message) {
        Notification n = Notification.show(message, 3500, Notification.Position.BOTTOM_START);
        n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    static void error(String message) {
        Notification n = Notification.show(message, 5000, Notification.Position.BOTTOM_START);
        n.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}
