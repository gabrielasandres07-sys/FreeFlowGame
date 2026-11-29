/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hilos;

/**
 *
 * @author USER
 */

import audio.Efecto;
import audio.GestorSonido;

public class HiloAudio extends HiloControlado {

    private static final long PASO = 40;

    private final GestorSonido gestor;
    private long anterior = System.currentTimeMillis();

    public HiloAudio(GestorSonido gestor) {
        super("Hilo-Audio");
        this.gestor = gestor;
    }

    @Override
    protected void trabajar() throws InterruptedException {
        Efecto efecto = gestor.getColaEfectos().desencolar(PASO);
        if (efecto == null && gestor.getColaEfectos().estaCerrada()) {
            terminar();
            return;
        }
        if (efecto != null) {
            gestor.sonarAhora(efecto);
        }
        long ahora = System.currentTimeMillis();
        gestor.avanzar(ahora - anterior);
        anterior = ahora;
    }
}