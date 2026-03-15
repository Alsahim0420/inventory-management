package inventory.api;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Cliente para las APIs del backend en localhost.
 * La app Swing usa este cliente en lugar de JDBC cuando el backend está corriendo.
 */
public class ApiClient {
    private static final String BASE_URL = "http://localhost:8080";
    private static final Gson GSON = new GsonBuilder().setDateFormat("yyyy-MM-dd").create();

    public static boolean isAvailable() {
        try {
            HttpURLConnection c = (HttpURLConnection) new URL(BASE_URL + "/api/products").openConnection();
            c.setRequestMethod("GET");
            c.setConnectTimeout(2000);
            c.setReadTimeout(2000);
            int code = c.getResponseCode();
            c.disconnect();
            return code == 200;
        } catch (Exception e) {
            return false;
        }
    }

    private static String readResponse(HttpURLConnection conn) throws IOException {
        InputStream in = conn.getResponseCode() >= 400 ? conn.getErrorStream() : conn.getInputStream();
        if (in == null) return "{}";
        try (Reader r = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            StringBuilder sb = new StringBuilder();
            char[] buf = new char[1024];
            int n;
            while ((n = r.read(buf)) >= 0) sb.append(buf, 0, n);
            return sb.toString();
        }
    }

    // --- Product types ---
    public static List<Map<String, Object>> getProductTypes() throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(BASE_URL + "/api/product-types").openConnection();
        c.setRequestMethod("GET");
        String json = readResponse(c);
        if (c.getResponseCode() != 200) throw new IOException(json);
        return GSON.fromJson(json, new TypeToken<List<Map<String, Object>>>(){}.getType());
    }

    public static void addProductType(String name) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(BASE_URL + "/api/product-types").openConnection();
        c.setRequestMethod("POST");
        c.setRequestProperty("Content-Type", "application/json");
        c.setDoOutput(true);
        c.getOutputStream().write(GSON.toJson(Map.of("name", name)).getBytes(StandardCharsets.UTF_8));
        if (c.getResponseCode() != 201) throw new IOException(readResponse(c));
    }

    public static void deleteProductType(int id) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(BASE_URL + "/api/product-types/" + id).openConnection();
        c.setRequestMethod("DELETE");
        if (c.getResponseCode() != 200) throw new IOException(readResponse(c));
    }

    // --- Categories ---
    public static List<Map<String, Object>> getCategories() throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(BASE_URL + "/api/categories").openConnection();
        c.setRequestMethod("GET");
        String json = readResponse(c);
        if (c.getResponseCode() != 200) throw new IOException(json);
        return GSON.fromJson(json, new TypeToken<List<Map<String, Object>>>(){}.getType());
    }

    public static void addCategory(String name) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(BASE_URL + "/api/categories").openConnection();
        c.setRequestMethod("POST");
        c.setRequestProperty("Content-Type", "application/json");
        c.setDoOutput(true);
        c.getOutputStream().write(GSON.toJson(Map.of("name", name)).getBytes(StandardCharsets.UTF_8));
        if (c.getResponseCode() != 201) throw new IOException(readResponse(c));
    }

    public static void deleteCategory(int id) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(BASE_URL + "/api/categories/" + id).openConnection();
        c.setRequestMethod("DELETE");
        if (c.getResponseCode() != 200) throw new IOException(readResponse(c));
    }

    // --- Vendors ---
    public static List<Map<String, Object>> getVendors() throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(BASE_URL + "/api/vendors").openConnection();
        c.setRequestMethod("GET");
        String json = readResponse(c);
        if (c.getResponseCode() != 200) throw new IOException(json);
        return GSON.fromJson(json, new TypeToken<List<Map<String, Object>>>(){}.getType());
    }

    public static void addVendor(String name, String contact, String phone) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(BASE_URL + "/api/vendors").openConnection();
        c.setRequestMethod("POST");
        c.setRequestProperty("Content-Type", "application/json");
        c.setDoOutput(true);
        c.getOutputStream().write(GSON.toJson(Map.of("name", name, "contact", contact != null ? contact : "", "phone", phone != null ? phone : "")).getBytes(StandardCharsets.UTF_8));
        if (c.getResponseCode() != 201) throw new IOException(readResponse(c));
    }

    public static void deleteVendor(int id) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(BASE_URL + "/api/vendors/" + id).openConnection();
        c.setRequestMethod("DELETE");
        if (c.getResponseCode() != 200) throw new IOException(readResponse(c));
    }

    // --- Purchases ---
    public static List<Map<String, Object>> getPurchases() throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(BASE_URL + "/api/purchases").openConnection();
        c.setRequestMethod("GET");
        String json = readResponse(c);
        if (c.getResponseCode() != 200) throw new IOException(json);
        return GSON.fromJson(json, new TypeToken<List<Map<String, Object>>>(){}.getType());
    }

    public static void addPurchase(int vendorId, String purchaseDate, String description) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(BASE_URL + "/api/purchases").openConnection();
        c.setRequestMethod("POST");
        c.setRequestProperty("Content-Type", "application/json");
        c.setDoOutput(true);
        c.getOutputStream().write(GSON.toJson(Map.of("vendorId", vendorId, "purchaseDate", purchaseDate, "description", description != null ? description : "")).getBytes(StandardCharsets.UTF_8));
        if (c.getResponseCode() != 201) throw new IOException(readResponse(c));
    }

    public static void deletePurchase(int id) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(BASE_URL + "/api/purchases/" + id).openConnection();
        c.setRequestMethod("DELETE");
        if (c.getResponseCode() != 200) throw new IOException(readResponse(c));
    }

    // --- Products ---
    public static List<Map<String, Object>> getProducts() throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(BASE_URL + "/api/products").openConnection();
        c.setRequestMethod("GET");
        String json = readResponse(c);
        if (c.getResponseCode() != 200) throw new IOException(json);
        return GSON.fromJson(json, new TypeToken<List<Map<String, Object>>>(){}.getType());
    }

    public static void addProduct(String serialNumber, String statusType, int productTypeId, int categoryId, int vendorId, int purchaseId) throws IOException {
        Map<String, Object> body = new HashMap<>();
        body.put("serialNumber", serialNumber != null ? serialNumber : "");
        body.put("statusType", statusType != null ? statusType : "");
        body.put("productTypeId", productTypeId <= 0 ? null : productTypeId);
        body.put("categoryId", categoryId <= 0 ? null : categoryId);
        body.put("vendorId", vendorId <= 0 ? null : vendorId);
        body.put("purchaseId", purchaseId <= 0 ? null : purchaseId);
        HttpURLConnection c = (HttpURLConnection) new URL(BASE_URL + "/api/products").openConnection();
        c.setRequestMethod("POST");
        c.setRequestProperty("Content-Type", "application/json");
        c.setDoOutput(true);
        c.getOutputStream().write(GSON.toJson(body).getBytes(StandardCharsets.UTF_8));
        if (c.getResponseCode() != 201) throw new IOException(readResponse(c));
    }

    public static void deleteProduct(int id) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(BASE_URL + "/api/products/" + id).openConnection();
        c.setRequestMethod("DELETE");
        if (c.getResponseCode() != 200) throw new IOException(readResponse(c));
    }

    // --- Dashboard ---
    public static Map<String, Object> getDashboardCounts() throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(BASE_URL + "/api/dashboard/counts").openConnection();
        c.setRequestMethod("GET");
        String json = readResponse(c);
        if (c.getResponseCode() != 200) throw new IOException(json);
        return GSON.fromJson(json, new TypeToken<Map<String, Object>>(){}.getType());
    }

    public static List<Map<String, Object>> getDashboardRecent() throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(BASE_URL + "/api/dashboard/recent").openConnection();
        c.setRequestMethod("GET");
        String json = readResponse(c);
        if (c.getResponseCode() != 200) throw new IOException(json);
        return GSON.fromJson(json, new TypeToken<List<Map<String, Object>>>(){}.getType());
    }

    public static List<String> getDashboardActivity() throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(BASE_URL + "/api/dashboard/activity").openConnection();
        c.setRequestMethod("GET");
        String json = readResponse(c);
        if (c.getResponseCode() != 200) throw new IOException(json);
        return GSON.fromJson(json, new TypeToken<List<String>>(){}.getType());
    }
}
