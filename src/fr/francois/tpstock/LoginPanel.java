package fr.francois.tpstock;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class LoginPanel extends JPanel {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel messageLabel;

    private final UserDAO userDAO = new UserDAO();

    //zone de connexion
    public LoginPanel(MainFrame frame) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Color.decode("#2C3E50"));
        setBorder(BorderFactory.createEmptyBorder(60, 40, 40, 40));

        JLabel title = new JLabel("Mon Application");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setAlignmentX(CENTER_ALIGNMENT);
        add(title);

        add(Box.createVerticalStrut(30));

        // ... (Champs usernameField et passwordField) ...
        usernameField = new JTextField();
        usernameField.setMaximumSize(new Dimension(250, 35));
        usernameField.setToolTipText("Nom d'utilisateur");
        add(usernameField);

        add(Box.createVerticalStrut(15));

        passwordField = new JPasswordField();
        passwordField.setMaximumSize(new Dimension(250, 35));
        passwordField.setToolTipText("Mot de passe");
        add(passwordField);

        add(Box.createVerticalStrut(25));

        JButton loginButton = new JButton("Se connecter");
        loginButton.setBackground(Color.decode("#3498DB"));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Arial", Font.BOLD, 14));
        loginButton.setAlignmentX(CENTER_ALIGNMENT);
        add(loginButton);

        add(Box.createVerticalStrut(15));

        messageLabel = new JLabel("");
        messageLabel.setForeground(Color.RED);
        messageLabel.setAlignmentX(CENTER_ALIGNMENT);
        add(messageLabel);

        // Action du bouton
        loginButton.addActionListener(e -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());

            messageLabel.setText(""); // Nettoyer le message d'erreur précédent

            if (username.isEmpty() || password.isEmpty()) {
                messageLabel.setText("Veuillez remplir tous les champs !");
                return;
            }

            // Tenter la connexion à la BDD pour authentification
            try (Connection conn = DriverManager.getConnection(MainFrame.DB_URL, MainFrame.DB_USER, MainFrame.DB_PASSWORD)) {

                String accessLevel = userDAO.authenticate(conn, username, password);

                if (accessLevel != null) {
                    // Authentification réussie
                    MainFrame.accessLevel = accessLevel;
                    frame.showDashboard();
                } else {
                    // Échec de l'authentification
                    messageLabel.setText("Nom d'utilisateur ou mot de passe incorrect.");
                }

            } catch (SQLException ex) {
                System.err.println("Erreur SQL lors de l'authentification: " + ex.getMessage());
                messageLabel.setText("Erreur de connexion à la base de données.");
            }
        });
    }
}