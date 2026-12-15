package org.delcom.u11s25008springbootcampuscomplaint.adapter.storage;

import org.delcom.u11s25008springbootcampuscomplaint.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FileStorageTest {

    @TempDir
    Path dir;

    private byte[] bytes(String s) {
        return s.getBytes();
    }

    @Test
    void simpanBukaDanHapus() throws Exception {
        FileStorage fs = new FileStorage(dir.resolve("up"));
        String name = fs.save("Foto.PNG", bytes("isi"));
        assertTrue(name.endsWith(".png"));
        assertTrue(fs.exists(name));
        assertEquals("image/png", fs.contentType(name));
        assertArrayEquals(bytes("isi"), fs.open(name).readAllBytes());
        fs.delete(name);
        assertFalse(fs.exists(name));
        fs.delete(name);
    }

    @Test
    void validasiSimpan() throws Exception {
        FileStorage fs = new FileStorage(dir);
        assertEquals("File kosong", assertThrows(ValidationException.class, () -> fs.save("a.png", null)).getMessage());
        assertThrows(ValidationException.class, () -> fs.save("a.png", new byte[0]));
        assertTrue(assertThrows(ValidationException.class,
                () -> fs.save("a.png", new byte[5 * 1024 * 1024 + 1])).getMessage().contains("5 MB"));
        assertThrows(ValidationException.class, () -> fs.save("a.exe", bytes("x")));
        assertThrows(ValidationException.class, () -> fs.save(null, bytes("x")));
        assertThrows(ValidationException.class, () -> fs.save("tanpaekstensi", bytes("x")));
    }

    @Test
    void gagalMenulisKarenaRootAdalahFile() throws Exception {
        Path file = Files.writeString(dir.resolve("bukan-folder"), "x");
        FileStorage fs = new FileStorage(file);
        assertThrows(UncheckedIOException.class, () -> fs.save("a.png", bytes("x")));
    }

    @Test
    void bukaFileTidakAdaAtauTidakValid() throws Exception {
        FileStorage fs = new FileStorage(dir);
        assertEquals(0, fs.open(null).readAllBytes().length);
        assertEquals(0, fs.open(" ").readAllBytes().length);
        assertEquals(0, fs.open("../luar.png").readAllBytes().length);
        assertEquals(0, fs.open("tidak-ada.png").readAllBytes().length);
    }

    @Test
    void bukaDirektoriMelemparError() throws Exception {
        Files.createDirectory(dir.resolve("sub"));
        FileStorage fs = new FileStorage(dir);
        assertThrows(UncheckedIOException.class, () -> fs.open("sub"));
    }

    @Test
    void existsMenolakYangTidakSah() throws Exception {
        Files.createDirectory(dir.resolve("sub"));
        Files.writeString(dir.resolve("ada.png"), "x");
        FileStorage fs = new FileStorage(dir);
        assertFalse(fs.exists(null));
        assertFalse(fs.exists(""));
        assertFalse(fs.exists("../x.png"));
        assertFalse(fs.exists("tidak-ada.png"));
        assertFalse(fs.exists("sub"));
        assertTrue(fs.exists("ada.png"));
    }

    @Test
    void hapusKasusTepi() throws Exception {
        Path full = Files.createDirectory(dir.resolve("penuh"));
        Files.writeString(full.resolve("isi.txt"), "x");
        FileStorage fs = new FileStorage(dir);
        fs.delete(null);
        fs.delete("../x");
        fs.delete("tidak-ada.png");
        assertThrows(UncheckedIOException.class, () -> fs.delete("penuh"));
    }

    @Test
    void contentType() throws Exception {
        FileStorage fs = new FileStorage(dir);
        assertEquals("image/jpeg", fs.contentType("a.jpg"));
        assertEquals("image/jpeg", fs.contentType("a.JPEG"));
        assertEquals("image/gif", fs.contentType("a.gif"));
        assertEquals("image/webp", fs.contentType("a.webp"));
        assertEquals("application/octet-stream", fs.contentType("a.txt"));
        assertEquals("application/octet-stream", fs.contentType("tanpa"));
    }
}
