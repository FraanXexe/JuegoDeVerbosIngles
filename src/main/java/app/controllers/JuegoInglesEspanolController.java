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
import java.util.stream.Collectors;

public class JuegoInglesEspanolController implements Initializable {

    @FXML private Label lblEnglish;
    @FXML private TextField tfSpanish;
    @FXML private Label lblSecondChance;
    @FXML private Button btnRendirse;
    @FXML private Button btnEnter;
    @FXML private Label lblCounters;
    @FXML private Label lblMessage;

    // Elementos para la configuración inicial
    @FXML private TextField tfVerbosAJugar;
    @FXML private Button btnAceptarVerbos;
    @FXML private Button btnRangoVerbos;
    @FXML private Label lblProgreso;
    private Button btnVerVerbosEstudiar;

    // Lista de verbos disponibles
    private List<VerboIngEsp> verbosOriginales;
    private List<VerboIngEsp> verbosParaJugar;
    private List<VerboIngEsp> verbosSegundaOportunidad;
    private Set<String> verbosRendidos;
    private Set<String> verbosYaJugados;

    // Variables para manejar rangos
    private int rangoMinimo = 1;
    private int rangoMaximo = -1;
    private boolean usandoRango = false;

    private VerboIngEsp verboActual;
    private int verbosCompletados = 0;
    private int totalVerbosJuego = 0;
    private int verbosJugadosOriginales = 0;
    private boolean esSegundoIntento = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        verbosParaJugar = new ArrayList<>();
        verbosSegundaOportunidad = new ArrayList<>();
        verbosRendidos = new HashSet<>();
        verbosYaJugados = new HashSet<>();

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

        rangoMaximo = verbosOriginales.size();
        totalVerbosJuego = verbosOriginales.size();
        verbosParaJugar = new ArrayList<>(verbosOriginales);
        Collections.shuffle(verbosParaJugar);
        if (tfVerbosAJugar != null) {
            tfVerbosAJugar.setText(String.valueOf(totalVerbosJuego));
            configurarCampoVerbosAJugar();
        }

