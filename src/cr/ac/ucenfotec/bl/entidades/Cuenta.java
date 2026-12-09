package cr.ac.ucenfotec.bl.entidades;

import java.util.Objects;

/**
 * Cuenta base de la aplicación. Administrador y Usuario heredan de esta clase.
 */
public abstract class Cuenta {

    // Atributos
    private int id;
    private String correoElectronico;
    private String nombreUsuario;
    private String contrasenia;
    private ColaReproduccion colaReproduccion;

    // Constructores
    public Cuenta(String correoElectronico,
                  String nombreUsuario,
                  String contrasenia) {

        this(0, correoElectronico, nombreUsuario, contrasenia);
    }

    public Cuenta(int id,
                  String correoElectronico,
                  String nombreUsuario,
                  String contrasenia) {

        this.id = id;
        this.correoElectronico = correoElectronico;
        this.nombreUsuario = nombreUsuario;
        this.contrasenia = contrasenia;
        this.colaReproduccion = new ColaReproduccion();
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getCorreoElectronico() {
        return correoElectronico;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getContrasenia() {
        return contrasenia;
    }

    public ColaReproduccion getColaReproduccion() {
        return colaReproduccion;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setCorreoElectronico(String correoElectronico) {
        this.correoElectronico = correoElectronico;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    // Verifica si la contraseña ingresada es correcta
    public boolean verificarContrasenia(String intento) {
        return intento != null && intento.equals(contrasenia);
    }

    // Valida los requisitos de la contraseña
    public static boolean contraseniaEsValida(String contrasenia) {

        return contrasenia != null
                && contrasenia.length() >= 8
                && contrasenia.length() <= 12
                && contrasenia.matches(".*[A-Z].*")
                && contrasenia.matches(".*[a-z].*")
                && contrasenia.matches(".*[0-9].*")
                && contrasenia.matches(".*[^a-zA-Z0-9 ].*");
    }

    // Cambia la contraseña
    public boolean cambiarContrasenia(String actual,
                                      String nueva1,
                                      String nueva2) {

        if (!verificarContrasenia(actual)) {
            System.out.println("La contraseña actual es incorrecta.");
            return false;
        }

        if (nueva1 == null || !nueva1.equals(nueva2)) {
            System.out.println("Las contraseñas nuevas no coinciden.");
            return false;
        }

        if (!contraseniaEsValida(nueva1)) {
            System.out.println("La contraseña nueva no cumple los requisitos.");
            return false;
        }

        if (nueva1.equals(contrasenia)) {
            System.out.println("La contraseña nueva debe ser distinta a la actual.");
            return false;
        }

        contrasenia = nueva1;

        System.out.println("La contraseña se ha cambiado exitosamente.");
        return true;
    }

    // Permite que cada tipo de cuenta defina cómo reproduce una canción
    public abstract void reproducirCancion(Cancion cancion);

    // Indica si la cuenta puede escuchar la canción completa
    public abstract boolean puedeReproducirCompleta(Cancion cancion);

    // Tipo de cuenta para la capa de persistencia
    public abstract String getTipoCuenta();

    // Muestra la información principal de la cuenta
    @Override
    public String toString() {

        return "ID: "
                + id
                + "\nNombre de usuario: "
                + nombreUsuario
                + "\nCorreo electrónico: "
                + correoElectronico;
    }

    @Override
    public boolean equals(Object objeto) {

        if (this == objeto) {
            return true;
        }

        if (!(objeto instanceof Cuenta)) {
            return false;
        }

        Cuenta otra = (Cuenta) objeto;

        return getClass().equals(otra.getClass())
                && nombreUsuario != null
                && nombreUsuario.equalsIgnoreCase(otra.nombreUsuario);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), nombreUsuario == null ? null : nombreUsuario.toLowerCase());
    }
}
