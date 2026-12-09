package cr.ac.ucenfotec.controlador;

import cr.ac.ucenfotec.accesodatos.Persistencia;
import cr.ac.ucenfotec.accesodatos.excepciones.PersistenciaException;
import cr.ac.ucenfotec.bl.entidades.Administrador;
import cr.ac.ucenfotec.bl.entidades.Album;
import cr.ac.ucenfotec.bl.entidades.Artista;
import cr.ac.ucenfotec.bl.entidades.Cancion;
import cr.ac.ucenfotec.bl.entidades.ColaReproduccion;
import cr.ac.ucenfotec.bl.entidades.Compositor;
import cr.ac.ucenfotec.bl.entidades.Cuenta;
import cr.ac.ucenfotec.bl.entidades.Genero;
import cr.ac.ucenfotec.bl.entidades.ListaReproduccion;
import cr.ac.ucenfotec.bl.entidades.Nacionalidad;
import cr.ac.ucenfotec.bl.entidades.TipoArtista;
import cr.ac.ucenfotec.bl.entidades.Usuario;
import cr.ac.ucenfotec.bl.excepciones.DatosInvalidosException;
import cr.ac.ucenfotec.bl.excepciones.SaldoInsuficienteException;
import cr.ac.ucenfotec.bl.interfaces.Reproducible;
import cr.ac.ucenfotec.bl.logica.Aplicacion;
import cr.ac.ucenfotec.controlador.dto.AdministradorForm;
import cr.ac.ucenfotec.controlador.dto.CambioContraseniaForm;
import cr.ac.ucenfotec.controlador.dto.CancionForm;
import cr.ac.ucenfotec.controlador.dto.CredencialesForm;
import cr.ac.ucenfotec.controlador.dto.UsuarioForm;
import cr.ac.ucenfotec.infraestructura.audio.AudioException;
import cr.ac.ucenfotec.infraestructura.audio.ReproductorAudio;
import cr.ac.ucenfotec.ui.VistaConsola;

import java.util.ArrayList;
import java.util.Locale;

public class ControladorAplicacion {

    private static final int SEGUNDOS_VISTA_PREVIA = 30;

    private final VistaConsola vista;
    private final Persistencia persistencia;
    private final ReproductorAudio reproductor;

    private Aplicacion aplicacion;

    public ControladorAplicacion(VistaConsola vista) {
        this(vista, new Persistencia(), new ReproductorAudio());
    }

    public ControladorAplicacion(VistaConsola vista,
                                 Persistencia persistencia) {
        this(vista, persistencia, new ReproductorAudio());
    }

    public ControladorAplicacion(VistaConsola vista,
                                 Persistencia persistencia,
                                 ReproductorAudio reproductor) {
        this.vista = vista;
        this.persistencia = persistencia;
        this.reproductor = reproductor;
    }

    public void iniciar() throws PersistenciaException {

        aplicacion = persistencia.cargarAplicacion();

        if (!aplicacion.hayAdministrador()) {
            registrarAdministradorObligatorio();
        }

        boolean salir = false;

        while (!salir) {

            vista.mostrarMenuPrincipal();
            String opcion = vista.leerOpcion();

            switch (opcion) {

                case "1":
                    iniciarSesion();
                    break;

                case "2":
                    registrarUsuario();
                    break;

                case "0":
                    salir = true;
                    break;

                default:
                    vista.mostrarError("Opción inválida.");
            }
        }

        vista.mostrarMensaje("Aplicación cerrada.");
    }

    private void registrarAdministradorObligatorio() {

        while (!aplicacion.hayAdministrador()) {

            AdministradorForm formulario = vista.pedirAdministrador();

            try {

                Administrador administrador = aplicacion.registrarAdministrador(
                        formulario.correoElectronico(),
                        formulario.nombreUsuario(),
                        formulario.contrasenia(),
                        formulario.confirmacion()
                );

                try {
                    persistencia.guardarAdministrador(administrador);
                    vista.mostrarMensaje(
                            "Administrador registrado correctamente."
                    );
                } catch (PersistenciaException e) {
                    aplicacion.setAdministrador(null);
                    vista.mostrarError(
                            "No se pudo guardar el administrador: "
                                    + e.getMessage()
                    );
                }

            } catch (DatosInvalidosException e) {
                vista.mostrarError(e.getMessage());
            }
        }
    }

