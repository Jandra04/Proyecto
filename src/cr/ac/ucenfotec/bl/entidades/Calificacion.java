package cr.ac.ucenfotec.bl.entidades;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Registro de calificaciones de una canción.
 * Cada usuario puede tener una sola calificación vigente por canción.
 */
public class Calificacion {

    // Atributos
    private Map<Usuario, Double> valores;

    // Constructor
    public Calificacion() {
        this.valores = new LinkedHashMap<>();
    }

    // Getters
    public Map<Usuario, Double> getValores() {
        return valores;
    }

    public int getCantidad() {
        return valores.size();
    }

    public double getPromedio() {

        if (valores.isEmpty()) {
            return 0.0;
        }

        double suma = 0.0;

        for (double valor : valores.values()) {
            suma += valor;
        }

        return suma / valores.size();
    }

    public Double getValor(Usuario usuario) {
        return valores.get(usuario);
    }

    // Agrega o actualiza la calificación de un usuario
    public boolean agregar(Usuario usuario, double valor) {

        if (usuario == null) {
            return false;
        }

        double redondeado = Math.rint(valor * 10) / 10.0;

        if (valor < 0.0
                || valor > 5.0
                || Math.abs(redondeado - valor) > 0.000001) {

            System.out.println(
                    "La calificación debe estar entre 0.0 y 5.0 y tener máximo un decimal."
            );

            return false;
        }

        valores.put(usuario, valor);

        return true;
    }

    // Verifica si existen calificaciones
    public boolean hayCalificaciones() {
        return !valores.isEmpty();
    }

    // Muestra el promedio y la cantidad de calificaciones
    @Override
    public String toString() {

        if (!hayCalificaciones()) {
            return "La canción todavía no tiene calificaciones.";
        }

        return "La canción tiene una calificación promedio de "
                + String.format("%.1f", getPromedio())
                + " basada en "
                + getCantidad()
                + " calificaciones.";
    }
}
