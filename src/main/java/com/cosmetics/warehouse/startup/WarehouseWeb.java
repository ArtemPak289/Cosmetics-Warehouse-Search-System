package com.cosmetics.warehouse.startup;

import com.cosmetics.warehouse.model.*;
import com.cosmetics.warehouse.service.ServiceFactory;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static java.nio.charset.StandardCharsets.UTF_8;

/** Read-only, local catalog. Render the inventory once per launch. */
public final class WarehouseWeb {
    private WarehouseWeb() {}

    public static void main(String[] args) throws Exception {
        int port = args.length == 0 ? 4090 : Integer.parseInt(args[0]);
        new WarehouseInitializer().init(args.length < 2 ? new String[0] : Arrays.copyOfRange(args, 1, 2));
        var server = start(port, ServiceFactory.getInstance().getCosmeticService().findAll());
        System.out.println("Inventory at http://127.0.0.1:" + server.getAddress().getPort());
    }

    static HttpServer start(int port, List<CosmeticProduct> products) throws IOException {
        String cards = products.stream().map(WarehouseWeb::card).collect(Collectors.joining());
        var assets = Map.of(
                "/", resource("warehouse.html").replace("<!--products-->", cards).getBytes(UTF_8),
                "/catalog.css", resource("catalog.css").getBytes(UTF_8),
                "/catalog.js", resource("catalog.js").getBytes(UTF_8));
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/", request -> {
            try (request) {
                String path = request.getRequestURI().getPath();
                byte[] body = assets.get(path);
                var headers = request.getResponseHeaders();
                headers.set("Content-Security-Policy", "default-src 'self'; frame-ancestors 'none'; base-uri 'none'");
                headers.set("Cache-Control", "no-store");
                headers.set("X-Content-Type-Options", "nosniff");
                if (!("127.0.0.1:" + server.getAddress().getPort()).equals(request.getRequestHeaders().getFirst("Host"))) {
                    request.sendResponseHeaders(403, -1);
                } else if (body == null) {
                    request.sendResponseHeaders(404, -1);
                } else if (!request.getRequestMethod().equals("GET")) {
                    headers.set("Allow", "GET");
                    request.sendResponseHeaders(405, -1);
                } else {
                    String mime = path.equals("/") ? "text/html" : path.endsWith("css") ? "text/css" : "text/javascript";
                    headers.set("Content-Type", mime + "; charset=utf-8");
                    request.sendResponseHeaders(200, body.length);
                    request.getResponseBody().write(body);
                }
            }
        });
        server.start();
        return server;
    }

    private static String resource(String name) throws IOException {
        try (var stream = WarehouseWeb.class.getResourceAsStream("/" + name)) {
            if (stream == null) throw new IOException("Missing resource " + name);
            return new String(stream.readAllBytes(), UTF_8);
        }
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    private static String card(CosmeticProduct product) {
        String details = switch (product) {
            case SkincareProduct p -> p.getVolumeMl() + " ml · " + p.getSkinType() + " skin"
                    + (p.getSpf() > 0 ? " · SPF " + p.getSpf() : "");
            case FragranceProduct p -> p.getVolumeMl() + " ml · " + p.getFragranceType() + " · " + p.getScentFamily();
            case HaircareProduct p -> p.getVolumeMl() + " ml · " + p.getHairType() + " hair"
                    + (p.isSulfateFree() ? " · Sulfate free" : "");
            case MakeupProduct p -> p.getApplicationArea() + " · " + p.getShade()
                    + (p.isWaterproof() ? " · Waterproof" : "");
            default -> product.getCategory().toString();
        };
        int qty = product.getQuantity();
        return String.format(java.util.Locale.US, """
                <button class="card %s" data-category="%s" data-stock="%d" data-price="%s" data-info="%s" data-origin="%s">
                  <span class="scene"><span class="sku">%s</span><span class="bottle" aria-hidden="true"><i>✳</i></span></span>
                  <small>%s</small><strong>%s</strong>
                  <span class="bottom"><b>$%.2f</b><span class="%s">%s</span></span>
                </button>
                """, product.getCategory().name(), product.getCategory(), qty, product.getPrice(),
                escape(details.replace('_', ' ')), escape(product.getBrand().getCountry()), escape(product.getId()),
                escape(product.getBrand().getName()), escape(product.getName()), product.getPrice(),
                qty < 20 ? "low" : "ok", qty == 0 ? "Out of stock" : qty + " in stock");
    }
}
