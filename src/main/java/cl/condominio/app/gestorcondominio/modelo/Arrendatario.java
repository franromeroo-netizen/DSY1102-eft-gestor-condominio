package cl.condominio.app.gestorcondominio.modelo;

public class Arrendatario extends Persona{

    public Arrendatario() {
    }

    public Arrendatario(String run, String nombre, String apellido, String correo, int numeroContacto, int numeroDepartamento, double multasAcumuladas) {
        super(run, nombre, apellido, correo, numeroContacto, numeroDepartamento, multasAcumuladas);
    }

    @Override
    public String getTipo() {
        return "Arrendatario";
    }
}
