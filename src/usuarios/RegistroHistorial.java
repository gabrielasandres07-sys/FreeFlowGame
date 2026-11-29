/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package usuarios;

/**
 *
 * @author USER
 */

import java.io.Serializable;

public class RegistroHistorial implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum Resultado {
        GANADO, PERDIDO_TIEMPO, PERDIDO_FALLOS
    }

    private final int nivel;
    private final int partida;
    private final Resultado resultado;
    private final int puntos;
    private final int estrellas;
    private final int segundos;
    private final int fallos;
    private final int movimientos;
    private final long fecha;

    public RegistroHistorial(int nivel, int partida, Resultado resultado, int puntos, int estrellas,
            int segundos, int fallos, int movimientos) {
        this.nivel = nivel;
        this.partida = partida;
        this.resultado = resultado;
        this.puntos = resultado == Resultado.GANADO ? Math.max(0, puntos) : 0;
        this.estrellas = resultado == Resultado.GANADO ? Math.max(0, Math.min(3, estrellas)) : 0;
        this.segundos = Math.max(0, segundos);
        this.fallos = Math.max(0, fallos);
        this.movimientos = Math.max(0, movimientos);
        this.fecha = System.currentTimeMillis();
    }

    public static RegistroHistorial victoria(int nivel, int partida, int puntos, int estrellas,
            int segundos, int fallos, int movimientos) {
        return new RegistroHistorial(nivel, partida, Resultado.GANADO, puntos, estrellas, segundos, fallos, movimientos);
    }

    public static RegistroHistorial derrota(int nivel, int partida, boolean porTiempo,
            int segundos, int fallos, int movimientos) {
        return new RegistroHistorial(nivel, partida, porTiempo ? Resultado.PERDIDO_TIEMPO : Resultado.PERDIDO_FALLOS,
                0, 0, segundos, fallos, movimientos);
    }

    public boolean esVictoria() {
        return resultado == Resultado.GANADO;
    }

    public int getNivel() {
        return nivel;
    }

    public int getPartida() {
        return partida;
    }

    public Resultado getResultado() {
        return resultado;
    }

    public int getPuntos() {
        return puntos;
    }

    public int getEstrellas() {
        return estrellas;
    }

    public int getSegundos() {
        return segundos;
    }

    public int getFallos() {
        return fallos;
    }

    public int getMovimientos() {
        return movimientos;
    }

    public long getFecha() {
        return fecha;
    }

    @Override
    public String toString() {
        return "RegistroHistorial[nivel=" + nivel + ", partida=" + partida + ", " + resultado
                + ", puntos=" + puntos + ", estrellas=" + estrellas + ", segundos=" + segundos + "]";
    }
}