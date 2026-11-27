/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hilos;

/**
 *
 * @author USER
 */

public class HiloTemporizador extends HiloControlado {

    private static final int PASO = 100;
    private static final int UN_SEGUNDO = 1000;

    private final ColaSincronizada<Evento> cola;
    private int acumulado;

    public HiloTemporizador(ColaSincronizada<Evento> cola) {
        super("Hilo-Temporizador");
        this.cola = cola;
    }

    @Override
    protected void trabajar() throws InterruptedException {
        Thread.sleep(PASO);
        acumulado += PASO;
        if (acumulado >= UN_SEGUNDO) {
            acumulado -= UN_SEGUNDO;
            if (!cola.encolar(new Evento(Evento.Tipo.SEGUNDO))) {
                terminar();
            }
        }
    }
}