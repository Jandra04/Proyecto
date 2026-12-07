package cr.ac.ucenfotec.accesodatos.dto;

import java.time.LocalDate;

public record CalificacionRegistro(int id,
                                   int usuarioId,
                                   int cancionId,
                                   double valor,
                                   LocalDate fecha) {
}
