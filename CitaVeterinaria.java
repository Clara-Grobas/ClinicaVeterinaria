import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Clase abstracta que representa una cita veterinaria.
 * Guarda la mascota, el veterinario y el resultado de la cita.
 */
public abstract class CitaVeterinaria extends Cita{
    private final Mascota mascota;
    private final Veterinario veterinario;
    private Resultado resultado;
    private String notas;

    /**
     * Constructor de una cita veterinaria.
     *
     * @param cliente nombre del cliente
     * @param fecha fecha de la cita
     * @param inicio hora de inicio
     * @param duracion duracion en minutos
     * @param mascota mascota que sera atendida
     * @param veterinario veterinario encargado
     * @throws ArgumentoException si la mascota o el veterinario son null,o si los datos de la cita no son validos
     */
    protected CitaVeterinaria(String cliente, LocalDate fecha, LocalTime inicio, int duracion, Mascota mascota, Veterinario veterinario) throws ArgumentoException {
        super(cliente, fecha, inicio, duracion);

        if(mascota == null){
            throw new ArgumentoException("Mascota no valida");
        }
        if(veterinario == null){
            throw new ArgumentoException("Veterinario no valido");
        }

        this.mascota = mascota;
        this.veterinario = veterinario;
        this.resultado = null;
        this.notas = "";
    }

    /**
     * Devuelve la mascota de la cita.
     *
     * @return mascota de la cita
     */
    public Mascota getMascota() {
        return mascota;
    }

    /**
     * Devuelve el veterinario encargado de la cita.
     *
     * @return veterinario de la cita
     */
    public Veterinario getVeterinario() {
        return veterinario;
    }

    /**
     * Devuelve el resultado de la cita.
     *
     * @return resultado de la cita o null si esta pendiente
     */
    public Resultado getResultado() {
        return resultado;
    }

    /**
     * Devuelve las notas de la cita.
     *
     * @return notas de la cita
     */
    public String getNotas() {
        return notas;
    }

    /**
     * Comprueba que la cita cumple las normas de la clinica.
     * Revisa el horario, la fecha y la especialidad del veterinario.
     * Si es una cirugia, tambien comprueba su duracion y hora de fin.
     *
     * @param hoy fecha actual
     * @param ahora hora actual
     * @throws ClinicaException si la cita no cumple alguna norma
     */
    public final void comprobarNormas(LocalDate hoy, LocalTime ahora) throws ClinicaException{
        if(getFecha().getDayOfWeek() == java.time.DayOfWeek.SUNDAY) {
            throw new ClinicaException("La clínica cierra los domingos.");
        }

        if (getInicio().isBefore(LocalTime.of(9, 0)) || getFin().isAfter(LocalTime.of(20, 0))) {
            throw new ClinicaException("La cita esta fuera del horario");
        }

        if (this instanceof Cirugia) {
            if (getDuracion() < 30 || getDuracion() > 240) {
                throw new ClinicaException("La duracion de la cirugia no es valida");
            }

            if (getFin().isAfter(LocalTime.of(14, 0))) {
                throw new ClinicaException("La cirugia debe terminar antes de las 14:00");
            }
        }

        if (getFecha().isBefore(hoy) || (getFecha().equals(hoy) && getInicio().isBefore(ahora))) {
            throw new ClinicaException("No se pueden programar citas en el pasado");
        }

        try {
            if (!veterinario.puedeAtender(especialidadRequerida())) {
                throw new ClinicaException("El veterinario no tiene la especialidad necesaria");
            }
        } catch (ArgumentoException e) {
            throw new ClinicaException("Especialidad no valida");
        }
    }

    /**
     * Devuelve la especialidad necesaria para atender la cita.
     *
     * @return especialidad requerida
     */
    public abstract Especialidad especialidadRequerida();

    /**
     * Devuelve el precio de la cita en centimos.
     *
     * @return precio de la cita
     */
    public abstract int precio();

    /**
     * Devuelve el tipo de cita.
     *
     * @return tipo de cita
     */

    public abstract String getTipo();

    /**
     * Devuelve la descripcion de la cita.
     *
     * @return descripcion de la cita
     */
    public abstract String descripcion();

    /**
     * Termina la cita guardando su resultado y sus notas.
     *
     * @param resultado resultado de la cita
     * @param notas notas de la cita
     * @throws ClinicaException si el resultado es null o la cita ya esta terminada
     */
    public void terminar(Resultado resultado, String notas) throws ClinicaException{
        if(resultado == null){
            throw new ClinicaException("Resultado no valido");
        }
        if(this.resultado != null){
            throw new ClinicaException("La cita ya esta terminada");
        }

        this.resultado = resultado;
        this.notas = notas == null? "" : notas;
    }

    /**
     * Calcula el ingreso generado por la cita.
     * Solo genera ingresos si ha sido atendida.
     *
     * @return precio de la cita si fue atendida, o 0 en otro caso
     */
    public int ingreso(){
        if(resultado == Resultado.ATENDIDA){
            return precio();
        }
        return 0;
    }

    /**
     * Crea una nueva cita con otra hora de inicio.
     * Mantiene los demas datos de la cita original.
     *
     * @param nuevoInicio nueva hora de inicio
     * @return nueva cita con la hora modificada
     * @throws ArgumentoException si la nueva hora no es valida
     */
    @Override
    public abstract CitaVeterinaria conInicio(LocalTime nuevoInicio) throws ArgumentoException;

    /**
     * Devuelve los datos principales de la cita en forma de texto.
     *
     * @return informacion de la cita
     */
    @Override
    public String toString() {
        return super.toString()
                + " |Mascota: " + mascota.getNombre()
                + " | Veterinario: " + veterinario.getNombre()
                + " |Tipo: " +  getTipo()
                + " |Resultado: " + resultado;
    }
}
