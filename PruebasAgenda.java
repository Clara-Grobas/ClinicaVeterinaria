import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

final class Main {

    void main() {
        try {
            Agenda agenda = new Agenda(LocalTime.of(9, 0), LocalTime.of(20, 0));

            LocalDate fecha1 = LocalDate.of(2026, 11, 16);
            LocalDate fecha2 = LocalDate.of(2026, 11, 17);

            Cita cita1 = new CitaPrueba("Ana", fecha1, LocalTime.of(10, 0), 30);
            Cita cita2 = new CitaPrueba("Pedro", fecha1, LocalTime.of(11, 0), 45);
            Cita cita3 = new CitaPrueba("Luis", fecha2, LocalTime.of(12, 0), 30);

            agenda.reservar(cita1);
            agenda.reservar(cita2);
            agenda.reservar(cita3);

            IO.println("PRUEBA 1: RESERVAR CITAS");
            IO.println("Numero de citas: " + agenda.getNumCitas());
            IO.println(agenda);

            IO.println("\nPRUEBA 2: RETRASAR UNA CITA");
            agenda.retrasar("Ana", fecha1, 30);
            IO.println("Cita original: " + cita1);
            IO.println("Cita retrasada: " + agenda.getCitaDe("Ana", fecha1));

            IO.println("\nPRUEBA 3: EVITAR SOLAPAMIENTOS");
            Cita cita4 = new CitaPrueba("Maria", fecha1, LocalTime.of(10, 45), 30);

            try {
                agenda.reservar(cita4);
                IO.println("ERROR: Se ha permitido el solapamiento");
            } catch (ArgumentoException e) {
                IO.println("Correcto: " + e.getMessage());
            }

            IO.println("\nPRUEBA 4: CONSULTAR ENTRE FECHAS");

            List<Cita> citas = agenda.getCitasEntre(fecha1, fecha2);

            IO.println(citas);

            boolean incluyeLimites = false;
            boolean ordenadas = true;

            boolean apareceFecha1 = false;
            boolean apareceFecha2 = false;

            for (int i = 0; i < citas.size(); i++) {

                if (citas.get(i).getFecha().equals(fecha1)) {
                    apareceFecha1 = true;
                }

                if (citas.get(i).getFecha().equals(fecha2)) {
                    apareceFecha2 = true;
                }

                if (i > 0) {
                    Cita anterior = citas.get(i - 1);
                    Cita actual = citas.get(i);

                    if (anterior.getFecha().isAfter(actual.getFecha())) {
                        ordenadas = false;
                    }

                    if (anterior.getFecha().equals(actual.getFecha())
                            && anterior.getInicio().isAfter(actual.getInicio())) {
                        ordenadas = false;
                    }
                }
            }

            incluyeLimites = apareceFecha1 && apareceFecha2;

            if (incluyeLimites) {
                IO.println("Correcto: incluye las dos fechas limite");
            } else {
                IO.println("ERROR: no incluye las dos fechas limite");
            }

            if (ordenadas) {
                IO.println("Correcto: las citas estan ordenadas");
            } else {
                IO.println("ERROR: las citas no estan ordenadas");
            }

            IO.println("\nPRUEBA 5: DURACION 0");

            try {
                Cita cita5 = new CitaPrueba("Carlos", fecha1,
                        LocalTime.of(15, 0), 0);

                IO.println("ERROR: se ha permitido una duracion de 0");

            } catch (ArgumentoException e) {
                IO.println("Correcto: " + e.getMessage());
            }

        } catch (ArgumentoException e) {
            IO.println("Error: " + e.getMessage());
        }
    }

    private static class CitaPrueba extends Cita {

        CitaPrueba(String cliente, LocalDate fecha,
                   LocalTime inicio, int duracion) throws ArgumentoException {

            super(cliente, fecha, inicio, duracion);
        }

        @Override
        public Cita conInicio(LocalTime nuevoInicio) throws ArgumentoException {

            return new CitaPrueba(getCliente(), getFecha(),
                    nuevoInicio, getDuracion());
        }
    }
}