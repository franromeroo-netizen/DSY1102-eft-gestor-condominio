package cl.condominio.app.gestorcondominio.controller;

import cl.condominio.app.gestorcondominio.dao.PersistenciaException;
import cl.condominio.app.gestorcondominio.dao.PersonaRepository;
import cl.condominio.app.gestorcondominio.modelo.Arrendatario;
import cl.condominio.app.gestorcondominio.modelo.Departamento;
import cl.condominio.app.gestorcondominio.modelo.GastosComunes;
import cl.condominio.app.gestorcondominio.modelo.Persona;
import cl.condominio.app.gestorcondominio.modelo.Propietario;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;

public class PrincipalController {

    private static final String TIPO_PROPIETARIO = "Propietario";
    private static final String TIPO_ARRENDATARIO = "Arrendatario";

    // ---------- elementos de la vista (se conectan por fx:id) ----------
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtApellido;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;
    @FXML private ComboBox<Integer> cmbDepartamento;
    @FXML private TextField txtFechaInicio;
    @FXML private TextField txtFechaFin;
    @FXML private TextField txtBuscar;

    @FXML private TableView<Persona> tablaPersonas;
    @FXML private TableColumn<Persona, String> colTipo;
    @FXML private TableColumn<Persona, String> colRut;
    @FXML private TableColumn<Persona, String> colNombre;
    @FXML private TableColumn<Persona, String> colApellido;
    @FXML private TableColumn<Persona, Integer> colDepto;
    @FXML private TableColumn<Persona, String> colPeriodo;
    @FXML private TableColumn<Persona, String> colTotal;

    @FXML private Label lblIndicadores;
    @FXML private Label lblMensaje;

    // Colección observable: cuando cambia, la tabla se actualiza sola
    private final ObservableList<Persona> personas = FXCollections.observableArrayList();
    private FilteredList<Persona> filtradas;

    // El controlador solo conoce el Repository (se lo entrega App)
    private final PersonaRepository repository;

    public PrincipalController(PersonaRepository repository) {
        this.repository = repository;
    }

