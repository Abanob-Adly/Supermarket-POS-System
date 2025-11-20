package com.pos.models;

public class SaleItem {

    private int productId;
    private int quantity;
    private double priceAtSale;

    public SaleItem(int productId, int quantity, double priceAtSale) {
        this.productId = productId;
        this.quantity = quantity;
        this.priceAtSale = priceAtSale;
    }
    // --- Getters ---
    public int getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPriceAtSale() {
        return priceAtSale;
    }
    /**
     * Calculates the total price for this line item.
     * @return (quantity * priceAtSale)
     */
    public double getItemTotal(){
        return priceAtSale * quantity;
    }
}
