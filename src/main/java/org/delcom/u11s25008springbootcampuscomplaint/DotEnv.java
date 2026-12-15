package org.delcom.u11s25008springbootcampuscomplaint;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Memuat file .env ke System properties sebelum Spring Boot start. */
public final class DotEnv {

    private DotEnv() {
    }

    public static void load() {
        load(Path.of(".env"));
    }

    public static void load(Path file) {
        if (!Files.exists(file)) {
            return;
        }
        List<String> lines;
        try {
            lines = Files.readAllLines(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        lines.stream()
                .map(String::trim)
                .filter(l -> !l.isEmpty() && !l.startsWith("#") && l.contains("="))
                .forEach(DotEnv::apply);
    }

    /** Nilai variabel dari environment lalu System property; fallback bila kosong/tidak ada. */
    public static String get(String key, String fallback) {
        String v = lookup(key);
        return v == null ? fallback : v;
    }

    /** Menghentikan aplikasi dengan pesan jelas bila ada variabel wajib yang kosong. */
    public static void requireKeys(String... keys) {
        StringBuilder missing = new StringBuilder();
        for (String key : keys) {
            if (lookup(key) == null) {
                missing.append(missing.length() == 0 ? "" : ", ").append(key);
            }
        }
        if (missing.length() > 0) {
            throw new IllegalStateException("Variabel wajib belum diisi di file .env: " + missing
                    + ". Jalankan run.cmd (akan menanyakan password) atau isi manual lalu coba lagi.");
        }
    }

    private static String lookup(String key) {
        String v = System.getenv(key);
        if (isBlank(v)) {
            v = System.getProperty(key);
        }
        return isBlank(v) ? null : v;
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private static void apply(String line) {
        int i = line.indexOf('=');
        String key = line.substring(0, i).trim();
        String value = line.substring(i + 1).trim();
        if (value.length() >= 2
                && ((value.startsWith("\"") && value.endsWith("\""))
                || (value.startsWith("'") && value.endsWith("'")))) {
            value = value.substring(1, value.length() - 1);
        }
        if (System.getenv(key) == null && System.getProperty(key) == null) {
            System.setProperty(key, value);
        }
    }
}
