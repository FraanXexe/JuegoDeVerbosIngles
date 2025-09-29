package app.controllers;

import javafx.scene.control.Alert;
import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import java.io.IOException;

public class GameMenuController {

    @FXML private Button btnEnglishToSpanish;
    @FXML private Button btnBack;

    @FXML
    private void abrirJuegoInglesEspanol() {
        try {
            // Corregida la ruta del archivo FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/app/views/JuegoInglesEspanol.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Juego - Inglés a Español");
            stage.setScene(new Scene(root));
            stage.show();

            // Opcional: cerrar la ventana del menú
            // ((Stage) btnEnglishToSpanish.getScene().getWindow()).close();

        } catch (IOException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("No se pudo abrir el juego");
            alert.setContentText("Error al cargar la interfaz del juego Inglés a Español: " + e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    public void initialize() {
        // Eliminada la configuración duplicada del botón btnEnglishToSpanish
        // Solo configurar el botón de volver que no tiene onAction en el FXML
        btnBack.setOnAction(e -> volverAlMenu());
        System.out.println("GameMenuController inicializado");
    }

    // Este método se llama desde el FXML directamente
    @FXML
    public void abrirJuegoVerbosAzar() {
        System.out.println("Abriendo juego de verbos al azar...");
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/app/views/JuegoVerbosAzar.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Juego de Verbos al Azar");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("No se pudo abrir el juego");
            alert.setContentText("Error al cargar la interfaz del juego de Verbos al Azar: " + e.getMessage());
            alert.showAndWait();
        }
    }

    private void volverAlMenu() {
        try {
            Stage stage = (Stage) btnBack.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/app/views/menu.fxml"));
            stage.setScene(new Scene(loader.load()));
        } catch (IOException ex) {
            ex.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("No se pudo volver al menú");
            alert.setContentText("Error al cargar el menú principal: " + ex.getMessage());
            alert.showAndWait();
        }
    }
}