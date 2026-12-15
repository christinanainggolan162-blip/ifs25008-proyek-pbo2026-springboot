package org.delcom.u11s25008springbootcampuscomplaint.domain;

import org.delcom.u11s25008springbootcampuscomplaint.domain.ai.AiSuggestion;
import org.delcom.u11s25008springbootcampuscomplaint.domain.ai.ComplaintDraft;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Category;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.ComplaintStats;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.ComplaintStatus;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Reply;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Role;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.StatusHistory;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Urgency;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.User;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.AccessDeniedException;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.AiException;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.DomainException;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.EntityNotFoundException;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.*;

class EntitiesTest {

    @Test
    void user() throws Exception {
        User u = new User(1, "budi", "Budi", "hash", Role.USER, null);
        assertEquals(1, u.getId());
        assertEquals("budi", u.getUsername());
        assertEquals("Budi", u.getName());
        assertEquals("hash", u.getPasswordHash());
        assertEquals(Role.USER, u.getRole());
        assertNull(u.getPhotoPath());
        assertFalse(u.isAdmin());
        assertTrue(new User(2, "a", "A", "h", Role.ADMIN, null).isAdmin());
        assertEquals(9, u.withId(9).getId());

        u.rename("  Budi Baru ");
        assertEquals("Budi Baru", u.getName());
        assertThrows(ValidationException.class, () -> u.rename(null));
        assertThrows(ValidationException.class, () -> u.rename("  "));
        u.changePasswordHash("h2");
        u.changePhoto("f.png");
        assertEquals("h2", u.getPasswordHash());
        assertEquals("f.png", u.getPhotoPath());
    }

    @Test
    void records() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        Reply r = new Reply(0, 5, 2, "ok", now);
        Reply r2 = r.withId(4);
        assertEquals(4, r2.id());
        assertEquals(5, r2.complaintId());
        assertEquals(2, r2.adminId());
        assertEquals("ok", r2.message());
        assertEquals(now, r2.createdAt());

        StatusHistory h = new StatusHistory(0, 5, null, ComplaintStatus.BARU, now).withId(3);
        assertEquals(3, h.id());
        assertEquals(5, h.complaintId());
        assertNull(h.fromStatus());
        assertEquals(ComplaintStatus.BARU, h.toStatus());
        assertEquals(now, h.changedAt());

        ComplaintDraft d = new ComplaintDraft("t", "d", "g", "r", Category.AC, Urgency.TINGGI);
        assertEquals("t", d.title());
        assertEquals("d", d.description());
        assertEquals("g", d.building());
        assertEquals("r", d.room());
        assertEquals(Category.AC, d.category());
        assertEquals(Urgency.TINGGI, d.urgency());

        Map<ComplaintStatus, Long> byStatus = new EnumMap<>(ComplaintStatus.class);
        for (ComplaintStatus s : ComplaintStatus.values()) {
            byStatus.put(s, 1L);
        }
        ComplaintStats stats = new ComplaintStats(5, byStatus, new EnumMap<>(Category.class), new TreeMap<>(), 2);
        assertEquals(5, stats.total());
        assertEquals(5, stats.byStatus().size());
        assertTrue(stats.byCategory().isEmpty());
        assertTrue(stats.byBuilding().isEmpty());
        assertEquals(2, stats.urgentOpen());
        assertEquals(2, stats.inProgress());
    }

    @Test
    void parseSaranAi() throws Exception {
        AiSuggestion kosong = AiSuggestion.parse(null);
        assertEquals(Category.LAINNYA, kosong.category());
        assertEquals(Urgency.SEDANG, kosong.urgency());
        AiSuggestion rusak = AiSuggestion.parse("ngawur total");
        assertEquals(Category.LAINNYA, rusak.category());
        AiSuggestion ok = AiSuggestion.parse("KATEGORI: AC\nURGENSI: tinggi\ncatatan lain");
        assertEquals(Category.AC, ok.category());
        assertEquals(Urgency.TINGGI, ok.urgency());
        assertEquals(Category.JARINGAN, AiSuggestion.parse("Kategori JARINGAN").category());
        AiSuggestion takDikenal = AiSuggestion.parse("KATEGORI: XYZ\nURGENSI: ???");
        assertEquals(Category.LAINNYA, takDikenal.category());
        assertEquals(Urgency.SEDANG, takDikenal.urgency());
    }

    @Test
    void exception() throws Exception {
        Throwable cause = new RuntimeException("sebab");
        assertEquals("m", new DomainException("m").getMessage());
        assertSame(cause, new DomainException("m", cause).getCause());
        assertEquals("m", new AiException("m").getMessage());
        assertSame(cause, new AiException("m", cause).getCause());
        assertEquals("x", new AccessDeniedException("x").getMessage());
        assertEquals("x", new ValidationException("x").getMessage());
        assertEquals("Pengaduan dengan ID 5 tidak ditemukan", new EntityNotFoundException("Pengaduan", 5).getMessage());
        assertTrue(new ValidationException("x") instanceof DomainException);
    }

    @Test
    void texts() throws Exception {
        assertTrue(Texts.isBlank(null));
        assertTrue(Texts.isBlank("  "));
        assertFalse(Texts.isBlank("a"));
    }
}
