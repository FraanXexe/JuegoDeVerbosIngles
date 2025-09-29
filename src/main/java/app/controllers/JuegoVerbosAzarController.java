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
    @FXML private Button btnRangoVerbos; // NUEVO BOTÓN
    @FXML private Label lblProgreso;

    // Botón para ver verbos a estudiar (se agrega dinámicamente)
    private Button btnVerVerbosEstudiar;

    // Lista de verbos disponibles
    private List<Verbo> verbosOriginales;
    private List<Verbo> verbosParaJugar;
    private List<Verbo> verbosSegundaOportunidad;
    private List<String> verbosRendidos;
    private Set<String> verbosYaJugados;

    // NUEVAS VARIABLES para manejar rangos
    private int rangoMinimo = 1;
    private int rangoMaximo = -1; // -1 significa usar toda la lista
    private boolean usandoRango = false;

    private Verbo verboActual;
    private int verbosCompletados = 0;
    private int totalVerbosJuego = 0;
    private int verbosJugados = 0;
    private int currentFieldIndex = 0;
    private List<TextField> campos;
    private boolean esSegundoIntento = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        campos = Arrays.asList(tfInfinitive, tfSimplePast, tfPastParticiple);
        verbosParaJugar = new ArrayList<>();
        verbosSegundaOportunidad = new ArrayList<>();
        verbosRendidos = new ArrayList<>();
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

        rangoMaximo = verbosOriginales.size(); // Establecer el máximo inicial
        totalVerbosJuego = verbosOriginales.size();
        verbosParaJugar = new ArrayList<>(verbosOriginales);
        Collections.shuffle(verbosParaJugar);

        if (tfVerbosAJugar != null) {
            tfVerbosAJugar.setText(String.valueOf(totalVerbosJuego));
            configurarCampoVerbosAJugar();
        }

        // CONFIGURAR el nuevo botón de rango
        if (btnRangoVerbos != null) {
            btnRangoVerbos.setOnAction(e -> toggleRangoVerbos());
            actualizarEstadoInterfazRango(); // Establecer estado inicial
        }
    }

    // NUEVA FUNCIÓN: Alternar entre mostrar rango y cancelar rango
    private void toggleRangoVerbos() {
        if (usandoRango) {
            cancelarRango();
        } else {
            mostrarVentanaRangoVerbos();
        }
    }

    // NUEVA FUNCIÓN: Cancelar el rango y reiniciar todo
    private void cancelarRango() {
        // Resetear variables de rango
        rangoMinimo = 1;
        rangoMaximo = verbosOriginales.size();
        usandoRango = false;

        // Reiniciar completamente el juego (como si se abriera de nuevo)
        verbosCompletados = 0;
        verbosJugados = 0; // CAMBIO: Asegurar que se resetea a 0
        verbosRendidos.clear();
        verbosSegundaOportunidad.clear();
        verbosYaJugados.clear();

        // Restaurar lista completa de verbos
        totalVerbosJuego = verbosOriginales.size();
        verbosParaJugar = new ArrayList<>(verbosOriginales);
        Collections.shuffle(verbosParaJugar);

        // Restaurar campo de verbos a jugar
        if (tfVerbosAJugar != null) {
            tfVerbosAJugar.setText(String.valueOf(totalVerbosJuego));
        }

        // Limpiar la interfaz de juego
        limpiarCampos();
        lblSpanish.setText("");
        lblSecondChance.setText("");
        btnEnter.setDisable(true);

        // Restaurar visibilidad de elementos si estaba en modo fin de juego
        for (TextField campo : campos) {
            campo.setVisible(true);
        }
        btnRendirse.setVisible(true);
        btnRendirse.setManaged(true);
        if (lblPronInfinitive.getParent() != null) {
            lblPronInfinitive.getParent().setVisible(true);
        }
        if (btnVerVerbosEstudiar != null) {
            btnVerVerbosEstudiar.setVisible(false);
        }

        // Actualizar interfaz
        actualizarEstadoInterfazRango();
        actualizarContadores();

        lblMessage.setText("Rango cancelado. Jugando con todos los verbos (" + verbosOriginales.size() + "). ¡Empezamos!");

        // CAMBIO: SÍ iniciar juego automáticamente con todos los verbos
        Platform.runLater(() -> {
            iniciarJuego();
        });

        System.out.println("DEBUG: Rango cancelado. Iniciando juego con todos los verbos: " + verbosOriginales.size());
    }

    // NUEVA FUNCIÓN: Actualizar el estado visual de la interfaz según si se usa rango o no
    private void actualizarEstadoInterfazRango() {
        if (usandoRango) {
            // Modo rango activo
            btnRangoVerbos.setText("Cancelar Rango");
            btnRangoVerbos.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-font-weight: bold;");

            // Deshabilitar campos de selección manual
            tfVerbosAJugar.setDisable(true);
            btnAceptarVerbos.setDisable(true);

            // Estilo visual para campos deshabilitados
            tfVerbosAJugar.setStyle("-fx-background-color: #f5f5f5; -fx-opacity: 0.6;");
            btnAceptarVerbos.setStyle("-fx-background-color: #bdbdbd; -fx-text-fill: #757575; -fx-opacity: 0.6;");

        } else {
            // Modo selección manual activo
            btnRangoVerbos.setText("Rango de verbos");
            btnRangoVerbos.setStyle("-fx-background-color: #ff9800; -fx-text-fill: white; -fx-font-weight: bold;");

            // Habilitar campos de selección manual
            tfVerbosAJugar.setDisable(false);
            btnAceptarVerbos.setDisable(false);

            // Restaurar estilo normal
            tfVerbosAJugar.setStyle("");
            btnAceptarVerbos.setStyle("");
        }
    }
    // FUNCIÓN para mostrar la ventana de selección de rango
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

        // Campos para rango mínimo
        HBox contenedorMinimo = new HBox(10);
        contenedorMinimo.setAlignment(Pos.CENTER);
        Label lblMinimo = new Label("Rango mínimo:");
        lblMinimo.setStyle("-fx-font-weight: bold;");
        TextField tfRangoMinimo = new TextField();
        tfRangoMinimo.setPromptText("1");
        tfRangoMinimo.setPrefWidth(80);
        tfRangoMinimo.setText(String.valueOf(rangoMinimo));
        contenedorMinimo.getChildren().addAll(lblMinimo, tfRangoMinimo);

        // Campos para rango máximo
        HBox contenedorMaximo = new HBox(10);
        contenedorMaximo.setAlignment(Pos.CENTER);
        Label lblMaximo = new Label("Rango máximo:");
        lblMaximo.setStyle("-fx-font-weight: bold;");
        TextField tfRangoMaximo = new TextField();
        tfRangoMaximo.setPromptText(String.valueOf(verbosOriginales.size()));
        tfRangoMaximo.setPrefWidth(80);
        tfRangoMaximo.setText(String.valueOf(rangoMaximo));
        contenedorMaximo.getChildren().addAll(lblMaximo, tfRangoMaximo);

        // Label para mostrar información del rango
        Label lblInfoRango = new Label("");
        lblInfoRango.setStyle("-fx-text-fill: #666; -fx-font-size: 12px;");

        // VALIDACIÓN en tiempo real para los campos
        configurarValidacionRango(tfRangoMinimo, tfRangoMaximo, lblInfoRango);

        // Botones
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
            cancelarRango(); // Usar la nueva función
            ventanaRango.close();
        });

        contenedorBotones.getChildren().addAll(btnAceptar, btnCancelar, btnUsarTodos);

        contenedor.getChildren().addAll(titulo, infoActual, contenedorMinimo, contenedorMaximo, lblInfoRango, contenedorBotones);

        Scene escena = new Scene(contenedor, 400, 300);
        ventanaRango.setScene(escena);
        ventanaRango.showAndWait();
    }

    // NUEVA FUNCIÓN para configurar validación en tiempo real
    private void configurarValidacionRango(TextField tfMinimo, TextField tfMaximo, Label lblInfo) {
        // Validación para campo mínimo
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

        // Validación para campo máximo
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

        // Mostrar información inicial
        actualizarInfoRango(tfMinimo, tfMaximo, lblInfo);
    }

    // NUEVA FUNCIÓN para actualizar información del rango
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
                lblInfo.setText("⚠️ El rango mínimo no puede ser mayor que el máximo");
                lblInfo.setStyle("-fx-text-fill: #f44336; -fx-font-size: 12px;");
            } else {
                int cantidadVerbos = max - min + 1;
                lblInfo.setText("✓ Se usarán " + cantidadVerbos + " verbos (del " + min + " al " + max + ")");
                lblInfo.setStyle("-fx-text-fill: #4caf50; -fx-font-size: 12px;");
            }
        } catch (NumberFormatException e) {
            lblInfo.setText("Por favor ingresa números válidos");
            lblInfo.setStyle("-fx-text-fill: #f44336; -fx-font-size: 12px;");
        }
    }

    // NUEVA FUNCIÓN para aplicar el rango seleccionado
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

            // Aplicar el rango
            rangoMinimo = min;
            rangoMaximo = max;
            usandoRango = true;

            // Crear nueva lista con el rango seleccionado
            List<Verbo> verbosEnRango = new ArrayList<>(
                    verbosOriginales.subList(min - 1, max) // -1 porque las listas empiezan en 0
            );

            totalVerbosJuego = verbosEnRango.size();
            verbosParaJugar = new ArrayList<>(verbosEnRango);
            Collections.shuffle(verbosParaJugar);

            // Actualizar el campo de cantidad de verbos
            if (tfVerbosAJugar != null) {
                tfVerbosAJugar.setText(String.valueOf(totalVerbosJuego));
            }

            // Limpiar todo para reiniciar correctamente
            verbosCompletados = 0;
            verbosJugados = 0;
            verbosRendidos.clear();
            verbosSegundaOportunidad.clear();
            verbosYaJugados.clear();

            actualizarEstadoInterfazRango(); // NUEVO: Actualizar interfaz
            actualizarContadores();
            lblMessage.setText("Configuración actualizada: usando verbos del " + min + " al " + max + " (" + totalVerbosJuego + " verbos total)");

            // NUEVO: Iniciar el primer verbo después de aplicar rango
            Platform.runLater(() -> {
                iniciarJuego();
            });

            System.out.println("DEBUG: Configurado rango " + min + "-" + max + ". Lista tiene: " + verbosParaJugar.size() + " verbos");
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

                // Si estamos usando rango, el máximo es la cantidad de verbos en el rango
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

            // Obtener la lista base según si estamos usando rango o no
            List<Verbo> listaBase;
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

                // LIMPIAR todo para reiniciar correctamente
                verbosCompletados = 0;
                verbosJugados = 0; // CAMBIO: Resetear a 0 en lugar de dejar como estaba
                verbosRendidos.clear();
                verbosSegundaOportunidad.clear();
                verbosYaJugados.clear();

                // NUEVO: Limpiar la interfaz visual
                limpiarCampos();
                lblSpanish.setText("");
                lblSecondChance.setText("");
                btnEnter.setDisable(true);

                actualizarContadores();

                String mensaje = "Configuración actualizada: " + nuevaCantidad + " verbos para jugar";
                if (usandoRango) {
                    mensaje += " (del rango " + rangoMinimo + "-" + rangoMaximo + ")";
                }
                lblMessage.setText(mensaje + ". ¡Listo para empezar!");

                // NUEVO: Iniciar el primer verbo después de configurar
                Platform.runLater(() -> {
                    iniciarJuego();
                });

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
        // CAMBIO: Solo incrementar verbosJugados si realmente vamos a mostrar un verbo
        if (verbosOriginales.isEmpty()) {
            lblMessage.setText("No hay verbos cargados. Verifica el archivo CSV.");
            return;
        }

        System.out.println("DEBUG - Verbos para jugar: " + verbosParaJugar.size() +
                ", Segunda oportunidad: " + verbosSegundaOportunidad.size() +
                ", Ya jugados: " + verbosYaJugados.size() +
                ", Verbos jugados: " + verbosJugados);

        // CAMBIO: Verificar condiciones de finalización ANTES de incrementar
        if (verbosJugados >= totalVerbosJuego && verbosSegundaOportunidad.isEmpty()) {
            finalizarJuego();
            return;
        }

        if (!verbosSegundaOportunidad.isEmpty() && verbosJugados >= totalVerbosJuego) {
            verboActual = verbosSegundaOportunidad.remove(0);
            esSegundoIntento = true;
            lblSecondChance.setText("Segundo intento");
            verbosJugados++; // Incrementar aquí también para segunda oportunidad
        } else if (!verbosParaJugar.isEmpty() && verbosJugados < totalVerbosJuego) {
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
                finalizarJuego();
                return;
            }

            verboActual = candidato;
            verbosYaJugados.add(verboActual.spanish);
            esSegundoIntento = false;
            lblSecondChance.setText("");
            verbosJugados++; // Incrementar aquí para verbos normales

        } else {
            finalizarJuego();
            return;
        }

        System.out.println("DEBUG - Verbo elegido: " + verboActual.spanish + " | Jugados: " + verbosJugados + "/" + totalVerbosJuego);

        mostrarVerboActual();
        limpiarCampos();
        btnEnter.setDisable(true);
        lblMessage.setText("");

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

        lblSecondChance.setText("");

        btnEnter.setText("Volver a jugar");
        btnEnter.setDisable(false);
        btnEnter.setOnAction(e -> reiniciarJuego());

        btnRendirse.setVisible(false);
        btnRendirse.setManaged(false);

        if (!verbosRendidos.isEmpty()) {
            crearBotonVerVerbosEstudiar();
        }

        for (TextField campo : campos) {
            campo.setVisible(false);
        }

        if (lblPronInfinitive.getParent() != null) {
            lblPronInfinitive.getParent().setVisible(false);
        }

        lblSpanish.setText("¡FIN!");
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

        int fila = 1;
        for (String verboEspanol : verbosRendidos) {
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
        if (btnVerVerbosEstudiar != null) {
            btnVerVerbosEstudiar.setVisible(false);
        }

        for (TextField campo : campos) {
            campo.setVisible(true);
        }

        btnRendirse.setVisible(true);
        btnRendirse.setManaged(true);

        if (lblPronInfinitive.getParent() != null) {
            lblPronInfinitive.getParent().setVisible(true);
        }

        verbosCompletados = 0;
        verbosJugados = 0;
        verbosRendidos.clear();
        verbosSegundaOportunidad.clear();
        verbosYaJugados.clear();

        // MODIFICACIÓN: Al reiniciar, mantener la configuración de rango si estaba activa
        if (usandoRango) {
            // Recrear la lista con el rango actual
            List<Verbo> verbosEnRango = new ArrayList<>(
                    verbosOriginales.subList(rangoMinimo - 1, rangoMaximo)
            );
            totalVerbosJuego = verbosEnRango.size();
            verbosParaJugar = new ArrayList<>(verbosEnRango);
            Collections.shuffle(verbosParaJugar);

            if (tfVerbosAJugar != null) {
                tfVerbosAJugar.setText(String.valueOf(totalVerbosJuego));
            }
        } else {
            aplicarNuevaCantidadVerbos();
        }

        // NUEVO: Asegurar que la interfaz esté en el estado correcto
        actualizarEstadoInterfazRango();

        limpiarCampos();
        lblSpanish.setText("");
        lblSpanish.setStyle("-fx-font-weight:bold; -fx-alignment: center;");
        lblSecondChance.setText("");

        String mensajeReinicio = "¡Nuevo juego iniciado!";
        if (usandoRango) {
            mensajeReinicio += " (Usando rango " + rangoMinimo + "-" + rangoMaximo + ")";
        }
        lblMessage.setText(mensajeReinicio);

        btnEnter.setText("Enter (Avanzar si es correcto)");
        btnEnter.setOnAction(e -> avanzarSiguienteVerbo());
        btnEnter.setDisable(true);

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