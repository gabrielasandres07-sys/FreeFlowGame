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
    }
}