package org.delcom.u11s25008springbootcampuscomplaint.adapter.ai;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;

import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class JdkTransportTest {

    @Test
    void mengirimPostDenganBearerDanMembacaBalasan() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/chat", ex -> {
            String auth = ex.getRequestHeaders().getFirst("Authorization");
            String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            byte[] out = ("{\"auth\":\"" + auth + "\",\"body\":\"" + body + "\"}").getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(201, out.length);
            try (OutputStream os = ex.getResponseBody()) {
                os.write(out);
            }
        });
        server.start();
        try {
            int port = server.getAddress().getPort();
            OpenAiAiService.Transport.Response r =
                    new JdkTransport().post("http://127.0.0.1:" + port + "/chat", "rahasia", "isi");
            assertEquals(201, r.status());
            assertTrue(r.body().contains("Bearer rahasia"));
            assertTrue(r.body().contains("isi"));
        } finally {
            server.stop(0);
        }
    }
}
