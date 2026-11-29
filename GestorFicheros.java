import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Guarda y carga los datos de la clinica y escribe el informe de actividad.
 * Es una clase de utilidades: no se pueden crear objetos de ella.
 */
public class GestorFicheros {
    /** Nombre del fichero de datos */
    public static final String FICHERO = "clinica.dat";

    private static final Locale ES = Locale.forLanguageTag("es-ES");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String LINEA = "=".repeat(70);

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

    /**
     * Escribe en un fichero de texto el informe de actividad de la clinica
     * entre dos fechas, ambas incluidas.
     * @param clinica la clinica de la que se hace el informe
     * @param desde primera fecha del periodo
     * @param hasta ultima fecha del periodo
     * @param fichero el fichero donde se escribe el informe
     * @throws ArgumentoException si algun argumento no es valido
     * @throws IOException si hay un error de entrada/salida
     */
    public static void escribirInforme(Clinica clinica, LocalDate desde, LocalDate hasta, Path fichero)
            throws ArgumentoException, IOException {
        if (clinica == null || desde == null || hasta == null || fichero == null || desde.isAfter(hasta)) {
            throw new ArgumentoException("Datos no validos");
        }
        ArrayList<CitaVeterinaria> citas = clinica.historialEntre(desde, hasta);
        StringBuilder informe = new StringBuilder();
        cabecera(informe, clinica, desde, hasta);
        resumen(informe, citas);
        porVeterinario(informe, clinica, citas, desde, hasta);
        porTipo(informe, citas);
        porEspecie(informe, citas);
        mascotaConMasCitas(informe, clinica, citas);

        Path padre = fichero.toAbsolutePath().getParent();
        if (padre != null) {
            Files.createDirectories(padre);
        }
        Files.writeString(fichero, informe.toString(), StandardCharsets.UTF_8);
    }
    /** Añade la actividad de cada veterinario: citas, tiempo, ocupacion e ingresos */
    private static void porVeterinario(StringBuilder informe, Clinica clinica,
                                       ArrayList<CitaVeterinaria> citas,
                                       LocalDate desde, LocalDate hasta) throws ArgumentoException {
        int diasApertura = 0;
        for (LocalDate dia = desde; !dia.isAfter(hasta); dia = dia.plusDays(1)) {
            if (Clinica.abre(dia)) {
                diasApertura++;
            }
        }
        int jornada = (int) ChronoUnit.MINUTES.between(Clinica.APERTURA, Clinica.CIERRE);

        informe.append("ACTIVIDAD POR VETERINARIO\n");
        informe.append(String.format("  %-6s%-18s%10s%13s%11s%12s\n",
                "Cód.", "Nombre", "Atendidas", "Tiempo", "Ocupación", "Ingresos"));
        for (Veterinario veterinario : clinica.getVeterinarios()) {
            int atendidas = 0;
            int minutos = 0;
            int ingresos = 0;
            for (CitaVeterinaria cita : citas) {
                if (atendida(cita) && cita.getVeterinario().getCodigo().equalsIgnoreCase(veterinario.getCodigo())) {
                    atendidas++;
                    minutos += cita.getDuracion();
                    ingresos += cita.ingreso();
                }
            }
            double ocupacion = diasApertura == 0 ? 0 : minutos * 100.0 / (diasApertura * jornada);
            informe.append(String.format("  %-6s%-18s%10d%13s%11s%12s\n",
                    veterinario.getCodigo(), veterinario.getNombre(), atendidas,
                    tiempo(minutos), porcentaje(ocupacion), Clinica.euros(ingresos)));
        }
        informe.append("\n");
    }
    /** Añade el numero e ingresos de las citas atendidas de cada tipo */
    private static void porTipo(StringBuilder informe, ArrayList<CitaVeterinaria> citas) {
        Map<String, int[]> tipos = new LinkedHashMap<>();
        tipos.put("Consulta", new int[2]);
        tipos.put("Cirugia", new int[2]);
        for (CitaVeterinaria cita : citas) {
            if (atendida(cita)) {
                int[] datos = tipos.computeIfAbsent(cita.getTipo(), tipo -> new int[2]);
                datos[0]++;
                datos[1] += cita.ingreso();
            }
        }
        informe.append("CITAS ATENDIDAS POR TIPO\n");
        for (Map.Entry<String, int[]> tipo : tipos.entrySet()) {
            informe.append(String.format("  %-13s%3d%12s\n",
                    tipo.getKey(), tipo.getValue()[0], Clinica.euros(tipo.getValue()[1])));
        }
        informe.append("\n");
    }

