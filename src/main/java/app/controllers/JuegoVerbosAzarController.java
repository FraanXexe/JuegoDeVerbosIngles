package app.controllers;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.layout.GridPane;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.stage.Modality;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ScrollPane;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.net.URL;
import java.util.*;

public class JuegoVerbosAzarController implements Initializable {

    @FXML private Label lblSpanish;
    @FXML private TextField tfInfinitive;
    @FXML private TextField tfSimplePast;
    @FXML private TextField tfPastParticiple;
    @FXML private Label lblPronInfinitive;
    @FXML private Label lblPronSimplePast;
    @FXML private Label lblPronPastParticiple;
    @FXML private Label lblSecondChance;
    @FXML private Button btnRendirse;
    @FXML private Button btnEnter;
    @FXML private Label lblCounters;
    @FXML private Label lblMessage;

    // Elementos para la configuración inicial
    @FXML private TextField tfVerbosAJugar;
    @FXML private Button btnAceptarVerbos;
    @FXML private Label lblProgreso;

    // Botón para ver verbos a estudiar (se agrega dinámicamente)
    private Button btnVerVerbosEstudiar;

    // Lista de verbos disponibles
    private List<Verbo> verbosOriginales;
    private List<Verbo> verbosParaJugar;
    private List<Verbo> verbosSegundaOportunidad;
    private List<String> verbosRendidos;
    // NUEVO: Para evitar repeticiones
    private Set<String> verbosYaJugados;

    private Verbo verboActual;
    private int verbosCompletados = 0;
    private int totalVerbosJuego = 0;
    private int verbosJugados = 0;
    private int currentFieldIndex = 0; // 0=infinitive, 1=simplePast, 2=pastParticiple
    private List<TextField> campos;
    private boolean esSegundoIntento = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        campos = Arrays.asList(tfInfinitive, tfSimplePast, tfPastParticiple);
        verbosParaJugar = new ArrayList<>();
        verbosSegundaOportunidad = new ArrayList<>();
        verbosRendidos = new ArrayList<>();
        verbosYaJugados = new HashSet<>(); // NUEVO

