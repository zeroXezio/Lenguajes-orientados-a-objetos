package Entidades;

import java.awt.Color;
import java.awt.Graphics2D;

public class Nuez extends Planta {

    public Nuez(int fila, int columna) {
        super(fila, columna, 400, 50, 15000);
    }

    @Override
    public void actualizar() {
        // Defensa pasiva: resiste mordidas
    }

    @Override
    public void dibujar(Graphics2D g2) {
        if (getVida() > 200) {
            g2.setColor(new Color(181, 137, 84)); // Sana
        } else {
            g2.setColor(new Color(130, 90, 44));  // Dañada
        }
        g2.fillOval(getX() + 5, getY(), getAncho() - 10, getAlto());
    }
}