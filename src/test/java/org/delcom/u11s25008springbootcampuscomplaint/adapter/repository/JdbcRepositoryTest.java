package org.delcom.u11s25008springbootcampuscomplaint.adapter.repository;

import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** Tes repository JDBC memakai H2 in-memory (MODE=PostgreSQL, sama seperti application-test.yaml). */
class JdbcRepositoryTest {

    private JdbcTemplate jdbc;
    private JdbcUserRepository users;
    private JdbcComplaintRepository complaints;
    private JdbcStatusHistoryRepository histories;
    private JdbcReplyRepository replies;

    @BeforeEach
    void setUp() throws Exception {
        DriverManagerDataSource ds = new DriverManagerDataSource(
                "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1", "sa", "");
        jdbc = new JdbcTemplate(ds);
        new SchemaInitializer(jdbc).init();
        users = new JdbcUserRepository(jdbc);
        complaints = new JdbcComplaintRepository(jdbc);
        histories = new JdbcStatusHistoryRepository(jdbc);
        replies = new JdbcReplyRepository(jdbc);
    }

    @Test
    void skemaIdempoten() throws Exception {
        new SchemaInitializer(jdbc).init();
        assertTrue(users.findAll().isEmpty());
    }

    @Test
    void userCrud() throws Exception {
        User u = users.save(new User(0, "budi", "Budi", "hash", Role.USER, null));
        assertTrue(u.getId() > 0);
        assertEquals("Budi", users.findByUsername("BUDI").orElseThrow().getName());
        assertTrue(users.findByUsername("zzz").isEmpty());
        u.rename("Budi Baru");
        u.changePasswordHash("hash2");
        u.changePhoto("f.png");
        users.save(u);
        User dibaca = users.findById(u.getId()).orElseThrow();
        assertEquals("Budi Baru", dibaca.getName());
        assertEquals("hash2", dibaca.getPasswordHash());
        assertEquals("f.png", dibaca.getPhotoPath());
        assertEquals(Role.USER, dibaca.getRole());
        assertEquals(1, users.findAll().size());
        users.deleteById(u.getId());
        assertTrue(users.findById(u.getId()).isEmpty());
    }

    @Test
    void complaintCrud() throws Exception {
        User u = users.save(new User(0, "budi", "Budi", "hash", Role.USER, null));
        Complaint c = complaints.save(Complaint.create(u.getId(), "AC rusak", "deskripsi", "G7", null,
                Category.AC, Urgency.TINGGI, null));
        assertTrue(c.getId() > 0);
        Complaint kedua = complaints.save(Complaint.create(u.getId(), "Wifi", "d", "G9", "Lab",
                Category.JARINGAN, Urgency.RENDAH, "f.png"));

        c.changeStatus(ComplaintStatus.DITINJAU);
        complaints.save(c);
        Complaint dibaca = complaints.findById(c.getId()).orElseThrow();
        assertEquals(ComplaintStatus.DITINJAU, dibaca.getStatus());
        assertNull(dibaca.getRoom());
        assertEquals("Lab", complaints.findById(kedua.getId()).orElseThrow().getRoom());

        Complaint diubah = complaints.save(dibaca.revise("Judul baru", "d2", "G1", "R2",
                Category.AIR, Urgency.SEDANG, null));
        assertEquals("Judul baru", complaints.findById(diubah.getId()).orElseThrow().getTitle());

        assertEquals(2, complaints.findByUserId(u.getId()).size());
        assertEquals(kedua.getId(), complaints.findAll().get(0).getId());
        complaints.deleteById(kedua.getId());
        assertTrue(complaints.findById(kedua.getId()).isEmpty());
    }

    @Test
    void riwayatDanBalasan() throws Exception {
        User u = users.save(new User(0, "budi", "Budi", "hash", Role.USER, null));
        Complaint c = complaints.save(Complaint.create(u.getId(), "AC", "d", "G7", null,
                Category.AC, Urgency.TINGGI, null));
        LocalDateTime now = LocalDateTime.now();

        StatusHistory awal = histories.save(new StatusHistory(0, c.getId(), null, ComplaintStatus.BARU, now));
        histories.save(new StatusHistory(0, c.getId(), ComplaintStatus.BARU, ComplaintStatus.DITINJAU, now));
        assertNull(histories.findById(awal.id()).orElseThrow().fromStatus());
        assertEquals(ComplaintStatus.BARU, histories.findByComplaintId(c.getId()).get(1).fromStatus());
        assertEquals(2, histories.findAll().size());
        histories.deleteById(awal.id());
        assertEquals(1, histories.findAll().size());

        Reply r = replies.save(new Reply(0, c.getId(), u.getId(), "ok", now));
        assertEquals("ok", replies.findById(r.id()).orElseThrow().message());
        assertEquals(1, replies.findAll().size());
        assertEquals(1, replies.findByComplaintId(c.getId()).size());
        replies.deleteById(r.id());
        assertTrue(replies.findAll().isEmpty());
        replies.save(new Reply(0, c.getId(), u.getId(), "lagi", now));

        histories.deleteByComplaintId(c.getId());
        replies.deleteByComplaintId(c.getId());
        assertTrue(histories.findByComplaintId(c.getId()).isEmpty());
        assertTrue(replies.findByComplaintId(c.getId()).isEmpty());
    }
}
