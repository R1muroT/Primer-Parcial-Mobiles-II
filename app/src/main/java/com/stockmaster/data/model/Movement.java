package com.stockmaster.data.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "movements")
public class Movement {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String userId;
    private String itemId;
    private String itemName;
    private int quantityChange;
    private long timestamp;
    private String type; // "IN", "OUT", "ADJUSTMENT"

    public Movement() {}

    public Movement(String userId, String itemId, String itemName, int quantityChange, String type) {
        this.userId = userId;
        this.itemId = itemId;
        this.itemName = itemName;
        this.quantityChange = quantityChange;
        this.type = type;
        this.timestamp = System.currentTimeMillis();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getItemId() { return itemId; }
    public void setItemId(String itemId) { this.itemId = itemId; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public int getQuantityChange() { return quantityChange; }
    public void setQuantityChange(int quantityChange) { this.quantityChange = quantityChange; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}
