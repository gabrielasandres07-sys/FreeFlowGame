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

public abstract class ElementoJuego implements Serializable {

    private static final long serialVersionUID = 1L;

    protected final int fila;
    protected final int columna;

    protected ElementoJuego(int fila, int columna) {
        if (fila < 0 || columna < 0) {
            throw new IllegalArgumentException("La posición no puede ser negativa");
        }
        this.fila = fila;
        this.columna = columna;
    }

    public abstract boolean permitePaso(int filaDesde, int columnaDesde, int filaHacia, int columnaHacia, int color);

    public abstract void dibujar(Graphics2D g, int x0, int y0, int lado);

    public abstract String getTipo();

    public boolean estaEn(int fila, int columna) {
        return this.fila == fila && this.columna == columna;
    }

    protected int getX(int x0, int lado) {
        return x0 + columna * lado;
    }

    protected int getY(int y0, int lado) {
        return y0 + fila * lado;
    }

    public int getFila() {
        return fila;
    }

    public int getColumna() {
        return columna;
    }

    @Override
    public String toString() {
        return getTipo() + "(" + fila + "," + columna + ")";
    }
}