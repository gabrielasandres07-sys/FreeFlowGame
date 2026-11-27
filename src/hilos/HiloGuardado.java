/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hilos;

/**
 *
 * @author USER
 */

public class HiloGuardado extends HiloControlado {

    private final Runnable tarea;
    private final long intervalo;
    private final Object aviso = new Object();
    private boolean pendiente;

    public HiloGuardado(Runnable tarea, long intervalo) {
        super("Hilo-Guardado");
        if (intervalo <= 0) {
            throw new IllegalArgumentException("El intervalo debe ser mayor que cero");
        }
        this.tarea = tarea;
        this.intervalo = intervalo;
    }

    public void pedirGuardado() {
        synchronized (aviso) {
            pendiente = true;
            aviso.notifyAll();
        }
    }

    @Override
    protected void trabajar() throws InterruptedException {
        synchronized (aviso) {
            if (!pendiente) {
                aviso.wait(intervalo);
            }
            pendiente = false;
        }
        if (estaActivo() && !estaPausado()) {
            tarea.run();
        }
    }
}