package org.delcom.u11s25008springbootcampuscomplaint.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;

/** Modal zoom gambar: klik gambar untuk bergantian antara 1.0x dan 1.8x. */
public class ImagePreviewDialog extends Dialog {

    private boolean zoomed;

    public ImagePreviewDialog(String fileName) {
        setHeaderTitle("Foto bukti (klik untuk zoom)");
        Image image = ImageSupport.of(fileName, "Foto bukti");
        image.setMaxWidth("70vw");
        image.setMaxHeight("65vh");
        image.getStyle().set("cursor", "zoom-in")
                .set("transition", "transform .2s ease")
                .set("transform", "scale(1)")
                .set("transform-origin", "center center");
        image.addClickListener(e -> {
            zoomed = !zoomed;
            image.getStyle().set("transform", zoomed ? "scale(1.8)" : "scale(1)")
                    .set("cursor", zoomed ? "zoom-out" : "zoom-in");
        });
        Div holder = new Div(image);
        holder.getStyle().set("overflow", "auto").set("max-height", "75vh");
        add(holder);
        getFooter().add(new Button("Tutup", e -> close()));
    }
}
