public class PruebasEspecie {

    public static void main(String[] args) {
        comprobar("Perro: 30 minutos", Especie.PERRO.getDuracionConsulta() == 30);
        comprobar("Perro: especialidad General", Especie.PERRO.getEspecialidad() == Especialidad.GENERAL);

        comprobar("Gato: 30 minutos", Especie.GATO.getDuracionConsulta() == 30);
        comprobar("Gato: especialidad General", Especie.GATO.getEspecialidad() == Especialidad.GENERAL);

        comprobar("Exotico: 45 minutos", Especie.EXOTICO.getDuracionConsulta() == 45);
        comprobar("Exotico: especialidad Exoticos", Especie.EXOTICO.getEspecialidad() == Especialidad.EXOTICOS);

        comprobar("Nombre de la especie", Especie.PERRO.getNombre().equals("Perro"));
    }

    private static void comprobar(String prueba, boolean correcto) {
        System.out.println((correcto ? "Correcto: " : "ERROR: ") + prueba);
    }
}
