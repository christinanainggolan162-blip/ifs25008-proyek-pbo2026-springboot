package org.delcom.u11s25008springbootcampuscomplaint.adapter.ai;

import org.delcom.u11s25008springbootcampuscomplaint.domain.ai.AiSuggestion;
import org.delcom.u11s25008springbootcampuscomplaint.domain.ai.ComplaintDraft;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Category;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Urgency;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryAiServiceTest {

    private final InMemoryAiService ai = new InMemoryAiService();

    private void check(String title, String desc, Category c, Urgency u) throws Exception {
        AiSuggestion s = ai.classify(title, desc);
        assertEquals(c, s.category(), title);
        assertEquals(u, s.urgency(), title);
    }

    @Test
    void klasifikasi() throws Exception {
        check("Wifi lambat", "Internet di lab sering putus", Category.JARINGAN, Urgency.RENDAH);
        check("AC rusak", "ruang kelas tidak dingin", Category.AC, Urgency.SEDANG);
        check("Stop kontak", "Ada percikan api, korsleting", Category.LISTRIK, Urgency.TINGGI);
        check("Kran bocor", "Air menetes terus", Category.AIR, Urgency.SEDANG);
        check("Sampah menumpuk", "Bau tidak sedap di koridor", Category.KEBERSIHAN, Urgency.RENDAH);
        check("Kursi patah", "Kaki kursi di kelas patah", Category.FURNITUR, Urgency.SEDANG);
        check("Saran", "Mohon tambah tempat parkir", Category.LAINNYA, Urgency.RENDAH);
        check("Banjir", "Air banjir masuk ruangan", Category.AIR, Urgency.TINGGI);
    }

    @Test
    void generateDraf() throws Exception {
        List<ComplaintDraft> d = ai.generateDrafts("AC di Gedung 7 R201 mati. Wifi lab sering putus; Kursi patah");
        assertEquals(3, d.size());
        assertEquals(Category.AC, d.get(0).category());
        assertEquals("Gedung 7", d.get(0).building());
        assertEquals(Urgency.SEDANG, d.get(0).urgency());
        assertEquals(Category.JARINGAN, d.get(1).category());
        assertEquals("Belum disebutkan", d.get(1).building());
        assertNull(d.get(1).room());
        assertEquals(Category.FURNITUR, d.get(2).category());
        assertEquals("Wifi lab sering putus", d.get(1).description());
    }

    @Test
    void generateDrafPanjangBanyakDanKosong() throws Exception {
        List<ComplaintDraft> panjang = ai.generateDrafts("Lampu " + "x".repeat(100));
        assertEquals(80, panjang.get(0).title().length());
        assertEquals(5, ai.generateDrafts("a.b.c.d.e.f.g").size());
        assertTrue(ai.generateDrafts("...").isEmpty());
    }

    @Test
    void balasanDanRingkasan() throws Exception {
        assertTrue(ai.draftReply("Judul", "d", "AC", "Baru").contains("Judul"));
        String s = ai.summarizeTrends(List.of(
                "AC | Gedung 7 | Sedang | Baru | a",
                "AC | Gedung 7 | Tinggi | Baru | b",
                "Air | Gedung 3 | Rendah | Baru | c",
                "tanpa pipe"));
        assertTrue(s.contains("AC (2)"));
        assertTrue(s.contains("Gedung 7 (2)"));
        assertTrue(s.contains("Total pengaduan dianalisis: 4"));
        assertTrue(ai.summarizeTrends(List.of()).contains("Kategori terbanyak: -"));
        assertTrue(ai.name().contains("demo"));
    }

    @Test
    void generateDrafPotonganKosongSetelahTrimDiabaikan() throws Exception {
        assertEquals(2, ai.generateDrafts("AC mati. ; Kursi patah").size());
        assertTrue(ai.generateDrafts("   ").isEmpty());
    }}
