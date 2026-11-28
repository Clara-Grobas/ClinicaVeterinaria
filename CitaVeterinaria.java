import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Clase base de las consultas y cirugias veterinarias. */
public abstract class CitaVeterinaria extends Cita {
    private final Mascota mascota;
    private final Veterinario veterinario;
    private Resultado resultado;
    private String notas;

    /**
     * Crea una cita cuyo cliente es el identificador de la mascota.
     * @throws ArgumentoException si algun dato es invalido
     */
    protected CitaVeterinaria(Mascota mascota, Veterinario veterinario,
                              LocalDate fecha, LocalTime inicio, int duracion)
            throws ArgumentoException {
        super(clienteDe(mascota), fecha, inicio, duracion);
        if (veterinario == null) {
            throw new ArgumentoException("Veterinario no valido");
        }
        this.mascota = mascota;
        this.veterinario = veterinario;
        this.resultado = null;
        this.notas = "";
    }

    private static String clienteDe(Mascota mascota) throws ArgumentoException {
        if (mascota == null) {
            throw new ArgumentoException("Mascota no valida");
        }
        return mascota.getId();
    }

    public Mascota getMascota() { return mascota; }
    public Veterinario getVeterinario() { return veterinario; }
    public Resultado getResultado() { return resultado; }
    public String getNotas() { return notas; }

    /** Comprueba las normas comunes en el orden indicado y luego las propias. */
    public final void comprobarNormas(LocalDateTime ahora) throws ClinicaException {
        if (ahora == null) {
            throw new ClinicaException("Fecha actual no valida");
        }
        if (getFecha().getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw new ClinicaException("La clinica cierra los domingos");
        }
        if (getInicio().isBefore(LocalTime.of(9, 0))
                || getFin().isAfter(LocalTime.of(20, 0))
                || !getFin().isAfter(getInicio())) {
            throw new ClinicaException("La cita esta fuera del horario");
        }
        LocalDateTime comienzo = LocalDateTime.of(getFecha(), getInicio());
        if (comienzo.isBefore(ahora)) {
            throw new ClinicaException("No se pueden programar citas en el pasado");
        }
        try {
            if (!veterinario.puedeAtender(especialidadRequerida())) {
                throw new ClinicaException("El veterinario no tiene la especialidad necesaria");
            }
        } catch (ArgumentoException e) {
            throw new ClinicaException("Especialidad no valida");
        }
        comprobarNormasPropias(ahora);
    }

    /** Por defecto no hay normas adicionales. */
    protected void comprobarNormasPropias(LocalDateTime ahora) throws ClinicaException {
    }

    public abstract Especialidad especialidadRequerida();
    public abstract int precio();
    public abstract String getTipo();
    public abstract String descripcion();

    /** Guarda el resultado y las notas de una cita que no estaba terminada. */
    public void terminar(Resultado resultado, String notas) throws ArgumentoException {
        if (resultado == null) {
            throw new ArgumentoException("Resultado no valido");
        }
        if (this.resultado != null) {
            throw new ArgumentoException("La cita ya esta terminada");
        }
        this.resultado = resultado;
        this.notas = notas == null ? "" : notas;
    }

    /** Solo las citas atendidas generan ingresos. */
    public int ingreso() {
        return resultado == Resultado.ATENDIDA ? precio() : 0;
    }

    /** Devuelve un campo de texto, admitiendo vacios cuando se indica. */
    protected String texto(String s, String que, boolean vacioPermitido) {
        if (que == null || (!vacioPermitido && que.isBlank())) {
            return s + ": (sin datos)";
        }
        return s + ": " + que;
    }

    /** Devuelve los datos compartidos por consultas y cirugias. */
    protected String camposComunes() {
        return super.toString()
                + " | " + texto("Mascota", mascota.getNombre(), false)
                + " | " + texto("Veterinario", veterinario.getNombre(), false)
                + " | " + texto("Resultado", String.valueOf(resultado), true);
    }

    @Override
    public abstract CitaVeterinaria conInicio(LocalTime nuevoInicio) throws ArgumentoException;

    @Override
    public String toString() {
        return camposComunes()
                + " | " + texto("Tipo", getTipo(), false)
                + " | " + texto("Descripcion", descripcion(), true);
    }
}
