package fr.francois.tpstock;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    public List<Product> getAllProducts(Connection conn) throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT Code, Description, Stock, Min, Max, Créé, Modifié FROM Produits";

        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Product product = new Product(
                        rs.getString("Code"),
                        rs.getString("Description"),
                        rs.getInt("Stock"),
                        rs.getInt("Min"),
                        rs.getInt("Max"),
                        rs.getString("Créé"),
                        rs.getString("Modifié")
                );
                products.add(product);
            }
        }
        return products;
    }

    public void insertProduct(Connection conn, Product product) throws SQLException {
        String sql = "INSERT INTO Produits (Code, Description, Stock, Min, Max, Créé, Modifié) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, product.getCode());
            pstmt.setString(2, product.getDescription());
            pstmt.setInt(3, product.getStock());
            pstmt.setInt(4, product.getMinStock());
            pstmt.setInt(5, product.getMaxStock());
            pstmt.setString(6, product.getCreatedDate());
            pstmt.setString(7, product.getUpdatedDate());

            pstmt.executeUpdate();
        }
    }

    public void updateProduct(Connection conn, Product product) throws SQLException {
        String sql = "UPDATE Produits SET Description = ?, Stock = ?, Min = ?, Max = ?, Modifié = ? WHERE Code = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, product.getDescription());
            pstmt.setInt(2, product.getStock());
            pstmt.setInt(3, product.getMinStock());
            pstmt.setInt(4, product.getMaxStock());
            pstmt.setString(5, product.getUpdatedDate());
            pstmt.setString(6, product.getCode());

            pstmt.executeUpdate();
        }
    }
}