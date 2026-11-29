package Entidades;

import java.awt.Color;
import java.awt.Graphics2D;

public class Girasol extends Planta {
    private long ultimoSolMs;
    private boolean solListo;

    public Girasol(int fila, int columna) {
        super(fila, columna, 100, 50, 5000);
        this.ultimoSolMs = System.currentTimeMillis();
        this.solListo = false;
    }

    @Override
    public void actualizar() {
        long ahora = System.currentTimeMillis();
        if (ahora - ultimoSolMs >= 8000) { // Genera un sol cada 8 segundos
            solListo = true;
            ultimoSolMs = ahora;
        }
    }

    // Ian o Terence llaman a esto para saber si deben crear un Sol en (getX(), getY())
    public boolean consumirSolGenerado() {
        if (solListo) {
            solListo = false;
            return true;
        }
        return false;
    }

    @Override
    public void dibujar(Graphics2D g2) {
        g2.setColor(Color.YELLOW);
        g2.fillOval(getX(), getY(), getAncho(), getAlto());
        g2.setColor(new Color(139, 69, 19));
        g2.fillOval(getX() + 15, getY() + 15, getAncho() - 30, getAlto() - 30);
    }
}