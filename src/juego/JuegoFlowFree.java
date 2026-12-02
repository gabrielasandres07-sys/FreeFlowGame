/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package juego;

/**
 *
 * @author USER
 */
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

public class JuegoFlowFree extends Juego {
    private static final long serialVersionUID = 1L;

    public static final Color[] COLORES = {
        new Color(231, 76, 60),
        new Color(52, 152, 219),
        new Color(46, 204, 113),
        new Color(241, 196, 15),
        new Color(230, 126, 34),
        new Color(26, 188, 156),
        new Color(232, 67, 147),
        new Color(155, 89, 182),
        new Color(149, 165, 166),
        new Color(255, 255, 255)
    };

    private final tablero tablero;
    private final int tiempoLimite;
    private final int fallosMaximos;
    private final Deque<trazo> pilaDeshacer = new ArrayDeque<>();

    private trazo trazoPendiente;
    private int segundosTranscurridos;
    private Puntaje puntaje;

    public JuegoFlowFree(tablero tablero, int tiempoLimite, int fallosMaximos) {
        this.tablero = tablero;
        this.tiempoLimite = tiempoLimite;
        this.fallosMaximos = fallosMaximos;
    }

    @Override
    public synchronized void iniciar() {
        tablero.reiniciar();
        pilaDeshacer.clear();
        trazoPendiente = null;
        segundosTranscurridos = 0;
        puntaje = null;
        estado = Estado.JUGANDO;
    }

    public synchronized void reiniciar() {
        iniciar();
    }

    public synchronized void continuar(int[][][] caminos, int segundos, int fallos) {
        iniciar();
        tablero.restaurar(caminos, fallos);
        segundosTranscurridos = Math.max(0, segundos);
        actualizar();
    }

    public synchronized int[][][] getCaminosGuardables() {
        return tablero.exportarCaminos();
    }

    @Override
    public synchronized void actualizar() {
        if (estado != Estado.JUGANDO) {
            return;
        }
        if (verificarVictoria()) {
            estado = Estado.GANADO;
            puntaje = new Puntaje(segundosTranscurridos, tiempoLimite, tablero.getFallos(),
                    tablero.getMovimientos(), tablero.getCantidadColores());
        } else if (fallosMaximos > 0 && tablero.getFallos() >= fallosMaximos) {
            estado = Estado.PERDIDO;
        } else if (tiempoLimite > 0 && segundosTranscurridos >= tiempoLimite) {
            estado = Estado.PERDIDO;
        }
    }

    @Override
    public synchronized boolean verificarVictoria() {
        return tablero.estaGanado();
    }

    public synchronized boolean empezarTrazo(int fila, int columna) {
        if (estado != Estado.JUGANDO) {
            return false;
        }
        trazo antes = new trazo(tablero.getCaminos());
        if (tablero.empezarTrazo(fila, columna)) {
            trazoPendiente = antes;
            return true;
        }
        return false;
    }

    public synchronized boolean moverTrazo(int fila, int columna) {
        if (estado != Estado.JUGANDO) {
            return false;
        }
        int fallosAntes = tablero.getFallos();
        boolean cambio = tablero.moverTrazo(fila, columna);
        if (tablero.getFallos() != fallosAntes) {
            actualizar();
        }
        return cambio;
    }

    public synchronized boolean moverHacia(int fila, int columna) {
        Camino activo = tablero.getCaminoActivo();
        if (estado != Estado.JUGANDO || activo == null || activo.getUltima() == null || !tablero.dentro(fila, columna)) {
            return false;
        }
        boolean cambio = false;
        int f = activo.getUltima().getFila();
        int c = activo.getUltima().getColumna();
        while ((f != fila || c != columna) && estado == Estado.JUGANDO) {
            int siguienteFila = f;
            int siguienteColumna = c;
            if (Math.abs(fila - f) >= Math.abs(columna - c)) {
                siguienteFila += Integer.signum(fila - f);
            } else {
                siguienteColumna += Integer.signum(columna - c);
            }
            moverTrazo(siguienteFila, siguienteColumna);
            Camino actual = tablero.getCaminoActivo();
            Celda ultima = actual == null ? null : actual.getUltima();
            if (ultima == null || ultima.getFila() != siguienteFila || ultima.getColumna() != siguienteColumna) {
                break;
            }
            cambio = true;
            f = siguienteFila;
            c = siguienteColumna;
        }
        return cambio;
    }

    public synchronized void terminarTrazo() {
        if (tablero.terminarTrazo() && trazoPendiente != null) {
            pilaDeshacer.push(trazoPendiente);
        }
        trazoPendiente = null;
        actualizar();
    }

