package Entidades;

import java.awt.Color;
import java.awt.Graphics2D;

public class ZombieCubeta extends Zombie {

    public ZombieCubeta(int fila) {
        super(fila, 700, 0.35, 25);
    }

    @Override
    public void dibujar(Graphics2D g2) {
        g2.setColor(new Color(100, 140, 100));
        g2.fillRect(getX(), getY(), getAncho(), getAlto());
        if (getVida() > 200) { // Dibuja la cubeta gris mientras tenga armadura
            g2.setColor(Color.GRAY);
            g2.fillRect(getX() + 12, getY() - 18, 36, 20);
        }
    }
}