    private void registrarUsuario() {

        UsuarioForm formulario = vista.pedirUsuario();

        try {

            Usuario usuario = aplicacion.registrarUsuarioValidado(
                    formulario.correoElectronico(),
                    formulario.nombreUsuario(),
                    formulario.contrasenia(),
                    formulario.confirmacion(),
                    formulario.nombreCompleto(),
                    formulario.fechaNacimiento(),
                    Nacionalidad.fromString(formulario.nacionalidad()),
                    formulario.cedula(),
                    formulario.avatar()
            );

            try {

                persistencia.guardarUsuario(usuario);

                vista.mostrarMensaje(
                        "Usuario registrado correctamente. "
                                + "Se otorgó un bono de bienvenida de $4.99."
                );

            } catch (PersistenciaException e) {

                aplicacion.eliminarUsuario(usuario);

                vista.mostrarError(
                        "No se pudo guardar el usuario: " + e.getMessage()
                );
            }

        } catch (DatosInvalidosException e) {
            vista.mostrarError(e.getMessage());
        }
    }

    private void iniciarSesion() {

        CredencialesForm credenciales = vista.pedirCredenciales();

        Cuenta cuenta = aplicacion.iniciarSesion(
                credenciales.nombreUsuario(),
                credenciales.contrasenia()
        );

        if (cuenta == null) {
            vista.mostrarError("Usuario o contraseña incorrectos.");
            return;
        }

        if (cuenta instanceof Administrador) {
            menuAdministrador((Administrador) cuenta);
        } else if (cuenta instanceof Usuario) {
            menuUsuario((Usuario) cuenta);
        }
    }

    private void menuAdministrador(Administrador administrador) {

        boolean cerrarSesion = false;

        while (!cerrarSesion) {

            vista.mostrarMenuAdministrador();
            String opcion = vista.leerOpcion();

            switch (opcion) {

                case "1":
                    vista.mostrarCatalogo(aplicacion.getCatalogo());
                    break;

                case "2":
                    buscarCanciones();
                    break;

                case "3":
                    agregarCancion(administrador);
                    break;

                case "4":
                    eliminarCancion(administrador);
                    break;

                case "5":
                    vista.mostrarUsuarios(aplicacion.getUsuarios());
                    break;

                case "6":
                    verListasDeUsuario();
                    break;

                case "7":
                    reproducirCancion(administrador);
                    break;

                case "8":
                    reproducirListaDeUsuario(administrador);
                    break;

                case "9":
                    menuCola(administrador, true);
                    break;

                case "10":
                    verTop3();
                    break;

                case "11":
                    cambiarContrasenia(administrador);
                    break;

                case "0":
                    cerrarSesion = true;
                    break;

                default:
                    vista.mostrarError("Opción inválida.");
            }
        }
    }

    private void menuUsuario(Usuario usuario) {

        vista.mostrarListas(usuario.getListasReproduccion());

        boolean cerrarSesion = false;

        while (!cerrarSesion) {

            vista.mostrarMenuUsuario();
            String opcion = vista.leerOpcion();

            switch (opcion) {

                case "1":
                    vista.mostrarCatalogo(aplicacion.getCatalogo());
                    break;

                case "2":
                    buscarCanciones();
                    break;

                case "3":
                    recargarSaldo(usuario);
                    break;

                case "4":
                    comprarCancion(usuario);
                    break;

                case "5":
                    vista.mostrarColeccion(usuario.getColeccionUsuario());
                    break;

                case "6":
                    reproducirCancion(usuario);
                    break;

                case "7":
                    calificarCancion(usuario);
                    break;

                case "8":
                    menuListas(usuario);
                    break;

                case "9":
                    menuCola(usuario, false);
                    break;

                case "10":
                    vista.mostrarHistorial(usuario.getHistorial());
                    break;

                case "11":
                    cambiarContrasenia(usuario);
                    break;

                case "12":
                    verTop3();
                    break;

                case "0":
                    cerrarSesion = true;
                    break;

                default:
                    vista.mostrarError("Opción inválida.");
            }
        }
    }

