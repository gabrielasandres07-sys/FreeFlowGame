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
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import niveles.Universo;
import usuarios.GestorUsuarios;
import usuarios.Preferencias;
import usuarios.Usuario;

public class PantallaAvatar extends Pantalla {

    public static final String NOMBRE = VentanaPrincipal.PANTALLA_AVATAR;

    private static final String[] NARNIA = {"aslan", "lucy", "edmund", "peter", "susan", "tumnus"};
    private static final String[] HOGWARTS = {"harry", "hermione", "ron", "luna", "draco", "cho", "hagrid", "dumbledore"};
    private static final String[] STAR_WARS = {};
    private static final String PROPIO = VentanaPrincipal.AVATAR_PROPIO;
    private static final String SUBIR = "+subir";
    private static final int LADO_FOTO = 300;
    private static final long PESO_MAXIMO = 15L * 1024 * 1024;

    private static final int VISTA_TAMANO = 100;
    private static final int VISTA_Y = 128;
    private static final int SECCIONES_Y = 300;
    private static final int POR_FILA = 6;
    private static final int TAMANO = 54;
    private static final int SEPARACION = 10;
    private static final int PASO_FILA = 64;
    private static final int ALTO_TITULO = 34;

    private static class Casilla {

        private final String id;
        private final Rectangle area;

        Casilla(String id, Rectangle area) {
            this.id = id;
            this.area = area;
        }
    }

    private static class Seccion {

        private final String espanol;
        private final String ingles;
        private final int y;

        Seccion(String espanol, String ingles, int y) {
            this.espanol = espanol;
            this.ingles = ingles;
            this.y = y;
        }
    }

    private final List<Casilla> casillas = new ArrayList<>();
    private final List<Seccion> secciones = new ArrayList<>();
    private final BotonImagen botonInicial;
    private final BotonImagen botonGuardar;
    private final BotonImagen botonVolver;
    private final BotonImagen botonIdioma;
    private int finSecciones;
    private String seleccionado = Usuario.AVATAR_POR_DEFECTO;
    private String encima;
    private BufferedImage fotoNueva;

