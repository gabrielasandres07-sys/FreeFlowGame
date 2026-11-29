/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package componentes;

/**
 *
 * @author USER
 */

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JSlider;
import javax.swing.plaf.basic.BasicSliderUI;

public class BarraVolumen extends JSlider {

    private static final Color FONDO = new Color(203, 187, 232, 60);
    private static final Color APAGADA = new Color(203, 187, 232, 110);

    public BarraVolumen(int valor) {
        super(0, 100, Math.max(0, Math.min(100, valor)));
        setOpaque(false);
        setFocusable(false);
        setUI(new BasicSliderUI(this) {
            @Override
            public void paintTrack(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int y = trackRect.y + trackRect.height / 2 - 3;
                g2.setColor(FONDO);
                g2.fillRoundRect(trackRect.x, y, trackRect.width, 6, 6, 6);
                int lleno = xPositionForValue(slider.getValue()) - trackRect.x;
                g2.setColor(slider.isEnabled() ? RecursosImagenes.DORADO : APAGADA);
                g2.fillRoundRect(trackRect.x, y, lleno, 6, 6, 6);
            }

            @Override
            public void paintThumb(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(slider.isEnabled() ? RecursosImagenes.DORADO_CLARO : RecursosImagenes.TEXTO_SUAVE);
                g2.fillOval(thumbRect.x, thumbRect.y, thumbRect.width, thumbRect.height);
                g2.setStroke(new BasicStroke(2f));
                g2.setColor(RecursosImagenes.DORADO_OSCURO);
                g2.drawOval(thumbRect.x + 1, thumbRect.y + 1, thumbRect.width - 2, thumbRect.height - 2);
            }

            @Override
            public void paintFocus(Graphics g) {
            }

            @Override
            protected Dimension getThumbSize() {
                return new Dimension(18, 18);
            }
        });
    }
}