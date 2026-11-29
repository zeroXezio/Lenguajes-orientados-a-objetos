package Entidades;

import java.awt.Color;
import java.awt.Graphics2D;

public class Lanzaguisantes extends Planta {
    private long ultimoDisparoMs;

    public Lanzaguisantes(int fila, int columna) {
        super(fila, columna, 100, 100, 5000);
        this.ultimoDisparoMs = System.currentTimeMillis();
    }

    @Override
    public void actualizar() {
        // El disparo se controla con intentarDisparar() cuando hay zombies en su fila
    }

    // Terence llama a esto si detecta un zombie vivo en esta misma fila
    public Guisante intentarDisparar() {
        long ahora = System.currentTimeMillis();
        if (ahora - ultimoDisparoMs >= 1500) { // Dispara cada 1.5 segundos
            ultimoDisparoMs = ahora;
            return new Guisante(getX() + getAncho() - 10, getY() + 20, getFila());
        }
        return null;
    }

    @Override
    public void dibujar(Graphics2D g2) {
        g2.setColor(new Color(34, 139, 34));
        g2.fillOval(getX(), getY(), getAncho(), getAlto());
        g2.fillRect(getX() + 40, getY() + 15, 28, 20); // Cañón
    }
}