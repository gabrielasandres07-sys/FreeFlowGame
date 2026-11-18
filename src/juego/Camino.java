/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package juego;

/**
 *
 * @author USER
 */
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
public class Camino implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int color;
    private final List<Celda> celdas = new ArrayList<>();

    public Camino(int color) {
        this.color = color;
    }

   
    public void iniciar(Celda punto) {
        if (!punto.esPunto() || punto.getColorPunto() != color) {
            throw new IllegalArgumentException("El camino debe iniciar en un punto de su color");
        }
        borrar();
        celdas.add(punto);
    }
    public boolean extenderA(Celda celda) {
        if (celdas.isEmpty()) {
            return false;
        }

        if (contiene(celda)) {
            return retrocederHasta(celda);
        }

        if (estaCompleto()) {
            return false;
        }

        if (!getUltima().esVecinaDe(celda) || celda.esBloqueada()) {
            return false;
        }

        if (celda.esPunto() && celda.getColorPunto() != color) {
            return false;
        }

        celdas.add(celda);
        celda.setColorCamino(color);
        return true;
    }

    public boolean retrocederHasta(Celda celda) {
        int indice = celdas.indexOf(celda);
        if (indice == -1 || indice == celdas.size() - 1) {
            return false;
        }
        while (celdas.size() > indice + 1) {
            Celda quitada = celdas.remove(celdas.size() - 1);
            quitada.limpiarCamino();
        }
        return true;
    }

 
    public void cortarEn(Celda celda) {
        int indice = celdas.indexOf(celda);
        if (indice <= 0) {
         
            return;
        }
        while (celdas.size() > indice) {
            Celda quitada = celdas.remove(celdas.size() - 1);
            quitada.limpiarCamino();
        }
    }

    public void borrar() {
        for (Celda c : celdas) {
            c.limpiarCamino();
        }
        celdas.clear();
    }

    public boolean estaCompleto() {
        if (celdas.size() < 2) {
            return false;
        }
        Celda ultima = getUltima();
        return ultima.esPunto() && ultima.getColorPunto() == color && ultima != celdas.get(0);
    }

    public boolean contiene(Celda celda) {
        return celdas.contains(celda);
    }

    public boolean estaVacio() {
        return celdas.isEmpty();
    }

    public Celda getUltima() {
        return celdas.isEmpty() ? null : celdas.get(celdas.size() - 1);
    }

    public int getColor() {
        return color;
    }

    public int getLongitud() {
        return celdas.size();
    }

   
    public List<Celda> getCeldas() {
        return Collections.unmodifiableList(celdas);
    }

    @Override
    public String toString() {
        return "Camino{color=" + color + ", celdas=" + celdas + "}";
    }
}

