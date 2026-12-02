package main;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;

import Entidades.Girasol;
import Entidades.Lanzaguisantes;
import Entidades.Nuez;
import Entidades.Papapum;
import Entidades.Planta;

public class Tienda {
    private static final int BARRA_X = 115;
    private static final int BARRA_Y = 4;
    private static final int TARJETA_X = 125;
    private static final int TARJETA_Y = 8;
    private static final int TARJETA_ANCHO = 62;
    private static final int TARJETA_ALTO = 84;
    private static final int SEPARACION = 8;

    private final Planta[] muestras = {
        new Lanzaguisantes(0, 0),
        new Girasol(0, 0),
        new Nuez(0, 0),
        new Papapum(0, 0)
    };
    private final long[] ultimaCompraMs = new long[muestras.length];
    private int seleccion = -1;

    public void actualizar() {

        for (Planta muestra : muestras) {
            muestra.actualizar();
        }
    }

    private int tarjetaX(int indice) {
        return TARJETA_X + indice * (TARJETA_ANCHO + SEPARACION);
    }

    private boolean enRecarga(int indice) {
        return System.currentTimeMillis() - ultimaCompraMs[indice] < muestras[indice].getTiempoRecargaMs();
    }

    private double fraccionRecarga(int indice) {
        long transcurrido = System.currentTimeMillis() - ultimaCompraMs[indice];
        double fraccion = 1.0 - (double) transcurrido / muestras[indice].getTiempoRecargaMs();
        return Math.max(0, Math.min(1, fraccion));
    }

    public boolean procesarClicTarjeta(int x, int y, SolManejador soles) {
        for (int i = 0; i < muestras.length; i++) {
            Rectangle tarjeta = new Rectangle(tarjetaX(i), TARJETA_Y, TARJETA_ANCHO, TARJETA_ALTO);
            if (tarjeta.contains(x, y)) {
                if (seleccion == i) {
                    seleccion = -1;
                } else if (!enRecarga(i) && soles.puedePagar(muestras[i].getCostoSoles())) {
                    seleccion = i;
                }
                return true;
            }
        }
        return false;
    }

    public Planta intentarPlantar(int fila, int columna, SolManejador soles, MosaicoManejador mosaico) {
        if (seleccion < 0) return null;
        if (!mosaico.estaLibre(fila, columna)) return null;
        if (enRecarga(seleccion)) return null;
        if (!soles.gastar(muestras[seleccion].getCostoSoles())) return null;

        Planta nueva = crearPlanta(seleccion, fila, columna);
        mosaico.ocuparMosaico(fila, columna);
        ultimaCompraMs[seleccion] = System.currentTimeMillis();
        seleccion = -1;
        return nueva;
    }

    private Planta crearPlanta(int indice, int fila, int columna) {
        switch (indice) {
            case 0:  return new Lanzaguisantes(fila, columna);
            case 1:  return new Girasol(fila, columna);
            case 2:  return new Nuez(fila, columna);
            default: return new Papapum(fila, columna);
        }
    }

    public void cancelarSeleccion() {
        seleccion = -1;
    }

    public boolean haySeleccion() {
        return seleccion >= 0;
    }

    public void dibujar(Graphics2D g2, SolManejador soles) {
        int anchoBarra = muestras.length * (TARJETA_ANCHO + SEPARACION) + 12;
        g2.setColor(new Color(60, 35, 15));
        g2.fillRoundRect(BARRA_X, BARRA_Y, anchoBarra, 92, 14, 14);

        g2.setFont(new Font("Arial", Font.BOLD, 14));
        FontMetrics fm = g2.getFontMetrics();

        for (int i = 0; i < muestras.length; i++) {
            int x = tarjetaX(i);
            Planta muestra = muestras[i];
            boolean costeable = soles.puedePagar(muestra.getCostoSoles());

            g2.setColor(new Color(240, 225, 170));
            g2.fillRoundRect(x, TARJETA_Y, TARJETA_ANCHO, TARJETA_ALTO, 8, 8);

            AffineTransform original = g2.getTransform();
            muestra.setX(0);
            muestra.setY(0);
            g2.translate(x + 12, TARJETA_Y + 6);
            g2.scale(0.6, 0.6);
            muestra.dibujar(g2);
            g2.setTransform(original);

            String costo = String.valueOf(muestra.getCostoSoles());
            g2.setColor(costeable ? Color.BLACK : new Color(170, 0, 0));
            g2.drawString(costo, x + (TARJETA_ANCHO - fm.stringWidth(costo)) / 2, TARJETA_Y + TARJETA_ALTO - 8);

            if (enRecarga(i)) {
                int cubierto = (int) (TARJETA_ALTO * fraccionRecarga(i));
                g2.setColor(new Color(0, 0, 0, 150));
                g2.fillRoundRect(x, TARJETA_Y, TARJETA_ANCHO, cubierto, 8, 8);
            } else if (!costeable) {
                g2.setColor(new Color(90, 90, 90, 120));
                g2.fillRoundRect(x, TARJETA_Y, TARJETA_ANCHO, TARJETA_ALTO, 8, 8);
            }

            if (i == seleccion) {
                g2.setColor(Color.YELLOW);
                g2.setStroke(new BasicStroke(3f));
                g2.drawRoundRect(x, TARJETA_Y, TARJETA_ANCHO, TARJETA_ALTO, 8, 8);
                g2.setStroke(new BasicStroke(1f));
            }
        }
    }

    public void dibujarVistaPrevia(Graphics2D g2, int mouseX, int mouseY, MosaicoManejador mosaico) {
        if (seleccion < 0 || !mosaico.esDentroDelLawn(mouseX, mouseY)) return;

        int fila = mosaico.obtenerFila(mouseY);
        int columna = mosaico.obtenerColumna(mouseX);
        int mosaicoX = mosaico.INICIO_X + columna * mosaico.ANCHO_MOSAICO;
        int mosaicoY = mosaico.INICIO_Y + fila * mosaico.ALTO_MOSAICO;
        boolean libre = mosaico.estaLibre(fila, columna);

        g2.setColor(libre ? new Color(255, 255, 255, 80) : new Color(255, 0, 0, 90));
        g2.fillRect(mosaicoX, mosaicoY, mosaico.ANCHO_MOSAICO, mosaico.ALTO_MOSAICO);

        if (libre) {
            Composite anterior = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
            Planta muestra = muestras[seleccion];
            muestra.setX(mosaicoX + 10);
            muestra.setY(mosaicoY + 10);
            muestra.dibujar(g2);
            g2.setComposite(anterior);
        }
    }
}
