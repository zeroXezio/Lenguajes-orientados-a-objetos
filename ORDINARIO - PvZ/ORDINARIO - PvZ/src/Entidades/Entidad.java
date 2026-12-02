package Entidades;

import java.awt.Graphics2D;
import java.awt.Rectangle;

public abstract class Entidad {
    private int x, y;
    private int ancho, alto;
    private int fila;
    private int vida;
    private boolean viva;

    public Entidad(int x, int y, int ancho, int alto, int fila, int vida) {
        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;
        this.fila = fila;
        this.vida = vida;
        this.viva = true;
    }

    public void recibirDanio(int danio) {
        this.vida -= danio;
        if (this.vida <= 0) {
            this.vida = 0;
            this.viva = false;
        }
    }

    public Rectangle getHitbox() {
        return new Rectangle(x, y, ancho, alto);
    }

    public abstract void actualizar();
    public abstract void dibujar(Graphics2D g2);

    public int getX() { return x; }
    public void setX(int x) { this.x = x; }
    public int getY() { return y; }
    public void setY(int y) { this.y = y; }
    public int getAncho() { return ancho; }
    public int getAlto() { return alto; }
    public int getFila() { return fila; }
    public int getVida() { return vida; }
    public boolean isViva() { return viva; }
    public void setViva(boolean viva) { this.viva = viva; }
}