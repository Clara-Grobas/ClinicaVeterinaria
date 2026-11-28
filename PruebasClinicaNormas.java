import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;

public class PruebasClinicaNormas {
    private static int total = 0;
    private static int correctas = 0;

    private static void comprobar(String prueba, boolean condicion) {
        total++;

        if (condicion) {
            correctas++;
            System.out.println("OK: " + prueba);
        } else {
            System.out.println("ERROR: " + prueba);
        }
    }

    private static void valida(String prueba, Clinica clinica, CitaVeterinaria cita, LocalDateTime ahora)
            throws ArgumentoException {

        Agenda agenda = cita.getVeterinario().getAgenda();
        int antes = agenda.getNumCitas();

        try {
            clinica.programar(cita, ahora);

            comprobar(prueba,
                    agenda.getNumCitas() == antes + 1 && agenda.getCitaDe(
                            cita.getCliente(), cita.getFecha()) == cita
                            && cita.getResultado() == null);

        } catch (ClinicaException e) {
            comprobar(prueba + ": " + e.getMessage(), false);
        }
    }
    private static void invalida(String prueba, Clinica clinica, CitaVeterinaria cita, LocalDateTime ahora)
            throws ArgumentoException{
        // 1. Guardamos el estado inicial de la clinica.
        ArrayList<Veterinario> vets = clinica.getVeterinarios();
        ArrayList<Mascota> mascotas = clinica.getMascotas();
        ArrayList<CitaVeterinaria> historial = clinica.getHistorial();

        // 2. Obtenemos las agendas de todos los veterinarios.
        ArrayList<Agenda> agendas = new ArrayList<>();

        for (Veterinario v : vets) {
            agendas.add(v.getAgenda());
        }

        // Incluimos la agenda del veterinario de la cita por si no pertenece a la clinica.
        if (cita != null && !agendas.contains(cita.getVeterinario().getAgenda())) {
            agendas.add(cita.getVeterinario().getAgenda());
        }

        // 3. Guardamos las citas de cada agenda.
        ArrayList<ArrayList<Cita>> anteriores = new ArrayList<>();

        for (Agenda a : agendas) {

            ArrayList<Cita> lista = new ArrayList<>();

            for (int i = 0; i < a.getNumCitas(); i++) {
                lista.add(a.getCitaEn(i));
            }
            anteriores.add(lista);
        }

        // 4. Guardamos el resultado y las notas de la cita.
        Resultado resultado = cita == null ? null : cita.getResultado();
        String notas = cita == null ? null : cita.getNotas();

        // 5. Intentamos programar la cita invalida.
        try {
            clinica.programar(cita, ahora);
            comprobar(prueba, false);

        } catch (ClinicaException e) {
            comprobar(prueba,
                    e.getMessage() != null
                            && !e.getMessage().isBlank());
        }

        // 6. Comprobamos que las listas no han cambiado.
        boolean igual =
                vets.equals(clinica.getVeterinarios())
                        && mascotas.equals(clinica.getMascotas())
                        && historial.equals(clinica.getHistorial());

        // 7. Comprobamos que las agendas no han cambiado.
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

        // 8. Comprobamos que la cita no ha sido modificada.
        if (cita != null) {
            igual = igual
                    && cita.getResultado() == resultado
                    && java.util.Objects.equals(cita.getNotas(), notas);
        }

        // 9. Mostramos el resultado de la comprobacion.
        comprobar(prueba + " - estado intacto", igual);
    }
}
