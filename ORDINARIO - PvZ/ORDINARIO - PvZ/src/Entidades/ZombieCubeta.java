package Entidades;

import java.awt.Color;
import java.awt.Graphics2D;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ZombieCubeta extends Zombie {

    BufferedImage zombieCubetaSprite;
    BufferedImage zombieSprite;

    public ZombieCubeta(int fila) {
        super(fila, 700, 0.35, 25);
        try{
            zombieCubetaSprite = ImageIO.read(new File("src/Assets/ZombieCubeta.png"));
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
            if(zombieCubetaSprite != null){
                g2.drawImage(zombieCubetaSprite, posicion_x, posicion_y, getAncho(), getAlto(), null);
            } else {
                g2.setColor(Color.GRAY);
                g2.fillRect(getX() + 12, getY() - 18, 36, 20);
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