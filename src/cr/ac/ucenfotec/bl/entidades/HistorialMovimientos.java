package cr.ac.ucenfotec.bl.entidades;

import cr.ac.ucenfotec.bl.excepciones.SaldoInsuficienteException;

import java.util.ArrayList;
import java.util.Locale;

public class HistorialMovimientos {

    public static final double BONO_BIENVENIDA = 4.99;

    // Atributos
    private ArrayList<Recarga> recargas;
    private ArrayList<Compra> compras;
    private double saldo;

    // Constructores
    public HistorialMovimientos() {
        this(0.0);
    }

    public HistorialMovimientos(double saldoInicial) {
        this.recargas = new ArrayList<>();
        this.compras = new ArrayList<>();
        this.saldo = saldoInicial;
    }

    // Getters
    public ArrayList<Recarga> getRecargas() {
        return recargas;
    }

    public ArrayList<Compra> getCompras() {
        return compras;
    }

    public double getSaldo() {
        return saldo;
    }

    // Setters para hidratación desde la base de datos
    public void setSaldo(double saldo) {
        this.saldo = saldo;
    }

    // Registra una recarga
    public void registrarRecarga(double monto) {
        registrarRecarga(monto, TipoRecarga.RECARGA);
    }

    // Registra una recarga o bono
    public void registrarRecarga(double monto, TipoRecarga tipo) {

        if (monto <= 0) {
            throw new IllegalArgumentException(
                    "El monto de la recarga debe ser mayor que cero."
            );
        }

        Recarga recarga = new Recarga(monto, tipo);

        recargas.add(recarga);
        saldo += monto;
    }

    // Otorga el bono de bienvenida una sola vez
    public void registrarBonoBienvenida() {

        for (Recarga recarga : recargas) {

            if (recarga.getTipo() == TipoRecarga.BONO_BIENVENIDA) {
                return;
            }
        }

        registrarRecarga(BONO_BIENVENIDA, TipoRecarga.BONO_BIENVENIDA);
    }

    // Registra una compra
    public void registrarCompra(Usuario usuario,
                                Cancion cancion,
                                double monto)
            throws SaldoInsuficienteException {

        if (monto <= 0) {
            throw new IllegalArgumentException(
                    "El monto de la compra debe ser mayor que cero."
            );
        }

        if (saldo < monto) {
            throw new SaldoInsuficienteException(
                    "El usuario no tiene saldo suficiente."
            );
        }

        Compra compra = new Compra(usuario, cancion, monto);

        compras.add(compra);
        saldo -= monto;
    }

    // Carga una recarga ya persistida
    public void agregarRecargaPersistida(Recarga recarga) {

        if (recarga != null) {
            recargas.add(recarga);
        }
    }

    // Carga una compra ya persistida
    public void agregarCompraPersistida(Compra compra) {

        if (compra != null) {
            compras.add(compra);
        }
    }

    // Muestra las recargas y compras realizadas
    public void mostrarHistorial() {

        System.out.println("Recargas:");

        if (recargas.isEmpty()) {
            System.out.println("No hay recargas registradas.");
        } else {

            for (Recarga recarga : recargas) {
                System.out.println(recarga);
            }
        }

        System.out.println("Compras:");

        if (compras.isEmpty()) {
            System.out.println("No hay compras registradas.");
        } else {

            for (Compra compra : compras) {
                System.out.println(compra);
            }
        }

        System.out.println(
                "Saldo actual: $"
                        + String.format(Locale.US, "%.2f", saldo)
        );
    }

    // Muestra la información principal del historial
    @Override
    public String toString() {

        return "Historial con "
                + recargas.size()
                + " recargas y "
                + compras.size()
                + " compras. Saldo actual: $"
                + String.format(Locale.US, "%.2f", saldo);
    }
}
