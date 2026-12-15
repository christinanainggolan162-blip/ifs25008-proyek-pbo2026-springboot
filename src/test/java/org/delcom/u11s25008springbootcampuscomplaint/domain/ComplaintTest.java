package org.delcom.u11s25008springbootcampuscomplaint.domain;

import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Category;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Complaint;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.ComplaintStatus;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Urgency;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ComplaintTest {

    private Complaint valid() throws ValidationException {
        return Complaint.create(7, "  AC rusak ", " tidak dingin ", " Gedung 7 ", " R201 ",
                Category.AC, Urgency.SEDANG, "foto.png");
    }

    private String msg(org.junit.jupiter.api.function.Executable e) {
        return assertThrows(ValidationException.class, e).getMessage();
    }

    @Test
    void createMemangkasTeksDanStatusAwalBaru() throws Exception {
        Complaint c = valid();
        assertEquals(0, c.getId());
        assertEquals(7, c.getUserId());
        assertEquals("AC rusak", c.getTitle());
        assertEquals("tidak dingin", c.getDescription());
        assertEquals("Gedung 7", c.getBuilding());
        assertEquals("R201", c.getRoom());
        assertEquals(Category.AC, c.getCategory());
        assertEquals(Urgency.SEDANG, c.getUrgency());
        assertEquals(ComplaintStatus.BARU, c.getStatus());
        assertEquals("foto.png", c.getPhotoPath());
        assertNotNull(c.getCreatedAt());
        assertTrue(c.isOwnedBy(7));
        assertFalse(c.isOwnedBy(8));
        assertEquals(5, c.withId(5).getId());
    }

    @Test
    void ruanganKosongMenjadiNull() throws Exception {
        assertNull(Complaint.create(1, "t", "d", "g", null, Category.AC, Urgency.SEDANG, null).getRoom());
        assertNull(Complaint.create(1, "t", "d", "g", "  ", Category.AC, Urgency.SEDANG, null).getRoom());
    }

    @Test
    void validasiCreate() throws Exception {
        assertEquals("Judul pengaduan tidak boleh kosong",
                msg(() -> Complaint.create(1, null, "d", "g", null, Category.AC, Urgency.SEDANG, null)));
        assertEquals("Judul pengaduan tidak boleh kosong",
                msg(() -> Complaint.create(1, " ", "d", "g", null, Category.AC, Urgency.SEDANG, null)));
        assertEquals("Judul maksimal 150 karakter",
                msg(() -> Complaint.create(1, "x".repeat(151), "d", "g", null, Category.AC, Urgency.SEDANG, null)));
        assertEquals("Deskripsi pengaduan tidak boleh kosong",
                msg(() -> Complaint.create(1, "t", "", "g", null, Category.AC, Urgency.SEDANG, null)));
        assertEquals("Gedung tidak boleh kosong",
                msg(() -> Complaint.create(1, "t", "d", " ", null, Category.AC, Urgency.SEDANG, null)));
        assertEquals("Gedung maksimal 100 karakter",
                msg(() -> Complaint.create(1, "t", "d", "g".repeat(101), null, Category.AC, Urgency.SEDANG, null)));
        assertEquals("Ruangan maksimal 100 karakter",
                msg(() -> Complaint.create(1, "t", "d", "g", "r".repeat(101), Category.AC, Urgency.SEDANG, null)));
        assertEquals("Kategori harus dipilih",
                msg(() -> Complaint.create(1, "t", "d", "g", null, null, Urgency.SEDANG, null)));
        assertEquals("Tingkat urgensi harus dipilih",
                msg(() -> Complaint.create(1, "t", "d", "g", null, Category.AC, null, null)));
    }

    @Test
    void reviseMengubahIsiTapiMempertahankanIdentitas() throws Exception {
        Complaint original = valid().withId(9);
        Complaint r = original.revise("Judul baru", "Deskripsi baru", "Gedung 9", null,
                Category.LISTRIK, Urgency.TINGGI, null);
        assertEquals(9, r.getId());
        assertEquals(7, r.getUserId());
        assertEquals("Judul baru", r.getTitle());
        assertNull(r.getRoom());
        assertEquals(Category.LISTRIK, r.getCategory());
        assertEquals(Urgency.TINGGI, r.getUrgency());
        assertEquals(ComplaintStatus.BARU, r.getStatus());
        assertEquals("foto.png", r.getPhotoPath());
        assertEquals(original.getCreatedAt(), r.getCreatedAt());

        Complaint withPhoto = original.revise("t", "d", "g", " R1 ", Category.AIR, Urgency.RENDAH, "baru.jpg");
        assertEquals("baru.jpg", withPhoto.getPhotoPath());
        assertEquals("R1", withPhoto.getRoom());

        assertThrows(ValidationException.class,
                () -> original.revise(" ", "d", "g", null, Category.AC, Urgency.SEDANG, null));
    }

    @Test
    void ubahStatus() throws Exception {
        Complaint c = valid();
        assertEquals("Status baru harus dipilih", msg(() -> c.changeStatus(null)));
        assertEquals("Status tidak boleh berubah dari Baru ke Selesai",
                msg(() -> c.changeStatus(ComplaintStatus.SELESAI)));
        c.changeStatus(ComplaintStatus.DITINJAU);
        assertEquals(ComplaintStatus.DITINJAU, c.getStatus());
    }

    @Test
    void pencarian() throws Exception {
        Complaint c = valid();
        assertTrue(c.matches(null));
        assertTrue(c.matches("  "));
        assertTrue(c.matches("RUSAK"));
        assertTrue(c.matches("gedung"));
        assertTrue(c.matches("r201"));
        assertFalse(c.matches("tidakada"));
        Complaint tanpaRuang = Complaint.create(1, "t", "d", "g", null, Category.AC, Urgency.SEDANG, null);
        assertFalse(tanpaRuang.matches("zzz"));
        assertTrue(tanpaRuang.matches("T"));
    }

    @Test
    void konstruktorPublik() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        Complaint c = new Complaint(3, 4, "t", "d", "b", "r", Category.AIR, Urgency.RENDAH,
                ComplaintStatus.DIPROSES, null, now);
        assertEquals(3, c.getId());
        assertEquals(now, c.getCreatedAt());
        assertEquals(ComplaintStatus.DIPROSES, c.getStatus());
    }
}
