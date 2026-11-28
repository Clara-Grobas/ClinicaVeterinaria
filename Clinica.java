import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Locale;

public class Clinica {
    public static final LocalTime APERTURA =
            LocalTime.of(9, 0);

    public static final LocalTime CIERRE =
            LocalTime.of(20, 0);

    private final String nombre;

    private final ArrayList<Veterinario> veterinarios;

    private final ArrayList<Mascota> mascotas;

    private final ArrayList<CitaVeterinaria> historial;

    public Clinica(String nombre) throws ArgumentoException {

        if (nombre == null || nombre.isBlank()) {
            throw new ArgumentoException("Nombre no valido");
        }

        this.nombre = nombre;

        this.veterinarios = new ArrayList<>();
        this.mascotas = new ArrayList<>();
        this.historial = new ArrayList<>();
    }

    public String getNombre() {
        return nombre;
    }

    public static boolean abre(LocalDate fecha)
            throws ArgumentoException {

        if (fecha == null) {
            throw new ArgumentoException("Fecha no valida");
        }

        return fecha.getDayOfWeek() != DayOfWeek.SUNDAY;
    }

    public Veterinario buscarVeterinario(String codigo) {

        for (Veterinario v : veterinarios) {

            if (v.getCodigo().equalsIgnoreCase(codigo)) {
                return v;
            }
        }

        return null;
    }

    public Mascota buscarMascota(String id) {

        for (Mascota m : mascotas) {

            if (m.getId().equalsIgnoreCase(id)) {
                return m;
            }
        }

        return null;
    }

    public void addVeterinario(Veterinario v)
            throws ArgumentoException, ClinicaException {

        if (v == null) {
            throw new ArgumentoException("Veterinario no valido");
        }

        if (buscarVeterinario(v.getCodigo()) != null) {
            throw new ClinicaException("Ya existe un veterinario con ese codigo");
        }

        veterinarios.add(v);
    }

    public void addMascota(Mascota m)
            throws ArgumentoException, ClinicaException {

        if (m == null) {
            throw new ArgumentoException(
                    "Mascota no valida");
        }

        if (buscarMascota(m.getId()) != null) {
            throw new ClinicaException(
                    "Ya existe una mascota con ese identificador");
        }

        mascotas.add(m);
    }

    public void addHistorial(CitaVeterinaria c) {
        historial.add(c);
    }

    public ArrayList<Veterinario> getVeterinarios() {
        return new ArrayList<>(veterinarios);
    }

    public ArrayList<Mascota> getMascotas() {
        return new ArrayList<>(mascotas);
    }

    public ArrayList<CitaVeterinaria> getHistorial() {
        return new ArrayList<>(historial);
    }

    public void programar(CitaVeterinaria cita, LocalDateTime ahora)
            throws ClinicaException {

        // 1. Comprobar argumentos
        if (cita == null || ahora == null) {
            throw new ClinicaException(
                    "Cita o fecha actual no valida");
        }

        Veterinario v = cita.getVeterinario();
        Mascota m = cita.getMascota();

        // 2. Comprobar que el veterinario pertenece a la clinica
        if (buscarVeterinario(v.getCodigo()) != v) {
            throw new ClinicaException(
                    "El veterinario no pertenece a la clinica");
        }

        // 3. Comprobar que la mascota pertenece a la clinica
        if (buscarMascota(m.getId()) != m) {
            throw new ClinicaException(
                    "La mascota no pertenece a la clinica");
        }

        // 4. Comprobar que la cita esta pendiente
        if (cita.getResultado() != null) {
            throw new ClinicaException(
                    "La cita ya esta terminada");
        }

        // 5. Comprobar las normas
        cita.comprobarNormas(ahora);

        // 6. Reservar la cita
        try {
            v.getAgenda().reservar(cita);

        } catch (ArgumentoException e) {
            throw new ClinicaException(e.getMessage());
        }
    }

