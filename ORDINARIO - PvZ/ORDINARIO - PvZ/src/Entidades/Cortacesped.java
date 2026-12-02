package Entidades;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Color;
import java.awt.Graphics2D;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import main.Sonido;

public class Cortacesped extends Entidad {

    private static final int INICIO_Y = 100;
    private static final int ALTO_MOSAICO = 92;
    private static final int POSICION_X_INICIAL = 185;

    private static final int VELOCIDAD = 9;
    private static final int LIMITE_PANTALLA_X = 1150;

    private boolean activo;
    private boolean usado;

    BufferedImage cortaCespedSprite;

    Sonido sonidocortaCesped;

    public Cortacesped(int fila) {
        super(POSICION_X_INICIAL, INICIO_Y + (fila * ALTO_MOSAICO) + 25, 50, 42, fila, 1);
        this.activo = false;
        this.usado = false;

        try{
            cortaCespedSprite = ImageIO.read(new File("src/Assets/CortaCesped.png"));
        } catch(IOException e){
            e.printStackTrace();
        }

        sonidocortaCesped = new Sonido("src/Assets/cortaCesped.wav");
    }

    public void activar() {
        if (!usado) {
            activo = true;
            usado = true;

            sonidocortaCesped.reproducir();
        }
    }

    @Override
    public void actualizar() {
        if (!activo || !isViva()) return;

        setX(getX() + VELOCIDAD);
        if (getX() > LIMITE_PANTALLA_X) {
            setViva(false);
        }
    }

    @Override
    public void dibujar(Graphics2D g2) {
        if (!isViva()) return;

        int x = getX(), y = getY(), w = getAncho(), h = getAlto();

        if(cortaCespedSprite != null){
            g2.drawImage(cortaCespedSprite, x, y, w, h, null);
        } else {
            g2.setColor(new Color(200, 30, 30));
            g2.fillRoundRect(x, y + 6, w, h - 14, 10, 10);

            g2.setColor(Color.LIGHT_GRAY);
            g2.fillRect(x + w - 16, y + 10, 12, h - 22);

            g2.setColor(new Color(90, 90, 90));
            g2.fillRect(x - 6, y, 6, 14);

            g2.setColor(Color.BLACK);
            g2.fillOval(x + 4, y + h - 14, 14, 14);
            g2.fillOval(x + w - 20, y + h - 14, 14, 14);
        }
    }

    public boolean isActivo() { return activo; }
    public boolean isUsado() { return usado; }
}
