import java.time.LocalDate;
import java.time.LocalTime;

public class Consulta extends CitaVeterinaria{
    public static final int PRECIO = 3500;
    private final String motivo;

    public Consulta(String cliente, LocalDate fecha, LocalTime inicio, Mascota mascota, Veterinario veterinario, String motivo) throws ArgumentoException {
        super(cliente, fecha, inicio, duracionConsulta(mascota), mascota, veterinario);

        if(motivo == null || motivo.isEmpty()){
            throw new ArgumentoException("Motivo no valido");
        }
        this.motivo = motivo;
    }

    private static int duracionConsulta(Mascota mascota) throws ArgumentoException{
        if(mascota == null) {
            throw new ArgumentoException("Mascota no valida");
        }
        return mascota.getEspecie().getDuracionConsulta();
    }

    @Override
    public Especialidad especialidadRequerida() {
        return getMascota().getEspecie().getEspecialidad();
    }

    @Override
    public int precio() {
        return PRECIO;
    }

    @Override
    public String getTipo() {
        return "Consulta";
    }

    @Override
    public String descripcion() {
        return motivo;
    }

    @Override
    public Consulta conInicio(LocalTime nuevoInicio) throws ArgumentoException {
        return new Consulta(getCliente(), getFecha(), nuevoInicio, getMascota(), getVeterinario(), motivo);
    }
}
