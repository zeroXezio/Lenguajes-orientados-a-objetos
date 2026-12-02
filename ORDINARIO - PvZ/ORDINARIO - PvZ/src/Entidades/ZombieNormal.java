package Entidades;

import java.awt.Color;
import java.awt.Graphics2D;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ZombieNormal extends Zombie {

    BufferedImage zombieSprite;

    public ZombieNormal(int fila) {
        super(fila, 200, 0.35, 25);
        
        try{
            zombieSprite = ImageIO.read(new File("src/Assets/ZombieNormal.png"));
        } catch(IOException e){
            e.printStackTrace();
        }
    }

    @Override
    public void dibujar(Graphics2D g2) {
        int posicion_x = getX();
        int posicion_y = getY();
        
        if(zombieSprite != null){
            g2.drawImage(zombieSprite, posicion_x, posicion_y, getAncho(), getAlto(), null);
        } else {
            g2.setColor(new Color(100, 140, 100));
            g2.fillRect(getX(), getY(), getAncho(), getAlto());
        }
    }
}