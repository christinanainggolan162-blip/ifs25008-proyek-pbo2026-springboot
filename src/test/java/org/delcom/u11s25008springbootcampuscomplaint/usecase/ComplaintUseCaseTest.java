package org.delcom.u11s25008springbootcampuscomplaint.usecase;

import org.delcom.u11s25008springbootcampuscomplaint.adapter.repository.InMemoryComplaintRepository;
import org.delcom.u11s25008springbootcampuscomplaint.adapter.repository.InMemoryReplyRepository;
import org.delcom.u11s25008springbootcampuscomplaint.adapter.repository.InMemoryStatusHistoryRepository;
import org.delcom.u11s25008springbootcampuscomplaint.adapter.repository.InMemoryUserRepository;
import org.delcom.u11s25008springbootcampuscomplaint.domain.ai.ComplaintDraft;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.*;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.AccessDeniedException;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.EntityNotFoundException;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ComplaintUseCaseTest {

    private ComplaintUseCase useCase;
    private User admin;
    private User budi;
    private User sari;

    @BeforeEach
    void setUp() throws Exception {
        InMemoryUserRepository users = new InMemoryUserRepository();
        useCase = new ComplaintUseCase(new InMemoryComplaintRepository(),
                new InMemoryStatusHistoryRepository(), new InMemoryReplyRepository(), users);
        admin = users.save(new User(0, "admin", "Admin", "x", Role.ADMIN, null));
        budi = users.save(new User(0, "budi", "Budi", "x", Role.USER, null));
        sari = users.save(new User(0, "sari", "Sari", "x", Role.USER, null));
    }

    private Complaint add(User u, String title) throws Exception {
        return useCase.create(u, title, "deskripsi", "Gedung 7", "R1", Category.AC, Urgency.SEDANG, null);
    }

    @Test
    void userHanyaMelihatMilikSendiriAdminMelihatSemua() throws Exception {
        add(budi, "AC rusak");
        add(sari, "Lampu mati");
        assertEquals(1, useCase.list(budi, null, null, null).size());
        assertEquals(2, useCase.list(admin, null, null, null).size());
    }

    @Test
    void pencarianFilterDanUrutan() throws Exception {
        Complaint a = add(budi, "AC rusak");
        add(budi, "Kran bocor");
        useCase.changeStatus(admin, a.getId(), ComplaintStatus.DITINJAU);
        assertEquals(1, useCase.list(budi, "kran", null, SortOption.NEWEST).size());
        assertEquals(2, useCase.list(budi, "", null, SortOption.OLDEST).size());
        assertEquals(1, useCase.list(budi, null, ComplaintStatus.DITINJAU, null).size());
        assertEquals(0, useCase.list(budi, null, ComplaintStatus.SELESAI, null).size());
    }

    @Test
    void getDanAkses() throws Exception {
        Complaint c = add(sari, "Lampu mati");
        assertThrows(AccessDeniedException.class, () -> useCase.get(budi, c.getId()));
        assertThrows(EntityNotFoundException.class, () -> useCase.get(admin, 999));
        assertEquals(c.getId(), useCase.get(sari, c.getId()).getId());
        assertEquals(c.getId(), useCase.get(admin, c.getId()).getId());
    }

    @Test
    void ubahPengaduan() throws Exception {
        Complaint c = add(budi, "AC rusak");
        Complaint u = useCase.update(budi, c.getId(), "Judul baru", "d", "Gedung 9", null,
                Category.LISTRIK, Urgency.TINGGI, "f.png");
        assertEquals("Judul baru", useCase.get(budi, c.getId()).getTitle());
        assertEquals("f.png", u.getPhotoPath());
        assertEquals("f.png", useCase.update(budi, c.getId(), "J2", "d", "g", null,
                Category.AC, Urgency.SEDANG, null).getPhotoPath());
        assertThrows(AccessDeniedException.class,
                () -> useCase.update(sari, c.getId(), "x", "d", "g", null, Category.AC, Urgency.SEDANG, null));
        useCase.changeStatus(admin, c.getId(), ComplaintStatus.DITINJAU);
        assertThrows(ValidationException.class,
                () -> useCase.update(budi, c.getId(), "x", "d", "g", null, Category.AC, Urgency.SEDANG, null));
        assertEquals("Oleh admin", useCase.update(admin, c.getId(), "Oleh admin", "d", "g", null,
                Category.AC, Urgency.SEDANG, null).getTitle());
    }

    @Test
    void hanyaAdminBolehUbahStatusDanStatusTercatat() throws Exception {
        Complaint c = add(budi, "AC rusak");
        assertThrows(AccessDeniedException.class, () -> useCase.changeStatus(null, c.getId(), ComplaintStatus.DITINJAU));
        assertThrows(AccessDeniedException.class,
                () -> useCase.changeStatus(budi, c.getId(), ComplaintStatus.DITINJAU));
        useCase.changeStatus(admin, c.getId(), ComplaintStatus.DITINJAU);
        assertEquals(2, useCase.history(admin, c.getId()).size());
        assertThrows(ValidationException.class,
                () -> useCase.changeStatus(admin, c.getId(), ComplaintStatus.SELESAI));
    }

    @Test
    void balasan() throws Exception {
        Complaint c = add(budi, "AC rusak");
        assertThrows(AccessDeniedException.class, () -> useCase.addReply(budi, c.getId(), "hai"));
        assertThrows(ValidationException.class, () -> useCase.addReply(admin, c.getId(), " "));
        assertThrows(ValidationException.class, () -> useCase.addReply(admin, c.getId(), null));
        useCase.addReply(admin, c.getId(), " Segera ditangani ");
        assertEquals("Segera ditangani", useCase.replies(budi, c.getId()).get(0).message());
    }

    @Test
    void hapus() throws Exception {
        Complaint baru = add(budi, "A");
        useCase.delete(budi, baru.getId());
        Complaint ditinjau = add(budi, "B");
        useCase.changeStatus(admin, ditinjau.getId(), ComplaintStatus.DITINJAU);
        useCase.delete(budi, ditinjau.getId());
        Complaint c = add(budi, "C");
        useCase.changeStatus(admin, c.getId(), ComplaintStatus.DITINJAU);
        useCase.changeStatus(admin, c.getId(), ComplaintStatus.DIPROSES);
        assertThrows(ValidationException.class, () -> useCase.delete(budi, c.getId()));
        useCase.delete(admin, c.getId());
        assertTrue(useCase.list(admin, null, null, null).isEmpty());
    }

    @Test
    void namaPelapor() throws Exception {
        assertEquals("Budi", useCase.reporterName(budi.getId()));
        assertEquals("(tidak diketahui)", useCase.reporterName(999));
    }

    @Test
    void statistikDanRingkasan() throws Exception {
        add(budi, "A");
        add(sari, "B");
        useCase.create(sari, "Korsleting", "d", "Gedung 3", null, Category.LISTRIK, Urgency.TINGGI, null);
        Complaint selesai = useCase.create(sari, "Selesai", "d", "Gedung 3", null, Category.AIR, Urgency.TINGGI, null);
        useCase.changeStatus(admin, selesai.getId(), ComplaintStatus.DITOLAK);

        ComplaintStats s = useCase.stats(admin);
        assertEquals(4, s.total());
        assertEquals(3L, s.byStatus().get(ComplaintStatus.BARU));
        assertEquals(2L, s.byBuilding().get("Gedung 7"));
        assertEquals(1L, s.urgentOpen());
        assertThrows(AccessDeniedException.class, () -> useCase.stats(budi));

        assertEquals(4, useCase.summary(admin).total());
        assertEquals(1, useCase.summary(budi).total());
        assertEquals(0L, useCase.summary(budi).urgentOpen());
    }

    @Test
    void terapkanDraf() throws Exception {
        assertThrows(ValidationException.class, () -> useCase.applyDrafts(budi, null));
        assertThrows(ValidationException.class, () -> useCase.applyDrafts(budi, List.of()));
        List<Complaint> saved = useCase.applyDrafts(budi, List.of(
                new ComplaintDraft("AC mati", "AC kelas mati", "Gedung 7", "R201", Category.AC, Urgency.SEDANG),
                new ComplaintDraft("Wifi putus", "Wifi lab putus", "Gedung 9", null, Category.JARINGAN, Urgency.RENDAH)));
        assertEquals(2, saved.size());
        assertEquals(2, useCase.list(budi, null, null, null).size());
        assertEquals(ComplaintStatus.BARU, saved.get(0).getStatus());
    }

    @Test
    void pengaduanPerPengguna() throws Exception {
        add(budi, "Pertama");
        add(budi, "Kedua");
        assertThrows(AccessDeniedException.class, () -> useCase.listByUser(null, budi.getId()));
        assertThrows(AccessDeniedException.class, () -> useCase.listByUser(budi, budi.getId()));
        assertThrows(EntityNotFoundException.class, () -> useCase.listByUser(admin, 999));
        assertEquals(2, useCase.listByUser(admin, budi.getId()).size());
        assertEquals(0, useCase.listByUser(admin, sari.getId()).size());
    }

    @Test
    void contohData() throws Exception {
        assertEquals(5, useCase.seedSamples(admin));
        assertEquals(5, useCase.list(admin, null, null, null).size());
        assertEquals(0, useCase.seedSamples(admin));
        assertEquals(1, useCase.stats(admin).urgentOpen());
    }
}
