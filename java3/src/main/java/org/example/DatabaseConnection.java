import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/gestion_voitures"; // Remplace par le nom de ta base de données
    private static final String USER = "system"; // Ton utilisateur MySQL
    private static final String PASSWORD = "admin"; // Ton mot de passe MySQL (vide si non défini)

    public static Connection connect() throws SQLException {
        try {
            // Charge le driver MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException | SQLException e) {
            throw new SQLException("Erreur de connexion à la base de données", e);
        }
    }
}
