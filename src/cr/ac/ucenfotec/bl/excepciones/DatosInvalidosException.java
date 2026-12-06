package cr.ac.ucenfotec.bl.excepciones;

public class DatosInvalidosException extends Exception {

    private static final long serialVersionUID = 1L;

    public DatosInvalidosException() {
        super();
    }

    public DatosInvalidosException(String mensaje) {
        super(mensaje);
    }

    public DatosInvalidosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
