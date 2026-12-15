package org.delcom.u11s25008springbootcampuscomplaint.usecase;

import org.delcom.u11s25008springbootcampuscomplaint.domain.Texts;
import org.delcom.u11s25008springbootcampuscomplaint.domain.ai.AiSuggestion;
import org.delcom.u11s25008springbootcampuscomplaint.domain.ai.ComplaintDraft;
import org.delcom.u11s25008springbootcampuscomplaint.domain.ai.IAiService;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Complaint;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.User;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.AccessDeniedException;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.AiException;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.DomainException;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.ValidationException;

import java.util.List;

/** Fitur AI: Generate draf pengaduan, klasifikasi, draf balasan, ringkasan tren. AI hanya memberi saran. */
public class AiAssistantUseCase {

    public static final int MAX_PROMPT = 1000;

    private static final int MAX_TREND_LINES = 60;

    private final IAiService ai;

    public AiAssistantUseCase(IAiService ai) {
        this.ai = ai;
    }

    public String providerName() {
        return ai.name();
    }

    public AiSuggestion suggest(String title, String description) throws DomainException {
        if (Texts.isBlank(title) || Texts.isBlank(description)) {
            throw new ValidationException("Isi judul dan deskripsi dulu sebelum meminta saran AI");
        }
        return ai.classify(title.trim(), description.trim());
    }

    /** Generate AI: prompt bebas -> daftar draf pengaduan (belum disimpan; tampilkan sebagai preview). */
    public List<ComplaintDraft> generateDrafts(User actor, String prompt) throws DomainException {
        if (actor == null) {
            throw new AccessDeniedException("Silakan login terlebih dahulu");
        }
        if (Texts.isBlank(prompt)) {
            throw new ValidationException("Tulis dulu permintaan untuk AI");
        }
        if (prompt.trim().length() > MAX_PROMPT) {
            throw new ValidationException("Permintaan maksimal " + MAX_PROMPT + " karakter");
        }
        List<ComplaintDraft> drafts = ai.generateDrafts(prompt.trim());
        if (drafts == null || drafts.isEmpty()) {
            throw new AiException("AI tidak menghasilkan draf pengaduan");
        }
        return drafts;
    }

    public String draftReply(User actor, Complaint c) throws DomainException {
        requireAdmin(actor);
        return ai.draftReply(c.getTitle(), c.getDescription(),
                c.getCategory().getLabel(), c.getStatus().getLabel());
    }

    public String summarizeTrends(User actor, List<Complaint> complaints) throws DomainException {
        requireAdmin(actor);
        if (complaints.isEmpty()) {
            throw new ValidationException("Belum ada pengaduan untuk diringkas");
        }
        List<String> lines = complaints.stream()
                .limit(MAX_TREND_LINES)
                .map(c -> c.getCategory().getLabel() + " | " + c.getBuilding() + " | "
                        + c.getUrgency().getLabel() + " | " + c.getStatus().getLabel() + " | " + c.getTitle())
                .toList();
        String result = ai.summarizeTrends(lines);
        if (Texts.isBlank(result)) {
            throw new AiException("AI tidak mengembalikan ringkasan");
        }
        return result;
    }

    private void requireAdmin(User actor) throws AccessDeniedException {
        if (actor == null || !actor.isAdmin()) {
            throw new AccessDeniedException("Fitur ini hanya untuk admin");
        }
    }
}
