package com.pos.dao;

import com.pos.models.Sale;
import com.pos.models.SaleItem;
import java.util.List;

/**
 * Interface defining the contract for Sale data access operations.
 */
public interface SaleDAO {

    /**
     * Creates a new sale transaction. This method MUST be transactional.
     * It must create the Sale record, create all SaleItem records,
     * and update the stock for each product.
     * If any step fails, the entire operation must be rolled back.
     *
     * @param sale The Sale object (main receipt details).
     * @param items The List of SaleItem objects in the cart.
     * @return true if the entire transaction was successful, false otherwise.
     */
    boolean createSale(Sale sale, List<SaleItem> items);
    List<Sale> getAllSales();
}