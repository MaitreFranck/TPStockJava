package fr.francois.tpstock;

import javax.swing.*;
import java.awt.*;

public class DashboardPanel extends JPanel {
    public DashboardPanel(MainFrame frame) {
        setLayout(new BorderLayout());
        setBackground(Color.decode("#ECF0F1"));

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Color.decode("#2C3E50"));
        sidebar.setPreferredSize(new Dimension(220, 600));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        JLabel title = new JLabel("Mon Application", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebar.add(title);
        sidebar.add(Box.createVerticalStrut(30));

        JButton homeButton = new JButton("Accueil");
        JButton productsButton = new JButton("Produits");
        JButton ordersButton = new JButton("Commandes");
        JButton usersButton = new JButton("Utilisateurs");
        JButton logoutButton = new JButton("Déconnexion");

        JButton[] buttons = { homeButton, productsButton, ordersButton, usersButton, logoutButton };
        for (JButton btn : buttons) {
            btn.setMaximumSize(new Dimension(160, 40));
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            btn.setBackground(Color.decode("#34495E"));
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("Arial", Font.PLAIN, 14));
        }
        logoutButton.setBackground(Color.decode("#E74C3C"));

        sidebar.add(homeButton);
        sidebar.add(Box.createVerticalStrut(15));
        sidebar.add(productsButton);
        sidebar.add(Box.createVerticalStrut(15));
        sidebar.add(ordersButton);
        sidebar.add(Box.createVerticalStrut(15));
        sidebar.add(usersButton);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(logoutButton);

        add(sidebar, BorderLayout.WEST);

        // Zone centrale
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        center.setBackground(Color.decode("#ECF0F1"));

        JLabel dashboardTitle = new JLabel("Tableau de bord");
        dashboardTitle.setFont(new Font("Arial", Font.BOLD, 24));
        dashboardTitle.setForeground(Color.decode("#2C3E50"));
        center.add(dashboardTitle);

        JLabel messageLabel = new JLabel("Bienvenue sur le dashboard ! Niveau d'accès : " + MainFrame.accessLevel);
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        messageLabel.setForeground(Color.decode("#34495E"));
        center.add(messageLabel);

        add(center, BorderLayout.CENTER);

        // Actions
        homeButton.addActionListener(e -> messageLabel.setText("Accueil sélectionné"));
        productsButton.addActionListener(e -> frame.showStock());
        logoutButton.addActionListener(e -> frame.showLogin());
    }
}
