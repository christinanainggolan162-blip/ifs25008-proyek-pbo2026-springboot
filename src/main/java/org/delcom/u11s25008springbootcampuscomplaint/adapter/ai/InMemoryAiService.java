package org.delcom.u11s25008springbootcampuscomplaint.adapter.ai;

import org.delcom.u11s25008springbootcampuscomplaint.domain.ai.AiSuggestion;
import org.delcom.u11s25008springbootcampuscomplaint.domain.ai.ComplaintDraft;
import org.delcom.u11s25008springbootcampuscomplaint.domain.ai.IAiService;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Category;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Urgency;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.AiException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * AI berbasis kata kunci tanpa internet: dipakai untuk unit test dan sebagai mode demo
 * bila OPENAI_KEY belum diisi.
 */
public class InMemoryAiService implements IAiService {

    private static final int MAX_DRAFTS = 5;
    private static final int MAX_TITLE = 80;
    private static final Pattern BUILDING = Pattern.compile("(?i)gedung\\s+\\w+");

    @Override
    public String name() {
        return "Mode demo (tanpa AI sungguhan)";
    }

    @Override
    public AiSuggestion classify(String title, String description) throws AiException {
        String t = (title + " " + description).toLowerCase(Locale.ROOT);
        Category category = Category.LAINNYA;
        if (has(t, "wifi", "wi-fi", "internet", "jaringan", "lan ")) {
            category = Category.JARINGAN;
        } else if (has(t, "ac ", " ac", "pendingin")) {
            category = Category.AC;
        } else if (has(t, "lampu", "listrik", "stop kontak", "korsleting")) {
            category = Category.LISTRIK;
        } else if (has(t, "air", "kran", "toilet", "bocor", "wastafel")) {
            category = Category.AIR;
        } else if (has(t, "sampah", "kotor", "bau", "bersih")) {
            category = Category.KEBERSIHAN;
        } else if (has(t, "kursi", "meja", "pintu", "jendela", "papan")) {
            category = Category.FURNITUR;
        }
        Urgency urgency = Urgency.RENDAH;
        if (has(t, "korsleting", "percikan", "banjir", "darurat", "kebakaran", "roboh", "bahaya")) {
            urgency = Urgency.TINGGI;
        } else if (has(t, "rusak", "mati", "bocor", "tidak bisa", "tak berfungsi", "patah")) {
            urgency = Urgency.SEDANG;
        }
        return new AiSuggestion(category, urgency);
    }

    @Override
    public List<ComplaintDraft> generateDrafts(String prompt) throws AiException {
        List<ComplaintDraft> drafts = new ArrayList<>();
        List<String> sentences = Arrays.stream(prompt.split("[.;\\n]+"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .limit(MAX_DRAFTS)
                .toList();
        for (String sentence : sentences) {
            AiSuggestion s = classify(sentence, sentence);
            String title = sentence.length() > MAX_TITLE ? sentence.substring(0, MAX_TITLE) : sentence;
            Matcher m = BUILDING.matcher(sentence);
            String building = m.find() ? m.group() : "Belum disebutkan";
            drafts.add(new ComplaintDraft(title, sentence, building, null, s.category(), s.urgency()));
        }
        return drafts;
    }

    @Override
    public String draftReply(String title, String description, String category, String status)
            throws AiException {
        return "Terima kasih atas laporan Anda mengenai \"" + title + "\" (kategori " + category + "). "
                + "Laporan ini sudah kami terima dan saat ini berstatus " + status + ". "
                + "Tim sarana prasarana akan menindaklanjutinya secepat mungkin. "
                + "Kami akan memperbarui status laporan ini seiring perkembangan penanganan. "
                + "Terima kasih atas partisipasi Anda menjaga fasilitas kampus.";
    }

    @Override
    public String summarizeTrends(List<String> complaintLines) throws AiException {
        Map<String, Integer> byCategory = new TreeMap<>();
        Map<String, Integer> byBuilding = new TreeMap<>();
        for (String line : complaintLines) {
            String[] p = line.split("\\|");
            byCategory.merge(p[0].trim(), 1, Integer::sum);
            byBuilding.merge(p.length > 1 ? p[1].trim() : "-", 1, Integer::sum);
        }
        return "Ringkasan (mode demo)\n"
                + "- Total pengaduan dianalisis: " + complaintLines.size() + "\n"
                + "- Kategori terbanyak: " + top(byCategory) + "\n"
                + "- Gedung terbanyak dilaporkan: " + top(byBuilding) + "\n"
                + "- Saran: prioritaskan pengaduan berurgensi tinggi yang belum selesai.";
    }

    private static boolean has(String text, String... keys) {
        for (String k : keys) {
            if (text.contains(k)) {
                return true;
            }
        }
        return false;
    }

    private static String top(Map<String, Integer> counts) {
        return counts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(e -> e.getKey() + " (" + e.getValue() + ")")
                .orElse("-");
    }
}
