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
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

public class AnimacionBrujula {

    public enum Fase {
        BUSCANDO, ENCONTRANDO, LLEGANDO, DESTELLO, TERMINADA
    }

    public static final int NARNIA = 0;
    public static final int HOGWARTS = 1;
    public static final int STAR_WARS = 2;

    private static final int FIN_ACELERAR = 3200;
    private static final int FIN_FRENAR = 4600;
    private static final int INICIO_DESTELLO = 5600;
    private static final int DURACION = 6100;
    private static final double ACELERACION = 1.4;
    private static final double VUELTA = 2 * Math.PI;
    private static final double RADIO_MUNDOS = 0.265;
    private static final double RADIO_MARCA = 0.09;

    private final BufferedImage cara;
    private final BufferedImage aguja;
    private final BufferedImage engrane;

    private int destino;
    private int tiempo;
    private double anguloInicial;
    private double anguloFrenado;
    private double anguloFinal;
    private double angulo;

    public AnimacionBrujula() {
        cara = RecursosImagenes.getImagen("brujula/brujula");
        aguja = RecursosImagenes.getImagen("brujula/aguja");
        engrane = RecursosImagenes.getImagen("brujula/engrane");
        iniciar(NARNIA, NARNIA);
    }

    public final void iniciar(int origen, int destino) {
        this.destino = destino;
        tiempo = 0;
        anguloInicial = anguloDe(origen);
        angulo = anguloInicial;
        double segundos = FIN_ACELERAR / 1000.0;
        anguloFrenado = anguloInicial + ACELERACION * segundos * segundos;
        double velocidad = 2 * ACELERACION * segundos;
        double frenado = velocidad * (FIN_FRENAR - FIN_ACELERAR) / 1000.0 / 2;
        double estimado = anguloFrenado + frenado;
        double diferencia = ((anguloDe(destino) - estimado) % VUELTA + VUELTA) % VUELTA;
        if (diferencia > Math.PI) {
            diferencia -= VUELTA;
        }
        anguloFinal = estimado + diferencia;
    }

    public static double anguloDe(int mundo) {
        return mundo * VUELTA / 3;
    }

    public void avanzar(int milisegundos) {
        tiempo = Math.min(DURACION, tiempo + milisegundos);
        angulo = calcularAngulo();
    }

    private double calcularAngulo() {
        if (tiempo <= FIN_ACELERAR) {
            double segundos = tiempo / 1000.0;
            return anguloInicial + ACELERACION * segundos * segundos;
        }
        double avance = Math.min(1, (tiempo - FIN_ACELERAR) / (double) (FIN_FRENAR - FIN_ACELERAR));
        double suavizado = 1 - (1 - avance) * (1 - avance);
        return anguloFrenado + (anguloFinal - anguloFrenado) * suavizado;
    }

    private double getVelocidad() {
        if (tiempo <= FIN_ACELERAR) {
            return tiempo / (double) FIN_ACELERAR;
        }
        if (tiempo < FIN_FRENAR) {
            return 1 - (tiempo - FIN_ACELERAR) / (double) (FIN_FRENAR - FIN_ACELERAR);
        }
        return 0;
    }

    public Fase getFase() {
        if (tiempo < FIN_ACELERAR) {
            return Fase.BUSCANDO;
        }
        if (tiempo < FIN_FRENAR) {
            return Fase.ENCONTRANDO;
        }
        if (tiempo < INICIO_DESTELLO) {
            return Fase.LLEGANDO;
        }
        if (tiempo < DURACION) {
            return Fase.DESTELLO;
        }
        return Fase.TERMINADA;
    }

    public boolean estaTerminada() {
        return tiempo >= DURACION;
    }

    public double getProgreso() {
        return (double) tiempo / DURACION;
    }

    public int getDestino() {
        return destino;
    }

    public void dibujar(Graphics2D g, int centroX, int centroY, int tamano) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        double giro = angulo - anguloInicial;
        dibujarEngrane(g2, centroX - tamano * 0.46, centroY + tamano * 0.41, tamano / 3, giro * 0.15);
        dibujarEngrane(g2, centroX + tamano * 0.47, centroY + tamano * 0.37, tamano / 4, -giro * 0.2);
        dibujarEngrane(g2, centroX + tamano * 0.41, centroY - tamano * 0.44, tamano / 5, giro * 0.25);

        dibujarCara(g2, centroX, centroY, tamano);
        if (getFase() == Fase.LLEGANDO || getFase() == Fase.DESTELLO) {
            dibujarMarca(g2, centroX, centroY, tamano);
        }

