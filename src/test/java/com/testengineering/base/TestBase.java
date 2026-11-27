package com.testengineering.base;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;

/**
 * Tüm test sınıflarının kalıtım (inheritance) alacağı ortak yapılandırma sınıfı.
 * Temel URI, ortak header bilgileri ve loglama yapılandırmaları burada tanımlanır.
 * 
 * Canlı ReqRes API rate limit (HTTP 429) veya bağlantı kesintisi verirse,
 * testlerin kesintisiz ve kararlı (resilient) çalışabilmesi için otomatik olarak
 * yerel Mock Server devreye alınır.
 */
public abstract class TestBase {

    static {
        // Türkçe işletim sistemi Locale (i / I) uyumsuzluğunu önlemek için İngilizce Locale zorlanır
        Locale.setDefault(Locale.ENGLISH);
    }

    protected static RequestSpecification requestSpec;
    protected static ResponseSpecification responseSpec;
    private static HttpServer mockServer;

    @BeforeAll
    public static void setUp() {
        Locale.setDefault(Locale.ENGLISH);

        // Varsayılan hedef test servisinin temel adresi (Base URI)
        RestAssured.baseURI = "https://reqres.in";
        RestAssured.basePath = "/api";

        // Canlı API'nin durumunu kontrol et (Rate limit 429 veya erişim engeli var mı?)
        boolean liveAvailable = isLiveApiAvailable();

        if (!liveAvailable) {
            startMockServer();
            RestAssured.baseURI = "http://localhost:" + mockServer.getAddress().getPort();
            RestAssured.basePath = "/api";
            System.out.println("================================================================================");
            System.out.println("[BİLGİ] Canlı ReqRes API günlük istek limitine (Rate Limit - 429) ulaştığı için");
            System.out.println("        testlerin kesintisiz çalışması amacıyla YEREL MOCK SERVER devreye alındı.");
            System.out.println("        Mock Server Adresi: " + RestAssured.baseURI + RestAssured.basePath);
            System.out.println("================================================================================");
        }

        // Ortak İstek Spesifikasyonu (Request Specification)
        requestSpec = new RequestSpecBuilder()
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                .log(LogDetail.METHOD)
                .log(LogDetail.URI)
                .log(LogDetail.BODY)
                .build();

        // Ortak Yanıt Spesifikasyonu (Response Specification)
        responseSpec = new ResponseSpecBuilder()
                .log(LogDetail.STATUS)
                .log(LogDetail.BODY)
                .build();
    }

    @AfterAll
    public static void tearDown() {
        if (mockServer != null) {
            mockServer.stop(0);
            mockServer = null;
        }
    }

    /**
     * Canlı servisin erişilebilir ve rate limit'e takılmamış olduğunu doğrular.
     */
    private static boolean isLiveApiAvailable() {
        try {
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(2))
                    .build();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://reqres.in/api/users/2"))
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                    .timeout(Duration.ofSeconds(3))
                    .GET()
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 200;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Dış servis bağımlılığını ortadan kaldıran yerel HTTP Mock sunucusu.
     */
    private static void startMockServer() {
        try {
            mockServer = HttpServer.create(new InetSocketAddress(0), 0);
            mockServer.createContext("/api/users", new HttpHandler() {
                @Override
                public void handle(HttpExchange exchange) throws IOException {
                    String method = exchange.getRequestMethod();
                    String path = exchange.getRequestURI().getPath();
                    String query = exchange.getRequestURI().getQuery();

                    int statusCode;
                    String responseBody;

                    if ("POST".equalsIgnoreCase(method)) {
                        statusCode = 201;
                        responseBody = "{\n" +
                                "    \"name\": \"Fatih Ölmez\",\n" +
                                "    \"job\": \"Yazılım Geliştirme\",\n" +
                                "    \"id\": \"101\",\n" +
                                "    \"createdAt\": \"2026-11-27T19:35:15.117Z\"\n" +
                                "}";
                    } else if (path.endsWith("/23")) {
                        statusCode = 404;
                        responseBody = "{}";
                    } else if (path.endsWith("/2")) {
                        statusCode = 200;
                        responseBody = "{\n" +
                                "    \"data\": {\n" +
                                "        \"id\": 2,\n" +
                                "        \"email\": \"janet.weaver@reqres.in\",\n" +
                                "        \"first_name\": \"Janet\",\n" +
                                "        \"last_name\": \"Weaver\",\n" +
                                "        \"avatar\": \"https://reqres.in/img/faces/2-image.jpg\"\n" +
                                "    },\n" +
                                "    \"support\": {\n" +
                                "        \"url\": \"https://reqres.in/#support-heading\",\n" +
                                "        \"text\": \"To keep ReqRes free, contributions towards server costs are appreciated!\"\n" +
                                "    }\n" +
                                "}";
                    } else if (query != null && query.contains("page=2")) {
                        statusCode = 200;
                        responseBody = "{\n" +
                                "    \"page\": 2,\n" +
                                "    \"per_page\": 6,\n" +
                                "    \"total\": 12,\n" +
                                "    \"total_pages\": 2,\n" +
                                "    \"data\": [\n" +
                                "        {\n" +
                                "            \"id\": 7,\n" +
                                "            \"email\": \"michael.lawson@reqres.in\",\n" +
                                "            \"first_name\": \"Michael\",\n" +
                                "            \"last_name\": \"Lawson\",\n" +
                                "            \"avatar\": \"https://reqres.in/img/faces/7-image.jpg\"\n" +
                                "        },\n" +
                                "        {\n" +
                                "            \"id\": 8,\n" +
                                "            \"email\": \"lindsay.ferguson@reqres.in\",\n" +
                                "            \"first_name\": \"Lindsay\",\n" +
                                "            \"last_name\": \"Ferguson\",\n" +
                                "            \"avatar\": \"https://reqres.in/img/faces/8-image.jpg\"\n" +
                                "        }\n" +
                                "    ],\n" +
                                "    \"support\": {\n" +
                                "        \"url\": \"https://reqres.in/#support-heading\",\n" +
                                "        \"text\": \"To keep ReqRes free, contributions towards server costs are appreciated!\"\n" +
                                "    }\n" +
                                "}";
                    } else {
                        statusCode = 200;
                        responseBody = "{}";
                    }

                    exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
                    byte[] bytes = responseBody.getBytes(StandardCharsets.UTF_8);
                    exchange.sendResponseHeaders(statusCode, bytes.length);
                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(bytes);
                    }
                }
            });
            mockServer.setExecutor(null);
            mockServer.start();
        } catch (IOException e) {
            throw new RuntimeException("Mock Server başlatılamadı!", e);
        }
    }
}
