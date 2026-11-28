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

    public void programar(CitaVeterinaria cita, LocalDateTime ahora)
            throws ClinicaException {

        // 1. Comprobar argumentos
        if (cita == null || ahora == null) {
            throw new ClinicaException(
                    "Cita o fecha actual no valida");
        }

        Veterinario v = cita.getVeterinario();
        Mascota m = cita.getMascota();

        // 2. Comprobar que el veterinario pertenece a la clinica
        if (buscarVeterinario(v.getCodigo()) != v) {
            throw new ClinicaException(
                    "El veterinario no pertenece a la clinica");
        }

        // 3. Comprobar que la mascota pertenece a la clinica
        if (buscarMascota(m.getId()) != m) {
            throw new ClinicaException(
                    "La mascota no pertenece a la clinica");
        }

        // 4. Comprobar que la cita esta pendiente
        if (cita.getResultado() != null) {
            throw new ClinicaException(
                    "La cita ya esta terminada");
        }

        // 5. Comprobar las normas
        cita.comprobarNormas(ahora);

        // 6. Reservar la cita
        try {
            v.getAgenda().reservar(cita);

        } catch (ArgumentoException e) {
            throw new ClinicaException(e.getMessage());
        }
    }
}
