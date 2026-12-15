package org.delcom.u11s25008springbootcampuscomplaint.domain.ai;

import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Category;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Urgency;

import java.util.Locale;

/** Saran klasifikasi dari AI. */
public record AiSuggestion(Category category, Urgency urgency) {

    /**
     * Membaca balasan teks dua baris:
     * KATEGORI: AC
     * URGENSI: SEDANG
     * Nilai yang tidak dikenali jatuh ke LAINNYA / SEDANG.
     */
    public static AiSuggestion parse(String text) {
        Category category = Category.LAINNYA;
        Urgency urgency = Urgency.SEDANG;
        if (text != null) {
            for (String line : text.split("\\R")) {
                String l = line.trim().toUpperCase(Locale.ROOT);
                if (l.startsWith("KATEGORI")) {
                    category = firstMatch(l, Category.values(), category);
                } else if (l.startsWith("URGENSI")) {
                    urgency = firstMatch(l, Urgency.values(), urgency);
                }
            }
        }
        return new AiSuggestion(category, urgency);
    }

    private static <E extends Enum<E>> E firstMatch(String line, E[] values, E fallback) {
        int colon = line.indexOf(':');
        String value = colon >= 0 ? line.substring(colon + 1) : line;
        for (E e : values) {
            if (value.contains(e.name())) {
                return e;
            }
        }
        return fallback;
    }
}
