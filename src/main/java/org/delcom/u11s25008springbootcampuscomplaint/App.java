package org.delcom.u11s25008springbootcampuscomplaint;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Meta;
import com.vaadin.flow.theme.lumo.Lumo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.sql.DriverManager;

/** Titik masuk aplikasi (dikecualikan dari JaCoCo karena menjalankan Spring Boot sungguhan). */
@SpringBootApplication
@Meta(name = "description",
      content = "Aplikasi pengaduan fasilitas kampus: laporkan kerusakan, pantau status, dan lihat balasan pengelola.")
@StyleSheet(Lumo.STYLESHEET)
@StyleSheet("styles.css")
public class App implements AppShellConfigurator {

    public static void main(String[] args) {
        DotEnv.load();
        DotEnv.requireKeys("DB_PASSWORD", "ROOT_PASSWORD");
        DatabaseBootstrap.ensureExists(DriverManager::getConnection);
        SpringApplication.run(App.class, args);
    }
}