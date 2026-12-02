package main;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.List;
import java.util.Random;

import Entidades.Zombie;
import Entidades.ZombieCono;
import Entidades.ZombieCubeta;
import Entidades.ZombieNormal;

public class OleadaManejador {
    private static final long RETRASO_INICIAL_MS = 20000;
    private static final long PAUSA_ENTRE_OLEADAS_MS = 15000;
    private static final long AVISO_OLEADA_MS = 3000;

    private static final int[][] OLEADAS = {
        {0, 0, 0, 0, 0},
        {0, 0, 1, 0, 1, 0, 0},
        {0, 1, 0, 1, 0, 2, 0, 1, 2},
        {0, 1, 2, 0, 1, 2, 1, 2, 0, 1, 2, 2}
    };

    private static final long[] INTERVALOS_MS = {5000, 4000, 3200, 2500};

    private final int filas;
    private final Random random = new Random();

    private int oleadaActual = -1;
    private int zombiesLanzados = 0;
    private boolean oleadaEnCurso = false;
    private boolean terminado = false;
    private long proximoEventoMs;
    private long avisoHastaMs = 0;

    Sonido sonidoOleada;

    public OleadaManejador(int filas) {
        this.filas = filas;
        this.proximoEventoMs = System.currentTimeMillis() + RETRASO_INICIAL_MS;
        
        sonidoOleada = new Sonido("src/Assets/oleada.wav");
    }

    public void actualizar(List<Zombie> zombies) {
        if (terminado) return;
        long ahora = System.currentTimeMillis();

        if (!oleadaEnCurso) {
            if (ahora >= proximoEventoMs) {
                iniciarOleada();
            }
            return;
        }

        if (zombiesLanzados < OLEADAS[oleadaActual].length) {

            if (ahora >= proximoEventoMs) {
                zombies.add(crearZombie(OLEADAS[oleadaActual][zombiesLanzados]));
                zombiesLanzados++;
                proximoEventoMs = ahora + INTERVALOS_MS[oleadaActual];
            }
        } else if (contarVivos(zombies) == 0) {

            oleadaEnCurso = false;
            if (oleadaActual == OLEADAS.length - 1) {
                terminado = true;
            } else {
                proximoEventoMs = ahora + PAUSA_ENTRE_OLEADAS_MS;
            }
        }
    }

    public void iniciarOleada() {
        long ahora = System.currentTimeMillis();
        oleadaActual++;
        zombiesLanzados = 0;
        oleadaEnCurso = true;
        proximoEventoMs = ahora;
        avisoHastaMs = ahora + AVISO_OLEADA_MS;

        sonidoOleada.reproducir();
    }

    private Zombie crearZombie(int tipo) {
        int fila = random.nextInt(filas);
        switch (tipo) {
            case 1:  return new ZombieCono(fila);
            case 2:  return new ZombieCubeta(fila);
            default: return new ZombieNormal(fila);
        }
    }

    private int contarVivos(List<Zombie> zombies) {
        int vivos = 0;
        for (Zombie z : zombies) {
            if (z.isViva()) vivos++;
        }
        return vivos;
    }

    public boolean isVictoria() {
        return terminado;
    }

    public int getNumeroOleada() {
        return Math.max(oleadaActual + 1, 0);
    }

    public int getTotalOleadas() {
        return OLEADAS.length;
    }

    public void dibujar(Graphics2D g2) {
        long ahora = System.currentTimeMillis();
        g2.setFont(new Font("Arial", Font.BOLD, 18));
        g2.setColor(Color.WHITE);

        String estado;
        if (oleadaActual < 0) {
            long segundos = Math.max(0, (proximoEventoMs - ahora + 999) / 1000);
            estado = "Prepárate: primera oleada en " + segundos + " s";
        } else {
            estado = "Oleada " + getNumeroOleada() + " / " + getTotalOleadas();
        }
        Juego.dibujarTextoCentrado(g2, estado, Juego.ANCHO - 170, 32);

        if (ahora < avisoHastaMs) {
            String aviso = (oleadaActual == OLEADAS.length - 1)
                    ? "¡Última oleada!"
                    : "¡Oleada " + getNumeroOleada() + " de " + getTotalOleadas() + "!";
            g2.setFont(new Font("Arial", Font.BOLD, 48));
            g2.setColor(new Color(0, 0, 0, 160));
            Juego.dibujarTextoCentrado(g2, aviso, Juego.ANCHO / 2 + 3, 303);
            g2.setColor(new Color(255, 80, 60));
            Juego.dibujarTextoCentrado(g2, aviso, Juego.ANCHO / 2, 300);
        }
    }
}
