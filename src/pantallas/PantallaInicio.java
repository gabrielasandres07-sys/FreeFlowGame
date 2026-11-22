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
import componentes.BotonImagen;
import componentes.RecursosImagenes;
import java.awt.Graphics2D;
import usuarios.Preferencias;

public class PantallaInicio extends Pantalla {

    public static final String NOMBRE = "inicio";

    private final BotonImagen botonJugar;
    private final BotonImagen botonSalir;
    private final BotonImagen botonIdioma;

    public PantallaInicio(VentanaPrincipal ventana) {
        super(ventana, "menu");
        botonJugar = new BotonImagen("PLAY", BotonImagen.Estilo.PRINCIPAL);
        botonJugar.setFont(RecursosImagenes.getFuenteSubtitulo(28f));
        botonSalir = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
        botonIdioma = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
        botonIdioma.setFont(RecursosImagenes.getFuenteSubtitulo(15f));

        agregar(botonIdioma, 344, 48, 70, 40);
        agregar(botonJugar, 105, 434, 220, 72);
        agregar(botonSalir, 115, 812, 200, 50);

        botonJugar.addActionListener(e -> jugar());
        botonSalir.addActionListener(e -> ventana.salir());
        botonIdioma.addActionListener(e -> ventana.setIdioma(ventana.texto(Preferencias.INGLES, Preferencias.ESPANOL)));
    }

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    @Override
    public void actualizarTextos() {
        botonSalir.setText(ventana.texto("Salir", "Exit"));
        botonIdioma.setText(ventana.texto("EN", "ES"));
        repintar();
    }

    private void jugar() {
        ventana.viajar(AnimacionBrujula.NARNIA, AnimacionBrujula.NARNIA, VentanaPrincipal.PANTALLA_LOGIN, false);
    }

    @Override
    protected void dibujar(Graphics2D g) {
        dibujarTitulo(g, "FreeFlow", 190, 56f);
        g.setFont(RecursosImagenes.getFuenteSubtitulo(18f));
        g.setColor(RecursosImagenes.DORADO_CLARO);
        dibujarTextoCentrado(g, ventana.texto("Un viaje entre mundos", "A journey between worlds"), 232);
        g.setFont(RecursosImagenes.getFuenteTexto(15f));
        g.setColor(RecursosImagenes.TEXTO_SUAVE);
        dibujarTextoCentrado(g, ventana.texto("Toca PLAY para comenzar", "Press PLAY to start"), 545);
    }
}