    // ---------- inicialización ----------
    @FXML
    private void initialize() {
        cmbTipo.getItems().addAll(TIPO_PROPIETARIO, TIPO_ARRENDATARIO);
        cargarDepartamentos();
        configurarFechasSegunTipo();
        configurarColumnas();
        configurarTablaYFiltro();

        // Al seleccionar una fila, sus datos pasan al formulario para poder modificarla
        tablaPersonas.getSelectionModel().selectedItemProperty().addListener(
                (obs, anterior, seleccionada) -> {
                    if (seleccionada != null) {
                        cargarEnFormulario(seleccionada);
                    }
                });

        try {
            repository.cargar();
            refrescarTabla();
            mostrarInfo("Datos cargados desde la base de datos. Complete el formulario para registrar.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // Los 40 departamentos (10 pisos x 4), usando la clase Departamento del modelo
    private void cargarDepartamentos() {
        for (int piso = 1; piso <= 10; piso++) {
            for (int posicion = 1; posicion <= 4; posicion++) {
                Departamento depto = new Departamento(piso * 100 + posicion, piso);
                cmbDepartamento.getItems().add(depto.getNumero());
            }
        }
    }

    // Los campos de fecha solo se habilitan cuando el tipo elegido es Arrendatario
    private void configurarFechasSegunTipo() {
        txtFechaInicio.setDisable(true);
        txtFechaFin.setDisable(true);

        cmbTipo.valueProperty().addListener((obs, anterior, tipo) -> {
            boolean esArrendatario = TIPO_ARRENDATARIO.equals(tipo);
            txtFechaInicio.setDisable(!esArrendatario);
            txtFechaFin.setDisable(!esArrendatario);
            if (!esArrendatario) {
                txtFechaInicio.clear();
                txtFechaFin.clear();
            }
        });
    }

    private void configurarColumnas() {
        colTipo.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getTipo()));
        colRut.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getRun()));
        colNombre.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getNombre()));
        colApellido.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getApellido()));
        colDepto.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getNumeroDepartamento()));
        // POLIMORFISMO: getPeriodoAlojamiento() y calcularTotalAPagar() responden distinto según el tipo
        colPeriodo.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getPeriodoAlojamiento()));
        colTotal.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(
                GastosComunes.formatear(f.getValue().calcularTotalAPagar())));
    }

    // Lista observable -> lista filtrada -> lista ordenada -> tabla.
    // El filtro se reevalúa con cada letra escrita en txtBuscar (sin botón).
    private void configurarTablaYFiltro() {
        filtradas = new FilteredList<>(personas, p -> true);

        txtBuscar.textProperty().addListener((obs, anterior, texto) ->
                filtradas.setPredicate(persona -> coincide(persona, texto)));

        SortedList<Persona> ordenadas = new SortedList<>(filtradas);
        ordenadas.comparatorProperty().bind(tablaPersonas.comparatorProperty());
        tablaPersonas.setItems(ordenadas);
        tablaPersonas.setPlaceholder(new Label("No hay residentes para mostrar."));
    }

    // Busca el texto en RUT, nombre, apellido, tipo y departamento
    private boolean coincide(Persona persona, String texto) {
        if (texto == null || texto.isBlank()) {
            return true;
        }
        String buscado = texto.trim().toLowerCase();
        return persona.getRun().toLowerCase().contains(buscado)
                || persona.getNombre().toLowerCase().contains(buscado)
                || persona.getApellido().toLowerCase().contains(buscado)
                || persona.getTipo().toLowerCase().contains(buscado)
                || String.valueOf(persona.getNumeroDepartamento()).contains(buscado);
    }

    // ---------- botones ----------
    @FXML
    private void registrar() {
        try {
            Persona nueva = crearDesdeFormulario();
            repository.registrar(nueva);

            refrescarTabla();
            limpiarFormulario();
            mostrarExito(nueva.getNombre() + " " + nueva.getApellido()
                    + " (" + nueva.getTipo() + ") registrado correctamente.");

        } catch (IllegalArgumentException e) {
            // dato inválido o regla del condominio incumplida
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            // falló la base de datos
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void modificar() {
        Persona seleccionada = tablaPersonas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Debe seleccionar un residente de la tabla para modificar.");
            return;
        }

        try {
            // Las multas se conservan: el Repository espera que vengan dentro de la persona nueva
            Persona nueva = crearDesdeFormulario(seleccionada.getMultasAcumuladas());
            repository.modificar(seleccionada, nueva);

            refrescarTabla();
            limpiarFormulario();
            mostrarExito("Residente modificado correctamente.");

        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void eliminar() {
        Persona seleccionada = tablaPersonas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Debe seleccionar un residente para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar a " + seleccionada.getNombre() + " " + seleccionada.getApellido() + "?",
                ButtonType.YES, ButtonType.NO);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.YES) {
            mostrarInfo("Eliminación cancelada.");
            return;
        }

        try {
            repository.eliminar(seleccionada);

            refrescarTabla();
            limpiarFormulario();
            mostrarExito(seleccionada.getNombre() + " " + seleccionada.getApellido() + " eliminado correctamente.");

        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void limpiar() {
        limpiarFormulario();
        mostrarInfo("Formulario limpio.");
    }

    // Abre la vista secundaria (ficha / gastos / multas) y le transfiere los datos
    @FXML
    private void verFicha() {
        Persona seleccionada = tablaPersonas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Debe seleccionar un residente para ver su ficha.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/condominio/app/gestorcondominio/detalle.fxml"));
            Parent root = loader.load();

            // Transferencia de datos entre controladores
            DetalleController controlador = loader.getController();
            controlador.setDatos(seleccionada, repository);

            Stage ventana = new Stage();
            ventana.setTitle("Ficha de " + seleccionada.getNombre() + " " + seleccionada.getApellido());
            ventana.setScene(new Scene(root));
            ventana.initOwner(tablaPersonas.getScene().getWindow());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.showAndWait();

            // Al cerrar la ficha pudieron cambiar las multas: se vuelve a leer del repository
            refrescarTabla();
            limpiarFormulario();

        } catch (IOException e) {
            mostrarError("No se pudo abrir la ficha: " + e.getMessage());
        }
    }

    // ---------- apoyo ----------

    private void refrescarTabla() {
        personas.setAll(repository.listar());
        double suma = 0;
        for (Persona persona : personas) {
            suma += persona.calcularTotalAPagar(); // cada tipo aplica su propia regla
        }
        lblIndicadores.setText("Residentes registrados: " + personas.size()
                + "   |   Total a pagar acumulado: " + GastosComunes.formatear(suma));
    }

    // Sobrecarga: residente nuevo (sin multas)
    private Persona crearDesdeFormulario() {
        return crearDesdeFormulario(0);
    }

    // Sobrecarga: conserva las multas indicadas (al modificar)
    private Persona crearDesdeFormulario(double multas) {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Tipo: debe seleccionar Propietario o Arrendatario.");
        }

        String run = leerRut();
        String nombre = leerTexto(txtNombre, "Nombre", 50);
        String apellido = leerTexto(txtApellido, "Apellido", 50);
        int telefono = leerTelefono();
        String correo = leerCorreo();

        Integer depto = cmbDepartamento.getValue();
        if (depto == null) {
            throw new IllegalArgumentException("Departamento: debe seleccionar un departamento.");
        }

        // POLIMORFISMO: la variable es Persona, pero guarda un Propietario o un Arrendatario
        if (TIPO_PROPIETARIO.equals(tipo)) {
            return new Propietario(run, nombre, apellido, correo, telefono, depto, multas);
        }
        LocalDate inicio = leerFecha(txtFechaInicio, "Fecha de inicio de alojamiento");
        LocalDate fin = leerFecha(txtFechaFin, "Fecha de fin de alojamiento");
        // El constructor del Arrendatario valida que el fin sea posterior al inicio
        return new Arrendatario(run, nombre, apellido, correo, telefono, depto, multas, inicio, fin);
    }

    // Convierte el texto dd/MM/aaaa en una fecha; rechaza vacíos y fechas inexistentes (ej: 31/02/2026)
    private LocalDate leerFecha(TextField campo, String nombreCampo) {
        String texto = campo.getText().trim();
        if (texto.isEmpty()) {
            throw new IllegalArgumentException(nombreCampo + ": no puede estar vacía.");
        }
        try {
            return LocalDate.parse(texto, Arrendatario.FORMATO_FECHA);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(nombreCampo + ": use el formato dd/MM/aaaa con una fecha real (ej: 15/03/2026).");
        }
    }

    private String leerTexto(TextField campo, String nombreCampo, int maximo) {
        String texto = campo.getText().trim();
        if (texto.isEmpty()) {
            throw new IllegalArgumentException(nombreCampo + ": no puede estar vacío.");
        }
        if (texto.length() > maximo) {
            throw new IllegalArgumentException(nombreCampo + ": máximo " + maximo + " caracteres.");
        }
        return texto;
    }

    private String leerRut() {
        String texto = leerTexto(txtRut, "RUT", 12);
        String limpio = texto.replace(".", "").replace(" ", "").toUpperCase();
        if (!limpio.matches("\\d{7,8}-[0-9K]")) {
            throw new IllegalArgumentException("RUT: formato inválido, debe ser como 12345678-5 (con guión).");
        }
        return limpio;
    }

    // El modelo guarda el teléfono como int (9 dígitos), por eso se quita el +56
    private int leerTelefono() {
        String texto = leerTexto(txtTelefono, "Teléfono", 20);
        String limpio = texto.replace(" ", "").replace("-", "");
        if (limpio.startsWith("+56")) {
            limpio = limpio.substring(3);
        } else if (limpio.length() == 11 && limpio.startsWith("56")) {
            limpio = limpio.substring(2);
        }
        if (!limpio.matches("9\\d{8}")) {
            throw new IllegalArgumentException("Teléfono: debe tener 9 dígitos y comenzar con 9 (ej: +56912345678).");
        }
        return Integer.parseInt(limpio);
    }

    private String leerCorreo() {
        String correo = leerTexto(txtCorreo, "Correo", 100);
        if (!correo.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("Correo: no es válido (ejemplo: nombre@correo.cl).");
        }
        return correo;
    }

    private void cargarEnFormulario(Persona persona) {
        cmbTipo.setValue(persona.getTipo());
        txtRut.setText(persona.getRun());
        txtRut.setDisable(true); // el RUT identifica al residente: no se edita
        txtNombre.setText(persona.getNombre());
        txtApellido.setText(persona.getApellido());
        txtTelefono.setText(persona.getNumeroContacto() == 0 ? "" : "+56" + persona.getNumeroContacto());
        txtCorreo.setText(persona.getCorreo());
        cmbDepartamento.setValue(persona.getNumeroDepartamento());

        // Solo el arrendatario tiene período de alojamiento
        if (persona instanceof Arrendatario) {
            Arrendatario arrendatario = (Arrendatario) persona;
            txtFechaInicio.setText(arrendatario.getFechaInicioAlojamiento().format(Arrendatario.FORMATO_FECHA));
            txtFechaFin.setText(arrendatario.getFechaFinAlojamiento().format(Arrendatario.FORMATO_FECHA));
        }
    }

    private void limpiarFormulario() {
        cmbTipo.setValue(null);
        txtRut.clear();
        txtRut.setDisable(false);
        txtNombre.clear();
        txtApellido.clear();
        txtTelefono.clear();
        txtCorreo.clear();
        cmbDepartamento.setValue(null);
        txtFechaInicio.clear();
        txtFechaFin.clear();
        tablaPersonas.getSelectionModel().clearSelection();
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "msg-ok");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "msg-info");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "msg-error");
    }

    private void mostrarMensaje(String mensaje, String estilo) {
        lblMensaje.getStyleClass().removeAll("msg-ok", "msg-info", "msg-error");
        lblMensaje.getStyleClass().add(estilo);
        lblMensaje.setText(mensaje);
    }
}
