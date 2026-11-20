import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Clase que representa una cirugia veterinaria.
 * Guarda la intervencion y calcula el precio de la operacion.
 */
public class Cirugia extends CitaVeterinaria{
    public static final int PRECIO_HORA = 9000;
    public static final int ANESTESIA_POR_KG = 150;

    private final String intervencion;

    /**
     * Constructor de una cirugia veterinaria.
     *
     * @param cliente nombre del cliente
     * @param fecha fecha de la cirugia
     * @param inicio hora de inicio
     * @param duracion duracion en minutos
     * @param mascota mascota que sera operada
     * @param veterinario veterinario encargado
     * @param intervencion nombre de la intervencion
     * @throws ArgumentoException si algun dato no es valido
     */
    public Cirugia(String cliente, LocalDate fecha, LocalTime inicio, int duracion, Mascota mascota, Veterinario veterinario, String intervencion) throws ArgumentoException {
        super(cliente, fecha, inicio, duracion, mascota, veterinario);

        if (intervencion == null || intervencion.isBlank()) {
            throw new ArgumentoException("Intervencion no valida");
        }

        this.intervencion = intervencion;
    }

    /**
     * Devuelve la especialidad necesaria para realizar la cirugia.
     *
     * @return especialidad CIRUGIA
     */
    @Override
    public Especialidad especialidadRequerida() {
        return Especialidad.CIRUGIA;
    }

    /**
     * Calcula el precio de la cirugia segun su duracion
     * y el peso de la mascota.
     *
     * @return precio de la cirugia en centimos
     */
    @Override
    public int precio() {
        return PRECIO_HORA * getDuracion() / 60 + ANESTESIA_POR_KG * getMascota().getPeso() / 1000;
    }

    /**
     * Devuelve el tipo de cita.
     *
     * @return texto Cirugia
     */
    @Override
    public String getTipo() {
        return "Cirugia";
    }

    /**
     * Devuelve el nombre de la intervencion.
     *
     * @return descripcion de la intervencion
     */
    @Override
    public String descripcion() {
        return intervencion;
    }

    /**
     * Crea una nueva cirugia con otra hora de inicio.
     * Mantiene los demas datos de la cirugia original.
     *
     * @param nuevoInicio nueva hora de inicio
     * @return nueva cirugia con la hora modificada
     * @throws ArgumentoException si la nueva hora no es valida
     */
    @Override
    public Cirugia conInicio(LocalTime nuevoInicio) throws ArgumentoException {
        return new Cirugia(getCliente(), getFecha(), nuevoInicio, getDuracion(), getMascota(), getVeterinario(), intervencion);
    }
}
