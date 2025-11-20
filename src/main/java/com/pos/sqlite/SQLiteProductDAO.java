package com.pos.sqlite;

import com.pos.dao.ProductDAO;
import com.pos.models.Product;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SQLiteProductDAO implements ProductDAO {

    @Override
    public Product getProductBySku(String sku) {

        String sql = "SELECT * FROM Products WHERE SKU = ?";
        try(Connection connection = DatabaseManager.getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setString(1,sku);
            ResultSet resultSet = preparedStatement.executeQuery();
            if(resultSet.next()){
                return buildProductFromResultSet(resultSet);
            }
        } catch (SQLException e){
            System.err.println("Error: " + e.getMessage());
        }
        return null;
    }

    @Override
    public Product getProductById(int id) {
        String sql = "SELECT * FROM Products WHERE ProductId = ?";
        try (Connection connection = DatabaseManager.getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            preparedStatement.setInt(1,id);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()){
                return buildProductFromResultSet(resultSet);
            }

        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM Products ORDER BY Name";
        try (Connection connection = DatabaseManager.getConnection();
        Statement statement = connection.createStatement();
        ResultSet resultSet = statement.executeQuery(sql)){
            while (resultSet.next()){
                products.add(buildProductFromResultSet(resultSet));
            }
        }catch (SQLException e){
            System.err.println("Error: " + e.getMessage());
        }
        return products;
    }

    @Override
    public boolean addProduct(Product product) {
        String sql = "INSERT INTO Products(Name, SKU, SalePrice, StockQuantity) VALUES(?, ?, ?, ?)";
        try (Connection connection =DatabaseManager.getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(sql)){

            preparedStatement.setString(1, product.getName());
            preparedStatement.setString(2, product.getSku());
            preparedStatement.setDouble(3, product.getPrice());
            preparedStatement.setInt(4, product.getStockQuantity());
            return (preparedStatement.executeUpdate() > 0);
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean updateProduct(Product product) {
        String sql = "UPDATE Products " +
                "SET Name = ?, SKU = ?, SalePrice = ?, StockQuantity = ? WHERE ProductID = ?";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, product.getName());
            preparedStatement.setString(2, product.getSku());
            preparedStatement.setDouble(3, product.getPrice());
            preparedStatement.setInt(4, product.getStockQuantity());
            preparedStatement.setInt(5, product.getId());
            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean deleteProduct(int productId) {
        String sql = "DELETE FROM Products WHERE ProductID = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement preparedStatement = conn.prepareStatement(sql)) {
            preparedStatement.setInt(1, productId);
            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean updateStock(int productId, int quantity) {
        try (Connection conn = DatabaseManager.getConnection()) {
            return updateStock(productId, quantity, conn);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateStock(int productId, int quantity, Connection connection) throws SQLException {
        String sql = "UPDATE Products SET StockQuantity = StockQuantity - ? WHERE ProductID = ? AND StockQuantity >= ?";

        // Do NOT close this PreparedStatement inside a try-with-resources if you plan to reuse it,
        // but usually it is fine to close the statement, just NOT the connection.
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, quantity);
            pstmt.setInt(2, productId);
            pstmt.setInt(3, quantity); // Check that we have enough stock

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }
      /**
     * Private helper method to build a Product object from a ResultSet.
     * @param resultSet The ResultSet, already pointing to a valid row.
     * @return A new Product object.
     * @throws SQLException if column labels are invalid.
     */
    private Product buildProductFromResultSet(ResultSet resultSet) throws SQLException {
        return new Product(
                resultSet.getInt("ProductID"),
                resultSet.getString("Name"),
                resultSet.getString("SKU"),
                resultSet.getDouble("SalePrice"),
                resultSet.getInt("StockQuantity")
        );
    }
}