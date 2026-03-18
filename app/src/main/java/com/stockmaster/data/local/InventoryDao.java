package com.stockmaster.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.stockmaster.data.model.InventoryItem;

import java.util.List;

@Dao
public interface InventoryDao {
    @Query("SELECT * FROM inventory_items WHERE userId = :userId ORDER BY name ASC")
    LiveData<List<InventoryItem>> getAllItems(String userId);

    @Query("SELECT * FROM inventory_items WHERE id = :id AND userId = :userId")
    LiveData<InventoryItem> getItemById(String id, String userId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(InventoryItem item);

    @Update
    void update(InventoryItem item);

    @Delete
    void delete(InventoryItem item);

    @Query("DELETE FROM inventory_items WHERE userId = :userId")
    void deleteAll(String userId);
}
