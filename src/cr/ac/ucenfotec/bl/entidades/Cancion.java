package cr.ac.ucenfotec.bl.entidades;

import cr.ac.ucenfotec.bl.interfaces.Reproducible;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Objects;

public class Cancion implements Reproducible {

    // Atributos
    private int id;
    private String nombre;
    private LocalDate fechaLanzamiento;
    private double precio;
    private String rutaAudio;

    // Datos relacionados con la canción
    private Genero genero;
    private Artista artista;
    private Compositor compositor;
    private Album album;
    private Calificacion registroCalificaciones;

    // Datos para los Top 3
    private int vecesComprada;
    private int vecesAgregadaAListas;

    // Constructores
    public Cancion(String nombre,
                   LocalDate fechaLanzamiento,
                   double precio,
                   String rutaAudio,
                   Genero genero,
                   Artista artista,
                   Compositor compositor,
                   Album album) {

        this(0, nombre, fechaLanzamiento, precio, rutaAudio,
                genero, artista, compositor, album);
    }

    public Cancion(int id,
                   String nombre,
                   LocalDate fechaLanzamiento,
                   double precio,
                   String rutaAudio,
                   Genero genero,
                   Artista artista,
                   Compositor compositor,
                   Album album) {

        this.id = id;
        this.nombre = nombre;
        this.fechaLanzamiento = fechaLanzamiento;
        this.precio = precio;
        this.rutaAudio = rutaAudio;
        this.genero = genero;
        this.artista = artista;
        this.compositor = compositor;
        this.album = album;
        this.registroCalificaciones = new Calificacion();
        this.vecesComprada = 0;
        this.vecesAgregadaAListas = 0;
    }

    // Getters
    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public LocalDate getFechaLanzamiento() {
        return fechaLanzamiento;
    }

    public double getPrecio() {
        return precio;
    }

    public String getRutaAudio() {
        return rutaAudio;
    }

    public Genero getGenero() {
        return genero;
    }

    public Artista getArtista() {
        return artista;
    }

    public Compositor getCompositor() {
        return compositor;
    }

    public Album getAlbum() {
        return album;
    }

    public String getCaratula() {

        if (album == null) {
            return Album.RUTA_CARATULA_POR_DEFECTO;
        }

        return album.getRutaCaratulaEfectiva();
    }

    public Calificacion getRegistroCalificaciones() {
        return registroCalificaciones;
    }

    public double getCalificacion() {
        return registroCalificaciones.getPromedio();
    }

    public int getCantidadCalificaciones() {
        return registroCalificaciones.getCantidad();
    }

    public int getVecesComprada() {
        return vecesComprada;
    }

    public int getVecesAgregadaAListas() {
        return vecesAgregadaAListas;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setFechaLanzamiento(LocalDate fechaLanzamiento) {
        this.fechaLanzamiento = fechaLanzamiento;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public void setRutaAudio(String rutaAudio) {
        this.rutaAudio = rutaAudio;
    }

    public void setGenero(Genero genero) {
        this.genero = genero;
    }

    public void setArtista(Artista artista) {
        this.artista = artista;
    }

    public void setCompositor(Compositor compositor) {
        this.compositor = compositor;
    }

    public void setAlbum(Album album) {
        this.album = album;
    }

    public void setVecesComprada(int vecesComprada) {
        this.vecesComprada = vecesComprada;
    }

    public void setVecesAgregadaAListas(int vecesAgregadaAListas) {
        this.vecesAgregadaAListas = vecesAgregadaAListas;
    }

    // Agrega o actualiza la calificación de un usuario
    public boolean calificar(Usuario usuario, double valor) {
        return registroCalificaciones.agregar(usuario, valor);
    }

    // Registra una compra de la canción
    public void registrarCompra() {
        vecesComprada++;
    }

    // Registra que la canción fue agregada a una lista
    public void registrarAgregadaALista() {
        vecesAgregadaAListas++;
    }

    // Registra que la canción fue eliminada de una lista
    public void registrarEliminadaDeLista() {

        if (vecesAgregadaAListas > 0) {
            vecesAgregadaAListas--;
        }
    }

    @Override
    public ArrayList<Cancion> obtenerCanciones() {

        ArrayList<Cancion> canciones = new ArrayList<>();
        canciones.add(this);

        return canciones;
    }

    // Muestra la información de la canción
    @Override
    public String toString() {

        return "Canción"
                + "\nNombre: " + nombre
                + "\nFecha de lanzamiento: " + fechaLanzamiento
                + "\nCalificación: "
                + String.format(Locale.US, "%.1f", getCalificacion())
                + "\nPrecio: $"
                + String.format(Locale.US, "%.2f", precio)
                + "\nGénero: " + (genero == null ? "Sin género" : genero.getNombre())
                + "\nArtista: " + (artista == null ? "Sin artista" : artista.getNombre())
                + "\nCompositor: " + (compositor == null ? "Sin compositor" : compositor.getNombre())
                + "\nÁlbum: " + (album == null ? "Sencillo" : album.getNombre())
                + "\nCarátula: " + getCaratula();
    }

    @Override
    public boolean equals(Object objeto) {

        if (this == objeto) {
            return true;
        }

        if (!(objeto instanceof Cancion)) {
            return false;
        }

        Cancion otra = (Cancion) objeto;

        if (id > 0 && otra.id > 0) {
            return id == otra.id;
        }

        return nombre != null
                && nombre.equalsIgnoreCase(otra.nombre)
                && artista != null
                && artista.equals(otra.artista);
    }

    @Override
    public int hashCode() {

        if (id > 0) {
            return Objects.hash(id);
        }

        return Objects.hash(
                nombre == null ? null : nombre.toLowerCase(),
                artista
        );
    }
}
