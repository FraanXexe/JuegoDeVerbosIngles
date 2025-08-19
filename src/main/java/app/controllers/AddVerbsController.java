package app.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class AddVerbsController {

    @FXML private TextField txtInfinitive;
    @FXML private TextField txtSimplePast;
    @FXML private TextField txtPastParticiple;
    @FXML private TextField txtSpanish;
    @FXML private TextField txtPronInfinitive;
    @FXML private TextField txtPronSimplePast;
    @FXML private TextField txtPronPastParticiple;

    // 🔹 Ahora es PUBLIC y con la ruta completa que me diste
    public static final String FILE_PATH = "E:\\Spring Boot\\game\\verbos.csv";
    private static final String EXCEL_PATH = "verbos.xlsx";

    @FXML
    private void guardarVerbo() {
        String infinitive = txtInfinitive.getText().trim();
        String simplePast = txtSimplePast.getText().trim();
        String pastParticiple = txtPastParticiple.getText().trim();
        String spanish = txtSpanish.getText().trim();
        String pronInf = txtPronInfinitive.getText().trim();
        String pronPast = txtPronSimplePast.getText().trim();
        String pronPart = txtPronPastParticiple.getText().trim();

        if (infinitive.isEmpty() || simplePast.isEmpty() || pastParticiple.isEmpty()
                || spanish.isEmpty() || pronInf.isEmpty() || pronPast.isEmpty() || pronPart.isEmpty()) {
            mostrarAlerta("Error", "Todos los campos son obligatorios.");
            return;
        }

        boolean guardado = guardarVerboEnArchivo(infinitive, simplePast, pastParticiple, spanish, pronInf, pronPast, pronPart, true);
        if (guardado) {
            guardarVerboEnExcel(infinitive, simplePast, pastParticiple, spanish, pronInf, pronPast, pronPart);
            mostrarAlerta("Éxito", "Verbo guardado correctamente.");
            limpiarCampos();
        } else {
            mostrarAlerta("Aviso", "El verbo ya existía y no se guardó.");
        }
    }

    public static boolean guardarVerboEnArchivo(String infinitive, String simplePast, String pastParticiple,
                                                String spanish, String pronInf, String pronPast, String pronPart,
                                                boolean mostrarConfirmacionDuplicado) {
        try {
            File file = new File(FILE_PATH);

            if (!file.exists()) {
                try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
                    bw.write("infinitive,simplePast,pastParticiple,spanish,pronInfinitive,pronSimplePast,pronPastParticiple");
                    bw.newLine();
                }
            }

            List<String> lineas = Files.readAllLines(Paths.get(FILE_PATH));
            boolean existe = lineas.stream()
                    .skip(1)
                    .anyMatch(l -> l.split(",")[0].equalsIgnoreCase(infinitive));

            if (existe && mostrarConfirmacionDuplicado) {
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                        "El verbo '" + infinitive + "' ya existe. ¿Deseas agregarlo igualmente?",
                        ButtonType.YES, ButtonType.NO);
                confirm.setTitle("Verbo duplicado");
                Optional<ButtonType> result = confirm.showAndWait();
                if (result.isEmpty() || result.get() == ButtonType.NO) {
                    return false;
                }
            } else if (existe && !mostrarConfirmacionDuplicado) {
                return false;
            }

            try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {
                bw.write(String.join(",", infinitive, simplePast, pastParticiple, spanish, pronInf, pronPast, pronPart));
                bw.newLine();
            }
            return true;

        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void guardarVerboEnExcel(String infinitive, String simplePast, String pastParticiple,
                                     String spanish, String pronInf, String pronPast, String pronPart) {
        try {
            File file = new File(EXCEL_PATH);
            Workbook workbook;
            Sheet sheet;

            if (file.exists()) {
                try (FileInputStream fis = new FileInputStream(file)) {
                    workbook = WorkbookFactory.create(fis);
                }
                sheet = workbook.getSheetAt(0);
            } else {
                workbook = new XSSFWorkbook();
                sheet = workbook.createSheet("Verbos");
                Row header = sheet.createRow(0);
                String[] titles = {"infinitive", "simplePast", "pastParticiple", "spanish",
                        "pronInfinitive", "pronSimplePast", "pronPastParticiple"};
                for (int i = 0; i < titles.length; i++) {
                    header.createCell(i).setCellValue(titles[i]);
                }
            }

            int lastRow = sheet.getLastRowNum();
            Row newRow = sheet.createRow(lastRow + 1);
            newRow.createCell(0).setCellValue(infinitive);
            newRow.createCell(1).setCellValue(simplePast);
            newRow.createCell(2).setCellValue(pastParticiple);
            newRow.createCell(3).setCellValue(spanish);
            newRow.createCell(4).setCellValue(pronInf);
            newRow.createCell(5).setCellValue(pronPast);
            newRow.createCell(6).setCellValue(pronPart);

            try (FileOutputStream fos = new FileOutputStream(file)) {
                workbook.write(fos);
            }
            workbook.close();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void limpiarCampos() {
        txtInfinitive.clear();
        txtSimplePast.clear();
        txtPastParticiple.clear();
        txtSpanish.clear();
        txtPronInfinitive.clear();
        txtPronSimplePast.clear();
        txtPronPastParticiple.clear();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, mensaje, ButtonType.OK);
        alert.setTitle(titulo);
        alert.showAndWait();
    }

    @FXML
    private void volverMenu() {
        Stage stage = (Stage) txtInfinitive.getScene().getWindow();
        stage.close();
    }
}
