package app.controllers;

import app.models.Verb;
import app.utils.CSVUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;


import java.io.IOException;
import java.util.Optional;

public class VerbsManagerController {

    @FXML
    private TableView<Verb> verbsTable;

    @FXML private TableColumn<Verb, String> colInfinitive;
    @FXML private TableColumn<Verb, String> colSimplePast;
    @FXML private TableColumn<Verb, String> colPastParticiple;
    @FXML private TableColumn<Verb, String> colSpanish;
    @FXML private TableColumn<Verb, String> colPronInf;
    @FXML private TableColumn<Verb, String> colPronPast;
    @FXML private TableColumn<Verb, String> colPronPart;

    private ObservableList<Verb> verbList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Columnas existentes...
        colInfinitive.setCellValueFactory(new PropertyValueFactory<>("infinitive"));
        colSimplePast.setCellValueFactory(new PropertyValueFactory<>("simplePast"));
        colPastParticiple.setCellValueFactory(new PropertyValueFactory<>("pastParticiple"));
        colSpanish.setCellValueFactory(new PropertyValueFactory<>("spanish"));
        colPronInf.setCellValueFactory(new PropertyValueFactory<>("pronInfinitive"));
        colPronPast.setCellValueFactory(new PropertyValueFactory<>("pronSimplePast"));
        colPronPart.setCellValueFactory(new PropertyValueFactory<>("pronPastParticiple"));
        // Cargar datos
        verbList.addAll(CSVUtils.leerVerbosDesdeCSV());

        System.out.println("Verbos cargados: " + verbList.size());
        if (!verbList.isEmpty()) {
            Verb primer = verbList.get(0);
            System.out.println("Primer verbo completo:");
            System.out.println("  Infinitive: '" + primer.getInfinitive() + "'");
            System.out.println("  SimplePast: '" + primer.getSimplePast() + "'");
            System.out.println("  PastParticiple: '" + primer.getPastParticiple() + "'");
            System.out.println("  Spanish: '" + primer.getSpanish() + "'");
            System.out.println("  PronInfinitive: '" + primer.getPronInfinitive() + "'");
            System.out.println("  PronSimplePast: '" + primer.getPronSimplePast() + "'");
            System.out.println("  PronPastParticiple: '" + primer.getPronPastParticiple() + "'");
        }
        verbsTable.setItems(verbList);
    }

    @FXML
    private void editVerb() {
        Verb selected = verbsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            mostrarAlerta("Selecciona un verbo para editar.");
            return;
        }

        // Campos existentes
        String nuevoInfinitive = pedirTexto("Editar verbo", "Infinitive:", selected.getInfinitive());
        if (nuevoInfinitive == null) return;

        String nuevoPast = pedirTexto("Editar verbo", "Simple Past:", selected.getSimplePast());
        if (nuevoPast == null) return;

        String nuevoParticiple = pedirTexto("Editar verbo", "Past Participle:", selected.getPastParticiple());
        if (nuevoParticiple == null) return;

        String nuevoSpanish = pedirTexto("Editar verbo", "Spanish:", selected.getSpanish());
        if (nuevoSpanish == null) return;

        // AGREGAR campos de pronunciación:
        String nuevoPronInf = pedirTexto("Editar verbo", "Pronunciación Infinitive:", selected.getPronInfinitive());
        if (nuevoPronInf == null) return;

        String nuevoPronPast = pedirTexto("Editar verbo", "Pronunciación Simple Past:", selected.getPronSimplePast());
        if (nuevoPronPast == null) return;

        String nuevoPronPart = pedirTexto("Editar verbo", "Pronunciación Past Participle:", selected.getPronPastParticiple());
        if (nuevoPronPart == null) return;

        // Actualizar objeto
        selected.setInfinitive(nuevoInfinitive);
        selected.setSimplePast(nuevoPast);
        selected.setPastParticiple(nuevoParticiple);
        selected.setSpanish(nuevoSpanish);
        selected.setPronInfinitive(nuevoPronInf);
        selected.setPronSimplePast(nuevoPronPast);
        selected.setPronPastParticiple(nuevoPronPart);

        verbsTable.refresh();
        guardarCambios();
    }

    @FXML
    private void deleteVerb() {
        Verb selected = verbsTable.getSelectionModel().getSelectedItem(); // <-- CAMBIAR
        if (selected == null) {
            mostrarAlerta("Selecciona un verbo para eliminar.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Seguro que quieres eliminar este verbo?", ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> result = confirm.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.YES) {
            verbList.remove(selected);
            guardarCambios();
        }
    }

    private void guardarCambios() {
        try {
            CSVUtils.guardarVerbosEnCSV(verbList);
        } catch (IOException e) {
            mostrarAlerta("Error guardando cambios: " + e.getMessage());
        }
    }

    private void mostrarAlerta(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING, mensaje, ButtonType.OK);
        alert.showAndWait();
    }

    private String pedirTexto(String titulo, String etiqueta, String valorInicial) {
        TextInputDialog dialog = new TextInputDialog(valorInicial);
        dialog.setTitle(titulo);
        dialog.setHeaderText(etiqueta);
        dialog.setContentText(null);

        Optional<String> result = dialog.showAndWait();
        return result.orElse(null);
    }
}