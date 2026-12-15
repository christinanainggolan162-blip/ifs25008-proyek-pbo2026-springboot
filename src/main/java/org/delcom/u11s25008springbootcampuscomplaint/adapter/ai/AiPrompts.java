package org.delcom.u11s25008springbootcampuscomplaint.adapter.ai;

import java.util.List;

/** Kumpulan prompt berbahasa Indonesia. */
final class AiPrompts {

    static final String SYSTEM = "Kamu adalah asisten sarana prasarana kampus.";

    /** Prompt sistem Generate AI: wajib JSON array saja, semua nilai bertipe string. */
    static final String DRAFTS_SYSTEM = """
            Kamu adalah asisten pengaduan fasilitas kampus. Ubah cerita pengguna menjadi pengaduan terstruktur.
            Kembalikan HANYA JSON array, tanpa teks lain dan tanpa markdown:
            [{"title":string,"description":string,"building":string,"room":string,"category":string,"urgency":string}]
            category salah satu dari LISTRIK, AIR, AC, JARINGAN, KEBERSIHAN, FURNITUR, LAINNYA.
            urgency salah satu dari RENDAH, SEDANG, TINGGI (TINGGI bila ada risiko keselamatan).
            Semua nilai berupa string. Kosongkan room bila tidak disebut. Maksimal 5 item.""";

    private AiPrompts() {
    }

    static String classify(String title, String description) {
        return """
                Klasifikasikan pengaduan fasilitas kampus berikut.
                Balas HANYA dengan dua baris persis seperti format ini, tanpa teks lain:
                KATEGORI: <salah satu dari LISTRIK, AIR, AC, JARINGAN, KEBERSIHAN, FURNITUR, LAINNYA>
                URGENSI: <salah satu dari RENDAH, SEDANG, TINGGI>
                TINGGI dipakai bila ada risiko keselamatan (korsleting, banjir, roboh) atau fasilitas vital mati total.

                Judul: %s
                Deskripsi: %s
                """.formatted(title, description);
    }

    static String draftReply(String title, String description, String category, String status) {
        return """
                Tulis balasan singkat (3-5 kalimat), sopan, dan profesional dalam bahasa Indonesia
                untuk mahasiswa yang mengadu. Jangan menjanjikan tanggal pasti. Jangan menyebut nama.
                Akhiri dengan ucapan terima kasih.

                Judul: %s
                Deskripsi: %s
                Kategori: %s
                Status saat ini: %s
                """.formatted(title, description, category, status);
    }

    static String trends(List<String> lines) {
        return """
                Berikut daftar pengaduan fasilitas kampus dengan format: kategori | gedung | urgensi | status | judul.
                Ringkas tren utamanya dalam bahasa Indonesia, maksimal 6 poin singkat: kategori paling sering,
                gedung paling bermasalah, masalah urgensi tinggi yang belum selesai, dan satu saran tindakan.

                %s
                """.formatted(String.join("\n", lines));
    }
}