    /** Añade el numero de citas atendidas de cada especie */
    private static void porEspecie(StringBuilder informe, ArrayList<CitaVeterinaria> citas) {
        informe.append("CITAS ATENDIDAS POR ESPECIE\n");
        for (Especie especie : Especie.values()) {
            int atendidas = 0;
            for (CitaVeterinaria cita : citas) {
                if (atendida(cita) && cita.getMascota().getEspecie() == especie) {
                    atendidas++;
                }
            }
            informe.append(String.format("  %-16s%3d\n", especie.getNombre(), atendidas));
        }
        informe.append("\n");
    }
    /**
     * Añade la mascota con mas citas atendidas.
     * Si hay empate, la primera dada de alta; si no hay citas atendidas, "Ninguna".
     */
    private static void mascotaConMasCitas(StringBuilder informe, Clinica clinica,
                                           ArrayList<CitaVeterinaria> citas) {
        Mascota mejor = null;
        int maximo = 0;
        for (Mascota mascota : clinica.getMascotas()) {
            int atendidas = 0;
            for (CitaVeterinaria cita : citas) {
                if (atendida(cita) && cita.getMascota().getId().equalsIgnoreCase(mascota.getId())) {
                    atendidas++;
                }
            }
            if (atendidas > maximo) {
                maximo = atendidas;
                mejor = mascota;
            }
        }
        informe.append("MASCOTA CON MÁS CITAS ATENDIDAS\n");
        if (mejor == null) {
            informe.append("  Ninguna\n");
        } else {
            informe.append("  ").append(mejor).append(": ").append(maximo)
                    .append(maximo == 1 ? " cita" : " citas").append("\n");
        }
    }
    // ---------------- Metodos privados auxiliares ----------------

    /** Convierte unos minutos en el formato "3 h 15 min" */
    private static String tiempo(int minutos) {
        return String.format("%d h %02d min", minutos / 60, minutos % 60);
    }

    /** Da formato a un porcentaje con un decimal */
    private static String porcentaje(double valor) {
        return String.format(ES, "%.1f %%", valor);
    }

    /** Añade una fila de resumen: etiqueta a la izquierda y valor a la derecha */
    private static void fila(StringBuilder informe, String etiqueta, String valor) {
        informe.append(String.format("  %-22s%26s\n", etiqueta, valor));
    }

    /** Indica si la cita fue atendida */
    private static boolean atendida(CitaVeterinaria cita) {
        return cita.getResultado() == Resultado.ATENDIDA;
    }

    /** Añade la cabecera: nombre de la clinica y periodo */
    private static void cabecera(StringBuilder informe, Clinica clinica, LocalDate desde, LocalDate hasta) {
        informe.append(LINEA).append("\n");
        informe.append("INFORME DE ACTIVIDAD - ").append(clinica.getNombre()).append("\n");
        informe.append("Periodo: ").append(desde.format(FECHA)).append(" a ").append(hasta.format(FECHA)).append("\n");
        informe.append(LINEA).append("\n\n");
    }

    /** Añade el resumen: citas por resultado, tasa de no presentados, tiempo e ingresos */
    private static void resumen(StringBuilder informe, ArrayList<CitaVeterinaria> citas) {
        int atendidas = 0;
        int noPresentados = 0;
        int canceladas = 0;
        int minutos = 0;
        int ingresos = 0;
        for (CitaVeterinaria cita : citas) {
            if (atendida(cita)) {
                atendidas++;
                minutos += cita.getDuracion();
                ingresos += cita.ingreso();
            } else if (cita.getResultado() == Resultado.NO_PRESENTADO) {
                noPresentados++;
            } else if (cita.getResultado() == Resultado.CANCELADA) {
                canceladas++;
            }
        }
        int citasConsideradas = atendidas + noPresentados;
        double tasa = citasConsideradas == 0 ? 0 : noPresentados * 100.0 / citasConsideradas;

        informe.append("RESUMEN\n");
        fila(informe, "Citas atendidas", String.valueOf(atendidas));
        fila(informe, "No presentados", String.valueOf(noPresentados));
        fila(informe, "Canceladas", String.valueOf(canceladas));
        fila(informe, "Tasa de no presentados", porcentaje(tasa));
        fila(informe, "Tiempo atendido", tiempo(minutos));
        fila(informe, "INGRESOS", Clinica.euros(ingresos));
        informe.append("\n");
    }

}