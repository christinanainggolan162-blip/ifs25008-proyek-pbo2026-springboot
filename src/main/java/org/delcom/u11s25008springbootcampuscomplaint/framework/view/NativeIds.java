package org.delcom.u11s25008springbootcampuscomplaint.framework.view;

import com.vaadin.flow.component.Component;

/** Memberi id pada elemen <input slot="input"> native milik field Vaadin (untuk pengujian). */
final class NativeIds {

    private NativeIds() {
    }

    static void set(Component field, String id) {
        field.getElement().executeJs(
                "customElements.whenDefined(this.localName).then(() => requestAnimationFrame(() => {"
                        + " const i = this.querySelector('input'); if (i) { i.id = $0; } }));", id);
    }
}
