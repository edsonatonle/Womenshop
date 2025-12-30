package org.example.womenshop.model.services;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.DoubleBinding;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;

public class FinancialReport {

    // Capital initial fixe (Req 3.1)
    private static final double INITIAL_CAPITAL = 30000.00;

    // Données accumulées (Req 10.2, 10.3)
    private final DoubleProperty totalSalesRevenue;
    private final DoubleProperty totalPurchaseCost;

    // Données calculées (en lecture seule)
    private final DoubleBinding currentCapitalBinding; // Type corrigé
    private final ReadOnlyDoubleProperty initialCapitalReadOnly;

    // Singleton Pattern
    private static final FinancialReport INSTANCE = new FinancialReport();

    public static FinancialReport getInstance() {
        return INSTANCE;
    }

    private FinancialReport() {
        this.totalSalesRevenue = new SimpleDoubleProperty(0.0);
        this.totalPurchaseCost = new SimpleDoubleProperty(0.0);
        this.initialCapitalReadOnly = new SimpleDoubleProperty(INITIAL_CAPITAL);

        // Correction de l'erreur 'asObject' : Assignation directe du DoubleBinding.
        // Current capital = Initial capital + Total sales revenue - Total purchase cost (Req 10.4)
        this.currentCapitalBinding = (DoubleBinding) Bindings.subtract(totalSalesRevenue, totalPurchaseCost)
                .add(INITIAL_CAPITAL);
    }

    // --- MÉTHODES DE TRANSACTION ---

    public void recordSale(double incomeAmount) {
        if (incomeAmount < 0) throw new IllegalArgumentException("Le revenu ne peut être négatif.");
        this.totalSalesRevenue.set(this.totalSalesRevenue.get() + incomeAmount);
    }

    public void recordPurchase(double costAmount) {
        if (costAmount < 0) throw new IllegalArgumentException("Le coût ne peut être négatif.");

        // Vérification du budget (Req 11.5)
        if (costAmount > this.currentCapitalBinding.get()) {
            throw new IllegalStateException("Insufficient budget");
        }
        this.totalPurchaseCost.set(this.totalPurchaseCost.get() + costAmount);
    }

    // --- GETTERS (PROPERTIES pour JavaFX Bindings) ---

    // Retourne le DoubleBinding, qui est une implémentation de ReadOnlyDoubleProperty
    public DoubleBinding currentCapitalProperty() {
        return currentCapitalBinding;
    }

    public DoubleProperty totalSalesRevenueProperty() { return totalSalesRevenue; }
    public DoubleProperty totalPurchaseCostProperty() { return totalPurchaseCost; }
    public ReadOnlyDoubleProperty initialCapitalReadOnlyProperty() { return initialCapitalReadOnly; }

    // Getters simples
    public double getCurrentCapital() { return currentCapitalBinding.get(); }
}