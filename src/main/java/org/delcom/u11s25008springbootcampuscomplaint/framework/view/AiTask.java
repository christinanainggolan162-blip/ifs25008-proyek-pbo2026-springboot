package org.delcom.u11s25008springbootcampuscomplaint.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.progressbar.ProgressBar;

import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.Consumer;

/**
 * Menjalankan panggilan AI di thread terpisah agar ProgressBar tampil, lalu memperbarui UI via ui.access.
 * Pembaruan dikirim lewat polling singkat selama tugas berjalan (tanpa @Push), agar halaman lain tetap ringan.
 */
final class AiTask {

    private AiTask() {
    }

    static <T> void run(ProgressBar bar, Callable<T> work, Consumer<T> onSuccess) {
        UI ui = UI.getCurrent();
        bar.setVisible(true);
        ui.setPollInterval(500);
        CompletableFuture
                .supplyAsync(() -> {
                    try {
                        return work.call();
                    } catch (Exception e) {
                        throw new CompletionException(e);
                    }
                })
                .whenComplete((result, error) -> ui.access(() -> {
                    ui.setPollInterval(-1);
                    bar.setVisible(false);
                    if (error == null) {
                        onSuccess.accept(result);
                    } else {
                        Throwable cause = error.getCause() == null ? error : error.getCause();
                        Notifier.error(cause.getMessage() == null ? "Terjadi kesalahan pada layanan AI"
                                : cause.getMessage());
                    }
                }));
    }

    static ProgressBar newBar() {
        ProgressBar bar = new ProgressBar();
        bar.setIndeterminate(true);
        bar.setVisible(false);
        return bar;
    }
}