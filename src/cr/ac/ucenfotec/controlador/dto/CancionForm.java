package cr.ac.ucenfotec.controlador.dto;

import java.time.LocalDate;

public record CancionForm(String nombre,
                          LocalDate fechaLanzamiento,
                          double precio,
                          String rutaAudio,
                          String genero,
                          String nombreArtista,
                          String tipoArtista,
                          String nombreCompositor,
                          String nombreAlbum,
                          String rutaCaratula) {
}
