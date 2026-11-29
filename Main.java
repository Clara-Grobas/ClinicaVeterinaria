
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.LocalTime;
import java.time.LocalDateTime;

public class Main {

    private static final String NOMBRE = "Clinica Veterinaria";
    private static final Path DIRECTORIO = Path.of("datos");

    public static void main(String[] args) {
        try {
            Clinica clinica = inicializarClinica();
            IO.println("Bienvenido a " + clinica.getNombre());

            final int FIN = 0;
            int opcion;

            do {
                menu();
                opcion = leerEntero("Opcion: ", 0, 11);

                try {
                    switch (opcion) {
                        case 1 -> verVeterinarios(clinica);
                        case 2 -> verMascotas(clinica);
                        case 3 -> altaMascota(clinica);
                        case 4 -> verAgenda(clinica);
                        case 5 -> pedirCita(clinica);
                        case 6 -> cancelarCita(clinica);
                        case 7 -> atenderCita(clinica);
                        case 8 -> marcarNoPresentada(clinica);
                        case 9 -> buscarPrimerHueco(clinica);
                        case 10 -> verHistorial(clinica);
                        case 11 -> generarInforme(clinica);
                        case 0 -> guardarClinica(clinica);
                    }

                } catch (ArgumentoException | ClinicaException | IOException e) {
                    IO.println("Error: " + e.getMessage());

                    if (opcion == FIN) {
                        opcion = -1;
                    }
                }

            } while (opcion != FIN);

        } catch (ArgumentoException | ClinicaException e) {
            IO.println("Error: " + e.getMessage());
        }
    }

    private static void menu() {
        IO.println("\n--- CLINICA VETERINARIA ---");
        IO.println("1. Ver veterinarios");
        IO.println("2. Ver mascotas");
        IO.println("3. Dar de alta una mascota");
        IO.println("4. Ver la agenda de un veterinario");
        IO.println("5. Pedir cita");
        IO.println("6. Cancelar una cita");
        IO.println("7. Atender una cita");
        IO.println("8. Marcar como no presentada");
        IO.println("9. Buscar el primer hueco");
        IO.println("10. Ver el historial clinico");
        IO.println("11. Informe de actividad");
        IO.println("0. Guardar y salir");
    }

    private static int leerEntero(String mensaje, int min, int max) {
        int numero;

        while (true) {
            try {
                numero = Integer.parseInt(IO.readln(mensaje));

                if (numero >= min && numero <= max) {
                    return numero;
                }

                IO.println("Numero fuera del rango permitido");

            } catch (NumberFormatException e) {
                IO.println("Debes introducir un numero entero");
            }
        }
    }

    private static Clinica inicializarClinica()
            throws ArgumentoException, ClinicaException {

        if (Files.exists(DIRECTORIO.resolve(GestorFicheros.FICHERO))) {
            try {
                Clinica clinica = GestorFicheros.cargar(NOMBRE, DIRECTORIO);
                IO.println("Datos cargados correctamente");
                return clinica;

            } catch (IOException | ClinicaException | ArgumentoException e) {
                IO.println("Error al cargar los datos: " + e.getMessage());
            }
        }

        IO.println("Creando clinica de ejemplo");
        return crearClinicaEjemplo();
    }

    private static Clinica crearClinicaEjemplo()
            throws ArgumentoException, ClinicaException {

        Clinica clinica = new Clinica(NOMBRE);

        clinica.addVeterinario(new Veterinario(
                "V1", "Laura Martin", Especialidad.GENERAL));

        clinica.addVeterinario(new Veterinario(
                "V2", "Pablo Ortega", Especialidad.CIRUGIA));

        clinica.addVeterinario(new Veterinario(
                "V3", "Elena Sanz", Especialidad.EXOTICOS));

        clinica.addMascota(new Mascota(
                "M001", "Toby", "Ana Garcia", Especie.PERRO,
                LocalDate.of(2020, 3, 15), 28000));

        clinica.addMascota(new Mascota(
                "M002", "Misi", "Bruno Lopez", Especie.GATO,
                LocalDate.of(2022, 6, 1), 4000));

        clinica.addMascota(new Mascota(
                "M003", "Kiwi", "Carla Ruiz", Especie.EXOTICO,
                LocalDate.of(2024, 1, 10), 1800));

        clinica.addMascota(new Mascota(
                "M004", "Luna", "Diego Martin", Especie.PERRO,
                LocalDate.of(2025, 2, 20), 8000));

        return clinica;
    }

