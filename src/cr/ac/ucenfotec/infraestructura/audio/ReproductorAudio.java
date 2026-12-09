package cr.ac.ucenfotec.infraestructura.audio;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.File;
import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Reproductor de archivos WAV usando la API estándar de Java.
 */
public class ReproductorAudio {

    public void reproducirCompleto(String ruta) throws AudioException {

        Clip clip = abrir(ruta);

        try {

            CountDownLatch finalizado = new CountDownLatch(1);

            clip.addLineListener(evento -> {

                if (evento.getType() == LineEvent.Type.STOP) {
                    finalizado.countDown();
                }
            });

            clip.start();
            finalizado.await();
            clip.close();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
            clip.close();
            throw new AudioException("La reproducción fue interrumpida.", e);

        } catch (RuntimeException e) {

            clip.close();
            throw new AudioException("No se pudo reproducir el archivo de audio.", e);
        }
    }

    public void reproducirVistaPrevia(String ruta, int segundos)
            throws AudioException {

        Clip clip = abrir(ruta);

        try {

            long duracionMicros = clip.getMicrosecondLength();
            long vistaMicros = Math.min(
                    duracionMicros,
                    Math.max(1, segundos) * 1_000_000L
            );

            long inicioMaximo = Math.max(0, duracionMicros - vistaMicros);
            long inicio = inicioMaximo == 0
                    ? 0
                    : (long) (Math.random() * inicioMaximo);

            clip.setMicrosecondPosition(inicio);
            clip.start();

            TimeUnit.MICROSECONDS.sleep(vistaMicros);

            clip.stop();
            clip.close();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
            clip.stop();
            clip.close();
            throw new AudioException("La vista previa fue interrumpida.", e);

        } catch (RuntimeException e) {

            clip.stop();
            clip.close();
            throw new AudioException("No se pudo reproducir la vista previa.", e);
        }
    }

    private Clip abrir(String ruta) throws AudioException {

        if (ruta == null || ruta.isBlank()) {
            throw new AudioException("La canción no tiene ruta de audio.");
        }

        File archivo = new File(ruta);

        if (!archivo.exists()) {
            throw new AudioException(
                    "No existe el archivo de audio: " + archivo.getPath()
            );
        }

        try (AudioInputStream flujo = AudioSystem.getAudioInputStream(archivo)) {

            Clip clip = AudioSystem.getClip();
            clip.open(flujo);
            return clip;

        } catch (UnsupportedAudioFileException e) {
            throw new AudioException(
                    "Formato de audio no soportado. Use archivos WAV PCM.",
                    e
            );
        } catch (IOException e) {
            throw new AudioException(
                    "No se pudo leer el archivo de audio: " + archivo.getPath(),
                    e
            );
        } catch (LineUnavailableException e) {
            throw new AudioException(
                    "No hay una salida de audio disponible.",
                    e
            );
        }
    }
}
