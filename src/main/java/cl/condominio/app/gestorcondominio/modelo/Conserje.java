package cl.condominio.app.gestorcondominio.modelo;

public class Conserje extends Persona{

    boolean certificadoOS10,jornada, finde;
    int horasContrato;



    public Conserje() {
    }

    public Conserje(String run, String nombre, String seguNombre, String apellidoPat, String apellidoMat, int numeroContacto, boolean certificadoOS10, boolean jornada, boolean finde, int horasContrato) {
        super(run, nombre, seguNombre, apellidoPat, apellidoMat, numeroContacto);
        this.certificadoOS10 = certificadoOS10;
        this.jornada = jornada;
        this.finde = finde;
        this.horasContrato = horasContrato;
    }

    //==================================

    public boolean isCertificadoOS10() {
        return certificadoOS10;
    }

    public void setCertificadoOS10(boolean certificadoOS10) {
        this.certificadoOS10 = certificadoOS10;
    }

    public boolean isJornada() {
        return jornada;
    }

    public void setJornada(boolean jornada) {
        this.jornada = jornada;
    }

    public boolean isFinde() {
        return finde;
    }

    public void setFinde(boolean finde) {
        this.finde = finde;
    }

    public int getHorasContrato() {
        return horasContrato;
    }

    public void setHorasContrato(int horasContrato) {
        this.horasContrato = horasContrato;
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
