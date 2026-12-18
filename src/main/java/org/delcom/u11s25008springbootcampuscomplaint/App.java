package org.delcom.u11s25008springbootcampuscomplaint;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.AppShellSettings;
import com.vaadin.flow.component.page.Meta;
import com.vaadin.flow.component.page.Push;
import com.vaadin.flow.theme.lumo.Lumo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.sql.DriverManager;

/** Titik masuk aplikasi (dikecualikan dari JaCoCo karena menjalankan Spring Boot sungguhan). */
@SpringBootApplication
@Push
@Meta(name = "description", content = "Aplikasi pengaduan fasilitas kampus: laporkan kerusakan, pantau status penanganan, dan lihat ringkasan pengaduan.")
@StyleSheet(Lumo.STYLESHEET)
@StyleSheet("styles.css")
public class App implements AppShellConfigurator {

    @Override
    public void configurePage(AppShellSettings settings) {
        // Favicon eksplisit: mencegah error 404 /favicon.ico di konsol browser (Best Practices)
        settings.addFavIcon("icon", "/icons/icon.svg", "any");
    }

    public static void main(String[] args) {
        DotEnv.load();
        DotEnv.requireKeys("DB_PASSWORD", "ROOT_PASSWORD");
        DatabaseBootstrap.ensureExists(DriverManager::getConnection);
        SpringApplication.run(App.class, args);
    }
}