import java.time.LocalDate;

public class PruebasMascota {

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

    private static void probarInvalida(String prueba, String id, String nombre, String propietario,
                                       Especie especie, LocalDate nacimiento, int peso) {
        try {
            new Mascota(id, nombre, propietario, especie, nacimiento, peso);
            comprobar(prueba, false);
        } catch (ArgumentoException e) {
            comprobar(prueba, true);
        }
    }

    private static void comprobar(String prueba, boolean correcto) {
        IO.println((correcto ? "Correcto: " : "ERROR: ") + prueba);
    }
}