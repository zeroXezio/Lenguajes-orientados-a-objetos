package main;

import java.io.File;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.Clip;

public class Sonido {
    private Clip clip;

    public Sonido(String ruta){
        try {
            AudioInputStream audio = AudioSystem.getAudioInputStream(
                new File(ruta)
            );

            clip = AudioSystem.getClip();
            clip.open(audio);

            audio.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void reproducir() {
        if (clip != null) {
            if (clip.isRunning()) {
                clip.stop();
            }

            clip.setFramePosition(0);
            clip.start();
        }
    }

    public void reproducirEnBucle() {
        if (clip != null && !clip.isRunning()) {
            clip.setFramePosition(0);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }


    public void detener() {
        if (clip != null) {
            clip.stop();
        }
    }
}