        if (btnRangoVerbos != null) {
            btnRangoVerbos.setOnAction(e -> toggleRangoVerbos());
            actualizarEstadoInterfazRango();
        }
    }

    private void toggleRangoVerbos() {
        if (usandoRango) {
            cancelarRango();
        } else {
            mostrarVentanaRangoVerbos();
        }
    }

    private void cancelarRango() {
        rangoMinimo = 1;
        rangoMaximo = verbosOriginales.size();
        usandoRango = false;

        verbosCompletados = 0;
        verbosJugadosOriginales = 0;
        verbosRendidos.clear();
        verbosSegundaOportunidad.clear();
        verbosYaJugados.clear();

        totalVerbosJuego = verbosOriginales.size();
        verbosParaJugar = new ArrayList<>(verbosOriginales);
        Collections.shuffle(verbosParaJugar);

        if (tfVerbosAJugar != null) {
            tfVerbosAJugar.setText(String.valueOf(totalVerbosJuego));
        }

        limpiarCampos();
        lblEnglish.setText("");
        lblSecondChance.setText("");
        btnEnter.setDisable(true);

        tfSpanish.setVisible(true);
        btnRendirse.setVisible(true);
        btnRendirse.setManaged(true);
        if (btnVerVerbosEstudiar != null) {
            btnVerVerbosEstudiar.setVisible(false);
        }

        actualizarEstadoInterfazRango();
        actualizarContadores();
        lblMessage.setText("Rango cancelado. Jugando con todos los verbos (" + verbosOriginales.size() + "). ¡Empezamos!");
        Platform.runLater(() -> {
            iniciarJuego();
        });
    }

    private void actualizarEstadoInterfazRango() {
        if (usandoRango) {
            btnRangoVerbos.setText("Cancelar Rango");
            btnRangoVerbos.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-font-weight: bold;");

            tfVerbosAJugar.setDisable(true);
            btnAceptarVerbos.setDisable(true);

            tfVerbosAJugar.setStyle("-fx-background-color: #f5f5f5; -fx-opacity: 0.6;");
            btnAceptarVerbos.setStyle("-fx-background-color: #bdbdbd; -fx-text-fill: #757575; -fx-opacity: 0.6;");
        } else {
            btnRangoVerbos.setText("Rango de verbos");
            btnRangoVerbos.setStyle("-fx-background-color: #ff9800; -fx-text-fill: white; -fx-font-weight: bold;");

            tfVerbosAJugar.setDisable(false);
            btnAceptarVerbos.setDisable(false);

            tfVerbosAJugar.setStyle("");
            btnAceptarVerbos.setStyle("");
        }
    }

    private void mostrarVentanaRangoVerbos() {
        Stage ventanaRango = new Stage();
        ventanaRango.setTitle("Seleccionar Rango de Verbos");
        ventanaRango.initModality(Modality.APPLICATION_MODAL);

        VBox contenedor = new VBox(15);
        contenedor.setPadding(new Insets(25));
        contenedor.setAlignment(Pos.CENTER);
        Label titulo = new Label("SELECCIONAR RANGO DE VERBOS");
        titulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1976d2;");
        Label infoActual = new Label("Actualmente tienes " + verbosOriginales.size() + " verbos en total");
        infoActual.setStyle("-fx-font-size: 14px; -fx-text-fill: #666;");
        HBox contenedorMinimo = new HBox(10);
        contenedorMinimo.setAlignment(Pos.CENTER);
        Label lblMinimo = new Label("Rango mínimo:");
        lblMinimo.setStyle("-fx-font-weight: bold;");
        TextField tfRangoMinimo = new TextField();
        tfRangoMinimo.setPromptText("1");
        tfRangoMinimo.setPrefWidth(80);
        tfRangoMinimo.setText(String.valueOf(rangoMinimo));
        contenedorMinimo.getChildren().addAll(lblMinimo, tfRangoMinimo);

        HBox contenedorMaximo = new HBox(10);
        contenedorMaximo.setAlignment(Pos.CENTER);
        Label lblMaximo = new Label("Rango máximo:");
        lblMaximo.setStyle("-fx-font-weight: bold;");
        TextField tfRangoMaximo = new TextField();
        tfRangoMaximo.setPromptText(String.valueOf(verbosOriginales.size()));
        tfRangoMaximo.setPrefWidth(80);
        tfRangoMaximo.setText(String.valueOf(rangoMaximo));
        contenedorMaximo.getChildren().addAll(lblMaximo, tfRangoMaximo);

        Label lblInfoRango = new Label("");
        lblInfoRango.setStyle("-fx-text-fill: #666; -fx-font-size: 12px;");
        configurarValidacionRango(tfRangoMinimo, tfRangoMaximo, lblInfoRango);

        HBox contenedorBotones = new HBox(15);
        contenedorBotones.setAlignment(Pos.CENTER);

        Button btnAceptar = new Button("Aceptar");
        btnAceptar.setStyle("-fx-background-color: #4caf50; -fx-text-fill: white; -fx-font-weight: bold;");
        btnAceptar.setOnAction(e -> {
            if (aplicarRangoVerbos(tfRangoMinimo, tfRangoMaximo)) {
                ventanaRango.close();
            }
        });
        Button btnCancelar = new Button("Cancelar");
        btnCancelar.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
        btnCancelar.setOnAction(e -> ventanaRango.close());

        Button btnUsarTodos = new Button("Usar todos los verbos");
        btnUsarTodos.setStyle("-fx-background-color: #ff9800; -fx-text-fill: white;");
        btnUsarTodos.setOnAction(e -> {
            cancelarRango();
            ventanaRango.close();
        });
        contenedorBotones.getChildren().addAll(btnAceptar, btnCancelar, btnUsarTodos);
        contenedor.getChildren().addAll(titulo, infoActual, contenedorMinimo, contenedorMaximo, lblInfoRango, contenedorBotones);

        Scene escena = new Scene(contenedor, 400, 300);
        ventanaRango.setScene(escena);
        ventanaRango.showAndWait();
    }

    private void configurarValidacionRango(TextField tfMinimo, TextField tfMaximo, Label lblInfo) {
        tfMinimo.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                tfMinimo.setText(newValue.replaceAll("[^\\d]", ""));
                return;
            }

            try {
                if (!newValue.isEmpty()) {
                    int valor = Integer.parseInt(newValue);
                    if (valor < 1) {
                        tfMinimo.setText("1");
                    } else if (valor > verbosOriginales.size()) {
                        tfMinimo.setText(String.valueOf(verbosOriginales.size()));
                    }
                }
                actualizarInfoRango(tfMinimo, tfMaximo, lblInfo);
            } catch (NumberFormatException e) {
                // Campo vacío o inválido
            }
        });
        tfMaximo.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                tfMaximo.setText(newValue.replaceAll("[^\\d]", ""));
                return;
            }

            try {
                if (!newValue.isEmpty()) {
                    int valor = Integer.parseInt(newValue);
                    if (valor < 1) {
                        tfMaximo.setText("1");
                    } else if (valor > verbosOriginales.size()) {
                        tfMaximo.setText(String.valueOf(verbosOriginales.size()));
                    }
                }
                actualizarInfoRango(tfMinimo, tfMaximo, lblInfo);
            } catch (NumberFormatException e) {
                // Campo vacío o inválido
            }
        });
        actualizarInfoRango(tfMinimo, tfMaximo, lblInfo);
    }

    private void actualizarInfoRango(TextField tfMinimo, TextField tfMaximo, Label lblInfo) {
        try {
            String textoMin = tfMinimo.getText();
            String textoMax = tfMaximo.getText();

            if (textoMin.isEmpty() || textoMax.isEmpty()) {
                lblInfo.setText("Por favor completa ambos campos");
                return;
            }

            int min = Integer.parseInt(textoMin);
            int max = Integer.parseInt(textoMax);

            if (min > max) {
                lblInfo.setText("El rango mínimo no puede ser mayor que el máximo");
                lblInfo.setStyle("-fx-text-fill: #f44336; -fx-font-size: 12px;");
            } else {
                int cantidadVerbos = max - min + 1;
                lblInfo.setText("Se usarán " + cantidadVerbos + " verbos (del " + min + " al " + max + ")");
                lblInfo.setStyle("-fx-text-fill: #4caf50; -fx-font-size: 12px;");
            }
        } catch (NumberFormatException e) {
            lblInfo.setText("Por favor ingresa números válidos");
            lblInfo.setStyle("-fx-text-fill: #f44336; -fx-font-size: 12px;");
        }
    }

    private boolean aplicarRangoVerbos(TextField tfMinimo, TextField tfMaximo) {
        try {
            String textoMin = tfMinimo.getText();
            String textoMax = tfMaximo.getText();

            if (textoMin.isEmpty() || textoMax.isEmpty()) {
                mostrarError("Campos incompletos", "Por favor completa ambos campos del rango.");
                return false;
            }

            int min = Integer.parseInt(textoMin);
            int max = Integer.parseInt(textoMax);

            if (min > max) {
                mostrarError("Rango inválido", "El rango mínimo no puede ser mayor que el máximo.");
                return false;
            }

            if (min < 1 || max > verbosOriginales.size()) {
                mostrarError("Rango fuera de límites",
                        "El rango debe estar entre 1 y " + verbosOriginales.size());
                return false;
            }

            rangoMinimo = min;
            rangoMaximo = max;
            usandoRango = true;

            List<VerboIngEsp> verbosEnRango = new ArrayList<>(
                    verbosOriginales.subList(min - 1, max)
            );
            totalVerbosJuego = verbosEnRango.size();
            verbosParaJugar = new ArrayList<>(verbosEnRango);
            Collections.shuffle(verbosParaJugar);

            if (tfVerbosAJugar != null) {
                tfVerbosAJugar.setText(String.valueOf(totalVerbosJuego));
            }

            verbosCompletados = 0;
            verbosJugadosOriginales = 0;
            verbosRendidos.clear();
            verbosSegundaOportunidad.clear();
            verbosYaJugados.clear();

            actualizarEstadoInterfazRango();
            actualizarContadores();
            lblMessage.setText("Configuración actualizada: usando verbos del " + min + " al " + max + " (" + totalVerbosJuego + " verbos total)");
            Platform.runLater(() -> {
                iniciarJuego();
            });
            return true;

        } catch (NumberFormatException e) {
            mostrarError("Números inválidos", "Por favor ingresa números válidos en ambos campos.");
            return false;
        }
    }

    private void configurarCampoVerbosAJugar() {
        tfVerbosAJugar.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                tfVerbosAJugar.setText(newValue.replaceAll("[^\\d]", ""));
            }
            try {
                int valor = Integer.parseInt(tfVerbosAJugar.getText());
                int maxPermitido = usandoRango ? (rangoMaximo - rangoMinimo + 1) : verbosOriginales.size();

                if (valor < 1) {
                    tfVerbosAJugar.setText("1");
                } else if (valor > maxPermitido) {
                    tfVerbosAJugar.setText(String.valueOf(maxPermitido));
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
            List<VerboIngEsp> listaBase;
            if (usandoRango) {
                listaBase = new ArrayList<>(verbosOriginales.subList(rangoMinimo - 1, rangoMaximo));
                if (nuevaCantidad > listaBase.size()) {
                    nuevaCantidad = listaBase.size();
                    tfVerbosAJugar.setText(String.valueOf(nuevaCantidad));
                }
            } else {
                listaBase = new ArrayList<>(verbosOriginales);
                if (nuevaCantidad > listaBase.size()) {
                    nuevaCantidad = listaBase.size();
                    tfVerbosAJugar.setText(String.valueOf(nuevaCantidad));
                }
            }

            if (nuevaCantidad >= 1) {
                totalVerbosJuego = nuevaCantidad;
                Collections.shuffle(listaBase);
                verbosParaJugar = new ArrayList<>(listaBase.subList(0, nuevaCantidad));

                verbosCompletados = 0;
                verbosJugadosOriginales = 0;
                verbosRendidos.clear();
                verbosSegundaOportunidad.clear();
                verbosYaJugados.clear();

                limpiarCampos();
                lblEnglish.setText("");
                lblSecondChance.setText("");
                btnEnter.setDisable(true);

                actualizarContadores();
                String mensaje = "Configuración actualizada: " + nuevaCantidad + " verbos para jugar";
                if (usandoRango) {
                    mensaje += " (del rango " + rangoMinimo + "-" + rangoMaximo + ")";
                }
                lblMessage.setText(mensaje + ". ¡Listo para empezar!");
                Platform.runLater(() -> {
                    iniciarJuego();
                });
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
                if (datos.length >= 5) {
                    String infinitive = datos[0].trim();
                    String spanish = datos[3].trim();
                    String pronunciation = datos[4].trim();

                    if (!infinitive.isEmpty() && !spanish.isEmpty()) {
                        VerboIngEsp verbo = new VerboIngEsp(infinitive, spanish, pronunciation);
                        verbosOriginales.add(verbo);
                    }
                }
            }

            System.out.println("Verbos cargados para Inglés-Español: " + verbosOriginales.size());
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
        tfSpanish.setOnKeyPressed(this::handleKeyPressed);

        btnEnter.setOnAction(e -> avanzarSiguienteVerbo());
        btnEnter.setDisable(true);

        btnRendirse.setOnAction(e -> rendirse());

        Platform.runLater(() -> tfSpanish.requestFocus());
    }

    private void handleKeyPressed(KeyEvent event) {
        if (verboActual == null) return;

        // Validar la respuesta del usuario al presionar Enter
        if (event.getCode() == KeyCode.ENTER) {
            String respuestaUsuario = tfSpanish.getText().trim().toLowerCase();
            boolean esCorrecta = false;

            for (String traduccion : verboActual.getTraduccionesValidas()) {
                if (respuestaUsuario.equalsIgnoreCase(traduccion.trim())) {
                    esCorrecta = true;
                    break;
                }
            }

            if (esCorrecta) {
                tfSpanish.setStyle("-fx-background-color: #c8e6c9;");
                btnEnter.setDisable(false);
                btnEnter.fire();
            } else {
                tfSpanish.setStyle("-fx-background-color: #ffcdd2;");
                btnEnter.setDisable(true);
            }
        }
    }

    // CORREGIDO: Función iniciarJuego más clara
    private void iniciarJuego() {
        if (verbosOriginales.isEmpty()) {
            lblMessage.setText("No hay verbos cargados. Verifica el archivo CSV.");
            return;
        }

        // Solo finalizar cuando hayamos jugado todos los verbos originales Y no queden de segunda oportunidad
        if (verbosJugadosOriginales >= totalVerbosJuego && verbosSegundaOportunidad.isEmpty()) {
            finalizarJuego();
            return;
        }

        // Si hay verbos de segunda oportunidad y ya jugamos todos los originales
        if (!verbosSegundaOportunidad.isEmpty() && verbosJugadosOriginales >= totalVerbosJuego) {
            verboActual = verbosSegundaOportunidad.remove(0);
            esSegundoIntento = true;
            lblSecondChance.setText("Segundo intento");
        } else if (!verbosParaJugar.isEmpty() && verbosJugadosOriginales < totalVerbosJuego) {
            VerboIngEsp candidato = null;
            boolean encontrado = false;

            for (int i = 0; i < verbosParaJugar.size(); i++) {
                candidato = verbosParaJugar.get(i);
                if (!verbosYaJugados.contains(candidato.english)) {
                    verbosParaJugar.remove(i);
                    encontrado = true;
                    break;
                }
            }

            if (!encontrado) {
                finalizarJuego();
                return;
            }

            verboActual = candidato;
            verbosYaJugados.add(verboActual.english);
            esSegundoIntento = false;
            lblSecondChance.setText("");
            // CORREGIDO: Solo incrementar DESPUÉS de obtener el verbo pero ANTES de mostrarlo
            verbosJugadosOriginales++;
        } else {
            finalizarJuego();
            return;
        }

        mostrarVerboActual();
        limpiarCampos();
        btnEnter.setDisable(true);
        lblMessage.setText("");

        // CORREGIDO: Actualizar contadores DESPUÉS de incrementar verbosJugadosOriginales
        actualizarContadores();
        Platform.runLater(() -> {
            tfSpanish.requestFocus();
        });
    }

    private void mostrarVerboActual() {
        String textoVerbo = verboActual.english;
        if (verboActual.pronunciation != null && !verboActual.pronunciation.isEmpty()) {
            textoVerbo += "\n" + verboActual.pronunciation;
        }
        lblEnglish.setText(textoVerbo);
    }

    private void limpiarCampos() {
        tfSpanish.clear();
        tfSpanish.setStyle("");
    }

    private void avanzarSiguienteVerbo() {
        if (btnEnter.isDisabled()) return;

        verbosCompletados++;

        lblMessage.setText("¡Correcto! Las traducciones válidas son: " +
                String.join(", ", verboActual.getTraduccionesValidas()) +
                ". Presiona Enter para continuar.");
        btnEnter.setText("Siguiente verbo");

        btnEnter.setOnAction(e -> continuarSiguienteVerbo());
    }

    private void continuarSiguienteVerbo() {
        btnEnter.setText("Enter (Avanzar si es correcto)");
        btnEnter.setOnAction(e -> avanzarSiguienteVerbo());

        btnRendirse.setDisable(false);

        iniciarJuego();
    }

    private void rendirse() {
        if (verboActual == null) return;
        btnRendirse.setDisable(true);

        if (!esSegundoIntento) {
            verbosRendidos.add(verboActual.english);
            verbosSegundaOportunidad.add(verboActual);
        }

        // Mostrar respuesta correcta
        tfSpanish.setText(String.join(" / ", verboActual.getTraduccionesValidas()));
        tfSpanish.setStyle("-fx-background-color: #fff3e0;");

        lblMessage.setText("Las traducciones correctas son: " +
                String.join(" / ", verboActual.getTraduccionesValidas()) +
                ". Verbo agregado a tu lista de estudio.");
        btnEnter.setText("Siguiente verbo");
        btnEnter.setDisable(false);
        btnEnter.setOnAction(e -> continuarSiguienteVerbo());

        actualizarContadores();
    }

    private void actualizarContadores() {
        int porEstudiar = verbosRendidos.size();
        if (lblProgreso != null) {
            lblProgreso.setText("Verbos " + verbosJugadosOriginales + "/" + totalVerbosJuego);
        }
        lblCounters.setText("Completados: " + verbosCompletados + "    |    Por estudiar: " + porEstudiar);
    }

    private void finalizarJuego() {
        String mensaje = "¡Juego completado! " + verbosCompletados + " verbos acertados.";
        lblMessage.setText(mensaje);

        lblSecondChance.setText("");

        btnEnter.setText("Volver a jugar");
        btnEnter.setDisable(false);
        btnEnter.setOnAction(e -> reiniciarJuego());

        btnRendirse.setText("Salir del juego");
        btnRendirse.setStyle("-fx-background-color: #ff9800; -fx-text-fill: white; -fx-font-weight: bold;");
        btnRendirse.setVisible(true);
        btnRendirse.setManaged(true);
        btnRendirse.setOnAction(e -> salirDelJuego());

        if (!verbosRendidos.isEmpty()) {
            crearBotonVerVerbosEstudiar();
        }

        tfSpanish.setVisible(false);

        lblEnglish.setText("¡FIN!");
        lblEnglish.setStyle("-fx-font-weight: bold; -fx-text-fill: #2e7d32; -fx-font-size: 20px;");
        if (lblProgreso != null) {
            lblProgreso.setText("Verbos " + totalVerbosJuego + "/" + totalVerbosJuego);
        }
    }

    private void salirDelJuego() {
        try {
            // Obtener el stage actual
            Stage currentStage = (Stage) btnRendirse.getScene().getWindow();

            // Cargar la vista del menú principal
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource("/app/views/Menu.fxml")
            );
            javafx.scene.Parent root = loader.load();

            // Crear nueva escena y establecerla
            javafx.scene.Scene scene = new javafx.scene.Scene(root);
            currentStage.setScene(scene);
            currentStage.setTitle("Menú Principal - Juego de Verbos");
            currentStage.centerOnScreen();

            System.out.println("Regresando al menú principal...");

        } catch (Exception e) {
            System.err.println("Error al cargar el menú principal: " + e.getMessage());
            e.printStackTrace();
            // Como fallback, cerrar la aplicación
            Platform.exit();
        }
    }

    private void crearBotonVerVerbosEstudiar() {
        if (btnVerVerbosEstudiar == null) {
            btnVerVerbosEstudiar = new Button("Ver verbos a estudiar (" + verbosRendidos.size() + ")");
            btnVerVerbosEstudiar.setStyle("-fx-background-color: #d32f2f; -fx-text-fill: white; -fx-font-weight: bold;");
            btnVerVerbosEstudiar.setOnAction(e -> mostrarVentanaVerbosEstudiar());

            if (lblMessage.getParent() instanceof VBox) {
                VBox parent = (VBox) lblMessage.getParent();
                HBox contenedorBoton = new HBox();
                contenedorBoton.setAlignment(Pos.CENTER);
                contenedorBoton.getChildren().add(btnVerVerbosEstudiar);

                int indexBotones = -1;
                for (int i = 0; i < parent.getChildren().size(); i++) {
                    if (parent.getChildren().get(i) instanceof HBox) {
                        HBox hbox = (HBox) parent.getChildren().get(i);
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
        GridPane tablaVerbos = new GridPane();
        tablaVerbos.setHgap(20);
        tablaVerbos.setVgap(8);
        tablaVerbos.setStyle("-fx-padding: 15; -fx-border-color: #d32f2f; -fx-border-width: 2; -fx-border-radius: 8;");

        // Headers
        Label headerIngles = new Label("Inglés");
        headerIngles.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        Label headerEspanol = new Label("Español");
        headerEspanol.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

        tablaVerbos.add(headerIngles, 0, 0);
        tablaVerbos.add(headerEspanol, 1, 0);

        int fila = 1;
        for (String verboIngles : verbosRendidos) {
            VerboIngEsp verboCompleto = null;
            for (VerboIngEsp v : verbosOriginales) {
                if (v.english.equals(verboIngles)) {
                    verboCompleto = v;
                    break;
                }
            }

            if (verboCompleto != null) {
                String textoIngles = verboCompleto.english;
                if (verboCompleto.pronunciation != null && !verboCompleto.pronunciation.isEmpty()) {
                    textoIngles += " (" + verboCompleto.pronunciation + ")";
                }

                Label lblIngles = new Label(textoIngles);
                lblIngles.setStyle("-fx-font-weight: bold; -fx-text-fill: #d32f2f;");

                Label lblEspanol = new Label(String.join(" / ", verboCompleto.getTraduccionesValidas()));

                tablaVerbos.add(lblIngles, 0, fila);
                tablaVerbos.add(lblEspanol, 1, fila);

                fila++;
            }
        }

        ScrollPane scrollPane = new ScrollPane(tablaVerbos);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(400);

        Button btnCerrar = new Button("Cerrar");
        btnCerrar.setStyle("-fx-background-color: #1976d2; -fx-text-fill: white;");
        btnCerrar.setOnAction(e -> ventanaVerbos.close());

        contenedor.getChildren().addAll(titulo, scrollPane, btnCerrar);
        Scene escena = new Scene(contenedor, 500, 500);
        ventanaVerbos.setScene(escena);
        ventanaVerbos.showAndWait();
    }

    // CORREGIDO: Función de reinicio completamente arreglada
    private void reiniciarJuego() {
        // Ocultar botón de verbos a estudiar si existe
        if (btnVerVerbosEstudiar != null) {
            btnVerVerbosEstudiar.setVisible(false);
        }

        // Hacer visibles los elementos del juego
        tfSpanish.setVisible(true);
        btnRendirse.setVisible(true);
        btnRendirse.setManaged(true);

        // CORREGIDO: Resetear TODOS los contadores a 0
        verbosCompletados = 0;
        verbosJugadosOriginales = 0;
        verbosRendidos.clear();
        verbosSegundaOportunidad.clear();
        verbosYaJugados.clear();

        // CORREGIDO: Configurar la lista de verbos según el estado actual
        if (usandoRango) {
            // Si está usando rango, resetear al máximo del rango
            List<VerboIngEsp> verbosEnRango = new ArrayList<>(
                    verbosOriginales.subList(rangoMinimo - 1, rangoMaximo)
            );
            totalVerbosJuego = verbosEnRango.size();
            verbosParaJugar = new ArrayList<>(verbosEnRango);
            Collections.shuffle(verbosParaJugar);
            // CORREGIDO: Resetear el TextField al total disponible en el rango
            if (tfVerbosAJugar != null) {
                tfVerbosAJugar.setText(String.valueOf(totalVerbosJuego));
            }
        } else {
            // CORREGIDO: Si no usa rango, resetear al TOTAL de verbos disponibles en el archivo
            totalVerbosJuego = verbosOriginales.size();
            verbosParaJugar = new ArrayList<>(verbosOriginales);
            Collections.shuffle(verbosParaJugar);
            // CORREGIDO: Resetear el TextField al total de verbos en el archivo (322 en tu caso)
            if (tfVerbosAJugar != null) {
                tfVerbosAJugar.setText(String.valueOf(verbosOriginales.size()));
            }
        }

        // Limpiar interfaz
        limpiarCampos();
        lblEnglish.setText("");
        lblEnglish.setStyle("-fx-font-weight:bold; -fx-alignment: center;");
        lblSecondChance.setText("");

        // CORREGIDO: Mensaje de reinicio más claro
        String mensajeReinicio = "¡Nuevo juego iniciado! Jugando con " + totalVerbosJuego + " verbos";
        if (usandoRango) {
            mensajeReinicio += " (del rango " + rangoMinimo + "-" + rangoMaximo + ")";
        }
        lblMessage.setText(mensajeReinicio + ". ¡Empezamos!");

        // Configurar botones
        btnEnter.setText("Enter (Avanzar si es correcto)");
        btnEnter.setOnAction(e -> avanzarSiguienteVerbo());
        btnEnter.setDisable(true);
        btnRendirse.setDisable(false);

        // CORREGIDO: Actualizar contadores ANTES de iniciar el juego
        // para que muestre 0/X al inicio
        actualizarContadores();

        // Iniciar el juego
        Platform.runLater(() -> {
            iniciarJuego();
        });
    }

    private static class VerboIngEsp {
        String english;
        String spanish;
        String pronunciation;
        List<String> traduccionesValidas;

        public VerboIngEsp(String english, String spanish, String pronunciation) {
            this.english = english;
            this.spanish = spanish;
            this.pronunciation = pronunciation;

            // Separar múltiples traducciones por "/" y limpiar espacios
            this.traduccionesValidas = Arrays.stream(spanish.split("/"))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
        }

        public List<String> getTraduccionesValidas() {
            return traduccionesValidas;
        }
    }
}