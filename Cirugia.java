import java.time.LocalDate;
import java.time.LocalTime;

public class Cirugia extends CitaVeterinaria{
    public static final int PRECIO_HORA = 9000;
    public static final int ANESTESIA_POR_KG = 150;

    private final String intervencion;

    public Cirugia(String cliente, LocalDate fecha, LocalTime inicio, int duracion, Mascota mascota, Veterinario veterinario, String intervencion) throws ArgumentoException {
        super(cliente, fecha, inicio, duracion, mascota, veterinario);

        if (intervencion == null || intervencion.isBlank()) {
            throw new ArgumentoException("Intervencion no valida");
        }

        this.intervencion = intervencion;
    }

    @Override
    public Especialidad especialidadRequerida() {
        return Especialidad.CIRUGIA;
    }

    @Override
    public int precio() {
        return PRECIO_HORA * getDuracion() / 60 + ANESTESIA_POR_KG * getMascota().getPeso() / 1000;
    }

    @Override
    public String getTipo() {
        return "Cirugia";
    }

    @Override
    public String descripcion() {
        return intervencion;
    }

    @Override
    public Cirugia conInicio(LocalTime nuevoInicio) throws ArgumentoException {
        return new Cirugia(getCliente(), getFecha(), nuevoInicio, getDuracion(), getMascota(), getVeterinario(), intervencion);
    }
}
