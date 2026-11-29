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
import java.awt.Cursor;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;

public class BotonImagen extends JButton {

    public enum Estilo {
        PRINCIPAL, SECUNDARIO, ENLACE
    }

    private static final Color TEXTO_PRINCIPAL = new Color(59, 35, 6);
    private static final Color DORADO_ARRIBA = new Color(255, 217, 120);
    private static final Color DORADO_ABAJO = new Color(227, 165, 58);
    private static final Color FONDO_SECUNDARIO = new Color(20, 13, 44, 225);

    private static Runnable sonidoClic;

    private final Estilo estilo;
    private Image imagen;
    private boolean encima;

    public BotonImagen(String texto) {
        this(texto, Estilo.PRINCIPAL);
    }

    public BotonImagen(String texto, Estilo estilo) {
        super(texto);
        this.estilo = estilo;
        addActionListener(e -> {
            if (sonidoClic != null) {
                sonidoClic.run();
            }
        });
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFont(estilo == Estilo.ENLACE
                ? RecursosImagenes.getFuenteTexto(15f)
                : RecursosImagenes.getFuenteSubtitulo(19f));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                encima = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                encima = false;
                repaint();
            }
        });
    }

    public static void setSonidoClic(Runnable sonido) {
        sonidoClic = sonido;
    }

    public Estilo getEstilo() {
        return estilo;
    }

    public void setImagen(Image imagen) {
        this.imagen = imagen;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (!isEnabled()) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
        }
        int ancho = getWidth();
        int alto = getHeight();
        boolean presionado = getModel().isPressed();
        Color colorTexto;
        switch (estilo) {
            case PRINCIPAL:
                Color arriba = encima ? new Color(255, 230, 150) : DORADO_ARRIBA;
                Color abajo = presionado ? DORADO_ABAJO.darker() : DORADO_ABAJO;
                g2.setPaint(new GradientPaint(0, 0, arriba, 0, alto, abajo));
                g2.fillRoundRect(1, 1, ancho - 2, alto - 2, alto, alto);
                g2.setStroke(new BasicStroke(2f));
                g2.setColor(RecursosImagenes.DORADO_CLARO);
                g2.drawRoundRect(1, 1, ancho - 3, alto - 3, alto - 2, alto - 2);
                colorTexto = TEXTO_PRINCIPAL;
                break;
            case SECUNDARIO:
                g2.setColor(presionado ? RecursosImagenes.MORADO : encima ? RecursosImagenes.MORADO_CLARO : FONDO_SECUNDARIO);
                g2.fillRoundRect(1, 1, ancho - 2, alto - 2, alto, alto);
                g2.setStroke(new BasicStroke(2f));
                g2.setColor(encima ? RecursosImagenes.DORADO : RecursosImagenes.DORADO_OSCURO);
                g2.drawRoundRect(1, 1, ancho - 3, alto - 3, alto - 2, alto - 2);
                colorTexto = RecursosImagenes.DORADO;
                break;
            default:
                colorTexto = encima ? RecursosImagenes.DORADO_CLARO : RecursosImagenes.DORADO;
                break;
        }

        String texto = getText() == null ? "" : getText();
        g2.setFont(getFont());
        FontMetrics medidas = g2.getFontMetrics();
        int anchoTexto = medidas.stringWidth(texto);
        int lado = imagen == null ? 0 : alto - 16;
        int separacion = imagen != null && !texto.isEmpty() ? 10 : 0;
        int x = (ancho - (lado + separacion + anchoTexto)) / 2;
        if (imagen != null) {
            g2.drawImage(imagen, x, (alto - lado) / 2, lado, lado, null);
            x += lado + separacion;
        }
        int y = (alto - medidas.getHeight()) / 2 + medidas.getAscent();
        g2.setColor(colorTexto);
        g2.drawString(texto, x, y);
        if (estilo == Estilo.ENLACE && encima) {
            g2.drawLine(x, y + 3, x + anchoTexto, y + 3);
        }
        g2.dispose();
    }
}