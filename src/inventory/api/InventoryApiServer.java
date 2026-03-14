package inventory.api;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import inventory.DatabaseConnection;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.*;

/**
 * Backend REST API en localhost. Hace las consultas a MySQL y expone JSON.
 * Ejecutar primero: java -cp "out:lib/*" inventory.api.InventoryApiServer
 * Luego la app Swing apunta a http://localhost:8080
 */
public class InventoryApiServer {
    private static final int PORT = 8080;
    private static final Gson GSON = new GsonBuilder().setDateFormat("yyyy-MM-dd").create();

    public static void main(String[] args) throws IOException {
        var server = com.sun.net.httpserver.HttpServer.create(new InetSocketAddress(PORT), 0);

        server.createContext("/api/product-types", InventoryApiServer::handleProductTypes);
        server.createContext("/api/categories", InventoryApiServer::handleCategories);
        server.createContext("/api/vendors", InventoryApiServer::handleVendors);
        server.createContext("/api/purchases", InventoryApiServer::handlePurchases);
        server.createContext("/api/products", InventoryApiServer::handleProducts);
        server.createContext("/api/dashboard", InventoryApiServer::handleDashboard);

        server.setExecutor(null);
        server.start();
        System.out.println("API inventario en http://localhost:" + PORT);
    }

    private static void sendJson(com.sun.net.httpserver.HttpExchange ex, int code, Object body) throws IOException {
        String json = body != null ? GSON.toJson(body) : "{}";
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        ex.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
        ex.sendResponseHeaders(code, json.getBytes(StandardCharsets.UTF_8).length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(json.getBytes(StandardCharsets.UTF_8));
        }
    }

