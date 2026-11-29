import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.io.IOException;
import java.io.ObjectOutputStream;

/**
 * Pruebas de GestorFicheros: guardar y cargar.
 * Comprueba que se recupera el escenario del enunciado, que las citas apuntan
 * a los mismos objetos Mascota y Veterinario que las listas de la clinica y
 * que los datos incorrectos lanzan la excepcion que corresponde.
 * Cada comprobacion imprime "Correcto" o "ERROR".
 */
public class PruebasGestorFicheros {
    private static int total = 0;
    private static int correctas = 0;

    /** Accion que puede lanzar una excepcion, para probar que falla. */
    private interface Accion {
        void ejecutar() throws Exception;
    }

    /** Ejecuta todas las pruebas de guardar y cargar. */
    public static void main(String[] args) {
        try {
            Path directorio = Files.createTempDirectory("clinica");

            IO.println("PRUEBA 1: GUARDAR Y CARGAR EL ESCENARIO");
            Clinica clinica = crearEscenario();
            Mascota luna = clinica.buscarMascota("M004");
            Veterinario v1 = clinica.buscarVeterinario("V1");
            clinica.programar(new Consulta(luna, v1, LocalDate.of(2026, 10, 26), LocalTime.of(10, 0), "revision"),
                    LocalDateTime.of(2026, 10, 24, 10, 0));

            GestorFicheros.guardar(clinica, directorio);
            comprobar("Se crea el fichero clinica.dat", Files.exists(directorio.resolve(GestorFicheros.FICHERO)));

            Clinica cargada = GestorFicheros.cargar("Clínica Veterinaria", directorio);
            comprobar("Nombre de la clinica", cargada.getNombre().equals("Clínica Veterinaria"));
            comprobar("Numero de veterinarios", cargada.getVeterinarios().size() == 3);
            comprobar("Numero de mascotas", cargada.getMascotas().size() == 4);
            comprobar("Numero de citas del historial", cargada.getHistorial().size() == 5);

            IO.println("\nPRUEBA 2: ORDEN DE LAS LISTAS Y DATOS");
            String[] codigos = {"V1", "V2", "V3"};
            for (int i = 0; i < codigos.length; i++) {
                comprobar("Veterinario " + (i + 1) + " en su posicion",
                        cargada.getVeterinarios().get(i).getCodigo().equals(codigos[i]));
            }
            String[] ids = {"M001", "M002", "M003", "M004"};
            for (int i = 0; i < ids.length; i++) {
                comprobar("Mascota " + (i + 1) + " en su posicion",
                        cargada.getMascotas().get(i).getId().equals(ids[i]));
            }
            ArrayList<CitaVeterinaria> original = clinica.getHistorial();
            ArrayList<CitaVeterinaria> recuperado = cargada.getHistorial();
            boolean iguales = original.size() == recuperado.size();
            for (int i = 0; iguales && i < original.size(); i++) {
                iguales = original.get(i).toString().equals(recuperado.get(i).toString())
                        && original.get(i).getResultado() == recuperado.get(i).getResultado()
                        && original.get(i).getNotas().equals(recuperado.get(i).getNotas());
            }
            comprobar("El historial conserva orden, resultados y notas", iguales);
            comprobar("La cita pendiente se conserva en la agenda del veterinario",
                    cargada.buscarVeterinario("V1").getAgenda().getNumCitas() == 1);

            IO.println("\nPRUEBA 3: IDENTIDAD DE OBJETOS");
            boolean mismaMascota = true;
            boolean mismoVeterinario = true;
            for (CitaVeterinaria cita : recuperado) {
                mismaMascota &= cita.getMascota() == cargada.buscarMascota(cita.getMascota().getId());
                mismoVeterinario &= cita.getVeterinario() == cargada.buscarVeterinario(cita.getVeterinario().getCodigo());
            }
            CitaVeterinaria pendiente = (CitaVeterinaria) cargada.buscarVeterinario("V1").getAgenda().getCitaEn(0);
            mismaMascota &= pendiente.getMascota() == cargada.buscarMascota("M004");
            mismoVeterinario &= pendiente.getVeterinario() == cargada.buscarVeterinario("V1");
            comprobar("Cada cita apunta al mismo objeto Mascota de la lista", mismaMascota);
            comprobar("Cada cita apunta al mismo objeto Veterinario de la lista", mismoVeterinario);
            comprobar("Los objetos cargados son copias de los originales",
                    cargada.buscarMascota("M001") != clinica.buscarMascota("M001"));

            IO.println("\nPRUEBA 4: OTROS CASOS DE GUARDAR Y CARGAR");
            Path nuevo = directorio.resolve("datos").resolve("nuevo");
            GestorFicheros.guardar(clinica, nuevo);
            comprobar("Guardar crea el directorio si no existe", Files.exists(nuevo.resolve(GestorFicheros.FICHERO)));
            comprobar("El nombre de la clinica es el que se pide al cargar",
                    GestorFicheros.cargar("Otra clinica", nuevo).getNombre().equals("Otra clinica"));
            Clinica vacia = new Clinica("Vacia");
            GestorFicheros.guardar(vacia, nuevo);
            Clinica vaciaCargada = GestorFicheros.cargar("Vacia", nuevo);
            comprobar("Una clinica vacia se guarda y se carga",
                    vaciaCargada.getVeterinarios().isEmpty() && vaciaCargada.getMascotas().isEmpty()
                            && vaciaCargada.getHistorial().isEmpty());
            IO.println("\nPRUEBA 5: ARGUMENTOS NO VALIDOS");
            comprobarFalla("guardar con clinica nula", ArgumentoException.class,
                    () -> GestorFicheros.guardar(null, directorio));
            comprobarFalla("guardar con directorio nulo", ArgumentoException.class,
                    () -> GestorFicheros.guardar(clinica, null));
            comprobarFalla("cargar con nombre nulo", ArgumentoException.class,
                    () -> GestorFicheros.cargar(null, directorio));
            comprobarFalla("cargar con nombre vacio", ArgumentoException.class,
                    () -> GestorFicheros.cargar(" ", directorio));
            comprobarFalla("cargar con directorio nulo", ArgumentoException.class,
                    () -> GestorFicheros.cargar("Clinica", null));

            IO.println("\nPRUEBA 6: FICHEROS INCORRECTOS");
            Path sinFichero = Files.createTempDirectory("sinfichero");
            comprobarFalla("cargar sin fichero", IOException.class,
                    () -> GestorFicheros.cargar("Clinica", sinFichero));

            Path textos = Files.createTempDirectory("textos");
            escribirObjetos(textos, "hola", "adios", "texto");
            comprobarFalla("cargar un fichero con objetos de otro tipo", ClinicaException.class,
                    () -> GestorFicheros.cargar("Clinica", textos));

            Path listaErronea = Files.createTempDirectory("listaerronea");
            ArrayList<String> cadenas = new ArrayList<>();
            cadenas.add("no soy un veterinario");
            escribirObjetos(listaErronea, cadenas, new ArrayList<Mascota>(), new ArrayList<CitaVeterinaria>());
            comprobarFalla("cargar una lista con elementos de otro tipo", ClinicaException.class,
                    () -> GestorFicheros.cargar("Clinica", listaErronea));

            Path incompleto = Files.createTempDirectory("incompleto");
            escribirObjetos(incompleto, new ArrayList<Veterinario>());
            comprobarFalla("cargar un fichero incompleto", IOException.class,
                    () -> GestorFicheros.cargar("Clinica", incompleto));

            Path danado = Files.createTempDirectory("danado");
            Files.writeString(danado.resolve(GestorFicheros.FICHERO), "esto no es un fichero de datos");
            comprobarFalla("cargar un fichero danado", IOException.class,
                    () -> GestorFicheros.cargar("Clinica", danado));

            IO.println("\nRESULTADO: " + correctas + " de " + total + " comprobaciones correctas");
        } catch (Exception e) {
            IO.println("ERROR inesperado: " + e.getMessage());
        }
    }