    private void buscarCanciones() {

        vista.mostrarMenuBusqueda();
        String opcion = vista.leerOpcion();

        if (opcion.equals("0")) {
            return;
        }

        if (!opcion.equals("1")
                && !opcion.equals("2")
                && !opcion.equals("3")) {

            vista.mostrarError("Opción inválida.");
            return;
        }

        String texto = vista.leerTexto("Texto de búsqueda: ");
        ArrayList<Cancion> resultados;

        switch (opcion) {

            case "1":
                resultados = aplicacion.buscarPorNombre(texto);
                break;

            case "2":
                resultados = aplicacion.buscarPorGenero(texto);
                break;

            default:
                resultados = aplicacion.buscarPorArtista(texto);
        }

        vista.mostrarCatalogo(resultados);
    }

    private void agregarCancion(Administrador administrador) {

        CancionForm formulario = vista.pedirCancion();

        if (formulario.nombre().isBlank()
                || formulario.genero().isBlank()
                || formulario.nombreArtista().isBlank()
                || formulario.nombreCompositor().isBlank()
                || formulario.rutaAudio().isBlank()) {

            vista.mostrarError("Debe completar los datos de la canción.");
            return;
        }

        if (formulario.precio() <= 0
                || !tieneDosDecimales(formulario.precio())) {

            vista.mostrarError(
                    "El precio debe ser mayor que cero y tener máximo dos decimales."
            );
            return;
        }

        Album album = null;

        if (!formulario.nombreAlbum().isBlank()) {

            String caratula = formulario.rutaCaratula().isBlank()
                    ? Album.RUTA_CARATULA_POR_DEFECTO
                    : formulario.rutaCaratula();

            album = new Album(
                    0,
                    formulario.nombreAlbum(),
                    caratula
            );
        }

        Cancion cancion = new Cancion(
                formulario.nombre(),
                formulario.fechaLanzamiento(),
                formulario.precio(),
                formulario.rutaAudio(),
                new Genero(formulario.genero()),
                new Artista(
                        formulario.nombreArtista(),
                        TipoArtista.fromString(formulario.tipoArtista())
                ),
                new Compositor(formulario.nombreCompositor()),
                album
        );

        if (!aplicacion.agregarCancion(administrador, cancion)) {
            vista.mostrarError("No se pudo agregar la canción al catálogo.");
            return;
        }

        try {

            persistencia.guardarCancion(cancion);

            vista.mostrarMensaje(
                    "Canción agregada al catálogo con ID "
                            + cancion.getId()
                            + "."
            );

        } catch (PersistenciaException e) {

            aplicacion.eliminarCancion(administrador, cancion);

            vista.mostrarError(
                    "No se pudo guardar la canción: " + e.getMessage()
            );
        }
    }

    private void eliminarCancion(Administrador administrador) {

        Cancion cancion = vista.seleccionarCancion(
                aplicacion.getCatalogo(),
                "Seleccione la canción que desea eliminar"
        );

        if (cancion == null) {
            return;
        }

        if (!vista.confirmar("¿Eliminar la canción " + cancion.getNombre() + "?")) {
            return;
        }

        try {

            if (!persistencia.eliminarCancion(cancion)) {
                vista.mostrarError("La canción no existe en la base de datos.");
                return;
            }

            aplicacion.eliminarCancion(administrador, cancion);
            vista.mostrarMensaje("Canción eliminada del catálogo.");

        } catch (PersistenciaException e) {
            vista.mostrarError(
                    "No se pudo eliminar la canción: " + e.getMessage()
            );
        }
    }

    private void verListasDeUsuario() {

        Usuario usuario = vista.seleccionarUsuario(
                aplicacion.getUsuarios(),
                "Seleccione el usuario"
        );

        if (usuario == null) {
            return;
        }

        vista.mostrarListas(usuario.getListasReproduccion());
    }

