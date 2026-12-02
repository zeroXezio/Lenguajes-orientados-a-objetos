package Entidades;

import java.awt.Color;
import java.awt.Graphics2D;

public class Guisante extends Entidad {
    private int velocidad;
    private int danio;

    public Guisante(int x, int y, int fila) {
        super(x, y, 18, 18, fila, 1);
        this.velocidad = 6;
        this.danio = 20;
    }

    @Override
    public void actualizar() {
        setX(getX() + velocidad);
        if (getX() > 1150) { // Sale de la pantalla
            setViva(false);
        }
    }

    @Override
    public void dibujar(Graphics2D g2) {
        g2.setColor(new Color(50, 205, 50));
        g2.fillOval(getX(), getY(), getAncho(), getAlto());
        g2.setColor(Color.BLACK);
        g2.drawOval(getX(), getY(), getAncho(), getAlto());
    }

    public int getDanio() { return danio; }
}