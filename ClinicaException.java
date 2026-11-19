/** Indica que una operacion no esta permitida por las normas o por el estado de la clinica. */
public class ClinicaException extends Exception {
    public ClinicaException(String mensaje) {
        super(mensaje);
    }
}