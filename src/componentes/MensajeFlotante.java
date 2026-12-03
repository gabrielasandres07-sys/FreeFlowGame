/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package componentes;

/**
 *
 * @author USER
 */

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayDeque;
import java.util.Queue;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class MensajeFlotante extends JComponent {

    public enum Tipo {
        INFO, EXITO, ERROR
    }

    private static class Mensaje {

        private final String espanol;
        private final String ingles;
        private final Tipo tipo;

        Mensaje(String espanol, String ingles, Tipo tipo) {
            this.espanol = espanol;
            this.ingles = ingles;
            this.tipo = tipo;
        }

        String getTexto(boolean enIngles) {
            return enIngles ? ingles : espanol;
        }
    }

    private static final int PASO_MS = 30;
    private static final int ENTRADA_MS = 300;
    private static final int VISIBLE_MS = 2000;
    private static final int SALIDA_MS = 300;
    private static final int DURACION_MS = ENTRADA_MS + VISIBLE_MS + SALIDA_MS;
    private static final int POSICION_Y = 6;
    private static final int ALTO = 38;

    private final Queue<Mensaje> cola = new ArrayDeque<>();
    private final Timer temporizador;
    private Mensaje actual;
    private int tiempo;
    private boolean enIngles;

    public MensajeFlotante() {
        setOpaque(false);
        temporizador = new Timer(PASO_MS, e -> avanzar());
    }

    public void mostrar(String texto, Tipo tipo) {
        mostrar(texto, texto, tipo);
    }

    public void mostrar(String espanol, String ingles, Tipo tipo) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> mostrar(espanol, ingles, tipo));
            return;
        }
        cola.add(new Mensaje(espanol, ingles, tipo));
        if (actual == null) {
            siguiente();
        }
    }

    public void setIngles(boolean enIngles) {
        this.enIngles = enIngles;
        repaint();
    }

    public int getPendientes() {
        return cola.size();
    }

    public void limpiar() {
        cola.clear();
        actual = null;
        temporizador.stop();
        repaint();
    }

    private void siguiente() {
        actual = cola.poll();
        tiempo = 0;
        if (actual == null) {
            temporizador.stop();
        } else {
            temporizador.start();
        }
        repaint();
    }

    private void avanzar() {
        tiempo += PASO_MS;
        if (tiempo >= DURACION_MS) {
            siguiente();
        } else {
            repaint();
        }
    }

    private float getOpacidad() {
        if (tiempo < ENTRADA_MS) {
            return (float) tiempo / ENTRADA_MS;
        }
        if (tiempo > ENTRADA_MS + VISIBLE_MS) {
            return Math.max(0f, (float) (DURACION_MS - tiempo) / SALIDA_MS);
        }
        return 1f;
    }

    private Color getColorBorde(Tipo tipo) {
        switch (tipo) {
            case EXITO:
                return RecursosImagenes.EXITO;
            case ERROR:
                return RecursosImagenes.ERROR;
            default:
                return RecursosImagenes.DORADO;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (actual == null) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        float opacidad = getOpacidad();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacidad));

        g2.setFont(RecursosImagenes.getFuenteSubtitulo(15f));
        FontMetrics medidas = g2.getFontMetrics();
        String texto = actual.getTexto(enIngles);
        int ancho = Math.min(getWidth() - 40, medidas.stringWidth(texto) + 64);
        int x = (getWidth() - ancho) / 2;
        int y = POSICION_Y - (int) ((1 - opacidad) * 20);
        Color borde = getColorBorde(actual.tipo);

        g2.setColor(new Color(20, 13, 44, 235));
        g2.fillRoundRect(x, y, ancho, ALTO, ALTO, ALTO);
        g2.setStroke(new BasicStroke(2f));
        g2.setColor(borde);
        g2.drawRoundRect(x, y, ancho, ALTO, ALTO, ALTO);
        g2.fillOval(x + 18, y + ALTO / 2 - 5, 10, 10);

        g2.setColor(RecursosImagenes.TEXTO);
        int textoY = y + (ALTO - medidas.getHeight()) / 2 + medidas.getAscent();
        g2.drawString(texto, x + 40, textoY);
        g2.dispose();
    }
}