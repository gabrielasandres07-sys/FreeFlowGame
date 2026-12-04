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
import archivos.GestorRanking;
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
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import juego.Partida;
import usuarios.Estadisticas;
import usuarios.Preferencias;
import usuarios.RegistroHistorial;
import usuarios.Usuario;

public class PantallaEstadisticas extends Pantalla {

    public static final String NOMBRE = VentanaPrincipal.PANTALLA_ESTADISTICAS;

    private enum Seccion {
        RESUMEN, HISTORIAL, RANKING
    }

    private static final int TARJETA_Y = 196;
    private static final int TARJETA_ALTO = 600;
    private static final int POR_PAGINA = 10;
    private static final int FILA_HISTORIAL = 46;
    private static final int FILA_RANKING = 48;
    private static final int AVATAR_RANKING = 34;
    private static final int RANKING_Y = 242;
    private static final int AVATAR_COMPARAR = 64;
    private static final int COMPARAR_Y = 380;
    private static final int FILA_COMPARAR = 44;

    private final Map<Seccion, BotonImagen> pestanas = new EnumMap<>(Seccion.class);
    private final SimpleDateFormat formatoFecha = new SimpleDateFormat("dd/MM HH:mm");
    private final Map<String, BufferedImage> avatares = new HashMap<>();
    private final BotonImagen botonVolver;
    private final BotonImagen botonIdioma;
    private final BotonImagen botonAnterior;
    private final BotonImagen botonSiguiente;
    private final BotonImagen botonCerrarComparacion;
    private Seccion seccion = Seccion.RESUMEN;
    private List<GestorRanking.Entrada> top = Collections.emptyList();
    private List<RegistroHistorial> historial = Collections.emptyList();
    private GestorRanking.Entrada miEntrada;
    private int miPosicion;
    private int pagina;
    private GestorRanking.Entrada rival;
    private Estadisticas estadisticasRival;
    private int filaEncima = -1;

