import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;

/**
 * TAD Agenda
 * Representa una agenda de citas de una clinica veterinaria
 * Invariante:
 *  - Todas las citas son validas
 *  - Las citas estan ordenadas cronologicamente (por fecha y, dentro de la fecha, por hora)
 *  - No existen citas solapadas
 *  - Cada cliente tiene como maximo una cita por dia (sin distinguir mayusculas y minusculas)
 */
public class Agenda implements Serializable {
    private final LocalTime apertura;
    private final LocalTime cierre;
    private final ArrayList<Cita> citas;

    /**
     * Crea una agenda vacia
     */
    public Agenda(LocalTime apertura, LocalTime cierre) throws ArgumentoException {
        if (apertura == null || cierre == null || !apertura.isBefore(cierre)) {
            throw new ArgumentoException("Horario no valido");
        }
        this.apertura = apertura;
        this.cierre = cierre;
        citas = new ArrayList<>();
    }

    public LocalTime getApertura() {
        return apertura;
    }

    public LocalTime getCierre() {
        return cierre;
    }

    public int getJornada() {
        return (int) ChronoUnit.MINUTES.between(apertura, cierre);
    }

    /** Reserva una cita ya creada, respetando el horario, el orden y el invariante. */
    public void reservar(Cita c) throws ArgumentoException {
        if (c == null) {
            throw new ArgumentoException("Cita no valida");
        }
        LocalDate fecha = c.getFecha();
        LocalTime inicio = c.getInicio();

        if (tieneCita(c.getCliente(), fecha)) {
            throw new ArgumentoException("El cliente ya tiene una cita ese dia");
        }
        if (!estaLibre(fecha, inicio, c.getDuracion())) {
            throw new ArgumentoException("El intervalo no esta libre");
        }
        citas.add(posicionDeInsercion(fecha, inicio), c);
    }

    /**
     * Cancela la cita de un cliente en una fecha
     * @param cliente el cliente que ha pedido la cita
     * @param fecha la fecha de la cita
     * @throws ArgumentoException si los datos son invalidos o la cita no existe
     */
    public void cancelar(String cliente, LocalDate fecha) throws ArgumentoException {
        if (cliente == null || cliente.isBlank() || fecha == null) {
            throw new ArgumentoException("Datos no validos");
        }
        Cita cita = getCitaDe(cliente, fecha);
        if (cita == null) {
            throw new ArgumentoException("La cita no existe");
        }
        citas.remove(citas.indexOf(cita));
    }

    /**
     * Retrasa una cita unos minutos el mismo dia
     * @param cliente el cliente que ha pedido la cita
     * @param fecha la fecha de la cita
     * @param minutos los minutos que se retrasa la cita
     * @throws ArgumentoException si los datos son invalidos, la cita no existe o el retraso no es posible
     */
    public void retrasar(String cliente, LocalDate fecha, int minutos) throws ArgumentoException {
        if (cliente == null || cliente.isBlank() || fecha == null || minutos <= 0) {
            throw new ArgumentoException("Datos no validos");
        }

        Cita original = getCitaDe(cliente, fecha);
        if (original == null) {
            throw new ArgumentoException("La cita no existe");
        }

        // El fin original ya es <= CIERRE, asi que se comparan minutos (LocalTime es circular)
        if (minutos > ChronoUnit.MINUTES.between(original.getFin(), cierre)) {
            throw new ArgumentoException("La cita terminaria despues del cierre");
        }

        LocalTime nuevoInicio = original.getInicio().plusMinutes(minutos);
        LocalTime nuevoFin = nuevoInicio.plusMinutes(original.getDuracion());

        for (Cita cita : citas) {
            if (cita != original && cita.getFecha().equals(fecha)
                    && nuevoInicio.isBefore(cita.getFin()) && nuevoFin.isAfter(cita.getInicio())) {
                throw new ArgumentoException("El retraso provoca un solapamiento");
            }
        }

        Cita nueva = original.conInicio(nuevoInicio);
        citas.remove(citas.indexOf(original));
        citas.add(posicionDeInsercion(fecha, nuevoInicio), nueva);
    }

