package com.pos.sqlite;

import com.pos.dao.ProductDAO;
import com.pos.dao.SaleDAO;
import com.pos.models.Sale;
import com.pos.models.SaleItem;
import java.sql.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class SQLiteSaleDAO implements SaleDAO {

    // Requires a ProductDAO to update stock
    private final ProductDAO productDAO;
    /**
     * Constructs a SaleDAO.
     * @param productDAO A productDAO implementation (e.g., SQLiteProductDAO)
     * is required to handle stock updates.
     */
    public SQLiteSaleDAO(ProductDAO productDAO) {
        this.productDAO = productDAO;
    }

    /**
     * Creates a new sale transaction. This method is fully transactional.
     * 1. Begins a transaction.
     * 2. Inserts the main Sale record.
     * 3. Inserts all SaleItem records.
     * 4. Updates stock for each Product.
     * 5. Commits if all steps succeed.
     * 6. Rolls back if any step fails.
     */
    @Override
    public boolean createSale(Sale sale, List<SaleItem> items) {
        String sqlSale = "INSERT INTO Sales(SaleDate, TotalAmount, UserID) VALUES(?, ?, ?)";
        String sqlSaleItem = "INSERT INTO SaleItems(SaleID, ProductID, Quantity, PriceAtSale) VALUES(?, ?, ?, ?)";

        Connection connection = null;
        PreparedStatement preparedStatementSale = null;
        PreparedStatement preparedStatementItem = null;
        ResultSet generatedKeys = null; // Use a separate ResultSet for the ID

        try {
            connection = DatabaseManager.getConnection();
            // --- 1. Begin Transaction ---
            connection.setAutoCommit(false);

            // --- 2. Insert Sale Record ---
            // FIX: Removed Statement.RETURN_GENERATED_KEYS because it causes the error
            preparedStatementSale = connection.prepareStatement(sqlSale);

            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            preparedStatementSale.setString(1, dateFormat.format(sale.getSaleDate()));
            preparedStatementSale.setDouble(2, sale.getTotalAmount());
            preparedStatementSale.setInt(3, sale.getUserId());

            int affectedRows = preparedStatementSale.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating sale failed, no rows affected.");
            }

            // --- 3. Get the new SaleID (THE FIX) ---
            // Instead of getGeneratedKeys(), we query SQLite directly
            int newSaleId;
            try (Statement idStmt = connection.createStatement();
                 ResultSet rs = idStmt.executeQuery("SELECT last_insert_rowid()")) {

                if (rs.next()) {
                    newSaleId = rs.getInt(1);
                } else {
                    throw new SQLException("Creating sale failed, no ID obtained.");
                }
            }

            // --- 4. Insert all SaleItems ---
            preparedStatementItem = connection.prepareStatement(sqlSaleItem);
            for (SaleItem item : items) {
                preparedStatementItem.setInt(1, newSaleId);
                preparedStatementItem.setInt(2, item.getProductId());
                preparedStatementItem.setInt(3, item.getQuantity());
                preparedStatementItem.setDouble(4, item.getPriceAtSale());

                preparedStatementItem.executeUpdate();
            }

            // --- 5. Update stock for each item ---

            for (SaleItem item : items) {
                boolean stockUpdated = productDAO.updateStock(
                        item.getProductId(),
                        item.getQuantity(),
                        connection // <--- Passing the active transaction connection
                );

                if (!stockUpdated) {
                    throw new SQLException("Stock update failed for product ID " + item.getProductId());
                }
            }
            // --- 6. Commit Transaction ---
            connection.commit();

            return true;

        } catch (SQLException e) {
            // --- 7. Rollback on Error ---
            System.err.println("Transaction failed. Rolling back... " + e.getMessage());
            try {
                if (connection != null) {
                    connection.rollback();
                }
            } catch (SQLException e2) { /* ignore */ }
            return false;

        } finally {
            // --- 8. Clean up resources ---
            try {
                if (generatedKeys != null) generatedKeys.close(); // Clean up explicit ResultSet
                if (preparedStatementSale != null) preparedStatementSale.close();
                if (preparedStatementItem != null) preparedStatementItem.close();
                if (connection != null) {
                    connection.setAutoCommit(true);
                    connection.close();
                }
            } catch (SQLException e3) { /* ignore */ }
        }
    }
    @Override
    public List<Sale> getAllSales() {
        List<Sale> sales = new ArrayList<>();
        String sql = "SELECT * FROM Sales ORDER BY SaleDate DESC"; // الأحدث أولاً

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

            while (rs.next()) {
                int id = rs.getInt("SaleID");
                double total = rs.getDouble("TotalAmount");
                int userId = rs.getInt("UserID");

                String dateStr = rs.getString("SaleDate");
                java.util.Date date = new java.util.Date();

                if (dateStr != null && !dateStr.isEmpty()) {
                    try {
                        date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(dateStr);
                    } catch (ParseException e1) {
                        try {
                            date = new SimpleDateFormat("yyyy-MM-dd").parse(dateStr);
                        } catch (ParseException e2) {
                            System.err.println("Warning: Could not parse date for Sale ID " + id + " (" + dateStr + ")");
                        }
                    }
                }

                Sale sale = new Sale(id, date, userId, total);
                sales.add(sale);
            }

        } catch (SQLException e) {
            System.err.println("Error loading sales: " + e.getMessage());
        }
        return sales;
    }
}

