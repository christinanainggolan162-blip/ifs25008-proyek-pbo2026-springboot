package org.delcom.u11s25008springbootcampuscomplaint.adapter.storage;

import org.delcom.u11s25008springbootcampuscomplaint.domain.Texts;
import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.ValidationException;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Menyimpan file unggahan (foto bukti dan foto profil) di folder lokal. */
public class FileStorage {

    private static final Set<String> ALLOWED = Set.of("png", "jpg", "jpeg", "gif", "webp");
    private static final Map<String, String> MIME = Map.of(
            "png", "image/png", "jpg", "image/jpeg", "jpeg", "image/jpeg",
            "gif", "image/gif", "webp", "image/webp");
    private static final long MAX_BYTES = 5L * 1024 * 1024;

    private final Path root;

    public FileStorage(Path root) {
        this.root = root.toAbsolutePath().normalize();
    }

    /** Menyimpan file dan mengembalikan nama file unik. */
    public String save(String originalName, byte[] data) throws ValidationException {
        if (data == null || data.length == 0) {
            throw new ValidationException("File kosong");
        }
        if (data.length > MAX_BYTES) {
            throw new ValidationException("Ukuran file maksimal 5 MB");
        }
        String ext = extensionOf(originalName);
        if (!ALLOWED.contains(ext)) {
            throw new ValidationException("Format gambar harus png, jpg, jpeg, gif, atau webp");
        }
        String name = UUID.randomUUID() + "." + ext;
        try {
            Files.createDirectories(root);
            Files.write(root.resolve(name), data);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return name;
    }

    /** Membuka file; bila tidak ada, mengembalikan stream kosong. */
    public InputStream open(String name) {
        Path p = resolve(name);
        try {
            if (p != null && Files.exists(p)) {
                return new ByteArrayInputStream(Files.readAllBytes(p));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return new ByteArrayInputStream(new byte[0]);
    }

    /** Apakah file dengan nama tersebut ada di folder unggahan (bukan direktori). */
    public boolean exists(String name) {
        Path p = resolve(name);
        return p != null && Files.isRegularFile(p);
    }

    /** Content-Type berdasarkan ekstensi (dipakai saat menyajikan /uploads/**). */
    public String contentType(String name) {
        return MIME.getOrDefault(extensionOf(name), "application/octet-stream");
    }

    public void delete(String name) {
        Path p = resolve(name);
        try {
            if (p != null) {
                Files.deleteIfExists(p);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private Path resolve(String name) {
        if (Texts.isBlank(name)) {
            return null;
        }
        Path p = root.resolve(name).normalize();
        return p.startsWith(root) ? p : null;
    }

    private static String extensionOf(String filename) {
        if (filename == null) {
            return "";
        }
        int dot = filename.lastIndexOf('.');
        return dot < 0 ? "" : filename.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
