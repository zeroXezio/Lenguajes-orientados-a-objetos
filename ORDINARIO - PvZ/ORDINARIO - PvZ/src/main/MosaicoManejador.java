package main;

import java.awt.Graphics2D;
import java.awt.Color;

public class MosaicoManejador{
    final int FILAS = 5;
    final int COLUMNAS = 9;

    final int INICIO_X = 250;
    final int INICIO_Y = 100;

    final int ANCHO_MOSAICO = 82;
    final int ALTO_MOSAICO = 92;
    
    boolean [][] mosaicosOcupados;

    Sonido sonidoPlantar;

    public MosaicoManejador(){
        mosaicosOcupados = new boolean[FILAS][COLUMNAS];

        sonidoPlantar = new Sonido("src/Assets/plantar.wav");
    }

    public boolean esValido(int fila, int columna) {
        return fila >= 0 && fila < FILAS &&
            columna >= 0 && columna < COLUMNAS;
}

    public boolean estaLibre(int fila, int columna) {
        return esValido(fila, columna) &&
           !mosaicosOcupados[fila][columna];
    }

    public void ocuparMosaico(int fila, int columna) {
        if (estaLibre(fila, columna)) {
            mosaicosOcupados[fila][columna] = true;
            sonidoPlantar.reproducir();
        }
    }

    public void liberarMosaico(int fila, int columna) {
        if (esValido(fila, columna)) {
            mosaicosOcupados[fila][columna] = false;
        }
    }

    public int obtenerColumna(int mouseX) {
        return (mouseX - INICIO_X) / ANCHO_MOSAICO;
    }

    public int obtenerFila(int mouseY) {
        return (mouseY - INICIO_Y) / ALTO_MOSAICO;
    }

    public boolean esDentroDelLawn(int mouseX, int mouseY) {
        return mouseX >= INICIO_X &&
            mouseX < INICIO_X + (COLUMNAS * ANCHO_MOSAICO) &&
            mouseY >= INICIO_Y &&
            mouseY < INICIO_Y + (FILAS * ALTO_MOSAICO);
    }

    public void dibujarMosaicos(Graphics2D g2) {
        for (int fila = 0; fila < FILAS; fila++) {
            for (int columna = 0; columna < COLUMNAS; columna++) {

                int x = INICIO_X + (columna * ANCHO_MOSAICO);
                int y = INICIO_Y + (fila * ALTO_MOSAICO);

                g2.setColor(new Color(0, 255, 0, 100));
                g2.fillRect(x, y, ANCHO_MOSAICO, ALTO_MOSAICO);

                g2.setColor(Color.BLACK);
                g2.drawRect(x, y, ANCHO_MOSAICO, ALTO_MOSAICO);
            }
        }
    }
}