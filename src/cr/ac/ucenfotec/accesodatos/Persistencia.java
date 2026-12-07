package cr.ac.ucenfotec.accesodatos;

import cr.ac.ucenfotec.accesodatos.dao.AdministradorDAO;
import cr.ac.ucenfotec.accesodatos.dao.CalificacionDAO;
import cr.ac.ucenfotec.accesodatos.dao.CancionDAO;
import cr.ac.ucenfotec.accesodatos.dao.CompraDAO;
import cr.ac.ucenfotec.accesodatos.dao.ListaReproduccionDAO;
import cr.ac.ucenfotec.accesodatos.dao.RecargaDAO;
import cr.ac.ucenfotec.accesodatos.dao.UsuarioDAO;
import cr.ac.ucenfotec.accesodatos.dto.CalificacionRegistro;
import cr.ac.ucenfotec.accesodatos.dto.CompraRegistro;
import cr.ac.ucenfotec.accesodatos.excepciones.PersistenciaException;
import cr.ac.ucenfotec.accesodatos.mysql.AdministradorDAOMySQL;
import cr.ac.ucenfotec.accesodatos.mysql.CalificacionDAOMySQL;
import cr.ac.ucenfotec.accesodatos.mysql.CancionDAOMySQL;
import cr.ac.ucenfotec.accesodatos.mysql.CompraDAOMySQL;
import cr.ac.ucenfotec.accesodatos.mysql.ListaReproduccionDAOMySQL;
import cr.ac.ucenfotec.accesodatos.mysql.RecargaDAOMySQL;
import cr.ac.ucenfotec.accesodatos.mysql.UsuarioDAOMySQL;
import cr.ac.ucenfotec.bl.entidades.Administrador;
import cr.ac.ucenfotec.bl.entidades.Cancion;
import cr.ac.ucenfotec.bl.entidades.Compra;
import cr.ac.ucenfotec.bl.entidades.Cuenta;
import cr.ac.ucenfotec.bl.entidades.ListaReproduccion;
import cr.ac.ucenfotec.bl.entidades.Recarga;
import cr.ac.ucenfotec.bl.entidades.Usuario;
import cr.ac.ucenfotec.bl.logica.Aplicacion;

import java.util.HashMap;
import java.util.Map;

/**
 * Fachada de persistencia. Carga la aplicación completa y guarda cada cambio.
 */
public class Persistencia {

    private final AdministradorDAO administradorDAO;
    private final UsuarioDAO usuarioDAO;
    private final CancionDAO cancionDAO;
    private final ListaReproduccionDAO listaDAO;
    private final CompraDAO compraDAO;
    private final RecargaDAO recargaDAO;
    private final CalificacionDAO calificacionDAO;

    public Persistencia() {
        this(
                new AdministradorDAOMySQL(),
                new UsuarioDAOMySQL(),
                new CancionDAOMySQL(),
                new ListaReproduccionDAOMySQL(),
                new CompraDAOMySQL(),
                new RecargaDAOMySQL(),
                new CalificacionDAOMySQL()
        );
    }

    public Persistencia(AdministradorDAO administradorDAO,
                        UsuarioDAO usuarioDAO,
                        CancionDAO cancionDAO,
                        ListaReproduccionDAO listaDAO,
                        CompraDAO compraDAO,
                        RecargaDAO recargaDAO,
                        CalificacionDAO calificacionDAO) {

        this.administradorDAO = administradorDAO;
        this.usuarioDAO = usuarioDAO;
        this.cancionDAO = cancionDAO;
        this.listaDAO = listaDAO;
        this.compraDAO = compraDAO;
        this.recargaDAO = recargaDAO;
        this.calificacionDAO = calificacionDAO;
    }

    public boolean existeAdministrador() throws PersistenciaException {
        return administradorDAO.existe();
    }

