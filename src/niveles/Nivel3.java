/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package niveles;

/**
 *
 * @author USER
 */

import juego.tablero;

public class Nivel3 extends NivelBase {

    public Nivel3() {
        super(3, 7, Universo.HOGWARTS, 150, SIN_LIMITE);
    }

    @Override
    protected void colocarElementos(tablero t) {
        ponerPareja(t, 0, 4, 0, 6, 2);
        ponerPareja(t, 1, 1, 6, 0, 2);
        ponerPareja(t, 2, 1, 1, 3, 4);
        ponerPareja(t, 3, 0, 1, 3, 2);
        ponerPareja(t, 4, 4, 5, 1, 4);
        ponerPareja(t, 5, 5, 1, 5, 6);
        ponerPareja(t, 6, 5, 5, 3, 0);
        ponerMuroAbajo(t, 0, 3);
        ponerMuroAbajo(t, 0, 4);
        ponerMuroAbajo(t, 0, 5);
        ponerMuroAbajo(t, 1, 1);
        ponerMuroAbajo(t, 1, 2);
        ponerMuroDerecha(t, 2, 2);
        ponerMuroDerecha(t, 3, 2);
        ponerMuroAbajo(t, 4, 5);
        ponerMuroAbajo(t, 4, 6);
        ponerObstaculo(t, 2, 4);
        ponerObstaculo(t, 3, 5);
    }
}