package cr.ac.ucenfotec.ui;

import cr.ac.ucenfotec.bl.entidades.Cancion;
import cr.ac.ucenfotec.bl.entidades.ColaReproduccion;
import cr.ac.ucenfotec.bl.entidades.Coleccion;
import cr.ac.ucenfotec.bl.entidades.Compra;
import cr.ac.ucenfotec.bl.entidades.HistorialMovimientos;
import cr.ac.ucenfotec.bl.entidades.ListaReproduccion;
import cr.ac.ucenfotec.bl.entidades.Nacionalidad;
import cr.ac.ucenfotec.bl.entidades.Recarga;
import cr.ac.ucenfotec.bl.entidades.TipoArtista;
import cr.ac.ucenfotec.bl.entidades.Usuario;
import cr.ac.ucenfotec.bl.interfaces.Reproducible;
import cr.ac.ucenfotec.controlador.dto.AdministradorForm;
import cr.ac.ucenfotec.controlador.dto.CambioContraseniaForm;
import cr.ac.ucenfotec.controlador.dto.CancionForm;
import cr.ac.ucenfotec.controlador.dto.CredencialesForm;
import cr.ac.ucenfotec.controlador.dto.UsuarioForm;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Scanner;

public class VistaConsola {

    private final Scanner scanner;

    public VistaConsola() {
        this.scanner = new Scanner(System.in);
    }

    public void cerrar() {
        scanner.close();
    }

    public void mostrarTitulo(String titulo) {
        System.out.println("\n=== " + titulo + " ===");
    }

    public void mostrarMensaje(String mensaje) {
        System.out.println(mensaje);
    }

    public void mostrarError(String mensaje) {
        System.out.println("ERROR: " + mensaje);
    }

    public void mostrarMenuPrincipal() {
        mostrarTitulo("Aplicación de música");
        System.out.println("1. Iniciar sesión");
        System.out.println("2. Registrarse");
        System.out.println("0. Salir");
    }

    public void mostrarMenuAdministrador() {
        mostrarTitulo("Menú administrador");
        System.out.println("1. Ver catálogo");
        System.out.println("2. Buscar canciones");
        System.out.println("3. Agregar canción");
        System.out.println("4. Eliminar canción");
        System.out.println("5. Ver usuarios registrados");
        System.out.println("6. Ver listas de un usuario");
        System.out.println("7. Reproducir canción");
        System.out.println("8. Reproducir lista de un usuario");
        System.out.println("9. Cola de reproducción");
        System.out.println("10. Ver Top 3");
        System.out.println("11. Cambiar contraseña");
        System.out.println("0. Cerrar sesión");
    }

    public void mostrarMenuUsuario() {
        mostrarTitulo("Menú usuario");
        System.out.println("1. Ver catálogo");
        System.out.println("2. Buscar canciones");
        System.out.println("3. Recargar saldo");
        System.out.println("4. Comprar canción");
        System.out.println("5. Ver colección");
        System.out.println("6. Reproducir canción");
        System.out.println("7. Calificar canción");
        System.out.println("8. Listas de reproducción");
        System.out.println("9. Cola de reproducción");
        System.out.println("10. Ver historial");
        System.out.println("11. Cambiar contraseña");
        System.out.println("12. Ver Top 3");
        System.out.println("0. Cerrar sesión");
    }

    public void mostrarMenuBusqueda() {
        mostrarTitulo("Buscar canciones");
        System.out.println("1. Por nombre");
        System.out.println("2. Por género");
        System.out.println("3. Por artista");
        System.out.println("0. Volver");
    }

    public void mostrarMenuListas() {
        mostrarTitulo("Listas de reproducción");
        System.out.println("1. Crear lista");
        System.out.println("2. Ver listas");
        System.out.println("3. Buscar lista por nombre");
        System.out.println("4. Agregar canción a una lista");
        System.out.println("5. Eliminar canción de una lista");
        System.out.println("6. Reproducir lista");
        System.out.println("0. Volver");
    }

    public void mostrarMenuCola() {
        mostrarTitulo("Cola de reproducción");
        System.out.println("1. Agregar canción");
        System.out.println("2. Agregar lista");
        System.out.println("3. Ver cola");
        System.out.println("4. Reproducir cola");
        System.out.println("5. Vaciar cola");
        System.out.println("0. Volver");
    }

    public String leerOpcion() {
        System.out.print("Seleccione una opción: ");
        return scanner.nextLine().trim();
    }

