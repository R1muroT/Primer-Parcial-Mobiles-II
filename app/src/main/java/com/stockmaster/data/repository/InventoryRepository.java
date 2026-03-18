package com.stockmaster.data.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;
import com.stockmaster.data.local.AppDatabase;
import com.stockmaster.data.local.InventoryDao;
import com.stockmaster.data.local.MovementDao;
import com.stockmaster.data.model.InventoryItem;
import com.stockmaster.data.model.Movement;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class InventoryRepository {
    private final InventoryDao inventoryDao;
    private final MovementDao movementDao;
    private final ExecutorService executorService;
    private static volatile InventoryRepository instance;
    private final UserRepository userRepository;

    private InventoryRepository(Context context) {
        AppDatabase db = AppDatabase.getDatabase(context);
        inventoryDao = db.inventoryDao();
        movementDao = db.movementDao();
        executorService = Executors.newFixedThreadPool(4);
        userRepository = UserRepository.getInstance(context);
    }

    public static InventoryRepository getInstance(Context context) {
        if (instance == null) {
            synchronized (InventoryRepository.class) {
                if (instance == null) {
                    instance = new InventoryRepository(context);
                }
            }
        }
        return instance;
    }

    private String getUserId() {
        return userRepository.getCurrentUserId();
    }

    public LiveData<List<InventoryItem>> getAllItems() {
        return inventoryDao.getAllItems(getUserId());
    }

    public LiveData<InventoryItem> getItemById(String id) {
        return inventoryDao.getItemById(id, getUserId());
    }

    public void insert(InventoryItem item) {
        String userId = getUserId();
        item.setUserId(userId);
        executorService.execute(() -> {
            inventoryDao.insert(item);
            movementDao.insert(new Movement(userId, item.getId(), item.getName(), item.getQuantity(), "IN"));
        });
    }

    public void update(InventoryItem item) {
        String userId = getUserId();
        item.setUserId(userId);
        executorService.execute(() -> {
            // Obtener el item actual para calcular la diferencia
            // En un caso real, esto se haría observando o consultando antes de actualizar
            // Por simplicidad, registramos el ajuste
            inventoryDao.update(item);
            movementDao.insert(new Movement(userId, item.getId(), item.getName(), item.getQuantity(), "ADJUSTMENT"));
        });
    }

    public void delete(InventoryItem item) {
        String userId = getUserId();
        executorService.execute(() -> {
            movementDao.insert(new Movement(userId, item.getId(), item.getName(), -item.getQuantity(), "OUT"));
            inventoryDao.delete(item);
        });
    }

    public LiveData<List<Movement>> getMovements() {
        return movementDao.getMovementsByUser(getUserId());
    }
}
