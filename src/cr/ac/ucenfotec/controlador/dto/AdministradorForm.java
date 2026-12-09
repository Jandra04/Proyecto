package cr.ac.ucenfotec.controlador.dto;

public record AdministradorForm(String correoElectronico,
                                String nombreUsuario,
                                String contrasenia,
                                String confirmacion) {
}
