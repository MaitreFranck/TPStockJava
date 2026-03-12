package fr.francois.tpstock;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;

public class StockRowRenderer extends DefaultTableCellRenderer {

    private static final int WARNING_THRESHOLD = 10;

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {

        Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        ProductTableModel model = (ProductTableModel) table.getModel();
        Product product = model.getProductAt(row);

        int currentStock = product.getStock();
        int minStock = product.getMinStock();

        Color backgroundColor;
        Color foregroundColor;

        // Détermination de la couleur de la ligne (Rouge/Orange/Normal)
        if (currentStock < minStock) {
            backgroundColor = Color.RED;
            foregroundColor = Color.WHITE;
        }
        else if (currentStock <= minStock + WARNING_THRESHOLD) {
            backgroundColor = Color.ORANGE;
            foregroundColor = Color.BLACK;
        }
        else {
            backgroundColor = isSelected ? table.getSelectionBackground() : table.getBackground();
            foregroundColor = isSelected ? table.getSelectionForeground() : table.getForeground();
        }

        component.setBackground(backgroundColor);
        component.setForeground(foregroundColor);

        // Aligner les colonnes numériques au centre pour la clarté
        if (column >= 2 && column <= 4) { // Colonnes Stock, Min, Max (index 2, 3, 4)
            setHorizontalAlignment(SwingConstants.CENTER);
        } else {
            setHorizontalAlignment(SwingConstants.LEFT);
        }

        return component;
    }
}