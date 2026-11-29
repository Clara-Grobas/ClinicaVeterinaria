import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

/**
 * Guarda y carga los datos de la clinica y escribe el informe de actividad.
 * Es una clase de utilidades: no se pueden crear objetos de ella.
 */
public class GestorFicheros {
    /** Nombre del fichero de datos */
    public static final String FICHERO = "clinica.dat";

    private GestorFicheros() {
    }

    /**
     * Guarda los veterinarios, las mascotas y el historial de la clinica
     * en el fichero clinica.dat del directorio indicado, con un unico flujo.
     * Si el directorio no existe, se crea.
     * @param clinica la clinica que se guarda
     * @param directorio el directorio donde se escribe el fichero
     * @throws ArgumentoException si algun argumento es nulo
     * @throws IOException si hay un error de entrada/salida
     */
    public static void guardar(Clinica clinica, Path directorio) throws ArgumentoException, IOException {
        if (clinica == null || directorio == null) {
            throw new ArgumentoException("Datos no validos");
        }
        Files.createDirectories(directorio);
        try (ObjectOutputStream salida = new ObjectOutputStream(
                Files.newOutputStream(directorio.resolve(FICHERO)))) {
            salida.writeObject(clinica.getVeterinarios());
            salida.writeObject(clinica.getMascotas());
            salida.writeObject(clinica.getHistorial());
        }
    }

    /**
     * Carga una clinica desde el fichero clinica.dat del directorio indicado,
     * con un unico flujo y en el mismo orden en que se guardo.
     * @param nombre el nombre de la clinica
     * @param directorio el directorio donde esta el fichero
     * @return la clinica reconstruida
     * @throws ArgumentoException si algun argumento no es valido
     * @throws ClinicaException si el fichero no contiene una clinica
     * @throws IOException si hay un error de entrada/salida
     */
    public static Clinica cargar(String nombre, Path directorio)
            throws ArgumentoException, ClinicaException, IOException {
        if (nombre == null || nombre.isBlank() || directorio == null) {
            throw new ArgumentoException("Datos no validos");
        }
        Object veterinarios;
        Object mascotas;
        Object historial;
        try (ObjectInputStream entrada = new ObjectInputStream(
                Files.newInputStream(directorio.resolve(FICHERO)))) {
            veterinarios = entrada.readObject();
            mascotas = entrada.readObject();
            historial = entrada.readObject();
        } catch (ClassNotFoundException e) {
            throw new ClinicaException("El fichero de datos no contiene una clinica");
        }
        if (!(veterinarios instanceof ArrayList<?> listaVeterinarios)
                || !(mascotas instanceof ArrayList<?> listaMascotas)
                || !(historial instanceof ArrayList<?> listaHistorial)) {
            throw new ClinicaException("El fichero de datos no contiene una clinica");
        }

        Clinica clinica = new Clinica(nombre);
        for (Object objeto : listaVeterinarios) {
            if (!(objeto instanceof Veterinario veterinario)) {
                throw new ClinicaException("El fichero de datos no contiene una clinica");
            }
            clinica.addVeterinario(veterinario);
        }
        for (Object objeto : listaMascotas) {
            if (!(objeto instanceof Mascota mascota)) {
                throw new ClinicaException("El fichero de datos no contiene una clinica");
            }
            clinica.addMascota(mascota);
        }
        for (Object objeto : listaHistorial) {
            if (!(objeto instanceof CitaVeterinaria cita)) {
                throw new ClinicaException("El fichero de datos no contiene una clinica");
            }
            clinica.addHistorial(cita);
        }
        return clinica;
    }
}