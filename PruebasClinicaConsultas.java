import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;

/**
 * Comprueba los metodos de consulta de la clinica veterinaria.
 *
 * <p>Incluye pruebas de busqueda de citas pendientes, consulta del historial,
 * disponibilidad de veterinarios y validacion de argumentos.</p>
 */
public class PruebasClinicaConsultas {
    private static int total = 0;
    private static int correctas = 0;
    private static final LocalDate D1 = LocalDate.of(2026, 12, 1);
    private static final LocalDate D2 = LocalDate.of(2026, 12, 2);
    private static final LocalDate D3 = LocalDate.of(2026, 12, 3);
    private static final LocalDate DOMINGO = LocalDate.of(2026, 12, 6);
    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 11, 30, 12, 0);

    /**
     * Registra el resultado de una comprobacion y lo muestra por consola.
     *
     * @param nombre descripcion de la prueba
     * @param condicion true si la comprobacion se cumple
     */
    private static void comprobar(String nombre, boolean condicion) {
        total++;
        if (condicion) correctas++;
        System.out.println((condicion ? "OK: " : "ERROR: ") + nombre);
    }

    /**
     * Comprueba que una operacion con datos invalidos lanza ArgumentoException.
     *
     * @param nombre descripcion de la prueba
     * @param accion operacion que se debe ejecutar
     * @throws Exception si se produce una excepcion no esperada
     */
    private static void esperarArgumento(String nombre, Accion accion) throws Exception {
        boolean lanzada = false;
        try {
            accion.ejecutar();
        } catch (ArgumentoException ex) {
            lanzada = true;
        }
        comprobar(nombre, lanzada);
    }

    /** Representa una operacion que puede lanzar una excepcion. */
    @FunctionalInterface
    private interface Accion {
        void ejecutar() throws Exception;
    }

    /** Agrupa los objetos que se utilizan en cada escenario de pruebas. */
    private static class Escenario {
        Clinica clinica;
        Veterinario general;
        Veterinario cirujano;
        Veterinario exoticos;
        Mascota perro;
        Mascota gato;
        Consulta c1;
        Consulta c2;
        Consulta c3;
        Consulta c4;
    }

    /**
     * Prepara una clinica con tres veterinarios, dos mascotas y cuatro citas.
     * Las citas se distribuyen entre distintas fechas y especialidades.
     *
     * @return escenario inicializado con citas pendientes
     * @throws Exception si no se puede crear o programar algun objeto
     */
    private static Escenario preparar() throws Exception {
        Escenario e = new Escenario();
        e.clinica = new Clinica("Clinica de pruebas");
        e.general = new Veterinario("V01", "Laura", Especialidad.GENERAL);
        e.cirujano = new Veterinario("V02", "Pablo", Especialidad.CIRUGIA);
        e.exoticos = new Veterinario("V03", "Eva", Especialidad.EXOTICOS);
        e.perro = new Mascota("M01", "Toby", "Ana", Especie.PERRO, LocalDate.of(2020, 5, 10), 12000);
        e.gato = new Mascota("M02", "Luna", "Luis", Especie.GATO, LocalDate.of(2021, 4, 8), 4000);
        e.clinica.addVeterinario(e.general);
        e.clinica.addVeterinario(e.cirujano);
        e.clinica.addVeterinario(e.exoticos);
        e.clinica.addMascota(e.perro);
        e.clinica.addMascota(e.gato);

        e.c1 = new Consulta(e.perro, e.general, D1, LocalTime.of(9, 0), "Revision");
        e.c2 = new Consulta(e.gato, e.cirujano, D1, LocalTime.of(11, 0), "Vacuna");
        e.c3 = new Consulta(e.perro, e.cirujano, D2, LocalTime.of(10, 0), "Control");
        e.c4 = new Consulta(e.gato, e.general, D3, LocalTime.of(12, 0), "Consulta");
        e.clinica.programar(e.c1, AHORA);
        e.clinica.programar(e.c2, AHORA);
        e.clinica.programar(e.c3, AHORA);
        e.clinica.programar(e.c4, AHORA);
        return e;
    }

    /**
     * Ejecuta las pruebas de consultas, historial y disponibilidad.
     * Muestra un resumen y lanza un error si alguna comprobacion falla.
     *
     * @param args argumentos de ejecucion, no utilizados
     * @throws Exception si se produce un error inesperado
     */
    public static void main(String[] args) throws Exception {
        Escenario e = preparar();
        ArrayList<CitaVeterinaria> todas = e.clinica.citasEntre(D1, D3);
        comprobar("Citas de todos los veterinarios", todas.size() == 4);
        comprobar("Fechas extremas incluidas", todas.contains(e.c1) && todas.contains(e.c4));
        comprobar("Citas ordenadas por fecha y hora", todas.size() == 4 && todas.get(0) == e.c1 && todas.get(1) == e.c2 && todas.get(2) == e.c3 && todas.get(3) == e.c4);
        comprobar("Un solo dia incluye sus dos citas", e.clinica.citasEntre(D1, D1).size() == 2);
        comprobar("Intervalo sin citas devuelve lista vacia", e.clinica.citasEntre(D3.plusDays(4), D3.plusDays(5)).isEmpty());

        ArrayList<CitaVeterinaria> delPerro = e.clinica.citasDe("M01");
        comprobar("Citas de mascota en distintos veterinarios", delPerro.size() == 2 && delPerro.contains(e.c1) && delPerro.contains(e.c3));
        comprobar("Identificador de mascota sin distinguir mayusculas", e.clinica.citasDe("m01").size() == 2);
        comprobar("Mascota sin citas devuelve lista vacia", e.clinica.citasDe("NO_EXISTE").isEmpty());
        comprobar("Citas de otra mascota", e.clinica.citasDe("M02").size() == 2);

        todas.clear();
        delPerro.clear();
        comprobar("Las listas devueltas son independientes", e.clinica.citasEntre(D1, D3).size() == 4 && e.clinica.citasDe("M01").size() == 2);

        comprobar("Historial inicialmente vacio", e.clinica.historialEntre(D1, D3).isEmpty());
        e.clinica.atender("V01", "M01", D1,"Revision realizada", LocalDateTime.of(D1, LocalTime.of(9, 0)));
        e.clinica.cancelar("V02", "M01", D2, LocalDateTime.of(D1, LocalTime.of(12, 0)));
        comprobar("Las citas terminadas desaparecen de las pendientes", e.clinica.citasEntre(D1, D3).size() == 2 && e.clinica.citasDe("M01").isEmpty());
        comprobar("Historial contiene atendida y cancelada", e.clinica.historialEntre(D1, D3).size() == 2);
        comprobar("Historial incluye ambos extremos", e.clinica.historialEntre(D1, D1).size() == 1 && e.clinica.historialEntre(D2, D2).size() == 1);
        comprobar("Historial excluye fechas fuera del intervalo", e.clinica.historialEntre(D3, D3).isEmpty());
        ArrayList<CitaVeterinaria> historial = e.clinica.historialEntre(D1, D3);
        comprobar("Historial cronologico", historial.get(0) == e.c1 && historial.get(1) == e.c3);
        historial.clear();
        comprobar("Lista de historial independiente", e.clinica.historialEntre(D1, D3).size() == 2);

        esperarArgumento("citasEntre rechaza fecha inicial nula", () -> e.clinica.citasEntre(null, D2));
        esperarArgumento("citasEntre rechaza intervalo invertido", () -> e.clinica.citasEntre(D3, D1));
        esperarArgumento("citasDe rechaza identificador nulo", () -> e.clinica.citasDe(null));
        esperarArgumento("citasDe rechaza identificador vacio", () -> e.clinica.citasDe("  "));
        esperarArgumento("historialEntre rechaza fecha final nula", () -> e.clinica.historialEntre(D1, null));
        esperarArgumento("historialEntre rechaza intervalo invertido", () -> e.clinica.historialEntre(D3, D1));

        Escenario huecos = preparar();
        comprobar("GENERAL: primer hueco de otro veterinario a las 9", huecos.clinica.veterinarioConPrimerHueco(Especialidad.GENERAL, D1, 30) == huecos.cirujano);
        comprobar("CIRUGIA: veterinario con especialidad correcta", huecos.clinica.veterinarioConPrimerHueco(Especialidad.CIRUGIA, D1, 30) == huecos.cirujano);
        comprobar("EXOTICOS: veterinario con especialidad correcta", huecos.clinica.veterinarioConPrimerHueco(Especialidad.EXOTICOS, D1, 30) == huecos.exoticos);
        comprobar("Domingo no hay veterinario disponible", huecos.clinica.veterinarioConPrimerHueco(Especialidad.GENERAL, DOMINGO, 30) == null);
        comprobar("Duracion superior a la jornada no tiene hueco", huecos.clinica.veterinarioConPrimerHueco(Especialidad.GENERAL, D1, 661) == null);
        esperarArgumento("Primer hueco rechaza especialidad nula", () -> huecos.clinica.veterinarioConPrimerHueco(null, D1, 30));
        esperarArgumento("Primer hueco rechaza fecha nula", () -> huecos.clinica.veterinarioConPrimerHueco(Especialidad.GENERAL, null, 30));
        esperarArgumento("Primer hueco rechaza duracion cero", () -> huecos.clinica.veterinarioConPrimerHueco(Especialidad.GENERAL, D1, 0));

        comprobar("Las consultas no han alterado las agendas", huecos.general.getAgenda().getNumCitas() == 2 && huecos.cirujano.getAgenda().getNumCitas() == 2 && huecos.exoticos.getAgenda().getNumCitas() == 0);

        System.out.println("RESULTADO: " + correctas + "/" + total + " pruebas correctas");
        if (correctas != total) {
            throw new AssertionError("Hay pruebas fallidas");
        }
    }
}
