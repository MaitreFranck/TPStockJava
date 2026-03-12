package fr.francois.tpstock;

import javax.swing.table.AbstractTableModel;
import java.util.List;

//Tableau des produits
public class ProductTableModel extends AbstractTableModel {
    private final String[] columns = {"Code", "Description", "Stock", "Min", "Max", "Créé", "Modifié"};
    private List<Product> products;

    public ProductTableModel(List<Product> products) {
        this.products = products;
    }

    @Override
    public int getRowCount() {
        return products.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int col) {
        return columns[col];
    }

    @Override
    public Object getValueAt(int row, int col) {
        Product p = products.get(row);
        return switch (col) {
            case 0 -> p.getCode();
            case 1 -> p.getDescription();
            case 2 -> p.getStock();
            case 3 -> p.getMinStock();
            case 4 -> p.getMaxStock();
            case 5 -> p.getCreatedDate();
            case 6 -> p.getUpdatedDate();
            default -> "";
        };
    }

    public Product getProductAt(int row) {
        return products.get(row);
    }

    public void refresh() {
        fireTableDataChanged();
    }
}
