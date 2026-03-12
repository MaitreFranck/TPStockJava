package fr.francois.tpstock;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class StockPanel extends JPanel {
    private JTable table;
    private ProductTableModel model;
    private JTextField filterField;
    private List<Product> products;

    private final ProductDAO productDAO = new ProductDAO();
    private Connection connection;

    public StockPanel(MainFrame frame) {
        setLayout(new BorderLayout());
        setBackground(Color.decode("#ECF0F1"));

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
            btn.setFocusPainted(false);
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

        JPanel center = new JPanel(new BorderLayout());
        center.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        center.setBackground(Color.decode("#ECF0F1"));

        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setBackground(Color.decode("#ECF0F1"));

        JLabel dashboardTitle = new JLabel("Tableau de bord");
        dashboardTitle.setFont(new Font("Arial", Font.BOLD, 24));
        dashboardTitle.setForeground(Color.decode("#2C3E50"));
        topHeader.add(dashboardTitle, BorderLayout.WEST);

        if ("admin".equals(MainFrame.accessLevel)) {
            JButton addProductButton = new JButton("Ajouter un produit");
            addProductButton.setBackground(Color.decode("#34495E"));
            addProductButton.setForeground(Color.WHITE);
            addProductButton.setFont(new Font("Arial", Font.BOLD, 14));
            addProductButton.setFocusPainted(false);

            addProductButton.addActionListener(e -> {
                JTextField codeField = new JTextField();
                JTextField descField = new JTextField();
                JTextField stockField = new JTextField();
                JTextField minField = new JTextField("0");
                JTextField maxField = new JTextField();

                JPanel panel = new JPanel(new GridLayout(6, 2, 8, 8));
                panel.add(new JLabel("Description:"));
                panel.add(descField);
                panel.add(new JLabel("Stock:"));
                panel.add(stockField);
                panel.add(new JLabel("Stock min:"));
                panel.add(minField);
                panel.add(new JLabel("Stock max:"));
                panel.add(maxField);

                int result = JOptionPane.showConfirmDialog(this, panel,
                        "Ajouter un produit", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

                if (result == JOptionPane.OK_OPTION) {
                    try {
                        Product last = products.isEmpty() ? null : products.get(products.size() - 1);
                        String code;

                        if (last == null) {
                            code = "P001";
                        } else {
                            int amount = Integer.parseInt(last.getCode().replace("P", "")) + 1;
                            code = String.format("P%03d", amount);
                        }

                        String desc = descField.getText().trim();
                        int stock = Integer.parseInt(stockField.getText());
                        int min = Integer.parseInt(minField.getText());
                        int max = Integer.parseInt(maxField.getText());

                        if(stock < 0 || min < 0 || max < 0){
                            JOptionPane.showMessageDialog(this,
                                    "Les valeurs de stock, min et max doivent être positives.",
                                    "Erreur", JOptionPane.ERROR_MESSAGE);
                            return;
                        }

                        Product newProd = new Product(code, desc, stock, min, max,
                                LocalDate.now().toString(), LocalDate.now().toString());

                        productDAO.insertProduct(connection, newProd);

                        products.add(newProd);
                        model = new ProductTableModel(products);
                        table.setModel(model);

                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(this,
                                "Stock, min et max doivent être des entiers.",
                                "Erreur", JOptionPane.ERROR_MESSAGE);
                    } catch (SQLException ex) {
                        JOptionPane.showMessageDialog(this,
                                "Erreur SQL lors de l'insertion : " + ex.getMessage(),
                                "Erreur", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });

            topHeader.add(addProductButton, BorderLayout.EAST);
        }

        center.add(topHeader, BorderLayout.NORTH);

        try {
            connection = DriverManager.getConnection(MainFrame.DB_URL, MainFrame.DB_USER, MainFrame.DB_PASSWORD);
            products = productDAO.getAllProducts(connection);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'initialisation de la connexion ou du chargement initial.", e);
        }

        model = new ProductTableModel(products);
        table = new JTable(model);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        table.setDefaultRenderer(Object.class, new StockRowRenderer());

        JScrollPane scrollPane = new JScrollPane(table);

        JPanel filterPanel = new JPanel(new BorderLayout());
        filterPanel.setBackground(Color.decode("#ECF0F1"));
        filterPanel.add(new JLabel("Filtrer : "), BorderLayout.WEST);
        filterField = new JTextField();
        filterPanel.add(filterField, BorderLayout.CENTER);

        JPanel topPanel = new JPanel(new BorderLayout(0, 10));
        topPanel.setBackground(Color.decode("#ECF0F1"));
        topPanel.add(filterPanel, BorderLayout.NORTH);
        topPanel.add(scrollPane, BorderLayout.CENTER);

        center.add(topPanel, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        homeButton.addActionListener(e -> frame.showDashboard());
        productsButton.addActionListener(e -> {});
        ordersButton.addActionListener(e -> JOptionPane.showMessageDialog(this, "Commandes sélectionnées"));
        usersButton.addActionListener(e -> JOptionPane.showMessageDialog(this, "Utilisateurs sélectionnés"));
        logoutButton.addActionListener(e -> {
            if (connection != null) {
                try {
                    connection.close();
                } catch (SQLException ex) {
                    System.err.println("Erreur lors de la fermeture de la connexion : " + ex.getMessage());
                }
            }
            frame.showLogin();
        });

        filterField.getDocument().addDocumentListener(new DocumentListener() {
            private void filter() {
                String text = filterField.getText().trim().toLowerCase();
                List<Product> filtered = products.stream()
                        .filter(p -> p.getCode().toLowerCase().contains(text)
                                || p.getDescription().toLowerCase().contains(text))
                        .collect(Collectors.toList());
                model = new ProductTableModel(filtered);
                table.setModel(model);
                table.repaint();
            }
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
        });

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.getSelectedRow();
                    if (row != -1) {
                        Product product = model.getProductAt(row);
                        editProduct(product);
                        model.refresh();
                        table.repaint();
                    }
                }
            }
        });
    }

    private void editProduct(Product product) {
        JTextField descField = new JTextField(product.getDescription());
        JTextField stockField = new JTextField(String.valueOf(product.getStock()));
        JTextField minField = new JTextField(String.valueOf(product.getMinStock()));
        JTextField maxField = new JTextField(String.valueOf(product.getMaxStock()));

        JPanel panel = new JPanel(new GridLayout(5, 2, 8, 8));
        panel.add(new JLabel("Description:"));
        panel.add(descField);
        panel.add(new JLabel("Stock:"));
        panel.add(stockField);
        panel.add(new JLabel("Stock min:"));
        panel.add(minField);
        panel.add(new JLabel("Stock max:"));
        panel.add(maxField);
        panel.add(new JLabel(""));
        panel.add(new JLabel(""));

        int result = JOptionPane.showConfirmDialog(this, panel,
                "Modifier produit " + product.getCode(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                int newStock = Integer.parseInt(stockField.getText());
                int newMin = Integer.parseInt(minField.getText());
                int newMax = Integer.parseInt(maxField.getText());
                int oldStock = product.getStock();

                // Validation 1: Valeurs non négatives
                if (newStock < 0 || newMin < 0 || newMax < 0) {
                    JOptionPane.showMessageDialog(this,
                            "Les valeurs de stock, min et max doivent être positives.",
                            "Erreur", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Validation 2: Contrainte Stock Maximum
                // Si l'utilisateur tente d'incrémenter le stock au-delà du maximum
                if (newStock > oldStock && newStock > product.getMaxStock()) {
                    JOptionPane.showMessageDialog(this,
                            "Le stock ne peut pas dépasser le stock maximum (" + newStock + ").",
                            "Attention", JOptionPane.WARNING_MESSAGE);
                }

                // Mise à jour de l'objet
                product.setDescription(descField.getText());
                product.setStock(newStock);
                product.setMinStock(newMin);
                product.setMaxStock(newMax);
                product.setUpdatedDate(LocalDate.now().toString());

                productDAO.updateProduct(connection, product);

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Les champs stock/min/max doivent être des entiers valides.",
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                        "Erreur SQL lors de la mise à jour : " + ex.getMessage(),
                        "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}