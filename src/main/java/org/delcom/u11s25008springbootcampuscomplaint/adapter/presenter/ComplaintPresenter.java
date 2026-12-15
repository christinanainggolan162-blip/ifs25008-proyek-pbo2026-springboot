package org.delcom.u11s25008springbootcampuscomplaint.adapter.presenter;

import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Complaint;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.StatusHistory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Format teks tampilan. Bukan tanggung jawab entity. */
public class ComplaintPresenter {

    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm", Locale.forLanguageTag("id-ID"));

    public String date(LocalDateTime t) {
        return t == null ? "-" : DATE.format(t);
    }

    public String location(Complaint c) {
        return c.getRoom() == null ? c.getBuilding() : c.getBuilding() + " - " + c.getRoom();
    }

    public String row(Complaint c) {
        return "[" + c.getId() + "] " + c.getTitle() + " | " + location(c) + " | " + c.getStatus().getLabel();
    }

    public String historyLine(StatusHistory h) {
        String text = h.fromStatus() == null
                ? "Pengaduan dibuat (" + h.toStatus().getLabel() + ")"
                : h.fromStatus().getLabel() + " \u2192 " + h.toStatus().getLabel();
        return date(h.changedAt()) + "  \u2022  " + text;
    }
}