    /**
     * Devuelve el numero total de citas
     */
    public int getNumCitas() {
        return citas.size();
    }

    /**
     * Devuelve la cita que ocupa una posicion
     * @param posicion lugar que ocupa la cita en el orden cronologico
     * @return la cita de la posicion indicada
     * @throws ArgumentoException si la posicion no es valida
     */
    public Cita getCitaEn(int posicion) throws ArgumentoException {
        if (posicion < 0 || posicion >= citas.size()) {
            throw new ArgumentoException("Posicion no valida");
        }
        return citas.get(posicion);
    }

    /**
     * Devuelve todas las citas de una fecha
     * @param fecha la fecha de la que queremos ver las citas
     * @return las citas de esa fecha
     * @throws ArgumentoException si la fecha es null
     */
    public ArrayList<Cita> getCitasDel(LocalDate fecha) throws ArgumentoException {
        if (fecha == null) {
            throw new ArgumentoException("Fecha no valida");
        }
        ArrayList<Cita> resultado = new ArrayList<>();
        for (Cita cita : citas) {
            if (cita.getFecha().equals(fecha)) {
                resultado.add(cita);
            }
        }
        return resultado;
    }

    /** Devuelve una lista nueva de citas entre ambas fechas, inclusive. */
    public ArrayList<Cita> getCitasEntre(LocalDate desde, LocalDate hasta) throws ArgumentoException {
        if (desde == null || hasta == null || desde.isAfter(hasta)) {
            throw new ArgumentoException("Rango de fechas no valido");
        }

        ArrayList<Cita> resultado = new ArrayList<>();
        for (Cita cita : citas) {
            LocalDate fecha = cita.getFecha();
            if (fecha.isAfter(hasta)) {
                break;
            }
            if (!fecha.isBefore(desde)) {
                resultado.add(cita);
            }
        }
        return resultado;
    }

    /**
     * Comprueba si un cliente tiene cita en una fecha
     * @param cliente el cliente que ha pedido la cita
     * @param fecha la fecha de la cita
     * @return true si el cliente tiene cita en esa fecha
     * @throws ArgumentoException si no se cumplen las precondiciones
     */
    public boolean tieneCita(String cliente, LocalDate fecha) throws ArgumentoException {
        return getCitaDe(cliente, fecha) != null;
    }

    /**
     * Devuelve la cita de un cliente en una fecha
     * @param cliente el cliente que ha pedido la cita
     * @param fecha la fecha de la cita
     * @return la cita de un cliente en una fecha, o null
     * @throws ArgumentoException si no se cumplen las precondiciones
     */
    public Cita getCitaDe(String cliente, LocalDate fecha) throws ArgumentoException {
        if (cliente == null || cliente.isBlank() || fecha == null) {
            throw new ArgumentoException("Datos no validos");
        }
        for (Cita cita : citas) {
            if (cita.getCliente().equalsIgnoreCase(cliente) && cita.getFecha().equals(fecha)) {
                return cita;
            }
        }
        return null;
    }

    /**
     * Comprueba si un intervalo esta libre
     * @param fecha la fecha del intervalo
     * @param inicio la hora a la que comienza el intervalo
     * @param duracion la duracion del intervalo en minutos
     * @return true si el intervalo esta libre
     * @throws ArgumentoException si no se cumplen las precondiciones
     */
    public boolean estaLibre(LocalDate fecha, LocalTime inicio, int duracion) throws ArgumentoException {
        if (fecha == null || inicio == null || duracion <= 0) {
            throw new ArgumentoException("Datos no validos");
        }
        if (inicio.isBefore(apertura)) {
            return false;
        }
        if (duracion > ChronoUnit.MINUTES.between(inicio, cierre)) {
            return false;
        }

        LocalTime finNuevo = inicio.plusMinutes(duracion);
        for (Cita cita : citas) {
            if (cita.getFecha().equals(fecha)
                    && inicio.isBefore(cita.getFin()) && finNuevo.isAfter(cita.getInicio())) {
                return false;
            }
        }
        return true;
    }

