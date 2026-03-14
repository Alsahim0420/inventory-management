package inventario.dao;

import inventario.database.ConexionDB;
import inventario.model.ProductType;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductTypeDAO {

    public List<ProductType> getAllProductTypes() throws SQLException {
        String sql = "SELECT id, name FROM product_type ORDER BY name";
        List<ProductType> list = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new ProductType(rs.getInt("id"), rs.getString("name")));
            }
        }
        return list;
    }
}
