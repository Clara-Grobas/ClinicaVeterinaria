import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Comprueba los metodos de desenlace de las citas veterinarias.
 *
 * <p>Incluye pruebas de citas atendidas, no presentadas y canceladas,
 * restricciones temporales, ingresos y validacion de errores.</p>
 */
public class PruebasClinicaDesenlaces {
    private static int total = 0;
    private static int correctas = 0;
    private static final LocalDate DIA = LocalDate.of(2026, 12, 1);
    private static final LocalDateTime ANTES = LocalDateTime.of(DIA, LocalTime.of(9, 59));
    private static final LocalDateTime INICIO = LocalDateTime.of(DIA, LocalTime.of(10, 0));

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
     * Agrupa los objetos utilizados en cada escenario de pruebas.
     */
    private static class Escenario {
        Clinica clinica;
        Veterinario veterinario;
        Mascota mascota;
        Consulta cita;
    }

    /**
     * Prepara una clinica con un veterinario, una mascota
     * y una consulta pendiente a las 10:00.
     *
     * @return escenario inicializado con una cita pendiente
     * @throws ArgumentoException si algun dato no es valido
     * @throws ClinicaException si no se puede programar la cita
     */
    private static Escenario preparar() throws ArgumentoException, ClinicaException {
        Escenario e = new Escenario();
        e.clinica = new Clinica("Clinica de pruebas");
        e.veterinario = new Veterinario("V01", "Laura", Especialidad.GENERAL);
        e.mascota = new Mascota("M01", "Toby", "Ana", Especie.PERRO, LocalDate.of(2020, 5, 10), 12000);
        e.clinica.addVeterinario(e.veterinario);
        e.clinica.addMascota(e.mascota);
        e.cita = new Consulta(e.mascota, e.veterinario, DIA, LocalTime.of(10, 0), "Revision");
        e.clinica.programar(e.cita, LocalDateTime.of(2026, 11, 30, 12, 0));
        return e;
    }

    /**
     * Comprueba que una cita sigue pendiente y sin modificaciones.
     *
     * <p>Verifica que la cita permanece en la agenda, que el historial
     * esta vacio y que no se han asignado resultado ni notas.</p>
     *
     * @param e escenario que se quiere comprobar
     * @return true si la cita permanece pendiente y sin cambios
     * @throws ArgumentoException si falla la consulta de la agenda
     */
    private static boolean pendienteIntacta(Escenario e) throws ArgumentoException {
        return e.veterinario.getAgenda().getNumCitas() == 1 && e.veterinario.getAgenda().getCitaDe("M01", DIA) == e.cita && e.clinica.getHistorial().isEmpty() && e.cita.getResultado() == null && e.cita.getNotas().isEmpty();
    }

    /**
     * Comprueba que una operacion no permitida lanza ClinicaException
     * y no modifica la cita, la agenda ni el historial.
     *
     * @param nombre descripcion de la prueba
     * @param e escenario sobre el que se realiza la operacion
     * @param operacion tipo de operacion: 1 atender,
     *                  2 no presentado y 3 cancelar
     * @param ahora fecha y hora en que se intenta la operacion
     * @throws ArgumentoException si falla la consulta de la agenda
     */
    private static void rechazadaSinCambios(String nombre, Escenario e, int operacion, LocalDateTime ahora) throws ArgumentoException {
        boolean lanzo = false;
        try {
            if (operacion == 1) e.clinica.atender("V01", "M01", DIA,"Prueba", ahora );
            if (operacion == 2) e.clinica.noPresentado("V01", "M01", DIA, ahora);
            if (operacion == 3) e.clinica.cancelar("V01", "M01", DIA, ahora);
        } catch (ClinicaException ex) {
            lanzo = true;
        }
        comprobar(nombre, lanzo && pendienteIntacta(e));
    }

