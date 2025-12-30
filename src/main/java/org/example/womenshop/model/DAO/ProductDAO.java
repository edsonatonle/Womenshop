package org.example.womenshop.model.DAO;

import org.example.womenshop.model.entities.Product;
import org.example.womenshop.model.entities.Clothing;
import org.example.womenshop.model.entities.Shoes;
import org.example.womenshop.model.entities.Accessory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    /**
     * Récupère tous les produits de la base de données.
     * Cette méthode suppose une structure de base de données où les champs spécifiques
     * (comme 'size', 'product_type') permettent la reconstruction des sous-classes.
     */
    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        // Requête simplifiée supposant une seule table ou une vue agrégée pour tous les produits
        String SQL = "SELECT id, name, purchase_price, sale_price, stock, discount_price, product_type, size FROM products";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(SQL);
            rs = stmt.executeQuery();

            while (rs.next()) {
                String type = rs.getString("product_type");
                Product product = createProductFromResultSet(rs, type);

                if (product != null) {
                    products.add(product);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des produits : " + e.getMessage());
        } finally {
            DatabaseConnection.closeConnection(conn);
            // Dans une implémentation réelle, vous fermeriez aussi stmt et rs ici.
        }
        return products;
    }

    public void save(Product product) throws SQLException {
        // La requête doit inclure toutes les colonnes requises
        String SQL = "INSERT INTO products (id, name, purchase_price, sale_price, stock, discount_price, product_type, size) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.prepareStatement(SQL);

            // 1. Paramètres communs
            stmt.setString(1, product.getId());
            stmt.setString(2, product.getName());
            stmt.setDouble(3, product.getPurchasePrice());
            stmt.setDouble(4, product.getSalePrice());
            stmt.setInt(5, product.getStock());
            stmt.setDouble(6, product.getDiscountPrice());
            stmt.setString(7, product.getClass().getSimpleName()); // product_type

            // 2. Paramètre spécifique (Size)
            Integer sizeValue = null;
            if (product instanceof Clothing clothing) {
                sizeValue = Integer.valueOf(clothing.sizeProperty().get());
            } else if (product instanceof Shoes shoes) {
                sizeValue = Integer.valueOf(shoes.sizeProperty().get());
            }

            // Si sizeValue est null (Accessory), utiliser setNull pour la colonne size
            if (sizeValue != null) {
                stmt.setInt(8, sizeValue);
            } else {
                stmt.setNull(8, java.sql.Types.INTEGER);
            }

            stmt.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Erreur lors de l'enregistrement du produit : " + e.getMessage());
            throw e;
        } finally {
            // Assurez-vous de fermer les ressources dans une vraie application
            if (stmt != null) stmt.close();
            DatabaseConnection.closeConnection(conn);
        }
    }

    /**
     * Méthode utilitaire pour reconstruire l'objet Product à partir du ResultSet.
     */
    private Product createProductFromResultSet(ResultSet rs, String type) throws SQLException {
        String name = rs.getString("name");
        double purchasePrice = rs.getDouble("purchase_price");
        double salePrice = rs.getDouble("sale_price");
        int stock = rs.getInt("stock");
        double discountPrice = rs.getDouble("discount_price");

        Product product = switch (type) {
            case "Clothing" -> new Clothing(name, purchasePrice, salePrice, rs.getInt("size"));
            case "Shoes" -> new Shoes(name, purchasePrice, salePrice, rs.getInt("size"));
            case "Accessory" -> new Accessory(name, purchasePrice, salePrice);
            default -> {
                System.err.println("Type de produit inconnu : " + type);
                yield null;
            }
        };

        if (product != null) {
            // Mettre à jour les champs qui ne sont pas dans le constructeur (Stock, DiscountPrice)
            // Note: Une fois la persistance établie, l'ID serait géré via setID ou injection.
            product.setDiscountPrice(discountPrice);
            // La gestion du stock nécessite une méthode dans Product pour ignorer la vérification du constructeur (stock initial est 0)
            // Pour l'instant, nous faisons confiance aux données de la base.
        }
        return product;
    }

    // --- À IMPLÉMENTER POUR UNE APPLICATION COMPLÈTE ---

    // public void save(Product product) { ... }
    // public void update(Product product) { ... }
    // public void delete(String productId) { ... }
    // public void updateStock(String productId, int newStock) { ... }
}