import cl.condominio.app.gestorcondominio.modelo.GastosComunes;
import cl.condominio.app.gestorcondominio.modelo.Persona;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

public class Arrendatario extends Persona {


    public static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);


    private LocalDate fechaInicioAlojamiento;
    private LocalDate fechaFinAlojamiento;

    public Arrendatario() {
    }

    public Arrendatario(String run, String nombre, String apellido, String correo, int numeroContacto,
                        int numeroDepartamento, double multasAcumuladas,
                        LocalDate fechaInicioAlojamiento, LocalDate fechaFinAlojamiento) {
        super(run, nombre, apellido, correo, numeroContacto, numeroDepartamento, multasAcumuladas);
        setPeriodoAlojamiento(fechaInicioAlojamiento, fechaFinAlojamiento);
    }

    public LocalDate getFechaInicioAlojamiento() {
        return fechaInicioAlojamiento;
    }

    public LocalDate getFechaFinAlojamiento() {
        return fechaFinAlojamiento;
    }

    // Las dos fechas se cambian juntas para poder validar que el período tenga sentido
    public void setPeriodoAlojamiento(LocalDate inicio, LocalDate fin) {
        if (inicio == null) {
            throw new IllegalArgumentException("Fecha de inicio de alojamiento: no puede estar vacía.");
        }
        if (fin == null) {
            throw new IllegalArgumentException("Fecha de fin de alojamiento: no puede estar vacía.");
        }
        if (!fin.isAfter(inicio)) {
            throw new IllegalArgumentException("La fecha de fin de alojamiento debe ser posterior a la fecha de inicio.");
        }
        this.fechaInicioAlojamiento = inicio;
        this.fechaFinAlojamiento = fin;
    }

    // Las dos fechas se cambian juntas para poder validar que el período tenga sentido
    public void setPeriodoAlojamiento(LocalDate inicio, LocalDate fin) {
        if (inicio == null) {
            throw new IllegalArgumentException("Fecha de inicio de alojamiento: no puede estar vacía.");
        }
        if (fin == null) {
            throw new IllegalArgumentException("Fecha de fin de alojamiento: no puede estar vacía.");
        }
        if (!fin.isAfter(inicio)) {
            throw new IllegalArgumentException("La fecha de fin de alojamiento debe ser posterior a la fecha de inicio.");
        }
        this.fechaInicioAlojamiento = inicio;
        this.fechaFinAlojamiento = fin;
    }
    @Override
    public String getTipo() {
        return "Arrendatario";
    }

    // Redefine el método de Persona: aquí sí hay un período que mostrar
    @Override
    public String getPeriodoAlojamiento() {
        if (fechaInicioAlojamiento == null || fechaFinAlojamiento == null) {
            return "Sin fechas";
        }
        return fechaInicioAlojamiento.format(FORMATO_FECHA) + " - " + fechaFinAlojamiento.format(FORMATO_FECHA);
    }

    // Recargo por arriendo: porcentaje sobre los gastos fijos
    public double calcularRecargo() {
        return GastosComunes.calcularSubtotal() * GastosComunes.RECARGO_ARRENDATARIO;
    }

    // Regla del arrendatario: gastos fijos + recargo por arriendo + multas
    @Override
    public double calcularTotalAPagar() {
        return GastosComunes.calcularSubtotal() + calcularRecargo() + getMultasAcumuladas();
    }
}
