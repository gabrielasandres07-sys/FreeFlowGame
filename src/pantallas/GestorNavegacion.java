/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pantallas;

/**
 *
 * @author USER
 */
import java.awt.CardLayout;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.JPanel;

public class GestorNavegacion {

    private final JPanel contenedor;
    private final CardLayout tarjetas = new CardLayout();
    private final Map<String, Pantalla> pantallas = new LinkedHashMap<>();
    private final Deque<Pantalla> pila = new ArrayDeque<>();

    public GestorNavegacion() {
        contenedor = new JPanel(tarjetas);
    }

    public JPanel getContenedor() {
        return contenedor;
    }

    public void registrar(Pantalla pantalla) {
        if (pantallas.containsKey(pantalla.getNombre())) {
            throw new IllegalArgumentException("Pantalla repetida: " + pantalla.getNombre());
        }
        pantallas.put(pantalla.getNombre(), pantalla);
        contenedor.add(pantalla.getPanel(), pantalla.getNombre());
    }

    public boolean estaRegistrada(String nombre) {
        return pantallas.containsKey(nombre);
    }

    public Pantalla getPantalla(String nombre) {
        return pantallas.get(nombre);
    }

    public void ir(String nombre) {
        Pantalla siguiente = buscar(nombre);
        Pantalla actual = pila.peek();
        if (actual == siguiente) {
            return;
        }
        if (actual != null) {
            actual.ocultar();
        }
        pila.push(siguiente);
        activar(siguiente);
    }

    public void irSinRegreso(String nombre) {
        Pantalla siguiente = buscar(nombre);
        Pantalla actual = pila.peek();
        if (actual != null) {
            actual.ocultar();
        }
        pila.clear();
        pila.push(siguiente);
        activar(siguiente);
    }

    public boolean regresar() {
        if (pila.size() <= 1) {
            return false;
        }
        pila.pop().ocultar();
        activar(pila.peek());
        return true;
    }

    public boolean puedeRegresar() {
        return pila.size() > 1;
    }

    public Pantalla getActual() {
        return pila.peek();
    }

    public int getProfundidad() {
        return pila.size();
    }

    public void liberarTodo() {
        Pantalla actual = pila.peek();
        if (actual != null) {
            actual.ocultar();
        }
        pila.clear();
        for (Pantalla pantalla : pantallas.values()) {
            pantalla.liberarRecursos();
        }
    }

    private Pantalla buscar(String nombre) {
        Pantalla pantalla = pantallas.get(nombre);
        if (pantalla == null) {
            throw new IllegalArgumentException("Pantalla no registrada: " + nombre);
        }
        return pantalla;
    }

    private void activar(Pantalla pantalla) {
        tarjetas.show(contenedor, pantalla.getNombre());
        pantalla.mostrar();
    }
}