package org.delcom.u11s25008springbootcampuscomplaint.adapter.ai;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/** Transport HTTP nyata memakai java.net.http (tanpa library tambahan). */
public class JdkTransport implements OpenAiAiService.Transport {

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    @Override
    public OpenAiAiService.Transport.Response post(String endpoint, String apiKey, String body)
            throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(endpoint))
                .timeout(Duration.ofSeconds(60))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        return new OpenAiAiService.Transport.Response(response.statusCode(), response.body());
    }
}
