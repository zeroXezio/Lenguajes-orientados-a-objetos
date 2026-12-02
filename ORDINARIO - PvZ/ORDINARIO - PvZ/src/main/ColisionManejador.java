package main;

import java.awt.Rectangle;
import java.util.List;

import Entidades.Girasol;
import Entidades.Guisante;
import Entidades.Lanzaguisantes;
import Entidades.Papapum;
import Entidades.Planta;
import Entidades.Zombie;

public class ColisionManejador {
    private final SolManejador solManejador;
    private final MosaicoManejador mosaicoManejador;

    public ColisionManejador(SolManejador solManejador, MosaicoManejador mosaicoManejador) {
        this.solManejador = solManejador;
        this.mosaicoManejador = mosaicoManejador;
    }

    public void resolver(List<Planta> plantas, List<Zombie> zombies, List<Guisante> guisantes) {
        resolverPlantas(plantas, zombies, guisantes);
        resolverGuisantes(guisantes, zombies);
        resolverZombiesContraPlantas(plantas, zombies);
    }

    private void resolverPlantas(List<Planta> plantas, List<Zombie> zombies, List<Guisante> guisantes) {
        for (Planta planta : plantas) {
            if (!planta.isViva()) continue;

            if (planta instanceof Girasol) {
                Girasol girasol = (Girasol) planta;
                if (girasol.consumirSolGenerado()) {
                    solManejador.generarDesdeGirasol(girasol);
                }
            } else if (planta instanceof Lanzaguisantes) {
                Lanzaguisantes lanzaguisantes = (Lanzaguisantes) planta;
                if (hayZombieAdelante(lanzaguisantes, zombies)) {
                    Guisante guisante = lanzaguisantes.intentarDisparar();
                    if (guisante != null) {
                        guisantes.add(guisante);
                    }
                }
            } else if (planta instanceof Papapum) {
                Papapum papapum = (Papapum) planta;
                if (papapum.isArmada() && hayZombieTocando(papapum, zombies)) {
                    explotar(papapum, zombies);
                }
            }
        }
    }

    private boolean hayZombieAdelante(Planta planta, List<Zombie> zombies) {
        for (Zombie z : zombies) {
            if (z.isViva() && z.getFila() == planta.getFila()
                    && z.getX() + z.getAncho() > planta.getX()
                    && z.getX() < Juego.ANCHO) {
                return true;
            }
        }
        return false;
    }

    private boolean hayZombieTocando(Planta planta, List<Zombie> zombies) {
        for (Zombie z : zombies) {
            if (z.isViva() && z.getFila() == planta.getFila()
                    && z.getHitbox().intersects(planta.getHitbox())) {
                return true;
            }
        }
        return false;
    }

    private void explotar(Papapum papapum, List<Zombie> zombies) {
        int mosaicoX = mosaicoManejador.INICIO_X + papapum.getColumna() * mosaicoManejador.ANCHO_MOSAICO;
        int mosaicoY = mosaicoManejador.INICIO_Y + papapum.getFila() * mosaicoManejador.ALTO_MOSAICO;
        Rectangle area = new Rectangle(mosaicoX - mosaicoManejador.ANCHO_MOSAICO, mosaicoY,
                3 * mosaicoManejador.ANCHO_MOSAICO, mosaicoManejador.ALTO_MOSAICO);

        for (Zombie z : zombies) {
            if (z.isViva() && z.getFila() == papapum.getFila() && z.getHitbox().intersects(area)) {
                z.recibirDanio(papapum.getDanioExplosion());
            }
        }
        papapum.recibirDanio(papapum.getVida());
    }

    private void resolverGuisantes(List<Guisante> guisantes, List<Zombie> zombies) {
        for (Guisante guisante : guisantes) {
            if (!guisante.isViva()) continue;

            for (Zombie z : zombies) {
                if (z.isViva() && z.getFila() == guisante.getFila()
                        && z.getHitbox().intersects(guisante.getHitbox())) {
                    z.recibirDanio(guisante.getDanio());
                    guisante.setViva(false);
                    break;
                }
            }
        }
    }

    private void resolverZombiesContraPlantas(List<Planta> plantas, List<Zombie> zombies) {
        for (Zombie z : zombies) {
            if (!z.isViva() || z.isComiendo()) continue;

            for (Planta planta : plantas) {
                if (planta.isViva() && planta.getFila() == z.getFila()
                        && z.getHitbox().intersects(planta.getHitbox())) {
                    z.iniciarAtaque(planta);
                    break;
                }
            }
        }
    }
}
