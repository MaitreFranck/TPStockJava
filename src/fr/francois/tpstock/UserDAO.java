package fr.francois.tpstock;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    private static final String FIND_USER_SQL =
            "SELECT access_level FROM Users WHERE username = ? AND password = ?";

    /**
     * Tente de connecter un utilisateur.
     * @return Le niveau d'accès (ex: "admin", "user") si succès, ou null si échec.
     */
    public String authenticate(Connection conn, String username, String password) throws SQLException {

        try (PreparedStatement pstmt = conn.prepareStatement(FIND_USER_SQL)) {
            pstmt.setString(1, username);
            pstmt.setString(2, password);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    // Authentification réussie
                    return rs.getString("access_level");
                } else {
                    // Échec de l'authentification
                    return null;
                }
            }
        }
    }
}