    /**
     * Busca una cita pendiente de una mascota con un veterinario.
     *
     * @param codigoVet codigo del veterinario
     * @param idMascota identificador de la mascota
     * @param fecha fecha de la cita
     * @return cita pendiente encontrada
     * @throws ClinicaException si la cita no existe
     */
    private CitaVeterinaria buscarCitaPendiente(String codigoVet, String idMascota,LocalDate fecha) throws ClinicaException{
        if (codigoVet == null || codigoVet.isBlank() || idMascota == null || idMascota.isBlank() || fecha == null) {
            throw new ClinicaException("Datos de la cita no validos");
        }

        Veterinario veterinario = buscarVeterinario(codigoVet);
        Mascota mascota = buscarMascota(idMascota);

        if (veterinario == null || mascota == null) {
            throw new ClinicaException(
                    "El veterinario o la mascota no pertenecen a la clinica");
        }

        try {
            Cita cita = veterinario.getAgenda().getCitaDe(mascota.getId(), fecha);

            if (!(cita instanceof CitaVeterinaria)) {
                throw new ClinicaException("No existe una cita pendiente para esos datos");
            }

            CitaVeterinaria veterinaria = (CitaVeterinaria) cita;

            if (veterinaria.getMascota() != mascota || veterinaria.getResultado() != null) {
                throw new ClinicaException("No existe una cita pendiente para esos datos");
            }
            return veterinaria;

        } catch (ArgumentoException e) {
            throw new ClinicaException(e.getMessage());
        }
    }

    /**
     * Finaliza una cita y la traslada al historial.
     * Comprueba las restricciones antes de modificarla.
     *
     * @param codigoVet codigo del veterinario
     * @param idMascota identificador de la mascota
     * @param fecha fecha de la cita
     * @param ahora fecha y hora actuales
     * @param resultado resultado de la cita
     * @param notas notas de la cita
     * @return cita finalizada
     * @throws ClinicaException si no se puede finalizar
     */
    private CitaVeterinaria finalizar(String codigoVet, String idMascota, LocalDate fecha, LocalDateTime ahora, Resultado resultado, String notas) throws ClinicaException {
        if (ahora == null) {
            throw new ClinicaException("Fecha y hora actual no validas");
        }

        CitaVeterinaria cita = buscarCitaPendiente(codigoVet, idMascota, fecha);
        LocalDateTime comienzo = LocalDateTime.of(cita.getFecha(), cita.getInicio());

        if (resultado == Resultado.CANCELADA) {
            if (!ahora.isBefore(comienzo)) {
                throw new ClinicaException("No se puede cancelar una cita que ya ha empezado");
            }
        } else if (ahora.isBefore(comienzo)) {
            throw new ClinicaException("La cita todavia no ha empezado");
        }

        try {
            // Comprobar la identidad exacta antes de modificar el estado.
            Agenda agenda = cita.getVeterinario().getAgenda();
            if (agenda.getCitaDe(cita.getCliente(), cita.getFecha()) != cita) {
                throw new ClinicaException("La cita ya no esta en la agenda");
            }
            // terminar solo falla con resultado nulo o cita ya terminada;
            // ambos casos se han descartado antes de cancelar.
            agenda.cancelar(cita.getCliente(), cita.getFecha());
            cita.terminar(resultado, notas);
            historial.add(cita);

            return cita;
        } catch (ArgumentoException e) {
            throw new ClinicaException(e.getMessage());
        }
    }

    /**
     * Marca una cita como atendida.
     * Solo se puede atender cuando ya ha empezado.
     *
     * @param codigoVet codigo del veterinario
     * @param idMascota identificador de la mascota
     * @param fecha fecha de la cita
     * @param ahora fecha y hora actuales
     * @param notas notas de la consulta
     * @return cita atendida
     * @throws ClinicaException si no se puede atender
     */
    public CitaVeterinaria atender(String codigoVet, String idMascota, LocalDate fecha, LocalDateTime ahora, String notas) throws ClinicaException {
        return finalizar(codigoVet, idMascota, fecha, ahora, Resultado.ATENDIDA, notas);
    }

    /**
     * Marca una cita como no presentada.
     * Solo se puede hacer cuando la cita ya ha empezado.
     *
     * @param codigoVet codigo del veterinario
     * @param idMascota identificador de la mascota
     * @param fecha fecha de la cita
     * @param ahora fecha y hora actuales
     * @return cita no presentada
     * @throws ClinicaException si no se puede realizar
     */
    public CitaVeterinaria noPresentado(String codigoVet, String idMascota, LocalDate fecha, LocalDateTime ahora) throws ClinicaException {
        return finalizar(codigoVet, idMascota, fecha, ahora, Resultado.NO_PRESENTADO, "");
    }

    /**
     * Cancela una cita que todavia no ha empezado.
     *
     * @param codigoVet codigo del veterinario
     * @param idMascota identificador de la mascota
     * @param fecha fecha de la cita
     * @param ahora fecha y hora actuales
     * @return cita cancelada
     * @throws ClinicaException si no se puede cancelar
     */
    public CitaVeterinaria cancelar(String codigoVet, String idMascota, LocalDate fecha, LocalDateTime ahora) throws ClinicaException {
        return finalizar(codigoVet, idMascota, fecha, ahora, Resultado.CANCELADA, "");
    }