    /**
     * Ejecuta las pruebas de desenlaces de la clinica.
     *
     * <p>Comprueba los resultados de las citas, el traslado al historial,
     * los ingresos y que las operaciones invalidas no alteren los datos.</p>
     *
     * @param args argumentos de ejecucion, no utilizados
     */
    public static void main(String[] args) {
        try {
            Escenario atendida = preparar();
            comprobar("Cita inicialmente pendiente", pendienteIntacta(atendida));
            rechazadaSinCambios("No se puede atender antes de empezar", atendida, 1, ANTES);
            CitaVeterinaria a = atendida.clinica.atender("V01", "M01", DIA, "Revision correcta", INICIO);
            comprobar("Atender devuelve la misma cita", a == atendida.cita);
            comprobar("Resultado ATENDIDA", a.getResultado() == Resultado.ATENDIDA);
            comprobar("La cita atendida guarda las notas", a.getNotas().equals("Revision correcta"));            comprobar("Se elimina de la agenda", atendida.veterinario.getAgenda().getNumCitas() == 0);
            comprobar("Se incorpora al historial una sola vez", atendida.clinica.getHistorial().size() == 1 && atendida.clinica.getHistorial().get(0) == a);
            comprobar("Atendida genera 3500 centimos", a.ingreso() == 3500);
            boolean segundaVez = false;
            try { atendida.clinica.atender("V01", "M01", DIA, "Segunda atencion",INICIO.plusMinutes(5)); }
            catch (ClinicaException ex) { segundaVez = true; }
            comprobar("No se puede atender dos veces", segundaVez && atendida.clinica.getHistorial().size() == 1 && atendida.veterinario.getAgenda().getNumCitas() == 0 && a.getResultado() == Resultado.ATENDIDA);;

            Escenario ausente = preparar();
            rechazadaSinCambios("No presentado antes de empezar", ausente, 2, ANTES);
            CitaVeterinaria n = ausente.clinica.noPresentado("V01", "M01", DIA, INICIO.plusMinutes(10));
            comprobar("Resultado NO_PRESENTADO", n == ausente.cita && n.getResultado() == Resultado.NO_PRESENTADO);
            comprobar("No presentado no genera ingresos", n.ingreso() == 0);
            comprobar("No presentado sin notas", n.getNotas().isEmpty());
            comprobar("No presentado pasa al historial y sale de agenda", ausente.clinica.getHistorial().size() == 1 && ausente.veterinario.getAgenda().getNumCitas() == 0);

            Escenario cancelada = preparar();
            rechazadaSinCambios("No se puede cancelar cuando ya ha empezado", cancelada, 3, INICIO);
            CitaVeterinaria c = cancelada.clinica.cancelar("V01", "M01", DIA, ANTES);
            comprobar("Resultado CANCELADA", c == cancelada.cita && c.getResultado() == Resultado.CANCELADA);
            comprobar("Cancelada no genera ingresos", c.ingreso() == 0);
            comprobar("Cancelada sin notas", c.getNotas().isEmpty());
            comprobar("Cancelada pasa al historial y sale de agenda", cancelada.clinica.getHistorial().size() == 1 && cancelada.veterinario.getAgenda().getNumCitas() == 0);

            Escenario errores = preparar();
            boolean fallo = false;
            try { errores.clinica.atender("V99", "M01", DIA,"Prueba", INICIO); }
            catch (ClinicaException ex) { fallo = true; }
            comprobar("Veterinario inexistente no modifica nada", fallo && pendienteIntacta(errores));

            fallo = false;
            try { errores.clinica.cancelar("V01", "M99", DIA, ANTES); }
            catch (ClinicaException ex) { fallo = true; }
            comprobar("Mascota inexistente no modifica nada", fallo && pendienteIntacta(errores));

            fallo = false;
            try { errores.clinica.noPresentado("V01", "M01", DIA.plusDays(1), INICIO.plusDays(1)); }
            catch (ClinicaException ex) { fallo = true; }
            comprobar("Fecha equivocada no modifica nada", fallo && pendienteIntacta(errores));

            fallo = false;
            try { errores.clinica.atender("V01", "M01", DIA, "Prueba", null); }
            catch (ClinicaException ex) { fallo = true; }
            comprobar("Hora actual nula no modifica nada", fallo && pendienteIntacta(errores));

            fallo = false;
            try { errores.clinica.cancelar(null, "M01", DIA, ANTES); }
            catch (ClinicaException ex) { fallo = true; }
            comprobar("Codigo nulo no modifica nada", fallo && pendienteIntacta(errores));

            comprobar("Formato de euros", Clinica.euros(1250).equals("12,50 €"));
            System.out.println("RESULTADO: " + correctas + "/" + total + " pruebas correctas");
            if (correctas != total) throw new AssertionError("Hay pruebas fallidas");
        } catch (ArgumentoException | ClinicaException ex) {
            throw new AssertionError("Error inesperado durante las pruebas: " + ex.getMessage(), ex);
        }
    }
}
