package Entidades;

import java.awt.Color;
import java.awt.Graphics2D;

public class ZombieCono extends Zombie {

    public ZombieCono(int fila) {
        super(fila, 400, 0.35, 25);
    }

    @Override
    public void dibujar(Graphics2D g2) {
        g2.setColor(new Color(100, 140, 100));
        g2.fillRect(getX(), getY(), getAncho(), getAlto());
        if (getVida() > 200) { // Dibuja el cono naranja mientras tenga armadura
            g2.setColor(Color.ORANGE);
            int[] xPuntos = {getX() + 10, getX() + 30, getX() + 50};
            int[] yPuntos = {getY(), getY() - 22, getY()};
            g2.fillPolygon(xPuntos, yPuntos, 3);
        }
    }
}