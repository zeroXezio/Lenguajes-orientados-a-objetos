package Entidades;

import java.awt.Color;
import java.awt.Graphics2D;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class Nuez extends Planta {
    BufferedImage nuezSprite;
    BufferedImage nuezDañadoSprite;

    public Nuez(int fila, int columna) {
        super(fila, columna, 400, 50, 15000);
        try{
            nuezSprite = ImageIO.read(new File("src/Assets/Nuez.png"));
            nuezDañadoSprite = ImageIO.read(new File("src/Assets/NuezDañado.png"));
        } catch(IOException e){
            e.printStackTrace();
        }
    }

    @Override
    public void actualizar() {
        // Defensa pasiva: resiste mordidas
    }

    @Override
    public void dibujar(Graphics2D g2) {
        int posicion_x = getX();
        int posicion_y = getY();

        // Sana
        if (getVida() > 200) {
            if(nuezSprite != null){
                g2.drawImage(nuezSprite, posicion_x, posicion_y, getAncho(), getAlto(), null);
            } else {
                g2.setColor(new Color(181, 137, 84)); 
                g2.fillOval(getX() + 5, getY(), getAncho() - 10, getAlto());
            }
        } else {
            if(nuezDañadoSprite != null){
                g2.drawImage(nuezDañadoSprite, posicion_x, posicion_y, getAncho(), getAlto(), null);
            } else {
                g2.setColor(new Color(130, 90, 44)); 
                g2.fillOval(getX() + 5, getY(), getAncho() - 10, getAlto());
            }
        }
    }
}