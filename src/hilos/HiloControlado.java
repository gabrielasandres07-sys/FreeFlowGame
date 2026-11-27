/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hilos;

/**
 *
 * @author USER
 */

public abstract class HiloControlado extends Thread {

    private final Object candado = new Object();
    private boolean activo = true;
    private boolean pausado;

    protected HiloControlado(String nombre) {
        super(nombre);
        setDaemon(true);
    }

    protected abstract void trabajar() throws InterruptedException;

    protected void alTerminar() {
    }

    @Override
    public final void run() {
        try {
            while (estaActivo()) {
                esperarSiPausado();
                if (!estaActivo()) {
                    break;
                }
                trabajar();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            alTerminar();
        }
    }

    private void esperarSiPausado() throws InterruptedException {
        synchronized (candado) {
            while (pausado && activo) {
                candado.wait();
            }
        }
    }

    public void pausar() {
        synchronized (candado) {
            pausado = true;
        }
    }

    public void reanudar() {
        synchronized (candado) {
            pausado = false;
            candado.notifyAll();
        }
    }

    protected void terminar() {
        synchronized (candado) {
            activo = false;
            pausado = false;
            candado.notifyAll();
        }
    }

    public void detener() {
        terminar();
        interrupt();
    }

    public void detenerYEsperar(long milisegundos) {
        detener();
        if (Thread.currentThread() == this) {
            return;
        }
        try {
            join(milisegundos);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public boolean estaActivo() {
        synchronized (candado) {
            return activo;
        }
    }

    public boolean estaPausado() {
        synchronized (candado) {
            return pausado;
        }
    }
}