    /**
     * Comprueba si hay un hueco para una cita de cierta duracion
     * @param fecha la fecha en la que se busca
     * @param duracion la duracion necesaria en minutos
     * @return true si hay hueco
     * @throws ArgumentoException si las precondiciones no se cumplen
     */
    public boolean hayHueco(LocalDate fecha, int duracion) throws ArgumentoException {
        return primerHueco(fecha, duracion) != null;
    }

    /**
     * Busca el primer hueco disponible de un dia
     * @param fecha la fecha en la que se busca
     * @param duracion la duracion necesaria en minutos
     * @return la primera hora con hueco, o null
     * @throws ArgumentoException si las precondiciones no se cumplen
     */
    public LocalTime primerHueco(LocalDate fecha, int duracion) throws ArgumentoException {
        if (fecha == null || duracion <= 0 || duracion > getJornada()) {
            throw new ArgumentoException("Datos no validos");
        }

        LocalTime horaLibre = apertura;
        for (Cita cita : citas) {
            if (cita.getFecha().equals(fecha)) {
                if (ChronoUnit.MINUTES.between(horaLibre, cita.getInicio()) >= duracion) {
                    return horaLibre;
                }
                horaLibre = cita.getFin();
            }
        }
        if (ChronoUnit.MINUTES.between(horaLibre, cierre) >= duracion) {
            return horaLibre;
        }
        return null;
    }

    /**
     * Busca el primer dia con hueco desde una fecha
     * @param fecha la fecha desde la que se busca
     * @param duracion la duracion necesaria en minutos
     * @return el primer dia con hueco
     * @throws ArgumentoException si los datos no son validos o no existe una fecha con hueco
     */
    public LocalDate primerDiaConHueco(LocalDate fecha, int duracion) throws ArgumentoException {
        if (fecha == null || duracion <= 0 || duracion > getJornada()) {
            throw new ArgumentoException("Datos no validos");
        }
        LocalDate dia = fecha;
        while (true) {
            if (hayHueco(dia, duracion)) {
                return dia;
            }
            if (dia.equals(LocalDate.MAX)) {
                throw new ArgumentoException("No existe una fecha representable con hueco");
            }
            dia = dia.plusDays(1);
        }
    }

    /**
     * Calcula los minutos libres de un dia
     * @param fecha la fecha a consultar
     * @return los minutos libres de ese dia
     * @throws ArgumentoException si la fecha es null
     */
    public int getTiempoLibre(LocalDate fecha) throws ArgumentoException {
        if (fecha == null) {
            throw new ArgumentoException("Fecha no valida");
        }

        int minutosOcupados = 0;

        for (Cita cita : getCitasDel(fecha)) {
            minutosOcupados += cita.getDuracion();
        }

        return getJornada() - minutosOcupados;
    }

    /**
     * @return las citas de la agenda agrupadas por dias
     */
    @Override
    public String toString() {
        StringBuilder resultado = new StringBuilder("AGENDA DE CITAS\n");
        if (citas.isEmpty()) {
            return resultado.append("No hay citas registradas.\n").toString();
        }
        LocalDate fechaAnterior = null;
        for (Cita cita : citas) {
            if (!cita.getFecha().equals(fechaAnterior)) {
                resultado.append("\nFecha: ").append(cita.getFecha()).append("\n");
                fechaAnterior = cita.getFecha();
            }
            resultado.append("  Cliente: ").append(cita.getCliente()).append("\n");
            resultado.append("  Inicio: ").append(cita.getInicio()).append("\n");
            resultado.append("  Duracion: ").append(cita.getDuracion()).append(" minutos\n");
            resultado.append("  Fin: ").append(cita.getFin()).append("\n\n");
        }
        return resultado.toString();
    }

    // ---------------- Metodos privados auxiliares ----------------

    /** Posicion en la que insertar una cita para mantener el orden por fecha y hora */
    private int posicionDeInsercion(LocalDate fecha, LocalTime inicio) {
        int posicion = 0;
        while (posicion < citas.size()
                && (citas.get(posicion).getFecha().isBefore(fecha)
                || (citas.get(posicion).getFecha().equals(fecha)
                && citas.get(posicion).getInicio().isBefore(inicio)))) {
            posicion++;
        }
        return posicion;
    }
}

