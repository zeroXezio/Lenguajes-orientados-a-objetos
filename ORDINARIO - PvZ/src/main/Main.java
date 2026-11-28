package main;

import javax.swing.JFrame;

public class Main {
    
    public static void main(String[] args){

        JFrame ventana = new JFrame();
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ventana.setTitle("Plants vs. Zombies");

        Juego juego = new Juego();
        ventana.add(juego);

        ventana.pack();

        ventana.setSize(800, 600);
        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);

        juego.startGameThread();
    }
}
