package inventario.dao;

import inventario.database.ConexionDB;
import inventario.model.Product;
import inventario.model.ProductRow;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    public void insertProduct(Product p) throws SQLException {
        String sql = "INSERT INTO product (serialNumber, productType_id, category_id, vendor_id, purchase_id, statusType) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement st = conn.prepareStatement(sql)) {
            st.setString(1, p.getSerialNumber());
            st.setInt(2, p.getProductTypeId());
            st.setInt(3, p.getCategoryId());
            st.setInt(4, p.getVendorId());
            st.setInt(5, p.getPurchaseId());
            st.setString(6, p.getStatusType());
            st.executeUpdate();
        }
    }

    public List<ProductRow> getAllProducts() throws SQLException {
        String sql = "SELECT p.id, p.serialNumber, pt.name AS productTypeName, c.name AS categoryName, v.name AS vendorName, p.statusType " +
                "FROM product p " +
                "LEFT JOIN product_type pt ON p.productType_id = pt.id " +
                "LEFT JOIN category c ON p.category_id = c.id " +
                "LEFT JOIN vendor v ON p.vendor_id = v.id";
        List<ProductRow> list = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new ProductRow(
                        rs.getInt("id"),
                        rs.getString("serialNumber"),
                        rs.getString("productTypeName"),
                        rs.getString("categoryName"),
                        rs.getString("vendorName"),
                        rs.getString("statusType")
                ));
            }
        }
        return list;
    }

    public void deleteProduct(int id) throws SQLException {
        String sql = "DELETE FROM product WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement st = conn.prepareStatement(sql)) {
            st.setInt(1, id);
            st.executeUpdate();
        }
    }
}
