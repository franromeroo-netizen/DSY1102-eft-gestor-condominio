package cl.condominio.app.gestorcondominio.modelo;

public class NoResidente extends Persona implements Multable{

    boolean reconocida,multada;
    String nombreResidente;

    public NoResidente() {
    }

    public NoResidente(String run, String nombre, String seguNombre, String apellidoPat, String apellidoMat, int numeroContacto, boolean reconocida, boolean multada, String nombreResidente) {
        super(run, nombre, seguNombre, apellidoPat, apellidoMat, numeroContacto);
        this.reconocida = reconocida;
        this.multada = multada;
        this.nombreResidente = nombreResidente;
    }
    //==================================

    @Override
    public boolean isMultada() {
        return false;
    }

    @Override
    public void setMulta(boolean multado) {

    }

    @Override
    public void multa() {

    }

    //==================================

    @Override
    public String getRolCondominio() {
        return "";
    }

    @Override
    public boolean ingresoAutorizado() {
        return false;
    }
}
