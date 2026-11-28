import java.time.LocalDate;
import java.time.LocalTime;

/** Consulta veterinaria con duracion y especialidad segun la especie. */
public class Consulta extends CitaVeterinaria {
    public static final int PRECIO = 3500;
    private final String motivo;

    /**
     * @throws ArgumentoException si la mascota, el veterinario o el motivo no son validos
     */
    public Consulta(Mascota mascota, Veterinario veterinario, LocalDate fecha,
                    LocalTime inicio, String motivo) throws ArgumentoException {
        super(mascota, veterinario, fecha, inicio, duracionConsulta(mascota));
        if (motivo == null || motivo.isBlank()) {
            throw new ArgumentoException("Motivo no valido");
        }
        this.motivo = motivo;
    }

    private static int duracionConsulta(Mascota mascota) throws ArgumentoException {
        if (mascota == null) {
            throw new ArgumentoException("Mascota no valida");
        }
        return mascota.getEspecie().getDuracionConsulta();
    }

    public String getMotivo() { return motivo; }

    @Override
    public Especialidad especialidadRequerida() {
        return getMascota().getEspecie().getEspecialidad();
    }

    @Override
    public int precio() { return PRECIO; }

    @Override
    public String getTipo() { return "Consulta"; }

    @Override
    public String descripcion() { return motivo; }

    @Override
    public Consulta conInicio(LocalTime nuevoInicio) throws ArgumentoException {
        return new Consulta(getMascota(), getVeterinario(), getFecha(), nuevoInicio, motivo);
    }
}
