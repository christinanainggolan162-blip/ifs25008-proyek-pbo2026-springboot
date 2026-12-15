package org.delcom.u11s25008springbootcampuscomplaint.adapter.repository;

import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryRepositoriesTest {

    private final LocalDateTime now = LocalDateTime.now();

    @Test
    void userRepository() throws Exception {
        InMemoryUserRepository r = new InMemoryUserRepository();
        User u = r.save(new User(0, "Budi", "Budi", "h", Role.USER, null));
        assertEquals(1, u.getId());
        assertEquals(2, r.save(new User(0, "sari", "Sari", "h", Role.USER, null)).getId());
        u.rename("Budi Baru");
        r.save(u);
        assertEquals("Budi Baru", r.findById(1).orElseThrow().getName());
        assertEquals(2, r.findAll().size());
        assertTrue(r.findByUsername("BUDI").isPresent());
        assertTrue(r.findByUsername("zzz").isEmpty());
        assertTrue(r.findById(99).isEmpty());
        r.deleteById(1);
        assertEquals(1, r.findAll().size());
    }

    @Test
    void complaintRepository() throws Exception {
        InMemoryComplaintRepository r = new InMemoryComplaintRepository();
        r.save(Complaint.create(1, "a", "d", "g", null, Category.AC, Urgency.SEDANG, null));
        r.save(Complaint.create(2, "b", "d", "g", null, Category.AC, Urgency.SEDANG, null));
        assertEquals(1, r.findByUserId(1).size());
        assertEquals(0, r.findByUserId(3).size());
    }

    @Test
    void replyDanRiwayat() throws Exception {
        InMemoryReplyRepository replies = new InMemoryReplyRepository();
        replies.save(new Reply(0, 1, 9, "a", now));
        replies.save(new Reply(0, 1, 9, "b", now));
        replies.save(new Reply(0, 2, 9, "c", now));
        assertEquals(2, replies.findByComplaintId(1).size());
        replies.deleteByComplaintId(1);
        assertEquals(0, replies.findByComplaintId(1).size());
        assertEquals(1, replies.findAll().size());

        InMemoryStatusHistoryRepository h = new InMemoryStatusHistoryRepository();
        h.save(new StatusHistory(0, 1, null, ComplaintStatus.BARU, now));
        h.save(new StatusHistory(0, 2, null, ComplaintStatus.BARU, now));
        assertEquals(1, h.findByComplaintId(1).size());
        h.deleteByComplaintId(1);
        assertEquals(0, h.findByComplaintId(1).size());
        assertEquals(1, h.findAll().size());
    }
}
