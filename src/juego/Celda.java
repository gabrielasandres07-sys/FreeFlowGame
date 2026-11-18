/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package juego;

/**
 *
 * @author USER
 */
import java.io.Serializable;
public class Celda implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final int SIN_COLOR = -1;

    private final int fila;
    private final int columna;

    private int colorPunto;    
    private boolean bloqueada;   
    private int colorCamino;     

    public Celda(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
        this.colorPunto = SIN_COLOR;
        this.bloqueada = false;
        this.colorCamino = SIN_COLOR;
    }

   
    public boolean esPunto() {
        return colorPunto != SIN_COLOR;
    }

    public boolean esBloqueada() {
        return bloqueada;
    }

    
    public boolean estaLibre() {
        return !esPunto() && !bloqueada && colorCamino == SIN_COLOR;
    }

    
    public boolean estaOcupada() {
        return esPunto() || colorCamino != SIN_COLOR;
    }

    
    public boolean esVecinaDe(Celda otra) {
        int difFilas = Math.abs(this.fila - otra.fila);
        int difColumnas = Math.abs(this.columna - otra.columna);
        return difFilas + difColumnas == 1;
    }

  
    public void ponerPunto(int color) {
        this.colorPunto = color;
        this.colorCamino = color;   
    }

    public void bloquear() {
        this.bloqueada = true;
    }

    public void desbloquear() {
        this.bloqueada = false;
    }

    public void setColorCamino(int color) {
        this.colorCamino = color;
    }

    public void limpiarCamino() {
        this.colorCamino = esPunto() ? colorPunto : SIN_COLOR;
    }


    public int getFila() {
        return fila;
    }

    public int getColumna() {
        return columna;
    }

    public int getColorPunto() {
        return colorPunto;
    }

    public int getColorCamino() {
        return colorCamino;
    }

    @Override
    public String toString() {
        return "(" + fila + "," + columna + ")";
    }
    
}
