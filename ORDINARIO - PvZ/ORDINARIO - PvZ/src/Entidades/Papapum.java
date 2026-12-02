package Entidades;

import java.awt.Color;
import java.awt.Graphics2D;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import main.Sonido;

public class Papapum extends Planta {
    private long tiempoPlantadaMs;
    private boolean armada;
    private int danioExplosion;

    BufferedImage papapumSprite;

    Sonido sonidoPapapum;

    public Papapum(int fila, int columna) {
        super(fila, columna, 100, 25, 15000);
        this.tiempoPlantadaMs = System.currentTimeMillis();
        this.armada = false;
        this.danioExplosion = 1800;

        try{
            papapumSprite = ImageIO.read(new File("src/Assets/Papapum.png"));
        } catch(IOException e){
            e.printStackTrace();
        }

        sonidoPapapum = new Sonido("src/Assets/papapum.wav");
    }

    @Override
    public void actualizar() {
        if (!armada && System.currentTimeMillis() - tiempoPlantadaMs >= 4000) { // Tarda 4s en armarse
            armada = true;
        }
    }

    public boolean isArmada() { return armada; }
    public int getDanioExplosion() { return danioExplosion; }

    @Override
    public void dibujar(Graphics2D g2) {
        int posicion_x = getX();
        int posicion_y = getY();

        if (armada) {
            if(papapumSprite != null){
                g2.drawImage(papapumSprite, posicion_x, posicion_y, getAncho(), getAlto(), null);
            } else {
                g2.setColor(new Color(160, 110, 60));
                g2.fillOval(getX() + 5, getY() + 20, getAncho() - 10, getAlto() - 20);
                g2.setColor(Color.RED); // Antena roja lista
                g2.fillOval(getX() + (getAncho() / 2) - 6, getY() + 8, 12, 12);
            }
        } else {
            // Enterrada bajo tierra
            g2.setColor(new Color(110, 75, 40));
            g2.fillOval(getX() + 10, getY() + 45, getAncho() - 20, getAlto() - 45);
        }
    }
}