import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Cirugia veterinaria con normas de programacion adicionales. */
public class Cirugia extends CitaVeterinaria {
    public static final int PRECIO_HORA = 9000;
    public static final int ANESTESIA_POR_KG = 150;
    public static final LocalTime FIN_MANANA = LocalTime.of(14, 0);
    public static final int DURACION_MINIMA = 30;
    public static final int DURACION_MAXIMA = 240;

    private final String intervencion;

    /**
     * @throws ArgumentoException si los datos de la cirugia no son validos
     */
    public Cirugia(Mascota mascota, Veterinario veterinario, LocalDate fecha,
                   LocalTime inicio, int duracion, String intervencion)
            throws ArgumentoException {
        super(mascota, veterinario, fecha, inicio, duracion);
        if (intervencion == null || intervencion.isBlank()) {
            throw new ArgumentoException("Intervencion no valida");
        }
        this.intervencion = intervencion;
    }

    public String getIntervencion() { return intervencion; }

    @Override
    public Especialidad especialidadRequerida() { return Especialidad.CIRUGIA; }

    @Override
    public int precio() {
        return PRECIO_HORA * getDuracion() / 60
                + ANESTESIA_POR_KG * getMascota().getPeso() / 1000;
    }

    @Override
    public String getTipo() { return "Cirugia"; }

    @Override
    public String descripcion() { return intervencion; }

    /** La cirugia debe pedirse el dia anterior, acabar antes de las 14 y durar tramos de 30. */
    @Override
    protected void comprobarNormasPropias(LocalDateTime ahora) throws ClinicaException {
        if (!getFecha().isAfter(ahora.toLocalDate())) {
            throw new ClinicaException("La cirugia debe programarse al menos el dia anterior");
        }
        if (getFin().isAfter(FIN_MANANA)) {
            throw new ClinicaException("La cirugia debe terminar antes de las 14:00");
        }
        if (getDuracion() < DURACION_MINIMA
                || getDuracion() > DURACION_MAXIMA
                || getDuracion() % 30 != 0) {
            throw new ClinicaException("La duracion de la cirugia debe ser de 30 a 240 en tramos de 30");
        }
    }

    @Override
    public Cirugia conInicio(LocalTime nuevoInicio) throws ArgumentoException {
        return new Cirugia(getMascota(), getVeterinario(), getFecha(),
                nuevoInicio, getDuracion(), intervencion);
    }
}
