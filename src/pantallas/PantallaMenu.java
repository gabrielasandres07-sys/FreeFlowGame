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
import componentes.RecursosImagenes;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import javax.swing.JOptionPane;
import usuarios.Preferencias;
import usuarios.Usuario;

public class PantallaMenu extends Pantalla {

    public static final String NOMBRE = VentanaPrincipal.PANTALLA_MENU;
    private static final int AVATAR_TAMANO = 110;
    private static final int AVATAR_Y = 170;

    private final BotonImagen botonJugar;
    private final BotonImagen botonConfiguracion;
    private final BotonImagen botonEstadisticas;
    private final BotonImagen botonCerrarSesion;
    private final BotonImagen botonSalir;
    private final BotonImagen botonIdioma;

    public PantallaMenu(VentanaPrincipal ventana) {
        super(ventana, "menu");
        botonJugar = new BotonImagen("", BotonImagen.Estilo.PRINCIPAL);
        botonConfiguracion = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
        botonEstadisticas = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
        botonCerrarSesion = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
        botonSalir = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
        botonIdioma = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
        botonIdioma.setFont(RecursosImagenes.getFuenteSubtitulo(15f));

        agregar(botonIdioma, 344, 48, 70, 40);
        agregar(botonJugar, 65, 410, 300, 62);
        agregar(botonConfiguracion, 65, 490, 300, 54);
        agregar(botonEstadisticas, 65, 558, 300, 54);
        agregar(botonCerrarSesion, 65, 626, 300, 54);
        agregar(botonSalir, 115, 812, 200, 50);

        botonJugar.addActionListener(e -> abrir(VentanaPrincipal.PANTALLA_PARTIDAS));
        botonConfiguracion.addActionListener(e -> abrir(VentanaPrincipal.PANTALLA_CONFIGURACION));
        botonEstadisticas.addActionListener(e -> abrir(VentanaPrincipal.PANTALLA_ESTADISTICAS));
        botonCerrarSesion.addActionListener(e -> cerrarSesion());
        botonSalir.addActionListener(e -> ventana.salir());
        botonIdioma.addActionListener(e -> ventana.setIdioma(ventana.texto(Preferencias.INGLES, Preferencias.ESPANOL)));

        MouseAdapter raton = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (estaSobreAvatar(e.getX(), e.getY())) {
                    abrir(VentanaPrincipal.PANTALLA_AVATAR);
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                panel.setCursor(Cursor.getPredefinedCursor(estaSobreAvatar(e.getX(), e.getY())
                        ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }
        };
        panel.addMouseListener(raton);
        panel.addMouseMotionListener(raton);
    }

    private boolean estaSobreAvatar(int x, int y) {
        double radio = AVATAR_TAMANO / 2.0;
        double dx = x - getAncho() / 2.0;
        double dy = y - (AVATAR_Y + radio);
        return dx * dx + dy * dy <= radio * radio;
    }

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    @Override
    public void actualizarTextos() {
        botonJugar.setText(ventana.texto("Jugar", "Play"));
        botonConfiguracion.setText(ventana.texto("Configuración", "Settings"));
        botonEstadisticas.setText(ventana.texto("Estadísticas y ranking", "Stats and ranking"));
        botonCerrarSesion.setText(ventana.texto("Cerrar sesión", "Sign out"));
        botonSalir.setText(ventana.texto("Salir", "Exit"));
        botonIdioma.setText(ventana.texto("ES", "EN"));
        repintar();
    }

    private void abrir(String pantalla) {
        if (ventana.getNavegacion().estaRegistrada(pantalla)) {
            ventana.getNavegacion().ir(pantalla);
        }
    }

    private void cerrarSesion() {
        int opcion = JOptionPane.showConfirmDialog(ventana,
                ventana.texto("¿Quieres cerrar sesión?", "Do you want to sign out?"),
                "FreeFlow", JOptionPane.YES_NO_OPTION);
        if (opcion == JOptionPane.YES_OPTION) {
            ventana.cerrarSesion();
        }
    }

    private void dibujarAvatar(Graphics2D g, Usuario usuario, int x, int y) {
        Shape circulo = new Ellipse2D.Double(x, y, AVATAR_TAMANO, AVATAR_TAMANO);
        g.setColor(RecursosImagenes.MORADO);
        g.fill(circulo);
        BufferedImage avatar = ventana.getImagenAvatar(usuario);
        if (avatar != null) {
            Shape antes = g.getClip();
            g.clip(circulo);
            g.drawImage(avatar, x, y, AVATAR_TAMANO, AVATAR_TAMANO, null);
            g.setClip(antes);
        } else {
            String inicial = usuario.getNombreCompleto().substring(0, 1).toUpperCase();
            g.setFont(RecursosImagenes.getFuenteTitulo(48f));
            g.setColor(RecursosImagenes.DORADO);
            int ancho = g.getFontMetrics().stringWidth(inicial);
            g.drawString(inicial, x + (AVATAR_TAMANO - ancho) / 2, y + AVATAR_TAMANO / 2 + 17);
        }
        g.setStroke(new BasicStroke(4f));
        g.setColor(RecursosImagenes.DORADO);
        g.draw(circulo);
        int insignia = 30;
        int ix = x + AVATAR_TAMANO - insignia + 2;
        int iy = y + AVATAR_TAMANO - insignia + 2;
        g.setColor(RecursosImagenes.DORADO);
        g.fillOval(ix, iy, insignia, insignia);
        g.setStroke(new BasicStroke(2f));
        g.setColor(RecursosImagenes.MORADO_OSCURO);
        g.drawOval(ix, iy, insignia, insignia);
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(ix + 9, iy + insignia - 9, ix + insignia - 9, iy + 9);
        g.drawLine(ix + 8, iy + insignia - 8, ix + 11, iy + insignia - 8);
    }

    @Override
    protected void dibujar(Graphics2D g) {
        int ancho = getAncho();
        dibujarTitulo(g, "FreeFlow", 110, 46f);

        g.setColor(new Color(20, 13, 44, 185));
        g.fillRoundRect(30, 150, ancho - 60, 550, 36, 36);
        g.setStroke(new BasicStroke(1.5f));
        g.setColor(new Color(201, 151, 63, 140));
        g.drawRoundRect(30, 150, ancho - 60, 550, 36, 36);

        Usuario usuario = ventana.getGestorUsuarios().getUsuarioActual();
        if (usuario == null) {
            return;
        }
        dibujarAvatar(g, usuario, (ancho - AVATAR_TAMANO) / 2, AVATAR_Y);
        g.setFont(RecursosImagenes.getFuenteSubtitulo(22f));
        g.setColor(RecursosImagenes.DORADO_CLARO);
        dibujarTextoCentrado(g, ventana.texto("¡Hola, ", "Hi, ") + usuario.getNombreCompleto() + "!", AVATAR_Y + AVATAR_TAMANO + 42);
        g.setFont(RecursosImagenes.getFuenteTexto(15f));
        g.setColor(RecursosImagenes.TEXTO_SUAVE);
        dibujarTextoCentrado(g, "@" + usuario.getNombreUsuario(), AVATAR_Y + AVATAR_TAMANO + 68);
    }
}