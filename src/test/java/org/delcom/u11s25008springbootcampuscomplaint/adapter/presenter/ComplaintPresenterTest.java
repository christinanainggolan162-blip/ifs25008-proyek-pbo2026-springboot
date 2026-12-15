package org.delcom.u11s25008springbootcampuscomplaint.adapter.presenter;

import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ComplaintPresenterTest {

    private final ComplaintPresenter p = new ComplaintPresenter();
    private final LocalDateTime t = LocalDateTime.of(2026, 3, 5, 10, 30);

    private Complaint c(String room) {
        return new Complaint(4, 1, "AC rusak", "d", "G7", room, Category.AC, Urgency.SEDANG,
                ComplaintStatus.BARU, null, t);
    }

    @Test
    void format() throws Exception {
        assertEquals("-", p.date(null));
        assertTrue(p.date(t).contains("2026"));
        assertTrue(p.date(t).contains("10:30"));
        assertEquals("G7", p.location(c(null)));
        assertEquals("G7 - R1", p.location(c("R1")));
        assertEquals("[4] AC rusak | G7 - R1 | Baru", p.row(c("R1")));
    }

    @Test
    void barisRiwayat() throws Exception {
        String dibuat = p.historyLine(new StatusHistory(1, 4, null, ComplaintStatus.BARU, t));
        assertTrue(dibuat.contains("Pengaduan dibuat (Baru)"));
        String ubah = p.historyLine(new StatusHistory(2, 4, ComplaintStatus.BARU, ComplaintStatus.DITINJAU, t));
        assertTrue(ubah.contains("Baru \u2192 Ditinjau"));
    }
}
