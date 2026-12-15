package org.delcom.u11s25008springbootcampuscomplaint.adapter.ai;

import org.delcom.u11s25008springbootcampuscomplaint.domain.ai.ComplaintDraft;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Category;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Urgency;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.AiException;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class OpenAiAiServiceTest {

    private static String reply(String text) {
        return "{\"choices\":[{\"message\":{\"role\":\"assistant\",\"content\":\"" + MiniJson.escape(text) + "\"}}]}";
    }

    private static OpenAiAiService svc(OpenAiAiService.Transport t) {
        return new OpenAiAiService(t, "http://x/v1/chat", "kunci", "model-uji");
    }

    private static OpenAiAiService ok(String text) {
        return svc((e, k, b) -> new OpenAiAiService.Transport.Response(200, reply(text)));
    }

    @Test
    void requestBerisiModelKunciDanEndpoint() throws Exception {
        AtomicReference<String> seen = new AtomicReference<>();
        OpenAiAiService s = svc((endpoint, key, body) -> {
            seen.set(endpoint + "|" + key + "|" + body);
            return new OpenAiAiService.Transport.Response(200, reply("halo"));
        });
        assertEquals("halo", s.draftReply("t", "d", "AC", "Baru"));
        assertTrue(seen.get().startsWith("http://x/v1/chat|kunci|"));
        assertTrue(seen.get().contains("\"model\":\"model-uji\""));
        assertTrue(seen.get().contains("\"role\":\"system\""));
        assertTrue(s.name().contains("model-uji"));
    }

    @Test
    void klasifikasiRingkasanDanDraf() throws Exception {
        assertEquals(Category.AC, ok("KATEGORI: AC\nURGENSI: TINGGI").classify("t", "d").category());
        assertEquals("ringkas", ok("  ringkas ").summarizeTrends(List.of("a | b | c | d | e")));
        List<ComplaintDraft> d = ok("[{\"title\":\"T\",\"description\":\"D\",\"building\":\"G\","
                + "\"room\":\"\",\"category\":\"AIR\",\"urgency\":\"TINGGI\"}]").generateDrafts("bocor");
        assertEquals(1, d.size());
        assertEquals(Urgency.TINGGI, d.get(0).urgency());
    }

    @Test
    void statusBukan200() throws Exception {
        OpenAiAiService denganPesan = svc((e, k, b) ->
                new OpenAiAiService.Transport.Response(401, "{\"error\":{\"message\":\"kunci salah\"}}"));
        String m = assertThrows(AiException.class, () -> denganPesan.draftReply("t", "d", "c", "s")).getMessage();
        assertTrue(m.contains("status 401"));
        assertTrue(m.contains("kunci salah"));

        OpenAiAiService tanpaPesan = svc((e, k, b) -> new OpenAiAiService.Transport.Response(500, "gagal"));
        String m2 = assertThrows(AiException.class, () -> tanpaPesan.draftReply("t", "d", "c", "s")).getMessage();
        assertTrue(m2.endsWith("(status 500)"));
    }

    @Test
    void responsKosong() throws Exception {
        OpenAiAiService s = svc((e, k, b) -> new OpenAiAiService.Transport.Response(200, "{\"choices\":[]}"));
        assertThrows(AiException.class, () -> s.draftReply("t", "d", "c", "s"));
        assertThrows(AiException.class, () -> ok("   ").draftReply("t", "d", "c", "s"));
    }

    @Test
    void kesalahanJaringan() throws Exception {
        OpenAiAiService s = svc((e, k, b) -> {
            throw new IOException("putus");
        });
        AiException ex = assertThrows(AiException.class, () -> s.draftReply("t", "d", "c", "s"));
        assertTrue(ex.getMessage().contains("putus"));
        assertInstanceOf(IOException.class, ex.getCause());
    }

    @Test
    void dibatalkan() throws Exception {
        OpenAiAiService s = svc((e, k, b) -> {
            throw new InterruptedException("stop");
        });
        AiException ex = assertThrows(AiException.class, () -> s.draftReply("t", "d", "c", "s"));
        assertTrue(ex.getMessage().contains("dibatalkan"));
        assertTrue(Thread.interrupted());
    }
}
