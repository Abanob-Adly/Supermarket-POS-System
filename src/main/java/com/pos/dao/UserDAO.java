package com.pos.dao;

import com.pos.models.User;
import java.util.List;

/**
 * Interface defining the contract for User data access operations.
 * This decouples the business logic from the database implementation.
 */
public interface UserDAO {

    /**
     * Validates a user's credentials against the database.
     *
     * @param username The plain-text username.
     * @param password The plain-text password to be checked.
     * @return The corresponding User object (Admin or Cashier) if valid, or null.
     */
    User validateUser(String username, String password);

    /**
     * Retrieves a list of all users from the database.
     *
     * @return A List of User objects (Admin and Cashier).
     */
    List<User> getAllUsers();

    /**
     * Adds a new user to the database.
     * The password in the User object should be plain text and will be hashed by the implementing class.
     *
     * @param user The User object (Admin or Cashier) to add.
     * @return true if the user was added successfully, false otherwise (e.g., username exists).
     */
    boolean addUser(User user);

    /**
     * Deletes a user from the database by their ID.
     *
     * @param userId The ID of the user to delete.
     * @return true if the deletion was successful, false otherwise.
     */
    boolean deleteUser(int userId);
}