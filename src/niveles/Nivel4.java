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

public class Nivel4 extends NivelBase {

    public Nivel4() {
        super(4, 8, Universo.HOGWARTS, 120, SIN_LIMITE);
    }

    @Override
    protected void colocarElementos(tablero t) {
        ponerPareja(t, 0, 4, 3, 3, 6);
        ponerPareja(t, 1, 2, 1, 1, 4);
        ponerPareja(t, 2, 4, 6, 7, 5);
        ponerPareja(t, 3, 5, 5, 6, 1);
        ponerPareja(t, 4, 7, 6, 2, 6);
        ponerPareja(t, 5, 1, 2, 4, 1);
        ponerPareja(t, 6, 0, 3, 3, 4);
        ponerPareja(t, 7, 3, 3, 7, 4);
        ponerMuroAbajo(t, 0, 4);
        ponerMuroAbajo(t, 0, 5);
        ponerMuroAbajo(t, 0, 6);
        ponerMuroDerecha(t, 4, 6);
        ponerMuroAbajo(t, 5, 1);
        ponerMuroAbajo(t, 5, 2);
        ponerMuroDerecha(t, 5, 6);
        ponerMuroAbajo(t, 6, 2);
        ponerMuroAbajo(t, 6, 3);
        ponerMuroDerecha(t, 6, 4);
        ponerMuroDerecha(t, 6, 6);
        ponerMuroDerecha(t, 7, 4);
        ponerObstaculo(t, 1, 1);
        ponerObstaculo(t, 3, 1);
        ponerObstaculo(t, 5, 3);
    }
}