    public Aplicacion cargarAplicacion() throws PersistenciaException {

        Aplicacion aplicacion = new Aplicacion();

        aplicacion.setAdministrador(administradorDAO.buscar());

        for (Usuario usuario : usuarioDAO.listar()) {
            aplicacion.agregarUsuarioPersistido(usuario);
        }

        for (Cancion cancion : cancionDAO.listar()) {
            aplicacion.agregarCancionPersistida(cancion);
        }

        Map<Integer, Usuario> usuariosPorId = new HashMap<>();
        Map<Integer, Cancion> cancionesPorId = new HashMap<>();

        for (Usuario usuario : aplicacion.getUsuarios()) {
            usuariosPorId.put(usuario.getId(), usuario);
        }

        for (Cancion cancion : aplicacion.getCatalogo()) {
            cancionesPorId.put(cancion.getId(), cancion);
        }

        for (CalificacionRegistro registro : calificacionDAO.listarTodas()) {

            Usuario usuario = usuariosPorId.get(registro.usuarioId());
            Cancion cancion = cancionesPorId.get(registro.cancionId());

            if (usuario != null && cancion != null) {
                cancion.getRegistroCalificaciones().agregar(
                        usuario,
                        registro.valor()
                );
            }
        }

        for (Usuario usuario : aplicacion.getUsuarios()) {

            for (Recarga recarga : recargaDAO.listarPorUsuario(usuario.getId())) {
                usuario.getHistorial().agregarRecargaPersistida(recarga);
            }

            for (CompraRegistro registro : compraDAO.listarPorUsuario(usuario.getId())) {

                Cancion cancion = cancionesPorId.get(registro.cancionId());

                if (cancion == null) {
                    continue;
                }

                Compra compra = new Compra(
                        registro.id(),
                        usuario,
                        cancion,
                        registro.precio(),
                        registro.fecha()
                );

                usuario.getHistorial().agregarCompraPersistida(compra);
                usuario.getColeccionUsuario().agregarCancion(cancion);
            }

            for (ListaReproduccion lista :
                    listaDAO.listarPorUsuario(usuario.getId(), cancionesPorId)) {

                usuario.getListasReproduccion().add(lista);
            }
        }

        return aplicacion;
    }

    public void guardarAdministrador(Administrador administrador)
            throws PersistenciaException {

        administradorDAO.guardar(administrador);
    }

    public void guardarUsuario(Usuario usuario) throws PersistenciaException {

        usuarioDAO.guardar(usuario);

        for (Recarga recarga : usuario.getHistorial().getRecargas()) {

            if (recarga.getId() == 0) {
                recargaDAO.guardar(usuario.getId(), recarga);
            }
        }

        for (Compra compra : usuario.getHistorial().getCompras()) {

            if (compra.getId() == 0 && compra.getCancion() != null) {

                int id = compraDAO.guardar(
                        usuario.getId(),
                        compra.getCancion().getId(),
                        compra.getPrecio(),
                        usuario.getSaldo()
                );

                compra.setId(id);
            }
        }
    }

    public void guardarCancion(Cancion cancion) throws PersistenciaException {
        cancionDAO.guardar(cancion);
    }

    public boolean eliminarCancion(Cancion cancion) throws PersistenciaException {

        if (cancion == null || cancion.getId() == 0) {
            return false;
        }

        return cancionDAO.eliminar(cancion.getId());
    }

    public void guardarCalificacion(Usuario usuario,
                                    Cancion cancion,
                                    double valor)
            throws PersistenciaException {

        if (usuario == null || cancion == null) {
            throw new PersistenciaException(
                    "El usuario y la canción son obligatorios."
            );
        }

        calificacionDAO.guardar(usuario.getId(), cancion.getId(), valor);
    }

    public void guardarLista(Usuario usuario, ListaReproduccion lista)
            throws PersistenciaException {

        listaDAO.guardar(usuario.getId(), lista);
    }

    public void agregarCancionALista(ListaReproduccion lista, Cancion cancion)
            throws PersistenciaException {

        if (lista == null || cancion == null) {
            return;
        }

        listaDAO.agregarCancion(lista.getId(), cancion.getId());
    }

    public void eliminarCancionDeLista(ListaReproduccion lista, Cancion cancion)
            throws PersistenciaException {

        if (lista == null || cancion == null) {
            return;
        }

        listaDAO.eliminarCancion(lista.getId(), cancion.getId());
    }

    public void actualizarContrasenia(Cuenta cuenta)
            throws PersistenciaException {

        if (cuenta instanceof Administrador) {

            administradorDAO.actualizarContrasenia(
                    cuenta.getId(),
                    cuenta.getContrasenia()
            );

        } else if (cuenta instanceof Usuario) {

            usuarioDAO.actualizarContrasenia(
                    cuenta.getId(),
                    cuenta.getContrasenia()
            );
        }
    }
}
