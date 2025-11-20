package com.pos.sqlite;

import com.pos.dao.UserDAO;
import com.pos.models.Admin;
import com.pos.models.Cashier;
import com.pos.models.User;
import com.pos.service.AuthService;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SQLiteUserDAO implements UserDAO {

    @Override
    public User validateUser(String username, String password) {
        String sql = "SELECT * FROM Users WHERE Username = ?";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setString(1, username);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                String storedHash = resultSet.getString("PasswordHash");
                // Use AuthService to check the password
                if (AuthService.checkPassword(password, storedHash)) {
                    int id = resultSet.getInt("UserID");
                    String dbUsername = resultSet.getString("Username");
                    String dbRole = resultSet.getString("Role");

                    if (dbRole.equals("Admin")) {
                        return new Admin(id, dbUsername, storedHash);
                    } else {
                        return new Cashier(id, dbUsername, storedHash);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error validating user: " + e.getMessage());
        }
        return null; // Invalid username or password
    }

    @Override
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM Users ORDER BY Username";

        try (Connection connection = DatabaseManager.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            while (resultSet.next()) {
                users.add(buildUserFromResultSet(resultSet));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all users: " + e.getMessage());
        }
        return users;
    }

    @Override
    public boolean addUser(User user) {
        // The "user" object contains the plain-text password. We must hash it.
        String hashedPassword = AuthService.hashPassword(user.getPasswordHash());

        String sql = "INSERT INTO Users(Username, PasswordHash, Role) VALUES(?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement preparedStatement = conn.prepareStatement(sql)) {

            preparedStatement.setString(1, user.getUsername());
            preparedStatement.setString(2, hashedPassword);
            preparedStatement.setString(3, user.getRoleName());

            int rowsAffected = preparedStatement.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error adding user: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean deleteUser(int userId) {
        if (userId == 1) {
            System.err.println("Error: Cannot delete primary admin user (ID 1).");
            return false;
        }
        String sql = "DELETE FROM Users WHERE UserID = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, userId);
            int rowsAffected = preparedStatement.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting user: " + e.getMessage());
        }
        return false;
    }

    /**
     * Private helper method to build a User (Admin/Cashier) object from a ResultSet.
     * @param resultSet The ResultSet, already pointing to a valid row.
     * @return A new Admin or Cashier object.
     * @throws SQLException if column labels are invalid.
     */
    private User buildUserFromResultSet(ResultSet resultSet) throws SQLException {
        int id = resultSet.getInt("UserID");
        String username = resultSet.getString("Username");
        String hash = resultSet.getString("PasswordHash");
        String role = resultSet.getString("Role");

        if (role.equals("Admin")) {
            return new Admin(id, username, hash);
        } else {
            return new Cashier(id, username, hash);
        }
    }
}