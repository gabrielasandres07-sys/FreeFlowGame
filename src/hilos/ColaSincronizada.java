/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package hilos;

/**
 *
 * @author USER
 */

public class ColaSincronizada<T> {

    private static class Nodo<T> {

        private final T valor;
        private Nodo<T> siguiente;

        Nodo(T valor) {
            this.valor = valor;
        }
    }

    private Nodo<T> frente;
    private Nodo<T> fin;
    private int tamano;
    private boolean cerrada;

    public synchronized boolean encolar(T valor) {
        if (valor == null) {
            throw new IllegalArgumentException("No se puede encolar un valor nulo");
        }
        if (cerrada) {
            return false;
        }
        Nodo<T> nuevo = new Nodo<>(valor);
        if (fin == null) {
            frente = nuevo;
        } else {
            fin.siguiente = nuevo;
        }
        fin = nuevo;
        tamano++;
        notifyAll();
        return true;
    }

    public synchronized T desencolar() throws InterruptedException {
        while (frente == null && !cerrada) {
            wait();
        }
        return sacar();
    }

    public synchronized T desencolar(long milisegundos) throws InterruptedException {
        long limite = System.currentTimeMillis() + milisegundos;
        while (frente == null && !cerrada) {
            long resta = limite - System.currentTimeMillis();
            if (resta <= 0) {
                return null;
            }
            wait(resta);
        }
        return sacar();
    }

    private T sacar() {
        if (frente == null) {
            return null;
        }
        T valor = frente.valor;
        frente = frente.siguiente;
        if (frente == null) {
            fin = null;
        }
        tamano--;
        return valor;
    }

    public synchronized T verFrente() {
        return frente == null ? null : frente.valor;
    }

    public synchronized void cerrar() {
        cerrada = true;
        notifyAll();
    }

    public synchronized void limpiar() {
        frente = null;
        fin = null;
        tamano = 0;
    }

    public synchronized boolean estaVacia() {
        return tamano == 0;
    }

    public synchronized boolean estaCerrada() {
        return cerrada;
    }

    public synchronized int getTamano() {
        return tamano;
    }
}