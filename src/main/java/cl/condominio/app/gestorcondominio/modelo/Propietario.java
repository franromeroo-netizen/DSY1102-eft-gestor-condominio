package cl.condominio.app.gestorcondominio.modelo;

public class Propietario extends Persona implements Calculable {

    public Propietario() {
    }

    public Propietario(String run, String nombre, String apellido, String correo, int numeroContacto, int numeroDepartamento, double multasAcumuladas) {
        super(run, nombre, apellido, correo, numeroContacto, numeroDepartamento, multasAcumuladas);
    }

    @Override
    public String getTipo() {
        return "Propietario";
    }

    // Regla del propietario: gastos fijos + multas
    @Override
    public double calcularTotalAPagar() {
        return GastosComunes.calcularSubtotal() + getMultasAcumuladas();
    }

}