    private static void verVeterinarios(Clinica clinica) {
        for (Veterinario v : clinica.getVeterinarios()) {
            IO.println(v);
        }
    }

    private static void verMascotas(Clinica clinica)
            throws ArgumentoException {

        LocalDate hoy = LocalDate.now();

        for (Mascota m : clinica.getMascotas()) {
            IO.println(m + " | Edad: " + m.getEdad(hoy)
                    + " años | Peso: " + m.getPeso() + " g");
        }
    }

    private static void altaMascota(Clinica clinica)
            throws ArgumentoException, ClinicaException {

        String id = IO.readln("Identificador: ");
        String nombre = IO.readln("Nombre: ");
        String propietario = IO.readln("Propietario: ");

        Especie[] especies = Especie.values();

        for (int i = 0; i < especies.length; i++) {
            IO.println((i + 1) + ". " + especies[i]);
        }

        int opcion = leerEntero("Especie: ", 1, especies.length);
        Especie especie = especies[opcion - 1];

        LocalDate nacimiento = leerFecha("Fecha de nacimiento");

        while (nacimiento.isAfter(LocalDate.now())) {
            IO.println("La fecha no puede ser futura");
            nacimiento = leerFecha("Fecha de nacimiento");
        }

        int peso = leerEntero("Peso en gramos: ", 1, Integer.MAX_VALUE);

        Mascota mascota = new Mascota(id, nombre, propietario,
                especie, nacimiento, peso);

        clinica.addMascota(mascota);

        IO.println("Mascota dada de alta correctamente");
    }

    private static LocalDate leerFecha(String mensaje) {
        while (true) {
            try {
                return LocalDate.parse(
                        IO.readln(mensaje + " (AAAA-MM-DD): "));
            } catch (DateTimeParseException e) {
                IO.println("Fecha no valida");
            }
        }
    }

    private static void verAgenda(Clinica clinica)
            throws ArgumentoException, ClinicaException {

        Veterinario v = leerVeterinario(clinica);
        LocalDate fecha = leerFecha("Fecha");

        if (!Clinica.abre(fecha)) {
            IO.println("La clinica esta cerrada ese dia");
            return;
        }

        Agenda agenda = v.getAgenda();

        IO.println("Agenda de " + v.getNombre());

        for (Cita cita : agenda.getCitasDel(fecha)) {
            IO.println(cita);
        }

        IO.println("Tiempo libre: "
                + agenda.getTiempoLibre(fecha) + " minutos");
    }


    private static void pedirCita(Clinica clinica)
            throws ArgumentoException, ClinicaException {

        IO.println("1. Consulta");
        IO.println("2. Cirugia");

        int tipo = leerEntero("Tipo de cita: ", 1, 2);

        Veterinario v = leerVeterinario(clinica);
        Mascota m = leerMascota(clinica);

        LocalDate fecha = leerFecha("Fecha de la cita");
        LocalTime inicio = leerHora("Hora de inicio");

        CitaVeterinaria cita;

        if (tipo == 1) {
            String motivo = IO.readln("Motivo: ");
            cita = new Consulta(m, v, fecha, inicio, motivo);

        } else {
            int duracion = leerEntero("Duracion en minutos: ", 30, 240);
            String intervencion = IO.readln("Intervencion: ");

            cita = new Cirugia(m, v, fecha, inicio,
                    duracion, intervencion);
        }

        clinica.programar(cita, LocalDateTime.now());

        IO.println("Cita programada correctamente");
    }

    private static Veterinario leerVeterinario(Clinica clinica)
            throws ClinicaException {

        String codigo = IO.readln("Codigo del veterinario: ");
        Veterinario v = clinica.buscarVeterinario(codigo);

        if (v == null) {
            throw new ClinicaException("Veterinario no encontrado");
        }

        return v;
    }

    private static Mascota leerMascota(Clinica clinica)
            throws ClinicaException {

        String id = IO.readln("Identificador de la mascota: ");
        Mascota m = clinica.buscarMascota(id);

        if (m == null) {
            throw new ClinicaException("Mascota no encontrada");
        }

        return m;
    }

