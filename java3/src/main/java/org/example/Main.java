import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.*;

public class GestionVoitures extends Application {

    private ObservableList<Voiture> voitureList = FXCollections.observableArrayList();
    private TableView<Voiture> voitureTable = new TableView<>();

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        // Crée les colonnes de la table
        TableColumn<Voiture, Integer> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(cellData -> cellData.getValue().idProperty().asObject());

        TableColumn<Voiture, String> marqueColumn = new TableColumn<>("Marque");
        marqueColumn.setCellValueFactory(cellData -> cellData.getValue().marqueProperty());

        TableColumn<Voiture, String> modeleColumn = new TableColumn<>("Modèle");
        modeleColumn.setCellValueFactory(cellData -> cellData.getValue().modeleProperty());

        TableColumn<Voiture, Integer> anneeColumn = new TableColumn<>("Année");
        anneeColumn.setCellValueFactory(cellData -> cellData.getValue().anneeProperty().asObject());

        voitureTable.getColumns().addAll(idColumn, marqueColumn, modeleColumn, anneeColumn);

        // Crée les boutons d'action
        Button addButton = new Button("Ajouter Voiture");
        addButton.setOnAction(event -> openAddCarWindow());

        Button editButton = new Button("Modifier Voiture");
        editButton.setOnAction(event -> openEditCarWindow());

        Button deleteButton = new Button("Supprimer Voiture");
        deleteButton.setOnAction(event -> deleteCar());

        // Crée la mise en page de l'interface
        VBox vbox = new VBox(voitureTable, addButton, editButton, deleteButton);
        Scene scene = new Scene(vbox, 600, 400);
        stage.setScene(scene);
        stage.setTitle("Gestion des Voitures");
        stage.show();

        // Charge les voitures depuis la base de données
        loadCars();
    }

    // Charge les voitures depuis la base de données
    private void loadCars() {
        voitureList.clear();
        try (Connection conn = DatabaseConnection.connect()) {
            String sql = "SELECT * FROM voitures";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                Voiture voiture = new Voiture(
                        rs.getInt("id"),
                        rs.getString("marque"),
                        rs.getString("modele"),
                        rs.getInt("annee")
                );
                voitureList.add(voiture);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        voitureTable.setItems(voitureList);
    }

    // Ouvre la fenêtre pour ajouter une nouvelle voiture
    private void openAddCarWindow() {
        TextField marqueField = new TextField();
        marqueField.setPromptText("Marque");
        TextField modeleField = new TextField();
        modeleField.setPromptText("Modèle");
        TextField anneeField = new TextField();
        anneeField.setPromptText("Année");

        Button addButton = new Button("Ajouter");
        addButton.setOnAction(event -> {
            String marque = marqueField.getText();
            String modele = modeleField.getText();
            int annee = Integer.parseInt(anneeField.getText());

            try (Connection conn = DatabaseConnection.connect()) {
                String sql = "INSERT INTO voitures (marque, modele, annee) VALUES (?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, marque);
                stmt.setString(2, modele);
                stmt.setInt(3, annee);
                stmt.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }

            loadCars();
        });

        VBox vbox = new VBox(marqueField, modeleField, anneeField, addButton);
        Scene scene = new Scene(vbox, 300, 200);
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.setTitle("Ajouter Voiture");
        stage.show();
    }

    // Ouvre la fenêtre pour modifier une voiture sélectionnée
    private void openEditCarWindow() {
        Voiture selectedCar = voitureTable.getSelectionModel().getSelectedItem();
        if (selectedCar != null) {
            TextField marqueField = new TextField(selectedCar.getMarque());
            TextField modeleField = new TextField(selectedCar.getModele());
            TextField anneeField = new TextField(String.valueOf(selectedCar.getAnnee()));

            Button updateButton = new Button("Mettre à jour");
            updateButton.setOnAction(event -> {
                String marque = marqueField.getText();
                String modele = modeleField.getText();
                int annee = Integer.parseInt(anneeField.getText());

                try (Connection conn = DatabaseConnection.connect()) {
                    String sql = "UPDATE voitures SET marque = ?, modele = ?, annee = ? WHERE id = ?";
                    PreparedStatement stmt = conn.prepareStatement(sql);
                    stmt.setString(1, marque);
                    stmt.setString(2, modele);
                    stmt.setInt(3, annee);
                    stmt.setInt(4, selectedCar.getId());
                    stmt.executeUpdate();
                } catch (SQLException e) {
                    e.printStackTrace();
                }

                loadCars();
            });

            VBox vbox = new VBox(marqueField, modeleField, anneeField, updateButton);
            Scene scene = new Scene(vbox, 300, 200);
            Stage stage = new Stage();
            stage.setScene(scene);
            stage.setTitle("Modifier Voiture");
            stage.show();
        } else {
            showAlert("Veuillez sélectionner une voiture à modifier.");
        }
    }

    // Supprime la voiture sélectionnée
    private void deleteCar() {
        Voiture selectedCar = voitureTable.getSelectionModel().getSelectedItem();
        if (selectedCar != null) {
            try (Connection conn = DatabaseConnection.connect()) {
                String sql = "DELETE FROM voitures WHERE id = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setInt(1, selectedCar.getId());
                stmt.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }

            loadCars();
        } else {
            showAlert("Veuillez sélectionner une voiture à supprimer.");
        }
    }

    // Affiche une alerte
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
