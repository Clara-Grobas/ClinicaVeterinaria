import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Pruebas de normas, polimorfismo y resultados de las citas. */
public class PruebaCitaVeterinaria {
    private static int correctas = 0;
    private static int total = 0;

    private static void comprobar(String nombre, boolean ok) {
        total++;
        if (ok) correctas++;
        System.out.println((ok ? "Correcto: " : "ERROR: ") + nombre);
    }

    private static void valida(String nombre, CitaVeterinaria cita, LocalDateTime ahora) {
        try {
            cita.comprobarNormas(ahora);
            comprobar(nombre, true);
        } catch (ClinicaException e) {
            comprobar(nombre + " (" + e.getMessage() + ")", false);
        }
    }

    private static void invalida(String nombre, CitaVeterinaria cita, LocalDateTime ahora) {
        try {
            cita.comprobarNormas(ahora);
            comprobar(nombre, false);
        } catch (ClinicaException e) {
            comprobar(nombre, true);
        }
    }

    public static void main(String[] args) throws ArgumentoException, ClinicaException {
        LocalDate lunes = LocalDate.of(2026, 11, 23);
        LocalDateTime ahora = LocalDateTime.of(2026, 11, 19, 8, 0);
        Mascota perro = new Mascota("M01", "Toby", "Ana", Especie.PERRO,
                LocalDate.of(2020, 5, 10), 28000);
        Mascota gato = new Mascota("M02", "Misi", "Luis", Especie.GATO,
                LocalDate.of(2020, 5, 10), 4000);
        Mascota exotico = new Mascota("M03", "Kiwi", "Luis", Especie.EXOTICO,
                LocalDate.of(2022, 3, 15), 1800);
        Veterinario general = new Veterinario("V01", "Carlos", Especialidad.GENERAL);
        Veterinario cirujano = new Veterinario("V02", "Laura", Especialidad.CIRUGIA);
        Veterinario especialista = new Veterinario("V03", "Elena", Especialidad.EXOTICOS);

        CitaVeterinaria consulta = new Consulta(perro, general, lunes, LocalTime.of(10, 0), "Revision");
        CitaVeterinaria consultaGato = new Consulta(gato, general, lunes, LocalTime.of(10, 0), "Revision");
        CitaVeterinaria consultaExotico = new Consulta(exotico, especialista, lunes, LocalTime.of(10, 0), "Revision");
        CitaVeterinaria cirugia = new Cirugia(perro, cirujano, lunes, LocalTime.of(12, 0), 120, "Operacion");

        comprobar("Cliente es el ID de la mascota", consulta.getCliente().equals("M01"));
        comprobar("Polimorfismo precio consulta", consulta.precio() == 3500);
        comprobar("Polimorfismo tipo consulta", consulta.getTipo().equals("Consulta"));
        comprobar("Polimorfismo duracion perro", consulta.getDuracion() == 30);
        comprobar("Polimorfismo especialidad perro", consulta.especialidadRequerida() == Especialidad.GENERAL);
        comprobar("Polimorfismo duracion gato", consultaGato.getDuracion() == 30);
        comprobar("Polimorfismo especialidad gato", consultaGato.especialidadRequerida() == Especialidad.GENERAL);
        comprobar("Polimorfismo duracion exotico", consultaExotico.getDuracion() == 45);
        comprobar("Polimorfismo especialidad exotico", consultaExotico.especialidadRequerida() == Especialidad.EXOTICOS);
        comprobar("Polimorfismo precio cirugia", cirugia.precio() == 22200);
        comprobar("Polimorfismo tipo cirugia", cirugia.getTipo().equals("Cirugia"));
        comprobar("Polimorfismo duracion cirugia", cirugia.getDuracion() == 120);
        comprobar("Polimorfismo especialidad cirugia", cirugia.especialidadRequerida() == Especialidad.CIRUGIA);
        comprobar("Retrasar consulta conserva tipo", consulta.conInicio(LocalTime.of(11, 0)) instanceof Consulta);
        comprobar("Retrasar cirugia conserva tipo", cirugia.conInicio(LocalTime.of(11, 0)) instanceof Cirugia);

        valida("Consulta valida", consulta, ahora);
        invalida("Domingo", new Consulta(perro, general, LocalDate.of(2026, 11, 22), LocalTime.of(10, 0), "Revision"), ahora);
        invalida("Antes de abrir", new Consulta(perro, general, lunes, LocalTime.of(8, 59), "Revision"), ahora);
        valida("Fin exactamente 20:00", new Consulta(perro, general, lunes, LocalTime.of(19, 30), "Revision"), ahora);
        invalida("Fin despues de 20:00", new Consulta(perro, general, lunes, LocalTime.of(19, 31), "Revision"), ahora);
        invalida("Fecha pasada", new Consulta(perro, general, LocalDate.of(2026, 11, 18), LocalTime.of(10, 0), "Revision"), ahora);
        invalida("Hora pasada hoy", new Consulta(perro, general, LocalDate.of(2026, 11, 19), LocalTime.of(9, 0), "Revision"),
                LocalDateTime.of(2026, 11, 19, 10, 0));
        invalida("Especialidad incorrecta", new Consulta(exotico, general, lunes, LocalTime.of(10, 0), "Revision"), ahora);
        valida("Cirugia termina exactamente 14:00", cirugia, ahora);
        invalida("Cirugia termina despues de 14:00", new Cirugia(perro, cirujano, lunes, LocalTime.of(12, 30), 120, "Operacion"), ahora);
        invalida("Cirugia mismo dia", new Cirugia(perro, cirujano, LocalDate.of(2026, 11, 19), LocalTime.of(12, 0), 60, "Operacion"), ahora);
        invalida("Cirugia duracion 45", new Cirugia(perro, cirujano, lunes, LocalTime.of(10, 0), 45, "Operacion"), ahora);
        invalida("Cirugia duracion 20", new Cirugia(perro, cirujano, lunes, LocalTime.of(10, 0), 20, "Operacion"), ahora);
        invalida("Cirugia duracion 250", new Cirugia(perro, cirujano, lunes, LocalTime.of(9, 0), 250, "Operacion"), ahora);

        comprobar("Pendiente no genera ingresos", consulta.ingreso() == 0);
        consulta.terminar(Resultado.ATENDIDA, "Bien");
        comprobar("Atendida genera ingresos", consulta.ingreso() == 3500);
        comprobar("Notas guardadas", consulta.getNotas().equals("Bien"));
        try {
            consulta.terminar(Resultado.CANCELADA, "");
            comprobar("No se puede terminar dos veces", false);
        } catch (ArgumentoException e) {
            comprobar("No se puede terminar dos veces", true);
        }
        CitaVeterinaria noPresentado = new Consulta(perro, general, lunes, LocalTime.of(11, 0), "Revision");
        noPresentado.terminar(Resultado.NO_PRESENTADO, "");
        comprobar("No presentado sin ingresos", noPresentado.ingreso() == 0);
        CitaVeterinaria cancelada = new Consulta(perro, general, lunes, LocalTime.of(12, 0), "Revision");
        cancelada.terminar(Resultado.CANCELADA, null);
        comprobar("Cancelada sin ingresos", cancelada.ingreso() == 0);
        comprobar("Notas nulas se guardan vacias", cancelada.getNotas().equals(""));
        // Comprobar el resultado y el texto de la cita.
        comprobar("Resultado cancelada guardado", cancelada.getResultado() == Resultado.CANCELADA);
        comprobar("Campos comunes contienen mascota", consulta.toString().contains("Toby"));
        comprobar("Campos comunes contienen veterinario", consulta.toString().contains("Carlos"));
        valida("Cirugia duracion minima 30", new Cirugia(perro, cirujano, lunes, LocalTime.of(9, 0), 30, "Operacion"), ahora);
        valida("Cirugia duracion maxima 240", new Cirugia(perro, cirujano, lunes, LocalTime.of(9, 0), 240, "Operacion"), ahora);
        valida("Cirugia se programa el dia anterior", new Cirugia(perro, cirujano, lunes, LocalTime.of(9, 0), 30, "Operacion"), LocalDateTime.of(2026, 11, 22, 23, 59));
        valida("Consulta empieza exactamente a las 9", new Consulta(perro, general, lunes, LocalTime.of(9, 0), "Revision"), ahora);
        comprobar("Cirugia conserva el cliente al retrasar", cirugia.conInicio(LocalTime.of(11, 0)).getCliente().equals("M01"));
        try {
            cancelada.terminar(null, "");
            comprobar("No permite terminar dos veces ni resultado nulo", false);
        } catch (ArgumentoException e) {
            comprobar("No permite terminar dos veces ni resultado nulo", true);
        }
        System.out.println("Pruebas superadas: " + correctas + "/" + total);
    }
}
