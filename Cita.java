import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * TAD Cita
 * Representa una cita de una clinica veterinaria
 * Es una clase inmutable: ningun metodo modifica sus atributos
 * Invariante:
 *  - El cliente no es nulo ni esta vacio
 *  - La duracion es mayor que cero
 *  - La hora de fin se calcula sumando la duracion al inicio
 */
public abstract class Cita implements Serializable {
    private final String cliente;
    private final LocalDate fecha;
    private final LocalTime inicio;
    private final int duracion;

    /**
     * Crea una nueva cita
     *
     * @param cliente el cliente que ha pedido la cita
     * @param fecha la fecha de la cita
     * @param inicio la hora a la que comienza la cita
     * @param duracion cuanto dura la cita en minutos
     * @throws ArgumentoException si alguna de las precondiciones no se cumple
     */
    protected Cita(String cliente, LocalDate fecha, LocalTime inicio, int duracion) throws ArgumentoException {
        if (cliente == null || cliente.isBlank()) {
            throw new ArgumentoException("Cliente no valido");
        }
        if (fecha == null || inicio == null) {
            throw new ArgumentoException("La fecha o el inicio no son validos");
        }
        if (duracion <= 0) {
            throw new ArgumentoException("Duracion no valida");
        }
        this.cliente = cliente;
        this.fecha = fecha;
        this.inicio = inicio;
        this.duracion = duracion;
    }


    public final String getCliente() {
        return cliente;
    }

    public final LocalDate getFecha() {
        return fecha;
    }

    public final LocalTime getInicio() {
        return inicio;
    }

    public final int getDuracion() {
        return duracion;
    }

    public final LocalTime getFin() {
        return inicio.plusMinutes(duracion);
    }
    /**
     * Crea una copia del mismo tipo y con los mismos datos, salvo la hora de inicio.
     */
    public abstract Cita conInicio(LocalTime nuevoInicio) throws ArgumentoException;

    @Override
    public String toString() {
        return cliente + " | " + fecha + " | " + inicio + "-" + getFin()
                + " (" + duracion + " minutos)";
    }
}
