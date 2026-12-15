package org.delcom.u11s25008springbootcampuscomplaint.adapter.ai;

import org.delcom.u11s25008springbootcampuscomplaint.domain.Texts;
import org.delcom.u11s25008springbootcampuscomplaint.domain.ai.AiSuggestion;
import org.delcom.u11s25008springbootcampuscomplaint.domain.ai.ComplaintDraft;
import org.delcom.u11s25008springbootcampuscomplaint.domain.ai.IAiService;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.AiException;

import java.io.IOException;
import java.util.List;

/**
 * Adapter AI untuk API OpenAI-compatible (POST {OPENAI_ENDPOINT}, format chat completions).
 * Konfigurasi: OPENAI_ENDPOINT, OPENAI_KEY, OPENAI_MODEL.
 */
public class OpenAiAiService implements IAiService {

    /** Lapisan HTTP yang bisa diganti stub di test (tidak memanggil API nyata di CI). */
    public interface Transport {
        Response post(String endpoint, String apiKey, String body) throws IOException, InterruptedException;

        record Response(int status, String body) {
        }
    }

    private final Transport transport;
    private final String endpoint;
    private final String apiKey;
    private final String model;

    public OpenAiAiService(Transport transport, String endpoint, String apiKey, String model) {
        this.transport = transport;
        this.endpoint = endpoint;
        this.apiKey = apiKey;
        this.model = model;
    }

    @Override
    public String name() {
        return "OpenAI-compatible (" + model + ")";
    }

    @Override
    public AiSuggestion classify(String title, String description) throws AiException {
        return AiSuggestion.parse(ask(AiPrompts.SYSTEM, AiPrompts.classify(title, description)));
    }

    @Override
    public List<ComplaintDraft> generateDrafts(String prompt) throws AiException {
        return AiDraftParser.parse(ask(AiPrompts.DRAFTS_SYSTEM, prompt));
    }

    @Override
    public String draftReply(String title, String description, String category, String status)
            throws AiException {
        return ask(AiPrompts.SYSTEM, AiPrompts.draftReply(title, description, category, status));
    }

    @Override
    public String summarizeTrends(List<String> complaintLines) throws AiException {
        return ask(AiPrompts.SYSTEM, AiPrompts.trends(complaintLines));
    }

    private String ask(String system, String user) throws AiException {
        String body = "{\"model\":\"" + MiniJson.escape(model) + "\",\"temperature\":0.2,\"messages\":["
                + "{\"role\":\"system\",\"content\":\"" + MiniJson.escape(system) + "\"},"
                + "{\"role\":\"user\",\"content\":\"" + MiniJson.escape(user) + "\"}]}";
        Transport.Response response;
        try {
            response = transport.post(endpoint, apiKey, body);
        } catch (IOException e) {
            throw new AiException("Gagal menghubungi layanan AI: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AiException("Permintaan AI dibatalkan", e);
        }
        if (response.status() != 200) {
            String detail = MiniJson.firstString(response.body(), "message");
            throw new AiException("Layanan AI menolak permintaan (status " + response.status() + ")"
                    + (detail == null ? "" : ": " + detail));
        }
        String text = MiniJson.firstString(response.body(), "content");
        if (Texts.isBlank(text)) {
            throw new AiException("Respons AI kosong atau tidak dikenali");
        }
        return text.trim();
    }
}
