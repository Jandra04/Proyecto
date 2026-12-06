package cr.ac.ucenfotec.bl.excepciones;

public class ContraseniaInvalidaException extends DatosInvalidosException {

    private static final long serialVersionUID = 1L;

    public ContraseniaInvalidaException(String mensaje) {
        super(mensaje);
    }
}
