package fideespn.modelo;


/**
 *
 * @author Jhojan
 */
public class FidESPNException extends Exception {
    private static final long serialVersionUID = 1L;

    public FidESPNException(String mensaje) {
        super(mensaje);
    }

    public FidESPNException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
