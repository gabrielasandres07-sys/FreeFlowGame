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
import componentes.AnimacionBrujula;
import componentes.RecursosImagenes;
import java.awt.Color;
import java.awt.Graphics2D;
import javax.swing.Timer;

public class PantallaCarga extends Pantalla {

    public static final String NOMBRE = "carga";
    private static final int PASO_MS = 30;
    private static final int TAMANO_BRUJULA = 270;
    private static final int CENTRO_Y = 380;
    private static final int CAJA_Y = 560;

    private final AnimacionBrujula brujula;
    private final Timer temporizador;
    private int origen;
    private int destino;
    private String siguiente;
    private boolean anunciarDestino;

    public PantallaCarga(VentanaPrincipal ventana) {
        super(ventana, "menu");
        brujula = new AnimacionBrujula();
        temporizador = new Timer(PASO_MS, e -> avanzar());
        prepararViaje(AnimacionBrujula.NARNIA, AnimacionBrujula.NARNIA, VentanaPrincipal.PANTALLA_LOGIN, false);
    }

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    public final void prepararViaje(int origen, int destino, String siguiente, boolean anunciarDestino) {
        this.origen = origen;
        this.destino = destino;
        this.siguiente = siguiente;
        this.anunciarDestino = anunciarDestino;
    }

    @Override
    protected void alMostrar() {
        brujula.iniciar(origen, destino);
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
        brujula.avanzar(PASO_MS);
        repintar();
        if (brujula.estaTerminada()) {
            temporizador.stop();
            ventana.terminarViaje(siguiente);
        }
    }

    private String nombreMundo(int mundo) {
        switch (mundo) {
            case AnimacionBrujula.ACADEMIA:
                return ventana.texto("la Academia", "the Academy");
            case AnimacionBrujula.ESPACIO:
                return ventana.texto("el Espacio", "Space");
            default:
                return "Narnia";
        }
    }

    private String mensaje() {
        if (!anunciarDestino) {
            return ventana.texto("Buscando el camino...", "Searching for the path...");
        }
        switch (brujula.getFase()) {
            case BUSCANDO:
                return ventana.texto("Buscando el camino...", "Searching for the path...");
            case ENCONTRANDO:
                return ventana.texto("Encontrando el mundo...", "Finding the world...");
            default:
                return ventana.texto("Viajando a ", "Traveling to ") + nombreMundo(destino) + "...";
        }
    }

    @Override
    protected void dibujar(Graphics2D g) {
        int ancho = getAncho();
        dibujarTitulo(g, "FreeFlow", 150, 52f);
        g.setFont(RecursosImagenes.getFuenteSubtitulo(17f));
        g.setColor(RecursosImagenes.DORADO_CLARO);
        dibujarTextoCentrado(g, ventana.texto("Un viaje entre mundos", "A journey between worlds"), 188);

        brujula.dibujar(g, ancho / 2, CENTRO_Y, TAMANO_BRUJULA);

        g.setColor(new Color(20, 13, 44, 160));
        g.fillRoundRect(ancho / 2 - 160, CAJA_Y, 320, 56, 28, 28);
        boolean llegando = anunciarDestino
                && brujula.getFase() != AnimacionBrujula.Fase.BUSCANDO
                && brujula.getFase() != AnimacionBrujula.Fase.ENCONTRANDO;
        g.setFont(RecursosImagenes.getFuenteSubtitulo(18f));
        g.setColor(llegando ? RecursosImagenes.DORADO_CLARO : RecursosImagenes.TEXTO);
        dibujarTextoCentrado(g, mensaje(), CAJA_Y + 35);

        brujula.dibujarDestello(g, ancho, getAlto());
    }
}