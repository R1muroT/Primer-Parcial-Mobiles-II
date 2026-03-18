package com.stockmaster.ui.inventory;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.LiveData;
import com.stockmaster.data.model.InventoryItem;
import com.stockmaster.data.repository.InventoryRepository;
import java.util.ArrayList;
import java.util.List;

public class InventoryViewModel extends AndroidViewModel {
    private final InventoryRepository repository;
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final MutableLiveData<String> categoryFilter = new MutableLiveData<>("Todos");
    private final MutableLiveData<String> statusFilter = new MutableLiveData<>("Todos");
    
    public final MediatorLiveData<List<InventoryItem>> filteredItems = new MediatorLiveData<>();
    private final MutableLiveData<String> productCountText = new MutableLiveData<>("0 de 0 productos");

    public InventoryViewModel(@NonNull Application application) {
        super(application);
        repository = InventoryRepository.getInstance(application);

        LiveData<List<InventoryItem>> repositoryItems = repository.getAllItems();
        filteredItems.addSource(repositoryItems, items -> applyFilters(items));
        filteredItems.addSource(searchQuery, query -> applyFilters(repositoryItems.getValue()));
        filteredItems.addSource(categoryFilter, cat -> applyFilters(repositoryItems.getValue()));
        filteredItems.addSource(statusFilter, status -> applyFilters(repositoryItems.getValue()));
    }

    public void insert(InventoryItem item) {
        repository.insert(item);
    }

    public void update(InventoryItem item) {
        repository.update(item);
    }

    public void delete(InventoryItem item) {
        repository.delete(item);
    }

    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
    }

    public void setCategoryFilter(String category) {
        categoryFilter.setValue(category);
    }

    public void setStatusFilter(String status) {
        statusFilter.setValue(status);
    }

    public LiveData<String> getProductCountText() {
        return productCountText;
    }

    private void applyFilters(List<InventoryItem> source) {
        String query = searchQuery.getValue().toLowerCase();
        String cat = categoryFilter.getValue();
        String status = statusFilter.getValue();
        
        List<InventoryItem> result = new ArrayList<>();
        int totalCount = 0;
        if (source != null) {
            totalCount = source.size();
            for (InventoryItem item : source) {
                if (item.getName() == null) continue;
                
                boolean matchesSearch = query.isEmpty() || 
                                       item.getName().toLowerCase().contains(query) || 
                                       (item.getSku() != null && item.getSku().toLowerCase().contains(query));
                
                boolean matchesCat = cat.equals("Todos") || (item.getCategory() != null && item.getCategory().equals(cat));
                
                boolean matchesStatus = status.equals("Todos") || (item.getStatus().label.equals(status));
                
                if (matchesSearch && matchesCat && matchesStatus) {
                    result.add(item);
                }
            }
        }
        filteredItems.setValue(result);
        productCountText.setValue(result.size() + " de " + totalCount + " productos");
    }
}
