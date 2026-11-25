/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package niveles;

/**
 *
 * @author USER
 */

import juego.JuegoFlowFree;
import juego.Muro;
import juego.Obstaculo;
import juego.Punto;
import juego.tablero;

public abstract class NivelBase {

    public static final int SIN_LIMITE = 0;

    private final int numero;
    private final int tamano;
    private final Universo universo;
    private final int tiempoLimite;
    private final int fallosMaximos;

    protected NivelBase(int numero, int tamano, Universo universo, int tiempoLimite, int fallosMaximos) {
        if (tamano < 2) {
            throw new IllegalArgumentException("El tablero debe ser de al menos 2x2");
        }
        if (!universo.contiene(numero)) {
            throw new IllegalArgumentException("El nivel " + numero + " no pertenece a " + universo);
        }
        this.numero = numero;
        this.tamano = tamano;
        this.universo = universo;
        this.tiempoLimite = Math.max(SIN_LIMITE, tiempoLimite);
        this.fallosMaximos = Math.max(SIN_LIMITE, fallosMaximos);
    }

    protected abstract void colocarElementos(tablero t);

    public final tablero crearTablero() {
        tablero t = new tablero(tamano);
        colocarElementos(t);
        return t;
    }

    public final JuegoFlowFree crearJuego() {
        return new JuegoFlowFree(crearTablero(), tiempoLimite, fallosMaximos);
    }

    protected void ponerPareja(tablero t, int color, int fila1, int columna1, int fila2, int columna2) {
        t.agregar(new Punto(fila1, columna1, color));
        t.agregar(new Punto(fila2, columna2, color));
    }

    protected void ponerMuroDerecha(tablero t, int fila, int columna) {
        t.agregar(new Muro(fila, columna, Muro.Lado.DERECHA));
    }

    protected void ponerMuroAbajo(tablero t, int fila, int columna) {
        t.agregar(new Muro(fila, columna, Muro.Lado.ABAJO));
    }

    protected void ponerObstaculo(tablero t, int fila, int columna) {
        t.agregar(new Obstaculo(fila, columna));
    }

    public boolean tieneLimiteTiempo() {
        return tiempoLimite > SIN_LIMITE;
    }

    public boolean tieneLimiteFallos() {
        return fallosMaximos > SIN_LIMITE;
    }

    public boolean abreMundo() {
        return universo.esPrimerNivel(numero);
    }

    public int getNumero() {
        return numero;
    }

    public int getTamano() {
        return tamano;
    }

    public Universo getUniverso() {
        return universo;
    }

    public int getTiempoLimite() {
        return tiempoLimite;
    }

    public int getFallosMaximos() {
        return fallosMaximos;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[" + tamano + "x" + tamano + ", " + universo
                + ", tiempo=" + tiempoLimite + ", fallos=" + fallosMaximos + "]";
    }
}