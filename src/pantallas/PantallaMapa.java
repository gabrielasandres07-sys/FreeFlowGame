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
import componentes.BotonImagen;
import componentes.MensajeFlotante;
import componentes.RecursosImagenes;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import javax.swing.Timer;
import juego.Partida;
import niveles.Universo;
import usuarios.Preferencias;

public class PantallaMapa extends Pantalla {

    public static final String NOMBRE = VentanaPrincipal.PANTALLA_MAPA;

    private static final int[][] POSICIONES = {{234, 1571}, {594, 1343}, {258, 1145}, {579, 959}, {410, 602}};
    private static final int[][] ETIQUETAS = {{664, 1585}, {159, 852}, {188, 505}};
    private static final int ANCHO_IMAGEN = 852;
    private static final int ALTO_IMAGEN = 1846;
    private static final int RADIO = 30;
    private static final int RADIO_TOQUE = 36;
    private static final int PASO_ANIMACION = 50;

    private final BotonImagen botonVolver;
    private final BotonImagen botonIdioma;
    private final Timer animacion;
    private Partida partida;
    private int encima;
    private double fase;

    public PantallaMapa(VentanaPrincipal ventana) {
        super(ventana, "mapa");
        botonVolver = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
        botonIdioma = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
        botonVolver.setFont(RecursosImagenes.getFuenteSubtitulo(15f));
        botonIdioma.setFont(RecursosImagenes.getFuenteSubtitulo(15f));
        agregar(botonVolver, 16, 48, 100, 40);
        agregar(botonIdioma, 344, 48, 70, 40);
        botonVolver.addActionListener(e -> volver());
        botonIdioma.addActionListener(e -> ventana.setIdioma(ventana.texto(Preferencias.INGLES, Preferencias.ESPANOL)));

        animacion = new Timer(PASO_ANIMACION, e -> {
            fase += PASO_ANIMACION / 1000.0;
            repintar();
        });

        MouseAdapter raton = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int nivel = buscar(e.getX(), e.getY());
                if (nivel > 0) {
                    elegir(nivel);
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                int nivel = buscar(e.getX(), e.getY());
                if (nivel != encima) {
                    encima = nivel;
                    panel.setCursor(Cursor.getPredefinedCursor(nivel > 0 ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                    repintar();
                }
            }
        };
        panel.addMouseListener(raton);
        panel.addMouseMotionListener(raton);
    }

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    @Override
    public void actualizarTextos() {
        botonVolver.setText(ventana.texto("Volver", "Back"));
        botonIdioma.setText(ventana.texto("ES", "EN"));
        repintar();
    }

    @Override
    protected void alMostrar() {
        partida = ventana.getPartidaActual();
        encima = 0;
        fase = 0;
        animacion.start();
    }

    @Override
    protected void alOcultar() {
        animacion.stop();
    }

    @Override
    public void liberarRecursos() {
        animacion.stop();
    }

    private int[] enPantalla(int[] punto) {
        BufferedImage imagen = RecursosImagenes.getImagen("fondos/mapa");
        int anchoImagen = imagen == null ? ANCHO_IMAGEN : imagen.getWidth();
        int altoImagen = imagen == null ? ALTO_IMAGEN : imagen.getHeight();
        double escala = Math.max((double) getAncho() / anchoImagen, (double) getAlto() / altoImagen);
        double x0 = (getAncho() - anchoImagen * escala) / 2;
        double y0 = (getAlto() - altoImagen * escala) / 2;
        double x = punto[0] * anchoImagen / (double) ANCHO_IMAGEN;
        double y = punto[1] * altoImagen / (double) ALTO_IMAGEN;
        return new int[]{(int) Math.round(x0 + x * escala), (int) Math.round(y0 + y * escala)};
    }

    private int buscar(int x, int y) {
        for (int i = 0; i < POSICIONES.length; i++) {
            int[] centro = enPantalla(POSICIONES[i]);
            double dx = x - centro[0];
            double dy = y - centro[1];
            if (dx * dx + dy * dy <= RADIO_TOQUE * RADIO_TOQUE) {
                return i + 1;
            }
        }
        return 0;
    }

    private void elegir(int nivel) {
        if (partida == null) {
            return;
        }
        if (!partida.estaDesbloqueado(nivel)) {
            ventana.mostrarMensaje("Completa el nivel " + (nivel - 1) + " para desbloquearlo",
                    "Complete level " + (nivel - 1) + " to unlock it", MensajeFlotante.Tipo.INFO);
            return;
        }
        ventana.jugarNivel(nivel);
    }

    private void volver() {
        if (!ventana.getNavegacion().regresar()) {
            ventana.getNavegacion().irSinRegreso(VentanaPrincipal.PANTALLA_PARTIDAS);
        }
    }

    private boolean esSiguiente(int nivel) {
        return partida.estaDesbloqueado(nivel) && !partida.estaCompletado(nivel);
    }

    private void dibujarEncabezado(Graphics2D g) {
        int ancho = 180;
        int x = (getAncho() - ancho) / 2;
        g.setColor(new Color(20, 13, 44, 200));
        g.fillRoundRect(x, 44, ancho, 52, 26, 26);
        g.setStroke(new BasicStroke(1.5f));
        g.setColor(new Color(201, 151, 63, 160));
        g.drawRoundRect(x, 44, ancho, 52, 26, 26);
        g.setFont(RecursosImagenes.getFuenteSubtitulo(17f));
        g.setColor(RecursosImagenes.DORADO_CLARO);
        dibujarTextoCentrado(g, partida.getNombre(), 66);
        String total = partida.getEstrellasTotales() + " / " + Partida.TOTAL_NIVELES * 3;
        g.setFont(RecursosImagenes.getFuenteTexto(14f));
        FontMetrics medidas = g.getFontMetrics();
        int anchoTexto = 18 + medidas.stringWidth(total);
        int inicio = (getAncho() - anchoTexto) / 2;
        dibujarEstrella(g, inicio + 7, 83, 7, true);
        g.setColor(RecursosImagenes.TEXTO);
        g.drawString(total, inicio + 18, 88);
    }

    private void dibujarEtiquetas(Graphics2D g) {
        Universo[] mundos = Universo.values();
        g.setFont(RecursosImagenes.getFuenteSubtitulo(15f));
        FontMetrics medidas = g.getFontMetrics();
        for (int i = 0; i < mundos.length; i++) {
            String nombre = mundos[i].getNombre();
            int ancho = medidas.stringWidth(nombre) + 28;
            int[] centro = enPantalla(ETIQUETAS[i]);
            int x = centro[0] - ancho / 2;
            int y = centro[1] - 15;
            g.setColor(new Color(20, 13, 44, 200));
            g.fillRoundRect(x, y, ancho, 30, 30, 30);
            g.setStroke(new BasicStroke(1.5f));
            g.setColor(RecursosImagenes.DORADO_OSCURO);
            g.drawRoundRect(x, y, ancho, 30, 30, 30);
            g.setColor(RecursosImagenes.DORADO);
            g.drawString(nombre, x + 14, y + 21);
        }
    }

    private void dibujarNivel(Graphics2D g, int nivel) {
        int[] centro = enPantalla(POSICIONES[nivel - 1]);
        int cx = centro[0];
        int cy = centro[1];
        boolean desbloqueado = partida.estaDesbloqueado(nivel);
        boolean completado = partida.estaCompletado(nivel);
        boolean resaltado = nivel == encima && desbloqueado;
        int radio = resaltado ? RADIO + 3 : RADIO;

        if (esSiguiente(nivel)) {
            double pulso = (Math.sin(fase * 4) + 1) / 2;
            int halo = radio + 8 + (int) (pulso * 8);
            g.setColor(new Color(245, 201, 90, 50 + (int) (pulso * 60)));
            g.fillOval(cx - halo, cy - halo, halo * 2, halo * 2);
        }

        if (completado) {
            g.setColor(RecursosImagenes.DORADO);
        } else if (desbloqueado) {
            g.setColor(RecursosImagenes.MORADO);
        } else {
            g.setColor(new Color(20, 13, 44, 215));
        }
        g.fillOval(cx - radio, cy - radio, radio * 2, radio * 2);
        g.setStroke(new BasicStroke(3f));
        g.setColor(desbloqueado ? (resaltado ? RecursosImagenes.DORADO_CLARO : RecursosImagenes.DORADO)
                : new Color(203, 187, 232, 110));
        g.drawOval(cx - radio, cy - radio, radio * 2, radio * 2);

        if (desbloqueado) {
            g.setFont(RecursosImagenes.getFuenteTitulo(26f));
            g.setColor(completado ? RecursosImagenes.MORADO_OSCURO : RecursosImagenes.DORADO);
            String numero = String.valueOf(nivel);
            FontMetrics medidas = g.getFontMetrics();
            g.drawString(numero, cx - medidas.stringWidth(numero) / 2, cy + medidas.getAscent() / 2 - 3);
        } else {
            dibujarCandado(g, cx, cy);
        }

        if (completado) {
            int estrellas = partida.getEstrellas(nivel);
            int arriba = cy + radio + 3;
            g.setColor(new Color(20, 13, 44, 220));
            g.fillRoundRect(cx - 38, arriba, 76, 24, 24, 24);
            g.setStroke(new BasicStroke(1.5f));
            g.setColor(new Color(201, 151, 63, 170));
            g.drawRoundRect(cx - 38, arriba, 76, 24, 24, 24);
            for (int i = 0; i < 3; i++) {
                dibujarEstrella(g, cx - 22 + i * 22, arriba + 12, 9, i < estrellas);
            }
        } else if (partida.tieneProgreso() && partida.getNivelEnCurso() == nivel) {
            String texto = ventana.texto("a medias", "in progress");
            g.setFont(RecursosImagenes.getFuenteTexto(12f));
            FontMetrics medidas = g.getFontMetrics();
            int ancho = medidas.stringWidth(texto) + 14;
            g.setColor(new Color(20, 13, 44, 210));
            g.fillRoundRect(cx - ancho / 2, cy + radio + 4, ancho, 20, 20, 20);
            g.setColor(RecursosImagenes.DORADO_CLARO);
            g.drawString(texto, cx - medidas.stringWidth(texto) / 2, cy + radio + 18);
        }
    }

    private void dibujarCandado(Graphics2D g, int cx, int cy) {
        Color gris = new Color(203, 187, 232, 170);
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(gris);
        g.drawArc(cx - 7, cy - 13, 14, 16, 0, 180);
        g.drawLine(cx - 7, cy - 5, cx - 7, cy - 2);
        g.drawLine(cx + 7, cy - 5, cx + 7, cy - 2);
        g.fillRoundRect(cx - 11, cy - 3, 22, 16, 5, 5);
        g.setColor(RecursosImagenes.MORADO_OSCURO);
        g.fillOval(cx - 2, cy + 2, 4, 5);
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
        g.setColor(llena ? RecursosImagenes.DORADO : new Color(203, 187, 232, 60));
        g.fill(estrella);
        g.setStroke(new BasicStroke(1.2f));
        g.setColor(llena ? RecursosImagenes.DORADO_CLARO : new Color(203, 187, 232, 150));
        g.draw(estrella);
    }

    @Override
    protected void dibujar(Graphics2D g) {
        if (partida == null) {
            return;
        }
        dibujarEncabezado(g);
        dibujarEtiquetas(g);
        for (int nivel = 1; nivel <= Partida.TOTAL_NIVELES; nivel++) {
            dibujarNivel(g, nivel);
        }
    }
}