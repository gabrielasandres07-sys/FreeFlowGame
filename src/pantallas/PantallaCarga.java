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
import java.awt.RenderingHints;
import javax.swing.Timer;

public class PantallaCarga extends Pantalla {

    public static final String NOMBRE = "carga";
    private static final int DURACION_MS = 1800;
    private static final int PASO_MS = 30;

    private final Timer temporizador;
    private int transcurrido;

    public PantallaCarga(VentanaPrincipal ventana) {
        super(ventana, "menu");
        temporizador = new Timer(PASO_MS, e -> avanzar());
    }

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    @Override
    protected void alMostrar() {
        transcurrido = 0;
        temporizador.start();
    }

    @Override
    protected void alOcultar() {
        temporizador.stop();
    }

    @Override
    public void liberarRecursos() {
        temporizador.stop();
    }

    private void avanzar() {
        transcurrido += PASO_MS;
        repaint();
        if (transcurrido >= DURACION_MS) {
            temporizador.stop();
            ventana.terminarCarga();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int ancho = getWidth();
        int centroY = getHeight() / 2;

        g2.setFont(RecursosImagenes.getFuenteTitulo(52f));
        String titulo = "FreeFlow";
        FontMetrics medidas = g2.getFontMetrics();
        int x = (ancho - medidas.stringWidth(titulo)) / 2;
        g2.setColor(new Color(122, 74, 18));
        g2.drawString(titulo, x, centroY - 40 + 3);
        g2.setColor(RecursosImagenes.DORADO);
        g2.drawString(titulo, x, centroY - 40);

        g2.setFont(RecursosImagenes.getFuenteTexto(16f));
        String subtitulo = ventana.texto("Conecta los mundos", "Connect the worlds");
        medidas = g2.getFontMetrics();
        g2.setColor(RecursosImagenes.TEXTO_SUAVE);
        g2.drawString(subtitulo, (ancho - medidas.stringWidth(subtitulo)) / 2, centroY);

        int barraAncho = 240;
        int barraX = (ancho - barraAncho) / 2;
        int barraY = centroY + 60;
        g2.setColor(RecursosImagenes.MORADO_OSCURO);
        g2.fillRoundRect(barraX, barraY, barraAncho, 14, 14, 14);
        g2.setColor(RecursosImagenes.DORADO);
        int progreso = Math.min(barraAncho, barraAncho * transcurrido / DURACION_MS);
        g2.fillRoundRect(barraX, barraY, progreso, 14, 14, 14);
        g2.setColor(RecursosImagenes.DORADO_OSCURO);
        g2.drawRoundRect(barraX, barraY, barraAncho, 14, 14, 14);
        g2.dispose();
    }
}