        initializeVerbos();
        setupEventHandlers();
        iniciarJuego();
    }

    private void initializeVerbos() {
        verbosOriginales = new ArrayList<>();
        cargarVerbosDesdeCSV();

        if (verbosOriginales.isEmpty()) {
            mostrarError("No se pudo cargar el archivo de verbos",
                    "Verifica que el archivo E:\\Spring Boot\\game\\verbos.csv existe y tiene el formato correcto.");
            return;
        }

        totalVerbosJuego = verbosOriginales.size();
        verbosParaJugar = new ArrayList<>(verbosOriginales);
        Collections.shuffle(verbosParaJugar);

        if (tfVerbosAJugar != null) {
            tfVerbosAJugar.setText(String.valueOf(totalVerbosJuego));
            configurarCampoVerbosAJugar();
        }
    }

    private void configurarCampoVerbosAJugar() {
        tfVerbosAJugar.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                tfVerbosAJugar.setText(newValue.replaceAll("[^\\d]", ""));
            }
            try {
                int valor = Integer.parseInt(tfVerbosAJugar.getText());
                if (valor < 1) {
                    tfVerbosAJugar.setText("1");
                } else if (valor > verbosOriginales.size()) {
                    tfVerbosAJugar.setText(String.valueOf(verbosOriginales.size()));
                }
            } catch (NumberFormatException e) {
                // Campo vacío, no hacer nada
            }
        });

        if (btnAceptarVerbos != null) {
            btnAceptarVerbos.setOnAction(e -> aplicarNuevaCantidadVerbos());
        }
    }

    private void aplicarNuevaCantidadVerbos() {
        try {
            int nuevaCantidad = Integer.parseInt(tfVerbosAJugar.getText());
            if (nuevaCantidad >= 1 && nuevaCantidad <= verbosOriginales.size()) {
                totalVerbosJuego = nuevaCantidad;

                List<Verbo> todosVerbos = new ArrayList<>(verbosOriginales);
                Collections.shuffle(todosVerbos);
                verbosParaJugar = new ArrayList<>(todosVerbos.subList(0, nuevaCantidad));

                // LIMPIAR todo para reiniciar correctamente
                verbosCompletados = 0;
                verbosJugados = 0;
                verbosRendidos.clear();
                verbosSegundaOportunidad.clear();
                verbosYaJugados.clear(); // NUEVO

                actualizarContadores();
                lblMessage.setText("Configuración actualizada: " + nuevaCantidad + " verbos para jugar.");

                System.out.println("DEBUG: Configurados " + nuevaCantidad + " verbos. Lista tiene: " + verbosParaJugar.size());
            }
        } catch (NumberFormatException e) {
            lblMessage.setText("Por favor ingresa un número válido.");
        }
    }

    private void cargarVerbosDesdeCSV() {
        String rutaArchivo = "E:\\Spring Boot\\game\\verbos.csv";

        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            String linea;
            boolean primeraLinea = true;

            while ((linea = br.readLine()) != null) {
                if (primeraLinea) {
                    primeraLinea = false;
                    if (linea.toLowerCase().contains("infinitive") ||
                            linea.toLowerCase().contains("simple") ||
                            linea.toLowerCase().contains("past")) {
                        continue;
                    }
                }

                String[] datos = linea.split(",");

                if (datos.length >= 7) {
                    String infinitive = datos[0].trim();
                    String simplePast = datos[1].trim();
                    String pastParticiple = datos[2].trim();
                    String spanish = datos[3].trim();
                    String pronInfinitive = datos[4].trim();
                    String pronSimplePast = datos[5].trim();
                    String pronPastParticiple = datos[6].trim();

                    if (!infinitive.isEmpty() && !spanish.isEmpty()) {
                        Verbo verbo = new Verbo(spanish, infinitive, simplePast, pastParticiple,
                                pronInfinitive, pronSimplePast, pronPastParticiple);
                        verbosOriginales.add(verbo);
                    }
                }
            }

            System.out.println("Verbos cargados: " + verbosOriginales.size());

        } catch (IOException e) {
            System.err.println("Error al leer el archivo CSV: " + e.getMessage());
            mostrarError("Error de archivo",
                    "No se pudo leer el archivo: " + rutaArchivo + "\n" +
                            "Error: " + e.getMessage());
        }
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void setupEventHandlers() {
        for (TextField campo : campos) {
            campo.setOnKeyPressed(this::handleKeyPressed);
            campo.focusedProperty().addListener((obs, oldFocus, newFocus) -> {
                if (!newFocus) {
                    validarCampoActual();
                }
            });
        }

        btnEnter.setOnAction(e -> avanzarSiguienteVerbo());
        btnEnter.setDisable(true);

        btnRendirse.setOnAction(e -> rendirse());

        Platform.runLater(() -> tfInfinitive.requestFocus());
    }

    private void handleKeyPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.RIGHT) {
            moverSiguienteCampo();
        } else if (event.getCode() == KeyCode.LEFT) {
            moverCampoAnterior();
        } else if (event.getCode() == KeyCode.ENTER) {
            if (!btnEnter.isDisabled()) {
                btnEnter.fire();
            }
        }
    }

    private void moverSiguienteCampo() {
        List<TextField> camposRequeridos = getCamposRequeridos();
        if (currentFieldIndex < camposRequeridos.size() - 1) {
            currentFieldIndex++;
            camposRequeridos.get(currentFieldIndex).requestFocus();
        } else {
            validarCampoActual();
        }
    }

    private void moverCampoAnterior() {
        if (currentFieldIndex > 0) {
            currentFieldIndex--;
            getCamposRequeridos().get(currentFieldIndex).requestFocus();
        }
    }

    private List<TextField> getCamposRequeridos() {
        if (verboActual == null) return campos;

        if (verboActual.esIgualEnTodasLasFormas()) {
            return Arrays.asList(tfInfinitive);
        } else if (verboActual.simplePastIgualPastParticiple()) {
            return Arrays.asList(tfInfinitive, tfSimplePast);
        } else {
            return campos;
        }
    }

    private void validarCampoActual() {
        if (verboActual == null) return;

        List<TextField> camposRequeridos = getCamposRequeridos();
        boolean todosCorrectos = true;

        // Validar infinitivo
        boolean infCorrect = tfInfinitive.getText().trim().equalsIgnoreCase(verboActual.infinitive);
        tfInfinitive.setStyle(infCorrect ? "-fx-background-color: #c8e6c9;" : "-fx-background-color: #ffcdd2;");
        if (!infCorrect) todosCorrectos = false;

        if (infCorrect && lblPronInfinitive.getText().isEmpty()) {
            lblPronInfinitive.setText(verboActual.pronInfinitive);
        }

        // Validar simple past si es requerido
        if (camposRequeridos.contains(tfSimplePast)) {
            boolean pastCorrect = tfSimplePast.getText().trim().equalsIgnoreCase(verboActual.simplePast);
            tfSimplePast.setStyle(pastCorrect ? "-fx-background-color: #c8e6c9;" : "-fx-background-color: #ffcdd2;");
            if (!pastCorrect) todosCorrectos = false;

            if (pastCorrect && lblPronSimplePast.getText().isEmpty()) {
                lblPronSimplePast.setText(verboActual.pronSimplePast);
            }
        } else {
            tfSimplePast.setStyle("-fx-background-color: #f5f5f5;");
            tfSimplePast.setDisable(true);
            if (infCorrect) lblPronSimplePast.setText("x");
        }

        // Validar past participle si es requerido
        if (camposRequeridos.contains(tfPastParticiple)) {
            boolean ppCorrect = tfPastParticiple.getText().trim().equalsIgnoreCase(verboActual.pastParticiple);
            tfPastParticiple.setStyle(ppCorrect ? "-fx-background-color: #c8e6c9;" : "-fx-background-color: #ffcdd2;");
            if (!ppCorrect) todosCorrectos = false;

            if (ppCorrect && lblPronPastParticiple.getText().isEmpty()) {
                lblPronPastParticiple.setText(verboActual.pronPastParticiple);
            }
        } else {
            tfPastParticiple.setStyle("-fx-background-color: #f5f5f5;");
            tfPastParticiple.setDisable(true);
            if (infCorrect && (verboActual.esIgualEnTodasLasFormas() || verboActual.simplePastIgualPastParticiple())) {
                lblPronPastParticiple.setText("x");
            }
        }

        btnEnter.setDisable(!todosCorrectos);
    }

    private void iniciarJuego() {
        if (verbosOriginales.isEmpty()) {
            lblMessage.setText("No hay verbos cargados. Verifica el archivo CSV.");
            return;
        }

        System.out.println("DEBUG - Verbos para jugar: " + verbosParaJugar.size() +
                ", Segunda oportunidad: " + verbosSegundaOportunidad.size() +
                ", Ya jugados: " + verbosYaJugados.size());

        // VERIFICAR si ya se jugaron todos los verbos principales
        if (verbosJugados >= totalVerbosJuego && verbosSegundaOportunidad.isEmpty()) {
            finalizarJuego();
            return;
        }

        // Elegir verbo - SOLO segunda oportunidad si no hemos terminado los principales
        if (!verbosSegundaOportunidad.isEmpty() && verbosJugados >= totalVerbosJuego) {
            // Solo segundas oportunidades cuando ya terminamos los principales
            verboActual = verbosSegundaOportunidad.remove(0);
            esSegundoIntento = true;
            lblSecondChance.setText("Segundo intento");
        } else if (!verbosParaJugar.isEmpty() && verbosJugados < totalVerbosJuego) {
            // VERIFICAR que el verbo no haya sido jugado ya
            Verbo candidato = null;
            boolean encontrado = false;

            for (int i = 0; i < verbosParaJugar.size(); i++) {
                candidato = verbosParaJugar.get(i);
                if (!verbosYaJugados.contains(candidato.spanish)) {
                    verbosParaJugar.remove(i);
                    encontrado = true;
                    break;
                }
            }

            if (!encontrado) {
                // Si todos los verbos restantes ya fueron jugados, finalizar
                finalizarJuego();
                return;
            }

            verboActual = candidato;
            verbosYaJugados.add(verboActual.spanish); // MARCAR como jugado
            esSegundoIntento = false;
            lblSecondChance.setText("");
            verbosJugados++; // INCREMENTAR solo para verbos principales
        } else {
            finalizarJuego();
            return;
        }

        System.out.println("DEBUG - Verbo elegido: " + verboActual.spanish + " | Jugados: " + verbosJugados + "/" + totalVerbosJuego);

        mostrarVerboActual();
        limpiarCampos();
        btnEnter.setDisable(true);
        lblMessage.setText("");

        // ACTUALIZAR CONTADORES DESPUÉS de seleccionar el verbo pero ANTES de incrementar
        actualizarContadores();

        Platform.runLater(() -> {
            tfInfinitive.requestFocus();
            currentFieldIndex = 0;
        });
    }

    private void mostrarVerboActual() {
        lblSpanish.setText(verboActual.spanish);

        tfSimplePast.setDisable(false);
        tfPastParticiple.setDisable(false);

        if (verboActual.esIgualEnTodasLasFormas()) {
            tfSimplePast.setText("(igual que infinitivo)");
            tfPastParticiple.setText("(igual que infinitivo)");
            tfSimplePast.setDisable(true);
            tfPastParticiple.setDisable(true);
        } else if (verboActual.simplePastIgualPastParticiple()) {
            tfPastParticiple.setText("(igual que simple past)");
            tfPastParticiple.setDisable(true);
        }
    }

    private void limpiarCampos() {
        tfInfinitive.clear();
        if (!tfSimplePast.isDisabled()) {
            tfSimplePast.clear();
        }
        if (!tfPastParticiple.isDisabled()) {
            tfPastParticiple.clear();
        }

        for (TextField campo : campos) {
            campo.setStyle("");
        }

        lblPronInfinitive.setText("");
        lblPronSimplePast.setText("");
        lblPronPastParticiple.setText("");
    }

    private void avanzarSiguienteVerbo() {
        if (btnEnter.isDisabled()) return;

        verbosCompletados++;

        if (esSegundoIntento && verbosRendidos.contains(verboActual.spanish)) {
            verbosRendidos.remove(verboActual.spanish);
            System.out.println("DEBUG - Removido de rendidos (segunda oportunidad exitosa): " + verboActual.spanish + ". Total rendidos: " + verbosRendidos.size());
        }

        mostrarTodasLasPronunciaciones();

        lblMessage.setText("¡Correcto! Presiona Enter para continuar al siguiente verbo.");
        btnEnter.setText("Siguiente verbo");

        btnEnter.setOnAction(e -> continuarSiguienteVerbo());
    }

    private void continuarSiguienteVerbo() {
        btnEnter.setText("Enter (Avanzar si es correcto)");
        btnEnter.setOnAction(e -> avanzarSiguienteVerbo());

        btnRendirse.setDisable(false);

        iniciarJuego();
    }

    private void mostrarTodasLasPronunciaciones() {
        if (lblPronInfinitive.getText().isEmpty()) {
            lblPronInfinitive.setText(verboActual.pronInfinitive);
        }
        if (lblPronSimplePast.getText().isEmpty()) {
            lblPronSimplePast.setText(verboActual.esIgualEnTodasLasFormas() ? "x" : verboActual.pronSimplePast);
        }
        if (lblPronPastParticiple.getText().isEmpty()) {
            lblPronPastParticiple.setText((verboActual.esIgualEnTodasLasFormas() || verboActual.simplePastIgualPastParticiple()) ? "x" : verboActual.pronPastParticiple);
        }
    }

    private void rendirse() {
        if (verboActual == null) return;

        btnRendirse.setDisable(true);

        if (!esSegundoIntento) {
            verbosRendidos.add(verboActual.spanish);
            System.out.println("DEBUG - Agregado a rendidos: " + verboActual.spanish + ". Total rendidos: " + verbosRendidos.size());

            verbosSegundaOportunidad.add(verboActual);
            System.out.println("DEBUG - Agregado a segunda oportunidad: " + verboActual.spanish);
        } else {
            System.out.println("DEBUG - Segundo intento fallido para: " + verboActual.spanish + ". Ya estaba en rendidos.");
        }

        // Mostrar respuestas correctas
        tfInfinitive.setText(verboActual.infinitive + " /");
        tfInfinitive.setStyle("-fx-background-color: #fff3e0;");

        if (!verboActual.esIgualEnTodasLasFormas()) {
            tfSimplePast.setText(verboActual.simplePast + " /");
            tfSimplePast.setStyle("-fx-background-color: #fff3e0;");
            tfSimplePast.setDisable(false);
        }

        if (!verboActual.simplePastIgualPastParticiple() && !verboActual.esIgualEnTodasLasFormas()) {
            tfPastParticiple.setText(verboActual.pastParticiple + " /");
            tfPastParticiple.setStyle("-fx-background-color: #fff3e0;");
            tfPastParticiple.setDisable(false);
        }

        // Mostrar pronunciaciones
        lblPronInfinitive.setText(verboActual.pronInfinitive);
        lblPronSimplePast.setText(verboActual.esIgualEnTodasLasFormas() ? "x" : verboActual.pronSimplePast);
        lblPronPastParticiple.setText((verboActual.esIgualEnTodasLasFormas() || verboActual.simplePastIgualPastParticiple()) ? "x" : verboActual.pronPastParticiple);

        lblMessage.setText("Verbo agregado a tu lista de estudio. Presiona Enter para continuar.");
        btnEnter.setText("Siguiente verbo");
        btnEnter.setDisable(false);
        btnEnter.setOnAction(e -> continuarSiguienteVerbo());

        actualizarContadores();
    }

    private void actualizarContadores() {
        int porEstudiar = verbosRendidos.size();

        // USAR verbosJugados para mostrar el progreso correctamente
        if (lblProgreso != null) {
            lblProgreso.setText("Verbos " + verbosJugados + "/" + totalVerbosJuego);
        }
        lblCounters.setText("Completados: " + verbosCompletados + "    |    Por estudiar: " + porEstudiar);

        System.out.println("DEBUG - Jugados: " + verbosJugados + ", Total: " + totalVerbosJuego + ", Completados: " + verbosCompletados);
    }

    private void finalizarJuego() {
        System.out.println("DEBUG - Finalizando juego. Verbos rendidos: " + verbosRendidos.size());

        String mensaje = "¡Juego completado! " + verbosCompletados + " verbos acertados.";
        lblMessage.setText(mensaje);

        // LIMPIAR la etiqueta de "Segundo intento"
        lblSecondChance.setText("");

        // Cambiar botones
        btnEnter.setText("Volver a jugar");
        btnEnter.setDisable(false);
        btnEnter.setOnAction(e -> reiniciarJuego());

        // CORRECCIÓN: Usar setManaged(false) para que no ocupe espacio
        btnRendirse.setVisible(false);
        btnRendirse.setManaged(false);

        // Crear y mostrar botón "Ver verbos a estudiar" SOLO si hay verbos rendidos
        if (!verbosRendidos.isEmpty()) {
            crearBotonVerVerbosEstudiar();
        }

        // Ocultar campos de entrada
        for (TextField campo : campos) {
            campo.setVisible(false);
        }

        // Ocultar tabla de pronunciaciones
        if (lblPronInfinitive.getParent() != null) {
            lblPronInfinitive.getParent().setVisible(false);
        }

        // TEXTO CENTRADO para el final del juego
        lblSpanish.setText("¡Completado!");
        // Remover la configuración de alignment CSS ya que el FXML lo maneja
        lblSpanish.setStyle("-fx-font-weight: bold; -fx-text-fill: #2e7d32; -fx-font-size: 20px;");

        if (lblProgreso != null) {
            lblProgreso.setText("Verbos " + totalVerbosJuego + "/" + totalVerbosJuego);
        }
    }

    private void crearBotonVerVerbosEstudiar() {
        if (btnVerVerbosEstudiar == null) {
            btnVerVerbosEstudiar = new Button("Ver verbos a estudiar (" + verbosRendidos.size() + ")");
            btnVerVerbosEstudiar.setStyle("-fx-background-color: #d32f2f; -fx-text-fill: white; -fx-font-weight: bold;");
            btnVerVerbosEstudiar.setOnAction(e -> mostrarVentanaVerbosEstudiar());

            // Agregar el botón al layout principal (VBox) - CENTRADO
            if (lblMessage.getParent() instanceof VBox) {
                VBox parent = (VBox) lblMessage.getParent();
                // Crear un HBox para centrar el botón
                HBox contenedorBoton = new HBox();
                contenedorBoton.setAlignment(Pos.CENTER);
                contenedorBoton.getChildren().add(btnVerVerbosEstudiar);

                // Insertar el contenedor después de los otros botones
                int indexBotones = -1;
                for (int i = 0; i < parent.getChildren().size(); i++) {
                    if (parent.getChildren().get(i) instanceof HBox) {
                        HBox hbox = (HBox) parent.getChildren().get(i);
                        // Buscar el HBox que contiene los botones
                        if (hbox.getChildren().contains(btnEnter)) {
                            indexBotones = i;
                            break;
                        }
                    }
                }

                if (indexBotones >= 0) {
                    parent.getChildren().add(indexBotones + 1, contenedorBoton);
                } else {
                    parent.getChildren().add(contenedorBoton);
                }
            }
        }
        btnVerVerbosEstudiar.setVisible(true);
        btnVerVerbosEstudiar.setText("Ver verbos a estudiar (" + verbosRendidos.size() + ")");
    }

    private void mostrarVentanaVerbosEstudiar() {
        Stage ventanaVerbos = new Stage();
        ventanaVerbos.setTitle("Verbos por Estudiar");
        ventanaVerbos.initModality(Modality.APPLICATION_MODAL);

        VBox contenedor = new VBox(10);
        contenedor.setPadding(new Insets(20));

        Label titulo = new Label("VERBOS QUE NECESITAS ESTUDIAR (" + verbosRendidos.size() + ")");
        titulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #d32f2f;");

        // Crear tabla con los verbos
        GridPane tablaVerbos = new GridPane();
        tablaVerbos.setHgap(20);
        tablaVerbos.setVgap(8);
        tablaVerbos.setStyle("-fx-padding: 15; -fx-border-color: #d32f2f; -fx-border-width: 2; -fx-border-radius: 8;");

        // Headers
        Label headerEspanol = new Label("Español");
        headerEspanol.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        Label headerInfinitive = new Label("Infinitive");
        headerInfinitive.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        Label headerSimplePast = new Label("Simple Past");
        headerSimplePast.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        Label headerPastParticiple = new Label("Past Participle");
        headerPastParticiple.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        tablaVerbos.add(headerEspanol, 0, 0);
        tablaVerbos.add(headerInfinitive, 1, 0);
        tablaVerbos.add(headerSimplePast, 2, 0);
        tablaVerbos.add(headerPastParticiple, 3, 0);

        // Agregar los verbos rendidos
        int fila = 1;
        for (String verboEspanol : verbosRendidos) {
            // Buscar el verbo completo en verbosOriginales
            Verbo verboCompleto = null;
            for (Verbo v : verbosOriginales) {
                if (v.spanish.equals(verboEspanol)) {
                    verboCompleto = v;
                    break;
                }
            }

            if (verboCompleto != null) {
                Label lblEspanol = new Label(verboCompleto.spanish);
                lblEspanol.setStyle("-fx-font-weight: bold; -fx-text-fill: #d32f2f;");

                Label lblInfinitive = new Label(verboCompleto.infinitive);
                Label lblSimplePast = new Label(verboCompleto.simplePast);
                Label lblPastParticiple = new Label(verboCompleto.pastParticiple);

                tablaVerbos.add(lblEspanol, 0, fila);
                tablaVerbos.add(lblInfinitive, 1, fila);
                tablaVerbos.add(lblSimplePast, 2, fila);
                tablaVerbos.add(lblPastParticiple, 3, fila);

                fila++;
            }
        }

        // ScrollPane para manejar muchos verbos
        ScrollPane scrollPane = new ScrollPane(tablaVerbos);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(400);

        Button btnCerrar = new Button("Cerrar");
        btnCerrar.setStyle("-fx-background-color: #1976d2; -fx-text-fill: white;");
        btnCerrar.setOnAction(e -> ventanaVerbos.close());

        contenedor.getChildren().addAll(titulo, scrollPane, btnCerrar);

        Scene escena = new Scene(contenedor, 600, 500);
        ventanaVerbos.setScene(escena);
        ventanaVerbos.showAndWait();
    }

    private void reiniciarJuego() {
        // Ocultar botón de verbos a estudiar si existe
        if (btnVerVerbosEstudiar != null) {
            btnVerVerbosEstudiar.setVisible(false);
        }

        // Restaurar visibilidad de campos
        for (TextField campo : campos) {
            campo.setVisible(true);
        }

        // CORRECCIÓN: Restaurar both visible y managed
        btnRendirse.setVisible(true);
        btnRendirse.setManaged(true);

        // Mostrar la tabla de pronunciaciones nuevamente
        if (lblPronInfinitive.getParent() != null) {
            lblPronInfinitive.getParent().setVisible(true);
        }

        // Reiniciar contadores y listas
        verbosCompletados = 0;
        verbosJugados = 0;
        verbosRendidos.clear();
        verbosSegundaOportunidad.clear();
        verbosYaJugados.clear(); // NUEVO

        // Restaurar lista de verbos con la cantidad configurada
        aplicarNuevaCantidadVerbos();

        // Limpiar campos y etiquetas
        limpiarCampos();
        lblSpanish.setText("");
        lblSpanish.setStyle("-fx-font-weight:bold; -fx-alignment: center;"); // Restaurar estilo original
        lblSecondChance.setText("");
        lblMessage.setText("¡Nuevo juego iniciado!");

        // Restaurar botón Enter
        btnEnter.setText("Enter (Avanzar si es correcto)");
        btnEnter.setOnAction(e -> avanzarSiguienteVerbo());
        btnEnter.setDisable(true);

        // Iniciar nuevo juego
        iniciarJuego();
    }

    // Clase interna para representar verbos
    private static class Verbo {
        String spanish, infinitive, simplePast, pastParticiple;
        String pronInfinitive, pronSimplePast, pronPastParticiple;

        public Verbo(String spanish, String infinitive, String simplePast, String pastParticiple,
                     String pronInfinitive, String pronSimplePast, String pronPastParticiple) {
            this.spanish = spanish;
            this.infinitive = infinitive;
            this.simplePast = simplePast;
            this.pastParticiple = pastParticiple;
            this.pronInfinitive = pronInfinitive;
            this.pronSimplePast = pronSimplePast;
            this.pronPastParticiple = pronPastParticiple;
        }

        boolean esIgualEnTodasLasFormas() {
            return infinitive.equals(simplePast) && simplePast.equals(pastParticiple);
        }

        boolean simplePastIgualPastParticiple() {
            return simplePast.equals(pastParticiple) && !esIgualEnTodasLasFormas();
        }
    }
}