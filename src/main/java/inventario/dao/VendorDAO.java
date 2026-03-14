package inventario.dao;

import inventario.database.ConexionDB;
import inventario.model.Vendor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VendorDAO {

    public List<Vendor> getAllVendors() throws SQLException {
        String sql = "SELECT id, name, contact, phone FROM vendor ORDER BY name";
        List<Vendor> list = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Vendor(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("contact"),
                        rs.getString("phone")
                ));
            }
        }
        return list;
    }
}
