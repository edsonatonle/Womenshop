package org.example.womenshop.controller;

import javafx.beans.property.SimpleStringProperty;
import org.example.womenshop.model.services.FinancialReport;
import org.example.womenshop.model.entities.Product;
import org.example.womenshop.model.entities.Clothing;
import org.example.womenshop.model.entities.Shoes;
import org.example.womenshop.model.entities.Accessory;
import org.example.womenshop.model.DAO.ProductDAO;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.binding.StringBinding;
import javafx.scene.layout.GridPane;

import java.net.URL;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.*;

public class ProductController implements Initializable {

    // --- FXML UI Components ---
    @FXML private TableView<Product> productTable;
    @FXML private ComboBox<String> categoryFilter;
    @FXML private ComboBox<String> sortOrder;

    // Labels financiers
    @FXML private Label capitalLabel;
    @FXML private Label incomesLabel;
    @FXML private Label costsLabel;
    @FXML private Label initialCapitalLabel; // Ajouté pour le capital initial

    @FXML private Button sellButton;
    @FXML private Button purchaseButton;
    @FXML private Button modifyButton;
    @FXML private Button deleteButton;
    @FXML private Button discountButton;
    @FXML private Button addProductButton;

    // --- Modèle & Listes de Données ---
    private final FinancialReport financialReport = FinancialReport.getInstance();
    private final ProductDAO productDAO = new ProductDAO(); // NOUVEAU DAO
    private final ObservableList<Product> masterProductList = FXCollections.observableArrayList();
    private FilteredList<Product> filteredData;

    private final NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(Locale.FRANCE);

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        initializeSampleData();

        setupProductTable();
        setupFilteringAndSorting();
        setupActionButtons();