    public PantallaEstadisticas(VentanaPrincipal ventana) {
        super(ventana, "menu");
        botonVolver = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
        botonIdioma = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
        botonVolver.setFont(RecursosImagenes.getFuenteSubtitulo(15f));
        botonIdioma.setFont(RecursosImagenes.getFuenteSubtitulo(15f));
        agregar(botonVolver, 16, 48, 100, 40);
        agregar(botonIdioma, 344, 48, 70, 40);
        botonVolver.addActionListener(e -> volver());
        botonIdioma.addActionListener(e -> {
            ventana.setIdioma(ventana.texto(Preferencias.INGLES, Preferencias.ESPANOL));
            ventana.getGestorUsuarios().guardarUsuarioActual();
        });

        int x = 20;
        for (Seccion s : Seccion.values()) {
            BotonImagen pestana = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
            pestana.setFont(RecursosImagenes.getFuenteSubtitulo(15f));
            agregar(pestana, x, 136, 126, 42);
            pestana.addActionListener(e -> {
                rival = null;
                mostrarSeccion(s);
            });
            pestanas.put(s, pestana);
            x += 131;
        }

        botonAnterior = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
        botonSiguiente = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
        botonAnterior.setFont(RecursosImagenes.getFuenteSubtitulo(15f));
        botonSiguiente.setFont(RecursosImagenes.getFuenteSubtitulo(15f));
        agregar(botonAnterior, 40, 736, 120, 42);
        agregar(botonSiguiente, 270, 736, 120, 42);
        botonAnterior.addActionListener(e -> cambiarPagina(-1));
        botonSiguiente.addActionListener(e -> cambiarPagina(1));
        botonCerrarComparacion = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
        botonCerrarComparacion.setFont(RecursosImagenes.getFuenteSubtitulo(15f));
        agregar(botonCerrarComparacion, 105, 742, 220, 42);
        botonCerrarComparacion.addActionListener(e -> {
            rival = null;
            mostrarSeccion(Seccion.RANKING);
        });

        MouseAdapter raton = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int fila = filaRanking(e.getX(), e.getY());
                if (fila >= 0) {
                    abrirComparacion(top.get(fila));
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                int fila = filaRanking(e.getX(), e.getY());
                if (fila != filaEncima) {
                    filaEncima = fila;
                    panel.setCursor(Cursor.getPredefinedCursor(fila >= 0 ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                    repintar();
                }
            }
        };
        panel.addMouseListener(raton);
        panel.addMouseMotionListener(raton);
        mostrarSeccion(Seccion.RESUMEN);
    }

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    @Override
    protected void alMostrar() {
        rival = null;
        cargarDatos();
        pagina = 0;
        mostrarSeccion(seccion);
    }

    @Override
    public void liberarRecursos() {
        avatares.clear();
    }

    @Override
    public void actualizarTextos() {
        botonVolver.setText(ventana.texto("Volver", "Back"));
        botonIdioma.setText(ventana.texto("EN", "ES"));
        pestanas.get(Seccion.RESUMEN).setText(ventana.texto("Resumen", "Summary"));
        pestanas.get(Seccion.HISTORIAL).setText(ventana.texto("Historial", "History"));
        pestanas.get(Seccion.RANKING).setText("Ranking");
        botonAnterior.setText(ventana.texto("Anterior", "Previous"));
        botonSiguiente.setText(ventana.texto("Siguiente", "Next"));
        botonCerrarComparacion.setText(ventana.texto("Volver al ranking", "Back to ranking"));
        repintar();
    }

    private void cargarDatos() {
        Usuario usuario = getUsuario();
        historial = usuario == null ? Collections.emptyList() : usuario.getEstadisticas().getHistorial();
        List<GestorRanking.Entrada> todos = ventana.getGestorRanking().calcular();
        top = new ArrayList<>(todos.subList(0, Math.min(GestorRanking.TOP, todos.size())));
        miEntrada = null;
        miPosicion = 0;
        for (int i = 0; usuario != null && i < todos.size(); i++) {
            if (todos.get(i).getNombreUsuario().equalsIgnoreCase(usuario.getNombreUsuario())) {
                miEntrada = todos.get(i);
                miPosicion = i + 1;
            }
        }
        avatares.clear();
        for (GestorRanking.Entrada entrada : top) {
            avatares.put(entrada.getNombreUsuario(), cargarAvatar(entrada));
        }
        if (miEntrada != null && !avatares.containsKey(miEntrada.getNombreUsuario())) {
            avatares.put(miEntrada.getNombreUsuario(), cargarAvatar(miEntrada));
        }
    }

    private BufferedImage cargarAvatar(GestorRanking.Entrada entrada) {
        String avatar = entrada.getAvatar();
        if (avatar == null || Usuario.AVATAR_POR_DEFECTO.equals(avatar)) {
            return null;
        }
        if (VentanaPrincipal.AVATAR_PROPIO.equals(avatar)) {
            try {
                return ventana.getGestorArchivos().leerImagen(
                        ventana.getGestorArchivos().getArchivoAvatar(entrada.getNombreUsuario()));
            } catch (IOException e) {
                return null;
            }
        }
        return RecursosImagenes.getAvatar(avatar);
    }

    private Usuario getUsuario() {
        return ventana.getGestorUsuarios().getUsuarioActual();
    }

    private int getPaginas() {
        return Math.max(1, (historial.size() + POR_PAGINA - 1) / POR_PAGINA);
    }

    private void mostrarSeccion(Seccion nueva) {
        seccion = nueva;
        boolean conPaginas = nueva == Seccion.HISTORIAL && getPaginas() > 1;
        botonAnterior.setVisible(conPaginas);
        botonSiguiente.setVisible(conPaginas);
        botonAnterior.setEnabled(pagina > 0);
        botonSiguiente.setEnabled(pagina < getPaginas() - 1);
        botonCerrarComparacion.setVisible(nueva == Seccion.RANKING && rival != null);
        filaEncima = -1;
        panel.setCursor(Cursor.getDefaultCursor());
        repintar();
    }

    private boolean esYo(GestorRanking.Entrada entrada) {
        Usuario usuario = getUsuario();
        return usuario != null && entrada.getNombreUsuario().equalsIgnoreCase(usuario.getNombreUsuario());
    }

    private int filaRanking(int x, int y) {
        if (seccion != Seccion.RANKING || rival != null || x < 34 || x > getAncho() - 34 || y < RANKING_Y) {
            return -1;
        }
        int fila = (y - RANKING_Y) / FILA_RANKING;
        if (fila >= top.size() || (y - RANKING_Y) % FILA_RANKING > FILA_RANKING - 6 || esYo(top.get(fila))) {
            return -1;
        }
        return fila;
    }

    private void abrirComparacion(GestorRanking.Entrada otro) {
        rival = otro;
        estadisticasRival = ventana.getGestorUsuarios().leerEstadisticasDe(otro.getNombreUsuario());
        if (!avatares.containsKey(otro.getNombreUsuario())) {
            avatares.put(otro.getNombreUsuario(), cargarAvatar(otro));
        }
        mostrarSeccion(Seccion.RANKING);
    }

    private void cambiarPagina(int cambio) {
        pagina = Math.max(0, Math.min(getPaginas() - 1, pagina + cambio));
        mostrarSeccion(Seccion.HISTORIAL);
    }

    private void volver() {
        if (!ventana.getNavegacion().regresar()) {
            ventana.getNavegacion().irSinRegreso(VentanaPrincipal.PANTALLA_MENU);
        }
    }

    private String formatearTiempo(long segundos) {
        long horas = segundos / 3600;
        long minutos = segundos % 3600 / 60;
        long resto = segundos % 60;
        if (horas > 0) {
            return horas + "h " + String.format("%02d", minutos) + "m";
        }
        return minutos + ":" + String.format("%02d", resto);
    }

    private void dibujarTarjeta(Graphics2D g) {
        g.setColor(new Color(20, 13, 44, 200));
        g.fillRoundRect(20, TARJETA_Y, getAncho() - 40, TARJETA_ALTO, 30, 30);
        g.setStroke(new BasicStroke(1.5f));
        g.setColor(new Color(201, 151, 63, 140));
        g.drawRoundRect(20, TARJETA_Y, getAncho() - 40, TARJETA_ALTO, 30, 30);
    }

    private void dibujarPestanas(Graphics2D g) {
        BotonImagen activa = pestanas.get(seccion);
        g.setColor(RecursosImagenes.DORADO);
        g.fillRoundRect(activa.getX() + 18, activa.getY() + activa.getHeight() + 5, activa.getWidth() - 36, 4, 4, 4);
    }

    private void dibujarCuadro(Graphics2D g, int x, int y, String titulo, String valor) {
        g.setColor(new Color(42, 29, 82, 170));
        g.fillRoundRect(x, y, 167, 86, 22, 22);
        g.setStroke(new BasicStroke(1.2f));
        g.setColor(new Color(201, 151, 63, 110));
        g.drawRoundRect(x, y, 167, 86, 22, 22);
        g.setFont(RecursosImagenes.getFuenteTexto(14f));
        g.setColor(RecursosImagenes.TEXTO_SUAVE);
        g.drawString(titulo, x + (167 - g.getFontMetrics().stringWidth(titulo)) / 2, y + 30);
        g.setFont(RecursosImagenes.getFuenteSubtitulo(25f));
        g.setColor(RecursosImagenes.DORADO_CLARO);
        g.drawString(valor, x + (167 - g.getFontMetrics().stringWidth(valor)) / 2, y + 66);
    }

    private void dibujarResumen(Graphics2D g, Usuario usuario) {
        Estadisticas e = usuario.getEstadisticas();
        int puntaje = miEntrada == null ? 0 : miEntrada.getPuntaje();
        g.setFont(RecursosImagenes.getFuenteSubtitulo(18f));
        g.setColor(RecursosImagenes.DORADO);
        dibujarTextoCentrado(g, usuario.getNombreCompleto(), 232);
        g.setFont(RecursosImagenes.getFuenteTexto(14f));
        g.setColor(RecursosImagenes.TEXTO_SUAVE);
        dibujarTextoCentrado(g, miPosicion > 0
                ? ventana.texto("Puesto #" + miPosicion + " en el ranking", "Rank #" + miPosicion + " on the leaderboard")
                : ventana.texto("Todavía no estás en el ranking", "You are not on the leaderboard yet"), 256);
        String[][] datos = {
            {ventana.texto("Partidas jugadas", "Games played"), String.valueOf(e.getNivelesJugados())},
            {ventana.texto("Niveles completados", "Levels completed"), e.getNivelesCompletados() + "/" + Partida.TOTAL_NIVELES},
            {ventana.texto("Puntaje general", "Overall score"), String.valueOf(puntaje)},
            {ventana.texto("Mejor puntaje", "Best score"), String.valueOf(e.getMejorPuntaje())},
            {ventana.texto("Tiempo total", "Total time"), formatearTiempo(e.getSegundosJugados())},
            {ventana.texto("Tiempo promedio", "Average time"), formatearTiempo(e.getTiempoPromedio())},
            {ventana.texto("Victorias", "Wins"), e.getVictorias() + "  (" + e.getPorcentajeVictorias() + "%)"},
            {ventana.texto("Estrellas ganadas", "Stars earned"), String.valueOf(e.getEstrellasTotales())}
        };
        for (int i = 0; i < datos.length; i++) {
            dibujarCuadro(g, 40 + (i % 2) * 183, 278 + (i / 2) * 102, datos[i][0], datos[i][1]);
        }
        g.setFont(RecursosImagenes.getFuenteTexto(13f));
        g.setColor(RecursosImagenes.TEXTO_SUAVE);
        dibujarTextoCentrado(g, ventana.texto("El puntaje general es el de tu mejor partida",
                "Overall score comes from your best save"), 780);
    }

    private void dibujarEstrellas(Graphics2D g, int cantidad, int x, int y, int tamano) {
        for (int i = 0; i < 3; i++) {
            Path2D.Double estrella = new Path2D.Double();
            double cx = x + i * (tamano + 3) + tamano / 2.0;
            double cy = y + tamano / 2.0;
            for (int p = 0; p < 10; p++) {
                double r = p % 2 == 0 ? tamano / 2.0 : tamano * 0.22;
                double angulo = -Math.PI / 2 + p * Math.PI / 5;
                double px = cx + Math.cos(angulo) * r;
                double py = cy + Math.sin(angulo) * r;
                if (p == 0) {
                    estrella.moveTo(px, py);
                } else {
                    estrella.lineTo(px, py);
                }
            }
            estrella.closePath();
            g.setColor(i < cantidad ? RecursosImagenes.DORADO : new Color(203, 187, 232, 60));
            g.fill(estrella);
        }
    }

    private void dibujarHistorial(Graphics2D g) {
        g.setFont(RecursosImagenes.getFuenteSubtitulo(17f));
        g.setColor(RecursosImagenes.DORADO);
        g.drawString(ventana.texto("Tus últimos intentos", "Your latest attempts"), 44, 230);
        if (historial.isEmpty()) {
            g.setFont(RecursosImagenes.getFuenteTexto(16f));
            g.setColor(RecursosImagenes.TEXTO_SUAVE);
            dibujarTextoCentrado(g, ventana.texto("Todavía no has jugado ningún nivel", "You have not played any level yet"), 470);
            return;
        }
        g.setFont(RecursosImagenes.getFuenteTexto(13f));
        g.setColor(RecursosImagenes.TEXTO_SUAVE);
        String paginas = (pagina + 1) + "/" + getPaginas();
        g.drawString(paginas, 386 - g.getFontMetrics().stringWidth(paginas), 230);
        int inicio = pagina * POR_PAGINA;
        int fin = Math.min(historial.size(), inicio + POR_PAGINA);
        for (int i = inicio; i < fin; i++) {
            RegistroHistorial r = historial.get(i);
            int y = 244 + (i - inicio) * FILA_HISTORIAL;
            g.setColor(new Color(42, 29, 82, (i % 2 == 0) ? 150 : 90));
            g.fillRoundRect(34, y, getAncho() - 68, FILA_HISTORIAL - 6, 16, 16);
            Color color = r.esVictoria() ? RecursosImagenes.EXITO : RecursosImagenes.ERROR;
            g.setColor(color);
            g.fillOval(46, y + 13, 14, 14);
            g.setFont(RecursosImagenes.getFuenteSubtitulo(15f));
            g.setColor(RecursosImagenes.TEXTO);
            g.drawString(ventana.texto("Nivel ", "Level ") + r.getNivel(), 70, y + 18);
            g.setFont(RecursosImagenes.getFuenteTexto(12f));
            g.setColor(RecursosImagenes.TEXTO_SUAVE);
            g.drawString(formatoFecha.format(new Date(r.getFecha())) + "  ·  " + ventana.texto("Partida ", "Save ")
                    + r.getPartida(), 70, y + 34);
            String detalle;
            if (r.esVictoria()) {
                dibujarEstrellas(g, r.getEstrellas(), 214, y + 6, 14);
                detalle = r.getPuntos() + " pts";
            } else {
                detalle = r.getResultado() == RegistroHistorial.Resultado.PERDIDO_TIEMPO
                        ? ventana.texto("Sin tiempo", "Out of time") : ventana.texto("Fallos", "Mistakes");
            }
            g.setFont(RecursosImagenes.getFuenteSubtitulo(15f));
            g.setColor(color);
            g.drawString(detalle, 384 - g.getFontMetrics().stringWidth(detalle), y + 18);
            g.setFont(RecursosImagenes.getFuenteTexto(12f));
            g.setColor(RecursosImagenes.TEXTO_SUAVE);
            String tiempo = formatearTiempo(r.getSegundos()) + "  ·  " + r.getMovimientos() + ventana.texto(" mov.", " moves");
            g.drawString(tiempo, 384 - g.getFontMetrics().stringWidth(tiempo), y + 34);
        }
    }

    private void dibujarAvatar(Graphics2D g, GestorRanking.Entrada entrada, int x, int y) {
        Shape circulo = new Ellipse2D.Double(x, y, AVATAR_RANKING, AVATAR_RANKING);
        g.setColor(RecursosImagenes.MORADO);
        g.fill(circulo);
        BufferedImage imagen = avatares.get(entrada.getNombreUsuario());
        if (imagen != null) {
            Shape antes = g.getClip();
            g.clip(circulo);
            g.drawImage(imagen, x, y, AVATAR_RANKING, AVATAR_RANKING, null);
            g.setClip(antes);
        } else {
            String inicial = entrada.getNombreCompleto().isEmpty() ? "?" : entrada.getNombreCompleto().substring(0, 1).toUpperCase();
            g.setFont(RecursosImagenes.getFuenteTitulo(18f));
            g.setColor(RecursosImagenes.DORADO);
            g.drawString(inicial, x + (AVATAR_RANKING - g.getFontMetrics().stringWidth(inicial)) / 2, y + AVATAR_RANKING / 2 + 7);
        }
        g.setStroke(new BasicStroke(2f));
        g.setColor(RecursosImagenes.DORADO);
        g.draw(circulo);
    }

    private void dibujarFilaRanking(Graphics2D g, GestorRanking.Entrada entrada, int posicion, int y, boolean yo) {
        g.setColor(yo ? new Color(245, 201, 90, 50) : new Color(42, 29, 82, posicion % 2 == 1 ? 150 : 90));
        g.fillRoundRect(34, y, getAncho() - 68, FILA_RANKING - 6, 18, 18);
        if (yo) {
            g.setStroke(new BasicStroke(1.5f));
            g.setColor(RecursosImagenes.DORADO);
            g.drawRoundRect(34, y, getAncho() - 68, FILA_RANKING - 6, 18, 18);
        }
        Color[] medallas = {new Color(245, 201, 90), new Color(206, 212, 222), new Color(214, 141, 84)};
        String numero = String.valueOf(posicion);
        if (posicion <= 3) {
            g.setColor(medallas[posicion - 1]);
            g.fillOval(44, y + 7, 28, 28);
            g.setColor(RecursosImagenes.MORADO_OSCURO);
        } else {
            g.setColor(RecursosImagenes.TEXTO_SUAVE);
        }
        g.setFont(RecursosImagenes.getFuenteSubtitulo(16f));
        g.drawString(numero, 58 - g.getFontMetrics().stringWidth(numero) / 2, y + 27);
        dibujarAvatar(g, entrada, 82, y + 4);
        g.setFont(RecursosImagenes.getFuenteSubtitulo(15f));
        g.setColor(yo ? RecursosImagenes.DORADO_CLARO : RecursosImagenes.TEXTO);
        String nombre = entrada.getNombreCompleto();
        while (g.getFontMetrics().stringWidth(nombre) > 160 && nombre.length() > 3) {
            nombre = nombre.substring(0, nombre.length() - 2);
        }
        if (!nombre.equals(entrada.getNombreCompleto())) {
            nombre = nombre + "…";
        }
        g.drawString(nombre, 126, y + 19);
        g.setFont(RecursosImagenes.getFuenteTexto(12f));
        g.setColor(RecursosImagenes.TEXTO_SUAVE);
        g.drawString("@" + entrada.getNombreUsuario() + "  ·  " + entrada.getNivelesCompletados() + "/"
                + Partida.TOTAL_NIVELES, 126, y + 35);
        String puntos = String.valueOf(entrada.getPuntaje());
        g.setFont(RecursosImagenes.getFuenteSubtitulo(18f));
        g.setColor(RecursosImagenes.DORADO_CLARO);
        g.drawString(puntos, 384 - g.getFontMetrics().stringWidth(puntos), y + 20);
        g.setFont(RecursosImagenes.getFuenteTexto(12f));
        g.setColor(RecursosImagenes.TEXTO_SUAVE);
        String estrellas = entrada.getEstrellas() + ventana.texto(" estrellas", " stars");
        g.drawString(estrellas, 384 - g.getFontMetrics().stringWidth(estrellas), y + 35);
    }

    private void dibujarRanking(Graphics2D g, Usuario usuario) {
        g.setFont(RecursosImagenes.getFuenteSubtitulo(17f));
        g.setColor(RecursosImagenes.DORADO);
        g.drawString(ventana.texto("Mejores jugadores", "Top players"), 44, 230);
        if (top.isEmpty()) {
            g.setFont(RecursosImagenes.getFuenteTexto(16f));
            g.setColor(RecursosImagenes.TEXTO_SUAVE);
            dibujarTextoCentrado(g, ventana.texto("Todavía no hay jugadores", "No players yet"), 470);
            return;
        }
        g.setFont(RecursosImagenes.getFuenteTexto(12f));
        g.setColor(RecursosImagenes.TEXTO_SUAVE);
        String pista = ventana.texto("Toca a alguien para compararte", "Tap someone to compare");
        g.drawString(pista, getAncho() - 44 - g.getFontMetrics().stringWidth(pista), 230);
        for (int i = 0; i < top.size(); i++) {
            GestorRanking.Entrada entrada = top.get(i);
            boolean yo = entrada.getNombreUsuario().equalsIgnoreCase(usuario.getNombreUsuario());
            int y = RANKING_Y + i * FILA_RANKING;
            dibujarFilaRanking(g, entrada, i + 1, y, yo);
            if (i == filaEncima) {
                g.setStroke(new BasicStroke(1.5f));
                g.setColor(RecursosImagenes.DORADO_CLARO);
                g.drawRoundRect(34, y, getAncho() - 68, FILA_RANKING - 6, 18, 18);
            }
        }
        if (miEntrada != null && miPosicion > GestorRanking.TOP) {
            g.setFont(RecursosImagenes.getFuenteTexto(13f));
            g.setColor(RecursosImagenes.TEXTO_SUAVE);
            dibujarTextoCentrado(g, ventana.texto("Tu puesto", "Your rank"), 738);
            dibujarFilaRanking(g, miEntrada, miPosicion, 746, true);
        }
    }

    private void dibujarJugador(Graphics2D g, GestorRanking.Entrada entrada, String nombre, String usuario, int cx) {
        int x = cx - AVATAR_COMPARAR / 2;
        int y = 252;
        Shape circulo = new Ellipse2D.Double(x, y, AVATAR_COMPARAR, AVATAR_COMPARAR);
        g.setColor(RecursosImagenes.MORADO);
        g.fill(circulo);
        BufferedImage imagen = entrada == null ? null : avatares.get(entrada.getNombreUsuario());
        if (imagen != null) {
            Shape antes = g.getClip();
            g.clip(circulo);
            g.drawImage(imagen, x, y, AVATAR_COMPARAR, AVATAR_COMPARAR, null);
            g.setClip(antes);
        } else {
            String inicial = nombre.isEmpty() ? "?" : nombre.substring(0, 1).toUpperCase();
            g.setFont(RecursosImagenes.getFuenteTitulo(28f));
            g.setColor(RecursosImagenes.DORADO);
            g.drawString(inicial, cx - g.getFontMetrics().stringWidth(inicial) / 2, y + AVATAR_COMPARAR / 2 + 10);
        }
        g.setStroke(new BasicStroke(3f));
        g.setColor(RecursosImagenes.DORADO);
        g.draw(circulo);
        g.setFont(RecursosImagenes.getFuenteSubtitulo(15f));
        g.setColor(RecursosImagenes.DORADO_CLARO);
        String corto = nombre;
        while (g.getFontMetrics().stringWidth(corto) > 150 && corto.length() > 3) {
            corto = corto.substring(0, corto.length() - 1);
        }
        if (!corto.equals(nombre)) {
            corto = corto + "…";
        }
        g.drawString(corto, cx - g.getFontMetrics().stringWidth(corto) / 2, y + AVATAR_COMPARAR + 22);
        g.setFont(RecursosImagenes.getFuenteTexto(12f));
        g.setColor(RecursosImagenes.TEXTO_SUAVE);
        String arroba = "@" + usuario;
        g.drawString(arroba, cx - g.getFontMetrics().stringWidth(arroba) / 2, y + AVATAR_COMPARAR + 40);
    }

    private void dibujarFilaComparacion(Graphics2D g, int fila, String titulo, String mio, String suyo, int ganador) {
        int y = COMPARAR_Y + fila * FILA_COMPARAR;
        int izquierda = 112;
        int derecha = getAncho() - 112;
        g.setColor(new Color(42, 29, 82, fila % 2 == 0 ? 150 : 90));
        g.fillRoundRect(34, y, getAncho() - 68, FILA_COMPARAR - 6, 16, 16);
        g.setFont(RecursosImagenes.getFuenteTexto(12f));
        g.setColor(RecursosImagenes.TEXTO_SUAVE);
        dibujarTextoCentrado(g, titulo, y + 24);
        g.setFont(RecursosImagenes.getFuenteSubtitulo(17f));
        g.setColor(ganador > 0 ? RecursosImagenes.EXITO : RecursosImagenes.TEXTO);
        g.drawString(mio, izquierda - g.getFontMetrics().stringWidth(mio) / 2, y + 25);
        g.setColor(ganador < 0 ? RecursosImagenes.EXITO : RecursosImagenes.TEXTO);
        g.drawString(suyo, derecha - g.getFontMetrics().stringWidth(suyo) / 2, y + 25);
    }

    private int comparar(long mio, long suyo, boolean mayorEsMejor) {
        if (mio == suyo) {
            return 0;
        }
        return (mio > suyo) == mayorEsMejor ? 1 : -1;
    }

    private void dibujarComparacion(Graphics2D g, Usuario usuario) {
        g.setFont(RecursosImagenes.getFuenteSubtitulo(17f));
        g.setColor(RecursosImagenes.DORADO);
        dibujarTextoCentrado(g, ventana.texto("Comparación", "Comparison"), 232);
        int izquierda = 112;
        int derecha = getAncho() - 112;
        dibujarJugador(g, miEntrada, usuario.getNombreCompleto(), usuario.getNombreUsuario(), izquierda);
        dibujarJugador(g, rival, rival.getNombreCompleto(), rival.getNombreUsuario(), derecha);
        g.setFont(RecursosImagenes.getFuenteTitulo(30f));
        g.setColor(new Color(122, 74, 18));
        dibujarTextoCentrado(g, "VS", 297);
        g.setColor(RecursosImagenes.DORADO);
        dibujarTextoCentrado(g, "VS", 294);

        Estadisticas mias = usuario.getEstadisticas();
        Estadisticas suyas = estadisticasRival;
        int miPuntaje = miEntrada == null ? 0 : miEntrada.getPuntaje();
        int misEstrellas = miEntrada == null ? 0 : miEntrada.getEstrellas();
        int misNiveles = miEntrada == null ? 0 : miEntrada.getNivelesCompletados();
        String sinDato = "—";
        dibujarFilaComparacion(g, 0, ventana.texto("Puntaje general", "Overall score"),
                String.valueOf(miPuntaje), String.valueOf(rival.getPuntaje()), comparar(miPuntaje, rival.getPuntaje(), true));
        dibujarFilaComparacion(g, 1, ventana.texto("Estrellas", "Stars"),
                String.valueOf(misEstrellas), String.valueOf(rival.getEstrellas()), comparar(misEstrellas, rival.getEstrellas(), true));
        dibujarFilaComparacion(g, 2, ventana.texto("Niveles completados", "Levels completed"),
                misNiveles + "/" + Partida.TOTAL_NIVELES, rival.getNivelesCompletados() + "/" + Partida.TOTAL_NIVELES,
                comparar(misNiveles, rival.getNivelesCompletados(), true));
        dibujarFilaComparacion(g, 3, ventana.texto("Mejor puntaje", "Best score"),
                String.valueOf(mias.getMejorPuntaje()), suyas == null ? sinDato : String.valueOf(suyas.getMejorPuntaje()),
                suyas == null ? 0 : comparar(mias.getMejorPuntaje(), suyas.getMejorPuntaje(), true));
        dibujarFilaComparacion(g, 4, ventana.texto("Partidas jugadas", "Games played"),
                String.valueOf(mias.getNivelesJugados()), suyas == null ? sinDato : String.valueOf(suyas.getNivelesJugados()), 0);
        dibujarFilaComparacion(g, 5, ventana.texto("Victorias", "Wins"),
                mias.getVictorias() + " (" + mias.getPorcentajeVictorias() + "%)",
                suyas == null ? sinDato : suyas.getVictorias() + " (" + suyas.getPorcentajeVictorias() + "%)",
                suyas == null ? 0 : comparar(mias.getPorcentajeVictorias(), suyas.getPorcentajeVictorias(), true));
        dibujarFilaComparacion(g, 6, ventana.texto("Tiempo total", "Total time"),
                formatearTiempo(mias.getSegundosJugados()), suyas == null ? sinDato : formatearTiempo(suyas.getSegundosJugados()), 0);
        boolean conPromedio = suyas != null && mias.getNivelesJugados() > 0 && suyas.getNivelesJugados() > 0;
        dibujarFilaComparacion(g, 7, ventana.texto("Tiempo promedio", "Average time"),
                formatearTiempo(mias.getTiempoPromedio()), suyas == null ? sinDato : formatearTiempo(suyas.getTiempoPromedio()),
                conPromedio ? comparar(mias.getTiempoPromedio(), suyas.getTiempoPromedio(), false) : 0);
    }

    @Override
    protected void dibujar(Graphics2D g) {
        dibujarTitulo(g, ventana.texto("Estadísticas", "Statistics"), 110, 34f);
        dibujarPestanas(g);
        dibujarTarjeta(g);
        Usuario usuario = getUsuario();
        if (usuario == null) {
            return;
        }
        switch (seccion) {
            case RESUMEN:
                dibujarResumen(g, usuario);
                break;
            case HISTORIAL:
                dibujarHistorial(g);
                break;
            default:
                if (rival != null) {
                    dibujarComparacion(g, usuario);
                } else {
                    dibujarRanking(g, usuario);
                }
                break;
        }
    }
}