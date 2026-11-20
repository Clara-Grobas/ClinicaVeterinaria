import java.time.LocalTime;

/**
 * Pruebas de la clase Veterinario.
 * Comprueba sus datos, que su agenda tiene el horario de la clinica (9:00 a
 * 20:00), la regla de especialidades de puedeAtender y los datos no validos.
 * Cada comprobacion imprime "Correcto" o "ERROR".
 */
public class PruebasVeterinario {

    /** Ejecuta todas las pruebas de Veterinario. */
    public static void main(String[] args) {
        try {
            Veterinario general = new Veterinario("V1", "Laura Martín", Especialidad.GENERAL);
            Veterinario cirujano = new Veterinario("V2", "Pablo Ortega", Especialidad.CIRUGIA);
            Veterinario exoticos = new Veterinario("V3", "Elena Sanz", Especialidad.EXOTICOS);

            IO.println("PRUEBA 1: DATOS");
            comprobar("Codigo", general.getCodigo().equals("V1"));
            comprobar("Nombre", general.getNombre().equals("Laura Martín"));
            comprobar("Especialidad", general.getEspecialidad() == Especialidad.GENERAL);
            comprobar("toString", general.toString().equals("V1 Laura Martín (GENERAL)"));

            IO.println("\nPRUEBA 2: AGENDA");
            comprobar("Apertura a las 9:00", general.getAgenda().getApertura().equals(LocalTime.of(9, 0)));
            comprobar("Cierre a las 20:00", general.getAgenda().getCierre().equals(LocalTime.of(20, 0)));
            comprobar("Agenda vacia", general.getAgenda().getNumCitas() == 0);
            comprobar("Cada veterinario tiene su agenda",
                    general.getAgenda() != cirujano.getAgenda());

            IO.println("\nPRUEBA 3: PUEDE ATENDER");
            comprobar("General atiende General", general.puedeAtender(Especialidad.GENERAL));
            comprobar("General no atiende Cirugia", !general.puedeAtender(Especialidad.CIRUGIA));
            comprobar("General no atiende Exoticos", !general.puedeAtender(Especialidad.EXOTICOS));

            comprobar("Cirugia atiende General", cirujano.puedeAtender(Especialidad.GENERAL));
            comprobar("Cirugia atiende Cirugia", cirujano.puedeAtender(Especialidad.CIRUGIA));
            comprobar("Cirugia no atiende Exoticos", !cirujano.puedeAtender(Especialidad.EXOTICOS));

            comprobar("Exoticos atiende General", exoticos.puedeAtender(Especialidad.GENERAL));
            comprobar("Exoticos no atiende Cirugia", !exoticos.puedeAtender(Especialidad.CIRUGIA));
            comprobar("Exoticos atiende Exoticos", exoticos.puedeAtender(Especialidad.EXOTICOS));

            IO.println("\nPRUEBA 4: DATOS NO VALIDOS");
            probarInvalido("Codigo vacio", "", "Laura Martín", Especialidad.GENERAL);
            probarInvalido("Codigo nulo", null, "Laura Martín", Especialidad.GENERAL);
            probarInvalido("Nombre vacio", "V1", " ", Especialidad.GENERAL);
            probarInvalido("Especialidad nula", "V1", "Laura Martín", null);

            try {
                general.puedeAtender(null);
                comprobar("puedeAtender con especialidad nula", false);
            } catch (ArgumentoException e) {
                comprobar("puedeAtender con especialidad nula", true);
            }

        } catch (ArgumentoException e) {
            IO.println("ERROR inesperado: " + e.getMessage());
        }
    }

    /**
     * Comprueba que crear un veterinario con esos datos lanza ArgumentoException.
     * @param prueba descripcion del caso que se prueba
     * @param codigo codigo del veterinario
     * @param nombre nombre del veterinario
     * @param especialidad especialidad del veterinario
     */
    private static void probarInvalido(String prueba, String codigo, String nombre, Especialidad especialidad) {
        try {
            new Veterinario(codigo, nombre, especialidad);
            comprobar(prueba, false);
        } catch (ArgumentoException e) {
            comprobar(prueba, true);
        }
    }

    /**
     * Imprime el resultado de una comprobacion.
     * @param prueba descripcion de lo que se comprueba
     * @param correcto true si la comprobacion se cumple
     */
    private static void comprobar(String prueba, boolean correcto) {
        IO.println((correcto ? "Correcto: " : "ERROR: ") + prueba);
    }
}