/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package pantallas;

/**
 *
 * @author USER
 */

import Main.VentanaPrincipal;
import componentes.RecursosImagenes;
import java.awt.Graphics;
import java.awt.Image;
import javax.swing.JPanel;

public abstract class Pantalla extends JPanel {

    protected final VentanaPrincipal ventana;
    private final String fondo;
    private boolean activa;

    protected Pantalla(VentanaPrincipal ventana, String fondo) {
        this.ventana = ventana;
        this.fondo = fondo;
        setLayout(null);
        setOpaque(true);
    }

    public abstract String getNombre();

    public final void mostrar() {
        activa = true;
        alMostrar();
        revalidate();
        repaint();
    }

    public final void ocultar() {
        activa = false;
        alOcultar();
    }

    public void liberarRecursos() {
    }

    protected void alMostrar() {
    }

    protected void alOcultar() {
    }

    public boolean estaActiva() {
        return activa;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Image imagen = RecursosImagenes.getFondo(fondo, getWidth(), getHeight());
        if (imagen != null) {
            g.drawImage(imagen, 0, 0, null);
        }
    }
}
