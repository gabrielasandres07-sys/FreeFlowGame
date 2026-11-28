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
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import juego.Puntaje;

public class DialogoResultado extends JDialog {

    public enum Opcion {
        SIGUIENTE, REPETIR, MAPA
    }

    private static final int ANCHO = 340;
    private static final int ALTO = 540;
    private static final int CURVA = 36;
    private static final int DATOS_Y = 214;

    private final VentanaPrincipal ventana;
    private final boolean gano;
    private final boolean juegoCompletado;
    private final boolean nuevoRecord;
    private final boolean porTiempo;
    private final int nivel;
    private final int estrellas;
    private final int segundos;
    private final int fallos;
    private final int movimientos;
    private final int puntos;
    private final int estrellasTotales;
    private final int puntajeTotal;
    private Opcion opcion = Opcion.MAPA;

    private DialogoResultado(VentanaPrincipal ventana, boolean gano, boolean juegoCompletado, boolean nuevoRecord,
            boolean porTiempo, int nivel, int estrellas, int segundos, int fallos, int movimientos, int puntos,
            int estrellasTotales, int puntajeTotal, boolean haySiguiente) {
        super(ventana, true);
        this.ventana = ventana;
        this.gano = gano;
        this.juegoCompletado = juegoCompletado;
        this.nuevoRecord = nuevoRecord;
        this.porTiempo = porTiempo;
        this.nivel = nivel;
        this.estrellas = estrellas;
        this.segundos = segundos;
        this.fallos = fallos;
        this.movimientos = movimientos;
        this.puntos = puntos;
        this.estrellasTotales = estrellasTotales;
        this.puntajeTotal = puntajeTotal;
        setUndecorated(true);

        JPanel fondo = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                pintarFondo((Graphics2D) g);
            }
        };
        fondo.setOpaque(false);
        fondo.setPreferredSize(new Dimension(ANCHO, ALTO));

        int y = 352;
        if (gano && haySiguiente) {
            BotonImagen botonSiguiente = new BotonImagen(ventana.texto("Siguiente nivel", "Next level"), BotonImagen.Estilo.PRINCIPAL);
            colocar(fondo, botonSiguiente, 30, y, 280, 54);
            botonSiguiente.addActionListener(e -> elegir(Opcion.SIGUIENTE));
            y += 64;
        }
        BotonImagen botonRepetir = new BotonImagen(gano ? ventana.texto("Jugar otra vez", "Play again")
                : ventana.texto("Reintentar", "Try again"),
                gano && haySiguiente ? BotonImagen.Estilo.SECUNDARIO : BotonImagen.Estilo.PRINCIPAL);
        colocar(fondo, botonRepetir, 30, y, 280, gano && haySiguiente ? 46 : 54);
        botonRepetir.addActionListener(e -> elegir(Opcion.REPETIR));
        y += gano && haySiguiente ? 56 : 64;
        BotonImagen botonMapa = new BotonImagen(ventana.texto("Volver al mapa", "Back to map"), BotonImagen.Estilo.SECUNDARIO);
        colocar(fondo, botonMapa, 30, y, 280, 46);
        botonMapa.addActionListener(e -> elegir(Opcion.MAPA));

        getRootPane().registerKeyboardAction(e -> elegir(Opcion.MAPA),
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

    public static DialogoResultado ganado(VentanaPrincipal ventana, int nivel, Puntaje puntaje, int movimientos,
            boolean nuevoRecord, boolean haySiguiente, int estrellasTotales, int puntajeTotal) {
        return new DialogoResultado(ventana, true, !haySiguiente, nuevoRecord, false, nivel, puntaje.getEstrellas(),
                puntaje.getSegundosUsados(), puntaje.getFallos(), movimientos, puntaje.getPuntos(),
                estrellasTotales, puntajeTotal, haySiguiente);
    }

    public static DialogoResultado perdido(VentanaPrincipal ventana, int nivel, boolean porTiempo, int segundos,
            int fallos, int movimientos) {
        return new DialogoResultado(ventana, false, false, false, porTiempo, nivel, 0, segundos, fallos, movimientos,
                0, 0, 0, false);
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
        dispose();
    }

    private String formatearTiempo(int total) {
        return (total / 60) + ":" + String.format("%02d", total % 60);
    }

    private String getTitulo() {
        if (juegoCompletado) {
            return ventana.texto("¡Viaje completado!", "Journey complete!");
        }
        return gano ? ventana.texto("¡Nivel " + nivel + " superado!", "Level " + nivel + " cleared!")
                : ventana.texto("Nivel perdido", "Level lost");
    }

    private String getSubtitulo() {
        if (juegoCompletado) {
            return ventana.texto("Superaste los cinco niveles", "You cleared all five levels");
        }
        if (gano) {
            return ventana.texto("El siguiente nivel ya está abierto", "The next level is now open");
        }
        return porTiempo ? ventana.texto("Se acabó el tiempo", "Time is up")
                : ventana.texto("Llegaste al límite de fallos", "You reached the mistake limit");
    }

    private void pintarFondo(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(RecursosImagenes.MORADO_OSCURO);
        g.fillRoundRect(0, 0, ANCHO, ALTO, CURVA, CURVA);
        g.setStroke(new BasicStroke(3f));
        g.setColor(gano ? RecursosImagenes.DORADO : RecursosImagenes.ERROR);
        g.drawRoundRect(2, 2, ANCHO - 4, ALTO - 4, CURVA, CURVA);

        g.setFont(RecursosImagenes.getFuenteTitulo(juegoCompletado ? 27f : 29f));
        centrar(g, getTitulo(), 62, new Color(122, 74, 18), 3);
        centrar(g, getTitulo(), 62, gano ? RecursosImagenes.DORADO : RecursosImagenes.ERROR, 0);
        g.setFont(RecursosImagenes.getFuenteTexto(15f));
        centrar(g, getSubtitulo(), 92, RecursosImagenes.TEXTO_SUAVE, 0);

        if (gano) {
            for (int i = 0; i < 3; i++) {
                dibujarEstrella(g, ANCHO / 2.0 - 62 + i * 62, 140, i == 1 ? 28 : 24, i < estrellas);
            }
            if (nuevoRecord) {
                g.setFont(RecursosImagenes.getFuenteSubtitulo(14f));
                String texto = ventana.texto("¡Nuevo récord!", "New record!");
                int ancho = g.getFontMetrics().stringWidth(texto) + 22;
                g.setColor(RecursosImagenes.DORADO);
                g.fillRoundRect((ANCHO - ancho) / 2, 176, ancho, 24, 24, 24);
                centrar(g, texto, 193, RecursosImagenes.MORADO_OSCURO, 0);
            }
        } else {
            g.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(RecursosImagenes.ERROR);
            g.drawOval(ANCHO / 2 - 30, 112, 60, 60);
            if (porTiempo) {
                g.drawLine(ANCHO / 2, 142, ANCHO / 2, 124);
                g.drawLine(ANCHO / 2, 142, ANCHO / 2 + 14, 150);
            } else {
                g.drawLine(ANCHO / 2 - 13, 129, ANCHO / 2 + 13, 155);
                g.drawLine(ANCHO / 2 + 13, 129, ANCHO / 2 - 13, 155);
            }
        }

        g.setColor(new Color(42, 29, 82, 200));
        g.fillRoundRect(30, DATOS_Y, ANCHO - 60, 122, 24, 24);
        g.setStroke(new BasicStroke(1.5f));
        g.setColor(new Color(201, 151, 63, 120));
        g.drawRoundRect(30, DATOS_Y, ANCHO - 60, 122, 24, 24);
        if (juegoCompletado) {
            dibujarDato(g, 0, ventana.texto("Tiempo del nivel", "Level time"), formatearTiempo(segundos));
            dibujarDato(g, 1, ventana.texto("Puntos del nivel", "Level points"), String.valueOf(puntos));
            dibujarDato(g, 2, ventana.texto("Estrellas totales", "Total stars"), estrellasTotales + " / 15");
            dibujarDato(g, 3, ventana.texto("Puntaje total", "Total score"), String.valueOf(puntajeTotal));
        } else {
            dibujarDato(g, 0, ventana.texto("Tiempo", "Time"), formatearTiempo(segundos));
            dibujarDato(g, 1, ventana.texto("Fallos", "Mistakes"), String.valueOf(fallos));
            dibujarDato(g, 2, ventana.texto("Movimientos", "Moves"), String.valueOf(movimientos));
            dibujarDato(g, 3, ventana.texto("Puntos", "Points"), gano ? String.valueOf(puntos) : "—");
        }
    }

    private void dibujarDato(Graphics2D g, int fila, String titulo, String valor) {
        int y = DATOS_Y + 26 + fila * 27;
        g.setFont(RecursosImagenes.getFuenteTexto(15f));
        g.setColor(RecursosImagenes.TEXTO_SUAVE);
        g.drawString(titulo, 48, y);
        g.setFont(RecursosImagenes.getFuenteSubtitulo(16f));
        g.setColor(RecursosImagenes.DORADO_CLARO);
        FontMetrics medidas = g.getFontMetrics();
        g.drawString(valor, ANCHO - 48 - medidas.stringWidth(valor), y);
    }

    private void dibujarEstrella(Graphics2D g, double cx, double cy, double radio, boolean llena) {
        Path2D.Double estrella = new Path2D.Double();
        for (int i = 0; i < 10; i++) {
            double r = i % 2 == 0 ? radio : radio * 0.45;
            double angulo = -Math.PI / 2 + i * Math.PI / 5;
            double x = cx + Math.cos(angulo) * r;
            double y = cy + Math.sin(angulo) * r;
            if (i == 0) {
                estrella.moveTo(x, y);
            } else {
                estrella.lineTo(x, y);
            }
        }
        estrella.closePath();
        g.setColor(llena ? RecursosImagenes.DORADO : new Color(203, 187, 232, 50));
        g.fill(estrella);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(llena ? RecursosImagenes.DORADO_CLARO : new Color(203, 187, 232, 120));
        g.draw(estrella);
    }

    private void centrar(Graphics2D g, String texto, int y, Color color, int sombra) {
        FontMetrics medidas = g.getFontMetrics();
        g.setColor(color);
        g.drawString(texto, (ANCHO - medidas.stringWidth(texto)) / 2, y + sombra);
    }
}