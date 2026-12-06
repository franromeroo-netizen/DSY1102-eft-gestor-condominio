package cl.condominio.app.gestorcondominio.modelo;

public abstract class Persona implements Calculable {
    private String run, nombre, apellido, correo;
    private int numeroContacto, numeroDepartamento;
    private double multasAcumuladas;

    public Persona() {
    }


    public Persona(String run, String nombre, String apellido, String correo, int numeroContacto, int numeroDepartamento, double multasAcumuladas) {
        this.run = run;
        this.nombre = nombre;
        this.apellido = apellido;
        this.correo = correo;
        this.numeroContacto = numeroContacto;
        this.numeroDepartamento = numeroDepartamento;
        this.multasAcumuladas = multasAcumuladas;
    }

    //=========Creacion Getter y Setters=====================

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

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public int getNumeroContacto() {
        return numeroContacto;
    }

    public void setNumeroContacto(int numeroContacto) {
        this.numeroContacto = numeroContacto;
    }

    public int getNumeroDepartamento() {
        return numeroDepartamento;
    }

    public void setNumeroDepartamento(int numeroDepartamento) {
        this.numeroDepartamento = numeroDepartamento;
    }

    public double getMultasAcumuladas() {
        return multasAcumuladas;
    }

    public void setMultasAcumuladas(double multasAcumuladas) {
        this.multasAcumuladas = multasAcumuladas;
    }


    //============Termino Getter and Setters==================

    @Override
    public String toString() {
        return "RUT: " + run + " | " + nombre + " " + apellido + " | Depto " + numeroDepartamento;
    }
    //Validaciones cambios por nombre y apellido
    //public String getNombreCompleto(){
    //    return this.nombre +" "+ this.seguNombre +" "+
    //            this.apellidoPat +" " + this.apellidoMat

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

    //=====Metodo Abstracto(Arrendador y Propietario)=======

    public abstract String getTipo();

    // calcularTotalAPagar() viene de la interfaz Calculable y lo implementa cada subclase.

    // Período de alojamiento en texto. Por defecto no aplica; Arrendatario lo redefine.
    public String getPeriodoAlojamiento() {
        return "No aplica";
    }



}
