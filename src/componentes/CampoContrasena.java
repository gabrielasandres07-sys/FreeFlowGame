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
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JPasswordField;

public class CampoContrasena extends JPanel {

    private static final char OCULTO = '\u2022';

    private final JPasswordField campo;
    private final JButton botonOjo;
    private boolean contrasenaVisible;

    public CampoContrasena() {
        super(new BorderLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 8));

        campo = new JPasswordField();
        campo.setOpaque(false);
        campo.setBorder(null);
        campo.setForeground(RecursosImagenes.TEXTO);
        campo.setCaretColor(RecursosImagenes.DORADO_CLARO);
        campo.putClientProperty("caretWidth", 3);
        campo.setFont(RecursosImagenes.getFuenteTexto(17f));
        campo.setEchoChar(OCULTO);
        campo.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                repaint();
            }
        });

        botonOjo = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                dibujarOjo((Graphics2D) g, getWidth(), getHeight());
            }
        };
        botonOjo.setPreferredSize(new Dimension(44, 44));
        botonOjo.setContentAreaFilled(false);
        botonOjo.setBorderPainted(false);
        botonOjo.setFocusPainted(false);
        botonOjo.setFocusable(false);
        botonOjo.setOpaque(false);
        botonOjo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botonOjo.addActionListener(e -> setContrasenaVisible(!contrasenaVisible));

        setCursor(Cursor.getPredefinedCursor(Cursor.TEXT_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                campo.requestFocusInWindow();
            }
        });

        add(campo, BorderLayout.CENTER);
        add(botonOjo, BorderLayout.EAST);
    }

    public String getTexto() {
        return new String(campo.getPassword());
    }

    public void limpiar() {
        campo.setText("");
        setContrasenaVisible(false);
    }

    public void enfocar() {
        campo.requestFocusInWindow();
    }

    public boolean isContrasenaVisible() {
        return contrasenaVisible;
    }

    public void setContrasenaVisible(boolean visible) {
        contrasenaVisible = visible;
        campo.setEchoChar(visible ? (char) 0 : OCULTO);
        botonOjo.repaint();
    }

    public void addActionListener(ActionListener accion) {
        campo.addActionListener(accion);
    }

    public JPasswordField getCampo() {
        return campo;
    }

    private void dibujarOjo(Graphics2D g, int ancho, int alto) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int cx = ancho / 2;
        int cy = alto / 2;
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(contrasenaVisible ? RecursosImagenes.DORADO : RecursosImagenes.DORADO_OSCURO);
        Path2D ojo = new Path2D.Double();
        ojo.moveTo(cx - 11, cy);
        ojo.quadTo(cx, cy - 11, cx + 11, cy);
        ojo.quadTo(cx, cy + 11, cx - 11, cy);
        g2.draw(ojo);
        g2.fillOval(cx - 3, cy - 3, 7, 7);
        if (!contrasenaVisible) {
            g2.drawLine(cx - 10, cy + 9, cx + 10, cy - 9);
        }
        g2.dispose();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        RecursosImagenes.pintarCaja(g2, getWidth(), getHeight(), campo.hasFocus());
        g2.dispose();
    }
}