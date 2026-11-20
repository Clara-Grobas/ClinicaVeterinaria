import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Clase que representa una consulta veterinaria.
 * Calcula la duracion segun la especie de la mascota.
 */
public class Consulta extends CitaVeterinaria{
    public static final int PRECIO = 3500;
    private final String motivo;

    /**
     * Constructor de una consulta veterinaria.
     *
     * @param cliente nombre del cliente
     * @param fecha fecha de la consulta
     * @param inicio hora de inicio
     * @param mascota mascota que sera atendida
     * @param veterinario veterinario encargado
     * @param motivo motivo de la consulta
     * @throws ArgumentoException si algun dato no es valido
     */
    public Consulta(String cliente, LocalDate fecha, LocalTime inicio, Mascota mascota, Veterinario veterinario, String motivo) throws ArgumentoException {
        super(cliente, fecha, inicio, duracionConsulta(mascota), mascota, veterinario);

        if(motivo == null || motivo.isEmpty()){
            throw new ArgumentoException("Motivo no valido");
        }
        this.motivo = motivo;
    }

    /**
     * Calcula la duracion de la consulta segun la especie.
     *
     * @param mascota mascota que sera atendida
     * @return duracion de la consulta en minutos
     * @throws ArgumentoException si la mascota es null
     */
    private static int duracionConsulta(Mascota mascota) throws ArgumentoException{
        if(mascota == null) {
            throw new ArgumentoException("Mascota no valida");
        }
        return mascota.getEspecie().getDuracionConsulta();
    }

    /**
     * Devuelve la especialidad necesaria para atender la consulta.
     *
     * @return especialidad requerida
     */
    @Override
    public Especialidad especialidadRequerida() {
        return getMascota().getEspecie().getEspecialidad();
    }

    /**
     * Devuelve el precio de la consulta.
     *
     * @return precio de la consulta en centimos
     */
    @Override
    public int precio() {
        return PRECIO;
    }

    /**
     * Devuelve el tipo de cita.
     *
     * @return texto Consulta
     */
    @Override
    public String getTipo() {
        return "Consulta";
    }

    /**
     * Devuelve el motivo de la consulta.
     *
     * @return motivo de la consulta
     */
    @Override
    public String descripcion() {
        return motivo;
    }

    /**
     * Crea una nueva consulta con otra hora de inicio.
     * Mantiene los demas datos de la consulta original.
     *
     * @param nuevoInicio nueva hora de inicio
     * @return nueva consulta con la hora modificada
     * @throws ArgumentoException si la nueva hora no es valida
     */
    @Override
    public Consulta conInicio(LocalTime nuevoInicio) throws ArgumentoException {
        return new Consulta(getCliente(), getFecha(), nuevoInicio, getMascota(), getVeterinario(), motivo);
    }
}
