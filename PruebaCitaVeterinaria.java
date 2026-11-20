import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Clase para probar el funcionamiento de las citas veterinarias.
 * Comprueba las normas, los ingresos y el polimorfismo.
 */
public class PruebaCitaVeterinaria {

    /**
     * Ejecuta las pruebas de las citas veterinarias.
     *
     * @param args argumentos del programa
     */
    public static void main(String[] args) {
        try {
            LocalDate hoy = LocalDate.of(2026, 11, 19);
            LocalDate lunes = LocalDate.of(2026, 11, 23);
            Mascota perro = new Mascota("M01", "Toby", "Ana", Especie.PERRO, LocalDate.of(2020, 5, 10), 28000);
            Mascota exotico = new Mascota("M02", "Kiwi", "Luis", Especie.EXOTICO, LocalDate.of(2022, 3, 15), 1800);
            Veterinario general = new Veterinario("V01", "Carlos", Especialidad.GENERAL);
            Veterinario cirujano = new Veterinario("V02", "Laura", Especialidad.CIRUGIA);

            // Comprobar normas

            Consulta consulta = new Consulta("Ana", lunes, LocalTime.of(10, 0), perro, general, "Revision");

            try {
                consulta.comprobarNormas(hoy, LocalTime.of(8, 0));
                comprobar("Consulta valida", true);
            } catch (ClinicaException e) {
                comprobar("Consulta valida", false);
            }

            Consulta domingo = new Consulta("Ana", LocalDate.of(2026, 11, 22), LocalTime.of(10, 0), perro, general, "Revision");

            try {
                domingo.comprobarNormas(hoy, LocalTime.of(8, 0));
                comprobar("No permite domingo", false);
            } catch (ClinicaException e) {
                comprobar("No permite domingo", true);
            }

            Consulta tarde = new Consulta("Ana", lunes,
                    LocalTime.of(19, 45), perro, general, "Revision");

            try {
                tarde.comprobarNormas(hoy, LocalTime.of(8, 0));
                comprobar("No permite terminar despues de las 20:00", false);
            } catch (ClinicaException e) {
                comprobar("No permite terminar despues de las 20:00", true);
            }

            Consulta pasada = new Consulta("Ana", LocalDate.of(2026, 11, 18), LocalTime.of(10, 0), perro, general, "Revision");

            try {
                pasada.comprobarNormas(hoy, LocalTime.of(8, 0));
                comprobar("No permite citas pasadas", false);
            } catch (ClinicaException e) {
                comprobar("No permite citas pasadas", true);
            }

            Consulta especialidadIncorrecta = new Consulta("Luis", lunes, LocalTime.of(11, 0), exotico, general, "Revision");

            try {
                especialidadIncorrecta.comprobarNormas(hoy, LocalTime.of(8, 0));
                comprobar("No permite especialidad incorrecta", false);
            } catch (ClinicaException e) {
                comprobar("No permite especialidad incorrecta", true);
            }

            Cirugia cirugia = new Cirugia("Ana", lunes, LocalTime.of(12, 0), 120, perro, cirujano, "Esterilizacion");

            try {
                cirugia.comprobarNormas(hoy, LocalTime.of(8, 0));
                comprobar("Cirugia termina a las 14:00", true);
            } catch (ClinicaException e) {
                comprobar("Cirugia termina a las 14:00", false);
            }

            Cirugia cirugiaTarde = new Cirugia("Ana", lunes, LocalTime.of(12, 30), 120, perro, cirujano, "Operacion");

            try {
                cirugiaTarde.comprobarNormas(hoy, LocalTime.of(8, 0));
                comprobar("No permite cirugia despues de las 14:00", false);
            } catch (ClinicaException e) {
                comprobar("No permite cirugia despues de las 14:00", true);
            }

            //Terminar e ingresos

            comprobar("Consulta pendiente no genera ingresos", consulta.ingreso() == 0);
            consulta.terminar(Resultado.ATENDIDA, "Todo correcto");
            comprobar("Consulta atendida genera 3500 centimos", consulta.ingreso() == 3500);
            comprobar("Se guardan las notas", consulta.getNotas().equals("Todo correcto"));

            // Polimorfismo

            CitaVeterinaria cita1 = new Consulta("Ana", lunes, LocalTime.of(10, 0), perro, general, "Revision");
            CitaVeterinaria cita2 = new Cirugia("Ana", lunes, LocalTime.of(9, 0), 120, perro, cirujano, "Operacion");
            comprobar("Precio consulta mediante CitaVeterinaria", cita1.precio() == 3500);
            comprobar("Precio cirugia mediante CitaVeterinaria", cita2.precio() == 22200);
            comprobar("Especialidad de cirugia", cita2.especialidadRequerida() == Especialidad.CIRUGIA);

            CitaVeterinaria nueva = cita2.conInicio(LocalTime.of(10, 0));
            comprobar("Retrasar conserva el tipo Cirugia", nueva instanceof Cirugia);

        } catch (ArgumentoException e) {
            IO.println("ERROR: " + e.getMessage());
        } catch (ClinicaException e) {
            IO.println("ERROR: " + e.getMessage());
        }
    }

    /**
     * Muestra si una prueba se ha realizado correctamente.
     *
     * @param prueba nombre de la prueba
     * @param correcto indica si la prueba es correcta
     */
    private static void comprobar(String prueba, boolean correcto) {
        IO.println((correcto ? "Correcto: " : "ERROR: ") + prueba);
    }
}
