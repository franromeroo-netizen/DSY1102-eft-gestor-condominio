package cl.condominio.app.gestorcondominio.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    // Datos de conexión (valores por defecto de XAMPP):
    //   MySQL -> jdbc:mysql://<servidor>:<puerto>/<base_de_datos>
    // useSSL=false evita avisos de seguridad en un servidor local sin SSL.
    private static final String URL =
            "jdbc:mysql://localhost:3306/condominio?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private ConexionBD() {
    }

    // Devuelve una conexión abierta a la base de datos. Quien la utiliza debe cerrarla.
    // Lanza SQLException si no es posible conectarse.
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    // Cierra una conexión sin lanzar error si ya estaba cerrada o es null.
    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                // no hay nada más que hacer si falla el cierre
            }
        }
    }
}
