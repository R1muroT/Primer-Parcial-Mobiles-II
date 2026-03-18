package com.stockmaster.data.model;

public class User {
    private String id;
    private String name;
    private String email;
    private String role;
    private String initials;

    public User(String id, String name, String email, String role, String initials) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.initials = initials;
    }

    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public String getInitials() { return initials; }
}
