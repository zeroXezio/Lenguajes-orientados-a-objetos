package Entidades;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Stroke;

public class Sol extends Entidad {
    public static final int VALOR_POR_DEFECTO = 25;

    public static final int DESTINO_X = 40;
    public static final int DESTINO_Y = 12;

    private static final long VIDA_EN_SUELO_MS = 8000;
    private static final long PARPADEO_FINAL_MS = 2000;
    private static final double VELOCIDAD_VUELO = 14;

    private final int valor;
    private final int yObjetivo;
    private final double velocidadCaida;
    private double posX;
    private double posY;
    private boolean aterrizado;
    private boolean recolectado;
    private boolean llegoAlContador;
    private long tiempoAterrizajeMs;

    public Sol(int x, int yInicial, int yObjetivo, double velocidadCaida) {
        super(x, yInicial, 40, 40, -1, 1);
        this.valor = VALOR_POR_DEFECTO;
        this.yObjetivo = yObjetivo;
        this.velocidadCaida = velocidadCaida;
        this.posX = x;
        this.posY = yInicial;
        this.aterrizado = false;
        this.recolectado = false;
        this.llegoAlContador = false;
        if (yInicial >= yObjetivo) {
            aterrizar();
        }
    }

    private void aterrizar() {
        this.aterrizado = true;
        this.tiempoAterrizajeMs = System.currentTimeMillis();
    }

    @Override
    public void actualizar() {
        if (!isViva()) return;

        if (recolectado) {
            volarAlContador();
            return;
        }

        if (!aterrizado) {
            posY += velocidadCaida;
            if (posY >= yObjetivo) {
                posY = yObjetivo;
                aterrizar();
            }
            setY((int) posY);
        } else if (System.currentTimeMillis() - tiempoAterrizajeMs >= VIDA_EN_SUELO_MS) {
            setViva(false);
        }
    }

    private void volarAlContador() {
        double dx = DESTINO_X - posX;
        double dy = DESTINO_Y - posY;
        double distancia = Math.sqrt(dx * dx + dy * dy);

        if (distancia <= VELOCIDAD_VUELO) {
            posX = DESTINO_X;
            posY = DESTINO_Y;
            setX(DESTINO_X);
            setY(DESTINO_Y);
            llegoAlContador = true;
            setViva(false);
        } else {
            posX += (dx / distancia) * VELOCIDAD_VUELO;
            posY += (dy / distancia) * VELOCIDAD_VUELO;
            setX((int) posX);
            setY((int) posY);
        }
    }

    public void recolectar() {
        if (isViva() && !recolectado) {
            recolectado = true;
        }
    }

    public boolean contiene(int px, int py) {
        if (!isViva() || recolectado) return false;
        return new Rectangle(getX() - 10, getY() - 10, getAncho() + 20, getAlto() + 20).contains(px, py);
    }

    @Override
    public void dibujar(Graphics2D g2) {
        if (!isViva()) return;

        if (aterrizado && !recolectado) {
            long restante = VIDA_EN_SUELO_MS - (System.currentTimeMillis() - tiempoAterrizajeMs);
            if (restante < PARPADEO_FINAL_MS && (restante / 150) % 2 == 0) {
                return;
            }
        }

        int x = getX(), y = getY(), w = getAncho(), h = getAlto();
        int cx = x + w / 2, cy = y + h / 2;

        Stroke anterior = g2.getStroke();
        g2.setStroke(new BasicStroke(3f));
        g2.setColor(new Color(255, 170, 0));
        for (int i = 0; i < 8; i++) {
            double ang = i * Math.PI / 4;
            int x1 = cx + (int) (Math.cos(ang) * (w / 2 + 2));
            int y1 = cy + (int) (Math.sin(ang) * (h / 2 + 2));
            int x2 = cx + (int) (Math.cos(ang) * (w / 2 + 9));
            int y2 = cy + (int) (Math.sin(ang) * (h / 2 + 9));
            g2.drawLine(x1, y1, x2, y2);
        }
        g2.setStroke(anterior);

        g2.setColor(new Color(255, 230, 50));
        g2.fillOval(x + 2, y + 2, w - 4, h - 4);
        g2.setColor(new Color(230, 150, 0));
        g2.drawOval(x + 2, y + 2, w - 4, h - 4);
    }

    public int getValor() { return valor; }
    public boolean isRecolectado() { return recolectado; }
    public boolean isLlegoAlContador() { return llegoAlContador; }
}
