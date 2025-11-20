package com.pos.sqlite;

import com.pos.service.AuthService;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages the connection to the SQLite database.
 * Also responsible for initializing the database tables.
 */
public class DatabaseManager {

    // The database file. This will be created in the project's root directory.
    private static final String DB_URL = "jdbc:sqlite:pos_system.db";

    /**
     * Gets a connection to the SQLite database.
     *
     * @return A Connection object.
     * @throws RuntimeException if the driver is not found or connection fails.
     */
    public static Connection getConnection() {
        Connection connection = null;
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(DB_URL);
        } catch (SQLException | ClassNotFoundException e) {
            System.err.println("Database connection failed: " + e.getMessage());
        }
        return connection;
    }

    /**
     * Creates all necessary tables in the database if they do not already exist.
     * This should be called once on application startup.
     * Also seeds the database with default admin/cashier users and products.
     */
    public static void createTables() {
        String usersTable = "CREATE TABLE IF NOT EXISTS Users (" +
                "  UserID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  Username TEXT NOT NULL UNIQUE," +
                "  PasswordHash TEXT NOT NULL," +
                "  Role TEXT NOT NULL CHECK(Role IN ('Admin', 'Cashier'))" +
                ");";

        String productsTable = "CREATE TABLE IF NOT EXISTS Products (" +
                "  ProductID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  Name TEXT NOT NULL," +
                "  SKU TEXT NOT NULL UNIQUE," +
                "  SalePrice REAL NOT NULL," +
                "  StockQuantity INTEGER NOT NULL" +
                ");";

        String salesTable = "CREATE TABLE IF NOT EXISTS Sales (" +
                "  SaleID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  SaleDate TEXT NOT NULL," +
                "  TotalAmount REAL NOT NULL," +
                "  UserID INTEGER NOT NULL," +
                "  FOREIGN KEY (UserID) REFERENCES Users(UserID)" +
                ");";

        String saleItemsTable = "CREATE TABLE IF NOT EXISTS SaleItems (" +
                "  SaleItemID INTEGER PRIMARY KEY AUTOINCREMENT," +
                "  SaleID INTEGER NOT NULL," +
                "  ProductID INTEGER NOT NULL," +
                "  Quantity INTEGER NOT NULL," +
                "  PriceAtSale REAL NOT NULL," +
                "  FOREIGN KEY (SaleID) REFERENCES Sales(SaleID)," +
                "  FOREIGN KEY (ProductID) REFERENCES Products(ProductID)" +
                ");";

        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            statement.execute(usersTable);
            statement.execute(productsTable);
            statement.execute(salesTable);
            statement.execute(saleItemsTable);

            String hashedAdminPass = AuthService.hashPassword("admin123");
            String hashedCashierPass = AuthService.hashPassword("cashier123");

            statement.execute("INSERT OR IGNORE INTO Users (Username, PasswordHash, Role) " +
                    "VALUES ('admin', '" + hashedAdminPass + "', 'Admin');");
            statement.execute("INSERT OR IGNORE INTO Users (Username, PasswordHash, Role) " +
                    "VALUES ('cashier', '" + hashedCashierPass + "', 'Cashier');");

            statement.execute("INSERT OR IGNORE INTO Products (Name, SKU, SalePrice, StockQuantity)" +
                    " VALUES ('Pepsi', '111', 5.0, 100);");
            statement.execute("INSERT OR IGNORE INTO Products (Name, SKU, SalePrice, StockQuantity) " +
                    "VALUES ('Chipsy', '222', 3.0, 150);");
            statement.execute("INSERT OR IGNORE INTO Products (Name, SKU, SalePrice, StockQuantity)" +
                    " VALUES ('Coca-Cola', '333', 6.0, 80);");
            statement.execute("INSERT OR IGNORE INTO Products (Name, SKU, SalePrice, StockQuantity)" +
                    " VALUES ('Water Bottle', '444', 2.0, 200);");
            statement.execute("INSERT OR IGNORE INTO Products (Name, SKU, SalePrice, StockQuantity) " +
                    "VALUES ('Chocolate Bar', '555', 10.0, 50);");
            statement.execute("INSERT OR IGNORE INTO Products (Name, SKU, SalePrice, StockQuantity) " +
                    "VALUES ('Juice Pack', '666', 7.0, 60);");

            statement.execute("INSERT OR IGNORE INTO Sales (SaleID, SaleDate, TotalAmount, UserID)" +
                    " VALUES (1, '2025-11-10', 25.0, 1);");
            statement.execute("INSERT OR IGNORE INTO Sales (SaleID, SaleDate, TotalAmount, UserID)" +
                    " VALUES (2, '2025-11-11', 13.0, 2);");

            statement.execute("INSERT OR IGNORE INTO SaleItems (SaleItemID, SaleID, ProductID, Quantity, PriceAtSale) " +
                    "VALUES (1, 1, 1, 2, 5.0);");
            statement.execute("INSERT OR IGNORE INTO SaleItems (SaleItemID, SaleID, ProductID, Quantity, PriceAtSale)" +
                    " VALUES (2, 1, 5, 1, 10.0);");
            statement.execute("INSERT OR IGNORE INTO SaleItems (SaleItemID, SaleID, ProductID, Quantity, PriceAtSale)" +
                    " VALUES (3, 2, 2, 2, 3.0);");
            statement.execute("INSERT OR IGNORE INTO SaleItems (SaleItemID, SaleID, ProductID, Quantity, PriceAtSale)" +
                    " VALUES (4, 2, 4, 1, 2.0);");

            System.out.println("[DB] Tables created and sample data added successfully!");
        } catch (SQLException e) {
            System.err.println("Error creating tables or inserting data: " + e.getMessage());
        }
    }
}
