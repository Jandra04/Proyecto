package cr.ac.ucenfotec.bl.entidades;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Objects;

public class Compra {

    // Atributos
    private int id;
    private Usuario usuario;
    private Cancion cancion;
    private double precio;
    private LocalDate fecha;

    // Constructores
    public Compra(Usuario usuario,
                  Cancion cancion,
                  double precio) {

        this(0, usuario, cancion, precio, LocalDate.now());
    }

    public Compra(int id,
                  Usuario usuario,
                  Cancion cancion,
                  double precio,
                  LocalDate fecha) {

        this.id = id;
        this.usuario = usuario;
        this.cancion = cancion;
        this.precio = precio;
        this.fecha = fecha == null ? LocalDate.now() : fecha;
    }

    // Getters
    public int getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Cancion getCancion() {
        return cancion;
    }

    public double getPrecio() {
        return precio;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public void setCancion(Cancion cancion) {
        this.cancion = cancion;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    // Muestra la información de la compra
    @Override
    public String toString() {

        return usuario.getNombreUsuario()
                + " compró la canción "
                + cancion.getNombre()
                + " por $"
                + String.format(Locale.US, "%.2f", precio)
                + " el "
                + fecha
                + ".";
    }

    @Override
    public boolean equals(Object objeto) {

        if (this == objeto) {
            return true;
        }

        if (!(objeto instanceof Compra)) {
            return false;
        }

        Compra otra = (Compra) objeto;

        return id > 0 && otra.id > 0 && id == otra.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
