/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package juego;

/**
 *
 * @author USER
 */
import java.awt.Graphics2D;
import java.io.Serializable;

public abstract class Juego implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Estado {
        PREPARADO, JUGANDO, PAUSADO, GANADO, PERDIDO
    }

    protected Estado estado = Estado.PREPARADO;

    public abstract void iniciar();

    public abstract void actualizar();

    public abstract void dibujar(Graphics2D g, int ancho, int alto);

    public abstract boolean verificarVictoria();

    public synchronized void pausar() {
        if (estado == Estado.JUGANDO) {
            estado = Estado.PAUSADO;
        }
    }

    public synchronized void reanudar() {
        if (estado == Estado.PAUSADO) {
            estado = Estado.JUGANDO;
        }
    }

    public synchronized Estado getEstado() {
        return estado;
    }

    public synchronized boolean estaJugando() {
        return estado == Estado.JUGANDO;
    }

    public synchronized boolean estaTerminado() {
        return estado == Estado.GANADO || estado == Estado.PERDIDO;
    }
}