    /**
     * Busca el veterinario con el primer hueco disponible.
     *
     * @param e especialidad necesaria
     * @param fecha fecha de la cita
     * @param duracion duracion en minutos
     * @return veterinario con el primer hueco o null
     * @throws ArgumentoException si los datos no son validos
     */
    public Veterinario veterinarioConPrimerHueco(Especialidad e, LocalDate fecha, int duracion) throws ArgumentoException {
        if (e == null || fecha == null || duracion <= 0) {
            throw new ArgumentoException("Datos de busqueda no validos");
        }

        if (!abre(fecha) || duracion > 660) {
            return null;
        }

        Veterinario mejor = null;
        LocalTime primeraHora = null;

        for (Veterinario veterinario : veterinarios) {
            if (veterinario.puedeAtender(e)) {
                LocalTime hora = veterinario.getAgenda().primerHueco(fecha, duracion);

                if (hora != null && (primeraHora == null || hora.isBefore(primeraHora))) {
                    primeraHora = hora;
                    mejor = veterinario;
                }
            }
        }
        return mejor;
    }

    /**
     * Devuelve las citas pendientes entre dos fechas.
     *
     * @param desde primera fecha
     * @param hasta ultima fecha
     * @return lista de citas pendientes
     * @throws ArgumentoException si las fechas no son validas
     */
    public ArrayList<CitaVeterinaria> citasEntre(LocalDate desde, LocalDate hasta) throws ArgumentoException {
        if (desde == null || hasta == null || desde.isAfter(hasta)) {
            throw new ArgumentoException("Rango de fechas no valido");
        }

        ArrayList<CitaVeterinaria> resultado = new ArrayList<>();

        for (Veterinario veterinario : veterinarios) {
            for (Cita cita : veterinario.getAgenda().getCitasEntre(desde, hasta)) {
                if (cita instanceof CitaVeterinaria) {
                    resultado.add((CitaVeterinaria) cita);
                }
            }
        }
        resultado.sort(java.util.Comparator.comparing(CitaVeterinaria::getFecha).thenComparing(CitaVeterinaria::getInicio));
        return resultado;
    }

    /**
     * Devuelve las citas pendientes de una mascota.
     *
     * @param idMascota identificador de la mascota
     * @return lista de citas pendientes de esa mascota
     * @throws ArgumentoException si el identificador no es valido
     */
    public ArrayList<CitaVeterinaria> citasDe(String idMascota) throws ArgumentoException {
        if (idMascota == null || idMascota.isBlank()) {
            throw new ArgumentoException("Identificador de mascota no valido");
        }

        ArrayList<CitaVeterinaria> resultado = new ArrayList<>();

        for (Veterinario veterinario : veterinarios) {
            for (int i = 0; i < veterinario.getAgenda().getNumCitas(); i++) {
                Cita cita = veterinario.getAgenda().getCitaEn(i);

                if (cita instanceof CitaVeterinaria) {
                    CitaVeterinaria veterinaria = (CitaVeterinaria) cita;

                    if (veterinaria.getMascota().getId().equalsIgnoreCase(idMascota)) {
                        resultado.add(veterinaria);
                    }
                }
            }
        }
        return resultado;
    }

    /**
     * Devuelve las citas finalizadas entre dos fechas.
     *
     * @param desde primera fecha
     * @param hasta ultima fecha
     * @return lista de citas del historial
     * @throws ArgumentoException si las fechas no son validas
     */
    public ArrayList<CitaVeterinaria> historialEntre(LocalDate desde, LocalDate hasta) throws ArgumentoException {
        if (desde == null || hasta == null || desde.isAfter(hasta)) {
            throw new ArgumentoException("Rango de fechas no valido");
        }

        ArrayList<CitaVeterinaria> resultado = new ArrayList<>();

        for (CitaVeterinaria cita : historial) {
            if (!cita.getFecha().isBefore(desde) && !cita.getFecha().isAfter(hasta)) {
                resultado.add(cita);
            }
        }
        resultado.sort(java.util.Comparator.comparing(CitaVeterinaria::getFecha).thenComparing(CitaVeterinaria::getInicio));
        return resultado;
    }

    /**
     * Convierte un importe de centimos a euros.
     *
     * @param centimos cantidad en centimos
     * @return importe en euros con dos decimales
     */
    public static String euros(int centimos) {
        return String.format(Locale.forLanguageTag("es-ES"), "%.2f €", centimos / 100.0);
    }

}
