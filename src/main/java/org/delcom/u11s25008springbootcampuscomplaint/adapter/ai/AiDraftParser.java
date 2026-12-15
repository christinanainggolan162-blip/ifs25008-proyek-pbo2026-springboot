package org.delcom.u11s25008springbootcampuscomplaint.adapter.ai;

import org.delcom.u11s25008springbootcampuscomplaint.domain.ai.ComplaintDraft;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Category;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Complaint;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Urgency;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.AiException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Membaca balasan AI (JSON array) menjadi draf pengaduan: membuang pagar markdown,
 * membuang item yang tidak valid, dan melempar AiException bila tidak ada item valid.
 */
final class AiDraftParser {

    private static final int MAX_DESCRIPTION = 2000;

    private AiDraftParser() {
    }

    static List<ComplaintDraft> parse(String raw) throws AiException {
        List<ComplaintDraft> drafts = new ArrayList<>();
        for (String obj : MiniJson.objects(stripFence(raw))) {
            ComplaintDraft d = toDraft(obj);
            if (d != null) {
                drafts.add(d);
            }
        }
        if (drafts.isEmpty()) {
            throw new AiException("AI tidak mengembalikan pengaduan yang valid");
        }
        return drafts;
    }

    /** Membuang ```json ... ``` bila balasan dibungkus code fence. */
    static String stripFence(String raw) {
        String t = raw.trim();
        if (t.startsWith("```")) {
            int newline = t.indexOf('\n');
            t = newline < 0 ? "" : t.substring(newline + 1);
            if (t.endsWith("```")) {
                t = t.substring(0, t.length() - 3);
            }
        }
        return t.trim();
    }

    private static ComplaintDraft toDraft(String obj) {
        String title = clean(MiniJson.firstString(obj, "title"), Complaint.MAX_TITLE);
        String description = clean(MiniJson.firstString(obj, "description"), MAX_DESCRIPTION);
        String building = clean(MiniJson.firstString(obj, "building"), Complaint.MAX_BUILDING);
        String room = clean(MiniJson.firstString(obj, "room"), Complaint.MAX_ROOM);
        Category category = enumOf(Category.class, MiniJson.firstString(obj, "category"));
        Urgency urgency = enumOf(Urgency.class, MiniJson.firstString(obj, "urgency"));
        if (title == null || description == null || building == null || category == null || urgency == null) {
            return null;
        }
        return new ComplaintDraft(title, description, building, room, category, urgency);
    }

    private static String clean(String value, int max) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String t = value.trim();
        return t.length() > max ? t.substring(0, max) : t;
    }

    private static <E extends Enum<E>> E enumOf(Class<E> type, String value) {
        if (value == null) {
            return null;
        }
        try {
            return Enum.valueOf(type, value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
