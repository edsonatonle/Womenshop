package org.example.womenshop.model.entities;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

public class Shoes extends Product {

    private final IntegerProperty size;

    public static final int MIN_SIZE = 36;
    public static final int MAX_SIZE = 50;
    public static final double DISCOUNT_RATE = 0.20;

    public Shoes(String name, double purchasePrice, double salePrice, int size) {
        super(name, purchasePrice, salePrice);
        if (size < MIN_SIZE || size > MAX_SIZE) {
            throw new IllegalArgumentException("Taille de Chaussure doit être entre " + MIN_SIZE + " et " + MAX_SIZE);
        }
        this.size = new SimpleIntegerProperty(size);
    }

    public void setSize(int size) {
        if (size < MIN_SIZE || size > MAX_SIZE) {
            throw new IllegalArgumentException("Taille de Chaussure doit être entre " + MIN_SIZE + " et " + MAX_SIZE);
        }
        this.size.set(size);
    }

    @Override
    public String getSizeDisplay() {
        return String.valueOf(size.get());
    }

    public IntegerProperty sizeProperty() { return size; }
    public double getDiscountRate() { return DISCOUNT_RATE; }
}