    private void reproducirCancion(Cuenta cuenta) {

        Cancion cancion = vista.seleccionarCancion(
                aplicacion.getCatalogo(),
                "Seleccione la canción"
        );

        if (cancion != null) {
            reproducir(cuenta, cancion);
        }
    }

    private void reproducirListaDeUsuario(Administrador administrador) {

        Usuario usuario = vista.seleccionarUsuario(
                aplicacion.getUsuarios(),
                "Seleccione el usuario dueño de la lista"
        );

        if (usuario == null) {
            return;
        }

        ListaReproduccion lista = vista.seleccionarLista(
                usuario.getListasReproduccion(),
                "Seleccione la lista"
        );

        if (lista != null) {
            reproducirLista(administrador, lista);
        }
    }

    private void reproducir(Cuenta cuenta, Cancion cancion) {

        if (cuenta == null || cancion == null) {
            return;
        }

        boolean completa = cuenta.puedeReproducirCompleta(cancion);

        if (completa) {
            vista.mostrarMensaje(
                    "Reproduciendo completa: " + cancion.getNombre()
            );
        } else {
            vista.mostrarMensaje(
                    "Reproduciendo vista previa de 30 segundos: "
                            + cancion.getNombre()
            );
        }

        try {

            if (completa) {
                reproductor.reproducirCompleto(cancion.getRutaAudio());
            } else {
                reproductor.reproducirVistaPrevia(
                        cancion.getRutaAudio(),
                        SEGUNDOS_VISTA_PREVIA
                );
            }

            vista.mostrarMensaje("Reproducción finalizada.");

        } catch (AudioException e) {
            vista.mostrarError(e.getMessage());
        }
    }

    private void reproducirLista(Cuenta cuenta, ListaReproduccion lista) {

        if (lista == null || lista.getCanciones().isEmpty()) {
            vista.mostrarMensaje("La lista está vacía.");
            return;
        }

        for (Cancion cancion : lista.getCanciones()) {
            reproducir(cuenta, cancion);
        }
    }

    private void menuCola(Cuenta cuenta, boolean esAdministrador) {

        ColaReproduccion cola = cuenta.getColaReproduccion();
        boolean volver = false;

        while (!volver) {

            vista.mostrarMenuCola();
            String opcion = vista.leerOpcion();

            switch (opcion) {

                case "1":
                    agregarCancionACola(cuenta);
                    break;

                case "2":
                    agregarListaACola(cuenta, esAdministrador);
                    break;

                case "3":
                    vista.mostrarCola(cola);
                    break;

                case "4":
                    reproducirCola(cuenta);
                    break;

                case "5":
                    cola.vaciarCola();
                    vista.mostrarMensaje("Cola vaciada.");
                    break;

                case "0":
                    volver = true;
                    break;

                default:
                    vista.mostrarError("Opción inválida.");
            }
        }
    }

    private void agregarCancionACola(Cuenta cuenta) {

        Cancion cancion = vista.seleccionarCancion(
                aplicacion.getCatalogo(),
                "Seleccione la canción"
        );

        if (cancion == null) {
            return;
        }

        if (cuenta.getColaReproduccion().agregar(cancion)) {
            vista.mostrarMensaje("Canción agregada a la cola.");
        }
    }

    private void agregarListaACola(Cuenta cuenta, boolean esAdministrador) {

        ListaReproduccion lista;

        if (esAdministrador) {

            Usuario usuario = vista.seleccionarUsuario(
                    aplicacion.getUsuarios(),
                    "Seleccione el usuario dueño de la lista"
            );

            if (usuario == null) {
                return;
            }

            lista = vista.seleccionarLista(
                    usuario.getListasReproduccion(),
                    "Seleccione la lista"
            );

        } else {

            Usuario usuario = (Usuario) cuenta;

            lista = vista.seleccionarLista(
                    usuario.getListasReproduccion(),
                    "Seleccione la lista"
            );
        }

        if (lista == null) {
            return;
        }

        if (cuenta.getColaReproduccion().agregar(lista)) {
            vista.mostrarMensaje("Lista agregada a la cola.");
        }
    }

