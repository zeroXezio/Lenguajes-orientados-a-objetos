package Entidades;

public abstract class Planta extends Entidad {
    private int columna;
    private int costoSoles;
    private long tiempoRecargaMs;

    // Se calcula x e y automáticamente a partir de fila y columna usando las medidas de MosaicoManejador
    public Planta(int fila, int columna, int vida, int costoSoles, long tiempoRecargaMs) {
        super(250 + (columna * 82) + 10, 100 + (fila * 92) + 10, 62, 72, fila, vida);
        this.columna = columna;
        this.costoSoles = costoSoles;
        this.tiempoRecargaMs = tiempoRecargaMs;
    }

    public int getColumna() { return columna; }
    public int getCostoSoles() { return costoSoles; }
    public long getTiempoRecargaMs() { return tiempoRecargaMs; }
}