        bindFinancialDisplay();
    }

    // ----------------------------------------------------------------------
    // INITIALISATION ET CONFIGURATION
    // ----------------------------------------------------------------------

    private void initializeSampleData() {
        // Chargement des données via le DAO
        List<Product> loadedProducts = productDAO.getAllProducts();
        masterProductList.addAll(loadedProducts);

        // Si la BDD est vide, nous revenons à l'ancienne méthode pour la démo
        if (masterProductList.isEmpty()) {
            System.out.println("Base de données vide. Chargement des données de démonstration.");
            masterProductList.addAll(
                    new Clothing("Dress 1", 70.00, 100.00, 38),
                    new Clothing("Dress 2", 90.00, 120.00, 42),
                    new Shoes("Shoe 1", 30.00, 50.00, 37),
                    new Shoes("Shoe 2", 50.00, 70.00, 39),
                    new Accessory("Accessory 1", 20.00, 30.00),
                    new Accessory("Accessory 2", 30.00, 40.00)
            );
        }

        // Initialiser la ComboBox des catégories
        categoryFilter.getItems().add("Toutes les catégories");
        categoryFilter.getItems().add(Clothing.class.getSimpleName());
        categoryFilter.getItems().add(Shoes.class.getSimpleName());
        categoryFilter.getItems().add(Accessory.class.getSimpleName());
        categoryFilter.getSelectionModel().selectFirst();
    }

    public void setupActionButtons() {
        sellButton.setOnAction(e -> handleSellAction());
        purchaseButton.setOnAction(e -> handlePurchaseAction());
        discountButton.setOnAction(e -> handleDiscountAction());
        modifyButton.setOnAction(e -> handleModifyAction());
        deleteButton.setOnAction(e -> handleDeleteAction());
    }

    // Ajoutez cette ligne dans setupActionButtons(): addProductButton.setOnAction(e -> handleAddProductAction());

    /**
     * Gère l'action "Ajouter un Produit" : Ouvre un dialogue de saisie (Create).
     */
    @FXML
    private void handleAddProductAction() {

        // --- Étape 1 : Choix du type de produit ---
        ChoiceDialog<String> typeDialog = new ChoiceDialog<>("Clothing", "Clothing", "Shoes", "Accessory");
        typeDialog.setTitle("Ajouter un Produit");
        typeDialog.setHeaderText("Sélectionnez le type de produit à ajouter :");
        Optional<String> typeResult = typeDialog.showAndWait();

        if (typeResult.isEmpty()) return;
        String productType = typeResult.get();

        // --- Étape 2 : Saisie des détails ---
        Dialog<Product> detailDialog = new Dialog<>();
        detailDialog.setTitle("Nouveau Produit (" + productType + ")");
        ButtonType saveButtonType = new ButtonType("Créer", ButtonBar.ButtonData.OK_DONE);
        detailDialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        TextField nameField = new TextField();
        TextField purchasePriceField = new TextField();
        TextField salePriceField = new TextField();
        TextField sizeField = new TextField();

        grid.add(new Label("Nom:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Prix d'Achat:"), 0, 1);
        grid.add(purchasePriceField, 1, 1);
        grid.add(new Label("Prix de Vente:"), 0, 2);
        grid.add(salePriceField, 1, 2);

        // Afficher le champ Taille uniquement si nécessaire
        if (productType.equals("Clothing") || productType.equals("Shoes")) {
            String sizeRange = productType.equals("Clothing") ? "(34-54)" : "(36-50)";
            grid.add(new Label("Taille " + sizeRange + ":"), 0, 3);
            grid.add(sizeField, 1, 3);
        }

        detailDialog.getDialogPane().setContent(grid);

        // --- Étape 3 : Traitement de la saisie ---
        detailDialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    String name = nameField.getText();
                    double purchasePrice = Double.parseDouble(purchasePriceField.getText());
                    double salePrice = Double.parseDouble(salePriceField.getText());

                    Product newProduct = switch (productType) {
                        case "Clothing" -> {
                            int size = Integer.parseInt(sizeField.getText());
                            yield new Clothing(name, purchasePrice, salePrice, size);
                        }
                        case "Shoes" -> {
                            int size = Integer.parseInt(sizeField.getText());
                            yield new Shoes(name, purchasePrice, salePrice, size);
                        }
                        case "Accessory" -> new Accessory(name, purchasePrice, salePrice);
                        default -> null; // Ne devrait pas arriver
                    };

                    return newProduct;

                } catch (NumberFormatException e) {
                    showAlert(Alert.AlertType.ERROR, "Erreur de Saisie", "Veuillez entrer des valeurs numériques valides pour les prix et la taille.");
                } catch (IllegalArgumentException e) {
                    showAlert(Alert.AlertType.ERROR, "Erreur de Validation", e.getMessage()); // Capture les validations du modèle
                } catch (Exception e) {
                    showAlert(Alert.AlertType.ERROR, "Erreur Inconnue", "Erreur lors de la création: " + e.getMessage());
                }
            }
            return null;
        });

        Optional<Product> finalResult = detailDialog.showAndWait();

        // --- Étape 4 : Sauvegarde dans le DAO et mise à jour de l'UI ---
        finalResult.ifPresent(product -> {
            try {
                productDAO.save(product); // Sauvegarde dans la DB
                masterProductList.add(product); // Ajout dans la liste observable (met à jour le tableau)
                showAlert(Alert.AlertType.INFORMATION, "Succès", product.getName() + " ajouté avec succès !");
            } catch (SQLException e) {
                showAlert(Alert.AlertType.ERROR, "Erreur de Base de Données", "Échec de l'enregistrement: " + e.getMessage());
            }
        });
    }

    private void setupProductTable() {
        TableColumn<Product, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Product, String> nameCol = new TableColumn<>("Nom");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Product, String> categoryCol = new TableColumn<>("Catégorie");
        categoryCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getClass().getSimpleName()));

        TableColumn<Product, String> sizeCol = new TableColumn<>("Taille");
        sizeCol.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getSizeDisplay()));

        TableColumn<Product, Integer> stockCol = new TableColumn<>("Stock");
        stockCol.setCellValueFactory(new PropertyValueFactory<>("stock"));

        TableColumn<Product, Double> priceCol = new TableColumn<>("Prix (Effectif)");
        priceCol.setCellFactory(tc -> new TableCell<Product, Double>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setText(null);
                    setStyle(null);
                } else {
                    Product product = getTableRow().getItem();
                    double effectivePrice = product.getEffectiveSellingPrice();
                    setText(currencyFormatter.format(effectivePrice));

                    if (product.getDiscountPrice() > 0.0) {
                        setStyle("-fx-font-weight: bold; -fx-text-fill: -danger-color;");
                    } else {
                        setStyle(null);
                    }
                }
            }
        });

        productTable.getColumns().addAll(idCol, nameCol, categoryCol, sizeCol, stockCol, priceCol);

        filteredData = new FilteredList<>(masterProductList, p -> true);
    }

    private void setupFilteringAndSorting() {
        categoryFilter.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            filteredData.setPredicate(product -> {
                if (newVal == null || "Toutes les catégories".equals(newVal)) {
                    return true;
                }
                return product.getClass().getSimpleName().equals(newVal);
            });
        });

        SortedList<Product> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(productTable.comparatorProperty());

        sortOrder.getItems().setAll("Prix (Croissant)", "Prix (Décroissant)");
        sortOrder.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            Comparator<Product> comparator = Comparator.comparing(Product::getEffectiveSellingPrice);
            if ("Prix (Décroissant)".equals(newVal)) {
                comparator = comparator.reversed();
            }
            productTable.setItems(sortedData.sorted(comparator));
        });

        productTable.setItems(sortedData);
    }

    private void bindFinancialDisplay() {
        // Current Capital
        capitalLabel.textProperty().bind(new StringBinding() {
            { bind(financialReport.currentCapitalProperty()); }
            @Override
            protected String computeValue() {
                return currencyFormatter.format(financialReport.getCurrentCapital());
            }
        });
        // Total Sales Revenue
        incomesLabel.textProperty().bind(new StringBinding() {
            { bind(financialReport.totalSalesRevenueProperty()); }
            @Override
            protected String computeValue() {
                return currencyFormatter.format(financialReport.totalSalesRevenueProperty().get());
            }
        });
        // Total Purchase Cost
        costsLabel.textProperty().bind(new StringBinding() {
            { bind(financialReport.totalPurchaseCostProperty()); }
            @Override
            protected String computeValue() {
                return currencyFormatter.format(financialReport.totalPurchaseCostProperty().get());
            }
        });
        // Initial Capital
        if (initialCapitalLabel != null) {
            initialCapitalLabel.textProperty().bind(new StringBinding() {
                { bind(financialReport.initialCapitalReadOnlyProperty()); }
                @Override
                protected String computeValue() {
                    return currencyFormatter.format(financialReport.initialCapitalReadOnlyProperty().get());
                }
            });
        }
    }

    // ----------------------------------------------------------------------
    // GESTION DES ACTIONS UTILISATEUR
    // ----------------------------------------------------------------------

    private void handleSellAction() {
        Product selectedProduct = productTable.getSelectionModel().getSelectedItem();
        if (selectedProduct == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Veuillez sélectionner un produit à vendre.");
            return;
        }

        Optional<Integer> result = showQuantityDialog("Vendre", "Quantité à vendre :", 1);
        if (result.isEmpty()) return;
        int quantity = result.get();

        try {
            selectedProduct.decreaseStock(quantity);

            double income = selectedProduct.getEffectiveSellingPrice() * quantity;
            financialReport.recordSale(income);

            productTable.refresh();
            showAlert(Alert.AlertType.INFORMATION, "Succès", quantity + " unité(s) de " + selectedProduct.getName() + " vendue(s) pour " + currencyFormatter.format(income) + ".");

        } catch (IllegalStateException | IllegalArgumentException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur de Vente", e.getMessage());
        }
    }

    private void handlePurchaseAction() {
        Product selectedProduct = productTable.getSelectionModel().getSelectedItem();
        if (selectedProduct == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Veuillez sélectionner un produit à acheter/approvisionner.");
            return;
        }

        Optional<Integer> result = showQuantityDialog("Acheter", "Quantité à acheter :", 1);
        if (result.isEmpty()) return;
        int quantity = result.get();

        double cost = selectedProduct.getPurchasePrice() * quantity;

        try {
            financialReport.recordPurchase(cost);

            selectedProduct.increaseStock(quantity);

            productTable.refresh();
            showAlert(Alert.AlertType.INFORMATION, "Succès", quantity + " unité(s) de " + selectedProduct.getName() + " achetée(s). Coût: " + currencyFormatter.format(cost) + ".");

        } catch (IllegalStateException | IllegalArgumentException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur d'Achat", e.getMessage());
        }
    }

    private void handleDiscountAction() {
        Product selectedProduct = productTable.getSelectionModel().getSelectedItem();
        if (selectedProduct == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Veuillez sélectionner un produit pour la réduction.");
            return;
        }

        if (selectedProduct.getDiscountPrice() > 0.0) {
            selectedProduct.setDiscountPrice(0.0);
            showAlert(Alert.AlertType.INFORMATION, "Réduction Stoppée",
                    selectedProduct.getName() + " est revenu au prix de vente normal.");
        } else {
            double discountRate = 0.0;

            if (selectedProduct instanceof Clothing clothing) {
                discountRate = clothing.getDiscountRate();
            } else if (selectedProduct instanceof Shoes shoes) {
                discountRate = shoes.getDiscountRate();
            } else if (selectedProduct instanceof Accessory accessory) {
                discountRate = accessory.getDiscountRate();
            }

            if (discountRate > 0) {
                double newDiscountPrice = selectedProduct.calculateDiscountPrice(discountRate);
                selectedProduct.setDiscountPrice(newDiscountPrice);
                showAlert(Alert.AlertType.INFORMATION, "Réduction Appliquée",
                        String.format("Réduction de %.0f%% appliquée sur %s. Nouveau prix: %s.",
                                discountRate * 100, selectedProduct.getName(), currencyFormatter.format(newDiscountPrice)));
            } else {
                showAlert(Alert.AlertType.WARNING, "Attention", "Ce type de produit n'a pas de règle de réduction définie.");
            }
        }

        productTable.refresh();
    }

    private void handleDeleteAction() {
        Product selectedProduct = productTable.getSelectionModel().getSelectedItem();
        if (selectedProduct == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Veuillez sélectionner un produit à supprimer.");
            return;
        }

        if (selectedProduct.getStock() > 0) {
            showAlert(Alert.AlertType.ERROR, "Erreur de Suppression",
                    "Product cannot be deleted: stock still available");
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION,
                "Êtes-vous sûr de vouloir supprimer " + selectedProduct.getName() + " ?",
                ButtonType.YES, ButtonType.NO);
        confirmAlert.setHeaderText("Confirmation de suppression (Stock est égal à 0)");
        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                masterProductList.remove(selectedProduct);
                showAlert(Alert.AlertType.INFORMATION, "Succès", selectedProduct.getName() + " a été supprimé.");
            }
        });
    }

    /**
     * CORRECTION DE L'ERREUR DE TYPE ICI : Utilisation de ButtonType pour le résultat du dialogue.
     */
    private void handleModifyAction() {
        Product selectedProduct = productTable.getSelectionModel().getSelectedItem();
        if (selectedProduct == null) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Veuillez sélectionner un produit à modifier.");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Modifier le Produit");
        dialog.setHeaderText("Modification de " + selectedProduct.getName() + " (ID: " + selectedProduct.getId() + ")");

        ButtonType saveButtonType = new ButtonType("Sauvegarder", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        TextField nameField = new TextField(selectedProduct.getName());
        TextField purchasePriceField = new TextField(String.valueOf(selectedProduct.getPurchasePrice()));
        TextField sizeField = null;

        grid.add(new Label("Nom:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Prix d'Achat: (Actuel: " + currencyFormatter.format(selectedProduct.getPurchasePrice()) + ")"), 0, 1);
        grid.add(purchasePriceField, 1, 1);

        if (selectedProduct instanceof Clothing clothing) {
            sizeField = new TextField(String.valueOf(clothing.sizeProperty().get()));
            grid.add(new Label("Taille Vêtement (" + Clothing.MIN_SIZE + "-" + Clothing.MAX_SIZE + "):"), 0, 2);
            grid.add(sizeField, 1, 2);
        } else if (selectedProduct instanceof Shoes shoes) {
            sizeField = new TextField(String.valueOf(shoes.sizeProperty().get()));
            grid.add(new Label("Taille Chaussure (" + Shoes.MIN_SIZE + "-" + Shoes.MAX_SIZE + "):"), 0, 2);
            grid.add(sizeField, 1, 2);
        }

        dialog.getDialogPane().setContent(grid);

        // Nouvelle gestion du résultat du dialogue : on récupère le ButtonType
        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent() && result.get() == saveButtonType) {
            try {
                // 1. Nom
                selectedProduct.setName(nameField.getText());

                // 2. Prix d'Achat
                double newPurchasePrice = Double.parseDouble(purchasePriceField.getText());
                selectedProduct.setPurchasePrice(newPurchasePrice);

                // 3. Taille
                if (sizeField != null) {
                    int newSize = Integer.parseInt(sizeField.getText());
                    if (selectedProduct instanceof Clothing clothing) {
                        clothing.setSize(newSize);
                    } else if (selectedProduct instanceof Shoes shoes) {
                        shoes.setSize(newSize);
                    }
                }

                productTable.refresh();
                showAlert(Alert.AlertType.INFORMATION, "Succès", "Le produit a été modifié.");
            } catch (NumberFormatException e) {
                showAlert(Alert.AlertType.ERROR, "Erreur de Saisie", "Veuillez entrer des valeurs numériques valides.");
            } catch (IllegalArgumentException e) {
                showAlert(Alert.AlertType.ERROR, "Erreur de Validation", e.getMessage());
            }
        }
    }


    // ----------------------------------------------------------------------
    // UTILITAIRES
    // ----------------------------------------------------------------------

    private Optional<Integer> showQuantityDialog(String title, String prompt, int initialValue) {
        TextInputDialog dialog = new TextInputDialog(String.valueOf(initialValue));
        dialog.setTitle(title);
        dialog.setHeaderText(null);
        dialog.setContentText(prompt);

        Optional<String> result = dialog.showAndWait();

        if (result.isPresent()) {
            try {
                int quantity = Integer.parseInt(result.get());
                if (quantity <= 0) {
                    showAlert(Alert.AlertType.ERROR, "Erreur de Saisie", "La quantité doit être supérieure à zéro.");
                    return Optional.empty();
                }
                return Optional.of(quantity);
            } catch (NumberFormatException e) {
                showAlert(Alert.AlertType.ERROR, "Erreur de Saisie", "Veuillez entrer un nombre entier valide.");
                return Optional.empty();
            }
        }
        return Optional.empty();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}