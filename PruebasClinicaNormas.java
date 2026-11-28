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


}