    private void reproducirCola(Cuenta cuenta) {

        ColaReproduccion cola = cuenta.getColaReproduccion();

        if (cola.estaVacia()) {
            vista.mostrarMensaje("La cola de reproducción está vacía.");
            return;
        }

        while (!cola.estaVacia()) {

            Reproducible elemento = cola.obtenerSiguiente();

            if (elemento == null) {
                continue;
            }

            vista.mostrarMensaje(
                    "Reproduciendo elemento: " + elemento.getNombre()
            );

            for (Cancion cancion : elemento.obtenerCanciones()) {
                reproducir(cuenta, cancion);
            }
        }
    }

    private void menuListas(Usuario usuario) {

        boolean volver = false;

        while (!volver) {

            vista.mostrarMenuListas();
            String opcion = vista.leerOpcion();

            switch (opcion) {

                case "1":
                    crearLista(usuario);
                    break;

                case "2":
                    vista.mostrarListas(usuario.getListasReproduccion());
                    break;

                case "3":
                    buscarListas(usuario);
                    break;

                case "4":
                    agregarCancionALista(usuario);
                    break;

                case "5":
                    eliminarCancionDeLista(usuario);
                    break;

                case "6":
                    reproducirListaUsuario(usuario);
                    break;

                case "0":
                    volver = true;
                    break;

                default:
                    vista.mostrarError("Opción inválida.");
            }
        }
    }

    private void crearLista(Usuario usuario) {

        String nombre = vista.leerTexto("Nombre de la lista: ");

        if (!usuario.crearLista(nombre)) {
            vista.mostrarError("No se pudo crear la lista.");
            return;
        }

        ListaReproduccion lista = usuario.buscarListaPorNombre(nombre);

        try {

            persistencia.guardarLista(usuario, lista);
            vista.mostrarMensaje("Lista creada correctamente.");

        } catch (PersistenciaException e) {

            usuario.getListasReproduccion().remove(lista);

            vista.mostrarError(
                    "No se pudo guardar la lista: " + e.getMessage()
            );
        }
    }

    private void buscarListas(Usuario usuario) {

        String texto = vista.leerTexto("Texto de búsqueda: ");

        vista.mostrarListas(
                usuario.buscarListasPorNombre(texto)
        );
    }

    private void agregarCancionALista(Usuario usuario) {

        ListaReproduccion lista = vista.seleccionarLista(
                usuario.getListasReproduccion(),
                "Seleccione la lista"
        );

        if (lista == null) {
            return;
        }

        Cancion cancion = vista.seleccionarCancion(
                usuario.getColeccionUsuario().getCanciones(),
                "Seleccione una canción de su colección"
        );

        if (cancion == null) {
            return;
        }

        if (!usuario.agregarCancionALista(lista.getNombre(), cancion)) {
            vista.mostrarError("No se pudo agregar la canción a la lista.");
            return;
        }

        try {

            persistencia.agregarCancionALista(lista, cancion);
            vista.mostrarMensaje("Canción agregada a la lista.");

        } catch (PersistenciaException e) {

            lista.eliminarCancion(cancion);

            vista.mostrarError(
                    "No se pudo guardar el cambio: " + e.getMessage()
            );
        }
    }

    private void eliminarCancionDeLista(Usuario usuario) {

        ListaReproduccion lista = vista.seleccionarLista(
                usuario.getListasReproduccion(),
                "Seleccione la lista"
        );

        if (lista == null) {
            return;
        }

        Cancion cancion = vista.seleccionarCancion(
                lista.getCanciones(),
                "Seleccione la canción que desea eliminar"
        );

        if (cancion == null) {
            return;
        }

        if (!lista.eliminarCancion(cancion)) {
            vista.mostrarError("No se pudo eliminar la canción de la lista.");
            return;
        }

        try {

            persistencia.eliminarCancionDeLista(lista, cancion);
            vista.mostrarMensaje("Canción eliminada de la lista.");

        } catch (PersistenciaException e) {

            lista.agregarCancion(cancion);

            vista.mostrarError(
                    "No se pudo guardar el cambio: " + e.getMessage()
            );
        }
    }

