import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Clase para probar el funcionamiento de las cirugias veterinarias.
 * Comprueba el precio, la duracion, los datos y las normas de las cirugias.
 */
public class PruebaCirugia {

    /**
     * Ejecuta las pruebas de la clase Cirugia.
     *
     * @param args argumentos del programa
     */
    public static void main(String[] args) {
        try {
            Mascota perro = new Mascota("M01", "Toby", "Ana", Especie.PERRO, LocalDate.of(2020, 5, 10), 28000);
            Veterinario veterinario = new Veterinario("V01", "Carlos", Especialidad.CIRUGIA);
            Cirugia cirugia = new Cirugia("Ana", LocalDate.of(2026, 11, 23), LocalTime.of(10, 0), 120, perro, veterinario, "Esterilizacion");
            comprobar("Precio cirugia de 120 minutos y 28 kg: 22200 centimos", cirugia.precio() == 22200);

            comprobar("Duracion de la cirugia: 120 minutos", cirugia.getDuracion() == 120);
            comprobar("Especialidad requerida: Cirugia", cirugia.especialidadRequerida() == Especialidad.CIRUGIA);
            comprobar("Tipo de cita: Cirugia", cirugia.getTipo().equals("Cirugia"));
            comprobar("Descripcion de la cirugia", cirugia.descripcion().equals("Esterilizacion"));

            Cirugia cirugiaNueva = cirugia.conInicio(LocalTime.of(11, 0));
            comprobar("Nueva cirugia empieza a las 11:00", cirugiaNueva.getInicio().equals(LocalTime.of(11, 0)));
            comprobar("Cirugia original sigue a las 10:00", cirugia.getInicio().equals(LocalTime.of(10, 0)));
            comprobar("Nueva cirugia conserva la duracion", cirugiaNueva.getDuracion() == 120);

            comprobar("Nueva cirugia conserva la mascota", cirugiaNueva.getMascota() == perro);
            comprobar("Nueva cirugia conserva el veterinario", cirugiaNueva.getVeterinario() == veterinario);
            comprobar("Nueva cirugia conserva la intervencion", cirugiaNueva.descripcion().equals("Esterilizacion"));
            comprobar("Nueva cirugia sigue siendo Cirugia", cirugiaNueva.getTipo().equals("Cirugia"));

            //Prueba intervención vacía
            try {
                new Cirugia("Ana", LocalDate.of(2026, 11, 23), LocalTime.of(10, 0), 120, perro, veterinario, "");
                comprobar("No permite intervencion vacia", false);

            } catch (ArgumentoException e) {
                comprobar("No permite intervencion vacia", true);
            }

            //Prueba intervención null
            try {
                new Cirugia("Ana", LocalDate.of(2026, 11, 23), LocalTime.of(10, 0), 120, perro, veterinario, null);
                comprobar("No permite intervencion null", false);

            } catch (ArgumentoException e) {
                comprobar("No permite intervencion null", true);
            }

            //Prueba mascota null
            try {
                new Cirugia("Ana", LocalDate.of(2026, 11, 23), LocalTime.of(10, 0), 120, null, veterinario, "Esterilizacion");
                comprobar("No permite mascota null", false);

            } catch (ArgumentoException e) {
                comprobar("No permite mascota null", true);
            }

            //Prueba veterinario null
            try {
                new Cirugia("Ana", LocalDate.of(2026, 11, 23), LocalTime.of(10, 0), 120, perro, null, "Esterilizacion");
                comprobar("No permite veterinario null", false);

            } catch (ArgumentoException e) {
                comprobar("No permite veterinario null", true);
            }

            //Prueba tiempo mínimo
            try {
                Cirugia cirugiaCorta = new Cirugia("Ana", LocalDate.of(2026, 11, 23), LocalTime.of(10, 0), 20, perro, veterinario, "Esterilizacion");
                cirugiaCorta.comprobarNormas(LocalDate.of(2026, 11, 19), LocalTime.of(10, 0));
                comprobar("No permite cirugia de 20 minutos", false);

            } catch (ClinicaException e) {
                comprobar("No permite cirugia de 20 minutos", true);
            }

            //Prueba tiempo máximo
            try {
                Cirugia cirugiaLarga = new Cirugia("Ana", LocalDate.of(2026, 11, 23), LocalTime.of(9, 0), 250, perro, veterinario, "Esterilizacion");
                cirugiaLarga.comprobarNormas(LocalDate.of(2026, 11, 19), LocalTime.of(10, 0));
                comprobar("No permite cirugia de 250 minutos", false);

            } catch (ClinicaException e) {
                comprobar("No permite cirugia de 250 minutos", true);
            }

            //Prueba hora máxima
            try {
                Cirugia cirugiaTarde = new Cirugia("Ana", LocalDate.of(2026, 11, 23), LocalTime.of(13, 0), 120, perro, veterinario, "Esterilizacion");
                cirugiaTarde.comprobarNormas(LocalDate.of(2026, 11, 19), LocalTime.of(10, 0));
                comprobar("No permite cirugia que termina a las 15:00", false);

            } catch (ClinicaException e) {
                comprobar("No permite cirugia que termina a las 15:00", true);
            }

            comprobar("Cirugia pendiente no genera ingresos", cirugia.ingreso() == 0);

            //Prueba cirugía atendida genera ingresos
            try {
                cirugia.terminar(Resultado.ATENDIDA, "Operacion realizada correctamente");
                comprobar("Cirugia terminada como atendida", cirugia.getResultado() == Resultado.ATENDIDA);
                comprobar("Cirugia atendida genera 22200 centimos", cirugia.ingreso() == 22200);

            } catch (ClinicaException e) {
                IO.println("ERROR al terminar la cirugia: " + e.getMessage());
            }

        } catch (ArgumentoException e) {
            IO.println("ERROR al crear la cirugia: " + e.getMessage());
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