    public String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine();
    }

    public int leerEntero(String mensaje) {

        while (true) {

            System.out.print(mensaje);

            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                mostrarError("Ingrese un número entero válido.");
            }
        }
    }

    public double leerDouble(String mensaje) {

        while (true) {

            System.out.print(mensaje);

            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                mostrarError("Ingrese un número válido.");
            }
        }
    }

    public LocalDate leerFecha(String mensaje) {

        while (true) {

            System.out.print(mensaje);

            try {
                return LocalDate.parse(scanner.nextLine().trim());
            } catch (DateTimeParseException e) {
                mostrarError("Formato de fecha inválido. Use AAAA-MM-DD.");
            }
        }
    }

    public boolean confirmar(String mensaje) {

        while (true) {

            System.out.print(mensaje + " (s/n): ");
            String respuesta = scanner.nextLine().trim();

            if (respuesta.equalsIgnoreCase("s")) {
                return true;
            }

            if (respuesta.equalsIgnoreCase("n")) {
                return false;
            }

            mostrarError("Responda s o n.");
        }
    }

    public AdministradorForm pedirAdministrador() {

        mostrarTitulo("Registro del administrador");
        System.out.println("No hay administrador registrado. Debe crear uno para continuar.");

        String correo = leerTexto("Correo electrónico: ");
        String usuario = leerTexto("Nombre de usuario: ");
        String contrasenia = leerTexto("Contraseña: ");
        String confirmacion = leerTexto("Repita la contraseña: ");

        return new AdministradorForm(
                correo,
                usuario,
                contrasenia,
                confirmacion
        );
    }

    public CredencialesForm pedirCredenciales() {

        mostrarTitulo("Inicio de sesión");

        String usuario = leerTexto("Nombre de usuario: ");
        String contrasenia = leerTexto("Contraseña: ");

        return new CredencialesForm(usuario, contrasenia);
    }

    public UsuarioForm pedirUsuario() {

        mostrarTitulo("Registro de usuario");

        String correo = leerTexto("Correo electrónico: ");
        String usuario = leerTexto("Nombre de usuario: ");
        String contrasenia = leerTexto("Contraseña: ");
        String confirmacion = leerTexto("Repita la contraseña: ");
        String nombreCompleto = leerTexto("Nombre completo: ");
        LocalDate fechaNacimiento = leerFecha("Fecha de nacimiento (AAAA-MM-DD): ");

        mostrarNacionalidades();
        int indiceNacionalidad = leerEntero("Seleccione la nacionalidad: ");

        String nacionalidad = seleccionarNacionalidad(indiceNacionalidad);

        String cedula = leerTexto("Cédula: ");
        String avatar = leerTexto("Avatar (Enter para usar el predeterminado): ");

        return new UsuarioForm(
                correo,
                usuario,
                contrasenia,
                confirmacion,
                nombreCompleto,
                fechaNacimiento,
                nacionalidad,
                cedula,
                avatar
        );
    }

    public CancionForm pedirCancion() {

        mostrarTitulo("Agregar canción");

        String nombre = leerTexto("Nombre: ");
        LocalDate fecha = leerFecha("Fecha de lanzamiento (AAAA-MM-DD): ");
        double precio = leerDouble("Precio: ");
        String rutaAudio = leerTexto("Ruta del audio WAV: ");
        String genero = leerTexto("Género: ");
        String artista = leerTexto("Artista: ");

        mostrarTiposArtista();
        String tipoArtista = seleccionarTipoArtista(leerEntero("Tipo de artista: "));

        String compositor = leerTexto("Compositor: ");
        String album = leerTexto("Álbum (Enter si es sencillo): ");
        String caratula = leerTexto("Ruta de carátula (Enter para la predeterminada): ");

        return new CancionForm(
                nombre,
                fecha,
                precio,
                rutaAudio,
                genero,
                artista,
                tipoArtista,
                compositor,
                album,
                caratula
        );
    }

    public CambioContraseniaForm pedirCambioContrasenia() {

        mostrarTitulo("Cambiar contraseña");

        String actual = leerTexto("Contraseña actual: ");
        String nueva = leerTexto("Nueva contraseña: ");
        String confirmacion = leerTexto("Repita la nueva contraseña: ");

        return new CambioContraseniaForm(actual, nueva, confirmacion);
    }

    public void mostrarNacionalidades() {

        ArrayList<String> nacionalidades = Nacionalidad.nombres();

        for (int i = 0; i < nacionalidades.size(); i++) {
            System.out.println((i + 1) + ". " + nacionalidades.get(i));
        }
    }

    private String seleccionarNacionalidad(int indice) {

        ArrayList<String> nacionalidades = Nacionalidad.nombres();

        if (indice < 1 || indice > nacionalidades.size()) {
            return "";
        }

        return nacionalidades.get(indice - 1);
    }

    public void mostrarTiposArtista() {

        TipoArtista[] tipos = TipoArtista.values();

        for (int i = 0; i < tipos.length; i++) {
            System.out.println((i + 1) + ". " + tipos[i].getNombre());
        }
    }

    private String seleccionarTipoArtista(int indice) {

        TipoArtista[] tipos = TipoArtista.values();

        if (indice < 1 || indice > tipos.length) {
            return TipoArtista.SOLISTA.getNombre();
        }

        return tipos[indice - 1].getNombre();
    }

    public Cancion seleccionarCancion(ArrayList<Cancion> canciones,
                                      String mensaje) {

        if (canciones == null || canciones.isEmpty()) {
            mostrarMensaje("No hay canciones disponibles.");
            return null;
        }

        mostrarTitulo(mensaje);

        for (int i = 0; i < canciones.size(); i++) {

            Cancion cancion = canciones.get(i);

            System.out.println(
                    (i + 1)
                            + ". "
                            + cancion.getNombre()
                            + " - "
                            + (cancion.getArtista() == null
                            ? "Sin artista"
                            : cancion.getArtista().getNombre())
                            + " - $"
                            + String.format(Locale.US, "%.2f", cancion.getPrecio())
            );
        }

        while (true) {

            int indice = leerEntero("Número de canción: ") - 1;

            if (indice >= 0 && indice < canciones.size()) {
                return canciones.get(indice);
            }

            mostrarError("Selección inválida.");
        }
    }

    public ListaReproduccion seleccionarLista(
            ArrayList<ListaReproduccion> listas,
            String mensaje) {

        if (listas == null || listas.isEmpty()) {
            mostrarMensaje("No hay listas de reproducción.");
            return null;
        }

        mostrarTitulo(mensaje);

        for (int i = 0; i < listas.size(); i++) {

            ListaReproduccion lista = listas.get(i);

            System.out.println(
                    (i + 1)
                            + ". "
                            + lista.getNombre()
                            + " ("
                            + lista.getCanciones().size()
                            + " canciones)"
            );
        }

        while (true) {

            int indice = leerEntero("Número de lista: ") - 1;

            if (indice >= 0 && indice < listas.size()) {
                return listas.get(indice);
            }

            mostrarError("Selección inválida.");
        }
    }

    public Usuario seleccionarUsuario(ArrayList<Usuario> usuarios,
                                      String mensaje) {

        if (usuarios == null || usuarios.isEmpty()) {
            mostrarMensaje("No hay usuarios registrados.");
            return null;
        }

        mostrarTitulo(mensaje);

        for (int i = 0; i < usuarios.size(); i++) {

            Usuario usuario = usuarios.get(i);

            System.out.println(
                    (i + 1)
                            + ". "
                            + usuario.getNombreUsuario()
                            + " - "
                            + usuario.getNombreCompleto()
            );
        }

        while (true) {

            int indice = leerEntero("Número de usuario: ") - 1;

            if (indice >= 0 && indice < usuarios.size()) {
                return usuarios.get(indice);
            }

            mostrarError("Selección inválida.");
        }
    }

    public void mostrarCatalogo(ArrayList<Cancion> canciones) {

        if (canciones == null || canciones.isEmpty()) {
            mostrarMensaje("El catálogo está vacío.");
            return;
        }

        for (int i = 0; i < canciones.size(); i++) {

            Cancion cancion = canciones.get(i);

            System.out.println(
                    (i + 1)
                            + ". "
                            + cancion.getNombre()
                            + " | "
                            + (cancion.getArtista() == null
                            ? "Sin artista"
                            : cancion.getArtista().getNombre())
                            + " | "
                            + (cancion.getGenero() == null
                            ? "Sin género"
                            : cancion.getGenero().getNombre())
                            + " | $"
                            + String.format(Locale.US, "%.2f", cancion.getPrecio())
                            + " | "
                            + String.format(Locale.US, "%.1f", cancion.getCalificacion())
                            + " estrellas"
            );
        }
    }

    public void mostrarCanciones(ArrayList<Cancion> canciones) {

        if (canciones == null || canciones.isEmpty()) {
            mostrarMensaje("No se encontraron canciones.");
            return;
        }

        for (Cancion cancion : canciones) {
            System.out.println(cancion);
            System.out.println();
        }
    }

    public void mostrarCancion(Cancion cancion) {

        if (cancion == null) {
            mostrarMensaje("Canción no encontrada.");
            return;
        }

        System.out.println(cancion);
    }

    public void mostrarListas(ArrayList<ListaReproduccion> listas) {

        if (listas == null || listas.isEmpty()) {
            mostrarMensaje("No hay listas de reproducción.");
            return;
        }

        for (ListaReproduccion lista : listas) {
            mostrarLista(lista);
            System.out.println();
        }
    }

    public void mostrarLista(ListaReproduccion lista) {

        if (lista == null) {
            return;
        }

        System.out.println(lista);

        if (lista.getCanciones().isEmpty()) {
            System.out.println("Sin canciones.");
            return;
        }

        for (Cancion cancion : lista.getCanciones()) {
            System.out.println(" - " + cancion.getNombre());
        }
    }

    public void mostrarUsuarios(ArrayList<Usuario> usuarios) {

        if (usuarios == null || usuarios.isEmpty()) {
            mostrarMensaje("No hay usuarios registrados.");
            return;
        }

        for (Usuario usuario : usuarios) {
            System.out.println(usuario);
            System.out.println();
        }
    }

    public void mostrarColeccion(Coleccion coleccion) {

        if (coleccion == null || coleccion.getCanciones().isEmpty()) {
            mostrarMensaje("La colección está vacía.");
            return;
        }

        for (Cancion cancion : coleccion.getCanciones()) {
            System.out.println(
                    "- "
                            + cancion.getNombre()
                            + " | "
                            + (cancion.getArtista() == null
                            ? "Sin artista"
                            : cancion.getArtista().getNombre())
                            + " | "
                            + String.format(Locale.US, "%.1f", cancion.getCalificacion())
            );
        }
    }

    public void mostrarHistorial(HistorialMovimientos historial) {

        if (historial == null) {
            return;
        }

        mostrarTitulo("Historial de movimientos");

        System.out.println("Recargas:");

        if (historial.getRecargas().isEmpty()) {
            System.out.println("No hay recargas registradas.");
        } else {
            for (Recarga recarga : historial.getRecargas()) {
                System.out.println(recarga);
            }
        }

        System.out.println("\nCompras:");

        if (historial.getCompras().isEmpty()) {
            System.out.println("No hay compras registradas.");
        } else {
            for (Compra compra : historial.getCompras()) {
                System.out.println(compra);
            }
        }

        System.out.println(
                "\nSaldo actual: $"
                        + String.format(Locale.US, "%.2f", historial.getSaldo())
        );
    }

    public void mostrarCola(ColaReproduccion cola) {

        if (cola == null || cola.estaVacia()) {
            mostrarMensaje("La cola de reproducción está vacía.");
            return;
        }

        mostrarTitulo("Cola de reproducción");

        for (Reproducible elemento : cola.getElementos()) {
            System.out.println("- " + elemento.getNombre());
        }
    }

    public void mostrarTop3(ArrayList<Cancion> mejorCalificadas,
                            ArrayList<Cancion> masCompradas,
                            ArrayList<Cancion> masAgregadas) {

        mostrarTitulo("Top 3 mejor calificadas");
        mostrarTop3Canciones(mejorCalificadas);

        mostrarTitulo("Top 3 más compradas");
        mostrarTop3Canciones(masCompradas);

        mostrarTitulo("Top 3 más agregadas a listas");
        mostrarTop3Canciones(masAgregadas);
    }

    private void mostrarTop3Canciones(ArrayList<Cancion> canciones) {

        if (canciones == null || canciones.isEmpty()) {
            System.out.println("Sin datos.");
            return;
        }

        for (int i = 0; i < canciones.size(); i++) {

            Cancion cancion = canciones.get(i);

            System.out.println(
                    (i + 1)
                            + ". "
                            + cancion.getNombre()
                            + " | "
                            + String.format(Locale.US, "%.1f", cancion.getCalificacion())
                            + " | compras: "
                            + cancion.getVecesComprada()
                            + " | listas: "
                            + cancion.getVecesAgregadaAListas()
            );
        }
    }
}
