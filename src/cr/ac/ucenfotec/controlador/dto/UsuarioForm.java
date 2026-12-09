package cr.ac.ucenfotec.controlador.dto;

import java.time.LocalDate;

public record UsuarioForm(String correoElectronico,
                          String nombreUsuario,
                          String contrasenia,
                          String confirmacion,
                          String nombreCompleto,
                          LocalDate fechaNacimiento,
                          String nacionalidad,
                          String cedula,
                          String avatar) {
}
