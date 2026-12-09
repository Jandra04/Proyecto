package cr.ac.ucenfotec.infraestructura.audio;

public class AudioException extends Exception {

    private static final long serialVersionUID = 1L;

    public AudioException(String mensaje) {
        super(mensaje);
    }

    public AudioException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
