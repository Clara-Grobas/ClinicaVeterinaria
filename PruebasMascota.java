import java.time.LocalDate;

/**
 * Pruebas de la clase Mascota.
 * Comprueba los datos que devuelve, el calculo de la edad (incluidos el dia
 * antes y el dia del cumpleaños) y que rechaza los datos no validos.
 * Cada comprobacion imprime "Correcto" o "ERROR".
 */
public class PruebasMascota {

    /** Ejecuta todas las pruebas de Mascota. */
    public static void main(String[] args) {
        try {
            LocalDate nacimiento = LocalDate.of(2020, 3, 15);
            Mascota toby = new Mascota("M001", "Toby", "Ana García", Especie.PERRO, nacimiento, 28000);

            IO.println("PRUEBA 1: DATOS");
            comprobar("Id", toby.getId().equals("M001"));
            comprobar("Nombre", toby.getNombre().equals("Toby"));
            comprobar("Propietario", toby.getPropietario().equals("Ana García"));
            comprobar("Especie", toby.getEspecie() == Especie.PERRO);
            comprobar("Nacimiento", toby.getNacimiento().equals(nacimiento));
            comprobar("Peso en gramos", toby.getPeso() == 28000);
            comprobar("toString", toby.toString().equals("M001 Toby (Perro) - Ana García"));

            IO.println("\nPRUEBA 2: EDAD");
            comprobar("Edad a 19/11/2026 es 6", toby.getEdad(LocalDate.of(2026, 11, 19)) == 6);
            comprobar("El dia antes del cumpleaños es 5", toby.getEdad(LocalDate.of(2026, 3, 14)) == 5);
            comprobar("El dia del cumpleaños es 6", toby.getEdad(LocalDate.of(2026, 3, 15)) == 6);
            comprobar("El dia del nacimiento es 0", toby.getEdad(nacimiento) == 0);

            IO.println("\nPRUEBA 3: EDAD NO VALIDA");
            try {
                toby.getEdad(LocalDate.of(2019, 1, 1));
                comprobar("Fecha anterior al nacimiento", false);
            } catch (ArgumentoException e) {
                comprobar("Fecha anterior al nacimiento", true);
            }
            try {
                toby.getEdad(null);
                comprobar("Fecha nula", false);
            } catch (ArgumentoException e) {
                comprobar("Fecha nula", true);
            }

            IO.println("\nPRUEBA 4: DATOS NO VALIDOS");
            probarInvalida("Id vacio", "", "Toby", "Ana García", Especie.PERRO, nacimiento, 28000);
            probarInvalida("Id nulo", null, "Toby", "Ana García", Especie.PERRO, nacimiento, 28000);
            probarInvalida("Nombre vacio", "M001", " ", "Ana García", Especie.PERRO, nacimiento, 28000);
            probarInvalida("Propietario nulo", "M001", "Toby", null, Especie.PERRO, nacimiento, 28000);
            probarInvalida("Especie nula", "M001", "Toby", "Ana García", null, nacimiento, 28000);
            probarInvalida("Nacimiento nulo", "M001", "Toby", "Ana García", Especie.PERRO, null, 28000);
            probarInvalida("Peso cero", "M001", "Toby", "Ana García", Especie.PERRO, nacimiento, 0);
            probarInvalida("Peso negativo", "M001", "Toby", "Ana García", Especie.PERRO, nacimiento, -5);

        } catch (ArgumentoException e) {
            IO.println("ERROR inesperado: " + e.getMessage());
        }
    }

    /**
     * Comprueba que crear una mascota con esos datos lanza ArgumentoException.
     * @param prueba descripcion del caso que se prueba
     * @param id identificador de la mascota
     * @param nombre nombre de la mascota
     * @param propietario nombre del propietario
     * @param especie especie de la mascota
     * @param nacimiento fecha de nacimiento
     * @param peso peso en gramos
     */
    private static void probarInvalida(String prueba, String id, String nombre, String propietario,
                                       Especie especie, LocalDate nacimiento, int peso) {
        try {
            new Mascota(id, nombre, propietario, especie, nacimiento, peso);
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