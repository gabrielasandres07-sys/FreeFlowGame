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
import java.awt.Graphics2D;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.JOptionPane;
import juego.Partida;
import usuarios.Preferencias;

public class PantallaPartidas extends Pantalla {

    public static final String NOMBRE = VentanaPrincipal.PANTALLA_PARTIDAS;
    public static final int MAX_PARTIDAS = 3;
    private static final int TARJETA_X = 30;
    private static final int TARJETA_Y = 184;
    private static final int TARJETA_ALTO = 168;
    private static final int TARJETA_SEPARACION = 186;
    private static final int LARGO_NOMBRE = 20;

    private final Partida[] partidas = new Partida[MAX_PARTIDAS];
    private final BotonImagen[] botonesJugar = new BotonImagen[MAX_PARTIDAS];
    private final BotonImagen[] botonesBorrar = new BotonImagen[MAX_PARTIDAS];
    private final BotonImagen botonNueva;
    private final BotonImagen botonVolver;
    private final BotonImagen botonIdioma;
    private final SimpleDateFormat formatoFecha = new SimpleDateFormat("dd/MM/yyyy");

    public PantallaPartidas(VentanaPrincipal ventana) {
        super(ventana, "menu");
        for (int i = 0; i < MAX_PARTIDAS; i++) {
            int numero = i + 1;
            int y = getTarjetaY(i);
            botonesJugar[i] = new BotonImagen("", BotonImagen.Estilo.PRINCIPAL);
            botonesBorrar[i] = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
            botonesBorrar[i].setFont(RecursosImagenes.getFuenteSubtitulo(16f));
            agregar(botonesJugar[i], TARJETA_X + 20, y + 108, 210, 44);
            agregar(botonesBorrar[i], TARJETA_X + 244, y + 108, 106, 44);
            botonesJugar[i].addActionListener(e -> jugar(numero));
            botonesBorrar[i].addActionListener(e -> borrar(numero));
        }
        botonNueva = new BotonImagen("", BotonImagen.Estilo.PRINCIPAL);
        agregar(botonNueva, 65, 742, 300, 54);
        botonNueva.addActionListener(e -> nuevaPartida());
        botonVolver = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
        botonIdioma = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
        botonIdioma.setFont(RecursosImagenes.getFuenteSubtitulo(15f));
        agregar(botonIdioma, 344, 48, 70, 40);
        agregar(botonVolver, 115, 812, 200, 50);
        botonVolver.addActionListener(e -> volver());
        botonIdioma.addActionListener(e -> ventana.setIdioma(ventana.texto(Preferencias.INGLES, Preferencias.ESPANOL)));
    }

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    @Override
    public void actualizarTextos() {
        for (int i = 0; i < MAX_PARTIDAS; i++) {
            botonesJugar[i].setText(partidas[i] == null
                    ? ventana.texto("Nueva partida", "New game")
                    : ventana.texto("Continuar", "Continue"));
            botonesBorrar[i].setText(ventana.texto("Borrar", "Delete"));
            botonesBorrar[i].setVisible(partidas[i] != null);
        }
        botonNueva.setText(ventana.texto("Nueva partida", "New game"));
        botonVolver.setText(ventana.texto("Volver", "Back"));
        botonIdioma.setText(ventana.texto("EN", "ES"));
        repintar();
    }

    @Override
    protected void alMostrar() {
        cargar();
    }

    private int getTarjetaY(int indice) {
        return TARJETA_Y + indice * TARJETA_SEPARACION;
    }

    private void cargar() {
        for (int i = 0; i < MAX_PARTIDAS; i++) {
            int numero = i + 1;
            try {
                partidas[i] = ventana.cargarPartida(numero);
            } catch (IOException e) {
                partidas[i] = null;
                ventana.mostrarMensaje(ventana.texto("La partida " + numero + " estaba dañada",
                        "Game " + numero + " was corrupted"), MensajeFlotante.Tipo.ERROR);
            }
        }
        actualizarTextos();
    }

    private void jugar(int numero) {
        Partida partida = partidas[numero - 1];
        if (partida == null) {
            partida = crear(numero);
            if (partida == null) {
                return;
            }
        }
        ventana.elegirPartida(partida);
    }

