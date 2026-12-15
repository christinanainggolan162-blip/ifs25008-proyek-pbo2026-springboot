package org.delcom.u11s25008springbootcampuscomplaint.adapter.ai;

import org.delcom.u11s25008springbootcampuscomplaint.domain.ai.ComplaintDraft;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Category;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Urgency;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.AiException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AiDraftParserTest {

    private static String item(String title, String desc, String building, String room, String cat, String urg) {
        StringBuilder sb = new StringBuilder("{");
        if (title != null) sb.append("\"title\":\"").append(title).append("\",");
        if (desc != null) sb.append("\"description\":\"").append(desc).append("\",");
        if (building != null) sb.append("\"building\":\"").append(building).append("\",");
        if (room != null) sb.append("\"room\":\"").append(room).append("\",");
        if (cat != null) sb.append("\"category\":\"").append(cat).append("\",");
        if (urg != null) sb.append("\"urgency\":\"").append(urg).append("\",");
        sb.append("\"x\":\"y\"}");
        return sb.toString();
    }

    @Test
    void parseDalamCodeFence() throws Exception {
        String raw = "```json\n[" + item("AC mati", "AC kelas mati", "Gedung 7", "R201", "ac", "sedang") + "]\n```";
        List<ComplaintDraft> d = AiDraftParser.parse(raw);
        assertEquals(1, d.size());
        assertEquals("AC mati", d.get(0).title());
        assertEquals(Category.AC, d.get(0).category());
        assertEquals(Urgency.SEDANG, d.get(0).urgency());
        assertEquals("R201", d.get(0).room());
    }

    @Test
    void itemTidakValidDibuang() throws Exception {
        String raw = "[" + String.join(",",
                item(null, "d", "g", null, "AC", "RENDAH"),
                item("t", " ", "g", null, "AC", "RENDAH"),
                item("t", "d", null, null, "AC", "RENDAH"),
                item("t", "d", "g", null, "XYZ", "RENDAH"),
                item("t", "d", "g", null, null, "RENDAH"),
                item("t", "d", "g", null, "AC", null),
                item("t", "d", "g", null, "AC", "NGAWUR"),
                item("Valid", "d", "g", null, "AIR", "TINGGI")) + "]";
        List<ComplaintDraft> d = AiDraftParser.parse(raw);
        assertEquals(1, d.size());
        assertEquals("Valid", d.get(0).title());
        assertNull(d.get(0).room());
    }

    @Test
    void ruanganKosongDanTeksPanjangDipotong() throws Exception {
        String raw = "[" + item("T".repeat(200), "d", "g", "  ", "AC", "RENDAH") + ","
                + item("t", "d", "g", "r".repeat(150), "AC", "RENDAH") + "]";
        List<ComplaintDraft> d = AiDraftParser.parse(raw);
        assertEquals(150, d.get(0).title().length());
        assertNull(d.get(0).room());
        assertEquals(100, d.get(1).room().length());
    }

    @Test
    void tanpaItemValidMelemparAiException() throws Exception {
        assertThrows(AiException.class, () -> AiDraftParser.parse("maaf saya tidak bisa"));
        assertThrows(AiException.class, () -> AiDraftParser.parse("[]"));
    }

    @Test
    void stripFence() throws Exception {
        assertEquals("[1]", AiDraftParser.stripFence("```json\n[1]\n```"));
        assertEquals("", AiDraftParser.stripFence("```"));
        assertEquals("[1]", AiDraftParser.stripFence("```json\n[1]"));
        assertEquals("[1]", AiDraftParser.stripFence("  [1] "));
    }
}
