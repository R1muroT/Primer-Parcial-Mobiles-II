package com.stockmaster.ui.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavOptions;
import androidx.navigation.Navigation;
import com.stockmaster.R;
import com.stockmaster.data.repository.UserRepository;
import com.stockmaster.data.repository.InventoryRepository;
import com.stockmaster.databinding.FragmentProfileBinding;
import java.util.Locale;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private UserRepository userRepository;
    private InventoryRepository inventoryRepository;
    private static final Locale COLOMBIA_LOCALE = new Locale("es", "CO");

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        userRepository = UserRepository.getInstance(requireContext());
        inventoryRepository = InventoryRepository.getInstance(requireContext());

        // Observar cambios en los datos del usuario para actualizar la UI en tiempo real
        userRepository.getName().observe(getViewLifecycleOwner(), name -> {
            binding.userName.setText(name);
            binding.userInitials.setText(userRepository.getInitials());
        });

        userRepository.getEmail().observe(getViewLifecycleOwner(), email -> {
            binding.userEmail.setText(email);
        });

        inventoryRepository.getAllItems().observe(getViewLifecycleOwner(), items -> {
            if (items != null) {
                int totalProducts = items.size();
                int inStock = 0;
                double totalValue = 0;
                for (com.stockmaster.data.model.InventoryItem item : items) {
                    totalValue += item.getTotalValue();
                    if (item.getQuantity() > item.getMinStock()) {
                        inStock++;
                    }
                }
                binding.tvStatProducts.setText(String.valueOf(totalProducts));
                binding.tvStatInStock.setText(String.valueOf(inStock));
                binding.tvStatValue.setText(String.format(COLOMBIA_LOCALE, "$%,.0fk", totalValue / 1000));
            }
        });

        // Configuración de navegación para las opciones
        binding.rowEditProfile.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.action_profile_to_editProfile);
        });

        binding.rowSecurity.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.action_profile_to_security);
        });

        // Opciones en desarrollo
        View.OnClickListener inDevelopmentListener = v -> 
            Toast.makeText(getContext(), "Función próximamente disponible (En desarrollo)", Toast.LENGTH_SHORT).show();

        binding.rowNotifications.setOnClickListener(inDevelopmentListener);
        binding.rowHelp.setOnClickListener(inDevelopmentListener);
        binding.rowRate.setOnClickListener(inDevelopmentListener);

        binding.btnLogout.setOnClickListener(v -> {
            userRepository.logout();
            NavOptions navOptions = new NavOptions.Builder()
                    .setPopUpTo(R.id.nav_graph, true)
                    .build();
            Navigation.findNavController(v).navigate(R.id.loginFragment, null, navOptions);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
