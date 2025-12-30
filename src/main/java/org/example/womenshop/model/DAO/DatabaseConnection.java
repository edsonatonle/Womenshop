package org.example.womenshop.model.DAO;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    // --- Configuration de la Base de Données ---
    private static final String URL = "jdbc:mysql://localhost:3306/womenshop_db";
    private static final String USER = "root";
    private static final String PASSWORD = "ajoutez votre mot de passe";

    /**
     * Ouvre une nouvelle connexion à la base de données.
     * @return L'objet Connection.
     * @throws SQLException Si la connexion échoue.
     */
    public static Connection getConnection() throws SQLException {
        try {
            // Optionnel : Charger explicitement le driver (moins nécessaire avec les versions modernes de JDBC)
            // Class.forName("com.mysql.cj.jdbc.Driver");

            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            System.err.println("Erreur de connexion à la base de données : " + e.getMessage());
            throw e;
        }
    }

    /**
     * Ferme l'objet Connection, Statement et ResultSet.
     * @param conn La connexion à fermer.
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("Erreur lors de la fermeture de la connexion : " + e.getMessage());
            }
        }
    }
}