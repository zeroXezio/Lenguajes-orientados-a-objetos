package Entidades;

import java.awt.Color;
import java.awt.Graphics2D;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ZombieCono extends Zombie {

    BufferedImage zombieConoSprite;
    BufferedImage zombieSprite;

    public ZombieCono(int fila) {
        super(fila, 400, 0.35, 25);
        try{
            zombieConoSprite = ImageIO.read(new File("src/Assets/ZombieCono.png"));
            zombieSprite = ImageIO.read(new File("src/Assets/ZombieNormal.png"));
        } catch(IOException e){
            e.printStackTrace();
        }
    }

    @Override
    public void dibujar(Graphics2D g2) {
        int posicion_x = getX();
        int posicion_y = getY();
        
        if (getVida() > 200) { // Dibuja el cono naranja mientras tenga armadura
            if(zombieConoSprite != null){
                g2.drawImage(zombieConoSprite, posicion_x, posicion_y, getAncho(), getAlto(), null);
            } else {
                g2.setColor(Color.ORANGE);
                int[] xPuntos = {getX() + 10, getX() + 30, getX() + 50};
                int[] yPuntos = {getY(), getY() - 22, getY()};
                g2.fillPolygon(xPuntos, yPuntos, 3);
            }
        } else if(getVida() < 200){
            if(zombieSprite != null){
                g2.drawImage(zombieSprite, posicion_x, posicion_y, getAncho(), getAlto(), null);
        } else {
                g2.setColor(new Color(100, 140, 100));
                g2.fillRect(getX(), getY(), getAncho(), getAlto());
        }
        }
    }
}