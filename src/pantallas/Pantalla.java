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
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import javax.swing.JComponent;
import javax.swing.JPanel;

public abstract class Pantalla {

    protected final VentanaPrincipal ventana;
    protected final JPanel panel;
    private final String fondo;
    private boolean activa;

    protected Pantalla(VentanaPrincipal ventana, String fondo) {
        this.ventana = ventana;
        this.fondo = fondo;
        panel = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                pintar(g);
            }
        };
        panel.setOpaque(true);
    }

    public abstract String getNombre();

    public JPanel getPanel() {
        return panel;
    }

    public final void mostrar() {
        activa = true;
        alMostrar();
        panel.revalidate();
        panel.repaint();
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

    protected void dibujar(Graphics2D g) {
    }

    public boolean estaActiva() {
        return activa;
    }

    public void repintar() {
        panel.repaint();
    }

    protected int getAncho() {
        return panel.getWidth();
    }

    protected int getAlto() {
        return panel.getHeight();
    }

    protected void agregar(JComponent componente, int x, int y, int ancho, int alto) {
        componente.setBounds(x, y, ancho, alto);
        panel.add(componente);
    }

    private void pintar(Graphics g) {
        Image imagen = RecursosImagenes.getFondo(fondo, panel.getWidth(), panel.getHeight());
        if (imagen != null) {
            g.drawImage(imagen, 0, 0, null);
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        dibujar(g2);
        g2.dispose();
    }
}
