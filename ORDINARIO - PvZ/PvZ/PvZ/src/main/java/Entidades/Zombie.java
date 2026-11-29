package Entidades;

public abstract class Zombie extends Entidad {
    private double posXReal; // Para movimiento suave sub-píxel
    private double velocidad;
    private int danioMordida;
    private boolean comiendo;
    private Planta plantaObjetivo;
    private long ultimoAtaqueMs;

    // Aparece al borde derecho del césped (x = 990) centrado en su fila
    public Zombie(int fila, int vida, double velocidad, int danioMordida) {
        super(990, 100 + (fila * 92) + 5, 60, 82, fila, vida);
        this.posXReal = 990;
        this.velocidad = velocidad;
        this.danioMordida = danioMordida;
        this.comiendo = false;
        this.plantaObjetivo = null;
        this.ultimoAtaqueMs = System.currentTimeMillis();
    }

    @Override
    public void actualizar() {
        if (!isViva()) return;

        if (comiendo && plantaObjetivo != null && plantaObjetivo.isViva()) {
            long ahora = System.currentTimeMillis();
            if (ahora - ultimoAtaqueMs >= 1000) { // Muerde cada 1 segundo
                plantaObjetivo.recibirDanio(danioMordida);
                ultimoAtaqueMs = ahora;
            }
            if (!plantaObjetivo.isViva()) {
                detenerAtaque();
            }
        } else {
            detenerAtaque();
            posXReal -= velocidad;
            setX((int) posXReal);
        }
    }

    public void iniciarAtaque(Planta planta) {
        if (!this.comiendo) {
            this.comiendo = true;
            this.plantaObjetivo = planta;
            this.ultimoAtaqueMs = System.currentTimeMillis();
        }
    }

    public void detenerAtaque() {
        this.comiendo = false;
        this.plantaObjetivo = null;
    }

    public double getVelocidad() { return velocidad; }
    public void setVelocidad(double velocidad) { this.velocidad = velocidad; }
    public void setPosXReal(double posXReal) {
        this.posXReal = posXReal;
        setX((int) posXReal);
    }
    public boolean isComiendo() { return comiendo; }
}