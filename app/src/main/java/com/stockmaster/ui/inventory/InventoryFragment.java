package com.stockmaster.ui.inventory;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.android.material.chip.Chip;
import com.stockmaster.R;
import com.stockmaster.databinding.FragmentInventoryBinding;

public class InventoryFragment extends Fragment {
    private FragmentInventoryBinding binding;
    private InventoryViewModel viewModel;
    private InventoryAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentInventoryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(InventoryViewModel.class);
        
        setupRecyclerView();
        setupSearch();
        setupFilters();
        setupFab();

        viewModel.filteredItems.observe(getViewLifecycleOwner(), items -> {
            adapter.submitList(items);
        });

        viewModel.getProductCountText().observe(getViewLifecycleOwner(), text -> {
            binding.productCountTv.setText(text);
        });
    }

    private void setupRecyclerView() {
        adapter = new InventoryAdapter(item -> {
            Bundle bundle = new Bundle();
            bundle.putString("itemId", item.getId());
            Navigation.findNavController(requireView()).navigate(R.id.action_inventory_to_itemDetail, bundle);
        });
        
        // Responsive Layout: Use GridLayoutManager for tablets/wide screens
        int spanCount = getResources().getConfiguration().screenWidthDp >= 600 ? 2 : 1;
        if (spanCount > 1) {
            binding.inventoryRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), spanCount));
        } else {
            binding.inventoryRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        }

        binding.inventoryRecyclerView.setAdapter(adapter);
    }

    private void setupSearch() {
        binding.searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setSearchQuery(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupFilters() {
        binding.statusChipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            Chip chip = group.findViewById(checkedIds.get(0));
            updateChipStyles(group, checkedIds.get(0));
            viewModel.setStatusFilter(chip.getText().toString());
        });

        binding.categoryChipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            Chip chip = group.findViewById(checkedIds.get(0));
            updateChipStyles(group, checkedIds.get(0));
            viewModel.setCategoryFilter(chip.getText().toString());
        });
    }

    private void updateChipStyles(ViewGroup group, int checkedId) {
        for (int i = 0; i < group.getChildCount(); i++) {
            Chip chip = (Chip) group.getChildAt(i);
            if (chip.getId() == checkedId) {
                chip.setChipBackgroundColorResource(R.color.purple_primary);
                chip.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
            } else {
                chip.setChipBackgroundColorResource(R.color.gray_100);
                chip.setTextColor(ContextCompat.getColor(requireContext(), R.color.gray_600));
            }
        }
    }

    private void setupFab() {
        binding.addItemFab.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.action_inventory_to_itemForm);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
