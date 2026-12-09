package cr.ac.ucenfotec.bl.logica;

import cr.ac.ucenfotec.bl.entidades.Administrador;
import cr.ac.ucenfotec.bl.entidades.Cancion;
import cr.ac.ucenfotec.bl.entidades.Cuenta;
import cr.ac.ucenfotec.bl.entidades.Nacionalidad;
import cr.ac.ucenfotec.bl.entidades.Usuario;
import cr.ac.ucenfotec.bl.excepciones.ContraseniaInvalidaException;
import cr.ac.ucenfotec.bl.excepciones.DatosInvalidosException;
import cr.ac.ucenfotec.bl.excepciones.EdadInvalidaException;
import cr.ac.ucenfotec.bl.excepciones.UsuarioDuplicadoException;
import cr.ac.ucenfotec.bl.interfaces.Buscable;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.Comparator;

public class Aplicacion implements Buscable {

    private static final int EDAD_MINIMA = 18;

    // Atributos
    private Administrador administrador;
    private ArrayList<Usuario> usuarios;
    private ArrayList<Cancion> catalogo;

    // Constructores
    public Aplicacion() {
        this(null);
    }

    public Aplicacion(Administrador administrador) {
        this.administrador = administrador;
        this.usuarios = new ArrayList<>();
        this.catalogo = new ArrayList<>();
    }

    // Getters
    public Administrador getAdministrador() {
        return administrador;
    }

    public ArrayList<Usuario> getUsuarios() {
        return usuarios;
    }

    public ArrayList<Cancion> getCatalogo() {
        return catalogo;
    }

    // Setters
    public void setAdministrador(Administrador administrador) {
        this.administrador = administrador;
    }

    public boolean hayAdministrador() {
        return administrador != null;
    }

    // Registro compatible con la interfaz anterior
    public boolean registrarUsuario(String correoElectronico,
                                    String nombreUsuario,
                                    String contrasenia,
                                    String nombreCompleto,
                                    LocalDate fechaNacimiento,
                                    String nacionalidad,
                                    String cedula,
                                    String avatar) {

        try {

            registrarUsuarioValidado(
                    correoElectronico,
                    nombreUsuario,
                    contrasenia,
                    contrasenia,
                    nombreCompleto,
                    fechaNacimiento,
                    Nacionalidad.fromString(nacionalidad),
                    cedula,
                    avatar
            );

            return true;

        } catch (DatosInvalidosException e) {
            return false;
        }
    }

    // Registro con confirmación de contraseña y excepciones específicas
    public Usuario registrarUsuarioValidado(String correoElectronico,
                                            String nombreUsuario,
                                            String contrasenia,
                                            String confirmacion,
                                            String nombreCompleto,
                                            LocalDate fechaNacimiento,
                                            Nacionalidad nacionalidad,
                                            String cedula,
                                            String avatar)
            throws DatosInvalidosException {

        if (correoElectronico == null
                || correoElectronico.isBlank()
                || nombreUsuario == null
                || nombreUsuario.isBlank()
                || contrasenia == null
                || contrasenia.isBlank()
                || nombreCompleto == null
                || nombreCompleto.isBlank()
                || fechaNacimiento == null
                || nacionalidad == null
                || cedula == null
                || cedula.isBlank()) {

            throw new DatosInvalidosException(
                    "Debe completar todos los datos obligatorios."
            );
        }

        if (!correoElectronico.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new DatosInvalidosException(
                    "El correo electrónico no tiene un formato válido."
            );
        }

        if (!contrasenia.equals(confirmacion)) {
            throw new ContraseniaInvalidaException(
                    "Las contraseñas no coinciden."
            );
        }

        if (!Cuenta.contraseniaEsValida(contrasenia)) {
            throw new ContraseniaInvalidaException(
                    "La contraseña debe tener entre 8 y 12 caracteres, "
                            + "una mayúscula, una minúscula, un número y un carácter especial."
            );
        }

        if (administrador != null
                && administrador.getNombreUsuario()
                .equalsIgnoreCase(nombreUsuario)) {

            throw new UsuarioDuplicadoException(
                    "El nombre de usuario ya está en uso."
            );
        }

        if (buscarUsuario(nombreUsuario) != null) {
            throw new UsuarioDuplicadoException(
                    "El nombre de usuario ya está registrado."
            );
        }

        if (buscarUsuarioPorCorreo(correoElectronico) != null
                || (administrador != null
                && administrador.getCorreoElectronico()
                .equalsIgnoreCase(correoElectronico))) {

            throw new UsuarioDuplicadoException(
                    "El correo electrónico ya está registrado."
            );
        }

        if (buscarUsuarioPorCedula(cedula) != null) {
            throw new UsuarioDuplicadoException(
                    "La cédula ya está registrada."
            );
        }

        if (!esMayorDeEdad(fechaNacimiento)) {
            throw new EdadInvalidaException(
                    "El usuario debe ser mayor de edad."
            );
        }

        Usuario nuevoUsuario = new Usuario(
                0,
                correoElectronico,
                nombreUsuario,
                contrasenia,
                nombreCompleto,
                fechaNacimiento,
                nacionalidad,
                cedula,
                avatar == null || avatar.isBlank()
                        ? Usuario.RUTA_AVATAR_POR_DEFECTO
                        : avatar
        );

        nuevoUsuario.getHistorial().registrarBonoBienvenida();

        usuarios.add(nuevoUsuario);

        return nuevoUsuario;
    }

