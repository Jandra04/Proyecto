package cr.ac.ucenfotec.accesodatos.dto;

import java.time.LocalDate;

public record CompraRegistro(int id,
                             int usuarioId,
                             int cancionId,
                             double precio,
                             LocalDate fecha) {
}