    private static LocalTime leerHora(String mensaje) {
        while (true) {
            try {
                return LocalTime.parse(
                        IO.readln(mensaje + " (HH:MM): "));
            } catch (DateTimeParseException e) {
                IO.println("Hora no valida");
            }
        }
    }

    private static void cancelarCita(Clinica clinica)
            throws ArgumentoException, ClinicaException {

        Veterinario v = leerVeterinario(clinica);
        Mascota m = leerMascota(clinica);
        LocalDate fecha = leerFecha("Fecha de la cita");

        clinica.cancelar(v.getCodigo(), m.getId(),
                fecha, LocalDateTime.now());

        IO.println("Cita cancelada correctamente");
    }

    private static void atenderCita(Clinica clinica)
            throws ArgumentoException, ClinicaException {

        Veterinario v = leerVeterinario(clinica);
        Mascota m = leerMascota(clinica);
        LocalDate fecha = leerFecha("Fecha de la cita");

        String notas = IO.readln("Notas de la consulta: ");

        CitaVeterinaria cita = clinica.atender(
                v.getCodigo(), m.getId(),
                fecha, notas, LocalDateTime.now());

        IO.println("Cita atendida correctamente");
        IO.println(cita);
        IO.println("Importe: " + Clinica.euros(cita.precio()));
    }

    private static void marcarNoPresentada(Clinica clinica)
            throws ArgumentoException, ClinicaException {

        Veterinario v = leerVeterinario(clinica);
        Mascota m = leerMascota(clinica);
        LocalDate fecha = leerFecha("Fecha de la cita");

        clinica.noPresentado(v.getCodigo(), m.getId(),
                fecha, LocalDateTime.now());

        IO.println("Cita marcada como no presentada");
    }

    private static void buscarPrimerHueco(Clinica clinica)
            throws ArgumentoException {

        Especialidad[] especialidades = Especialidad.values();

        for (int i = 0; i < especialidades.length; i++) {
            IO.println((i + 1) + ". " + especialidades[i]);
        }

        int opcion = leerEntero("Especialidad: ", 1, especialidades.length);
        Especialidad especialidad = especialidades[opcion - 1];

        LocalDate fecha = leerFecha("Fecha");
        int duracion = leerEntero("Duracion en minutos: ", 1, 660);

        Veterinario v = clinica.veterinarioConPrimerHueco(
                especialidad, fecha, duracion);

        if (v == null) {
            IO.println("No hay huecos disponibles");
        } else {
            LocalTime hora = v.getAgenda().primerHueco(fecha, duracion);

            IO.println("Veterinario: " + v.getNombre());
            IO.println("Primer hueco disponible: " + hora);
        }
    }

    private static void verHistorial(Clinica clinica)
            throws ClinicaException {

        Mascota m = leerMascota(clinica);
        boolean encontrado = false;

        IO.println("Historial clinico de " + m.getId());

        for (CitaVeterinaria cita : clinica.getHistorial()) {
            if (cita.getMascota().getId().equalsIgnoreCase(m.getId())) {
                IO.println(cita);
                IO.println("Resultado: " + cita.getResultado());
                IO.println("Notas: " + cita.getNotas());
                encontrado = true;
            }
        }

        if (!encontrado) {
            IO.println("La mascota no tiene historial clinico");
        }
    }

    private static void generarInforme(Clinica clinica)
            throws ArgumentoException, IOException {

        LocalDate desde = leerFecha("Fecha inicial");
        LocalDate hasta = leerFecha("Fecha final");

        while (hasta.isBefore(desde)) {
            IO.println("La fecha final no puede ser anterior a la inicial");
            hasta = leerFecha("Fecha final");
        }

        Path fichero = DIRECTORIO.resolve(
                "informe_" + desde + "_" + hasta + ".txt");

        GestorFicheros.escribirInforme(clinica, desde, hasta, fichero);

        IO.println("Informe generado correctamente");
        IO.println("Fichero: " + fichero);
    }

    private static void guardarClinica(Clinica clinica)
            throws ArgumentoException, IOException {

        GestorFicheros.guardar(clinica, DIRECTORIO);

        IO.println("Datos guardados correctamente");
        IO.println("Terminando el programa");
    }
}



