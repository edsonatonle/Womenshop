package org.example.womenshop.model.entities;

import javafx.beans.property.*;

public abstract class Product {

    private final StringProperty id;
    private final StringProperty name;
    private final DoubleProperty purchasePrice;
    private final DoubleProperty salePrice;
    private final DoubleProperty discountPrice;
    private final IntegerProperty stock;

    private static int nextId = 1;

    public Product(String name, double purchasePrice, double salePrice) {
        // Validation des prix à la création
        if (salePrice <= 0 || purchasePrice < 0) {
            throw new IllegalArgumentException("Prix de vente ne peut être négatif ou nul, et prix d'achat ne peut être négatif.");
        }
        if (purchasePrice > salePrice) {
            throw new IllegalArgumentException("Le prix d'achat ne peut être supérieur au prix de vente.");
        }

        this.id = new SimpleStringProperty(String.format("%s-%04d", this.getClass().getSimpleName().substring(0, 1), nextId++));
        this.name = new SimpleStringProperty(name);
        this.purchasePrice = new SimpleDoubleProperty(purchasePrice);
        this.salePrice = new SimpleDoubleProperty(salePrice);

        this.discountPrice = new SimpleDoubleProperty(0.0);
        this.stock = new SimpleIntegerProperty(0);
    }

    // --- LOGIQUE MÉTIER PRINCIPALE ---

    public double getEffectiveSellingPrice() {
        if (discountPrice.get() > 0.0) {
            return discountPrice.get();
        } else {
            return salePrice.get();
        }
    }

    public double calculateDiscountPrice(double percentage) {
        return salePrice.get() * (1.0 - percentage);
    }

    public abstract String getSizeDisplay();

    // --- ACTIONS SUR LE STOCK ---

    public void increaseStock(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("La quantité d'achat doit être positive.");
        this.stock.set(this.stock.get() + quantity);
    }

    public void decreaseStock(int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("La quantité de vente doit être positive.");
        if (this.stock.get() < quantity) throw new IllegalStateException("Stock insuffisant. Vente annulée.");
        this.stock.set(this.stock.get() - quantity);
    }

    // --- GETTERS (PROPERTIES) ---

    public StringProperty idProperty() { return id; }
    public StringProperty nameProperty() { return name; }
    public DoubleProperty purchasePriceProperty() { return purchasePrice; }
    public DoubleProperty salePriceProperty() { return salePrice; }
    public DoubleProperty discountPriceProperty() { return discountPrice; }
    public IntegerProperty stockProperty() { return stock; }

    public String getId() { return id.get(); }
    public String getName() { return name.get(); }
    public double getPurchasePrice() { return purchasePrice.get(); }
    public double getSalePrice() { return salePrice.get(); }
    public double getDiscountPrice() { return discountPrice.get(); }
    public int getStock() { return stock.get(); }

    // --- SETTERS (Pour l'édition) ---

    public void setName(String name) { this.name.set(name); }

    public void setPurchasePrice(double price) {
        if (price < 0) throw new IllegalArgumentException("Prix d'achat ne peut pas être négatif.");
        if (price > this.salePrice.get()) throw new IllegalArgumentException("Prix d'achat ne peut être > prix de vente.");
        this.purchasePrice.set(price);
    }

    public void setDiscountPrice(double price) {
        if (price < 0) throw new IllegalArgumentException("Le prix de réduction ne peut être négatif.");
        this.discountPrice.set(price);
    }
}