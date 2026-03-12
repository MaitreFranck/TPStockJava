package fr.francois.tpstock;

import javax.swing.*;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Properties;

public class MainFrame extends JFrame {

    // Niveau d'accès (sera initialisé ailleurs, mais on le garde ici)
    public static String accessLevel = "admin"; // Valeur par défaut ou celle définie après login

    // Variables qui seront chargées depuis le fichier externe
    public static String DB_URL;
    public static String DB_USER;
    public static String DB_PASSWORD;

    // Bloc statique : s'exécute une seule fois au chargement de la classe
    static {
        Properties props = new Properties();
        final String CONFIG_FILE = "db_config.properties";

        System.out.println("Tentative de chargement de la configuration DB...");

        try (FileInputStream input = new FileInputStream(CONFIG_FILE)) {
            // Lecture du fichier externe
            props.load(input);

            // Affectation des valeurs
            DB_URL = props.getProperty("db.url");
            DB_USER = props.getProperty("db.username");
            DB_PASSWORD = props.getProperty("db.password");

            if (DB_URL == null || DB_USER == null || DB_PASSWORD == null) {
                throw new IOException("Le fichier de configuration est incomplet. Assurez-vous d'avoir les clés db.url, db.username et db.password.");
            }

            System.out.println("Configuration DB chargée avec succès.");

        } catch (FileNotFoundException ex) {
            // Le fichier n'est pas trouvé là où le JAR est lancé
            System.err.println("ERREUR CRITIQUE: Fichier de configuration '" + CONFIG_FILE + "' non trouvé.");
            System.err.println("Veuillez placer ce fichier à côté du JAR exécutable.");
            JOptionPane.showMessageDialog(null,
                    "Erreur de démarrage: " + CONFIG_FILE + " introuvable.",
                    "Erreur Fatale", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        } catch (IOException ex) {
            // Problème de lecture (format, permissions)
            System.err.println("ERREUR lors de la lecture du fichier de configuration : " + ex.getMessage());
            JOptionPane.showMessageDialog(null,
                    "Erreur de lecture du fichier de configuration.",
                    "Erreur Fatale", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
            System.exit(1);
        }
    }

    public MainFrame() {
        setTitle("Mon Application");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);

        showLogin();
    }

    public void showLogin() {
        setContentPane(new LoginPanel(this));
        revalidate();
        repaint();
    }

    public void showDashboard() {
        setContentPane(new DashboardPanel(this));
        revalidate();
        repaint();
    }

    public void showStock() {
        setContentPane(new StockPanel(this));
        revalidate();
        repaint();
    }

    public static void main(String[] args) {
        // Le bloc static{} s'est exécuté juste avant
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}