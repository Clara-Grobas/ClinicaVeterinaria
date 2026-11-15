/** Indica que un argumento es nulo o no cumple una precondicion. */
public class ArgumentoException extends Exception {
    public ArgumentoException(String mensaje) {
        super(mensaje);
    }
}
