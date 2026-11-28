import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.DayOfWeek;
import java.util.ArrayList;

public class Clinica {
    public static final LocalTime APERTURA =
            LocalTime.of(9, 0);

    public static final LocalTime CIERRE =
            LocalTime.of(20, 0);

    private final String nombre;

    private final ArrayList<Veterinario> veterinarios;

    private final ArrayList<Mascota> mascotas;

    private final ArrayList<CitaVeterinaria> historial;

    public Clinica(String nombre) throws ArgumentoException {

        if (nombre == null || nombre.isBlank()) {
            throw new ArgumentoException("Nombre no valido");
        }

        this.nombre = nombre;

        this.veterinarios = new ArrayList<>();
        this.mascotas = new ArrayList<>();
        this.historial = new ArrayList<>();
    }

}
