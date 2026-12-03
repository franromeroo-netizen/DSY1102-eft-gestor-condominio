package cl.condominio.app.gestorcondominio.modelo;

public abstract class Persona {
    private String run, nombre, seguNombre, apellidoPat, apellidoMat;
    private int numeroContacto;

    public Persona() {
    }

    public Persona(String run, String nombre, String seguNombre, String apellidoPat, String apellidoMat, int numeroContacto) {
        this.run = run;
        this.nombre = nombre;
        this.seguNombre = seguNombre;
        this.apellidoPat = apellidoPat;
        this.apellidoMat = apellidoMat;
        this.numeroContacto = numeroContacto;
    }

    //==================================

    public String getRun() {
        return run;
    }

    public void setRun(String run) {
        this.run = run;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getSeguNombre() {
        return seguNombre;
    }

    public void setSeguNombre(String seguNombre) {
        this.seguNombre = seguNombre;
    }

    public String getApellidoPat() {
        return apellidoPat;
    }

    public void setApellidoPat(String apellidoPat) {
        this.apellidoPat = apellidoPat;
    }

    public String getApellidoMat() {
        return apellidoMat;
    }

    public void setApellidoMat(String apellitoMat) {
        this.apellidoMat = apellitoMat;
    }

    public int getNumeroContacto() {
        return numeroContacto;
    }

    public void setNumeroContacto(int numeroContacto) {
        this.numeroContacto = numeroContacto;
    }

    //==================================

    @Override
    public String toString() {
        return "RUN: " + run +
                "\nNombre Completo: " + getNombreCompleto() +
                "\nNúmero de Contacto: " + ingresoNumeroContacto();
    }
    public String getNombreCompleto(){
        return this.nombre +" "+ this.seguNombre +" "+
                this.apellidoPat +" " + this.apellidoMat;
    }

    public String ingresoNumeroContacto(){
        if (numeroContacto == 0){
            return "No ingresó número de contacto.";
        }
        String num = String.valueOf(numeroContacto);

        if (num.length() == 9){
            return "+56 "+ num.substring(0,1) +" "+
                    num.substring(1,5) +" "+
                    num.substring(5,9);
        }
        return "+56 " + num;
    }

    //==================================

    public abstract String getRolCondominio();

    public abstract boolean ingresoAutorizado();


}
