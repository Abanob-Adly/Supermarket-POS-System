package com.pos;

import com.pos.dao.ProductDAO;
import com.pos.dao.SaleDAO;
import com.pos.dao.UserDAO;
import com.pos.models.*;
import com.pos.sqlite.DatabaseManager;
import com.pos.sqlite.SQLiteProductDAO;
import com.pos.sqlite.SQLiteSaleDAO;
import com.pos.sqlite.SQLiteUserDAO;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

/**
 * Main application class for the Console-Based POS System.
 * This class initializes the database, DAOs, and runs the main application loop.
 */

public class Main {

    // DAOs (our connection to the database)
    private static UserDAO userDAO;
    private static ProductDAO productDAO;
    private static SaleDAO saleDAO;
    private static final Scanner scanner = new Scanner(System.in);

    // Currently logged-in user
    private static User currentUser = null;
    public static void main(String[] args) {
        // 1. Initialize the database (create tables if they don't exist)
        DatabaseManager.createTables();

        // 2. Initialize the DAO engines
        // We use the "real" SQLite implementations
        productDAO = new SQLiteProductDAO();
        userDAO = new SQLiteUserDAO();
        saleDAO = new SQLiteSaleDAO(productDAO);

        // 3. Start the main application loop
        runLoginMenu();

        scanner.close();
        System.out.println("Exiting application.");
    }

    private static void runLoginMenu() {
        while (currentUser == null) {
            System.out.println("\n--- POS System Login ---");
            System.out.print("Username: ");
            String username = scanner.nextLine();
            System.out.print("Password: ");
            String password = scanner.nextLine();

            currentUser = userDAO.validateUser(username, password);

            if (currentUser != null) {
                System.out.println("Login successful! Welcome, " + currentUser.getUsername());
                // Direct to the correct menu based on role
                if (currentUser instanceof Admin) {
                    runAdminMenu();
                } else if (currentUser instanceof Cashier) {
                    runCashierMenu();
                }
            } else {
                System.out.println("Invalid username or password. Please try again.");
            }
        }
    }

    private static void runAdminMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- Admin Dashboard ---");
            System.out.println("1. Manage Products");
            System.out.println("2. Manage Users");
            System.out.println("3. showSalesHistory");
            System.out.println("4. Logout");
            System.out.print("Select an option: ");

            int choice = getIntInput();

