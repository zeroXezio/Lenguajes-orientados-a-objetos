package main;

import java.io.File;
import java.io.IOException;
import java.util.List; // Ian
import java.util.concurrent.CopyOnWriteArrayList;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;

import Entidades.Guisante;
import Entidades.Planta;
import Entidades.Zombie;

public class Juego extends JPanel implements Runnable{
    public static final int ANCHO = 1150;
    public static final int ALTURA = 600;

    private static final int FPS = 60; // Ian

    Thread gameThread;

    MosaicoManejador mosaicoManejador = new MosaicoManejador();

    BufferedImage fondoSpriteSheet;
    BufferedImage fondo;

    private final List<Planta> plantas = new CopyOnWriteArrayList<>(); // Ian
    private final List<Zombie> zombies = new CopyOnWriteArrayList<>();
    private final List<Guisante> guisantes = new CopyOnWriteArrayList<>();

    private SolManejador solManejador; // Ian
    private Tienda tienda;
    private CortacespedManejador cortacespedManejador;
    private OleadaManejador oleadaManejador;
    private ColisionManejador colisionManejador;

    private volatile EstadoJuego estado = EstadoJuego.MENU; // Ian
    private volatile double escala = 1.0;
    private volatile int mouseX = 0;
    private volatile int mouseY = 0;

    Sonido sonidomusica;

