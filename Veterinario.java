import java.io.Serializable;
import java.time.LocalTime;

/**
 * Veterinario de la clinica, con su propia agenda.
 * Invariante:
 *  - El codigo y el nombre no son nulos ni estan vacios
 *  - La especialidad no es nula
 *  - La agenda tiene el horario de la clinica (de 9:00 a 20:00)
 */
public class Veterinario implements Serializable {
    private final String codigo;
    private final String nombre;
    private final Especialidad especialidad;
    private final Agenda agenda;

    /**
     * Crea un veterinario con su agenda vacia
     * @param codigo codigo del veterinario
     * @param nombre nombre del veterinario
     * @param especialidad especialidad del veterinario
     * @throws ArgumentoException si algun dato es nulo o esta vacio
     */
    public Veterinario(String codigo, String nombre, Especialidad especialidad) throws ArgumentoException {
        if (codigo == null || codigo.isBlank()) {
            throw new ArgumentoException("Codigo no valido");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new ArgumentoException("Nombre no valido");
        }
        if (especialidad == null) {
            throw new ArgumentoException("Especialidad no valida");
        }
        this.codigo = codigo;
        this.nombre = nombre;
        this.especialidad = especialidad;
        this.agenda = new Agenda(LocalTime.of(9, 0), LocalTime.of(20, 0));
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public Especialidad getEspecialidad() {
        return especialidad;
    }

    public Agenda getAgenda() {
        return agenda;
    }

    /**
     * Comprueba si puede atender una cita que exige una especialidad.
     * Puede atenderla si la especialidad exigida es General o es la suya.
     * @param requerida la especialidad que exige la cita
     * @return true si puede atenderla
     * @throws ArgumentoException si la especialidad es nula
     */
    public boolean puedeAtender(Especialidad requerida) throws ArgumentoException {
        if (requerida == null) {
            throw new ArgumentoException("Especialidad no valida");
        }
        return requerida == Especialidad.GENERAL || requerida == especialidad;
    }

    @Override
    public String toString() {
        return codigo + " " + nombre + " (" + especialidad + ")";
    }
}