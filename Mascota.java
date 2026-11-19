import java.io.Serializable;
import java.time.LocalDate;
import java.time.Period;

/**
 * Mascota de un cliente de la clinica.
 * Es inmutable: los datos no cambian una vez dada de alta.
 * Invariante:
 *  - El id, el nombre y el propietario no son nulos ni estan vacios
 *  - La especie y la fecha de nacimiento no son nulas
 *  - El peso (en gramos) es mayor que cero
 */
public class Mascota implements Serializable {
    private final String id;
    private final String nombre;
    private final String propietario;
    private final Especie especie;
    private final LocalDate nacimiento;
    private final int peso;

    /**
     * Crea una mascota
     * @param id identificador de la mascota
     * @param nombre nombre de la mascota
     * @param propietario nombre del propietario
     * @param especie especie de la mascota
     * @param nacimiento fecha de nacimiento
     * @param peso peso en gramos
     * @throws ArgumentoException si algun dato es nulo o imposible
     */
    public Mascota(String id, String nombre, String propietario, Especie especie,
                   LocalDate nacimiento, int peso) throws ArgumentoException {
        if (id == null || id.isBlank()) {
            throw new ArgumentoException("Identificador no valido");
        }
        if (nombre == null || nombre.isBlank()) {
            throw new ArgumentoException("Nombre no valido");
        }
        if (propietario == null || propietario.isBlank()) {
            throw new ArgumentoException("Propietario no valido");
        }
        if (especie == null) {
            throw new ArgumentoException("Especie no valida");
        }
        if (nacimiento == null) {
            throw new ArgumentoException("Fecha de nacimiento no valida");
        }
        if (peso <= 0) {
            throw new ArgumentoException("Peso no valido");
        }
        this.id = id;
        this.nombre = nombre;
        this.propietario = propietario;
        this.especie = especie;
        this.nacimiento = nacimiento;
        this.peso = peso;
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getPropietario() {
        return propietario;
    }

    public Especie getEspecie() {
        return especie;
    }

    public LocalDate getNacimiento() {
        return nacimiento;
    }

    public int getPeso() {
        return peso;
    }

    /**
     * Calcula los años cumplidos de la mascota
     * @param hoy la fecha en la que se calcula la edad
     * @return los años cumplidos en esa fecha
     * @throws ArgumentoException si la fecha es nula o anterior al nacimiento
     */
    public int getEdad(LocalDate hoy) throws ArgumentoException {
        if (hoy == null || hoy.isBefore(nacimiento)) {
            throw new ArgumentoException("Fecha no valida");
        }
        return Period.between(nacimiento, hoy).getYears();
    }

    @Override
    public String toString() {
        return id + " " + nombre + " (" + especie + ") - " + propietario;
    }
}