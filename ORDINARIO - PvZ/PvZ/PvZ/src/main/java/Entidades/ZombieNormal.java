package Entidades;

import java.awt.Color;
import java.awt.Graphics2D;

public class ZombieNormal extends Zombie {

    public ZombieNormal(int fila) {
        super(fila, 200, 0.35, 25);
    }

    @Override
    public void dibujar(Graphics2D g2) {
        g2.setColor(new Color(100, 140, 100));
        g2.fillRect(getX(), getY(), getAncho(), getAlto());
    }
}