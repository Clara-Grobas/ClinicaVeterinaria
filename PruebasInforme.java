import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * Pruebas del informe de actividad de GestorFicheros.
 * Comprueba las cifras del ejemplo del enunciado (semana del 19 al 25 de
 * octubre), un periodo de un solo dia, un periodo sin actividad y los
 * argumentos no validos.
 * Cada comprobacion imprime "Correcto" o "ERROR".
 */
public class PruebasInforme {
    private static int total = 0;
    private static int correctas = 0;

    /** Ejecuta todas las pruebas del informe. */
    public static void main(String[] args) {
        try {
            Clinica clinica = PruebasGestorFicheros.crearEscenario();
            Path directorio = Files.createTempDirectory("informe");

            IO.println("PRUEBA 1: INFORME DE LA SEMANA DEL ENUNCIADO");
            Set<String> lineas = informe(clinica, LocalDate.of(2026, 10, 19), LocalDate.of(2026, 10, 25),
                    directorio.resolve("informe_19-10-2026_25-10-2026.txt"));
            tiene(lineas, "INFORME DE ACTIVIDAD - Clínica Veterinaria");
            tiene(lineas, "Periodo: 19/10/2026 a 25/10/2026");
            tiene(lineas, "Citas atendidas 3");
            tiene(lineas, "No presentados 1");
            tiene(lineas, "Canceladas 1");
            tiene(lineas, "Tasa de no presentados 25,0 %");
            tiene(lineas, "Tiempo atendido 3 h 15 min");
            tiene(lineas, "INGRESOS 292,00 €");
            tiene(lineas, "V1 Laura Martín 1 0 h 30 min 0,8 % 35,00 €");
            tiene(lineas, "V2 Pablo Ortega 1 2 h 00 min 3,0 % 222,00 €");
            tiene(lineas, "V3 Elena Sanz 1 0 h 45 min 1,1 % 35,00 €");
            tiene(lineas, "Consulta 2 70,00 €");
            tiene(lineas, "Cirugia 1 222,00 €");
            tiene(lineas, "Perro 2");
            tiene(lineas, "Gato 0");
            tiene(lineas, "Exótico 1");
            tiene(lineas, "M001 Toby (Perro) - Ana García: 2 citas");

            IO.println("\nPRUEBA 2: UN SOLO DIA (EMPATE ENTRE MASCOTAS)");
            lineas = informe(clinica, LocalDate.of(2026, 10, 19), LocalDate.of(2026, 10, 19),
                    directorio.resolve("un_dia.txt"));
            tiene(lineas, "Periodo: 19/10/2026 a 19/10/2026");
            tiene(lineas, "Citas atendidas 2");
            tiene(lineas, "No presentados 0");
            tiene(lineas, "Canceladas 0");
            tiene(lineas, "Tasa de no presentados 0,0 %");
            tiene(lineas, "INGRESOS 70,00 €");
            tiene(lineas, "V1 Laura Martín 1 0 h 30 min 4,5 % 35,00 €");
            tiene(lineas, "V3 Elena Sanz 1 0 h 45 min 6,8 % 35,00 €");
            tiene(lineas, "M001 Toby (Perro) - Ana García: 1 cita");

            IO.println("\nPRUEBA 3: PERIODO SIN ACTIVIDAD");
            lineas = informe(clinica, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 7),
                    directorio.resolve("sin_actividad.txt"));
            tiene(lineas, "Citas atendidas 0");
            tiene(lineas, "No presentados 0");
            tiene(lineas, "Canceladas 0");
            tiene(lineas, "Tasa de no presentados 0,0 %");
            tiene(lineas, "Tiempo atendido 0 h 00 min");
            tiene(lineas, "INGRESOS 0,00 €");
            tiene(lineas, "V1 Laura Martín 0 0 h 00 min 0,0 % 0,00 €");
            tiene(lineas, "Consulta 0 0,00 €");
            tiene(lineas, "Cirugia 0 0,00 €");
            tiene(lineas, "Perro 0");
            tiene(lineas, "Exótico 0");
            tiene(lineas, "Ninguna");

            IO.println("\nPRUEBA 4: CLINICA SIN DATOS");
            lineas = informe(new Clinica("Vacia"), LocalDate.of(2026, 10, 19), LocalDate.of(2026, 10, 25),
                    directorio.resolve("vacia.txt"));
            tiene(lineas, "INFORME DE ACTIVIDAD - Vacia");
            tiene(lineas, "Citas atendidas 0");
            tiene(lineas, "Ninguna");

            IO.println("\nPRUEBA 5: EL INFORME SE CREA EN UN DIRECTORIO NUEVO");
            Path nuevo = directorio.resolve("datos").resolve("informe.txt");
            GestorFicheros.escribirInforme(clinica, LocalDate.of(2026, 10, 19), LocalDate.of(2026, 10, 25), nuevo);
            comprobar("Se crea el directorio y el fichero", Files.exists(nuevo));

            IO.println("\nPRUEBA 6: ARGUMENTOS NO VALIDOS");
            falla("clinica nula", clinica, null, LocalDate.of(2026, 10, 19), LocalDate.of(2026, 10, 25), nuevo);
            falla("desde nulo", clinica, clinica, null, LocalDate.of(2026, 10, 25), nuevo);
            falla("hasta nulo", clinica, clinica, LocalDate.of(2026, 10, 19), null, nuevo);
            falla("fichero nulo", clinica, clinica, LocalDate.of(2026, 10, 19), LocalDate.of(2026, 10, 25), null);
            falla("desde posterior a hasta", clinica, clinica, LocalDate.of(2026, 10, 25), LocalDate.of(2026, 10, 19), nuevo);

            IO.println("\nRESULTADO: " + correctas + " de " + total + " comprobaciones correctas");
        } catch (Exception e) {
            IO.println("ERROR inesperado: " + e.getMessage());
        }
    }

    /**
     * Escribe el informe y devuelve sus lineas sin espacios sobrantes.
     * @param clinica la clinica
     * @param desde primera fecha
     * @param hasta ultima fecha
     * @param fichero el fichero del informe
     * @return las lineas del informe, con los espacios repetidos reducidos a uno
     * @throws ArgumentoException si algun dato no es valido
     * @throws IOException si hay un error de entrada/salida
     */
    private static Set<String> informe(Clinica clinica, LocalDate desde, LocalDate hasta, Path fichero)
            throws ArgumentoException, IOException {
        GestorFicheros.escribirInforme(clinica, desde, hasta, fichero);
        Set<String> lineas = new HashSet<>();
        for (String linea : Files.readAllLines(fichero, StandardCharsets.UTF_8)) {
            lineas.add(linea.trim().replaceAll("\\s+", " "));
        }
        return lineas;
    }

    /**
     * Comprueba que el informe contiene una linea.
     * @param lineas las lineas del informe
     * @param esperada la linea que debe aparecer
     */
    private static void tiene(Set<String> lineas, String esperada) {
        comprobar("Aparece \"" + esperada + "\"", lineas.contains(esperada));
    }
    /**
     * Comprueba que escribir el informe con esos datos lanza ArgumentoException.
     * @param nombre descripcion del caso
     * @param valida una clinica valida, que se usa si "clinica" no se anula
     * @param clinica la clinica que se pasa (puede ser nula)
     * @param desde primera fecha
     * @param hasta ultima fecha
     * @param fichero el fichero (puede ser nulo)
     */
    private static void falla(String nombre, Clinica valida, Clinica clinica,
                              LocalDate desde, LocalDate hasta, Path fichero) {
        try {
            GestorFicheros.escribirInforme(clinica, desde, hasta, fichero);
            comprobar(nombre, false);
        } catch (ArgumentoException e) {
            comprobar(nombre, true);
        } catch (IOException e) {
            comprobar(nombre, false);
        }
    }

    /**
     * Imprime el resultado de una comprobacion y la cuenta.
     * @param nombre descripcion de lo que se comprueba
     * @param condicion true si la comprobacion se cumple
     */
    private static void comprobar(String nombre, boolean condicion) {
        total++;
        if (condicion) {
            correctas++;
        }
        IO.println((condicion ? "Correcto: " : "ERROR: ") + nombre);
    }
}