    private void nuevaPartida() {
        for (int i = 0; i < MAX_PARTIDAS; i++) {
            if (partidas[i] == null) {
                jugar(i + 1);
                return;
            }
        }
        String[] opciones = new String[MAX_PARTIDAS + 1];
        for (int i = 0; i < MAX_PARTIDAS; i++) {
            opciones[i] = partidas[i].getNombre();
        }
        opciones[MAX_PARTIDAS] = ventana.texto("Cancelar", "Cancel");
        int elegida = JOptionPane.showOptionDialog(ventana,
                ventana.texto("Ya tienes 3 partidas guardadas.\n¿Cuál quieres borrar para crear una nueva?",
                        "You already have 3 saved games.\nWhich one do you want to delete to make room?"),
                "FreeFlow", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, opciones,
                opciones[MAX_PARTIDAS]);
        if (elegida < 0 || elegida >= MAX_PARTIDAS) {
            return;
        }
        borrar(elegida + 1);
        if (partidas[elegida] == null) {
            jugar(elegida + 1);
        }
    }

    private Partida crear(int numero) {
        Object respuesta = JOptionPane.showInputDialog(ventana,
                ventana.texto("Nombre de la partida:", "Game name:"), "FreeFlow",
                JOptionPane.PLAIN_MESSAGE, null, null, ventana.texto("Partida ", "Game ") + numero);
        if (respuesta == null) {
            return null;
        }
        String nombre = respuesta.toString().trim();
        if (nombre.length() > LARGO_NOMBRE) {
            nombre = nombre.substring(0, LARGO_NOMBRE);
        }
        Partida partida = new Partida(numero, nombre);
        if (!ventana.guardarPartida(partida)) {
            ventana.mostrarMensaje(ventana.texto("No se pudo crear la partida", "Could not create the game"),
                    MensajeFlotante.Tipo.ERROR);
            return null;
        }
        partidas[numero - 1] = partida;
        ventana.mostrarMensaje(ventana.texto("Partida creada", "Game created"), MensajeFlotante.Tipo.EXITO);
        actualizarTextos();
        return partida;
    }

    private void borrar(int numero) {
        Partida partida = partidas[numero - 1];
        if (partida == null) {
            return;
        }
        int opcion = JOptionPane.showConfirmDialog(ventana,
                ventana.texto("¿Borrar \"" + partida.getNombre() + "\"? No se puede deshacer.",
                        "Delete \"" + partida.getNombre() + "\"? This cannot be undone."),
                "FreeFlow", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }
        if (ventana.borrarPartida(numero)) {
            partidas[numero - 1] = null;
            ventana.mostrarMensaje(ventana.texto("Partida borrada", "Game deleted"), MensajeFlotante.Tipo.INFO);
        } else {
            ventana.mostrarMensaje(ventana.texto("No se pudo borrar la partida", "Could not delete the game"),
                    MensajeFlotante.Tipo.ERROR);
        }
        actualizarTextos();
    }

    private void volver() {
        if (!ventana.getNavegacion().regresar()) {
            ventana.getNavegacion().irSinRegreso(VentanaPrincipal.PANTALLA_MENU);
        }
    }

    private void dibujarNiveles(Graphics2D g, Partida partida, int x, int y) {
        for (int nivel = 1; nivel <= Partida.TOTAL_NIVELES; nivel++) {
            int cx = x + (nivel - 1) * 30;
            g.setStroke(new BasicStroke(2f));
            if (partida.estaCompletado(nivel)) {
                g.setColor(RecursosImagenes.DORADO);
                g.fillOval(cx, y, 20, 20);
            } else if (partida.estaDesbloqueado(nivel)) {
                g.setColor(RecursosImagenes.DORADO);
                g.drawOval(cx + 1, y + 1, 18, 18);
            } else {
                g.setColor(new Color(203, 187, 232, 90));
                g.drawOval(cx + 1, y + 1, 18, 18);
            }
        }
    }

