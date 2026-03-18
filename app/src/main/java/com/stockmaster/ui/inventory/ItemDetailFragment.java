package com.stockmaster.ui.inventory;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import com.stockmaster.R;
import com.stockmaster.data.model.InventoryItem;
import com.stockmaster.data.repository.InventoryRepository;
import com.stockmaster.databinding.FragmentItemDetailBinding;
import java.util.Locale;

public class ItemDetailFragment extends Fragment {
    private FragmentItemDetailBinding binding;
    private InventoryRepository repository;
    private String itemId;
    private InventoryItem currentItem;
    private static final Locale COLOMBIA_LOCALE = new Locale("es", "CO");

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentItemDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = InventoryRepository.getInstance(requireContext());

        if (getArguments() != null) {
            itemId = getArguments().getString("itemId");
            loadItemDetails();
        }

        binding.btnBack.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());
        
        View.OnClickListener editListener = v -> {
            Bundle bundle = new Bundle();
            bundle.putString("itemId", itemId);
            Navigation.findNavController(v).navigate(R.id.action_itemDetail_to_itemForm, bundle);
        };
        binding.btnEditTop.setOnClickListener(editListener);
        binding.btnEditBottom.setOnClickListener(editListener);

        View.OnClickListener deleteListener = v -> showDeleteConfirmation();
        binding.btnDeleteTop.setOnClickListener(deleteListener);
        binding.btnDeleteBottom.setOnClickListener(deleteListener);
    }

    private void loadItemDetails() {
        repository.getItemById(itemId).observe(getViewLifecycleOwner(), item -> {
            currentItem = item;
            if (currentItem != null) {
                binding.tvItemName.setText(currentItem.getName());
                binding.tvItemSku.setText(currentItem.getSku());
                binding.tvCategoryBadge.setText(currentItem.getCategory());
                binding.tvDescription.setText(currentItem.getDescription());
                binding.tvQuantity.setText(String.valueOf(currentItem.getQuantity()));
                binding.tvMinStock.setText("Mínimo: " + currentItem.getMinStock());
                
                binding.tvSellPrice.setText(String.format(COLOMBIA_LOCALE, "$%,.0f", currentItem.getPrice()));
                binding.tvCostPrice.setText(String.format(COLOMBIA_LOCALE, "$%,.0f", currentItem.getCost()));
                
                double margin = currentItem.getMargin();
                binding.tvMargin.setText(String.format(Locale.getDefault(), "%.1f%%", margin));
                binding.tvTotalValue.setText(String.format(COLOMBIA_LOCALE, "$%,.0f", currentItem.getTotalValue()));
                
                binding.tvSupplierDetail.setText(currentItem.getSupplier());
                binding.tvLocationDetail.setText(currentItem.getLocation());
                binding.tvSkuDetail.setText(currentItem.getSku());
                binding.tvLastUpdatedDetail.setText(currentItem.getLastUpdated());

                InventoryItem.StockStatus status = currentItem.getStatus();
                binding.tvStatus.setText(status.label);
                
                // Progress logic (simplified)
                int progress = currentItem.getMinStock() > 0 ? (currentItem.getQuantity() * 100) / (currentItem.getMinStock() * 2) : 100;
                if (progress > 100) progress = 100;
                binding.stockProgress.setProgress(progress);
                binding.tvStockPercent.setText(progress + "%");
            }
        });
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Eliminar producto")
                .setMessage("¿Estás seguro de que deseas eliminar este producto del inventario?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    if (currentItem != null) {
                        repository.delete(currentItem);
                        Toast.makeText(getContext(), "Producto eliminado", Toast.LENGTH_SHORT).show();
                        Navigation.findNavController(requireView()).navigateUp();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
