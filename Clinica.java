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

    public String getNombre() {
        return nombre;
    }

    public static boolean abre(LocalDate fecha)
            throws ArgumentoException {

        if (fecha == null) {
            throw new ArgumentoException("Fecha no valida");
        }

        return fecha.getDayOfWeek() != DayOfWeek.SUNDAY;
    }

    public Veterinario buscarVeterinario(String codigo) {

        for (Veterinario v : veterinarios) {

            if (v.getCodigo().equalsIgnoreCase(codigo)) {
                return v;
            }
        }

        return null;
    }

    public Mascota buscarMascota(String id) {

        for (Mascota m : mascotas) {

            if (m.getId().equalsIgnoreCase(id)) {
                return m;
            }
        }

        return null;
    }

    public void addVeterinario(Veterinario v)
            throws ArgumentoException, ClinicaException {

        if (v == null) {
            throw new ArgumentoException("Veterinario no valido");
        }

        if (buscarVeterinario(v.getCodigo()) != null) {
            throw new ClinicaException("Ya existe un veterinario con ese codigo");
        }

        veterinarios.add(v);
    }

    public void addMascota(Mascota m)
            throws ArgumentoException, ClinicaException {

        if (m == null) {
            throw new ArgumentoException(
                    "Mascota no valida");
        }

        if (buscarMascota(m.getId()) != null) {
            throw new ClinicaException(
                    "Ya existe una mascota con ese identificador");
        }

        mascotas.add(m);
    }

    public void addHistorial(CitaVeterinaria c) {
        historial.add(c);
    }

    public ArrayList<Veterinario> getVeterinarios() {
        return new ArrayList<>(veterinarios);
    }

    public ArrayList<Mascota> getMascotas() {
        return new ArrayList<>(mascotas);
    }

    public ArrayList<CitaVeterinaria> getHistorial() {
        return new ArrayList<>(historial);
    }
}
