package cr.ac.ucenfotec.bl.excepciones;

public class UsuarioDuplicadoException extends DatosInvalidosException {

    private static final long serialVersionUID = 1L;

    public UsuarioDuplicadoException(String mensaje) {
        super(mensaje);
    }
}
