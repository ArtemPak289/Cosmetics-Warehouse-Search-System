package com.cosmetics.warehouse.startup;

import com.cosmetics.warehouse.dao.FileCosmeticProductDao;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class WarehouseWebTest {
    @Test
    void servesEscapedInventoryAndOnlyKnownAssets(@TempDir Path dir) throws Exception {
        var csv = Files.writeString(dir.resolve("inventory.csv"),
                "SKINCARE,SK-101,<b>Sample</b>,A&B,USA,14.99,45,DRY,473,0\n");
        var server = WarehouseWeb.start(0, FileCosmeticProductDao.fromFile(csv).findAll());
        var url = URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/");
        try (var client = HttpClient.newHttpClient()) {
            var home = client.send(HttpRequest.newBuilder(url).build(), HttpResponse.BodyHandlers.ofString());
            assertEquals(200, home.statusCode());
            assertTrue(home.body().contains("&lt;b&gt;Sample&lt;/b&gt;"));
            assertTrue(home.body().contains("A&amp;B"));
            assertFalse(home.body().contains("SK-001"));
            assertEquals(404, client.send(HttpRequest.newBuilder(url.resolve("inventory.csv")).build(),
                    HttpResponse.BodyHandlers.discarding()).statusCode());
        } finally {
            server.stop(0);
        }
    }
}
