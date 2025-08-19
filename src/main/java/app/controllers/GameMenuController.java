package app.controllers;

import javafx.fxml.FXML;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import java.io.IOException;

public class GameMenuController {

    // QUITAR btnRandomGame - no existe en el FXML
    @FXML private Button btnLast100Game;
    @FXML private Button btnEnglishToSpanish;
    @FXML private Button btnBack;

    @FXML
    public void initialize() {
        // Solo configurar los botones que SÍ tienen fx:id
        btnLast100Game.setOnAction(e -> iniciarUltimos100());
        btnEnglishToSpanish.setOnAction(e -> iniciarInglesEspanol());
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
        }
    }

    private void iniciarUltimos100() {
        System.out.println("Aquí iniciarías el juego con los últimos 100 verbos");
    }

    private void iniciarInglesEspanol() {
        System.out.println("Aquí iniciarías el juego Inglés -> Español");
    }

    private void volverAlMenu() {
        try {
            Stage stage = (Stage) btnBack.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/app/views/menu.fxml")); // Minúscula
            stage.setScene(new Scene(loader.load()));
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
}