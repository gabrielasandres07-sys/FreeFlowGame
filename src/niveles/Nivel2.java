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

public class Nivel2 extends NivelBase {

    public Nivel2() {
        super(2, 6, Universo.NARNIA, SIN_LIMITE, SIN_LIMITE);
    }

    @Override
    protected void colocarElementos(tablero t) {
        ponerPareja(t, 0, 0, 5, 2, 4);
        ponerPareja(t, 1, 0, 2, 1, 4);
        ponerPareja(t, 2, 4, 2, 3, 0);
        ponerPareja(t, 3, 5, 3, 3, 4);
        ponerPareja(t, 4, 4, 1, 1, 0);
        ponerPareja(t, 5, 4, 4, 0, 0);
        ponerMuroAbajo(t, 2, 0);
        ponerMuroAbajo(t, 2, 1);
        ponerMuroAbajo(t, 2, 4);
        ponerMuroAbajo(t, 2, 5);
        ponerMuroDerecha(t, 4, 2);
        ponerMuroDerecha(t, 5, 2);
    }
}