    // Registra el primer administrador de la aplicación
    public Administrador registrarAdministrador(String correoElectronico,
                                                String nombreUsuario,
                                                String contrasenia,
                                                String confirmacion)
            throws DatosInvalidosException {

        if (administrador != null) {
            throw new DatosInvalidosException(
                    "Ya existe un administrador registrado."
            );
        }

        if (correoElectronico == null
                || correoElectronico.isBlank()
                || nombreUsuario == null
                || nombreUsuario.isBlank()
                || contrasenia == null
                || contrasenia.isBlank()) {

            throw new DatosInvalidosException(
                    "Debe completar todos los datos del administrador."
            );
        }

        if (!correoElectronico.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new DatosInvalidosException(
                    "El correo electrónico no tiene un formato válido."
            );
        }

        if (!contrasenia.equals(confirmacion)) {
            throw new ContraseniaInvalidaException(
                    "Las contraseñas no coinciden."
            );
        }

        if (!Cuenta.contraseniaEsValida(contrasenia)) {
            throw new ContraseniaInvalidaException(
                    "La contraseña debe tener entre 8 y 12 caracteres, "
                            + "una mayúscula, una minúscula, un número y un carácter especial."
            );
        }

        if (buscarUsuario(nombreUsuario) != null) {
            throw new UsuarioDuplicadoException(
                    "El nombre de usuario ya está registrado."
            );
        }

        if (buscarUsuarioPorCorreo(correoElectronico) != null) {
            throw new UsuarioDuplicadoException(
                    "El correo electrónico ya está registrado."
            );
        }

        Administrador nuevoAdministrador = new Administrador(
                correoElectronico,
                nombreUsuario,
                contrasenia
        );

        administrador = nuevoAdministrador;

        return nuevoAdministrador;
    }

    // Busca un usuario por nombre de usuario
    public Usuario buscarUsuario(String nombreUsuario) {

        if (nombreUsuario == null) {
            return null;
        }

        for (Usuario usuario : usuarios) {

            if (usuario.getNombreUsuario()
                    .equalsIgnoreCase(nombreUsuario)) {

                return usuario;
            }
        }

        return null;
    }

    public Usuario buscarUsuarioPorCorreo(String correoElectronico) {

        if (correoElectronico == null) {
            return null;
        }

        for (Usuario usuario : usuarios) {

            if (usuario.getCorreoElectronico()
                    .equalsIgnoreCase(correoElectronico)) {

                return usuario;
            }
        }

        return null;
    }

    public Usuario buscarUsuarioPorCedula(String cedula) {

        if (cedula == null) {
            return null;
        }

        for (Usuario usuario : usuarios) {

            if (usuario.getCedula().equalsIgnoreCase(cedula)) {
                return usuario;
            }
        }

        return null;
    }

    // Inicia sesión
    public Cuenta iniciarSesion(String nombreUsuario,
                                String contrasenia) {

        if (nombreUsuario == null || contrasenia == null) {
            return null;
        }

        if (administrador != null
                && administrador.getNombreUsuario()
                .equalsIgnoreCase(nombreUsuario)
                && administrador.verificarContrasenia(contrasenia)) {

            return administrador;
        }

        Usuario usuario = buscarUsuario(nombreUsuario);

        if (usuario != null
                && usuario.verificarContrasenia(contrasenia)) {

            return usuario;
        }

        return null;
    }

    // Verifica si es el administrador de la aplicación
    private boolean esAdministrador(Administrador administrador) {

        return administrador != null
                && administrador == this.administrador;
    }

    // Agrega una canción al catálogo
    public boolean agregarCancion(Administrador administrador,
                                  Cancion cancion) {

        if (!esAdministrador(administrador)
                || cancion == null) {

            return false;
        }

        if (catalogo.contains(cancion)) {
            return false;
        }

        catalogo.add(cancion);

        return true;
    }

    // Elimina una canción del catálogo
    public boolean eliminarCancion(Administrador administrador,
                                   Cancion cancion) {

        if (!esAdministrador(administrador)
                || cancion == null) {

            return false;
        }

        return catalogo.remove(cancion);
    }

