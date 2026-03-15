package inventory;

import inventory.api.ApiClient;

import java.io.IOException;
import java.sql.*;
import java.util.*;

/**
 * Capa de datos: usa las APIs (localhost:8080) si el backend está corriendo;
 * si no, usa JDBC directo a MySQL.
 */
public final class DataService {

    public static boolean useApi() {
        return ApiClient.isAvailable();
    }

    // --- Product types ---
    public static List<Map<String, Object>> getProductTypes() {
        if (ApiClient.isAvailable()) {
            try { return ApiClient.getProductTypes(); } catch (IOException e) { throw new RuntimeException(e); }
        }
        return getProductTypesFromDb();
    }

    public static void addProductType(String name) {
        if (ApiClient.isAvailable()) {
            try { ApiClient.addProductType(name); return; } catch (IOException e) { throw new RuntimeException(e); }
        }
        addProductTypeDb(name);
    }

    public static void deleteProductType(int id) {
        if (ApiClient.isAvailable()) {
            try { ApiClient.deleteProductType(id); return; } catch (IOException e) { throw new RuntimeException(e); }
        }
        deleteProductTypeDb(id);
    }

    private static List<Map<String, Object>> getProductTypesFromDb() {
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, name FROM product_type ORDER BY name")) {
            while (rs.next()) list.add(Map.of("id", rs.getInt("id"), "name", rs.getString("name")));
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    private static void addProductTypeDb(String name) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement st = conn.prepareStatement("INSERT INTO product_type (name) VALUES (?)")) {
            st.setString(1, name);
            st.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    private static void deleteProductTypeDb(int id) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement st = conn.prepareStatement("DELETE FROM product_type WHERE id = ?")) {
            st.setInt(1, id);
            st.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    // --- Categories ---
    public static List<Map<String, Object>> getCategories() {
        if (ApiClient.isAvailable()) {
            try { return ApiClient.getCategories(); } catch (IOException e) { throw new RuntimeException(e); }
        }
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, name FROM category ORDER BY name")) {
            while (rs.next()) list.add(Map.of("id", rs.getInt("id"), "name", rs.getString("name")));
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public static void addCategory(String name) {
        if (ApiClient.isAvailable()) {
            try { ApiClient.addCategory(name); return; } catch (IOException e) { throw new RuntimeException(e); }
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement st = conn.prepareStatement("INSERT INTO category (name) VALUES (?)")) {
            st.setString(1, name);
            st.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public static void deleteCategory(int id) {
        if (ApiClient.isAvailable()) {
            try { ApiClient.deleteCategory(id); return; } catch (IOException e) { throw new RuntimeException(e); }
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement st = conn.prepareStatement("DELETE FROM category WHERE id = ?")) {
            st.setInt(1, id);
            st.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    // --- Vendors ---
    public static List<Map<String, Object>> getVendors() {
        if (ApiClient.isAvailable()) {
            try { return ApiClient.getVendors(); } catch (IOException e) { throw new RuntimeException(e); }
        }
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, name, contact, phone FROM vendor ORDER BY name")) {
            while (rs.next()) list.add(Map.of("id", rs.getInt("id"), "name", n(rs.getString("name")), "contact", n(rs.getString("contact")), "phone", n(rs.getString("phone"))));
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public static void addVendor(String name, String contact, String phone) {
        if (ApiClient.isAvailable()) {
            try { ApiClient.addVendor(name, contact, phone); return; } catch (IOException e) { throw new RuntimeException(e); }
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement st = conn.prepareStatement("INSERT INTO vendor (name, contact, phone) VALUES (?, ?, ?)")) {
            st.setString(1, name);
            st.setString(2, contact != null ? contact : "");
            st.setString(3, phone != null ? phone : "");
            st.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public static void deleteVendor(int id) {
        if (ApiClient.isAvailable()) {
            try { ApiClient.deleteVendor(id); return; } catch (IOException e) { throw new RuntimeException(e); }
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement st = conn.prepareStatement("DELETE FROM vendor WHERE id = ?")) {
            st.setInt(1, id);
            st.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    // --- Purchases ---
    public static List<Map<String, Object>> getPurchases() {
        if (ApiClient.isAvailable()) {
            try { return ApiClient.getPurchases(); } catch (IOException e) { throw new RuntimeException(e); }
        }
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT p.id, v.name AS vendor_name, p.purchase_date, p.description FROM purchase p LEFT JOIN vendor v ON p.vendor_id = v.id ORDER BY p.purchase_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                java.sql.Date d = rs.getDate("purchase_date");
                list.add(Map.of("id", rs.getInt("id"), "vendorName", n(rs.getString("vendor_name")), "purchaseDate", d != null ? d.toString() : "", "description", n(rs.getString("description"))));
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    public static void addPurchase(int vendorId, String purchaseDate, String description) {
        if (ApiClient.isAvailable()) {
            try { ApiClient.addPurchase(vendorId, purchaseDate, description); return; } catch (IOException e) { throw new RuntimeException(e); }
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement st = conn.prepareStatement("INSERT INTO purchase (vendor_id, purchase_date, description) VALUES (?, ?, ?)")) {
            st.setInt(1, vendorId);
            st.setString(2, purchaseDate);
            st.setString(3, description != null ? description : "");
            st.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    public static void deletePurchase(int id) {
        if (ApiClient.isAvailable()) {
            try { ApiClient.deletePurchase(id); return; } catch (IOException e) { throw new RuntimeException(e); }
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement st = conn.prepareStatement("DELETE FROM purchase WHERE id = ?")) {
            st.setInt(1, id);
            st.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    // --- Products ---
    private static final String PRODUCTS_SQL = "SELECT p.id, p.serialNumber, p.statusType, " +
            "p.productType_id AS productTypeId, pt.name AS productTypeName, " +
            "p.category_id AS categoryId, c.name AS categoryName, " +
            "p.vendor_id AS vendorId, v.name AS vendorName, p.purchase_id AS purchaseId " +
            "FROM product p LEFT JOIN product_type pt ON p.productType_id = pt.id " +
            "LEFT JOIN category c ON p.category_id = c.id LEFT JOIN vendor v ON p.vendor_id = v.id " +
            "ORDER BY p.id DESC";
    private static final String PRODUCTS_SQL_SIMPLE = "SELECT id, serialNumber, statusType FROM product ORDER BY id DESC";

    public static List<Map<String, Object>> getProducts() {
        if (ApiClient.isAvailable()) {
            try { return ApiClient.getProducts(); } catch (IOException e) { throw new RuntimeException(e); }
        }
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(PRODUCTS_SQL)) {
            while (rs.next()) list.add(productRow(rs));
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("Unknown column")) {
                try (Connection conn = DatabaseConnection.getConnection();
                     Statement st = conn.createStatement();
                     ResultSet rs = st.executeQuery(PRODUCTS_SQL_SIMPLE)) {
                    while (rs.next()) list.add(productRowSimple(rs));
                } catch (SQLException e2) { throw new RuntimeException(e2); }
            } else throw new RuntimeException(e);
        }
        return list;
    }

    private static Map<String, Object> productRow(ResultSet rs) throws SQLException {
        Map<String, Object> m = new HashMap<>();
        m.put("id", rs.getInt("id"));
        m.put("serialNumber", n(rs.getString("serialNumber")));
        m.put("statusType", n(rs.getString("statusType")));
        m.put("productTypeId", rs.getObject("productTypeId"));
        m.put("productTypeName", n(rs.getString("productTypeName")));
        m.put("categoryId", rs.getObject("categoryId"));
        m.put("categoryName", n(rs.getString("categoryName")));
        m.put("vendorId", rs.getObject("vendorId"));
        m.put("vendorName", n(rs.getString("vendorName")));
        m.put("purchaseId", rs.getObject("purchaseId"));
        return m;
    }

    private static Map<String, Object> productRowSimple(ResultSet rs) throws SQLException {
        Map<String, Object> m = new HashMap<>();
        m.put("id", rs.getInt("id"));
        m.put("serialNumber", n(rs.getString("serialNumber")));
        m.put("statusType", n(rs.getString("statusType")));
        m.put("productTypeId", null);
        m.put("productTypeName", "");
        m.put("categoryId", null);
        m.put("categoryName", "");
        m.put("vendorId", null);
        m.put("vendorName", "");
        m.put("purchaseId", null);
        return m;
    }

    public static void addProduct(String serialNumber, String statusType, int productTypeId, int categoryId, int vendorId, int purchaseId) {
        if (ApiClient.isAvailable()) {
            try { ApiClient.addProduct(serialNumber, statusType, productTypeId, categoryId, vendorId, purchaseId); return; } catch (IOException e) { throw new RuntimeException(e); }
        }
        String sqlFull = "INSERT INTO product (serialNumber, statusType, productType_id, category_id, vendor_id, purchase_id) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement st = conn.prepareStatement(sqlFull)) {
            st.setString(1, serialNumber);
            st.setString(2, statusType != null ? statusType : "");
            setIntOrNull(st, 3, productTypeId <= 0 ? null : productTypeId);
            setIntOrNull(st, 4, categoryId <= 0 ? null : categoryId);
            setIntOrNull(st, 5, vendorId <= 0 ? null : vendorId);
            setIntOrNull(st, 6, purchaseId <= 0 ? null : purchaseId);
            st.executeUpdate();
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("Unknown column")) {
                try (Connection conn = DatabaseConnection.getConnection();
                     PreparedStatement st = conn.prepareStatement("INSERT INTO product (serialNumber, statusType) VALUES (?, ?)")) {
                    st.setString(1, serialNumber);
                    st.setString(2, statusType != null ? statusType : "");
                    st.executeUpdate();
                } catch (SQLException e2) { throw new RuntimeException(e2); }
            } else throw new RuntimeException(e);
        }
    }

    private static void setIntOrNull(PreparedStatement st, int index, Integer value) throws SQLException {
        if (value == null) st.setNull(index, Types.INTEGER); else st.setInt(index, value);
    }

    public static void deleteProduct(int id) {
        if (ApiClient.isAvailable()) {
            try { ApiClient.deleteProduct(id); return; } catch (IOException e) { throw new RuntimeException(e); }
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement st = conn.prepareStatement("DELETE FROM product WHERE id = ?")) {
            st.setInt(1, id);
            st.executeUpdate();
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    // --- Dashboard ---
    public static Map<String, Object> getDashboardCounts() {
        if (ApiClient.isAvailable()) {
            try { return ApiClient.getDashboardCounts(); } catch (IOException e) { throw new RuntimeException(e); }
        }
        Map<String, Object> m = new HashMap<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            m.put("totalProducts", count(conn, "SELECT COUNT(*) FROM product"));
            m.put("available", count(conn, "SELECT COUNT(*) FROM product WHERE statusType = 'Disponible'"));
            m.put("assigned", count(conn, "SELECT COUNT(*) FROM product WHERE statusType = 'Asignado'"));
            m.put("maintenance", count(conn, "SELECT COUNT(*) FROM product WHERE statusType = 'Mantenimiento'"));
            m.put("totalVendors", count(conn, "SELECT COUNT(*) FROM vendor"));
        } catch (SQLException e) { throw new RuntimeException(e); }
        return m;
    }

    private static int count(Connection conn, String sql) throws SQLException {
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public static List<Map<String, Object>> getDashboardRecent() {
        if (ApiClient.isAvailable()) {
            try { return ApiClient.getDashboardRecent(); } catch (IOException e) { throw new RuntimeException(e); }
        }
        return getProducts(); // same query, limit in panel
    }

    public static List<String> getDashboardActivity() {
        if (ApiClient.isAvailable()) {
            try { return ApiClient.getDashboardActivity(); } catch (IOException e) { throw new RuntimeException(e); }
        }
        List<String> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT id, serialNumber, statusType FROM product ORDER BY id DESC LIMIT 5")) {
            int row = 0;
            while (rs.next() && row < 5) {
                list.add("Producto #" + rs.getInt("id") + " — " + rs.getString("serialNumber") + " (" + rs.getString("statusType") + ")");
                row++;
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
        return list;
    }

    private static String n(String s) { return s == null ? "" : s; }

    private DataService() {}
}
