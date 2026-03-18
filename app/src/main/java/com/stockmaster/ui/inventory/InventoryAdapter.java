package com.stockmaster.ui.inventory;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.stockmaster.R;
import com.stockmaster.data.model.InventoryItem;
import com.stockmaster.databinding.ItemInventoryBinding;
import java.text.NumberFormat;
import java.util.Locale;

public class InventoryAdapter extends ListAdapter<InventoryItem, InventoryAdapter.ViewHolder> {

    private static final Locale COLOMBIA_LOCALE = new Locale("es", "CO");
    private static final NumberFormat COLOMBIA_FORMAT = NumberFormat.getInstance(COLOMBIA_LOCALE);

    public interface OnItemClickListener {
        void onItemClick(InventoryItem item);
    }

    private final OnItemClickListener listener;

    public InventoryAdapter(OnItemClickListener listener) {
        super(new DiffUtil.ItemCallback<InventoryItem>() {
            @Override
            public boolean areItemsTheSame(@NonNull InventoryItem oldItem, @NonNull InventoryItem newItem) {
                return oldItem.getId().equals(newItem.getId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull InventoryItem oldItem, @NonNull InventoryItem newItem) {
                return oldItem.getQuantity() == newItem.getQuantity() && 
                       oldItem.getName().equals(newItem.getName()) &&
                       oldItem.getSku().equals(newItem.getSku()) &&
                       oldItem.getPrice() == newItem.getPrice() &&
                       oldItem.getCategory().equals(newItem.getCategory()) &&
                       (oldItem.getImageUrl() != null ? oldItem.getImageUrl().equals(newItem.getImageUrl()) : newItem.getImageUrl() == null);
            }
        });
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemInventoryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false), listener);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemInventoryBinding binding;
        private final OnItemClickListener listener;

        ViewHolder(ItemInventoryBinding binding, OnItemClickListener listener) {
            super(binding.getRoot());
            this.binding = binding;
            this.listener = listener;
        }

        void bind(InventoryItem item) {
            binding.itemName.setText(item.getName());
            binding.itemSkuCategory.setText(String.format("%s · %s", item.getSku(), item.getCategory()));
            binding.itemQuantity.setText(String.format(COLOMBIA_LOCALE, "%s uds.", COLOMBIA_FORMAT.format(item.getQuantity())));
            binding.itemPrice.setText(String.format(COLOMBIA_LOCALE, "$%s", COLOMBIA_FORMAT.format(item.getPrice())));
            
            InventoryItem.StockStatus status = item.getStatus();
            binding.itemStatusBadge.setText(status.label);
            binding.itemStatusBadge.setTextColor(ContextCompat.getColor(itemView.getContext(), status.colorRes));
            binding.itemStatusBadge.getBackground().setTint(ContextCompat.getColor(itemView.getContext(), status.bgColorRes));

            // Logic for image or default icon
            if (item.getImageUrl() != null && !item.getImageUrl().isEmpty()) {
                // Clear any previous tint and padding
                ImageViewCompat.setImageTintList(binding.itemIcon, null);
                binding.itemIcon.setPadding(0, 0, 0, 0);
                binding.itemIcon.setScaleType(ImageView.ScaleType.CENTER_CROP);
                
                // Load actual image with Glide
                Glide.with(itemView.getContext())
                        .load(item.getImageUrl())
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .error(android.R.drawable.ic_dialog_alert)
                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                        .centerCrop()
                        .into(binding.itemIcon);
                
                binding.iconContainer.setCardBackgroundColor(ContextCompat.getColor(itemView.getContext(), android.R.color.white));
            } else {
                // Default icon logic
                int padding = (int) (12 * itemView.getContext().getResources().getDisplayMetrics().density);
                binding.itemIcon.setPadding(padding, padding, padding, padding);
                binding.itemIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);
                binding.itemIcon.setImageResource(android.R.drawable.ic_dialog_info);
                
                int iconBgColor;
                int iconColor;
                if (status == InventoryItem.StockStatus.OUT_OF_STOCK) {
                    iconBgColor = ContextCompat.getColor(itemView.getContext(), R.color.red_100);
                    iconColor = ContextCompat.getColor(itemView.getContext(), R.color.red_600);
                } else if (status == InventoryItem.StockStatus.LOW_STOCK) {
                    iconBgColor = ContextCompat.getColor(itemView.getContext(), R.color.amber_100);
                    iconColor = ContextCompat.getColor(itemView.getContext(), R.color.amber_600);
                } else {
                    iconBgColor = ContextCompat.getColor(itemView.getContext(), R.color.green_100);
                    iconColor = ContextCompat.getColor(itemView.getContext(), R.color.green_600);
                }
                
                binding.iconContainer.setCardBackgroundColor(iconBgColor);
                ImageViewCompat.setImageTintList(binding.itemIcon, ColorStateList.valueOf(iconColor));
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(item);
                }
            });
        }
    }
}
