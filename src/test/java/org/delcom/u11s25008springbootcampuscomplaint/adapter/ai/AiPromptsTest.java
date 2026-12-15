package org.delcom.u11s25008springbootcampuscomplaint.adapter.ai;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AiPromptsTest {

    @Test
    void promptBerisiData() throws Exception {
        assertTrue(AiPrompts.SYSTEM.contains("kampus"));
        assertTrue(AiPrompts.DRAFTS_SYSTEM.contains("JSON array"));
        assertTrue(AiPrompts.classify("Judul A", "Desk B").contains("Judul A"));
        assertTrue(AiPrompts.draftReply("J", "D", "AC", "Baru").contains("Status saat ini: Baru"));
        assertTrue(AiPrompts.trends(List.of("satu", "dua")).contains("satu\ndua"));
    }
}