    // Busca canciones por nombre
    @Override
    public ArrayList<Cancion> buscarPorNombre(String nombre) {

        ArrayList<Cancion> resultados =
                new ArrayList<>();

        if (nombre == null) {
            return resultados;
        }

        for (Cancion cancion : catalogo) {

            if (cancion.getNombre()
                    .toLowerCase()
                    .contains(nombre.toLowerCase())) {

                resultados.add(cancion);
            }
        }

        return resultados;
    }

    // Busca canciones por género
    @Override
    public ArrayList<Cancion> buscarPorGenero(String genero) {

        ArrayList<Cancion> resultados =
                new ArrayList<>();

        if (genero == null) {
            return resultados;
        }

        for (Cancion cancion : catalogo) {

            if (cancion.getGenero() != null
                    && cancion.getGenero()
                    .getNombre()
                    .toLowerCase()
                    .contains(genero.toLowerCase())) {

                resultados.add(cancion);
            }
        }

        return resultados;
    }

    // Busca canciones por artista
    @Override
    public ArrayList<Cancion> buscarPorArtista(String artista) {

        ArrayList<Cancion> resultados =
                new ArrayList<>();

        if (artista == null) {
            return resultados;
        }

        for (Cancion cancion : catalogo) {

            if (cancion.getArtista() != null
                    && cancion.getArtista()
                    .getNombre()
                    .toLowerCase()
                    .contains(artista.toLowerCase())) {

                resultados.add(cancion);
            }
        }

        return resultados;
    }

    // Obtiene las 3 canciones mejor calificadas
    public ArrayList<Cancion> obtenerTop3MejorCalificadas() {

        ArrayList<Cancion> copia =
                new ArrayList<>(catalogo);

        copia.sort(
                Comparator.comparingDouble(Cancion::getCalificacion)
                        .reversed()
        );

        return limitarTop3(copia);
    }

    // Obtiene las 3 canciones más compradas
    public ArrayList<Cancion> obtenerTop3MasCompradas() {

        ArrayList<Cancion> copia =
                new ArrayList<>(catalogo);

        copia.sort(
                Comparator.comparingInt(Cancion::getVecesComprada)
                        .reversed()
        );

        return limitarTop3(copia);
    }

    // Obtiene las 3 canciones más agregadas a listas
    public ArrayList<Cancion> obtenerTop3MasAgregadasAListas() {

        ArrayList<Cancion> copia =
                new ArrayList<>(catalogo);

        copia.sort(
                Comparator.comparingInt(Cancion::getVecesAgregadaAListas)
                        .reversed()
        );

        return limitarTop3(copia);
    }

    // Limita una lista a las primeras 3 canciones
    private ArrayList<Cancion> limitarTop3(
            ArrayList<Cancion> canciones) {

        ArrayList<Cancion> top3 =
                new ArrayList<>();

        int cantidad = Math.min(3, canciones.size());

        for (int i = 0; i < cantidad; i++) {
            top3.add(canciones.get(i));
        }

        return top3;
    }

    // Elimina un usuario de la lista en memoria (rollback de registro)
    public boolean eliminarUsuario(Usuario usuario) {
        return usuarios.remove(usuario);
    }

    // Carga un usuario ya persistido
    public void agregarUsuarioPersistido(Usuario usuario) {

        if (usuario != null && buscarUsuario(usuario.getNombreUsuario()) == null) {
            usuarios.add(usuario);
        }
    }

    // Carga una canción ya persistida
    public void agregarCancionPersistida(Cancion cancion) {

        if (cancion != null && !catalogo.contains(cancion)) {
            catalogo.add(cancion);
        }
    }

    // Muestra el catálogo
    public void mostrarCatalogo() {

        if (catalogo.isEmpty()) {

            System.out.println(
                    "El catálogo está vacío."
            );

            return;
        }

        for (Cancion cancion : catalogo) {
            System.out.println(cancion);
        }
    }

    // Muestra los usuarios registrados
    public void mostrarUsuarios(
            Administrador administrador) {

        if (!esAdministrador(administrador)) {
            return;
        }

        if (usuarios.isEmpty()) {

            System.out.println(
                    "No hay usuarios registrados."
            );

            return;
        }

        for (Usuario usuario : usuarios) {
            System.out.println(usuario);
        }
    }

    // Verifica la mayoría de edad sin crear el usuario
    public static boolean esMayorDeEdad(LocalDate fechaNacimiento) {

        if (fechaNacimiento == null
                || fechaNacimiento.isAfter(LocalDate.now())) {

            return false;
        }

        return Period.between(
                fechaNacimiento,
                LocalDate.now()
        ).getYears() >= EDAD_MINIMA;
    }

    // Muestra información general de la aplicación
    @Override
    public String toString() {

        return "Aplicación con "
                + usuarios.size()
                + " usuarios y "
                + catalogo.size()
                + " canciones.";
    }
}
