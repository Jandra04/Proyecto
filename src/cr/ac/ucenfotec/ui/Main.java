package cr.ac.ucenfotec.ui;

import cr.ac.ucenfotec.accesodatos.Persistencia;
import cr.ac.ucenfotec.accesodatos.excepciones.PersistenciaException;
import cr.ac.ucenfotec.controlador.ControladorAplicacion;

public class Main {

    public static void main(String[] args) {

        VistaConsola vista = new VistaConsola();

        try {

            ControladorAplicacion controlador =
                    new ControladorAplicacion(vista, new Persistencia());

            controlador.iniciar();

        } catch (PersistenciaException e) {

            vista.mostrarError(
                    "No se pudo iniciar la aplicación: " + e.getMessage()
            );

        } finally {

            vista.cerrar();
        }
    }
}
