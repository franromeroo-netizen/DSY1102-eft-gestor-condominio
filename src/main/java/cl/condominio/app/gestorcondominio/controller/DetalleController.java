package cl.condominio.app.gestorcondominio.controller;


import cl.condominio.app.gestorcondominio.dao.PersistenciaException;
import cl.condominio.app.gestorcondominio.dao.PersonaRepository;
import cl.condominio.app.gestorcondominio.modelo.Arrendatario;
import cl.condominio.app.gestorcondominio.modelo.GastosComunes;
import cl.condominio.app.gestorcondominio.modelo.Persona;
import cl.condominio.app.gestorcondominio.modelo.Propietario;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class DetalleController {

    @FXML
    private Label lblTitulo;
    @FXML private Label lblRut;
    @FXML private Label lblNombre;
    @FXML private Label lblTipo;
    @FXML private Label lblDepto;
    @FXML private Label lblPeriodo;
    @FXML private Label lblTelefono;
    @FXML private Label lblCorreo;
    @FXML private Label lblGastoComun;
    @FXML private Label lblLuz;
    @FXML private Label lblAgua;
    @FXML private Label lblSubtotal;
    @FXML private Label lblRecargo;
    @FXML private Label lblMultas;
    @FXML private Label lblTotal;
    @FXML private TextField txtMonto;
    @FXML private Label lblMensaje;

    private Persona persona;
    private PersonaRepository repository;

    // Lo llama PrincipalController justo después de abrir la ventana (así se pasan los datos)
    public void setDatos(Persona persona, PersonaRepository repository) {
        this.persona = persona;
        this.repository = repository;
        mostrarDatos();
    }

    private void mostrarDatos() {
        lblTitulo.setText("Ficha de " + persona.getNombre() + " " + persona.getApellido());
        lblRut.setText(persona.getRun());
        lblNombre.setText(persona.getNombre() + " " + persona.getApellido());
        lblTipo.setText(persona.getTipo());
        lblDepto.setText(String.valueOf(persona.getNumeroDepartamento()));
        lblPeriodo.setText(persona.getPeriodoAlojamiento()); // polimórfico
        lblTelefono.setText(persona.ingresoNumeroContacto());
        lblCorreo.setText(persona.getCorreo());

        lblGastoComun.setText(GastosComunes.formatear(GastosComunes.GASTO_COMUN));
        lblLuz.setText(GastosComunes.formatear(GastosComunes.LUZ));
        lblAgua.setText(GastosComunes.formatear(GastosComunes.AGUA));
        lblSubtotal.setText(GastosComunes.formatear(GastosComunes.calcularSubtotal()));
        // El recargo solo existe para el arrendatario
        if (persona instanceof Arrendatario) {
            lblRecargo.setText(GastosComunes.formatear(((Arrendatario) persona).calcularRecargo()));
        } else {
            lblRecargo.setText("No aplica");
        }
        lblMultas.setText(GastosComunes.formatear(persona.getMultasAcumuladas()));
        lblTotal.setText(GastosComunes.formatear(persona.calcularTotalAPagar()));
    }

    @FXML
    private void sumarMulta() {
        try {
            double monto = leerMonto();
            if (monto <= 0) {
                throw new IllegalArgumentException("La multa a sumar debe ser mayor que cero.");
            }
            cambiarMultas(persona.getMultasAcumuladas() + monto);
            mostrarMensaje("Multa sumada y guardada correctamente.", "msg-ok");

        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage(), "msg-error");
        } catch (PersistenciaException e) {
            mostrarMensaje(e.getMessage(), "msg-error");
        }
    }

    // El monto escrito reemplaza al acumulado (puede ser 0 para borrar las multas)
    @FXML
    private void fijarMonto() {
        try {
            double monto = leerMonto();
            if (monto < 0) {
                throw new IllegalArgumentException("El monto acumulado no puede ser negativo.");
            }
            cambiarMultas(monto);
            mostrarMensaje("Monto acumulado de multas actualizado y guardado.", "msg-ok");

        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage(), "msg-error");
        } catch (PersistenciaException e) {
            mostrarMensaje(e.getMessage(), "msg-error");
        }
    }

    @FXML
    private void cerrar() {
        Stage ventana = (Stage) lblTitulo.getScene().getWindow();
        ventana.close();
    }

    // ---------- apoyo ----------

    // Crea una copia de la persona con las multas nuevas, la guarda por el Repository
    // y recién ahí pasa a ser la persona mostrada (si falla, no cambia nada)
    private void cambiarMultas(double nuevoMonto) {
        Persona actualizada = copiarConMultas(persona, nuevoMonto);
        repository.modificar(persona, actualizada);
        persona = actualizada;

        txtMonto.clear();
        mostrarDatos();
    }

    // POLIMORFISMO: se conserva el tipo real (Propietario o Arrendatario)
    private Persona copiarConMultas(Persona original, double multas) {
        if (original instanceof Propietario) {
            return new Propietario(original.getRun(), original.getNombre(), original.getApellido(),
                    original.getCorreo(), original.getNumeroContacto(), original.getNumeroDepartamento(), multas);
        }
        Arrendatario arrendatario = (Arrendatario) original;
        return new Arrendatario(original.getRun(), original.getNombre(), original.getApellido(),
                original.getCorreo(), original.getNumeroContacto(), original.getNumeroDepartamento(), multas,
                arrendatario.getFechaInicioAlojamiento(), arrendatario.getFechaFinAlojamiento());
    }

    // Acepta formatos como 25000 o $25.000
    private double leerMonto() {
        String texto = txtMonto.getText().trim().replace("$", "").replace(".", "");
        if (texto.isEmpty()) {
            throw new IllegalArgumentException("Monto: no puede estar vacío.");
        }
        try {
            return Double.parseDouble(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Monto: debe ingresar un número válido (ej: 25000).");
        }
    }

    private void mostrarMensaje(String mensaje, String estilo) {
        lblMensaje.getStyleClass().removeAll("msg-ok", "msg-info", "msg-error");
        lblMensaje.getStyleClass().add(estilo);
        lblMensaje.setText(mensaje);
    }
}
