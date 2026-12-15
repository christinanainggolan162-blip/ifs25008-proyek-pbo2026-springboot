package org.delcom.u11s25008springbootcampuscomplaint.usecase;

import org.delcom.u11s25008springbootcampuscomplaint.adapter.ai.InMemoryAiService;
import org.delcom.u11s25008springbootcampuscomplaint.domain.ai.AiSuggestion;
import org.delcom.u11s25008springbootcampuscomplaint.domain.ai.ComplaintDraft;
import org.delcom.u11s25008springbootcampuscomplaint.domain.ai.IAiService;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.*;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.AccessDeniedException;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.AiException;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AiAssistantUseCaseTest {

    /** AI palsu yang hasilnya bisa diatur untuk menguji kasus tepi. */
    private static class StubAi implements IAiService {
        List<ComplaintDraft> drafts;
        String summary;

        @Override public String name() { return "stub"; }
        @Override public AiSuggestion classify(String t, String d) { return new AiSuggestion(Category.AC, Urgency.RENDAH); }
        @Override public String draftReply(String t, String d, String c, String s) { return "balasan"; }
        @Override public String summarizeTrends(List<String> lines) { return summary; }
        @Override public List<ComplaintDraft> generateDrafts(String prompt) { return drafts; }
    }

    private final AiAssistantUseCase ai = new AiAssistantUseCase(new InMemoryAiService());
    private final User admin = new User(1, "admin", "Admin", "h", Role.ADMIN, null);
    private final User user = new User(2, "budi", "Budi", "h", Role.USER, null);

    private Complaint complaint() throws Exception {
        return Complaint.create(2, "AC rusak", "tidak dingin", "G7", null, Category.AC, Urgency.SEDANG, null);
    }

    @Test
    void saranKlasifikasi() throws Exception {
        assertEquals(Category.JARINGAN, ai.suggest("Wifi lambat", "Internet di lab sering putus").category());
        assertEquals("Mode demo (tanpa AI sungguhan)", ai.providerName());
        assertThrows(ValidationException.class, () -> ai.suggest(null, "x"));
        assertThrows(ValidationException.class, () -> ai.suggest("", "x"));
        assertThrows(ValidationException.class, () -> ai.suggest("x", null));
        assertThrows(ValidationException.class, () -> ai.suggest("x", " "));
    }

    @Test
    void generateDraf() throws Exception {
        assertThrows(AccessDeniedException.class, () -> ai.generateDrafts(null, "x"));
        assertThrows(ValidationException.class, () -> ai.generateDrafts(user, null));
        assertThrows(ValidationException.class, () -> ai.generateDrafts(user, "  "));
        assertThrows(ValidationException.class, () -> ai.generateDrafts(user, "x".repeat(1001)));
        List<ComplaintDraft> drafts = ai.generateDrafts(user, "AC di Gedung 7 mati. Wifi lab putus");
        assertEquals(2, drafts.size());

        StubAi stub = new StubAi();
        AiAssistantUseCase withStub = new AiAssistantUseCase(stub);
        stub.drafts = null;
        assertThrows(AiException.class, () -> withStub.generateDrafts(user, "x"));
        stub.drafts = new ArrayList<>();
        assertThrows(AiException.class, () -> withStub.generateDrafts(user, "x"));
    }

    @Test
    void drafBalasanDanTrenHanyaUntukAdmin() throws Exception {
        Complaint c = complaint();
        assertFalse(ai.draftReply(admin, c).isBlank());
        assertThrows(AccessDeniedException.class, () -> ai.draftReply(user, c));
        assertThrows(AccessDeniedException.class, () -> ai.draftReply(null, c));
        assertTrue(ai.summarizeTrends(admin, List.of(c)).contains("Total"));
        assertThrows(ValidationException.class, () -> ai.summarizeTrends(admin, List.of()));
        assertThrows(AccessDeniedException.class, () -> ai.summarizeTrends(user, List.of(c)));
    }

    @Test
    void ringkasanKosongDariAiDitolakDanBarisDibatasi() throws Exception {
        StubAi stub = new StubAi();
        AiAssistantUseCase withStub = new AiAssistantUseCase(stub);
        Complaint c = complaint();
        stub.summary = "  ";
        assertThrows(AiException.class, () -> withStub.summarizeTrends(admin, List.of(c)));
        stub.summary = "ringkasan";
        List<Complaint> banyak = new ArrayList<>();
        for (int i = 0; i < 70; i++) {
            banyak.add(c);
        }
        assertEquals("ringkasan", withStub.summarizeTrends(admin, banyak));
    }
}
