package com.stockmaster.ui.inventory;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import com.bumptech.glide.Glide;
import com.stockmaster.data.model.InventoryItem;
import com.stockmaster.data.repository.InventoryRepository;
import com.stockmaster.databinding.FragmentItemFormBinding;
import java.io.File;
import java.io.IOException;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class ItemFormFragment extends Fragment {
    private FragmentItemFormBinding binding;
    private InventoryRepository repository;
    private String itemId;
    private boolean isEditing = false;
    private Uri photoUri;
    private static final Locale COLOMBIA_LOCALE = new Locale("es", "CO");
    private final NumberFormat colombiaFormat = NumberFormat.getInstance(COLOMBIA_LOCALE);

    private final ActivityResultLauncher<Intent> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    photoUri = result.getData().getData();
                    displayImage(photoUri);
                }
            }
    );

    private final ActivityResultLauncher<Uri> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.TakePicture(),
            result -> {
                if (result) {
                    displayImage(photoUri);
                }
            }
    );

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    launchCamera();
                } else {
                    Toast.makeText(getContext(), "Permiso de cámara necesario para tomar fotos", Toast.LENGTH_SHORT).show();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentItemFormBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = InventoryRepository.getInstance(requireContext());

        if (savedInstanceState != null && savedInstanceState.containsKey("photoUri")) {
            photoUri = Uri.parse(savedInstanceState.getString("photoUri"));
            displayImage(photoUri);
        }

        setupSpinners();
        setupTextWatchers();

        if (getArguments() != null && getArguments().containsKey("itemId")) {
            itemId = getArguments().getString("itemId");
            loadItemData(itemId);
            isEditing = true;
            binding.tvTitle.setText("Editar Producto");
            binding.btnSaveBottom.setText("Actualizar Inventario");
        }

        binding.btnBack.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());
        
        View.OnClickListener photoClickListener = v -> showPhotoOptions();
        binding.btnAddPhoto.setOnClickListener(photoClickListener);
        binding.cardPhoto.setOnClickListener(photoClickListener);
        
        binding.btnSaveTop.setOnClickListener(v -> saveProduct());
        binding.btnSaveBottom.setOnClickListener(v -> saveProduct());
    }

    private void setupTextWatchers() {
        addThousandsSeparatorWatcher(binding.etQuantity);
        addThousandsSeparatorWatcher(binding.etMinStock);
        addThousandsSeparatorWatcher(binding.etPrice);
        addThousandsSeparatorWatcher(binding.etCost);
    }

    private void addThousandsSeparatorWatcher(EditText editText) {
        editText.addTextChangedListener(new TextWatcher() {
            private String current = "";

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!s.toString().equals(current)) {
                    editText.removeTextChangedListener(this);

                    String cleanString = s.toString().replaceAll("[^\\d]", "");
                    if (!cleanString.isEmpty()) {
                        try {
                            double parsed = Double.parseDouble(cleanString);
                            String formatted = colombiaFormat.format(parsed);
                            current = formatted;
                            editText.setText(formatted);
                            editText.setSelection(formatted.length());
                        } catch (NumberFormatException e) {
                            e.printStackTrace();
                        }
                    } else {
                        current = "";
                        editText.setText("");
                    }

                    editText.addTextChangedListener(this);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (photoUri != null) {
            outState.putString("photoUri", photoUri.toString());
        }
    }

    private void showPhotoOptions() {
        String[] options = {"Tomar foto", "Elegir de galería", "Cancelar"};
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Añadir foto del producto");
        builder.setItems(options, (dialog, which) -> {
            if (which == 0) {
                checkCameraPermission();
            } else if (which == 1) {
                launchGallery();
            }
        });
        builder.show();
    }

    private void checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            launchCamera();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void launchGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }

    private void launchCamera() {
        try {
            File photoFile = createImageFile();
            if (photoFile != null) {
                photoUri = FileProvider.getUriForFile(requireContext(),
                        "com.stockmaster.fileprovider",
                        photoFile);
                cameraLauncher.launch(photoUri);
            }
        } catch (IOException ex) {
            Toast.makeText(getContext(), "Error al preparar archivo de imagen", Toast.LENGTH_SHORT).show();
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = requireActivity().getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        return File.createTempFile(imageFileName, ".jpg", storageDir);
    }

    private void displayImage(Uri uri) {
        if (uri == null) return;
        binding.photoPlaceholder.setVisibility(View.GONE);
        binding.ivProduct.setImageTintList(null);
        Glide.with(this)
                .load(uri)
                .centerCrop()
                .into(binding.ivProduct);
    }

    private void setupSpinners() {
        String[] categories = {"Electrónica", "Periféricos", "Mobiliario", "Otros"};
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, categories);
        binding.spinnerCategory.setAdapter(catAdapter);

        String[] locations = {"Almacén A-1", "Almacén B-2", "Tienda Principal", "Bodega"};
        ArrayAdapter<String> locAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, locations);
        binding.spinnerLocation.setAdapter(locAdapter);
    }

    private void loadItemData(String id) {
        repository.getAllItems().observe(getViewLifecycleOwner(), items -> {
            if (items != null) {
                for (InventoryItem item : items) {
                    if (item.getId().equals(id)) {
                        binding.etName.setText(item.getName());
                        binding.etSku.setText(item.getSku());
                        binding.etDescription.setText(item.getDescription());
                        binding.etQuantity.setText(colombiaFormat.format(item.getQuantity()));
                        binding.etMinStock.setText(colombiaFormat.format(item.getMinStock()));
                        binding.etSupplier.setText(item.getSupplier());
                        binding.etPrice.setText(colombiaFormat.format(item.getPrice()));
                        binding.etCost.setText(colombiaFormat.format(item.getCost()));
                        setSpinnerValue(binding.spinnerCategory, item.getCategory());
                        setSpinnerValue(binding.spinnerLocation, item.getLocation());
                        if (item.getImageUrl() != null && !item.getImageUrl().isEmpty()) {
                            photoUri = Uri.parse(item.getImageUrl());
                            displayImage(photoUri);
                        }
                        break;
                    }
                }
            }
        });
    }

    private void setSpinnerValue(android.widget.Spinner spinner, String value) {
        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equalsIgnoreCase(value)) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    private void saveProduct() {
        String name = binding.etName.getText().toString().trim();
        String sku = binding.etSku.getText().toString().trim();
        String priceStr = binding.etPrice.getText().toString().trim().replaceAll("[^\\d]", "");
        String costStr = binding.etCost.getText().toString().trim().replaceAll("[^\\d]", "");
        String quantityStr = binding.etQuantity.getText().toString().trim().replaceAll("[^\\d]", "");
        String minStockStr = binding.etMinStock.getText().toString().trim().replaceAll("[^\\d]", "");

        if (name.isEmpty() || sku.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(getContext(), "Completa los campos obligatorios (*)", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            InventoryItem item = new InventoryItem(
                    isEditing ? itemId : UUID.randomUUID().toString(),
                    null, // userId will be set by the repository
                    name, sku, binding.spinnerCategory.getSelectedItem().toString(),
                    Integer.parseInt(quantityStr.isEmpty() ? "0" : quantityStr),
                    Integer.parseInt(minStockStr.isEmpty() ? "0" : minStockStr),
                    Double.parseDouble(priceStr.isEmpty() ? "0" : priceStr), 
                    Double.parseDouble(costStr.isEmpty() ? "0" : costStr),
                    binding.etSupplier.getText().toString(), binding.spinnerLocation.getSelectedItem().toString(),
                    binding.etDescription.getText().toString(),
                    new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date()),
                    photoUri != null ? photoUri.toString() : ""
            );

            if (isEditing) repository.update(item);
            else repository.insert(item);

            Navigation.findNavController(requireView()).navigateUp();
        } catch (Exception e) {
            Toast.makeText(getContext(), "Error en el formato de números", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
