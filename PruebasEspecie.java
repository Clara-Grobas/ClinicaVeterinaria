/**
 * Pruebas del enumerado Especie.
 * Comprueba que cada especie devuelve la duracion de su consulta y la
 * especialidad exigida que indica el enunciado, y su nombre.
 * Cada comprobacion imprime "Correcto" o "ERROR".
 */
public class PruebasEspecie {

    /** Ejecuta todas las pruebas de Especie. */
    public static void main(String[] args) {
        comprobar("Perro: 30 minutos", Especie.PERRO.getDuracionConsulta() == 30);
        comprobar("Perro: especialidad General", Especie.PERRO.getEspecialidad() == Especialidad.GENERAL);

        comprobar("Gato: 30 minutos", Especie.GATO.getDuracionConsulta() == 30);
        comprobar("Gato: especialidad General", Especie.GATO.getEspecialidad() == Especialidad.GENERAL);

        comprobar("Exotico: 45 minutos", Especie.EXOTICO.getDuracionConsulta() == 45);
        comprobar("Exotico: especialidad Exoticos", Especie.EXOTICO.getEspecialidad() == Especialidad.EXOTICOS);

        comprobar("Nombre de la especie", Especie.PERRO.getNombre().equals("Perro"));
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