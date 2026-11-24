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

public class Punto extends ElementoJuego {

    private static final long serialVersionUID = 1L;

    private final int color;

    public Punto(int fila, int columna, int color) {
        super(fila, columna);
        if (color < 0) {
            throw new IllegalArgumentException("El color no puede ser negativo");
        }
        this.color = color;
    }

    @Override
    public boolean permitePaso(int filaDesde, int columnaDesde, int filaHacia, int columnaHacia, int color) {
        return !estaEn(filaHacia, columnaHacia) || this.color == color;
    }

    @Override
    public void dibujar(Graphics2D g, int x0, int y0, int lado) {
        int diametro = lado * 7 / 10;
        int x = getX(x0, lado) + (lado - diametro) / 2;
        int y = getY(y0, lado) + (lado - diametro) / 2;
        g.setColor(JuegoFlowFree.colorDe(color));
        g.fillOval(x, y, diametro, diametro);
        g.setStroke(new BasicStroke(Math.max(1.5f, lado / 20f)));
        g.setColor(new Color(255, 255, 255, 200));
        g.drawOval(x, y, diametro, diametro);
    }

    @Override
    public String getTipo() {
        return "PUNTO";
    }

    public boolean esPareja(Punto otro) {
        return otro != null && otro != this && otro.color == color;
    }

    public int getColor() {
        return color;
    }

    @Override
    public String toString() {
        return getTipo() + "(" + fila + "," + columna + ", color " + color + ")";
    }
}