    public synchronized boolean deshacer() {
        if (estado != Estado.JUGANDO || pilaDeshacer.isEmpty()) {
            return false;
        }
        pilaDeshacer.pop().restaurar(tablero.getCaminos());
        return true;
    }

    public synchronized void avanzarSegundo() {
        if (estado == Estado.JUGANDO) {
            segundosTranscurridos++;
            actualizar();
        }
    }

    @Override
    public synchronized void dibujar(Graphics2D g, int ancho, int alto) {
        int tamano = tablero.getTamano();
        int lado = Math.min(ancho, alto) / tamano;
        int x0 = (ancho - lado * tamano) / 2;
        int y0 = (alto - lado * tamano) / 2;

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        for (int f = 0; f < tamano; f++) {
            for (int c = 0; c < tamano; c++) {
                Celda celda = tablero.getCelda(f, c);
                int x = x0 + c * lado;
                int y = y0 + f * lado;
                if (celda.esBloqueada()) {
                    g.setColor(new Color(90, 90, 100));
                    g.fillRoundRect(x + 3, y + 3, lado - 6, lado - 6, 10, 10);
                } else if (celda.getColorCamino() != Celda.SIN_COLOR) {
                    Color base = colorDe(celda.getColorCamino());
                    g.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), 50));
                    g.fillRect(x, y, lado, lado);
                }
                g.setColor(new Color(255, 255, 255, 60));
                g.drawRect(x, y, lado, lado);
            }
        }

        g.setStroke(new BasicStroke(lado * 0.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (Camino camino : tablero.getCaminos()) {
            List<Celda> celdas = camino.getCeldas();
            g.setColor(colorDe(camino.getColor()));
            for (int i = 1; i < celdas.size(); i++) {
                Celda a = celdas.get(i - 1);
                Celda b = celdas.get(i);
                g.drawLine(x0 + a.getColumna() * lado + lado / 2, y0 + a.getFila() * lado + lado / 2,
                        x0 + b.getColumna() * lado + lado / 2, y0 + b.getFila() * lado + lado / 2);
            }
        }

        int diametro = (int) (lado * 0.7);
        for (int f = 0; f < tamano; f++) {
            for (int c = 0; c < tamano; c++) {
                Celda celda = tablero.getCelda(f, c);
                if (celda.esPunto()) {
                    g.setColor(colorDe(celda.getColorPunto()));
                    g.fillOval(x0 + c * lado + (lado - diametro) / 2, y0 + f * lado + (lado - diametro) / 2,
                            diametro, diametro);
                }
            }
        }
    }

    public int[] celdaEn(int x, int y, int ancho, int alto) {
        int tamano = tablero.getTamano();
        int lado = Math.min(ancho, alto) / tamano;
        int x0 = (ancho - lado * tamano) / 2;
        int y0 = (alto - lado * tamano) / 2;
        if (x < x0 || y < y0) {
            return null;
        }
        int fila = (y - y0) / lado;
        int columna = (x - x0) / lado;
        return tablero.dentro(fila, columna) ? new int[]{fila, columna} : null;
    }

    public static Color colorDe(int color) {
        return COLORES[color % COLORES.length];
    }

    public tablero getTablero() {
        return tablero;
    }

    public synchronized int getSegundosTranscurridos() {
        return segundosTranscurridos;
    }

    public synchronized int getSegundosRestantes() {
        return tiempoLimite > 0 ? Math.max(0, tiempoLimite - segundosTranscurridos) : -1;
    }

    public int getTiempoLimite() {
        return tiempoLimite;
    }

    public int getFallosMaximos() {
        return fallosMaximos;
    }

    public synchronized int getFallos() {
        return tablero.getFallos();
    }

    public boolean tieneVidas() {
        return fallosMaximos > 0;
    }

    public int getVidasMaximas() {
        return fallosMaximos;
    }

    public synchronized int getVidasRestantes() {
        return fallosMaximos > 0 ? Math.max(0, fallosMaximos - tablero.getFallos()) : Partida.VIDAS_SIN_LIMITE;
    }

    public synchronized int getMovimientos() {
        return tablero.getMovimientos();
    }

    public synchronized int getPorcentajeCompletado() {
        return tablero.getPorcentajeCompletado();
    }

    public synchronized int getCaminosCompletos() {
        int total = 0;
        for (Camino camino : tablero.getCaminos()) {
            if (camino.estaCompleto()) {
                total++;
            }
        }
        return total;
    }

    public synchronized boolean puedeDeshacer() {
        return estado == Estado.JUGANDO && !pilaDeshacer.isEmpty();
    }

    public synchronized Puntaje getPuntaje() {
        return puntaje;
    }
}