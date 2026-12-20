package org.delcom.u11s25008springbootcampuscomplaint;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Inline.Position;
import com.vaadin.flow.component.page.Inline.Wrapping;
import com.vaadin.flow.component.page.Meta;
import com.vaadin.flow.component.page.Push;
import com.vaadin.flow.component.page.TargetElement;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.server.AppShellSettings;
import com.vaadin.flow.theme.lumo.Lumo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.sql.DriverManager;

/** Titik masuk aplikasi (dikecualikan dari JaCoCo karena menjalankan Spring Boot sungguhan). */
@SpringBootApplication
@Push
@PageTitle("Pengaduan Fasilitas Kampus")
@Meta(name = "description", content = "Aplikasi pengaduan fasilitas kampus: laporkan kerusakan, pantau status penanganan, dan lihat ringkasan pengaduan.")
@StyleSheet(Lumo.STYLESHEET)
@StyleSheet("styles.css")
public class App implements AppShellConfigurator {

    /** Konten statis di HTML awal (sebelum Vaadin selesai dimuat): memuat judul H1 dan landmark main. Disembunyikan lewat CSS setelah aplikasi tampil. */
    private static final String SPLASH =
            "<main id=\"boot-splash\"><h1>Pengaduan Fasilitas Kampus</h1><p>Memuat aplikasi</p></main>";

    @Override
    public void configurePage(AppShellSettings settings) {
        // Favicon eksplisit: mencegah error 404 /favicon.ico di konsol browser (Best Practices)
        settings.addFavIcon("icon", "/icons/icon.svg", "any");
        settings.addInlineWithContents(TargetElement.BODY, Position.PREPEND, SPLASH, Wrapping.NONE);
    }

    public static void main(String[] args) {
        DotEnv.load();
        DotEnv.requireKeys("DB_PASSWORD", "ROOT_PASSWORD");
        DatabaseBootstrap.ensureExists(DriverManager::getConnection);
        SpringApplication.run(App.class, args);
    }
}