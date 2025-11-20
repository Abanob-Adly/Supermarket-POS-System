package com.pos.models;

/**
 * Abstract base class for all users in the system (e.g., Admin, Cashier).
 * Contains shared properties.
 */
public abstract class User {
    private int userId;
    private String username;
    private String passwordHash; // Stores the hashed password, not plain text

    public User(int userId, String username, String passwordHash) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
    }

    // --- Getters ---
    public int getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }

    /**
     * Abstract method to get the role name of the user.
     * Must be implemented by subclasses.
     *
     * @return The role name (e.g., "Admin", "Cashier").
     */
    public abstract String getRoleName();
}