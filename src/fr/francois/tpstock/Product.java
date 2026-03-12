package fr.francois.tpstock;

//classe produit avec les champs propres à ce dernier
public class Product {
    private String code;
    private String description;
    private int stock;
    private int minStock;
    private int maxStock;
    private String createdDate;
    private String updatedDate;

    public Product(String code, String description, int stock, int minStock, int maxStock, String createdDate, String updatedDate) {
        this.code = code;
        this.description = description;
        this.stock = stock;
        this.minStock = minStock;
        this.maxStock = maxStock;
        this.createdDate = createdDate;
        this.updatedDate = updatedDate;
    }

    // Getters / Setters
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getStock() { return stock; }
    public void setStock(int stock) {
        if(stock < 0){
            stock = 0;
        }
        this.stock = stock;
    }

    public int getMinStock() { return minStock; }
    public void setMinStock(int minStock) {
        if(minStock < 0){
            minStock = 0;
        }
        this.minStock = minStock; }

    public int getMaxStock() { return maxStock; }
    public void setMaxStock(int maxStock) {
        if(maxStock < 0){
            maxStock = 0;
        }
        this.maxStock = maxStock; }

    public String getCreatedDate() { return createdDate; }
    public void setCreatedDate(String createdDate) { this.createdDate = createdDate; }

    public String getUpdatedDate() { return updatedDate; }
    public void setUpdatedDate(String updatedDate) { this.updatedDate = updatedDate; }

    @Override
    public String toString() {
        return "Product [Code=" + code +
                ", Description='" + description + '\'' +
                ", Stock=" + stock +
                ", MinStock=" + minStock +
                ", MaxStock=" + maxStock +
                ", Créé=" + createdDate +
                ", Modifié=" + updatedDate +
                ']';
    }


}
