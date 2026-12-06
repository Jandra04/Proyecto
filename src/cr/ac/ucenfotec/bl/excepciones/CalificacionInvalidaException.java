package cr.ac.ucenfotec.bl.excepciones;

public class CalificacionInvalidaException extends DatosInvalidosException {

    private static final long serialVersionUID = 1L;

    public CalificacionInvalidaException(String mensaje) {
        super(mensaje);
    }
}
