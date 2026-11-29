/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dialogos;

/**
 *
 * @author USER
 */

import Main.VentanaPrincipal;
import componentes.BotonImagen;
import componentes.RecursosImagenes;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.KeyStroke;
import javax.swing.plaf.basic.BasicSliderUI;
import usuarios.Preferencias;
import usuarios.Usuario;

public class DialogoPausa extends JDialog {

    public enum Opcion {
        REANUDAR, REINICIAR, SALIR
    }

    private static final int ANCHO = 340;
    private static final int ALTO = 480;
    private static final int CURVA = 36;

    private final VentanaPrincipal ventana;
    private final Preferencias preferencias;
    private final JSlider barraMusica;
    private final JSlider barraEfectos;
    private final BotonImagen botonSonido;
    private boolean silenciado;
    private Opcion opcion = Opcion.REANUDAR;

    public DialogoPausa(VentanaPrincipal ventana) {
        super(ventana, true);
        this.ventana = ventana;
        Usuario usuario = ventana.getGestorUsuarios().getUsuarioActual();
        preferencias = usuario == null ? null : usuario.getPreferencias();
        silenciado = preferencias != null && preferencias.estaSilenciado();
        setUndecorated(true);

        JPanel fondo = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                pintarFondo((Graphics2D) g);
            }
        };
        fondo.setOpaque(false);
        fondo.setPreferredSize(new Dimension(ANCHO, ALTO));

        BotonImagen botonReanudar = new BotonImagen(ventana.texto("Reanudar", "Resume"), BotonImagen.Estilo.PRINCIPAL);
        BotonImagen botonReiniciar = new BotonImagen(ventana.texto("Reiniciar nivel", "Restart level"), BotonImagen.Estilo.SECUNDARIO);
        BotonImagen botonSalir = new BotonImagen(ventana.texto("Guardar y salir al mapa", "Save and exit to map"), BotonImagen.Estilo.SECUNDARIO);
        botonSalir.setFont(RecursosImagenes.getFuenteSubtitulo(17f));
        barraMusica = crearBarra(preferencias == null ? 70 : preferencias.getVolumenMusica());
        barraEfectos = crearBarra(preferencias == null ? 80 : preferencias.getVolumenEfectos());
        botonSonido = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
        botonSonido.setFont(RecursosImagenes.getFuenteSubtitulo(16f));

        colocar(fondo, botonReanudar, 30, 92, 280, 56);
        colocar(fondo, botonReiniciar, 30, 160, 280, 48);
        colocar(fondo, botonSalir, 30, 218, 280, 48);
        colocar(fondo, barraMusica, 120, 326, 190, 30);
        colocar(fondo, barraEfectos, 120, 370, 190, 30);
        colocar(fondo, botonSonido, 30, 414, 280, 42);

        botonReanudar.addActionListener(e -> elegir(Opcion.REANUDAR));
        botonReiniciar.addActionListener(e -> elegir(Opcion.REINICIAR));
        botonSalir.addActionListener(e -> elegir(Opcion.SALIR));
        botonSonido.addActionListener(e -> {
            silenciado = !silenciado;
            actualizarSonido();
            aplicarAudio();
        });
        barraMusica.addChangeListener(e -> {
            fondo.repaint();
            aplicarAudio();
        });
        barraEfectos.addChangeListener(e -> {
            fondo.repaint();
            aplicarAudio();
        });
        actualizarSonido();

        getRootPane().registerKeyboardAction(e -> elegir(Opcion.REANUDAR),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        setContentPane(fondo);
        pack();
        try {
            setShape(new RoundRectangle2D.Double(0, 0, ANCHO, ALTO, CURVA, CURVA));
        } catch (UnsupportedOperationException e) {
            setShape(null);
        }
        setLocationRelativeTo(ventana);
    }

    public Opcion mostrar() {
        setVisible(true);
        return opcion;
    }

    private void colocar(JPanel fondo, JComponent componente, int x, int y, int ancho, int alto) {
        componente.setBounds(x, y, ancho, alto);
        fondo.add(componente);
    }

    private void elegir(Opcion elegida) {
        opcion = elegida;
        guardarAudio();
        dispose();
    }

    private void actualizarSonido() {
        botonSonido.setText(silenciado
                ? ventana.texto("Sonido: apagado", "Sound: off")
                : ventana.texto("Sonido: encendido", "Sound: on"));
        barraMusica.setEnabled(!silenciado);
        barraEfectos.setEnabled(!silenciado);
        repaint();
    }

    private void aplicarAudio() {
        if (preferencias == null) {
            return;
        }
        preferencias.setVolumenMusica(barraMusica.getValue());
        preferencias.setVolumenEfectos(barraEfectos.getValue());
        preferencias.setSilenciado(silenciado);
        ventana.getGestorSonido().actualizarVolumen();
    }

    private void guardarAudio() {
        if (preferencias == null) {
            return;
        }
        aplicarAudio();
        ventana.getGestorUsuarios().guardarUsuarioActual();
    }

    private JSlider crearBarra(int valor) {
        JSlider barra = new JSlider(0, 100, valor);
        barra.setOpaque(false);
        barra.setFocusable(false);
        barra.setUI(new BasicSliderUI(barra) {
            @Override
            public void paintTrack(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int y = trackRect.y + trackRect.height / 2 - 3;
                g2.setColor(new Color(203, 187, 232, 60));
                g2.fillRoundRect(trackRect.x, y, trackRect.width, 6, 6, 6);
                int lleno = xPositionForValue(slider.getValue()) - trackRect.x;
                g2.setColor(slider.isEnabled() ? RecursosImagenes.DORADO : new Color(203, 187, 232, 110));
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
        return barra;
    }

    private void pintarFondo(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(RecursosImagenes.MORADO_OSCURO);
        g.fillRoundRect(0, 0, ANCHO, ALTO, CURVA, CURVA);
        g.setStroke(new BasicStroke(3f));
        g.setColor(RecursosImagenes.DORADO);
        g.drawRoundRect(2, 2, ANCHO - 4, ALTO - 4, CURVA, CURVA);

        g.setFont(RecursosImagenes.getFuenteTitulo(34f));
        centrar(g, ventana.texto("Pausa", "Paused"), 66, new Color(122, 74, 18), 3);
        centrar(g, ventana.texto("Pausa", "Paused"), 66, RecursosImagenes.DORADO, 0);

        g.setStroke(new BasicStroke(1f));
        g.setColor(new Color(201, 151, 63, 120));
        g.drawLine(30, 284, ANCHO - 30, 284);
        g.setFont(RecursosImagenes.getFuenteSubtitulo(17f));
        g.setColor(RecursosImagenes.DORADO);
        g.drawString(ventana.texto("Audio", "Audio"), 30, 312);

        g.setFont(RecursosImagenes.getFuenteTexto(15f));
        g.setColor(silenciado ? RecursosImagenes.TEXTO_SUAVE : RecursosImagenes.TEXTO);
        g.drawString(ventana.texto("Música", "Music") + " " + barraMusica.getValue() + "%", 30, 346);
        g.drawString(ventana.texto("Efectos", "Effects") + " " + barraEfectos.getValue() + "%", 30, 390);
    }

    private void centrar(Graphics2D g, String texto, int y, Color color, int sombra) {
        FontMetrics medidas = g.getFontMetrics();
        g.setColor(color);
        g.drawString(texto, (ANCHO - medidas.stringWidth(texto)) / 2, y + sombra);
    }
}