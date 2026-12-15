package org.delcom.u11s25008springbootcampuscomplaint;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DotEnvTest {

    private static final List<String> KEYS = List.of("DOTENV_T_PLAIN", "DOTENV_T_DQ", "DOTENV_T_SQ",
            "DOTENV_T_HALF", "DOTENV_T_HALF2", "DOTENV_T_ONE", "DOTENV_T_EMPTY", "DOTENV_T_PRESET",
            "DOTENV_T_A", "DOTENV_T_B", "DOTENV_T_BLANK", "PATH");

    @TempDir
    Path dir;

    @AfterEach
    void bersihkan() throws Exception {
        KEYS.forEach(System::clearProperty);
    }

    @Test
    void memuatBerkasEnv() throws Exception {
        Path env = dir.resolve(".env");
        Files.writeString(env, String.join("\n",
                "# komentar", "", "TANPA_SAMA_DENGAN",
                "DOTENV_T_PLAIN = nilai biasa",
                "DOTENV_T_DQ=\"dalam kutip ganda\"",
                "DOTENV_T_SQ='dalam kutip tunggal'",
                "DOTENV_T_HALF=\"setengah",
                "DOTENV_T_HALF2='setengah",
                "DOTENV_T_ONE=x",
                "DOTENV_T_EMPTY=",
                "DOTENV_T_PRESET=dari-file",
                "PATH=diabaikan"));
        System.setProperty("DOTENV_T_PRESET", "asli");
        DotEnv.load(env);
        assertEquals("nilai biasa", System.getProperty("DOTENV_T_PLAIN"));
        assertEquals("dalam kutip ganda", System.getProperty("DOTENV_T_DQ"));
        assertEquals("dalam kutip tunggal", System.getProperty("DOTENV_T_SQ"));
        assertEquals("\"setengah", System.getProperty("DOTENV_T_HALF"));
        assertEquals("'setengah", System.getProperty("DOTENV_T_HALF2"));
        assertEquals("x", System.getProperty("DOTENV_T_ONE"));
        assertEquals("", System.getProperty("DOTENV_T_EMPTY"));
        assertEquals("asli", System.getProperty("DOTENV_T_PRESET"));
        assertNull(System.getProperty("PATH"));
        assertNull(System.getProperty("TANPA_SAMA_DENGAN"));
    }

    @Test
    void berkasTidakAdaDiabaikanDanDirektoriMelemparError() throws Exception {
        DotEnv.load(dir.resolve("tidak-ada.env"));
        assertThrows(UncheckedIOException.class, () -> DotEnv.load(dir));
    }

    @Test
    void loadTanpaArgumenAman() throws Exception {
        DotEnv.load();
    }

    @Test
    void getMemakaiEnvPropertyLaluFallback() throws Exception {
        assertNotNull(DotEnv.get("PATH", "fallback"));
        System.setProperty("DOTENV_T_A", "nilai");
        System.setProperty("DOTENV_T_BLANK", "   ");
        assertEquals("nilai", DotEnv.get("DOTENV_T_A", "fallback"));
        assertEquals("fallback", DotEnv.get("DOTENV_T_BLANK", "fallback"));
        assertEquals("fallback", DotEnv.get("DOTENV_T_B", "fallback"));
    }

    @Test
    void requireKeys() throws Exception {
        System.setProperty("DOTENV_T_A", "ada");
        System.setProperty("DOTENV_T_BLANK", " ");
        DotEnv.requireKeys("PATH", "DOTENV_T_A");
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> DotEnv.requireKeys("DOTENV_T_B", "DOTENV_T_A", "DOTENV_T_BLANK"));
        assertTrue(ex.getMessage().contains("DOTENV_T_B, DOTENV_T_BLANK"));
    }
}
