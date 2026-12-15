package org.delcom.u11s25008springbootcampuscomplaint.framework.web;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.delcom.u11s25008springbootcampuscomplaint.adapter.storage.FileStorage;

import java.io.IOException;

/**
 * Menyajikan file unggahan di /uploads/** secara publik (tanpa login), sesuai deskripsi proyek.
 * Dipakai sebagai Filter agar tidak bergantung pada pemetaan servlet Vaadin.
 */
public class UploadFilter implements Filter {

    static final String PREFIX = "/uploads/";

    private final FileStorage storage;

    public UploadFilter(FileStorage storage) {
        this.storage = storage;
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (!path.startsWith(PREFIX)) {
            chain.doFilter(req, res);
            return;
        }
        String name = path.substring(PREFIX.length());
        if (!storage.exists(name)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        response.setContentType(storage.contentType(name));
        response.setHeader("X-Content-Type-Options", "nosniff");
        storage.open(name).transferTo(response.getOutputStream());
    }
}
