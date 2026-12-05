package cl.condominio.app.gestorcondominio.dao;

import cl.condominio.app.gestorcondominio.modelo.Persona;

import java.util.List;

public interface PersonaDAO {

    List<Persona> obtenerTodos()throws PersistenciaException;

    void insertar(Persona persona)throws PersistenciaException;
    void actualizar(Persona persona)throws PersistenciaException;
    void eliminar(Persona persona)throws PersistenciaException;
}
