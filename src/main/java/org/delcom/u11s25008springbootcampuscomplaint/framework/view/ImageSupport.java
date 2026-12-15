package org.delcom.u11s25008springbootcampuscomplaint.framework.view;

import com.vaadin.flow.component.html.Image;

/** Membuat komponen gambar dari file unggahan yang disajikan publik di /uploads/**. */
final class ImageSupport {

    private ImageSupport() {
    }

    static Image of(String fileName, String alt) {
        return new Image("/uploads/" + fileName, alt);
    }

    /** Thumbnail kecil yang bila diklik membuka modal zoom. */
    static Image thumbnail(String fileName) {
        Image image = of(fileName, "Foto bukti");
        image.setWidth("44px");
        image.setHeight("44px");
        image.getStyle().set("object-fit", "cover").set("border-radius", "6px").set("cursor", "zoom-in");
        image.addClickListener(e -> new ImagePreviewDialog(fileName).open());
        return image;
    }
}
