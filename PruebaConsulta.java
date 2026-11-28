import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

/**
 * Clase para probar el funcionamiento de las consultas veterinarias.
 * Comprueba la duracion, el precio, la especialidad y los datos de las consultas.
 */
public class PruebaConsulta {

    /**
     * Ejecuta las pruebas de la clase Consulta.
     *
     * @param args argumentos del programa
     */
    public static void main(String[] args) {
        try {
            // CONSULTA DE PERRO
            Mascota perro = new Mascota("M01", "Toby", "Ana", Especie.PERRO, LocalDate.of(2020, 5, 10), 12000);
            Veterinario veterinario = new Veterinario("V01", "Carlos", Especialidad.GENERAL);
            Consulta consulta = new Consulta(perro, veterinario, LocalDate.of(2026, 11, 23), LocalTime.of(10, 0), "Revision anual");
            comprobar("Consulta de perro: 30 minutos", consulta.getDuracion() == 30);
            comprobar("Precio consulta de perro: 3500 centimos", consulta.precio() == 3500);
            comprobar("Especialidad consulta de perro: General", consulta.especialidadRequerida() == Especialidad.GENERAL);
            comprobar("Motivo consulta de perro", consulta.descripcion().equals("Revision anual"));


            // CONSULTA DE ANIMAL EXOTICO
            Mascota exotico = new Mascota("M02", "Loro", "Luis", Especie.EXOTICO, LocalDate.of(2022, 3, 15), 800);
            Veterinario veterinarioExoticos = new Veterinario("V02", "Laura", Especialidad.EXOTICOS);

            Consulta consultaExotico = new Consulta(exotico, veterinarioExoticos, LocalDate.of(2026, 11, 23), LocalTime.of(11, 0), "Revision general");
            comprobar("Consulta de exotico: 45 minutos", consultaExotico.getDuracion() == 45);
            comprobar("Precio consulta de exotico: 3500 centimos", consultaExotico.precio() == 3500);
            comprobar("Especialidad consulta de exotico: Exoticos", consultaExotico.especialidadRequerida() == Especialidad.EXOTICOS);
            comprobar("Motivo consulta de exotico", consultaExotico.descripcion().equals("Revision general"));

            // CAMBIO DE HORA
            Consulta consultaNueva = consulta.conInicio(LocalTime.of(12, 0));
            comprobar("Nueva consulta empieza a las 12:00", consultaNueva.getInicio().equals(LocalTime.of(12, 0)));
            comprobar("Consulta original sigue a las 10:00", consulta.getInicio().equals(LocalTime.of(10, 0)));
            comprobar("Nueva consulta conserva la mascota", consultaNueva.getMascota() == perro);
            comprobar("Nueva consulta conserva el veterinario", consultaNueva.getVeterinario() == veterinario);
            comprobar("Nueva consulta conserva el motivo", consultaNueva.descripcion().equals("Revision anual"));
            comprobar("Nueva consulta sigue siendo Consulta", consultaNueva.getTipo().equals("Consulta"));

            // PRUEBA DE MOTIVO VACIO
            try {
                new Consulta(perro, veterinario, LocalDate.of(2026, 11, 23), LocalTime.of(10, 0), "");
                comprobar("No permite motivo vacio", false);

            } catch (ArgumentoException e) {
                comprobar("No permite motivo vacio", true);
            }

            //PRUEBA MASCOTA NULA
            try {
                new Consulta(null, veterinario, LocalDate.of(2026, 11, 23), LocalTime.of(10, 0), "Revision anual");
                comprobar("No permite mascota nula", false);

            } catch (ArgumentoException e) {
                comprobar("No permite mascota nula", true);
            }

            //PRUEBA VETERINARIO NULO
            try {
                new Consulta(perro, null, LocalDate.of(2026, 11, 23), LocalTime.of(10, 0), "Revision anual");
                comprobar("No permite veterinario nulo", false);

            } catch (ArgumentoException e) {
                comprobar("No permite veterinario nulo", true);
            }

            //PRUEBA MOTIVO NULL
            try {
                new Consulta(perro, veterinario, LocalDate.of(2026, 11, 23), LocalTime.of(10, 0), null);
                comprobar("No permite motivo nulo", false);

            } catch (ArgumentoException e) {
                comprobar("No permite motivo nulo", true);
            }

        } catch (ArgumentoException e) {
            System.out.println("ERROR al crear la consulta: " + e.getMessage());
        }
    }

    /**
     * Muestra si una prueba se ha realizado correctamente.
     *
     * @param prueba nombre de la prueba
     * @param correcto indica si la prueba es correcta
     */
    private static void comprobar(String prueba, boolean correcto) {
        System.out.println((correcto ? "Correcto: " : "ERROR: ") + prueba);
    }
}