    public Juego(){
        this.setPreferredSize(new Dimension(ANCHO, ALTURA));
        this.setBackground(Color.BLACK);
        
        try {
            fondoSpriteSheet = ImageIO.read(new File("src/Assets/background.png"));
            fondo = fondoSpriteSheet.getSubimage(5, 35, 1150, 600);
        } catch(IOException e){
            e.printStackTrace();
        }

        this.addMouseListener(new MouseAdapter() { // Ian
            @Override
            public void mousePressed(MouseEvent e) {
                manejarClic(e);
            }
        });
        this.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                actualizarMouse(e);
            }
            @Override
            public void mouseDragged(MouseEvent e) {
                actualizarMouse(e);
            }
        });

        sonidomusica = new Sonido("src/Assets/musica.wav");
        crearPartida(); // Ian
    }

    private void crearPartida(){ // Ian
        plantas.clear();
        zombies.clear();
        guisantes.clear();

        mosaicoManejador = new MosaicoManejador();
        solManejador = new SolManejador(mosaicoManejador);
        tienda = new Tienda();
        cortacespedManejador = new CortacespedManejador(mosaicoManejador.FILAS);
        oleadaManejador = new OleadaManejador(mosaicoManejador.FILAS);
        colisionManejador = new ColisionManejador(solManejador, mosaicoManejador);
    }

    public void iniciarJuego(){ // Ian
        crearPartida();
        estado = EstadoJuego.JUGANDO;

        sonidomusica.reproducirEnBucle();
    }

    // Iniciar el ciclo de juego
    public void startGameThread(){
        gameThread = new Thread(this); 
        gameThread.start();
    }

    // Funcion para el ciclo de juego
    @Override 
    public void run(){
        final long nanosPorCuadro = 1_000_000_000L / FPS; // Ian
        long siguienteCuadro = System.nanoTime();

        while(gameThread != null){
            //System.out.println("¡El juego ya empezó!");

            // Etapa 1: Actualizar cualquier cambio
            update();
            // Etapa 2: Muéstralo en la pantalla
            repaint();

            siguienteCuadro += nanosPorCuadro; // Ian
            long espera = siguienteCuadro - System.nanoTime();
            if (espera > 0) {
                try {
                    Thread.sleep(espera / 1_000_000, (int) (espera % 1_000_000));
                } catch (InterruptedException e) {
                    break;
                }
            } else if (espera < -100_000_000L) {
                siguienteCuadro = System.nanoTime();
            }
        }
    }

    public void update(){
        if (estado != EstadoJuego.JUGANDO) return; // Ian

        for (Planta planta : plantas) planta.actualizar(); // Ian
        for (Zombie zombie : zombies) zombie.actualizar();
        for (Guisante guisante : guisantes) guisante.actualizar();

        tienda.actualizar(); // Ian
        oleadaManejador.actualizar(zombies);
        colisionManejador.resolver(plantas, zombies, guisantes);
        cortacespedManejador.actualizar(zombies);
        solManejador.actualizar();

        limpiarEntidadesMuertas(); // Ian

        if (cortacespedManejador.hayDerrota(zombies)) { // Ian
            estado = EstadoJuego.DERROTA;
        } else if (oleadaManejador.isVictoria()) {
            estado = EstadoJuego.VICTORIA;
        }
    }

    private void limpiarEntidadesMuertas(){ // Ian
        for (Planta planta : plantas) {
            if (!planta.isViva()) {
                mosaicoManejador.liberarMosaico(planta.getFila(), planta.getColumna());
                plantas.remove(planta);
            }
        }
        zombies.removeIf(z -> !z.isViva());
        guisantes.removeIf(g -> !g.isViva());
    }

    public int getZombiesVivos(){ // Ian
        int vivos = 0;
        for (Zombie z : zombies) {
            if (z.isViva()) vivos++;
        }
        return vivos;
    }

    private void actualizarMouse(MouseEvent e){ // Ian
        if (escala <= 0) return;
        mouseX = (int) (e.getX() / escala);
        mouseY = (int) (e.getY() / escala);
    }

    private void manejarClic(MouseEvent e){ // Ian
        if (escala <= 0) return;
        int x = (int) (e.getX() / escala);
        int y = (int) (e.getY() / escala);

        switch (estado) {
            case MENU:
            case VICTORIA:
                sonidomusica.detener();
            case DERROTA:
                iniciarJuego();
                break;

            case JUGANDO:
                if (SwingUtilities.isRightMouseButton(e)) {
                    tienda.cancelarSeleccion();
                    return;
                }
                if (solManejador.procesarClic(x, y)) return;
                if (tienda.procesarClicTarjeta(x, y, solManejador)) return;
                if (mosaicoManejador.esDentroDelLawn(x, y)) {
                    int fila = mosaicoManejador.obtenerFila(y);
                    int columna = mosaicoManejador.obtenerColumna(x);
                    Planta nueva = tienda.intentarPlantar(fila, columna, solManejador, mosaicoManejador);
                    if (nueva != null) {
                        plantas.add(nueva);
                    }
                }
                break;
        }
    }

    @Override 
    public void paintComponent(Graphics g){
        super.paintComponent(g);

        Graphics2D g2 = prepararEscala(g);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); // Ian
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Fondo
        if (fondo != null) { // Ian
            g2.drawImage(fondo, 0, 0, null);
        } else {
            g2.setColor(new Color(60, 140, 60));
            g2.fillRect(0, 0, ANCHO, ALTURA);
        }

        // Mosaicos
        //mosaicoManejador.dibujarMosaicos(g2);

        if (estado == EstadoJuego.MENU) { // Ian
            dibujarMenu(g2);
            g2.dispose();
            return;
        }

        cortacespedManejador.dibujar(g2); // Ian
        for (Planta planta : plantas) planta.dibujar(g2);
        for (Zombie zombie : zombies) zombie.dibujar(g2);
        for (Guisante guisante : guisantes) guisante.dibujar(g2);

        tienda.dibujar(g2, solManejador); // Ian
        solManejador.dibujarContador(g2);
        tienda.dibujarVistaPrevia(g2, mouseX, mouseY, mosaicoManejador);
        solManejador.dibujar(g2);
        oleadaManejador.dibujar(g2);

        if (estado == EstadoJuego.VICTORIA) { // Ian
            dibujarPantallaFinal(g2, "¡VICTORIA!", "Eliminaste todas las oleadas de zombies", new Color(120, 230, 90));
        } else if (estado == EstadoJuego.DERROTA) {
            dibujarPantallaFinal(g2, "¡DERROTA!", "Un zombie cruzó todo el tablero", new Color(255, 80, 60));
        }

        g2.dispose(); // Ian
    };

    // Escalar elementos
    private Graphics2D prepararEscala(Graphics g){
        Graphics2D g2 = (Graphics2D) g.create();

        double nuevaEscala = Math.min((double) getWidth() / ANCHO, (double) getHeight() / ALTURA); // Ian
        if (nuevaEscala > 0) {
            escala = nuevaEscala;
        }

        g2.scale(escala, escala);

        return g2;  
    }

    private void dibujarMenu(Graphics2D g2){ // Ian
        g2.setColor(new Color(0, 0, 0, 160));
        g2.fillRect(0, 0, ANCHO, ALTURA);

        g2.setFont(new Font("Arial", Font.BOLD, 64));
        g2.setColor(new Color(0, 0, 0, 180));
        dibujarTextoCentrado(g2, "Plantas vs. Zombies", ANCHO / 2 + 4, 204);
        g2.setColor(new Color(130, 230, 70));
        dibujarTextoCentrado(g2, "Plantas vs. Zombies", ANCHO / 2, 200);

        g2.setFont(new Font("Arial", Font.BOLD, 30));
        g2.setColor(Color.YELLOW);
        dibujarTextoCentrado(g2, "Haz clic para comenzar", ANCHO / 2, 290);

        g2.setFont(new Font("Arial", Font.PLAIN, 20));
        g2.setColor(Color.WHITE);
        dibujarTextoCentrado(g2, "Recoge los soles con un clic", ANCHO / 2, 360);
        dibujarTextoCentrado(g2, "Elige una planta de la barra y haz clic en el césped para colocarla", ANCHO / 2, 392);
        dibujarTextoCentrado(g2, "Clic derecho para cancelar la selección", ANCHO / 2, 424);
        dibujarTextoCentrado(g2, "No dejes que los zombies crucen el jardín", ANCHO / 2, 456);
    }

    private void dibujarPantallaFinal(Graphics2D g2, String titulo, String subtitulo, Color color){ // Ian
        g2.setColor(new Color(0, 0, 0, 170));
        g2.fillRect(0, 0, ANCHO, ALTURA);

        g2.setFont(new Font("Arial", Font.BOLD, 70));
        g2.setColor(new Color(0, 0, 0, 180));
        dibujarTextoCentrado(g2, titulo, ANCHO / 2 + 4, 254);
        g2.setColor(color);
        dibujarTextoCentrado(g2, titulo, ANCHO / 2, 250);

        g2.setFont(new Font("Arial", Font.PLAIN, 26));
        g2.setColor(Color.WHITE);
        dibujarTextoCentrado(g2, subtitulo, ANCHO / 2, 310);

        g2.setFont(new Font("Arial", Font.BOLD, 24));
        g2.setColor(Color.YELLOW);
        dibujarTextoCentrado(g2, "Haz clic para jugar de nuevo", ANCHO / 2, 380);
    }

    static void dibujarTextoCentrado(Graphics2D g2, String texto, int centroX, int baseY){ // Ian
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(texto, centroX - fm.stringWidth(texto) / 2, baseY);
    }
}
