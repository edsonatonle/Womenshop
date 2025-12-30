package org.example.womenshop.model.entities;

public class Accessory extends Product {

    public static final double DISCOUNT_RATE = 0.50;

    public Accessory(String name, double purchasePrice, double salePrice) {
        super(name, purchasePrice, salePrice);
    }

    @Override
    public String getSizeDisplay() {
        return "N/A";
    }

    public double getDiscountRate() { return DISCOUNT_RATE; }
}