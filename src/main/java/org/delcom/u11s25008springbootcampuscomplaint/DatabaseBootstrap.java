package org.delcom.u11s25008springbootcampuscomplaint;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Memastikan database PostgreSQL tujuan sudah ada sebelum Spring Boot start.
 * Bila sudah ada, tidak melakukan apa-apa. Bila belum ada, dibuat otomatis.
 * Kegagalan hanya diberi peringatan; Spring tetap akan melaporkan error koneksi aslinya.
 */
public final class DatabaseBootstrap {

    /** Pembuat koneksi JDBC; di aplikasi berisi DriverManager::getConnection, di test berisi stub. */
    @FunctionalInterface
    public interface Connector {
        Connection connect(String url, String user, String password) throws SQLException;
    }

    private DatabaseBootstrap() {
    }

    public static void ensureExists(Connector connector) {
        String host = DotEnv.get("DB_HOST", "localhost");
        String port = DotEnv.get("DB_PORT", "5432");
        String db = DotEnv.get("DB_DATABASE", "proyek_pbo2026_campuscomplaint");
        String user = DotEnv.get("DB_USERNAME", "postgres");
        String pass = DotEnv.get("DB_PASSWORD", "");
        ensureExists(connector, host, port, db, user, pass);
    }

    static void ensureExists(Connector connector, String host, String port, String db,
                             String user, String pass) {
        if (!db.matches("[A-Za-z0-9_]+")) {
            throw new IllegalStateException(
                    "DB_DATABASE hanya boleh berisi huruf, angka, dan garis bawah: " + db);
        }
        String maintenanceUrl = "jdbc:postgresql://" + host + ":" + port + "/postgres";
        try (Connection c = connector.connect(maintenanceUrl, user, pass)) {
            boolean exists;
            try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM pg_database WHERE datname = ?")) {
                ps.setString(1, db);
                try (ResultSet rs = ps.executeQuery()) {
                    exists = rs.next();
                }
            }
            if (exists) {
                System.out.println("[DB] Database sudah ada: " + db);
            } else {
                try (Statement st = c.createStatement()) {
                    st.executeUpdate("CREATE DATABASE \"" + db + "\"");
                }
                System.out.println("[DB] Database belum ada, berhasil dibuat: " + db);
            }
        } catch (SQLException e) {
            System.err.println("[DB] Peringatan: tidak dapat memeriksa database (" + e.getMessage() + "). "
                    + "Pastikan PostgreSQL berjalan serta DB_HOST, DB_PORT, DB_USERNAME, DB_PASSWORD di .env benar.");
        }
    }
}
