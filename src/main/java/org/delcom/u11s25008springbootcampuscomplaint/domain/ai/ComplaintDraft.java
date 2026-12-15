package org.delcom.u11s25008springbootcampuscomplaint.domain.ai;

import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Category;
import org.delcom.u11s25008springbootcampuscomplaint.domain.entity.Urgency;

/** Draf pengaduan hasil Generate AI; ditampilkan sebagai preview sebelum disimpan. */
public record ComplaintDraft(String title, String description, String building, String room,
                             Category category, Urgency urgency) {
}
