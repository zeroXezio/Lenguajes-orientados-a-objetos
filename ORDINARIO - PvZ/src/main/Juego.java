package main;

import java.io.File;
import java.io.IOException;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

public class Juego extends JPanel implements Runnable{
    public static final int ANCHO = 1150;
    public static final int ALTURA = 600;

    Thread gameThread;

    MosaicoManejador mosaicoManejador = new MosaicoManejador();

    BufferedImage fondoSpriteSheet;
    BufferedImage fondo;

    public Juego(){
        this.setPreferredSize(new Dimension(ANCHO, ALTURA));
        this.setBackground(Color.BLACK);
        
        try {
            fondoSpriteSheet = ImageIO.read(new File("src/Assets/background.png"));
            fondo = fondoSpriteSheet.getSubimage(5, 35, 1150, 600);
        } catch(IOException e){
            e.printStackTrace();
        }
    }

    // Iniciar el ciclo de juego
    public void startGameThread(){
        gameThread = new Thread(this); 
        gameThread.start();
    }

    // Funcion para el ciclo de juego
    @Override 
    public void run(){
        while(gameThread != null){
            //System.out.println("¡El juego ya empezó!");

            // Etapa 1: Actualizar cualquier cambio
            update();
            // Etapa 2: Muéstralo en la pantalla
            repaint();
        }
    }

    public void update(){

    }

    @Override 
    public void paintComponent(Graphics g){
        super.paintComponent(g);

        Graphics2D g2 = prepararEscala(g);

        // Fondo
        g2.drawImage(fondo, 0, 0, null);

        // Mosaicos
        mosaicoManejador.dibujarMosaicos(g2);
    };

    // Escalar elementos
    private Graphics2D prepararEscala(Graphics g){
        Graphics2D g2 = (Graphics2D) g.create();

        double escala = (double) getHeight() / ALTURA;

        g2.scale(escala, escala);

        return g2;  
    }
}
