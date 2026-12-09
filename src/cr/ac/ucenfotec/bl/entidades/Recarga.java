package cr.ac.ucenfotec.bl.entidades;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Objects;

public class Recarga {

    // Atributos
    private int id;
    private double monto;
    private LocalDate fecha;
    private TipoRecarga tipo;

    // Constructores
    public Recarga(double monto) {
        this(0, monto, LocalDate.now(), TipoRecarga.RECARGA);
    }

    public Recarga(double monto, TipoRecarga tipo) {
        this(0, monto, LocalDate.now(), tipo);
    }

    public Recarga(int id,
                   double monto,
                   LocalDate fecha,
                   TipoRecarga tipo) {

        this.id = id;
        this.monto = monto;
        this.fecha = fecha == null ? LocalDate.now() : fecha;
        this.tipo = tipo == null ? TipoRecarga.RECARGA : tipo;
    }

    // Getters
    public int getId() {
        return id;
    }

    public double getMonto() {
        return monto;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public TipoRecarga getTipo() {
        return tipo;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setMonto(double monto) {
        this.monto = monto;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public void setTipo(TipoRecarga tipo) {
        this.tipo = tipo;
    }

    // Muestra la información de la recarga
    @Override
    public String toString() {

        return tipo
                + ": $"
                + String.format(Locale.US, "%.2f", monto)
                + " el "
                + fecha
                + ".";
    }

    @Override
    public boolean equals(Object objeto) {

        if (this == objeto) {
            return true;
        }

        if (!(objeto instanceof Recarga)) {
            return false;
        }

        Recarga otra = (Recarga) objeto;

        return id > 0 && otra.id > 0 && id == otra.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
