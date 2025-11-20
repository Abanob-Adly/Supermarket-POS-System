package com.pos.dao;

import com.pos.models.Product;
import java.sql.Connection; // استخدم هذا بدلاً منه
import java.sql.SQLException;
import java.util.List;

/**
 * Interface defining the contract for Product data access operations.
 * This decouples the business logic from the database implementation.
 */
public interface ProductDAO {

    /**
     * Finds a single product by its unique SKU (barcode).
     *
     * @param sku The SKU (barcode) of the product to find.
     * @return The found Product object, or null if no product matches the SKU.
     */
    Product getProductBySku(String sku);

    /**
     * Finds a single product by its unique database ID.
     *
     * @param id The ProductID of the product to find.
     * @return The found Product object, or null if not found.
     */
    Product getProductById(int id);

    /**
     * Retrieves a list of all products currently in the database.
     *
     * @return A List of Product objects. The list will be empty if no products are found.
     */
    List<Product> getAllProducts();

    /**
     * Adds a new product to the database. The ID is expected to be auto-generated.
     *
     * @param product The Product object to add (ID can be 0).
     * @return true if the product was added successfully, false otherwise.
     */
    boolean addProduct(Product product);

    /**
     * Updates an existing product's details in the database, based on its ID.
     *
     * @param product The Product object containing the new data.
     * @return true if the update was successful, false otherwise.
     */
    boolean updateProduct(Product product);

    /**
     * Deletes a product from the database using its ID.
     *
     * @param productId The ID of the product to delete.
     * @return true if the deletion was successful, false otherwise.
     */
    boolean deleteProduct(int productId);

    /**
     * Atomically updates the stock quantity for a specific product.
     * This is typically called *within* a sale transaction.
     *
     * @param productId The ID of the product to update.
     * @param quantityToSubtract The positive number of items to subtract from stock.
     * @return true if the stock was successfully updated, false otherwise.
     */
    boolean updateStock(int productId, int quantityToSubtract);
    boolean updateStock(int productId, int quantity, Connection connection) throws SQLException;
}