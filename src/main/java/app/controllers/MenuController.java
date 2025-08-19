package app.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.apache.poi.ss.usermodel.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import javafx.scene.Parent;


public class MenuController {

    @FXML private Button btnAddVerbs;
    @FXML private Button btnPlay;
    @FXML private Button btnExit;
    @FXML private Button btnImportExcel;

    @FXML
    private void initialize() {
        btnAddVerbs.setOnAction(e -> openAddVerbs());
        btnExit.setOnAction(e -> System.exit(0));
        btnImportExcel.setOnAction(e -> importarDesdeExcel());
    }


    @FXML
    public void abrirMenuJuegos() {
        try {
            System.out.println("Intentando cargar GameMenu.fxml...");
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/app/views/GameMenu.fxml"));
            Parent root = loader.load();
            System.out.println("FXML cargado exitosamente");

            Stage stage = (Stage) btnPlay.getScene().getWindow();
            stage.setScene(new Scene(root));
            System.out.println("Ventana cambiada exitosamente");
        } catch (javafx.fxml.LoadException le) {
            System.err.println("LoadException detectado:");
            System.err.println("Mensaje: " + le.getMessage());
            System.err.println("Causa: " + le.getCause());

            // Imprimir stack trace completo
            le.printStackTrace();

            // Si hay una causa, imprimir su stack trace también
            if (le.getCause() != null) {
                System.err.println("CAUSA COMPLETA:");
                le.getCause().printStackTrace();
            }
        } catch (Exception e) {
            System.err.println("Otro tipo de error:");
            e.printStackTrace();
        }
    }

    private void openAddVerbs() {
        try {
            Stage stage = (Stage) btnAddVerbs.getScene().getWindow();
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/app/views/add_verbs.fxml"));
            javafx.scene.Scene scene = new javafx.scene.Scene(loader.load());
            stage.setScene(scene);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void importarDesdeExcel() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleccionar archivo Excel");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Archivos Excel", "*.xlsx", "*.xls"));
        File file = fileChooser.showOpenDialog(btnImportExcel.getScene().getWindow());

        if (file == null) {
            return;
        }

        int importados = 0;
        int duplicados = 0;

        try (FileInputStream fis = new FileInputStream(file);
             Workbook workbook = WorkbookFactory.create(fis)) {

            Sheet sheet = workbook.getSheetAt(0);
            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue; // Saltar cabecera

                String infinitive = getCellValue(row.getCell(0));
                String simplePast = getCellValue(row.getCell(1));
                String pastParticiple = getCellValue(row.getCell(2));
                String spanish = getCellValue(row.getCell(3));
                String pronInf = getCellValue(row.getCell(4));
                String pronPast = getCellValue(row.getCell(5));
                String pronPart = getCellValue(row.getCell(6));

                if (infinitive.isEmpty() || simplePast.isEmpty() || pastParticiple.isEmpty()
                        || spanish.isEmpty() || pronInf.isEmpty() || pronPast.isEmpty() || pronPart.isEmpty()) {
                    continue; // Saltar filas incompletas
                }

                boolean guardado = AddVerbsController.guardarVerboEnArchivo(
                        infinitive, simplePast, pastParticiple, spanish, pronInf, pronPast, pronPart, false
                );

                if (guardado) {
                    importados++;
                } else {
                    duplicados++;
                }
            }

            mostrarAlerta("Importación completada",
                    "Verbos importados: " + importados + "\nDuplicados ignorados: " + duplicados);

        } catch (Exception ex) {
            ex.printStackTrace();
            mostrarAlerta("Error", "No se pudo importar el archivo.");
        }
    }

    private String getCellValue(Cell cell) {
        if (cell == null) return "";
        return cell.getCellType() == CellType.NUMERIC
                ? String.valueOf(cell.getNumericCellValue())
                : cell.getStringCellValue().trim();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    @FXML
    private void abrirAdministradorVerbos() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/app/views/verbs_manager.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();
            stage.setTitle("Administrador de Verbos");
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