    /**
     * Crea el escenario de ejemplo del enunciado (apartado 7).
     * Programa las cinco citas con la fecha actual fija del 16/10/2026 a las 10:00,
     * cancela la quinta, atiende las tres primeras y marca la cuarta como no presentada.
     * @return la clinica con el escenario
     * @throws ArgumentoException si algun dato no es valido
     * @throws ClinicaException si alguna operacion no esta permitida
     */
    static Clinica crearEscenario() throws ArgumentoException, ClinicaException {
        Clinica clinica = new Clinica("Clínica Veterinaria");
        Veterinario v1 = new Veterinario("V1", "Laura Martín", Especialidad.GENERAL);
        Veterinario v2 = new Veterinario("V2", "Pablo Ortega", Especialidad.CIRUGIA);
        Veterinario v3 = new Veterinario("V3", "Elena Sanz", Especialidad.EXOTICOS);
        clinica.addVeterinario(v1);
        clinica.addVeterinario(v2);
        clinica.addVeterinario(v3);

        Mascota toby = new Mascota("M001", "Toby", "Ana García", Especie.PERRO, LocalDate.of(2020, 3, 15), 28000);
        Mascota misi = new Mascota("M002", "Misi", "Bruno López", Especie.GATO, LocalDate.of(2022, 6, 1), 4000);
        Mascota kiwi = new Mascota("M003", "Kiwi", "Carla Ruiz", Especie.EXOTICO, LocalDate.of(2024, 1, 10), 1800);
        Mascota luna = new Mascota("M004", "Luna", "Diego Martín", Especie.PERRO, LocalDate.of(2025, 2, 20), 8000);
        clinica.addMascota(toby);
        clinica.addMascota(misi);
        clinica.addMascota(kiwi);
        clinica.addMascota(luna);

        LocalDateTime hoy = LocalDateTime.of(2026, 10, 16, 10, 0);
        clinica.programar(new Consulta(toby, v1, LocalDate.of(2026, 10, 19), LocalTime.of(9, 0), "cojera"), hoy);
        clinica.programar(new Consulta(kiwi, v3, LocalDate.of(2026, 10, 19), LocalTime.of(10, 0), "revision anual"), hoy);
        clinica.programar(new Cirugia(toby, v2, LocalDate.of(2026, 10, 20), LocalTime.of(9, 0), 120,
                "extirpacion de un quiste"), hoy);
        clinica.programar(new Consulta(luna, v1, LocalDate.of(2026, 10, 21), LocalTime.of(11, 0), "vomitos"), hoy);
        clinica.programar(new Consulta(misi, v1, LocalDate.of(2026, 10, 22), LocalTime.of(12, 0), "perdida de apetito"), hoy);

        clinica.cancelar("V1", "M002", LocalDate.of(2026, 10, 22), LocalDateTime.of(2026, 10, 21, 9, 0));

        LocalDateTime viernes = LocalDateTime.of(2026, 10, 23, 9, 0);
        clinica.atender("V1", "M001", LocalDate.of(2026, 10, 19), "", viernes);
        clinica.atender("V3", "M003", LocalDate.of(2026, 10, 19), "", viernes);
        clinica.atender("V2", "M001", LocalDate.of(2026, 10, 20), "", viernes);
        clinica.noPresentado("V1", "M004", LocalDate.of(2026, 10, 21), viernes);
        return clinica;
    }
    /**
     * Escribe varios objetos seguidos en un fichero clinica.dat con un unico flujo.
     * @param directorio el directorio donde se escribe
     * @param objetos los objetos que se escriben, en orden
     * @throws IOException si hay un error de entrada/salida
     */
    private static void escribirObjetos(Path directorio, Object... objetos) throws IOException {
        try (ObjectOutputStream salida = new ObjectOutputStream(
                Files.newOutputStream(directorio.resolve(GestorFicheros.FICHERO)))) {
            for (Object objeto : objetos) {
                salida.writeObject(objeto);
            }
        }
    }

    /**
     * Comprueba que una accion lanza una excepcion de un tipo concreto.
     * @param nombre descripcion de la prueba
     * @param tipo el tipo de excepcion esperado
     * @param accion la accion que se ejecuta
     */
    private static void comprobarFalla(String nombre, Class<? extends Exception> tipo, Accion accion) {
        try {
            accion.ejecutar();
            comprobar(nombre, false);
        } catch (Exception e) {
            comprobar(nombre, tipo.isInstance(e));
        }
    }

    /**
     * Imprime el resultado de una comprobacion y la cuenta.
     * @param nombre descripcion de lo que se comprueba
     * @param condicion true si la comprobacion se cumple
     */
    private static void comprobar(String nombre, boolean condicion) {
        total++;
        if (condicion) {
            correctas++;
        }
        IO.println((condicion ? "Correcto: " : "ERROR: ") + nombre);
    }
}