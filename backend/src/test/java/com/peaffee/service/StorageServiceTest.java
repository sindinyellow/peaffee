package com.peaffee.service;

import com.peaffee.config.AppProperties;
import com.peaffee.exception.ApiException;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.jupiter.api.Assertions.*;

class StorageServiceTest {

    record Received(String method, String path, String type, String cache, byte[] body) {}

    @TempDir
    Path dir;
    HttpServer server;
    volatile int status = 200;
    final List<Received> received = new CopyOnWriteArrayList<>();
    final MockMultipartFile image = new MockMultipartFile("image", "a.webp", "image/webp", "img-bytes".getBytes());

    @BeforeEach
    void start() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", ex -> {
            received.add(new Received(ex.getRequestMethod(), ex.getRequestURI().getPath(),
                    ex.getRequestHeaders().getFirst("Content-Type"),
                    ex.getRequestHeaders().getFirst("Cache-Control"), ex.getRequestBody().readAllBytes()));
            ex.sendResponseHeaders(status, -1);
            ex.close();
        });
        server.start();
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    private StorageService service(AppProperties.R2 r2) {
        AppProperties app = new AppProperties("", dir.toString(), "", "", null, null, r2);
        return new StorageService(app, new R2ImageStore(app));
    }

    private AppProperties.R2 configured() {
        return new AppProperties.R2("http://127.0.0.1:" + server.getAddress().getPort(), "bucket",
                "https://img.example.com/", "key", "secret");
    }

    @Test
    void productImageGoesToR2() throws Exception {
        String url = service(configured()).saveProductImage(image);

        assertTrue(url.matches("https://img\\.example\\.com/uploads/product-[0-9a-f]{16}\\.webp"), url);
        assertEquals(1, received.size());
        Received r = received.get(0);
        assertEquals("PUT", r.method());
        assertEquals("/bucket" + url.substring("https://img.example.com".length()), r.path());
        assertEquals("image/webp", r.type());
        assertEquals("public, max-age=31536000, immutable", r.cache());
        assertArrayEquals(image.getBytes(), r.body());
        assertEquals(0, Files.list(dir).count());
    }

    @Test
    void r2FailureIsReportedAndNotSavedLocally() throws Exception {
        status = 403;
        StorageService service = service(configured());
        assertThrows(ApiException.class, () -> service.saveProductImage(image));
        assertEquals(0, Files.list(dir).count());
    }

    @Test
    void receiptNeverLeavesTheServer() throws Exception {
        String url = service(configured()).saveReceipt("A1", image);
        assertTrue(url.startsWith("/uploads/wu-A1-"));
        assertTrue(received.isEmpty());
        assertEquals(1, Files.list(dir).count());
    }

    @Test
    void withoutR2ConfigImagesStayLocal() throws Exception {
        String url = service(new AppProperties.R2("", "", "", "", "")).saveProductImage(image);
        assertTrue(url.startsWith("/uploads/product-"));
        assertEquals(1, Files.list(dir).count());
    }

    @Test
    void partialR2ConfigFailsAtStartup() {
        assertThrows(IllegalStateException.class,
                () -> service(new AppProperties.R2("https://x", "", "", "", "")));
    }
}
