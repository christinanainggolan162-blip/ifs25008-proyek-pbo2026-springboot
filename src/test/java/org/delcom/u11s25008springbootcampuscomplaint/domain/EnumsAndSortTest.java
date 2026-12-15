package org.delcom.u11s25008springbootcampuscomplaint.domain;

import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Category;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Complaint;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.ComplaintStatus;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Role;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.SortOption;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Urgency;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EnumsAndSortTest {

    @Test
    void alurStatus() throws Exception {
        assertEquals(EnumSet.of(ComplaintStatus.DITINJAU, ComplaintStatus.DITOLAK), ComplaintStatus.BARU.allowedNext());
        assertEquals(EnumSet.of(ComplaintStatus.DIPROSES, ComplaintStatus.DITOLAK), ComplaintStatus.DITINJAU.allowedNext());
        assertEquals(EnumSet.of(ComplaintStatus.SELESAI), ComplaintStatus.DIPROSES.allowedNext());
        assertTrue(ComplaintStatus.SELESAI.allowedNext().isEmpty());
        assertTrue(ComplaintStatus.DITOLAK.allowedNext().isEmpty());
        assertTrue(ComplaintStatus.BARU.canTransitionTo(ComplaintStatus.DITINJAU));
        assertFalse(ComplaintStatus.BARU.canTransitionTo(ComplaintStatus.SELESAI));
        assertFalse(ComplaintStatus.BARU.isFinal());
        assertTrue(ComplaintStatus.SELESAI.isFinal());
        assertEquals("Diproses", ComplaintStatus.DIPROSES.getLabel());
    }

    @Test
    void labelDanBobot() throws Exception {
        assertEquals("Jaringan / Wi-Fi", Category.JARINGAN.getLabel());
        assertEquals("Tinggi", Urgency.TINGGI.getLabel());
        assertEquals(1, Urgency.RENDAH.getWeight());
        assertEquals(3, Urgency.TINGGI.getWeight());
        assertEquals(2, Role.values().length);
        assertEquals(Role.ADMIN, Role.valueOf("ADMIN"));
    }

    private Complaint c(int id, Urgency u, ComplaintStatus s, int jam) {
        return new Complaint(id, 1, "t" + id, "d", "b", null, Category.AC, u, s, null,
                LocalDateTime.of(2026, 1, 1, 0, 0).plusHours(jam));
    }

    private List<Integer> ids(SortOption o) {
        Complaint c1 = c(1, Urgency.RENDAH, ComplaintStatus.SELESAI, 0);
        Complaint c2 = c(2, Urgency.TINGGI, ComplaintStatus.BARU, 1);
        Complaint c3 = c(3, Urgency.SEDANG, ComplaintStatus.DIPROSES, 2);
        return List.of(c1, c2, c3).stream().sorted(o.getComparator()).map(Complaint::getId).toList();
    }

    @Test
    void urutan() throws Exception {
        assertEquals(List.of(3, 2, 1), ids(SortOption.NEWEST));
        assertEquals(List.of(1, 2, 3), ids(SortOption.OLDEST));
        assertEquals(List.of(2, 3, 1), ids(SortOption.URGENCY_HIGH));
        assertEquals(List.of(2, 3, 1), ids(SortOption.STATUS));
        assertEquals("Terbaru", SortOption.NEWEST.getLabel());
    }

    @Test
    void urutanSamaNilaiMemakaiWaktuTerbaru() throws Exception {
        Complaint a = c(1, Urgency.SEDANG, ComplaintStatus.BARU, 0);
        Complaint b = c(2, Urgency.SEDANG, ComplaintStatus.BARU, 5);
        assertEquals(List.of(2, 1), List.of(a, b).stream().sorted(SortOption.URGENCY_HIGH.getComparator())
                .map(Complaint::getId).toList());
        assertEquals(List.of(2, 1), List.of(a, b).stream().sorted(SortOption.STATUS.getComparator())
                .map(Complaint::getId).toList());
    }
}
