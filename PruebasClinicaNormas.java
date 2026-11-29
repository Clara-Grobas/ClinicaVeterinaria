import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;

/**
 * Comprueba la gestion de la clinica y las normas de programacion de citas
 * Incluye pruebas de altas, busquedas, copias de listas, historial, reservas validas,
 * limites horarios y rechazo de citas invalidas
 * Utiliza fechas fijas para que las pruebas sean reproducibles
 */
public class PruebasClinicaNormas {
    private static int total = 0;
    private static int correctas = 0;

    /**
     * Registra una comprobacion y muestra su resultado por consola
     * Incrementa el contador total y, si se cumple la condicion, el contador de comprobaciones correctas
     *
     * @param prueba nombre de la comprobacion
     * @param condicion true si la comprobacion es correcta
     */
    private static void comprobar(String prueba, boolean condicion) {
        total++;
        if (condicion) {
            correctas++;
            System.out.println("OK: " + prueba);
        } else {
            System.out.println("ERROR: " + prueba);
        }
    }

    /**
     * Comprueba que una cita valida se reserva correctamente
     * Verifica que la agenda contiene una cita mas, que la cita almacenada es el mismo objeto y
     * que su resultado sigue siendo nulo
     *
     * @param prueba nombre de la prueba
     * @param clinica clinica en la que se programa la cita
     * @param cita cita valida que se quiere programar
     * @param ahora fecha y hora actuales de la prueba
     * @throws ArgumentoException si falla la consulta de la agenda
     */
    private static void valida(String prueba, Clinica clinica, CitaVeterinaria cita, LocalDateTime ahora)
            throws ArgumentoException {

        Agenda agenda = cita.getVeterinario().getAgenda();
        int antes = agenda.getNumCitas();

        try {
            clinica.programar(cita, ahora);
            comprobar(prueba, agenda.getNumCitas() == antes + 1 && agenda.getCitaDe(cita.getCliente(),
                    cita.getFecha()) == cita && cita.getResultado() == null);

        } catch (ClinicaException e) {
            comprobar(prueba + ": " + e.getMessage(), false);
        }
    }

    /**
     * Comprueba que una programacion invalida lanza
     * ClinicaException con un mensaje no vacio y conserva el estado comprobado
     * Guarda copias superficiales de las listas y las referencias a las citas de cada agenda, asi como
     * el resultado y las notas de la cita rechazada
     * Realiza dos comprobaciones independientes
     *
     * @param prueba nombre de la prueba
     * @param clinica clinica en la que se intenta programar
     * @param cita cita invalida, que puede ser nula
     * @param ahora fecha y hora actuales, que pueden ser nulas
     * @throws ArgumentoException si falla la consulta de las agendas
     */
    private static void invalida(String prueba, Clinica clinica, CitaVeterinaria cita, LocalDateTime ahora)
            throws ArgumentoException{
        /** 1. Guarda el estado inicial de la clinica */
        ArrayList<Veterinario> vets = clinica.getVeterinarios();
        ArrayList<Mascota> mascotas = clinica.getMascotas();
        ArrayList<CitaVeterinaria> historial = clinica.getHistorial();

        /** 2. Obtiene las agendas de todos los veterinarios */
        ArrayList<Agenda> agendas = new ArrayList<>();

        for (Veterinario v : vets) {
            agendas.add(v.getAgenda());
        }

        /** Incluye la agenda del veterinario de la cita por si no pertenece a la clinica */
        if (cita != null && !agendas.contains(cita.getVeterinario().getAgenda())) {
            agendas.add(cita.getVeterinario().getAgenda());
        }

        /** 3. Guarda las citas de cada agenda en su orden original */
        ArrayList<ArrayList<Cita>> anteriores = new ArrayList<>();

        for (Agenda a : agendas) {
            ArrayList<Cita> lista = new ArrayList<>();

            for (int i = 0; i < a.getNumCitas(); i++) {
                lista.add(a.getCitaEn(i));
            }
            anteriores.add(lista);
        }

        /** 4. Guarda el resultado y las notas de la cita */
        Resultado resultado = cita == null ? null : cita.getResultado();
        String notas = cita == null ? null : cita.getNotas();

        /** 5. Intenta programar la cita invalida */
        try {
            clinica.programar(cita, ahora);
            comprobar(prueba, false);

        } catch (ClinicaException e) {
            comprobar(prueba, e.getMessage() != null && !e.getMessage().isBlank());
        }

        /** 6. Comprueba las listas originales con las actuales, para ver que no han cambiado */
        boolean igual = vets.equals(clinica.getVeterinarios()) && mascotas.equals(clinica.getMascotas()) && historial.equals(clinica.getHistorial());

        /** 7. Comprueba el numero, identidad y orden de las citas de cada agenda, para ver que no han cambiado */
        for (int j = 0; j < agendas.size(); j++) {
            Agenda a = agendas.get(j);
            ArrayList<Cita> lista = anteriores.get(j);

            if (a.getNumCitas() != lista.size()) {
                igual = false;
            } else {
                for (int i = 0; i < lista.size(); i++) {
                    if (a.getCitaEn(i) != lista.get(i)) {
                        igual = false;
                    }
                }
            }
        }

        // 8. Comprueba que la cita no ha sido modificada
        if (cita != null) {
            igual = igual && cita.getResultado() == resultado && java.util.Objects.equals(cita.getNotas(), notas);
        }

        // 9. Muestra el resultado de la comprobacion
        comprobar(prueba + " - estado intacto", igual);
    }


