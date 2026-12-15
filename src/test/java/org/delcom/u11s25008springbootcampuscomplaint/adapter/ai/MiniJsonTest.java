package org.delcom.u11s25008springbootcampuscomplaint.adapter.ai;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MiniJsonTest {

    @Test
    void escape() throws Exception {
        String in = "a\"b\\c\nd\re\tf" + (char) 1 + "z";
        assertEquals("a\\\"b\\\\c\\nd\\re\\tf\\u0001z", MiniJson.escape(in));
    }

    @Test
    void escapeLaluBacaKembali() throws Exception {
        String original = "Baris 1\n\"kutip\" dan \\ garis";
        String json = "{\"text\": \"" + MiniJson.escape(original) + "\"}";
        assertEquals(original, MiniJson.firstString(json, "text"));
    }

    @Test
    void firstStringSemuaEscape() throws Exception {
        String json = "{\"text\": \"B1\\n\\\"k\\\" \\\\ \\u0041 \\t\\r\\b\\f \\/ end\"}";
        assertEquals("B1\n\"k\" \\ A \t\r\b\f / end", MiniJson.firstString(json, "text"));
    }

    @Test
    void firstStringTidakDitemukan() throws Exception {
        assertNull(MiniJson.firstString("{\"a\":\"b\"}", "tidakAda"));
        assertNull(MiniJson.firstString("{\"n\": 5}", "n"));
        assertNull(MiniJson.firstString("{\"a\":\"x\\u12\"}", "a"));
    }

    @Test
    void membacaBalasanOpenAi() throws Exception {
        String body = "{\"choices\":[{\"index\":0,\"message\":{\"role\":\"assistant\",\"content\":\"KATEGORI: AC\\nURGENSI: SEDANG\"}}]}";
        assertEquals("KATEGORI: AC\nURGENSI: SEDANG", MiniJson.firstString(body, "content"));
    }

    @Test
    void stringPanjangTidakMeledakkanStack() throws Exception {
        String panjang = "x".repeat(50_000);
        assertEquals(panjang, MiniJson.firstString("{\"a\":\"" + panjang + "\"}", "a"));
    }

    @Test
    void objectsSederhana() throws Exception {
        List<String> o = MiniJson.objects("[{\"a\":\"1\"},{\"b\":\"2\"}]");
        assertEquals(List.of("{\"a\":\"1\"}", "{\"b\":\"2\"}"), o);
        assertTrue(MiniJson.objects("tidak ada objek").isEmpty());
    }

    @Test
    void objectsBersarangDanStringBerisiKurung() throws Exception {
        String obj = "{\"a\":{\"b\":\"c\"},\"d\":\"e}\\\"f\\\\\"}";
        List<String> o = MiniJson.objects("} awal " + obj + " akhir");
        assertEquals(List.of(obj), o);
    }
}
