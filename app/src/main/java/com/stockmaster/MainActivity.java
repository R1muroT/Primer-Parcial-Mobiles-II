package com.stockmaster;

import android.os.Bundle;
import android.view.View;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;
import com.stockmaster.databinding.ActivityMainBinding;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private NavController navController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Soporte para Edge-to-Edge (Material 3)
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();
            NavigationUI.setupWithNavController(binding.bottomNav, navController);

            // Definir destinos principales (aquellos que redirigen al Login al presionar atrás)
            final Set<Integer> mainDestinations = new HashSet<>(Arrays.asList(
                    R.id.dashboardFragment,
                    R.id.inventoryFragment,
                    R.id.reportsFragment,
                    R.id.profileFragment
            ));

            // Control de visibilidad del BottomNav
            navController.addOnDestinationChangedListener((controller, destination, args) -> {
                int id = destination.getId();
                // Ocultar menú en Login y Registro (y otros formularios específicos)
                if (id == R.id.loginFragment || 
                    id == R.id.registerFragment || 
                    id == R.id.itemDetailFragment || 
                    id == R.id.itemFormFragment ||
                    id == R.id.editProfileFragment ||
                    id == R.id.securityFragment) {
                    binding.bottomNav.setVisibility(View.GONE);
                } else {
                    binding.bottomNav.setVisibility(View.VISIBLE);
                }
            });

            // Configurar comportamiento global del botón atrás
            getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
                @Override
                public void handleOnBackPressed() {
                    int currentId = navController.getCurrentDestination() != null ? 
                                    navController.getCurrentDestination().getId() : -1;

                    if (currentId == R.id.loginFragment) {
                        // Si ya estamos en el login, cerrar la aplicación
                        finish();
                    } else if (mainDestinations.contains(currentId)) {
                        // Si estamos en un destino principal, redirigir al Login y limpiar la pila
                        NavOptions navOptions = new NavOptions.Builder()
                                .setPopUpTo(R.id.nav_graph, true)
                                .build();
                        navController.navigate(R.id.loginFragment, null, navOptions);
                    } else {
                        // En pantallas secundarias (Agregar, Editar, Registro, etc.), comportamiento normal
                        if (!navController.popBackStack()) {
                            // Si no hay nada en la pila (caso borde), ir al login
                            navController.navigate(R.id.loginFragment);
                        }
                    }
                }
            });
        }
    }
}
