import java.time.LocalDate;
import java.time.LocalTime;

public abstract class CitaVeterinaria extends Cita{
    private final Mascota mascota;
    private final Veterinario veterinario;
    private Resultado resultado;
    private String notas;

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

    public Mascota getMascota() {
        return mascota;
    }

    public Veterinario getVeterinario() {
        return veterinario;
    }

    public Resultado getResultado() {
        return resultado;
    }

    public String getNotas() {
        return notas;
    }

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

    public abstract Especialidad especialidadRequerida();

    public abstract int precio();

    public abstract String getTipo();

    public abstract String descripcion();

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

    public int ingreso(){
        if(resultado == Resultado.ATENDIDA){
            return precio();
        }
        return 0;
    }

    @Override
    public abstract CitaVeterinaria conInicio(LocalTime nuevoInicio) throws ArgumentoException;

    @Override
    public String toString() {
        return super.toString()
                + " |Mascota: " + mascota.getNombre()
                + " | Veterinario: " + veterinario.getNombre()
                + " |Tipo: " +  getTipo()
                + " |Resultado: " + resultado;
    }
}
