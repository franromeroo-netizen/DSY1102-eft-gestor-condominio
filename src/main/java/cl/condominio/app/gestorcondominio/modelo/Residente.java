package cl.condominio.app.gestorcondominio.modelo;

public class Residente extends Persona implements Multable{

    private int numDepartamento;
    private boolean multado, tienePedido;

    public Residente() {
    }

    public Residente(String run, String nombre, String seguNombre, String apellidoPat, String apellidoMat, int numeroContacto, int numDepartamento, boolean multado, boolean tienePedido) {
        super(run, nombre, seguNombre, apellidoPat, apellidoMat, numeroContacto);
        this.numDepartamento = numDepartamento;
        this.multado = multado;
        this.tienePedido = tienePedido;
    }

//==================================

    public int getNumDepartamento() {
        return numDepartamento;
    }

    public void setNumDepartamento(int numDepartamento) {
        this.numDepartamento = numDepartamento;
    }

    public boolean isMultado() {
        return multado;
    }

    public void setMultado(boolean multado) {
        this.multado = multado;
    }

    public boolean isTienePedido() {
        return tienePedido;
    }

    public void setTienePedido(boolean tienePedido) {
        this.tienePedido = tienePedido;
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
}