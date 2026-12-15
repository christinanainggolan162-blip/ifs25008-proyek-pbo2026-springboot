package org.delcom.u11s25008springbootcampuscomplaint.domain.ai;

import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.AiException;

import java.util.List;

/** Port layanan AI. Implementasi nyata (OpenAI-compatible) dan InMemory ada di adapter/ai. */
public interface IAiService {

    /** Nama penyedia yang sedang aktif, untuk ditampilkan ke pengguna. */
    String name();

    AiSuggestion classify(String title, String description) throws AiException;

    String draftReply(String title, String description, String category, String status) throws AiException;

    String summarizeTrends(List<String> complaintLines) throws AiException;

    /** Generate AI: mengubah cerita bebas pengguna menjadi daftar draf pengaduan terstruktur. */
    List<ComplaintDraft> generateDrafts(String prompt) throws AiException;
}
