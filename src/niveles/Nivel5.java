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

public class Nivel5 extends NivelBase {

    public Nivel5() {
        super(5, 9, Universo.STAR_WARS, 90, 3);
    }

    @Override
    protected void colocarElementos(tablero t) {
        ponerPareja(t, 0, 1, 5, 3, 8);
        ponerPareja(t, 1, 6, 5, 4, 8);
        ponerPareja(t, 2, 2, 8, 0, 4);
        ponerPareja(t, 3, 5, 3, 1, 1);
        ponerPareja(t, 4, 6, 4, 3, 0);
        ponerPareja(t, 5, 5, 8, 7, 1);
        ponerPareja(t, 6, 4, 6, 1, 2);
        ponerPareja(t, 7, 8, 8, 6, 0);
        ponerPareja(t, 8, 3, 6, 2, 0);
        ponerMuroDerecha(t, 1, 1);
        ponerMuroDerecha(t, 2, 1);
        ponerMuroDerecha(t, 3, 6);
        ponerMuroDerecha(t, 4, 6);
        ponerMuroAbajo(t, 5, 2);
        ponerMuroAbajo(t, 5, 3);
        ponerMuroAbajo(t, 5, 4);
        ponerMuroAbajo(t, 5, 5);
        ponerMuroAbajo(t, 5, 6);
        ponerMuroDerecha(t, 5, 6);
        ponerMuroDerecha(t, 5, 7);
        ponerMuroDerecha(t, 6, 0);
        ponerMuroAbajo(t, 6, 3);
        ponerMuroAbajo(t, 6, 4);
        ponerMuroDerecha(t, 6, 7);
        ponerMuroDerecha(t, 7, 0);
        ponerObstaculo(t, 1, 4);
        ponerObstaculo(t, 1, 7);
        ponerObstaculo(t, 2, 5);
        ponerObstaculo(t, 4, 5);
    }
}