            switch (choice) {
                case 1:
                    runManageProducts();
                    break;
                case 2:
                    runManageUsers();
                    break;
                case 3:
                    showSalesHistory();
                    break;
                case 4:
                    running = false;
                    currentUser = null; // Log out
                    System.out.println("Logging out...");
                    runLoginMenu(); // Go back to log
                    break;

                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private static void runCashierMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- Cashier Dashboard ---");
            System.out.println("1. New Sale");
            System.out.println("2. Logout");
            System.out.print("Select an option: ");

            int choice = getIntInput();

            switch (choice) {
                case 1:
                    runNewSale();
                    break;
                case 2:
                    running = false;
                    currentUser = null; // Log out
                    System.out.println("Logging out...");
                    runLoginMenu(); // Go back to log
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    // --- Product Management (Admin) ---
    private static void runManageProducts() {
        boolean running = true;
        while (running) {
            System.out.println("\n-- Manage Products --");
            System.out.println("1. List All Products");
            System.out.println("2. Add New Product");
            System.out.println("3. Edit Product");
            System.out.println("4. Delete Product");
            System.out.println("5. Back to Admin Menu");
            System.out.print("Select an option: ");

            int choice = getIntInput();

            switch (choice) {
                case 1: listProducts(); break;
                case 2: addProduct(); break;
                case 3: editProduct(); break;
                case 4: deleteProduct(); break;
                case 5: running = false; break;
                default: System.out.println("Invalid option.");
            }
        }
    }

    private static void listProducts() {
        System.out.println("\n-- All Products --");
        List<Product> products = productDAO.getAllProducts();
        if (products.isEmpty()) {
            System.out.println("No products found.");
            return;
        }
        // Header
        System.out.printf("%-5s | %-20s | %-10s | %-10s | %-5s%n", "ID", "Name", "SKU", "Price", "Stock");
        System.out.println("------------------------------------------------------------------");
        // Rows
        for (Product p : products) {
            System.out.printf("%-5d | %-20s | %-10s | %-10.2f | %-5d%n",
                    p.getId(), p.getName(), p.getSku(), p.getPrice(), p.getStockQuantity());
        }
    }

    private static void addProduct() {
        System.out.println("\n-- Add New Product --");
        System.out.print("Enter Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter SKU (Barcode): ");
        String sku = scanner.nextLine();
        System.out.print("Enter Price: ");
        double price = getDoubleInput();
        System.out.print("Enter Stock Quantity: ");
        int stock = getIntInput();

        // ID 0 is a placeholder, DB will auto-increment
        Product newProduct = new Product(0, name, sku, price, stock);
        if (productDAO.addProduct(newProduct)) {
            System.out.println("Product added successfully!");
        } else {
            System.out.println("Error: Failed to add product (e.g., SKU already exists).");
        }
    }

    private static void editProduct() {
        System.out.print("\nEnter Product ID to edit: ");
        int id = getIntInput();
        Product product = productDAO.getProductById(id);

        if (product == null) {
            System.out.println("Product not found.");
            return;
        }

        System.out.println("Editing: " + product.getName() + " (Leave blank to keep current value)");

        System.out.print("Enter new Name (" + product.getName() + "): ");
        String name = scanner.nextLine();
        if (!name.isEmpty()) product.setName(name);

        System.out.print("Enter new SKU (" + product.getSku() + "): ");
        String sku = scanner.nextLine();
        if (!sku.isEmpty()) product.setSku(sku);

        System.out.print("Enter new Price (" + product.getPrice() + "): ");
        String priceStr = scanner.nextLine();
        if (!priceStr.isEmpty()) product.setPrice(Double.parseDouble(priceStr));

        System.out.print("Enter new Stock (" + product.getStockQuantity() + "): ");
        String stockStr = scanner.nextLine();
        if (!stockStr.isEmpty()) product.setStockQuantity(Integer.parseInt(stockStr));

        if (productDAO.updateProduct(product)) {
            System.out.println("Product updated successfully!");
        } else {
            System.out.println("Error: Failed to update product.");
        }
    }

    private static void deleteProduct() {
        System.out.print("\nEnter Product ID to delete: ");
        int id = getIntInput();
        if (productDAO.deleteProduct(id)) {
            System.out.println("Product deleted successfully!");
        } else {
            System.out.println("Error: Failed to delete product (maybe it's in a sale?).");
        }
    }

    // --- User Management (Admin) ---
    private static void runManageUsers() {
        boolean running = true;
        while (running) {
            System.out.println("\n-- Manage Users --");
            System.out.println("1. List All Users");
            System.out.println("2. Add New User");
            System.out.println("3. Delete User");
            System.out.println("4. Back to Admin Menu");
            System.out.print("Select an option: ");

            int choice = getIntInput();

            switch (choice) {
                case 1: listUsers(); break;
                case 2: addUser(); break;
                case 3: deleteUser(); break;
                case 4: running = false; break;
                default: System.out.println("Invalid option.");
            }
        }
    }

    private static void listUsers() {
        System.out.println("\n-- All Users --");
        List<User> users = userDAO.getAllUsers();
        System.out.printf("%-5s | %-20s | %-10s%n", "ID", "Username", "Role");
        System.out.println("----------------------------------------");
        for (User u : users) {
            System.out.printf("%-5d | %-20s | %-10s%n",
                    u.getUserId(), u.getUsername(), u.getRoleName());
        }
    }

    private static void addUser() {
        System.out.println("\n-- Add New User --");
        System.out.print("Enter Username: ");
        String username = scanner.nextLine();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();
        System.out.print("Enter Role (Admin / Cashier): ");
        String role = scanner.nextLine();

        User newUser;
        // ID 0 is a placeholder. Password is sent plain, DAO will hash it.
        if (role.equalsIgnoreCase("Admin")) {
            newUser = new Admin(0, username, password);
        } else {
            newUser = new Cashier(0, username, password);
        }

        if (userDAO.addUser(newUser)) {
            System.out.println("User added successfully!");
        } else {
            System.out.println("Error: Failed to add user (e.g., username already exists).");
        }
    }

    private static void deleteUser() {
        System.out.print("\nEnter User ID to delete: ");
        int id = getIntInput();
        if (userDAO.deleteUser(id)) {
            System.out.println("User deleted successfully!");
        } else {
            System.out.println("Error: Failed to delete user (e.g., cannot delete primary admin).");
        }
    }
    private static void showSalesHistory() {
        System.out.println("\n=== SALES HISTORY REPORT ===");
        List<Sale> sales = saleDAO.getAllSales();

        if (sales.isEmpty()) {
            System.out.println("No sales records found.");
            return;
        }

        System.out.printf("%-5s | %-20s | %-10s | %-10s%n", "ID", "Date", "Total", "User ID");
        System.out.println("-------------------------------------------------------");

        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        for (Sale s : sales) {
            System.out.printf("%-5d | %-20s | %-10.2f | %-10d%n",
                    s.getSaleId(),
                    fmt.format(s.getSaleDate()),
                    s.getTotalAmount(),
                    s.getUserId()
            );
        }
        System.out.println("-------------------------------------------------------");
    }

    // --- New Sale (Cashier) ---
    private static void runNewSale() {
        System.out.println("\n--- New Sale ---");

        List<SaleItem> cart = new ArrayList<>();
        double totalAmount = 0.0;

        while (true) {
            System.out.print("Enter SKU to add to cart (or 'done' to finish): ");
            String sku = scanner.nextLine();

            if (sku.equalsIgnoreCase("done")) {
                break;
            }

            Product product = productDAO.getProductBySku(sku);
            if (product == null) {
                System.out.println("Product not found.");
                continue;
            }

            System.out.println("Found: " + product.getName() + " (Stock: " + product.getStockQuantity() + ")");
            System.out.print("Enter Quantity: ");
            int quantity = getIntInput();

            if (quantity > product.getStockQuantity()) {
                System.out.println("Error: Not enough stock. Only " + product.getStockQuantity() + " available.");
                continue;
            }

            SaleItem item = new SaleItem(product.getId(), quantity, product.getPrice());
            cart.add(item);
            totalAmount += item.getItemTotal();

            System.out.println(product.getName() + " (x" + quantity + ") added to cart.");
            System.out.println("Current Total: " + totalAmount);

        }

        if (cart.isEmpty()) {
            System.out.println("Sale canceled. Cart is empty.");
            return;
        }

        System.out.println("\n--- Finalizing Sale ---");
        System.out.println("Total Amount: " + totalAmount);
        System.out.print("Press 'y' to confirm sale: ");
        String confirm = scanner.nextLine();

        if (confirm.equalsIgnoreCase("y")) {
            Sale sale = new Sale(0, new Date(), currentUser.getUserId(), totalAmount);

            if (saleDAO.createSale(sale, cart)) {
                System.out.println("✅ Sale completed successfully!");
                printFancyReceipt(0, totalAmount, cart);
            } else {
                System.out.println("❌ CRITICAL ERROR: Sale transaction failed.");
            }
        } else {
            System.out.println("Sale canceled by user.");
        }
    }

    // --- Input Helper Methods ---
    private static int getIntInput() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Please enter a number: ");
            }
        }
    }

    private static double getDoubleInput() {
        while (true) {
            try {
                return Double.parseDouble(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Please enter a number (e.g., 5.0): ");
            }
        }
    }
    public static void printFancyReceipt(int saleId, double total, List<SaleItem> items) {
        System.out.println("\n");
        System.out.println("=========================================");
        System.out.println("       SUPERMARKET POS SYSTEM      ");
        System.out.println("=========================================");
        System.out.printf(" Sale ID: %-10d\n", saleId);
        System.out.printf(" Date:    %-20s\n", new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm").format(new java.util.Date()));
        System.out.println("-----------------------------------------");
        System.out.printf(" %-20s | %-5s | %-8s\n", "ITEM", "QTY", "PRICE");
        System.out.println("-----------------------------------------");

        for (SaleItem item : items) {
            System.out.printf(" %-20s | %-5d | $%-8.2f\n",
                    "Product #" + item.getProductId(),
                    item.getQuantity(),
                    item.getPriceAtSale() * item.getQuantity());
        }

        System.out.println("-----------------------------------------");
        System.out.printf(" TOTAL AMOUNT:        $%-10.2f\n", total);
        System.out.println("=========================================");
        System.out.println("       THANK YOU FOR VISITING      ");
        System.out.println("=========================================");
        System.out.println("\n");
    }

}