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
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.Timer;
import juego.Camino;
import juego.Celda;
import juego.ElementoJuego;
import juego.Juego;
import juego.JuegoFlowFree;
import juego.tablero;

public class PanelTablero extends JComponent {

    private static final Color FONDO = new Color(14, 9, 32, 230);
    private static final Color LINEA = new Color(203, 187, 232, 45);
    private static final Color BORDE = new Color(201, 151, 63, 170);
    private static final Color BORDE_FALLO = new Color(255, 122, 122);
    private static final int MARGEN = 10;
    private static final int DURACION_DESTELLO = 350;

    private JuegoFlowFree juego;
    private Runnable alCambiar;
    private int filaActual = -1;
    private int columnaActual = -1;
    private int fallosVistos;
    private long destelloHasta;
    private String titulo;
    private String detalle;
    private int estrellas = -1;
    private final Timer destello;

    public PanelTablero() {
        setOpaque(false);
        destello = new Timer(DURACION_DESTELLO, e -> repaint());
        destello.setRepeats(false);
        MouseAdapter raton = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                presionar(e.getX(), e.getY());
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                arrastrar(e.getX(), e.getY());
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                soltar();
            }
        };
        addMouseListener(raton);
        addMouseMotionListener(raton);
    }

    public void setJuego(JuegoFlowFree juego) {
        this.juego = juego;
        filaActual = -1;
        columnaActual = -1;
        fallosVistos = juego == null ? 0 : juego.getFallos();
        destelloHasta = 0;
        quitarMensaje();
    }

    public JuegoFlowFree getJuego() {
        return juego;
    }

    public void setAlCambiar(Runnable alCambiar) {
        this.alCambiar = alCambiar;
    }

    public void mostrarMensaje(String titulo, String detalle, int estrellas) {
        this.titulo = titulo;
        this.detalle = detalle;
        this.estrellas = estrellas;
        repaint();
    }

    public void quitarMensaje() {
        titulo = null;
        detalle = null;
        estrellas = -1;
        repaint();
    }

    private int getLado() {
        int tamano = juego.getTablero().getTamano();
        return (Math.min(getWidth(), getHeight()) - MARGEN * 2) / tamano;
    }

    private int getX0() {
        return (getWidth() - getLado() * juego.getTablero().getTamano()) / 2;
    }

    private int getY0() {
        return (getHeight() - getLado() * juego.getTablero().getTamano()) / 2;
    }

    private int[] celdaEn(int x, int y) {
        int lado = getLado();
        int x0 = getX0();
        int y0 = getY0();
        if (lado <= 0 || x < x0 || y < y0) {
            return null;
        }
        int fila = (y - y0) / lado;
        int columna = (x - x0) / lado;
        return juego.getTablero().dentro(fila, columna) ? new int[]{fila, columna} : null;
    }

    private void presionar(int x, int y) {
        if (juego == null || !juego.estaJugando()) {
            return;
        }
        int[] celda = celdaEn(x, y);
        if (celda != null && juego.empezarTrazo(celda[0], celda[1])) {
            filaActual = celda[0];
            columnaActual = celda[1];
            repaint();
        }
    }

    private void arrastrar(int x, int y) {
        if (juego == null || filaActual < 0) {
            return;
        }
        int[] destino = celdaEn(x, y);
        if (destino == null) {
            return;
        }
        while (filaActual != destino[0] || columnaActual != destino[1]) {
            int fila = filaActual;
            int columna = columnaActual;
            if (Math.abs(destino[0] - filaActual) >= Math.abs(destino[1] - columnaActual)) {
                fila += Integer.signum(destino[0] - filaActual);
            } else {
                columna += Integer.signum(destino[1] - columnaActual);
            }
            juego.moverTrazo(fila, columna);
            Celda ultima = juego.getTablero().getCaminoActivo() == null
                    ? null : juego.getTablero().getCaminoActivo().getUltima();
            if (ultima == null || ultima.getFila() != fila || ultima.getColumna() != columna) {
                if (ultima != null) {
                    filaActual = ultima.getFila();
                    columnaActual = ultima.getColumna();
                }
                break;
            }
            filaActual = fila;
            columnaActual = columna;
        }
        revisarFallos();
        repaint();
    }

    private void soltar() {
        if (juego == null || filaActual < 0) {
            return;
        }
        filaActual = -1;
        columnaActual = -1;
        juego.terminarTrazo();
        revisarFallos();
        repaint();
        if (alCambiar != null) {
            alCambiar.run();
        }
    }

    private void revisarFallos() {
        int fallos = juego.getFallos();
        if (fallos > fallosVistos) {
            destelloHasta = System.currentTimeMillis() + DURACION_DESTELLO;
            destello.restart();
            fallosVistos = fallos;
            if (!juego.estaJugando()) {
                filaActual = -1;
                columnaActual = -1;
                juego.terminarTrazo();
            }
            if (alCambiar != null) {
                alCambiar.run();
            }
        }
        fallosVistos = fallos;
    }

    @Override
    protected void paintComponent(Graphics graficos) {
        Graphics2D g = (Graphics2D) graficos.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        boolean fallo = System.currentTimeMillis() < destelloHasta;
        g.setColor(FONDO);
        g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 28, 28);
        g.setStroke(new BasicStroke(fallo ? 4f : 2f));
        g.setColor(fallo ? BORDE_FALLO : BORDE);
        g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 28, 28);
        if (juego != null) {
            if (juego.getEstado() == Juego.Estado.PAUSADO) {
                dibujarCuadricula(g);
                dibujarCapa(g, "Pausa", null, -1);
            } else {
                dibujarCuadricula(g);
                dibujarCaminos(g);
                dibujarElementos(g);
                if (titulo != null) {
                    dibujarCapa(g, titulo, detalle, estrellas);
                }
            }
        }
        g.dispose();
    }

    private void dibujarCuadricula(Graphics2D g) {
        tablero t = juego.getTablero();
        int lado = getLado();
        int x0 = getX0();
        int y0 = getY0();
        for (int f = 0; f < t.getTamano(); f++) {
            for (int c = 0; c < t.getTamano(); c++) {
                int x = x0 + c * lado;
                int y = y0 + f * lado;
                g.setStroke(new BasicStroke(1f));
                g.setColor(LINEA);
                g.drawRect(x, y, lado, lado);
            }
        }
    }

    private void dibujarCaminos(Graphics2D g) {
        int lado = getLado();
        int x0 = getX0();
        int y0 = getY0();
        for (Camino camino : juego.getTablero().getCaminos()) {
            if (camino.getLongitud() < 2) {
                continue;
            }
            Color base = JuegoFlowFree.colorDe(camino.getColor());
            g.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), 55));
            for (Celda celda : camino.getCeldas()) {
                g.fillRect(x0 + celda.getColumna() * lado, y0 + celda.getFila() * lado, lado, lado);
            }
        }
        g.setStroke(new BasicStroke(lado * 0.32f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (Camino camino : juego.getTablero().getCaminos()) {
            List<Celda> celdas = camino.getCeldas();
            if (celdas.size() < 2) {
                continue;
            }
            Path2D.Double trazo = new Path2D.Double();
            for (int i = 0; i < celdas.size(); i++) {
                double x = x0 + celdas.get(i).getColumna() * lado + lado / 2.0;
                double y = y0 + celdas.get(i).getFila() * lado + lado / 2.0;
                if (i == 0) {
                    trazo.moveTo(x, y);
                } else {
                    trazo.lineTo(x, y);
                }
            }
            g.setColor(JuegoFlowFree.colorDe(camino.getColor()));
            g.draw(trazo);
        }
        Camino activo = juego.getTablero().getCaminoActivo();
        if (activo != null && activo.getUltima() != null) {
            Celda ultima = activo.getUltima();
            int x = x0 + ultima.getColumna() * lado;
            int y = y0 + ultima.getFila() * lado;
            Color base = JuegoFlowFree.colorDe(activo.getColor());
            g.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), 90));
            g.fillOval(x - lado / 4, y - lado / 4, lado + lado / 2, lado + lado / 2);
        }
    }

    private void dibujarElementos(Graphics2D g) {
        int lado = getLado();
        int x0 = getX0();
        int y0 = getY0();
        for (ElementoJuego elemento : juego.getTablero().getElementos()) {
            elemento.dibujar(g, x0, y0, lado);
        }
    }

    private void dibujarCapa(Graphics2D g, String texto, String subtitulo, int cantidad) {
        g.setColor(new Color(10, 6, 24, 205));
        g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 28, 28);
        int centro = getHeight() / 2;
        g.setFont(RecursosImagenes.getFuenteTitulo(34f));
        g.setColor(RecursosImagenes.DORADO);
        dibujarCentrado(g, texto, cantidad >= 0 ? centro - 40 : centro);
        if (cantidad >= 0) {
            dibujarEstrellas(g, cantidad, centro - 10);
        }
        if (subtitulo != null) {
            g.setFont(RecursosImagenes.getFuenteTexto(17f));
            g.setColor(RecursosImagenes.TEXTO);
            dibujarCentrado(g, subtitulo, cantidad >= 0 ? centro + 78 : centro + 36);
        }
    }

    private void dibujarEstrellas(Graphics2D g, int cantidad, int y) {
        int tamano = 44;
        int separacion = 14;
        int x = (getWidth() - (tamano * 3 + separacion * 2)) / 2;
        for (int i = 0; i < 3; i++) {
            Path2D.Double estrella = crearEstrella(x + i * (tamano + separacion) + tamano / 2.0, y + tamano / 2.0, tamano / 2.0);
            g.setColor(i < cantidad ? RecursosImagenes.DORADO : new Color(203, 187, 232, 60));
            g.fill(estrella);
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(i < cantidad ? RecursosImagenes.DORADO_CLARO : new Color(203, 187, 232, 110));
            g.draw(estrella);
        }
    }

    private Path2D.Double crearEstrella(double cx, double cy, double radio) {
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
        return estrella;
    }

    private void dibujarCentrado(Graphics2D g, String texto, int y) {
        FontMetrics medidas = g.getFontMetrics();
        g.drawString(texto, (getWidth() - medidas.stringWidth(texto)) / 2, y);
    }
}