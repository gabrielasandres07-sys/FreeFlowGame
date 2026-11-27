/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hilos;

/**
 *
 * @author USER
 */

import javax.swing.SwingUtilities;
import juego.JuegoFlowFree;

public class HiloLogica extends HiloControlado {

    public interface Escucha {

        void alProcesar(Evento evento, boolean huboFallo);
    }

    private final JuegoFlowFree juego;
    private final ColaSincronizada<Evento> cola;
    private final Escucha escucha;

    public HiloLogica(JuegoFlowFree juego, ColaSincronizada<Evento> cola, Escucha escucha) {
        super("Hilo-Logica");
        this.juego = juego;
        this.cola = cola;
        this.escucha = escucha;
    }

    @Override
    protected void trabajar() throws InterruptedException {
        Evento evento = cola.desencolar();
        if (evento == null) {
            terminar();
            return;
        }
        boolean huboFallo = procesar(evento);
        if (escucha != null) {
            SwingUtilities.invokeLater(() -> escucha.alProcesar(evento, huboFallo));
        }
    }

    private boolean procesar(Evento evento) {
        int fallosAntes = juego.getFallos();
        switch (evento.getTipo()) {
            case EMPEZAR_TRAZO:
                juego.empezarTrazo(evento.getFila(), evento.getColumna());
                break;
            case MOVER_TRAZO:
                juego.moverHacia(evento.getFila(), evento.getColumna());
                break;
            case TERMINAR_TRAZO:
                juego.terminarTrazo();
                break;
            case DESHACER:
                juego.deshacer();
                break;
            case PAUSAR:
                juego.pausar();
                break;
            case REANUDAR:
                juego.reanudar();
                break;
            case SEGUNDO:
                juego.avanzarSegundo();
                break;
            default:
                break;
        }
        return juego.getFallos() > fallosAntes;
    }
}