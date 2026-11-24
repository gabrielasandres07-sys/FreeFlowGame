/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package juego;

/**
 *
 * @author USER
 */
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

public class Muro extends ElementoJuego {

    private static final long serialVersionUID = 1L;

    private static final Color COLOR_MURO = new Color(240, 214, 150);

    public enum Lado {
        DERECHA, ABAJO
    }

    private final Lado lado;

    public Muro(int fila, int columna, Lado lado) {
        super(fila, columna);
        if (lado == null) {
            throw new IllegalArgumentException("El muro necesita un lado");
        }
        this.lado = lado;
    }

    @Override
    public boolean permitePaso(int filaDesde, int columnaDesde, int filaHacia, int columnaHacia, int color) {
        boolean ida = estaEn(filaDesde, columnaDesde) && filaHacia == getFilaVecina() && columnaHacia == getColumnaVecina();
        boolean vuelta = estaEn(filaHacia, columnaHacia) && filaDesde == getFilaVecina() && columnaDesde == getColumnaVecina();
        return !ida && !vuelta;
    }

    @Override
    public void dibujar(Graphics2D g, int x0, int y0, int ladoCelda) {
        int x = getX(x0, ladoCelda);
        int y = getY(y0, ladoCelda);
        g.setColor(COLOR_MURO);
        g.setStroke(new BasicStroke(Math.max(4f, ladoCelda / 7f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (lado == Lado.DERECHA) {
            g.drawLine(x + ladoCelda, y, x + ladoCelda, y + ladoCelda);
        } else {
            g.drawLine(x, y + ladoCelda, x + ladoCelda, y + ladoCelda);
        }
    }

    @Override
    public String getTipo() {
        return "MURO";
    }

    public int getFilaVecina() {
        return lado == Lado.ABAJO ? fila + 1 : fila;
    }

    public int getColumnaVecina() {
        return lado == Lado.DERECHA ? columna + 1 : columna;
    }

    public Lado getLado() {
        return lado;
    }

    @Override
    public String toString() {
        return getTipo() + "(" + fila + "," + columna + ", " + lado + ")";
    }
}