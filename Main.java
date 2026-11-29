
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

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

                switch (opcion) {
                    case 0 -> IO.println("Terminando el programa");
                    default -> IO.println("Opcion pendiente de implementar");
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
}

