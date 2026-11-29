import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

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
}