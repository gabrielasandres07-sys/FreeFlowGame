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
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

public class Estadisticas implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final int MAXIMO_HISTORIAL = 30;

    private int nivelesJugados;
    private int victorias;
    private int derrotas;
    private int puntajeTotal;
    private int mejorPuntaje;
    private int estrellasTotales;
    private int nivelMaximo;
    private long segundosJugados;
    private int nivelesGanados;
    private LinkedList<RegistroHistorial> historial;

    public synchronized void registrar(RegistroHistorial registro) {
        if (registro == null) {
            return;
        }
        nivelesJugados++;
        segundosJugados += registro.getSegundos();
        if (registro.esVictoria()) {
            victorias++;
            puntajeTotal += registro.getPuntos();
            mejorPuntaje = Math.max(mejorPuntaje, registro.getPuntos());
            estrellasTotales += registro.getEstrellas();
            nivelMaximo = Math.max(nivelMaximo, registro.getNivel());
            if (registro.getNivel() > 0 && registro.getNivel() <= 31) {
                nivelesGanados |= 1 << (registro.getNivel() - 1);
            }
        } else {
            derrotas++;
        }
        if (historial == null) {
            historial = new LinkedList<>();
        }
        historial.addFirst(registro);
        while (historial.size() > MAXIMO_HISTORIAL) {
            historial.removeLast();
        }
    }

    public synchronized List<RegistroHistorial> getHistorial() {
        return historial == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<>(historial));
    }

    public synchronized int getNivelesCompletados() {
        return Integer.bitCount(nivelesGanados);
    }

    public synchronized int getTiempoPromedio() {
        return nivelesJugados == 0 ? 0 : (int) (segundosJugados / nivelesJugados);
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
                + ", nivelMaximo=" + nivelMaximo + ", segundos=" + segundosJugados
                + ", historial=" + (historial == null ? 0 : historial.size()) + "]";
    }
}