    private static void handleProductTypes(com.sun.net.httpserver.HttpExchange ex) throws IOException {
        if (!"GET".equals(ex.getRequestMethod()) && !"POST".equals(ex.getRequestMethod()) && !"DELETE".equals(ex.getRequestMethod())) {
            sendJson(ex, 405, Map.of("error", "Method not allowed"));
            return;
        }
        try (Connection conn = DatabaseConnection.getConnection()) {
            if ("GET".equals(ex.getRequestMethod())) {
                var list = new ArrayList<Map<String, Object>>();
                try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT id, name FROM product_type ORDER BY name")) {
                    while (rs.next()) list.add(Map.of("id", rs.getInt("id"), "name", rs.getString("name")));
                }
                sendJson(ex, 200, list);
            } else if ("POST".equals(ex.getRequestMethod())) {
                Map<?, ?> body = GSON.fromJson(new InputStreamReader(ex.getRequestBody(), StandardCharsets.UTF_8), Map.class);
                String name = (String) body.get("name");
                if (name == null || name.isBlank()) { sendJson(ex, 400, Map.of("error", "name required")); return; }
                try (PreparedStatement st = conn.prepareStatement("INSERT INTO product_type (name) VALUES (?)")) {
                    st.setString(1, name.trim());
                    st.executeUpdate();
                }
                sendJson(ex, 201, Map.of("ok", true));
            } else {
                String path = ex.getRequestURI().getPath();
                int id = Integer.parseInt(path.substring(path.lastIndexOf('/') + 1));
                try (PreparedStatement st = conn.prepareStatement("DELETE FROM product_type WHERE id = ?")) {
                    st.setInt(1, id);
                    st.executeUpdate();
                }
                sendJson(ex, 200, Map.of("ok", true));
            }
        } catch (Exception e) {
            sendJson(ex, 500, Map.of("error", e.getMessage()));
        }
    }

    private static void handleCategories(com.sun.net.httpserver.HttpExchange ex) throws IOException {
        if (!"GET".equals(ex.getRequestMethod()) && !"POST".equals(ex.getRequestMethod()) && !"DELETE".equals(ex.getRequestMethod())) {
            sendJson(ex, 405, Map.of("error", "Method not allowed"));
            return;
        }
        try (Connection conn = DatabaseConnection.getConnection()) {
            if ("GET".equals(ex.getRequestMethod())) {
                var list = new ArrayList<Map<String, Object>>();
                try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT id, name FROM category ORDER BY name")) {
                    while (rs.next()) list.add(Map.of("id", rs.getInt("id"), "name", rs.getString("name")));
                }
                sendJson(ex, 200, list);
            } else if ("POST".equals(ex.getRequestMethod())) {
                Map<?, ?> body = GSON.fromJson(new InputStreamReader(ex.getRequestBody(), StandardCharsets.UTF_8), Map.class);
                String name = (String) body.get("name");
                if (name == null || name.isBlank()) { sendJson(ex, 400, Map.of("error", "name required")); return; }
                try (PreparedStatement st = conn.prepareStatement("INSERT INTO category (name) VALUES (?)")) {
                    st.setString(1, name.trim());
                    st.executeUpdate();
                }
                sendJson(ex, 201, Map.of("ok", true));
            } else {
                String path = ex.getRequestURI().getPath();
                int id = Integer.parseInt(path.substring(path.lastIndexOf('/') + 1));
                try (PreparedStatement st = conn.prepareStatement("DELETE FROM category WHERE id = ?")) {
                    st.setInt(1, id);
                    st.executeUpdate();
                }
                sendJson(ex, 200, Map.of("ok", true));
            }
        } catch (Exception e) {
            sendJson(ex, 500, Map.of("error", e.getMessage()));
        }
    }

    private static void handleVendors(com.sun.net.httpserver.HttpExchange ex) throws IOException {
        if (!"GET".equals(ex.getRequestMethod()) && !"POST".equals(ex.getRequestMethod()) && !"DELETE".equals(ex.getRequestMethod())) {
            sendJson(ex, 405, Map.of("error", "Method not allowed"));
            return;
        }
        try (Connection conn = DatabaseConnection.getConnection()) {
            if ("GET".equals(ex.getRequestMethod())) {
                var list = new ArrayList<Map<String, Object>>();
                try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT id, name, contact, phone FROM vendor ORDER BY name")) {
                    while (rs.next()) list.add(Map.of("id", rs.getInt("id"), "name", n(rs.getString("name")), "contact", n(rs.getString("contact")), "phone", n(rs.getString("phone"))));
                }
                sendJson(ex, 200, list);
            } else if ("POST".equals(ex.getRequestMethod())) {
                Map<?, ?> body = GSON.fromJson(new InputStreamReader(ex.getRequestBody(), StandardCharsets.UTF_8), Map.class);
                String name = (String) body.get("name");
                if (name == null || name.isBlank()) { sendJson(ex, 400, Map.of("error", "name required")); return; }
                String contact = body.get("contact") != null ? body.get("contact").toString() : "";
                String phone = body.get("phone") != null ? body.get("phone").toString() : "";
                try (PreparedStatement st = conn.prepareStatement("INSERT INTO vendor (name, contact, phone) VALUES (?, ?, ?)")) {
                    st.setString(1, name.trim());
                    st.setString(2, contact);
                    st.setString(3, phone);
                    st.executeUpdate();
                }
                sendJson(ex, 201, Map.of("ok", true));
            } else {
                String path = ex.getRequestURI().getPath();
                int id = Integer.parseInt(path.substring(path.lastIndexOf('/') + 1));
                try (PreparedStatement st = conn.prepareStatement("DELETE FROM vendor WHERE id = ?")) {
                    st.setInt(1, id);
                    st.executeUpdate();
                }
                sendJson(ex, 200, Map.of("ok", true));
            }
        } catch (Exception e) {
            sendJson(ex, 500, Map.of("error", e.getMessage()));
        }
    }

    private static String n(String s) { return s == null ? "" : s; }

    private static void handlePurchases(com.sun.net.httpserver.HttpExchange ex) throws IOException {
        if (!"GET".equals(ex.getRequestMethod()) && !"POST".equals(ex.getRequestMethod()) && !"DELETE".equals(ex.getRequestMethod())) {
            sendJson(ex, 405, Map.of("error", "Method not allowed"));
            return;
        }
        try (Connection conn = DatabaseConnection.getConnection()) {
            if ("GET".equals(ex.getRequestMethod())) {
                var list = new ArrayList<Map<String, Object>>();
                String sql = "SELECT p.id, v.name AS vendor_name, p.purchase_date, p.description FROM purchase p LEFT JOIN vendor v ON p.vendor_id = v.id ORDER BY p.purchase_date DESC";
                try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
                    while (rs.next()) {
                        java.sql.Date d = rs.getDate("purchase_date");
                        list.add(Map.of("id", rs.getInt("id"), "vendorName", n(rs.getString("vendor_name")), "purchaseDate", d != null ? d.toString() : "", "description", n(rs.getString("description"))));
                    }
                }
                sendJson(ex, 200, list);
            } else if ("POST".equals(ex.getRequestMethod())) {
                Map<?, ?> body = GSON.fromJson(new InputStreamReader(ex.getRequestBody(), StandardCharsets.UTF_8), Map.class);
                int vendorId = ((Number) body.get("vendorId")).intValue();
                String purchaseDate = (String) body.get("purchaseDate");
                String description = body.get("description") != null ? body.get("description").toString() : "";
                try (PreparedStatement st = conn.prepareStatement("INSERT INTO purchase (vendor_id, purchase_date, description) VALUES (?, ?, ?)")) {
                    st.setInt(1, vendorId);
                    st.setString(2, purchaseDate);
                    st.setString(3, description);
                    st.executeUpdate();
                }
                sendJson(ex, 201, Map.of("ok", true));
            } else {
                String path = ex.getRequestURI().getPath();
                int id = Integer.parseInt(path.substring(path.lastIndexOf('/') + 1));
                try (PreparedStatement st = conn.prepareStatement("DELETE FROM purchase WHERE id = ?")) {
                    st.setInt(1, id);
                    st.executeUpdate();
                }
                sendJson(ex, 200, Map.of("ok", true));
            }
        } catch (Exception e) {
            sendJson(ex, 500, Map.of("error", e.getMessage()));
        }
    }

    private static void handleProducts(com.sun.net.httpserver.HttpExchange ex) throws IOException {
        if (!"GET".equals(ex.getRequestMethod()) && !"POST".equals(ex.getRequestMethod()) && !"DELETE".equals(ex.getRequestMethod())) {
            sendJson(ex, 405, Map.of("error", "Method not allowed"));
            return;
        }
        try (Connection conn = DatabaseConnection.getConnection()) {
            if ("GET".equals(ex.getRequestMethod())) {
                var list = new ArrayList<Map<String, Object>>();
                try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT id, serialNumber, statusType FROM product ORDER BY id DESC")) {
                    while (rs.next()) list.add(Map.of("id", rs.getInt("id"), "serialNumber", n(rs.getString("serialNumber")), "statusType", n(rs.getString("statusType"))));
                }
                sendJson(ex, 200, list);
            } else if ("POST".equals(ex.getRequestMethod())) {
                Map<?, ?> body = GSON.fromJson(new InputStreamReader(ex.getRequestBody(), StandardCharsets.UTF_8), Map.class);
                String serialNumber = (String) body.get("serialNumber");
                String statusType = body.get("statusType") != null ? body.get("statusType").toString() : "";
                if (serialNumber == null || serialNumber.isBlank()) { sendJson(ex, 400, Map.of("error", "serialNumber required")); return; }
                try (PreparedStatement st = conn.prepareStatement("INSERT INTO product (serialNumber, statusType) VALUES (?, ?)")) {
                    st.setString(1, serialNumber.trim());
                    st.setString(2, statusType);
                    st.executeUpdate();
                }
                sendJson(ex, 201, Map.of("ok", true));
            } else {
                String path = ex.getRequestURI().getPath();
                int id = Integer.parseInt(path.substring(path.lastIndexOf('/') + 1));
                try (PreparedStatement st = conn.prepareStatement("DELETE FROM product WHERE id = ?")) {
                    st.setInt(1, id);
                    st.executeUpdate();
                }
                sendJson(ex, 200, Map.of("ok", true));
            }
        } catch (Exception e) {
            sendJson(ex, 500, Map.of("error", e.getMessage()));
        }
    }

    private static void handleDashboard(com.sun.net.httpserver.HttpExchange ex) throws IOException {
        if (!"GET".equals(ex.getRequestMethod())) {
            sendJson(ex, 405, Map.of("error", "Method not allowed"));
            return;
        }
        String path = ex.getRequestURI().getPath();
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (path.endsWith("/counts")) {
                int total = 0, available = 0, assigned = 0, maintenance = 0, vendors = 0;
                try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT COUNT(*) AS c FROM product")) { if (rs.next()) total = rs.getInt("c"); }
                try (PreparedStatement st = conn.prepareStatement("SELECT COUNT(*) AS c FROM product WHERE statusType = ?")) {
                    st.setString(1, "Disponible"); try (ResultSet rs = st.executeQuery()) { if (rs.next()) available = rs.getInt("c"); }
                }
                try (PreparedStatement st = conn.prepareStatement("SELECT COUNT(*) AS c FROM product WHERE statusType = ?")) {
                    st.setString(1, "Asignado"); try (ResultSet rs = st.executeQuery()) { if (rs.next()) assigned = rs.getInt("c"); }
                }
                try (PreparedStatement st = conn.prepareStatement("SELECT COUNT(*) AS c FROM product WHERE statusType = ?")) {
                    st.setString(1, "Mantenimiento"); try (ResultSet rs = st.executeQuery()) { if (rs.next()) maintenance = rs.getInt("c"); }
                }
                try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT COUNT(*) AS c FROM vendor")) { if (rs.next()) vendors = rs.getInt("c"); }
                sendJson(ex, 200, Map.of("totalProducts", total, "available", available, "assigned", assigned, "maintenance", maintenance, "totalVendors", vendors));
            } else if (path.endsWith("/recent")) {
                var list = new ArrayList<Map<String, Object>>();
                try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT id, serialNumber, statusType FROM product ORDER BY id DESC LIMIT 20")) {
                    while (rs.next()) list.add(Map.of("id", rs.getInt("id"), "serialNumber", n(rs.getString("serialNumber")), "statusType", n(rs.getString("statusType"))));
                }
                sendJson(ex, 200, list);
            } else if (path.endsWith("/activity")) {
                var list = new ArrayList<String>();
                try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT id, serialNumber, statusType FROM product ORDER BY id DESC LIMIT 5")) {
                    int row = 0;
                    while (rs.next() && row < 5) {
                        list.add("Producto #" + rs.getInt("id") + " — " + rs.getString("serialNumber") + " (" + rs.getString("statusType") + ")");
                        row++;
                    }
                }
                sendJson(ex, 200, list);
            } else {
                sendJson(ex, 404, Map.of("error", "Not found"));
            }
        } catch (Exception e) {
            sendJson(ex, 500, Map.of("error", e.getMessage()));
        }
    }
}
