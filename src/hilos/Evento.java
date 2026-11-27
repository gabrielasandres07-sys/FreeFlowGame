/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hilos;

/**
 *
 * @author USER
 */

public class Evento {

    public enum Tipo {
        EMPEZAR_TRAZO, MOVER_TRAZO, TERMINAR_TRAZO, DESHACER, PAUSAR, REANUDAR, SEGUNDO
    }

    public static final int SIN_CELDA = -1;

    private final Tipo tipo;
    private final int fila;
    private final int columna;
    private final long momento;

    public Evento(Tipo tipo) {
        this(tipo, SIN_CELDA, SIN_CELDA);
    }

    public Evento(Tipo tipo, int fila, int columna) {
        if (tipo == null) {
            throw new IllegalArgumentException("El evento necesita un tipo");
        }
        this.tipo = tipo;
        this.fila = fila;
        this.columna = columna;
        this.momento = System.currentTimeMillis();
    }

    public boolean tieneCelda() {
        return fila != SIN_CELDA && columna != SIN_CELDA;
    }

    public boolean cambiaElTablero() {
        return tipo == Tipo.TERMINAR_TRAZO || tipo == Tipo.DESHACER;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public int getFila() {
        return fila;
    }

    public int getColumna() {
        return columna;
    }

    public long getMomento() {
        return momento;
    }

    @Override
    public String toString() {
        return tieneCelda() ? tipo + "(" + fila + "," + columna + ")" : tipo.toString();
    }
}