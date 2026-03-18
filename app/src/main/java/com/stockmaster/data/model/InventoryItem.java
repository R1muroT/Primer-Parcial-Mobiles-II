package com.stockmaster.data.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import com.stockmaster.R;

@Entity(tableName = "inventory_items")
public class InventoryItem {
    @PrimaryKey
    @NonNull
    private String id;
    private String userId; // Vincular con el usuario
    private String name;
    private String sku;
    private String category;
    private int quantity;
    private int minStock;
    private double price;
    private double cost;
    private String supplier;
    private String location;
    private String description;
    private String lastUpdated;
    private String imageUrl;

    public InventoryItem() {
        // Required for Room and Firebase
    }

    @Ignore
    public InventoryItem(@NonNull String id, String userId, String name, String sku, String category, int quantity, 
                         int minStock, double price, double cost, String supplier, 
                         String location, String description, String lastUpdated, String imageUrl) {
        this.id = id;
        this.userId = userId;
        this.name = name;
        this.sku = sku;
        this.category = category;
        this.quantity = quantity;
        this.minStock = minStock;
        this.price = price;
        this.cost = cost;
        this.supplier = supplier;
        this.location = location;
        this.description = description;
        this.lastUpdated = lastUpdated;
        this.imageUrl = imageUrl;
    }

    @NonNull
    public String getId() { return id; }
    public void setId(@NonNull String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public int getMinStock() { return minStock; }
    public void setMinStock(int minStock) { this.minStock = minStock; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public double getCost() { return cost; }
    public void setCost(double cost) { this.cost = cost; }

    public String getSupplier() { return supplier; }
    public void setSupplier(String supplier) { this.supplier = supplier; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(String lastUpdated) { this.lastUpdated = lastUpdated; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public enum StockStatus {
        IN_STOCK("En stock", R.color.green_600, R.color.green_100),
        LOW_STOCK("Stock bajo", R.color.amber_600, R.color.amber_100),
        OUT_OF_STOCK("Agotado", R.color.red_600, R.color.red_100);

        public final String label;
        public final int colorRes;
        public final int bgColorRes;

        StockStatus(String label, int colorRes, int bgColorRes) {
            this.label = label;
            this.colorRes = colorRes;
            this.bgColorRes = bgColorRes;
        }
    }

    public StockStatus getStatus() {
        if (quantity == 0) return StockStatus.OUT_OF_STOCK;
        if (quantity <= minStock) return StockStatus.LOW_STOCK;
        return StockStatus.IN_STOCK;
    }

    public double getMargin() {
        return price <= 0 ? 0 : ((price - cost) / price) * 100;
    }

    public double getTotalValue() {
        return price * quantity;
    }
}
