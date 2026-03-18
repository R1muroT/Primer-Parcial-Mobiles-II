package com.stockmaster.data.repository;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import java.util.UUID;

public class UserRepository {
    private static UserRepository instance;
    private final SharedPreferences sharedPreferences;
    private final SharedPreferences authPrefs;
    private final MutableLiveData<String> nameLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> emailLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> userIdLiveData = new MutableLiveData<>();

    private UserRepository(Context context) {
        sharedPreferences = context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        authPrefs = context.getSharedPreferences("auth_credentials", Context.MODE_PRIVATE);
        
        nameLiveData.setValue(sharedPreferences.getString("user_name", "Carlos Mendoza"));
        emailLiveData.setValue(sharedPreferences.getString("user_email", "admin@admin.com"));
        userIdLiveData.setValue(sharedPreferences.getString("user_id", "default_user"));
        
        // Asegurar que el usuario por defecto exista para pruebas
        if (!authPrefs.contains("admin@admin.com")) {
            authPrefs.edit().putString("admin@admin.com", "123456").apply();
            authPrefs.edit().putString("admin@admin.com_id", "default_user").apply();
            authPrefs.edit().putString("admin@admin.com_name", "Carlos Mendoza").apply();
        }
    }

    public static synchronized UserRepository getInstance(Context context) {
        if (instance == null) {
            instance = new UserRepository(context.getApplicationContext());
        }
        return instance;
    }

    public LiveData<String> getName() { return nameLiveData; }
    public LiveData<String> getEmail() { return emailLiveData; }
    public String getCurrentUserId() { return userIdLiveData.getValue(); }

    public boolean register(String name, String email, String password) {
        if (authPrefs.contains(email)) return false;
        
        String userId = UUID.randomUUID().toString();
        authPrefs.edit()
                .putString(email, password)
                .putString(email + "_id", userId)
                .putString(email + "_name", name)
                .apply();
        return true;
    }

    public boolean login(String email, String password) {
        String savedPassword = authPrefs.getString(email, null);
        if (savedPassword != null && savedPassword.equals(password)) {
            String userId = authPrefs.getString(email + "_id", "default_user");
            String name = authPrefs.getString(email + "_name", "Usuario");
            
            sharedPreferences.edit()
                    .putString("user_id", userId)
                    .putString("user_email", email)
                    .putString("user_name", name)
                    .apply();
            
            userIdLiveData.setValue(userId);
            emailLiveData.setValue(email);
            nameLiveData.setValue(name);
            return true;
        }
        return false;
    }

    public void saveUser(String name, String email) {
        sharedPreferences.edit()
                .putString("user_name", name)
                .putString("user_email", email)
                .apply();
        
        nameLiveData.setValue(name);
        emailLiveData.setValue(email);
        
        // Opcionalmente actualizar authPrefs para consistencia
        authPrefs.edit()
                .putString(email + "_name", name)
                .apply();
    }

    public void logout() {
        sharedPreferences.edit().clear().apply();
        userIdLiveData.setValue(null);
    }
    
    public String getInitials() {
        String name = nameLiveData.getValue();
        if (name == null || name.isEmpty()) return "U";
        String[] parts = name.split(" ");
        StringBuilder initials = new StringBuilder();
        for (int i = 0; i < Math.min(parts.length, 2); i++) {
            if (!parts[i].isEmpty()) {
                initials.append(parts[i].charAt(0));
            }
        }
        return initials.toString().toUpperCase();
    }
}
