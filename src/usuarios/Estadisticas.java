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

public class Estadisticas implements Serializable {

    private static final long serialVersionUID = 1L;

    private int nivelesJugados;
    private int victorias;
    private int derrotas;
    private int puntajeTotal;
    private int mejorPuntaje;
    private int estrellasTotales;
    private int nivelMaximo;
    private long segundosJugados;

    public synchronized void registrarVictoria(int nivel, int puntaje, int estrellas, int segundos) {
        nivelesJugados++;
        victorias++;
        puntajeTotal += Math.max(0, puntaje);
        mejorPuntaje = Math.max(mejorPuntaje, puntaje);
        estrellasTotales += Math.max(0, estrellas);
        nivelMaximo = Math.max(nivelMaximo, nivel);
        segundosJugados += Math.max(0, segundos);
    }

    public synchronized void registrarDerrota(int segundos) {
        nivelesJugados++;
        derrotas++;
        segundosJugados += Math.max(0, segundos);
    }

    public synchronized int getPorcentajeVictorias() {
        return nivelesJugados == 0 ? 0 : victorias * 100 / nivelesJugados;
    }

    public synchronized int getNivelesJugados() {
        return nivelesJugados;
    }

    public synchronized int getVictorias() {
        return victorias;
    }

    public synchronized int getDerrotas() {
        return derrotas;
    }

    public synchronized int getPuntajeTotal() {
        return puntajeTotal;
    }

    public synchronized int getMejorPuntaje() {
        return mejorPuntaje;
    }

    public synchronized int getEstrellasTotales() {
        return estrellasTotales;
    }

    public synchronized int getNivelMaximo() {
        return nivelMaximo;
    }

    public synchronized long getSegundosJugados() {
        return segundosJugados;
    }

    @Override
    public synchronized String toString() {
        return "Estadisticas[jugados=" + nivelesJugados + ", victorias=" + victorias + ", derrotas=" + derrotas
                + ", puntajeTotal=" + puntajeTotal + ", mejor=" + mejorPuntaje + ", estrellas=" + estrellasTotales
                + ", nivelMaximo=" + nivelMaximo + ", segundos=" + segundosJugados + "]";
    }
}
