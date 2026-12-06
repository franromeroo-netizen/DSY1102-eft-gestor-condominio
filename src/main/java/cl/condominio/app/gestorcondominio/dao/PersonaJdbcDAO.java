package cl.condominio.app.gestorcondominio.dao;

import cl.condominio.app.gestorcondominio.conexion.ConexionBD;
import cl.condominio.app.gestorcondominio.modelo.Arrendatario;
import cl.condominio.app.gestorcondominio.modelo.Persona;
import cl.condominio.app.gestorcondominio.modelo.Propietario;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PersonaJdbcDAO implements PersonaDAO {

    // Números del catálogo tipo_persona de la base de datos
    private static final int TIPO_PROPIETARIO = 1;
    private static final int TIPO_ARRENDATARIO = 2;

    @Override
    public List<Persona> obtenerTodos() throws PersistenciaException {

        String sql = "SELECT p.*, a.fecha_inicio, a.fecha_fin FROM persona p " +
                "LEFT JOIN arriendo a ON a.run = p.run ORDER BY p.numero_departamento";

        List<Persona> personas = new ArrayList<>();

        // try-with-resources: la conexión, la sentencia y el resultado se cierran solos
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int tipo = rs.getInt("id_tipo");
                String run = rs.getString("run");
                String nombre = rs.getString("nombre");
                String apellido = rs.getString("apellido");
                String correo = rs.getString("correo");
                int numeroContacto = rs.getInt("numero_contacto");
                int numeroDepartamento = rs.getInt("numero_departamento");
                double multas = rs.getDouble("multas_acumuladas");

                // Según el tipo guardado se crea un Propietario o un Arrendatario (ambos son Persona)
                Persona persona;
                if (tipo == TIPO_PROPIETARIO) {
                    persona = new Propietario(run, nombre, apellido, correo, numeroContacto, numeroDepartamento, multas);
                } else if (tipo == TIPO_ARRENDATARIO) {
                    Date inicio = rs.getDate("fecha_inicio");
                    Date fin = rs.getDate("fecha_fin");
                    if (inicio == null || fin == null) {
                        throw new SQLException("El arrendatario " + run + " no tiene fechas de alojamiento");
                    }
                    persona = new Arrendatario(run, nombre, apellido, correo, numeroContacto, numeroDepartamento,
                            multas, inicio.toLocalDate(), fin.toLocalDate());
                } else {
                    throw new SQLException("Tipo de persona desconocido");
                }
                personas.add(persona);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron cargar los residentes desde la base de datos ", e);
        }

        return personas;
    }

    @Override
    public void insertar(Persona persona) throws PersistenciaException {

        String sql = "INSERT INTO persona(run,id_tipo,nombre,apellido,correo,numero_contacto,numero_departamento,multas_acumuladas)" +
                "VALUES(?,?,?,?,?,?,?,?)";

        try (Connection conexion = ConexionBD.getConnection()) {

            // Transacción: se guarda la persona y su período de alojamiento, o no se guarda nada
            conexion.setAutoCommit(false);
            try (PreparedStatement ps = conexion.prepareStatement(sql)) {

                ps.setString(1, persona.getRun());
                ps.setInt(2, obtenerIdTipo(persona));
                ps.setString(3, persona.getNombre());
                ps.setString(4, persona.getApellido());
                ps.setString(5, persona.getCorreo());
                ps.setInt(6, persona.getNumeroContacto());
                ps.setInt(7, persona.getNumeroDepartamento());
                ps.setDouble(8, persona.getMultasAcumuladas());

                // executeUpdate devuelve las filas afectadas: si es 0, no se guardó nada
                int filas = ps.executeUpdate();
                if (filas == 0) {
                    throw new PersistenciaException("No se pudo registrar el residente, no se insertó ninguna fila");
                }

                if (persona instanceof Arrendatario) {
                    insertarArriendo(conexion, (Arrendatario) persona);
                }
                conexion.commit();

            } catch (SQLException | PersistenciaException e) {
                conexion.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo registrar el residente en la base de datos ", e);
        }
    }

    @Override
    public void actualizar(Persona persona) throws PersistenciaException {

        String sql = "UPDATE persona SET id_tipo = ?, nombre = ?, apellido = ?, correo = ?, " +
                "numero_contacto = ?, numero_departamento = ?, multas_acumuladas = ? WHERE run = ?";

        try (Connection conexion = ConexionBD.getConnection()) {

            conexion.setAutoCommit(false);
            try (PreparedStatement ps = conexion.prepareStatement(sql)) {

                ps.setInt(1, obtenerIdTipo(persona));
                ps.setString(2, persona.getNombre());
                ps.setString(3, persona.getApellido());
                ps.setString(4, persona.getCorreo());
                ps.setInt(5, persona.getNumeroContacto());
                ps.setInt(6, persona.getNumeroDepartamento());
                ps.setDouble(7, persona.getMultasAcumuladas());
                ps.setString(8, persona.getRun());

                int filas = ps.executeUpdate();
                if (filas == 0) {
                    throw new PersistenciaException("No se pudo actualizar el residente, el registro ya no existe");
                }

                // Arrendatario: se guarda su período. Propietario: se borra el período si tenía uno.
                if (persona instanceof Arrendatario) {
                    guardarArriendo(conexion, (Arrendatario) persona);
                } else {
                    eliminarArriendo(conexion, persona.getRun());
                }
                conexion.commit();

            } catch (SQLException | PersistenciaException e) {
                conexion.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el residente en la base de datos ", e);
        }
    }

    @Override
    public void eliminar(Persona persona) throws PersistenciaException {

        String sql = "DELETE FROM persona WHERE run = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, persona.getRun());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new PersistenciaException("No se pudo eliminar el residente, el registro ya no existe");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el residente de la base de datos ", e);
        }
    }

    // ---------- período de alojamiento (tabla arriendo) ----------

    private void insertarArriendo(Connection conexion, Arrendatario arrendatario) throws SQLException {
        String sql = "INSERT INTO arriendo(run, fecha_inicio, fecha_fin) VALUES(?,?,?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, arrendatario.getRun());
            ps.setDate(2, Date.valueOf(arrendatario.getFechaInicioAlojamiento()));
            ps.setDate(3, Date.valueOf(arrendatario.getFechaFinAlojamiento()));
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo registrar el período de alojamiento");
            }
        }
    }

    // Si el arrendatario ya tenía período se actualiza; si no (venía de ser propietario) se inserta
    private void guardarArriendo(Connection conexion, Arrendatario arrendatario) throws SQLException {
        String sql = "UPDATE arriendo SET fecha_inicio = ?, fecha_fin = ? WHERE run = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(arrendatario.getFechaInicioAlojamiento()));
            ps.setDate(2, Date.valueOf(arrendatario.getFechaFinAlojamiento()));
            ps.setString(3, arrendatario.getRun());
            if (ps.executeUpdate() == 0) {
                insertarArriendo(conexion, arrendatario);
            }
        }
    }

    private void eliminarArriendo(Connection conexion, String run) throws SQLException {
        String sql = "DELETE FROM arriendo WHERE run = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, run);
            ps.executeUpdate(); // 0 filas es normal: un propietario no tiene período
        }
    }

    // Convierte el tipo del objeto (Propietario o Arrendatario) en el número del catálogo tipo_persona
    private int obtenerIdTipo(Persona persona) throws SQLException {
        if (persona instanceof Propietario) {
            return TIPO_PROPIETARIO;
        } else if (persona instanceof Arrendatario) {
            return TIPO_ARRENDATARIO;
        }
        throw new SQLException("Tipo de persona desconocido.");
    }
}
