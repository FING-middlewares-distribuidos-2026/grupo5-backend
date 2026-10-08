package com.twitter.api.infrastructure.storage;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;
import static org.assertj.core.api.Assertions.assertThat;

class S3HttpTest {
    @Test void sdkSignsPathStyleUploadAndDownloadsBytesThroughHttp() throws Exception {
        byte[] image = "image-test-data".getBytes(StandardCharsets.UTF_8);
        var path = new AtomicReference<String>();
        var authorization = new AtomicReference<String>();
        var upload = new AtomicReference<byte[]>();
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            if (exchange.getRequestMethod().equals("PUT")) {
                path.set(exchange.getRequestURI().getPath());
                authorization.set(exchange.getRequestHeaders().getFirst("Authorization"));
                upload.set(exchange.getRequestBody().readAllBytes());
                exchange.getResponseHeaders().add("ETag", "\"test-etag\"");
                exchange.sendResponseHeaders(200, -1);
            } else {
                exchange.getResponseHeaders().add("Content-Type", "image/png");
                exchange.sendResponseHeaders(200, image.length);
                exchange.getResponseBody().write(image);
            }
            exchange.close();
        });
        server.start();
        try (var client = new S3Configuration().s3Client(
                URI.create("http://127.0.0.1:" + server.getAddress().getPort()),
                "us-east-1", "test-access", "test-secret", "test-bucket")) {
            var service = new ObjectStorageService(client, "test-bucket");
            var result = service.upload("owner", new MockMultipartFile("file", "foto.png", "image/png", image), true);
            assertThat(path.get()).isEqualTo("/test-bucket/" + result.refS3());
            assertThat(authorization.get()).startsWith("AWS4-HMAC-SHA256 ");
            assertThat(new String(upload.get(), StandardCharsets.UTF_8)).contains("image-test-data");
            try (var downloaded = service.read("owner", result.refS3())) {
                assertThat(downloaded.readAllBytes()).isEqualTo(image);
            }
        } finally { server.stop(0); }
    }
}