    /**
     * Ejecuta las pruebas de gestion y programacion de la clinica
     * Prepara los datos del escenario del enunciado, comprueba los casos validos e invalidos y muestra
     * el numero de comprobaciones superadas
     * Finaliza con codigo de error si alguna comprobacion falla
     *
     * @param args argumentos de la linea de comandos (no se utilizan)
     * @throws ArgumentoException si se produce un error de argumentos inesperado
     * @throws ClinicaException si se produce un error de clinica inesperado
     */
    public static void main(String[] args) throws ArgumentoException, ClinicaException {

        LocalDateTime ahora = LocalDateTime.of(2026, 10, 16, 10, 0);
        LocalDate lunes = LocalDate.of(2026, 10, 19);

        LocalDate martes = lunes.plusDays(1);
        LocalDate miercoles = lunes.plusDays(2);
        LocalDate jueves = lunes.plusDays(3);
        LocalDate viernes = lunes.plusDays(4);
        LocalDate sabado = lunes.plusDays(5);
        LocalDate domingo = lunes.minusDays(1);

        Clinica clinica = new Clinica("Clinica Veterinaria");

        Veterinario v1 = new Veterinario("V1", "Laura Martín", Especialidad.GENERAL);
        Veterinario v2 = new Veterinario("V2", "Pablo Ortega", Especialidad.CIRUGIA);
        Veterinario v3 = new Veterinario("V3", "Elena Sanz", Especialidad.EXOTICOS);

        Mascota toby = new Mascota("M001", "Toby", "Ana García", Especie.PERRO, LocalDate.of(2020, 3, 15), 28000);
        Mascota misi = new Mascota("M002", "Misi", "Bruno López", Especie.GATO, LocalDate.of(2022, 6, 1), 4000);
        Mascota kiwi = new Mascota("M003", "Kiwi", "Carla Ruiz", Especie.EXOTICO, LocalDate.of(2024, 1, 10), 1800);
        Mascota luna = new Mascota("M004", "Luna", "Diego Martín", Especie.PERRO, LocalDate.of(2025, 2, 20), 8000);

        clinica.addVeterinario(v1);
        clinica.addVeterinario(v2);
        clinica.addVeterinario(v3);

        clinica.addMascota(toby);
        clinica.addMascota(misi);
        clinica.addMascota(kiwi);
        clinica.addMascota(luna);

        comprobar("Altas de veterinarios", clinica.getVeterinarios().size() == 3);
        comprobar("Altas de mascotas", clinica.getMascotas().size() == 4);
        comprobar("Busqueda veterinario sin mayusculas", clinica.buscarVeterinario("v1") == v1);
        comprobar("Busqueda mascota sin mayusculas", clinica.buscarMascota("m001") == toby);
        comprobar("Veterinario inexistente", clinica.buscarVeterinario("V99") == null);
        comprobar("Mascota inexistente", clinica.buscarMascota("M999") == null);

        try {
            clinica.addVeterinario(new Veterinario("v1", "Otro", Especialidad.GENERAL));
            comprobar("Veterinario duplicado", false);
        } catch (ClinicaException e) {
            comprobar("Veterinario duplicado", clinica.getVeterinarios().size() == 3);
        }
        try {
            clinica.addMascota(new Mascota("m001", "Otro", "Ana", Especie.PERRO, LocalDate.of(2020, 1, 1), 1000));
            comprobar("Mascota duplicada", false);
        } catch (ClinicaException e) {
            comprobar("Mascota duplicada", clinica.getMascotas().size() == 4);
        }

        clinica.getVeterinarios().clear();
        clinica.getMascotas().clear();

        comprobar("Copia de veterinarios", clinica.getVeterinarios().size() == 3);
        comprobar("Copia de mascotas", clinica.getMascotas().size() == 4);

        CitaVeterinaria antigua = new Consulta(toby, v1, LocalDate.of(2026, 10, 15), LocalTime.of(10, 0), "Revision");
        antigua.terminar(Resultado.ATENDIDA, "Bien");
        clinica.addHistorial(antigua);

        comprobar("Alta directa en historial", clinica.getHistorial().size() == 1 && clinica.getHistorial().get(0) == antigua);
        clinica.getHistorial().clear();
        comprobar("Copia del historial", clinica.getHistorial().size() == 1);

        valida("Consulta perro a las 9", clinica, new Consulta(toby, v1, lunes, LocalTime.of(9, 0), "Cojera"), ahora);
        valida("Consulta exotico", clinica, new Consulta(kiwi, v3, lunes, LocalTime.of(10, 0), "Revision anual"), ahora);
        valida("Cirugia valida", clinica, new Cirugia(toby, v2, martes, LocalTime.of(9, 0), 120, "Extraccion de una uña"), ahora);
        valida("Consulta Luna", clinica, new Consulta(luna, v1, miercoles, LocalTime.of(11, 0), "Vomitos"), ahora);
        valida("Consulta gato", clinica, new Consulta(misi, v1, jueves, LocalTime.of(12, 0), "Perdida de apetito"), ahora);
        comprobar("Cinco citas pendientes", v1.getAgenda().getNumCitas() + v2.getAgenda().getNumCitas() + v3.getAgenda().getNumCitas() == 5);

        invalida("Domingo", clinica, new Consulta(misi, v1, domingo, LocalTime.of(10, 0), "Revision"), ahora);
        valida("Sabado", clinica, new Consulta(misi, v1, sabado, LocalTime.of(10, 0), "Revision"), ahora);

        invalida("Antes de apertura", clinica, new Consulta(misi, v1, lunes, LocalTime.of(8, 59), "Revision"), ahora);
        valida("Fin exactamente a las 20", clinica, new Consulta(misi, v1, lunes, LocalTime.of(19, 30), "Revision"), ahora);
        invalida("Fin despues de las 20", clinica, new Consulta(luna, v1, lunes, LocalTime.of(19, 31), "Revision"), ahora);

        invalida("Dia pasado", clinica, new Consulta(misi, v1, ahora.toLocalDate().minusDays(1), LocalTime.of(10, 0), "Revision"), ahora);
        invalida("Hora pasada", clinica, new Consulta(misi, v1, ahora.toLocalDate(), LocalTime.of(9, 59), "Revision"), ahora);
        valida("Hora actual exacta", clinica, new Consulta(misi, v1, ahora.toLocalDate(), LocalTime.of(10, 0), "Revision"), ahora);
        invalida("General no atiende exoticos", clinica, new Consulta(kiwi, v1, martes, LocalTime.of(10, 0), "Revision"), ahora);

        invalida("General no realiza cirugia", clinica, new Cirugia(luna, v1, martes, LocalTime.of(9, 0), 60, "Operacion"), ahora);
        valida("Cirujano atiende general", clinica, new Consulta(misi, v2, lunes, LocalTime.of(10, 0), "Revision"), ahora);
        valida("Exoticos atiende general", clinica, new Consulta(luna, v3, martes, LocalTime.of(10, 0), "Revision"), ahora);

        invalida("Cirugia mismo dia", clinica, new Cirugia(luna, v2, ahora.toLocalDate(), LocalTime.of(11, 0), 60, "Operacion"), ahora);
        valida("Cirugia dia siguiente", clinica, new Cirugia(luna, v2, ahora.toLocalDate().plusDays(1), LocalTime.of(9, 0), 60, "Operacion"), ahora);

        valida("Fin cirugia exactamente 14", clinica, new Cirugia(luna, v2, miercoles, LocalTime.of(12, 0), 120, "Operacion"), ahora);
        invalida("Fin cirugia despues de 14", clinica, new Cirugia(misi, v2, jueves, LocalTime.of(12, 1), 120, "Operacion"), ahora);

        valida("Cirugia minima 30", clinica, new Cirugia(misi, v2, jueves, LocalTime.of(9, 0), 30, "Operacion"), ahora);
        invalida("Cirugia inferior a 30", clinica, new Cirugia(luna, v2, jueves, LocalTime.of(10, 0), 20, "Operacion"), ahora);

        valida("Cirugia maxima 240", clinica, new Cirugia(toby, v2, viernes, LocalTime.of(9, 0), 240, "Operacion"), ahora);
        invalida("Cirugia superior a 240", clinica, new Cirugia(luna, v2, sabado, LocalTime.of(9, 0), 270, "Operacion"), ahora);
        invalida("Cirugia no multiplo de 30", clinica, new Cirugia(luna, v2, jueves, LocalTime.of(10, 0), 45, "Operacion"), ahora);

        invalida("Solapamiento", clinica, new Consulta(luna, v1, lunes, LocalTime.of(9, 15), "Revision"), ahora);
        valida("Citas consecutivas sin solapamiento", clinica, new Consulta(luna, v1, lunes, LocalTime.of(9, 30), "Revision"), ahora);
        invalida("Misma mascota y dia en una agenda", clinica, new Consulta(toby, v1, lunes, LocalTime.of(11, 0), "Revision"),ahora);

        Veterinario ajeno = new Veterinario("V99", "Otro", Especialidad.GENERAL);
        invalida("Veterinario ajeno", clinica, new Consulta(toby, ajeno, martes, LocalTime.of(10, 0), "Revision"), ahora);

        Mascota ajena = new Mascota("M99", "Otra", "Ana", Especie.PERRO, LocalDate.of(2020, 1, 1), 1000);
        invalida("Mascota ajena", clinica, new Consulta(ajena, v1, martes, LocalTime.of(10, 0), "Revision"), ahora);
    }
}
