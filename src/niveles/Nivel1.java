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

public class Nivel1 extends NivelBase {

    public Nivel1() {
        super(1, 5, Universo.NARNIA, SIN_LIMITE, SIN_LIMITE);
    }

    @Override
    protected void colocarElementos(tablero t) {
        ponerPareja(t, 0, 0, 0, 4, 1);
        ponerPareja(t, 1, 1, 2, 4, 2);
        ponerPareja(t, 2, 0, 2, 3, 1);
        ponerPareja(t, 3, 1, 4, 4, 3);
        ponerPareja(t, 4, 0, 4, 3, 3);
    }
}