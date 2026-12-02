package main;

import java.awt.Graphics2D;
import java.util.List;

import Entidades.Cortacesped;
import Entidades.Zombie;

public class CortacespedManejador {
    private static final int DANIO_MORTAL = 99999;

    private static final int LIMITE_DERROTA_X = 150;

    private final Cortacesped[] cortacespedes;

    public CortacespedManejador(int filas) {
        cortacespedes = new Cortacesped[filas];
        for (int fila = 0; fila < filas; fila++) {
            cortacespedes[fila] = new Cortacesped(fila);
        }
    }

    public void actualizar(List<Zombie> zombies) {
        for (Cortacesped c : cortacespedes) {
            if (!c.isViva()) continue;

            if (!c.isActivo()) {
                for (Zombie z : zombies) {
                    if (z.isViva() && z.getFila() == c.getFila()
                            && z.getHitbox().intersects(c.getHitbox())) {
                        c.activar();
                        break;
                    }
                }
            }

            if (c.isActivo()) {
                c.actualizar();
                for (Zombie z : zombies) {
                    if (z.isViva() && z.getFila() == c.getFila()
                            && z.getHitbox().intersects(c.getHitbox())) {
                        z.recibirDanio(DANIO_MORTAL);
                    }
                }
            }
        }
    }

    public boolean hayDerrota(List<Zombie> zombies) {
        for (Zombie z : zombies) {
            if (z.isViva() && z.getX() <= LIMITE_DERROTA_X) {
                return true;
            }
        }
        return false;
    }

    public void dibujar(Graphics2D g2) {
        for (Cortacesped c : cortacespedes) {
            c.dibujar(g2);
        }
    }
}
