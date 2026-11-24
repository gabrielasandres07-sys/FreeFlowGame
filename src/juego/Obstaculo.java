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

public class Obstaculo extends ElementoJuego {

    private static final long serialVersionUID = 1L;

    private static final Color RELLENO = new Color(122, 128, 140);
    private static final Color BORDE = new Color(70, 74, 84);
    private static final Color BRILLO = new Color(255, 255, 255, 60);

    public Obstaculo(int fila, int columna) {
        super(fila, columna);
    }

    @Override
    public boolean permitePaso(int filaDesde, int columnaDesde, int filaHacia, int columnaHacia, int color) {
        return !estaEn(filaHacia, columnaHacia);
    }

    @Override
    public void dibujar(Graphics2D g, int x0, int y0, int lado) {
        int margen = lado / 8;
        int x = getX(x0, lado) + margen;
        int y = getY(y0, lado) + margen;
        int tamano = lado - margen * 2;
        int curva = lado / 5;
        g.setColor(RELLENO);
        g.fillRoundRect(x, y, tamano, tamano, curva, curva);
        g.setColor(BRILLO);
        g.fillRoundRect(x + 3, y + 3, tamano - 6, tamano / 3, curva, curva);
        g.setStroke(new BasicStroke(Math.max(1.5f, lado / 24f)));
        g.setColor(BORDE);
        g.drawRoundRect(x, y, tamano, tamano, curva, curva);
    }

    @Override
    public String getTipo() {
        return "OBSTACULO";
    }
}