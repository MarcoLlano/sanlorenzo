package com.sanlorenzo.sausages.client;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sanlorenzo.sausages.client.dto.InventoryValuationReport;
import com.sanlorenzo.sausages.client.dto.LoginResponse;
import com.sanlorenzo.sausages.client.dto.ProductDto;
import com.sanlorenzo.sausages.client.dto.SaleDto;
import com.sanlorenzo.sausages.client.dto.SalesSummaryReport;
import com.sanlorenzo.sausages.client.dto.UserRole;
import com.sanlorenzo.sausages.client.dto.UserSummaryDto;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BackendApi {

    private static final TypeReference<List<ProductDto>> PRODUCT_LIST = new TypeReference<>() {};
    private static final TypeReference<List<SaleDto>> SALE_LIST = new TypeReference<>() {};
    private static final TypeReference<List<UserSummaryDto>> USER_LIST = new TypeReference<>() {};

    private final HttpClient http = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();
    private final ObjectMapper json = new ObjectMapper().registerModule(new JavaTimeModule());

    private String baseUrl;
    private volatile String bearerToken;

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = trimTrailingSlash(baseUrl);
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBearerToken(String bearerToken) {
        this.bearerToken = bearerToken;
    }

    public String getBearerToken() {
        return bearerToken;
    }

    public LoginResponse login(String username, String password) throws Exception {
        Map<String, String> body = new LinkedHashMap<>();
        body.put("username", username);
        body.put("password", password);
        String payload = json.writeValueAsString(body);
        HttpRequest req = HttpRequest.newBuilder(api("/api/auth/login"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload))
                .build();
        HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
        ensureOk(res, false);
        return json.readValue(res.body(), LoginResponse.class);
    }

    public List<ProductDto> listProducts() throws Exception {
        HttpResponse<String> res = sendJson(HttpRequest.newBuilder(api("/api/products")).GET(), true);
        return json.readValue(res.body(), PRODUCT_LIST);
    }

    public ProductDto createProduct(
            String name, String sku, BigDecimal unitPrice, int qty, int reorder, String description)
            throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", name);
        body.put("sku", sku);
        body.put("unitPrice", unitPrice);
        body.put("quantityOnHand", qty);
        body.put("reorderLevel", reorder);
        body.put("description", description);
        HttpResponse<String> res = sendJson(
                HttpRequest.newBuilder(api("/api/products"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body))),
                true);
        return json.readValue(res.body(), ProductDto.class);
    }

    public ProductDto adjustStock(long productId, int delta, String reason) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("delta", delta);
        body.put("reason", reason);
        HttpResponse<String> res = sendJson(
                HttpRequest.newBuilder(api("/api/products/" + productId + "/stock"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body))),
                true);
        return json.readValue(res.body(), ProductDto.class);
    }

    public SaleDto createSale(List<Map<String, Object>> lines, String notes) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("lines", lines);
        body.put("notes", notes);
        HttpResponse<String> res = sendJson(
                HttpRequest.newBuilder(api("/api/sales"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body))),
                true);
        return json.readValue(res.body(), SaleDto.class);
    }

    public List<SaleDto> listSales() throws Exception {
        HttpResponse<String> res = sendJson(HttpRequest.newBuilder(api("/api/sales")).GET(), true);
        return json.readValue(res.body(), SALE_LIST);
    }

    public SalesSummaryReport salesSummary(Instant from, Instant to) throws Exception {
        String q = "from=" + enc(from.toString()) + "&to=" + enc(to.toString());
        HttpResponse<String> res =
                sendJson(HttpRequest.newBuilder(api("/api/reports/sales-summary?" + q)).GET(), true);
        return json.readValue(res.body(), SalesSummaryReport.class);
    }

    public InventoryValuationReport inventoryValuation() throws Exception {
        HttpResponse<String> res =
                sendJson(HttpRequest.newBuilder(api("/api/reports/inventory-valuation")).GET(), true);
        return json.readValue(res.body(), InventoryValuationReport.class);
    }

    public List<ProductDto> lowStock() throws Exception {
        HttpResponse<String> res =
                sendJson(HttpRequest.newBuilder(api("/api/reports/low-stock")).GET(), true);
        return json.readValue(res.body(), PRODUCT_LIST);
    }

    public List<UserSummaryDto> listUsers() throws Exception {
        HttpResponse<String> res = sendJson(HttpRequest.newBuilder(api("/api/users")).GET(), true);
        return json.readValue(res.body(), USER_LIST);
    }

    public UserSummaryDto createUser(String username, String password, UserRole role, String fullName)
            throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("username", username);
        body.put("password", password);
        body.put("role", role.name());
        body.put("fullName", fullName);
        HttpResponse<String> res = sendJson(
                HttpRequest.newBuilder(api("/api/users"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body))),
                true);
        return json.readValue(res.body(), UserSummaryDto.class);
    }

    private HttpResponse<String> sendJson(HttpRequest.Builder builder, boolean auth) throws Exception {
        if (auth) {
            if (bearerToken == null || bearerToken.isBlank()) {
                throw new IOException("Not signed in");
            }
            builder.header("Authorization", "Bearer " + bearerToken);
        }
        HttpResponse<String> res = http.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        ensureOk(res, auth);
        return res;
    }

    private void ensureOk(HttpResponse<String> res, boolean auth) throws IOException {
        int code = res.statusCode();
        if (code >= 200 && code < 300) {
            return;
        }
        if (auth && code == 401) {
            bearerToken = null;
        }
        String detail = extractError(res.body());
        throw new IOException(code + " " + detail);
    }

    private static String extractError(String body) {
        if (body == null || body.isBlank()) {
            return "(no body)";
        }
        try {
            JsonNode n = new ObjectMapper().readTree(body);
            if (n.hasNonNull("error")) {
                return n.get("error").asText();
            }
        } catch (Exception ignored) {
            // fall through
        }
        return body;
    }

    private URI api(String pathAndQuery) {
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalStateException("Server base URL is not set");
        }
        return URI.create(baseUrl + pathAndQuery);
    }

    private static String trimTrailingSlash(String url) {
        if (url == null) {
            return "";
        }
        String u = url.trim();
        while (u.endsWith("/")) {
            u = u.substring(0, u.length() - 1);
        }
        return u;
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