    private void reproducirListaUsuario(Usuario usuario) {

        ListaReproduccion lista = vista.seleccionarLista(
                usuario.getListasReproduccion(),
                "Seleccione la lista"
        );

        if (lista != null) {
            reproducirLista(usuario, lista);
        }
    }

    private void recargarSaldo(Usuario usuario) {

        double monto = vista.leerDouble("Monto de la recarga: ");

        try {

            usuario.recargarSaldo(monto);
            persistencia.guardarUsuario(usuario);

            vista.mostrarMensaje(
                    "Recarga realizada. Saldo actual: $"
                            + String.format(Locale.US, "%.2f", usuario.getSaldo())
            );

        } catch (IllegalArgumentException e) {
            vista.mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            vista.mostrarError(
                    "No se pudo guardar la recarga: " + e.getMessage()
            );
        }
    }

    private void comprarCancion(Usuario usuario) {

        Cancion cancion = vista.seleccionarCancion(
                aplicacion.getCatalogo(),
                "Seleccione la canción que desea comprar"
        );

        if (cancion == null) {
            return;
        }

        try {

            if (!usuario.comprarCancion(cancion)) {
                vista.mostrarError(
                        "No se pudo comprar. Puede que ya tenga la canción."
                );
                return;
            }

            persistencia.guardarUsuario(usuario);

            vista.mostrarMensaje(
                    "Compra realizada. Saldo actual: $"
                            + String.format(Locale.US, "%.2f", usuario.getSaldo())
            );

        } catch (SaldoInsuficienteException e) {
            vista.mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            vista.mostrarError(
                    "No se pudo guardar la compra: " + e.getMessage()
            );
        }
    }

    private void calificarCancion(Usuario usuario) {

        Cancion cancion = vista.seleccionarCancion(
                usuario.getColeccionUsuario().getCanciones(),
                "Seleccione una canción de su colección"
        );

        if (cancion == null) {
            return;
        }

        double valor = vista.leerDouble("Calificación de 0.0 a 5.0: ");

        if (valor < 0.0
                || valor > 5.0
                || Math.abs(Math.rint(valor * 10) - valor * 10) > 0.000001) {

            vista.mostrarError(
                    "La calificación debe estar entre 0.0 y 5.0 "
                            + "y tener máximo un decimal."
            );
            return;
        }

        if (!usuario.calificarCancion(cancion, valor)) {
            vista.mostrarError("No se pudo registrar la calificación.");
            return;
        }

        try {

            persistencia.guardarCalificacion(usuario, cancion, valor);
            vista.mostrarMensaje("Calificación registrada.");

        } catch (PersistenciaException e) {
            vista.mostrarError(
                    "No se pudo guardar la calificación: " + e.getMessage()
            );
        }
    }

    private void cambiarContrasenia(Cuenta cuenta) {

        CambioContraseniaForm formulario = vista.pedirCambioContrasenia();

        if (!cuenta.cambiarContrasenia(
                formulario.actual(),
                formulario.nueva(),
                formulario.confirmacion()
        )) {
            vista.mostrarError("No se pudo cambiar la contraseña.");
            return;
        }

        try {

            persistencia.actualizarContrasenia(cuenta);
            vista.mostrarMensaje("Contraseña actualizada.");

        } catch (PersistenciaException e) {
            vista.mostrarError(
                    "No se pudo guardar la contraseña: " + e.getMessage()
            );
        }
    }

    private void verTop3() {

        vista.mostrarTop3(
                aplicacion.obtenerTop3MejorCalificadas(),
                aplicacion.obtenerTop3MasCompradas(),
                aplicacion.obtenerTop3MasAgregadasAListas()
        );
    }

    private boolean tieneDosDecimales(double valor) {
        return Math.abs(Math.rint(valor * 100) - valor * 100) < 0.000001;
    }
}
