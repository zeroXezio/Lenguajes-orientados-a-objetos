package main;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

import Entidades.Girasol;
import Entidades.Sol;

public class SolManejador {
    private static final int SOLES_INICIALES = 50;
    private static final long PRIMER_SOL_CIELO_MS = 6000;
    private static final long CIELO_MIN_MS = 7000;
    private static final long CIELO_MAX_MS = 11000;
    private static final double VELOCIDAD_CAIDA_CIELO = 1.2;
    private static final double VELOCIDAD_CAIDA_GIRASOL = 1.6;

    private final MosaicoManejador mosaico;

    private final List<Sol> soles = new CopyOnWriteArrayList<>();
    private final Random random = new Random();

    private int contador = SOLES_INICIALES;
    private long proximoSolCieloMs;

    Sonido sonidoRecogerSol;

    public SolManejador(MosaicoManejador mosaico) {
        this.mosaico = mosaico;
        this.proximoSolCieloMs = System.currentTimeMillis() + PRIMER_SOL_CIELO_MS;
        sonidoRecogerSol = new Sonido("src/Assets/recogerSol.wav");
    }

    public void actualizar() {
        long ahora = System.currentTimeMillis();

        if (ahora >= proximoSolCieloMs) {
            generarDelCielo();
            proximoSolCieloMs = ahora + CIELO_MIN_MS + random.nextInt((int) (CIELO_MAX_MS - CIELO_MIN_MS));
        }

        for (Sol sol : soles) {
            sol.actualizar();
            if (!sol.isViva()) {
                if (sol.isLlegoAlContador()) {
                    agregar(sol.getValor());
                }
                soles.remove(sol);
            }
        }
    }

    private void generarDelCielo() {
        int anchoCesped = mosaico.COLUMNAS * mosaico.ANCHO_MOSAICO;
        int altoCesped = mosaico.FILAS * mosaico.ALTO_MOSAICO;

        int x = mosaico.INICIO_X + random.nextInt(anchoCesped - 40);
        int yObjetivo = mosaico.INICIO_Y + 20 + random.nextInt(altoCesped - 80);
        soles.add(new Sol(x, -40, yObjetivo, VELOCIDAD_CAIDA_CIELO));
    }

    public void generarDesdeGirasol(Girasol girasol) {
        int x = girasol.getX() + girasol.getAncho() / 2 - 20 + random.nextInt(31) - 15;
        int y = girasol.getY();
        soles.add(new Sol(x, y, y + 40, VELOCIDAD_CAIDA_GIRASOL));
    }

    public boolean procesarClic(int x, int y) {
        for (int i = soles.size() - 1; i >= 0; i--) {
            Sol sol = soles.get(i);
            if (sol.contiene(x, y)) {
                sol.recolectar();
                sonidoRecogerSol.reproducir();
                return true;
            }
        }
        return false;
    }

    public synchronized int getSoles() {
        return contador;
    }

    public synchronized void agregar(int cantidad) {
        contador += cantidad;
    }

    public synchronized boolean puedePagar(int costo) {
        return contador >= costo;
    }

    public synchronized boolean gastar(int costo) {
        if (contador < costo) return false;
        contador -= costo;
        return true;
    }

    public void dibujar(Graphics2D g2) {
        for (Sol sol : soles) {
            sol.dibujar(g2);
        }
    }

    public void dibujarContador(Graphics2D g2) {
        g2.setColor(new Color(60, 35, 15));
        g2.fillRoundRect(15, 8, 90, 84, 14, 14);
        g2.setColor(new Color(240, 220, 160));
        g2.fillRoundRect(21, 14, 78, 72, 10, 10);

        int ix = Sol.DESTINO_X, iy = Sol.DESTINO_Y;
        g2.setColor(new Color(255, 170, 0));
        g2.setStroke(new BasicStroke(2f));
        for (int i = 0; i < 8; i++) {
            double ang = i * Math.PI / 4;
            g2.drawLine(ix + 20 + (int) (Math.cos(ang) * 17), iy + 20 + (int) (Math.sin(ang) * 17),
                        ix + 20 + (int) (Math.cos(ang) * 23), iy + 20 + (int) (Math.sin(ang) * 23));
        }
        g2.setStroke(new BasicStroke(1f));
        g2.setColor(new Color(255, 230, 50));
        g2.fillOval(ix + 4, iy + 4, 32, 32);
        g2.setColor(new Color(230, 150, 0));
        g2.drawOval(ix + 4, iy + 4, 32, 32);

        g2.setFont(new Font("Arial", Font.BOLD, 22));
        FontMetrics fm = g2.getFontMetrics();
        String texto = String.valueOf(getSoles());
        g2.setColor(Color.BLACK);
        g2.drawString(texto, 60 - fm.stringWidth(texto) / 2, 80);
    }
}
