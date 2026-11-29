
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Clase principal para comprobar el funcionamiento de la agenda.
 *
 * Se realizan pruebas de reserva de citas, retrasos,
 * solapamientos, consultas entre fechas y validación
 * de la duración de las citas.
 */
final class PruebasAgenda {

    /**
     * Método principal que ejecuta las pruebas de la agenda.
     *
     * @throws ArgumentoException cuando alguno de los datos
     *                             de una operación no es válido.
     *                             La excepción se captura en el método.
     */
    void main() {
        try {
            // Crear una agenda con horario de 9:00 a 20:00.
            Agenda agenda = new Agenda(LocalTime.of(9, 0), LocalTime.of(20, 0));

            // Definir las fechas utilizadas en las pruebas.
            LocalDate fecha1 = LocalDate.of(2026, 11, 16);
            LocalDate fecha2 = LocalDate.of(2026, 11, 17);

            // Crear tres citas de prueba.
            Cita cita1 = new CitaPrueba("Ana", fecha1, LocalTime.of(10, 0), 30);
            Cita cita2 = new CitaPrueba("Pedro", fecha1, LocalTime.of(11, 0), 45);
            Cita cita3 = new CitaPrueba("Luis", fecha2, LocalTime.of(12, 0), 30);

            // Reservar las citas en la agenda.
            agenda.reservar(cita1);
            agenda.reservar(cita2);
            agenda.reservar(cita3);

            // PRUEBA 1: Comprobar la reserva de citas.
            IO.println("PRUEBA 1: RESERVAR CITAS");
            IO.println("Numero de citas: " + agenda.getNumCitas());
            IO.println(agenda);

            // PRUEBA 2: Retrasar una cita 30 minutos.
            IO.println("\nPRUEBA 2: RETRASAR UNA CITA");
            agenda.retrasar("Ana", fecha1, 30);
            IO.println("Cita original: " + cita1);
            IO.println("Cita retrasada: " + agenda.getCitaDe("Ana", fecha1));

            // PRUEBA 3: Comprobar que no se permiten solapamientos.
            IO.println("\nPRUEBA 3: EVITAR SOLAPAMIENTOS");
            Cita cita4 = new CitaPrueba("Maria", fecha1, LocalTime.of(10, 45), 30);

            try {
                // Intentar reservar una cita que coincide con otra.
                agenda.reservar(cita4);
                IO.println("ERROR: Se ha permitido el solapamiento");
            } catch (ArgumentoException e) {
                // La excepción indica que se ha rechazado la reserva.
                IO.println("Correcto: " + e.getMessage());
            }

            // PRUEBA 4: Consultar las citas entre dos fechas.
            IO.println("\nPRUEBA 4: CONSULTAR ENTRE FECHAS");

            List<Cita> citas = agenda.getCitasEntre(fecha1, fecha2);

            IO.println(citas);

            // Variables para comprobar los límites y el orden.
            boolean incluyeLimites = false;
            boolean ordenadas = true;

            boolean apareceFecha1 = false;
            boolean apareceFecha2 = false;

            // Recorrer las citas obtenidas.
            for (int i = 0; i < citas.size(); i++) {

                // Comprobar si aparece la fecha inicial.
                if (citas.get(i).getFecha().equals(fecha1)) {
                    apareceFecha1 = true;
                }

                // Comprobar si aparece la fecha final.
                if (citas.get(i).getFecha().equals(fecha2)) {
                    apareceFecha2 = true;
                }

                if (i > 0) {
                    // Comparar cada cita con la anterior.
                    Cita anterior = citas.get(i - 1);
                    Cita actual = citas.get(i);

                    // Comprobar el orden cronológico de las fechas.
                    if (anterior.getFecha().isAfter(actual.getFecha())) {
                        ordenadas = false;
                    }

                    // Si tienen la misma fecha, comparar las horas.
                    if (anterior.getFecha().equals(actual.getFecha())
                            && anterior.getInicio().isAfter(actual.getInicio())) {
                        ordenadas = false;
                    }
                }
            }

            // Comprobar que aparecen ambas fechas límite.
            incluyeLimites = apareceFecha1 && apareceFecha2;

            if (incluyeLimites) {
                IO.println("Correcto: incluye las dos fechas limite");
            } else {
                IO.println("ERROR: no incluye las dos fechas limite");
            }

            // Mostrar el resultado de la comprobación del orden.
            if (ordenadas) {
                IO.println("Correcto: las citas estan ordenadas");
            } else {
                IO.println("ERROR: las citas no estan ordenadas");
            }

            // PRUEBA 5: Comprobar que la duración no puede ser cero.
            IO.println("\nPRUEBA 5: DURACION 0");

            try {
                Cita cita5 = new CitaPrueba("Carlos", fecha1,
                        LocalTime.of(15, 0), 0);

                IO.println("ERROR: se ha permitido una duracion de 0");

            } catch (ArgumentoException e) {
                // La excepción indica que la duración no es válida.
                IO.println("Correcto: " + e.getMessage());
            }

        } catch (ArgumentoException e) {
            // Capturar los errores de las operaciones principales.
            IO.println("Error: " + e.getMessage());
        }
    }

    /**
     * Clase auxiliar que hereda de Cita para realizar las pruebas.
     *
     * Permite crear citas concretas e implementar el método
     * abstracto conInicio().
     */
    private static class CitaPrueba extends Cita {

        /**
         * Construye una cita de prueba con los datos indicados.
         *
         * @param cliente nombre del cliente.
         * @param fecha fecha de la cita.
         * @param inicio hora de inicio de la cita.
         * @param duracion duración de la cita en minutos.
         * @throws ArgumentoException si algún argumento no es válido.
         */
        CitaPrueba(String cliente, LocalDate fecha,
                   LocalTime inicio, int duracion) throws ArgumentoException {

            super(cliente, fecha, inicio, duracion);
        }

        /**
         * Crea una nueva cita con una hora de inicio diferente,
         * manteniendo el cliente, la fecha y la duración.
         *
         * @param nuevoInicio nueva hora de inicio de la cita.
         * @return una nueva cita con la hora modificada.
         * @throws ArgumentoException si la nueva hora no es válida.
         */
        @Override
        public Cita conInicio(LocalTime nuevoInicio) throws ArgumentoException {

            return new CitaPrueba(getCliente(), getFecha(),
                    nuevoInicio, getDuracion());
        }
    }
}