    public PantallaAvatar(VentanaPrincipal ventana) {
        super(ventana, "menu");
        botonInicial = new BotonImagen("", BotonImagen.Estilo.ENLACE);
        botonGuardar = new BotonImagen("", BotonImagen.Estilo.PRINCIPAL);
        botonVolver = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
        botonIdioma = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
        botonIdioma.setFont(RecursosImagenes.getFuenteSubtitulo(15f));

        agregar(botonIdioma, 344, 48, 70, 40);
        agregar(botonInicial, 105, 256, 220, 30);
        agregar(botonGuardar, 65, 752, 300, 58);
        agregar(botonVolver, 115, 826, 200, 50);

        botonInicial.addActionListener(e -> elegir(Usuario.AVATAR_POR_DEFECTO));
        botonGuardar.addActionListener(e -> guardar());
        botonVolver.addActionListener(e -> volver());
        botonIdioma.addActionListener(e -> ventana.setIdioma(ventana.texto(Preferencias.INGLES, Preferencias.ESPANOL)));

        MouseAdapter raton = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                String id = buscar(e.getX(), e.getY());
                if (SUBIR.equals(id)) {
                    subirFoto();
                } else if (id != null) {
                    elegir(id);
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                String id = buscar(e.getX(), e.getY());
                if (id == null ? encima != null : !id.equals(encima)) {
                    encima = id;
                    panel.setCursor(Cursor.getPredefinedCursor(id == null ? Cursor.DEFAULT_CURSOR : Cursor.HAND_CURSOR));
                    repintar();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                encima = null;
                repintar();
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
        botonInicial.setText(ventana.texto("Usar mi inicial", "Use my initial"));
        botonGuardar.setText(ventana.texto("Guardar", "Save"));
        botonVolver.setText(ventana.texto("Volver", "Back"));
        botonIdioma.setText(ventana.texto("EN", "ES"));
        repintar();
    }

    @Override
    protected void alMostrar() {
        Usuario usuario = ventana.getGestorUsuarios().getUsuarioActual();
        seleccionado = usuario == null ? Usuario.AVATAR_POR_DEFECTO : usuario.getAvatar();
        encima = null;
        fotoNueva = null;
        armarCasillas();
        actualizarBotones();
    }

    private void armarCasillas() {
        casillas.clear();
        secciones.clear();
        List<String> fotos = new ArrayList<>();
        if (getFoto() != null) {
            fotos.add(PROPIO);
        }
        fotos.add(SUBIR);
        int y = agregarSeccion("Tu foto", "Your photo", fotos, SECCIONES_Y);
        y = agregarSeccion(Universo.NARNIA.getNombre(), Universo.NARNIA.getNombre(), NARNIA, y);
        y = agregarSeccion(Universo.HOGWARTS.getNombre(), Universo.HOGWARTS.getNombre(), HOGWARTS, y);
        y = agregarSeccion(Universo.STAR_WARS.getNombre(), Universo.STAR_WARS.getNombre(), STAR_WARS, y);
        finSecciones = y;
    }

    private int agregarSeccion(String espanol, String ingles, String[] ids, int y) {
        List<String> disponibles = new ArrayList<>();
        for (String id : ids) {
            if (RecursosImagenes.getAvatar(id) != null) {
                disponibles.add(id);
            }
        }
        return agregarSeccion(espanol, ingles, disponibles, y);
    }

    private int agregarSeccion(String espanol, String ingles, List<String> disponibles, int y) {
        if (disponibles.isEmpty()) {
            return y;
        }
        secciones.add(new Seccion(espanol, ingles, y));
        int anchoFila = POR_FILA * TAMANO + (POR_FILA - 1) * SEPARACION;
        int x0 = (VentanaPrincipal.ANCHO - anchoFila) / 2;
        for (int i = 0; i < disponibles.size(); i++) {
            int x = x0 + (i % POR_FILA) * (TAMANO + SEPARACION);
            int fila = y + ALTO_TITULO + (i / POR_FILA) * PASO_FILA;
            casillas.add(new Casilla(disponibles.get(i), new Rectangle(x, fila, TAMANO, TAMANO)));
        }
        int filas = (disponibles.size() + POR_FILA - 1) / POR_FILA;
        return y + ALTO_TITULO + filas * PASO_FILA + 6;
    }

    private String buscar(int x, int y) {
        for (Casilla casilla : casillas) {
            Rectangle a = casilla.area;
            double dx = x - a.getCenterX();
            double dy = y - a.getCenterY();
            if (dx * dx + dy * dy <= (TAMANO / 2.0) * (TAMANO / 2.0)) {
                return casilla.id;
            }
        }
        return null;
    }

    private void elegir(String id) {
        seleccionado = id;
        actualizarBotones();
        repintar();
    }

    private BufferedImage getFoto() {
        if (fotoNueva != null) {
            return fotoNueva;
        }
        return ventana.getFotoPropia(ventana.getGestorUsuarios().getUsuarioActual());
    }

    private BufferedImage getImagen(String id) {
        if (PROPIO.equals(id)) {
            return getFoto();
        }
        if (Usuario.AVATAR_POR_DEFECTO.equals(id) || SUBIR.equals(id)) {
            return null;
        }
        return RecursosImagenes.getAvatar(id);
    }

    private void subirFoto() {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle(ventana.texto("Elige una foto", "Choose a photo"));
        selector.setAcceptAllFileFilterUsed(false);
        selector.setFileFilter(new FileNameExtensionFilter(
                ventana.texto("Imágenes (png, jpg)", "Images (png, jpg)"), "png", "jpg", "jpeg"));
        if (selector.showOpenDialog(ventana) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File archivo = selector.getSelectedFile();
        if (archivo.length() > PESO_MAXIMO) {
            ventana.mostrarMensaje(ventana.texto("La imagen pesa más de 15 MB", "The image is larger than 15 MB"),
                    MensajeFlotante.Tipo.ERROR);
            return;
        }
        BufferedImage imagen;
        try {
            imagen = ventana.getGestorArchivos().leerImagen(archivo);
        } catch (IOException e) {
            imagen = null;
        }
        if (imagen == null) {
            ventana.mostrarMensaje(ventana.texto("No se pudo abrir esa imagen", "Could not open that image"),
                    MensajeFlotante.Tipo.ERROR);
            return;
        }
        fotoNueva = recortar(imagen);
        armarCasillas();
        elegir(PROPIO);
    }

    private BufferedImage recortar(BufferedImage imagen) {
        int lado = Math.min(imagen.getWidth(), imagen.getHeight());
        BufferedImage cuadrada = imagen.getSubimage((imagen.getWidth() - lado) / 2,
                (imagen.getHeight() - lado) / 2, lado, lado);
        Image escalada = cuadrada.getScaledInstance(LADO_FOTO, LADO_FOTO, Image.SCALE_SMOOTH);
        BufferedImage foto = new BufferedImage(LADO_FOTO, LADO_FOTO, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = foto.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(escalada, 0, 0, null);
        g.dispose();
        return foto;
    }

    private void actualizarBotones() {
        Usuario usuario = ventana.getGestorUsuarios().getUsuarioActual();
        boolean fotoPendiente = fotoNueva != null && PROPIO.equals(seleccionado);
        botonGuardar.setEnabled(usuario != null && (fotoPendiente || !seleccionado.equals(usuario.getAvatar())));
        botonInicial.setVisible(!Usuario.AVATAR_POR_DEFECTO.equals(seleccionado));
    }

    private void guardar() {
        if (fotoNueva != null && PROPIO.equals(seleccionado)) {
            if (!ventana.guardarFotoPropia(fotoNueva)) {
                ventana.mostrarMensaje(ventana.texto("No se pudo guardar la foto", "Could not save the photo"),
                        MensajeFlotante.Tipo.ERROR);
                return;
            }
            fotoNueva = null;
        }
        GestorUsuarios.Resultado resultado = ventana.getGestorUsuarios().cambiarAvatar(seleccionado);
        if (resultado == GestorUsuarios.Resultado.OK) {
            ventana.mostrarMensaje(ventana.texto("Avatar guardado", "Avatar saved"), MensajeFlotante.Tipo.EXITO);
            volver();
        } else {
            ventana.mostrarMensaje(ventana.textoResultado(resultado), MensajeFlotante.Tipo.ERROR);
        }
    }

    private void volver() {
        if (!ventana.getNavegacion().regresar()) {
            ventana.getNavegacion().irSinRegreso(VentanaPrincipal.PANTALLA_MENU);
        }
    }

    private String nombreDe(String id) {
        if (Usuario.AVATAR_POR_DEFECTO.equals(id)) {
            return ventana.texto("Tu inicial", "Your initial");
        }
        if (PROPIO.equals(id)) {
            return ventana.texto("Tu foto", "Your photo");
        }
        return id.substring(0, 1).toUpperCase() + id.substring(1);
    }

    private void dibujarCirculo(Graphics2D g, String id, Usuario usuario, int x, int y, int tamano) {
        Shape circulo = new Ellipse2D.Double(x, y, tamano, tamano);
        g.setColor(RecursosImagenes.MORADO);
        g.fill(circulo);
        BufferedImage imagen = getImagen(id);
        if (imagen != null) {
            Shape antes = g.getClip();
            g.clip(circulo);
            g.drawImage(imagen, x, y, tamano, tamano, null);
            g.setClip(antes);
        } else if (usuario != null) {
            String inicial = usuario.getNombreCompleto().substring(0, 1).toUpperCase();
            g.setFont(RecursosImagenes.getFuenteTitulo(tamano * 0.44f));
            g.setColor(RecursosImagenes.DORADO);
            int ancho = g.getFontMetrics().stringWidth(inicial);
            int alto = g.getFontMetrics().getAscent();
            g.drawString(inicial, x + (tamano - ancho) / 2, y + (tamano + alto) / 2 - alto / 8);
        }
    }

    private void dibujarSubir(Graphics2D g, Rectangle a) {
        g.setColor(RecursosImagenes.MORADO);
        g.fillOval(a.x, a.y, TAMANO, TAMANO);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f, new float[]{5f, 5f}, 0f));
        g.setColor(SUBIR.equals(encima) ? RecursosImagenes.DORADO_CLARO : RecursosImagenes.DORADO);
        g.drawOval(a.x + 1, a.y + 1, TAMANO - 2, TAMANO - 2);
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int cx = a.x + TAMANO / 2;
        int cy = a.y + TAMANO / 2;
        g.drawLine(cx - 10, cy, cx + 10, cy);
        g.drawLine(cx, cy - 10, cx, cy + 10);
    }

    private void dibujarCasilla(Graphics2D g, Casilla casilla) {
        Rectangle a = casilla.area;
        if (SUBIR.equals(casilla.id)) {
            dibujarSubir(g, a);
            return;
        }
        dibujarCirculo(g, casilla.id, null, a.x, a.y, TAMANO);
        boolean elegido = casilla.id.equals(seleccionado);
        if (elegido) {
            g.setStroke(new BasicStroke(5f));
            g.setColor(new Color(245, 201, 90, 90));
            g.drawOval(a.x - 4, a.y - 4, TAMANO + 8, TAMANO + 8);
            g.setStroke(new BasicStroke(3f));
            g.setColor(RecursosImagenes.DORADO);
            g.drawOval(a.x - 1, a.y - 1, TAMANO + 2, TAMANO + 2);
        } else {
            g.setStroke(new BasicStroke(casilla.id.equals(encima) ? 2.5f : 1.5f));
            g.setColor(casilla.id.equals(encima) ? RecursosImagenes.DORADO_CLARO : new Color(201, 151, 63, 150));
            g.drawOval(a.x, a.y, TAMANO, TAMANO);
        }
    }

    @Override
    protected void dibujar(Graphics2D g) {
        int ancho = getAncho();
        dibujarTitulo(g, ventana.texto("Tu avatar", "Your avatar"), 100, 40f);

        Usuario usuario = ventana.getGestorUsuarios().getUsuarioActual();
        int vistaX = (ancho - VISTA_TAMANO) / 2;
        dibujarCirculo(g, seleccionado, usuario, vistaX, VISTA_Y, VISTA_TAMANO);
        g.setStroke(new BasicStroke(4f));
        g.setColor(RecursosImagenes.DORADO);
        g.drawOval(vistaX, VISTA_Y, VISTA_TAMANO, VISTA_TAMANO);
        g.setFont(RecursosImagenes.getFuenteSubtitulo(20f));
        g.setColor(RecursosImagenes.DORADO_CLARO);
        dibujarTextoCentrado(g, nombreDe(seleccionado), VISTA_Y + VISTA_TAMANO + 26);

        g.setColor(new Color(20, 13, 44, 185));
        g.fillRoundRect(20, SECCIONES_Y - 12, ancho - 40, finSecciones - SECCIONES_Y + 18, 30, 30);
        g.setStroke(new BasicStroke(1.5f));
        g.setColor(new Color(201, 151, 63, 140));
        g.drawRoundRect(20, SECCIONES_Y - 12, ancho - 40, finSecciones - SECCIONES_Y + 18, 30, 30);

        for (Seccion seccion : secciones) {
            g.setFont(RecursosImagenes.getFuenteSubtitulo(18f));
            g.setColor(RecursosImagenes.DORADO);
            String titulo = ventana.texto(seccion.espanol, seccion.ingles);
            g.drawString(titulo, 40, seccion.y + 18);
            int finTexto = 48 + g.getFontMetrics().stringWidth(titulo);
            g.setStroke(new BasicStroke(1f));
            g.setColor(new Color(201, 151, 63, 90));
            g.drawLine(finTexto, seccion.y + 12, ancho - 40, seccion.y + 12);
        }
        for (Casilla casilla : casillas) {
            dibujarCasilla(g, casilla);
        }
    }
}