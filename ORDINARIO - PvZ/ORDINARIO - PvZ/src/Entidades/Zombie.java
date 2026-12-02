package Entidades;

import main.Sonido;

public abstract class Zombie extends Entidad {
    private double posXReal; // Para movimiento suave sub-píxel
    private double velocidad;
    private int danioMordida;
    private boolean comiendo;
    private Planta plantaObjetivo;
    private long ultimoAtaqueMs;

    private static final Sonido sonidoAtaque =
    new Sonido("src/Assets/zombieAtaque.wav");

    private static int zombiesComiendo = 0;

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
        if (!isViva()) {
            detenerAtaque();
            return;

        }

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
        if (!this.comiendo && planta != null && planta.isViva()) {
            this.comiendo = true;
            this.plantaObjetivo = planta;
            this.ultimoAtaqueMs = System.currentTimeMillis();

            zombiesComiendo++;

            if (zombiesComiendo == 1) {
                sonidoAtaque.reproducirEnBucle();
            }
        }
    }

    public void detenerAtaque() {
        if (this.comiendo) {
            this.comiendo = false;
            this.plantaObjetivo = null;

            zombiesComiendo--;

            if (zombiesComiendo == 0) {
                sonidoAtaque.detener();
            }
        }
    }

    public double getVelocidad() { return velocidad; }
    public void setVelocidad(double velocidad) { this.velocidad = velocidad; }
    public void setPosXReal(double posXReal) {
        this.posXReal = posXReal;
        setX((int) posXReal);
    }
    public boolean isComiendo() { return comiendo; }

    @Override
    public void recibirDanio(int danio) {
        super.recibirDanio(danio);

        if (!isViva()) {
            detenerAtaque();
        }
    }
}