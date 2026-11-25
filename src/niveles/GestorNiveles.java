/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package niveles;

/**
 *
 * @author USER
 */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import juego.JuegoFlowFree;

public class GestorNiveles {

    private final List<NivelBase> niveles;

    public GestorNiveles() {
        niveles = Collections.unmodifiableList(Arrays.asList(
                new Nivel1(), new Nivel2(), new Nivel3(), new Nivel4(), new Nivel5()));
    }

    public NivelBase getNivel(int numero) {
        if (!existe(numero)) {
            throw new IllegalArgumentException("No existe el nivel " + numero);
        }
        return niveles.get(numero - 1);
    }

    public JuegoFlowFree crearJuego(int numero) {
        return getNivel(numero).crearJuego();
    }

    public boolean existe(int numero) {
        return numero >= 1 && numero <= niveles.size();
    }

    public int getTotal() {
        return niveles.size();
    }

    public List<NivelBase> getNiveles() {
        return niveles;
    }

    public List<NivelBase> getNivelesDe(Universo universo) {
        List<NivelBase> resultado = new ArrayList<>();
        for (NivelBase nivel : niveles) {
            if (nivel.getUniverso() == universo) {
                resultado.add(nivel);
            }
        }
        return resultado;
    }

    public Universo getUniverso(int numero) {
        return getNivel(numero).getUniverso();
    }
}