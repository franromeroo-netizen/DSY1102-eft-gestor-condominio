package cl.condominio.app.gestorcondominio.modelo;

public class Departamento {
    private int numero, piso;

    public Departamento(int numero, int piso) {
        this.numero = numero;
        this.piso = piso;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public int getPiso() {
        return piso;
    }

    public void setPiso(int piso) {
        this.piso = piso;
    }

    //Crear una lista(?)

    //Validaciones si ya existe ese depto o no

}
