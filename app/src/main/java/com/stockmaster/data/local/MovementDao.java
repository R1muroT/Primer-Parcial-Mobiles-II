package com.stockmaster.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.stockmaster.data.model.Movement;
import java.util.List;

@Dao
public interface MovementDao {
    @Insert
    void insert(Movement movement);

    @Query("SELECT * FROM movements WHERE userId = :userId ORDER BY timestamp DESC")
    LiveData<List<Movement>> getMovementsByUser(String userId);

    @Query("SELECT * FROM movements WHERE userId = :userId ORDER BY timestamp ASC")
    List<Movement> getMovementsListByUser(String userId);

    @Query("DELETE FROM movements WHERE userId = :userId")
    void deleteAll(String userId);
}
