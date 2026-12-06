package cl.condominio.app.gestorcondominio.modelo;

import java.util.Locale;

//Entender esto ya que pedi ayuda

public class GastosComunes {

    public static final double GASTO_COMUN = 80000;
    public static final double LUZ = 15000;
    public static final double AGUA = 10000;

    // Recargo que se aplica a los gastos fijos de un arrendatario (10 %)
    public static final double RECARGO_ARRENDATARIO = 0.10;

    // Suma de los tres gastos fijos = 105.000
    public static double calcularSubtotal() {
        return GASTO_COMUN + LUZ + AGUA;
    }

    // Convierte un número como 105000.0 en el texto "$105.000"
    public static String formatear(double monto) {
        // %,.0f = número con separador de miles y sin decimales.
        // Locale.US fuerza que el separador sea coma, y después la cambiamos por punto (estilo chileno).
        return "$" + String.format(Locale.US, "%,.0f", monto).replace(",", ".");
    }
}
