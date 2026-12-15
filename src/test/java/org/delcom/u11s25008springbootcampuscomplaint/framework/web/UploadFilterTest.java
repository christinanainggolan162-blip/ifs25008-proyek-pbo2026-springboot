package org.delcom.u11s25008springbootcampuscomplaint.framework.web;

import org.delcom.u11s25008springbootcampuscomplaint.adapter.storage.FileStorage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class UploadFilterTest {

    @TempDir
    Path dir;

    @Test
    void menyajikanFileUnggahanSecaraPublik() throws Exception {
        Files.write(dir.resolve("a.png"), new byte[]{1, 2, 3});
        UploadFilter filter = new UploadFilter(new FileStorage(dir));
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/app/uploads/a.png");
        req.setContextPath("/app");
        MockHttpServletResponse res = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();
        filter.doFilter(req, res, chain);
        assertEquals("image/png", res.getContentType());
        assertEquals("nosniff", res.getHeader("X-Content-Type-Options"));
        assertArrayEquals(new byte[]{1, 2, 3}, res.getContentAsByteArray());
        assertNull(chain.getRequest());
    }

    @Test
    void fileTidakAdaMenghasilkan404() throws Exception {
        UploadFilter filter = new UploadFilter(new FileStorage(dir));
        MockHttpServletResponse res = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();
        filter.doFilter(new MockHttpServletRequest("GET", "/uploads/tidak-ada.png"), res, chain);
        assertEquals(404, res.getStatus());
        assertNull(chain.getRequest());
    }

    @Test
    void pathLainDiteruskanKeRantai() throws Exception {
        UploadFilter filter = new UploadFilter(new FileStorage(dir));
        MockHttpServletResponse res = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();
        filter.doFilter(new MockHttpServletRequest("GET", "/login"), res, chain);
        assertNotNull(chain.getRequest());
    }
}
