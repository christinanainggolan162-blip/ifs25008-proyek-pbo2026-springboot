package org.delcom.u11s25008springbootcampuscomplaint;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DatabaseBootstrapTest {

    private Connection conn;
    private Statement st;

    private void siapkan(boolean dbAda) throws Exception {
        conn = mock(Connection.class);
        PreparedStatement ps = mock(PreparedStatement.class);
        ResultSet rs = mock(ResultSet.class);
        st = mock(Statement.class);
        when(conn.prepareStatement(anyString())).thenReturn(ps);
        when(ps.executeQuery()).thenReturn(rs);
        when(rs.next()).thenReturn(dbAda);
        when(conn.createStatement()).thenReturn(st);
    }

    @Test
    void databaseSudahAdaTidakDibuatUlang() throws Exception {
        siapkan(true);
        AtomicReference<String> url = new AtomicReference<>();
        DatabaseBootstrap.ensureExists((u, user, pass) -> {
            url.set(u);
            return conn;
        }, "dbhost", "5433", "proyek_db", "postgres", "pw");
        assertEquals("jdbc:postgresql://dbhost:5433/postgres", url.get());
        verify(conn, never()).createStatement();
    }

    @Test
    void databaseBelumAdaDibuat() throws Exception {
        siapkan(false);
        DatabaseBootstrap.ensureExists((u, user, pass) -> conn, "h", "1", "proyek_db", "u", "p");
        verify(st).executeUpdate("CREATE DATABASE \"proyek_db\"");
    }

    @Test
    void namaDatabaseTidakAmanDitolak() throws Exception {
        AtomicInteger dipanggil = new AtomicInteger();
        assertThrows(IllegalStateException.class, () -> DatabaseBootstrap.ensureExists((u, user, pass) -> {
            dipanggil.incrementAndGet();
            return conn;
        }, "h", "1", "bad name\"; DROP", "u", "p"));
        assertEquals(0, dipanggil.get());
    }

    @Test
    void gagalKoneksiHanyaMemberiPeringatan() throws Exception {
        assertDoesNotThrow(() -> DatabaseBootstrap.ensureExists((u, user, pass) -> {
            throw new SQLException("ditolak");
        }, "h", "1", "proyek_db", "u", "p"));
    }

    @Test
    void versiPublikMembacaKonfigurasi() throws Exception {
        siapkan(true);
        AtomicInteger dipanggil = new AtomicInteger();
        DatabaseBootstrap.ensureExists((u, user, pass) -> {
            dipanggil.incrementAndGet();
            assertTrue(u.endsWith("/postgres"));
            return conn;
        });
        assertEquals(1, dipanggil.get());
    }
}