        int largo = (int) (tamano * 0.8);
        if (getVelocidad() > 0.5) {
            Composite original = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.25f));
            dibujarAguja(g2, centroX, centroY, largo, angulo - 0.22);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.35f));
            dibujarAguja(g2, centroX, centroY, largo, angulo - 0.11);
            g2.setComposite(original);
        }
        dibujarAguja(g2, centroX, centroY, largo, angulo);
        g2.dispose();
    }

    public void dibujarDestello(Graphics2D g, int ancho, int alto) {
        if (tiempo < INICIO_DESTELLO) {
            return;
        }
        float opacidad = (float) Math.min(1, (tiempo - INICIO_DESTELLO) / 450.0);
        g.setColor(new Color(1f, 1f, 1f, opacidad));
        g.fillRect(0, 0, ancho, alto);
    }

    private void dibujarGirada(Graphics2D g, BufferedImage imagen, double x, double y, int tamano, double giro) {
        AffineTransform antes = g.getTransform();
        g.translate(x, y);
        g.rotate(giro);
        g.drawImage(imagen, -tamano / 2, -tamano / 2, tamano, tamano, null);
        g.setTransform(antes);
    }

    private void dibujarEngrane(Graphics2D g, double x, double y, int tamano, double giro) {
        if (engrane != null) {
            dibujarGirada(g, engrane, x, y, tamano, giro);
            return;
        }
        AffineTransform antes = g.getTransform();
        g.translate(x, y);
        g.rotate(giro);
        g.setColor(RecursosImagenes.DORADO_OSCURO);
        for (int i = 0; i < 8; i++) {
            g.fillRect(-tamano / 10, -tamano / 2, tamano / 5, tamano / 4);
            g.rotate(Math.PI / 4);
        }
        g.fillOval(-tamano * 3 / 8, -tamano * 3 / 8, tamano * 3 / 4, tamano * 3 / 4);
        g.setColor(RecursosImagenes.MORADO_OSCURO);
        g.fillOval(-tamano / 6, -tamano / 6, tamano / 3, tamano / 3);
        g.setTransform(antes);
    }

    private void dibujarCara(Graphics2D g, int x, int y, int tamano) {
        if (cara != null) {
            dibujarGirada(g, cara, x, y, tamano, 0);
            return;
        }
        int radio = tamano / 2;
        g.setColor(RecursosImagenes.DORADO);
        g.fillOval(x - radio, y - radio, tamano, tamano);
        g.setColor(RecursosImagenes.TEXTO);
        g.fillOval(x - radio + 12, y - radio + 12, tamano - 24, tamano - 24);
        Color[] colores = {new Color(47, 174, 90), new Color(214, 79, 183), new Color(47, 125, 225)};
        for (int i = 0; i < 3; i++) {
            int mx = x + (int) (Math.sin(anguloDe(i)) * tamano * RADIO_MUNDOS);
            int my = y - (int) (Math.cos(anguloDe(i)) * tamano * RADIO_MUNDOS);
            int r = (int) (tamano * 0.07);
            g.setColor(colores[i]);
            g.fillOval(mx - r, my - r, r * 2, r * 2);
        }
    }

    private void dibujarMarca(Graphics2D g, int x, int y, int tamano) {
        double fase = (tiempo - FIN_FRENAR) / 1000.0;
        int mx = x + (int) (Math.sin(anguloDe(destino)) * tamano * RADIO_MUNDOS);
        int my = y - (int) (Math.cos(anguloDe(destino)) * tamano * RADIO_MUNDOS);
        int radio = (int) (tamano * RADIO_MARCA + 3 * Math.sin(fase * 8));
        g.setStroke(new BasicStroke(4f));
        g.setColor(RecursosImagenes.DORADO_CLARO);
        g.drawOval(mx - radio, my - radio, radio * 2, radio * 2);
    }

    private void dibujarAguja(Graphics2D g, int x, int y, int largo, double giro) {
        if (aguja != null) {
            dibujarGirada(g, aguja, x, y, largo, giro);
            return;
        }
        AffineTransform antes = g.getTransform();
        g.translate(x, y);
        g.rotate(giro);
        g.setColor(new Color(192, 57, 43));
        g.fillPolygon(new int[]{0, 8, -8}, new int[]{-largo / 2, 0, 0}, 3);
        g.setColor(new Color(58, 34, 8));
        g.fillPolygon(new int[]{0, 6, -6}, new int[]{largo / 3, 0, 0}, 3);
        g.setTransform(antes);
    }
}