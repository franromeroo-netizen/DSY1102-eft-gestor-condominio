package cl.condominio.app.gestorcondominio.dao;

import cl.condominio.app.gestorcondominio.modelo.Persona;

import java.util.ArrayList;
import java.util.List;

public class PersonaRepository {

    private final PersonaDAO dao;

    // Lista en memoria con los residentes (Propietarios y Arrendatarios juntos, ambos son Persona)
    private final List<Persona> personas = new ArrayList<>();

    // Pasa a true solo si los datos se leyeron bien desde MySQL.
    // Si es false no se deja registrar, modificar ni eliminar (igual que en el proyecto del profesor).
    private boolean disponible;

    public PersonaRepository(PersonaDAO dao) {
        this.dao = dao;
    }

    // Lee los residentes desde MySQL y los deja en la lista en memoria
    public void cargar() throws PersistenciaException {
        disponible = false;

        // Primero leemos a una lista aparte: si falla, la lista en memoria no se pierde
        List<Persona> cargadas = new ArrayList<>(dao.obtenerTodos());

        personas.clear();
        personas.addAll(cargadas);

        disponible = true;
    }

    // Devuelve una copia (solo lectura) de la lista
    public List<Persona> listar() {
        return List.copyOf(personas);
    }

    // Registra un residente nuevo
    public void registrar(Persona nueva) throws PersistenciaException {
        verificarDisponible();
        validarReglas(nueva, null);

        // Primero se guarda en la base de datos; solo si resulta bien se agrega a la lista en memoria
        dao.insertar(nueva);
        personas.add(nueva);
    }

    // Modifica un residente: reemplaza al "original" por la versión "nueva" (las multas van dentro de "nueva")
    public void modificar(Persona original, Persona nueva) throws PersistenciaException {
        verificarDisponible();

        int posicion = buscarPosicion(original.getRun());
        if (posicion == -1) {
            throw new IllegalArgumentException("El residente seleccionado no está registrado.");
        }
        if (!original.getRun().equals(nueva.getRun())) {
            throw new IllegalArgumentException("El RUT de un residente registrado no se puede modificar.");
        }
        validarReglas(nueva, original);

        dao.actualizar(nueva);
        personas.set(posicion, nueva);
    }

    // Elimina un residente
    public void eliminar(Persona persona) throws PersistenciaException {
        verificarDisponible();

        int posicion = buscarPosicion(persona.getRun());
        if (posicion == -1) {
            throw new IllegalArgumentException("El residente seleccionado no está registrado.");
        }

        dao.eliminar(persona);
        personas.remove(posicion);
    }

    // ---------- apoyo ----------

    private void verificarDisponible() throws PersistenciaException {
        if (!disponible) {
            throw new PersistenciaException("No se cargaron los datos desde la base de datos. Corrija el error y reinicie.");
        }
    }

    // Busca un residente por RUT y devuelve su posición en la lista (-1 si no está)
    private int buscarPosicion(String run) {
        for (int i = 0; i < personas.size(); i++) {
            if (personas.get(i).getRun().equals(run)) {
                return i;
            }
        }
        return -1;
    }

    // Reglas del condominio: un RUT en un solo departamento y un solo residente por departamento.
    // "ignorar" es el residente que se está modificando (null si es uno nuevo).
    private void validarReglas(Persona nueva, Persona ignorar) {
        for (Persona existente : personas) {
            if (ignorar != null && existente.getRun().equals(ignorar.getRun())) {
                continue;
            }
            if (existente.getRun().equals(nueva.getRun())) {
                throw new IllegalArgumentException("El RUT " + nueva.getRun()
                        + " ya está registrado en el departamento " + existente.getNumeroDepartamento() + ".");
            }
            if (existente.getNumeroDepartamento() == nueva.getNumeroDepartamento()) {
                throw new IllegalArgumentException("El departamento " + nueva.getNumeroDepartamento()
                        + " ya está ocupado por " + existente.getNombre() + " " + existente.getApellido() + ".");
            }
        }
    }
}
