package org.delcom.u11s25008springbootcampuscomplaint.framework.view;

import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.ComplaintStatus;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Urgency;
import com.vaadin.flow.component.html.Span;

/** Label berwarna untuk status dan urgensi. */
final class Badges {

    private Badges() {
    }

    static Span status(ComplaintStatus s) {
        String theme = switch (s) {
            case BARU -> "contrast";
            case DITINJAU -> "";
            case DIPROSES -> "primary";
            case SELESAI -> "success";
            case DITOLAK -> "error";
        };
        return badge(s.getLabel(), theme);
    }

    static Span urgency(Urgency u) {
        String theme = switch (u) {
            case RENDAH -> "success";
            case SEDANG -> "contrast";
            case TINGGI -> "error";
        };
        return badge(u.getLabel(), theme);
    }

    private static Span badge(String text, String theme) {
        Span span = new Span(text);
        span.getElement().getThemeList().add(theme.isEmpty() ? "badge" : "badge " + theme);
        return span;
    }
}