    private void dibujarTarjeta(Graphics2D g, int indice) {
        int ancho = getAncho() - TARJETA_X * 2;
        int x = TARJETA_X;
        int y = getTarjetaY(indice);
        Partida partida = partidas[indice];

        g.setColor(new Color(20, 13, 44, partida == null ? 150 : 200));
        g.fillRoundRect(x, y, ancho, TARJETA_ALTO, 30, 30);
        g.setStroke(new BasicStroke(partida == null ? 1.5f : 2f));
        g.setColor(partida == null ? new Color(201, 151, 63, 110) : RecursosImagenes.DORADO_OSCURO);
        g.drawRoundRect(x, y, ancho, TARJETA_ALTO, 30, 30);

        if (partida == null) {
            g.setFont(RecursosImagenes.getFuenteSubtitulo(21f));
            g.setColor(RecursosImagenes.TEXTO_SUAVE);
            g.drawString(ventana.texto("Espacio " + (indice + 1), "Slot " + (indice + 1)), x + 22, y + 40);
            g.setFont(RecursosImagenes.getFuenteTexto(15f));
            g.drawString(ventana.texto("Partida vacía", "Empty game"), x + 22, y + 68);
            return;
        }

        String esquina = partida.tieneProgreso()
                ? ventana.texto("Nivel " + partida.getNivelEnCurso() + " a medias", "Level " + partida.getNivelEnCurso() + " in progress")
                : formatoFecha.format(new Date(partida.getUltimaVez()));
        g.setFont(RecursosImagenes.getFuenteTexto(13f));
        int anchoEsquina = g.getFontMetrics().stringWidth(esquina);
        g.setColor(partida.tieneProgreso() ? RecursosImagenes.DORADO : RecursosImagenes.TEXTO_SUAVE);
        g.drawString(esquina, x + ancho - 22 - anchoEsquina, y + 36);

        g.setFont(RecursosImagenes.getFuenteSubtitulo(22f));
        g.setColor(RecursosImagenes.DORADO_CLARO);
        g.drawString(recortar(g, partida.getNombre(), ancho - 66 - anchoEsquina), x + 22, y + 38);

        dibujarNiveles(g, partida, x + 22, y + 52);
        g.setFont(RecursosImagenes.getFuenteTexto(15f));
        g.setColor(RecursosImagenes.TEXTO);
        String progreso = partida.getNivelesCompletados() + "/" + Partida.TOTAL_NIVELES
                + ventana.texto(" niveles", " levels");
        g.drawString(progreso, x + 180, y + 67);
        g.setColor(RecursosImagenes.DORADO);
        String estrellas = ventana.texto("Estrellas: ", "Stars: ") + partida.getEstrellasTotales();
        g.drawString(estrellas, x + ancho - 22 - g.getFontMetrics().stringWidth(estrellas), y + 67);

        g.setFont(RecursosImagenes.getFuenteTexto(14f));
        g.setColor(RecursosImagenes.TEXTO_SUAVE);
        String detalle = ventana.texto("Puntaje: ", "Score: ") + partida.getPuntajeTotal() + "   ·   "
                + ventana.texto("Tiempo jugado: ", "Time played: ") + formatearTiempo(partida.getSegundosJugados());
        g.drawString(detalle, x + 22, y + 94);
    }

    private String recortar(Graphics2D g, String texto, int maximo) {
        if (g.getFontMetrics().stringWidth(texto) <= maximo) {
            return texto;
        }
        String corto = texto;
        while (corto.length() > 1 && g.getFontMetrics().stringWidth(corto + "…") > maximo) {
            corto = corto.substring(0, corto.length() - 1);
        }
        return corto + "…";
    }

    private String formatearTiempo(long segundos) {
        long horas = segundos / 3600;
        long minutos = segundos % 3600 / 60;
        long resto = segundos % 60;
        if (horas > 0) {
            return horas + ":" + String.format("%02d", minutos) + ":" + String.format("%02d", resto);
        }
        return minutos + ":" + String.format("%02d", resto);
    }

    @Override
    protected void dibujar(Graphics2D g) {
        dibujarTitulo(g, "FreeFlow", 110, 46f);
        g.setFont(RecursosImagenes.getFuenteTexto(16f));
        g.setColor(RecursosImagenes.TEXTO_SUAVE);
        dibujarTextoCentrado(g, ventana.texto("Elige una partida", "Choose a game"), 150);
        for (int i = 0; i < MAX_PARTIDAS; i++) {
            dibujarTarjeta(g, i);
        }
    }
}