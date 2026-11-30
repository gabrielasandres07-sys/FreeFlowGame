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
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public abstract class Pantalla {

    protected final VentanaPrincipal ventana;
    protected final JPanel panel;
    private String fondo;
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
        if (usaMusicaDeMenu()) {
            ventana.getGestorSonido().reproducirMenu();
        }
        actualizarTextos();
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

    protected boolean usaMusicaDeMenu() {
        return true;
    }

    protected void alMostrar() {
    }

    protected void alOcultar() {
    }

    public void actualizarTextos() {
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

    protected void setFondo(String fondo) {
        if (fondo != null && !fondo.equals(this.fondo)) {
            this.fondo = fondo;
            panel.repaint();
        }
    }

    protected void agregar(JComponent componente, int x, int y, int ancho, int alto) {
        componente.setBounds(x, y, ancho, alto);
        panel.add(componente);
    }

    protected JTextField crearCampoTexto() {
        JTextField campo = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                RecursosImagenes.pintarCaja(g2, getWidth(), getHeight(), hasFocus());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        campo.setOpaque(false);
        campo.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 18));
        campo.setForeground(RecursosImagenes.TEXTO);
        campo.setCaretColor(RecursosImagenes.DORADO_CLARO);
        campo.putClientProperty("caretWidth", 3);
        campo.setFont(RecursosImagenes.getFuenteTexto(17f));
        campo.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                campo.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                campo.repaint();
            }
        });
        return campo;
    }

    protected JLabel crearEtiqueta() {
        JLabel etiqueta = new JLabel();
        etiqueta.setForeground(RecursosImagenes.TEXTO_SUAVE);
        etiqueta.setFont(RecursosImagenes.getFuenteSubtitulo(15f));
        return etiqueta;
    }

    protected void dibujarTextoCentrado(Graphics2D g, String texto, int y) {
        FontMetrics medidas = g.getFontMetrics();
        g.drawString(texto, (getAncho() - medidas.stringWidth(texto)) / 2, y);
    }

    protected void dibujarTitulo(Graphics2D g, String texto, int y, float tamano) {
        g.setFont(RecursosImagenes.getFuenteTitulo(tamano));
        g.setColor(new Color(122, 74, 18));
        dibujarTextoCentrado(g, texto, y + 3);
        g.setColor(RecursosImagenes.DORADO);
        dibujarTextoCentrado(g, texto, y);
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