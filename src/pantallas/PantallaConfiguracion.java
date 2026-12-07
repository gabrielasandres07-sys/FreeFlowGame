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
import audio.GestorSonido;
import audio.Pista;
import componentes.BarraVolumen;
import componentes.BotonImagen;
import componentes.CampoContrasena;
import componentes.MensajeFlotante;
import componentes.RecursosImagenes;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import usuarios.GestorUsuarios;
import usuarios.Preferencias;
import usuarios.Usuario;
import usuarios.ValidadorContrasena;

public class PantallaConfiguracion extends Pantalla {

    public static final String NOMBRE = VentanaPrincipal.PANTALLA_CONFIGURACION;

    private enum Seccion {
        DATOS, IMAGENES, AUDIO, IDIOMA
    }

    private static final int TARJETA_Y = 196;
    private static final int TARJETA_ALTO = 600;
    private static final int PISTAS_Y = 246;
    private static final int PISTA_ALTO = 40;
    private static final int AVATAR_TAMANO = 130;
    private static final int REGLAS_Y = 586;
    private static final int COINCIDEN_Y = 724;

    private final Map<Seccion, BotonImagen> pestanas = new EnumMap<>(Seccion.class);
    private final Map<Seccion, List<JComponent>> contenido = new EnumMap<>(Seccion.class);
    private final SimpleDateFormat formatoFecha = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    private final BotonImagen botonVolver;
    private final BotonImagen botonIdioma;
    private final JLabel etiquetaNombre;
    private final JTextField campoNombre;
    private final BotonImagen botonGuardarNombre;
    private final JLabel etiquetaActual;
    private final CampoContrasena campoActual;
    private final JLabel etiquetaNueva;
    private final CampoContrasena campoNueva;
    private final JLabel etiquetaConfirmacion;
    private final CampoContrasena campoConfirmacion;
    private final BotonImagen botonContrasena;
    private final BotonImagen botonEliminar;
    private final BotonImagen botonAvatar;
    private final BarraVolumen barraMusica;
    private final BarraVolumen barraEfectos;
    private final BotonImagen botonMusica;
    private final BotonImagen botonSilencio;
    private final BotonImagen botonEspanol;
    private final BotonImagen botonIngles;
    private Seccion seccion = Seccion.DATOS;
    private Pista escuchando;
    private int pistaEncima = -1;
    private boolean actualizando;

    public PantallaConfiguracion(VentanaPrincipal ventana) {
        super(ventana, "menu");
        botonVolver = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
        botonIdioma = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
        botonVolver.setFont(RecursosImagenes.getFuenteSubtitulo(15f));
        botonIdioma.setFont(RecursosImagenes.getFuenteSubtitulo(15f));
        agregar(botonVolver, 16, 48, 100, 40);
        agregar(botonIdioma, 344, 48, 70, 40);
        botonVolver.addActionListener(e -> volver());
        botonIdioma.addActionListener(e -> cambiarIdioma(ventana.texto(Preferencias.INGLES, Preferencias.ESPANOL)));

        int x = 20;
        for (Seccion s : Seccion.values()) {
            BotonImagen pestana = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
            pestana.setFont(RecursosImagenes.getFuenteSubtitulo(14f));
            agregar(pestana, x, 136, 94, 42);
            pestana.addActionListener(e -> mostrarSeccion(s));
            pestanas.put(s, pestana);
            contenido.put(s, new ArrayList<>());
            x += 98;
        }

        etiquetaNombre = crearEtiqueta();
        campoNombre = crearCampoTexto();
        botonGuardarNombre = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
        botonGuardarNombre.setFont(RecursosImagenes.getFuenteSubtitulo(16f));
        etiquetaActual = crearEtiqueta();
        campoActual = new CampoContrasena();
        etiquetaNueva = crearEtiqueta();
        campoNueva = new CampoContrasena();
        etiquetaConfirmacion = crearEtiqueta();
        campoConfirmacion = new CampoContrasena();
        botonContrasena = new BotonImagen("", BotonImagen.Estilo.PRINCIPAL);
        botonContrasena.setFont(RecursosImagenes.getFuenteSubtitulo(17f));
        poner(Seccion.DATOS, etiquetaNombre, 44, 310, 340, 22);
        poner(Seccion.DATOS, campoNombre, 40, 332, 350, 44);
        poner(Seccion.DATOS, botonGuardarNombre, 40, 382, 350, 38);
        poner(Seccion.DATOS, etiquetaActual, 44, 438, 340, 22);
        poner(Seccion.DATOS, campoActual, 40, 460, 350, 44);
        poner(Seccion.DATOS, etiquetaNueva, 44, 512, 340, 22);
        poner(Seccion.DATOS, campoNueva, 40, 534, 350, 44);
        poner(Seccion.DATOS, etiquetaConfirmacion, 44, 654, 340, 22);
        poner(Seccion.DATOS, campoConfirmacion, 40, 676, 350, 44);
        poner(Seccion.DATOS, botonContrasena, 40, 746, 350, 44);
        botonEliminar = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
        botonEliminar.setFont(RecursosImagenes.getFuenteSubtitulo(13f));
        poner(Seccion.DATOS, botonEliminar, 256, 206, 130, 30);
        botonGuardarNombre.addActionListener(e -> guardarNombre());
        botonContrasena.addActionListener(e -> cambiarContrasena());
        botonEliminar.addActionListener(e -> eliminarCuenta());
        DocumentListener alEscribir = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                repintar();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                repintar();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                repintar();
            }
        };
        campoNueva.getCampo().getDocument().addDocumentListener(alEscribir);
        campoConfirmacion.getCampo().getDocument().addDocumentListener(alEscribir);

        botonAvatar = new BotonImagen("", BotonImagen.Estilo.PRINCIPAL);
        poner(Seccion.IMAGENES, botonAvatar, 65, 480, 300, 56);
        botonAvatar.addActionListener(e -> abrir(VentanaPrincipal.PANTALLA_AVATAR));

        barraMusica = new BarraVolumen(70);
        barraEfectos = new BarraVolumen(80);
        botonMusica = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
        botonSilencio = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
        botonMusica.setFont(RecursosImagenes.getFuenteSubtitulo(15f));
        botonSilencio.setFont(RecursosImagenes.getFuenteSubtitulo(15f));
        int finPistas = PISTAS_Y + 7 * PISTA_ALTO;
        poner(Seccion.AUDIO, barraMusica, 170, finPistas + 22, 214, 30);
        poner(Seccion.AUDIO, barraEfectos, 170, finPistas + 62, 214, 30);
        poner(Seccion.AUDIO, botonMusica, 40, finPistas + 110, 170, 44);
        poner(Seccion.AUDIO, botonSilencio, 220, finPistas + 110, 170, 44);
        barraMusica.addChangeListener(e -> cambiarVolumen());
        barraEfectos.addChangeListener(e -> cambiarVolumen());
        botonMusica.addActionListener(e -> {
            Preferencias p = getPreferencias();
            if (p != null) {
                p.setMusicaActiva(!p.isMusicaActiva());
                aplicarAudio();
            }
        });
        botonSilencio.addActionListener(e -> {
            Preferencias p = getPreferencias();
            if (p != null) {
                p.setSilenciado(!p.estaSilenciado());
                aplicarAudio();
            }
        });

        botonEspanol = new BotonImagen("Español", BotonImagen.Estilo.SECUNDARIO);
        botonIngles = new BotonImagen("English", BotonImagen.Estilo.SECUNDARIO);
        poner(Seccion.IDIOMA, botonEspanol, 65, 330, 300, 58);
        poner(Seccion.IDIOMA, botonIngles, 65, 408, 300, 58);
        botonEspanol.addActionListener(e -> cambiarIdioma(Preferencias.ESPANOL));
        botonIngles.addActionListener(e -> cambiarIdioma(Preferencias.INGLES));

        MouseAdapter raton = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (seccion != Seccion.AUDIO) {
                    return;
                }
                int fila = filaPista(e.getY(), e.getX());
                if (fila < 0) {
                    return;
                }
                if (e.getX() >= 330) {
                    escuchar(fila);
                } else {
                    elegirPista(fila);
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                int fila = seccion == Seccion.AUDIO ? filaPista(e.getY(), e.getX()) : -1;
                if (fila != pistaEncima) {
                    pistaEncima = fila;
                    panel.setCursor(Cursor.getPredefinedCursor(fila >= 0 ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                    repintar();
                }
            }
        };
        panel.addMouseListener(raton);
        panel.addMouseMotionListener(raton);
        mostrarSeccion(Seccion.DATOS);
    }

    private void poner(Seccion s, JComponent componente, int x, int y, int ancho, int alto) {
        agregar(componente, x, y, ancho, alto);
        contenido.get(s).add(componente);
    }

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    @Override
    protected void alMostrar() {
        escuchando = null;
        Usuario usuario = getUsuario();
        campoNombre.setText(usuario == null ? "" : usuario.getNombreCompleto());
        campoActual.limpiar();
        campoNueva.limpiar();
        campoConfirmacion.limpiar();
        cargarAudio();
        mostrarSeccion(seccion);
    }

    @Override
    protected void alOcultar() {
        if (escuchando != null) {
            escuchando = null;
            ventana.getGestorSonido().reproducirMenu();
        }
    }

    @Override
    public void actualizarTextos() {
        botonVolver.setText(ventana.texto("Volver", "Back"));
        botonIdioma.setText(ventana.texto("ES", "EN"));
        pestanas.get(Seccion.DATOS).setText(ventana.texto("Datos", "Profile"));
        pestanas.get(Seccion.IMAGENES).setText(ventana.texto("Imágenes", "Images"));
        pestanas.get(Seccion.AUDIO).setText("Audio");
        pestanas.get(Seccion.IDIOMA).setText(ventana.texto("Idioma", "Language"));
        etiquetaNombre.setText(ventana.texto("Nombre completo", "Full name"));
        botonGuardarNombre.setText(ventana.texto("Guardar nombre", "Save name"));
        etiquetaActual.setText(ventana.texto("Contraseña actual", "Current password"));
        etiquetaNueva.setText(ventana.texto("Contraseña nueva", "New password"));
        etiquetaConfirmacion.setText(ventana.texto("Confirmar contraseña nueva", "Confirm new password"));
        botonContrasena.setText(ventana.texto("Cambiar contraseña", "Change password"));
        botonEliminar.setText(ventana.texto("Eliminar cuenta", "Delete account"));
        botonAvatar.setText(ventana.texto("Cambiar avatar", "Change avatar"));
        actualizarBotonesAudio();
        repintar();
    }

    private Usuario getUsuario() {
        return ventana.getGestorUsuarios().getUsuarioActual();
    }

    private Preferencias getPreferencias() {
        Usuario usuario = getUsuario();
        return usuario == null ? null : usuario.getPreferencias();
    }

    private void mostrarSeccion(Seccion nueva) {
        seccion = nueva;
        for (Map.Entry<Seccion, List<JComponent>> par : contenido.entrySet()) {
            for (JComponent componente : par.getValue()) {
                componente.setVisible(par.getKey() == nueva);
            }
        }
        pistaEncima = -1;
        panel.setCursor(Cursor.getDefaultCursor());
        repintar();
    }

    private void abrir(String pantalla) {
        if (ventana.getNavegacion().estaRegistrada(pantalla)) {
            ventana.getNavegacion().ir(pantalla);
        }
    }

    private void volver() {
        if (!ventana.getNavegacion().regresar()) {
            ventana.getNavegacion().irSinRegreso(VentanaPrincipal.PANTALLA_MENU);
        }
    }

    private void guardarNombre() {
        GestorUsuarios.Resultado resultado = ventana.getGestorUsuarios().cambiarNombreCompleto(campoNombre.getText());
        if (resultado == GestorUsuarios.Resultado.OK) {
            campoNombre.setText(getUsuario().getNombreCompleto());
            ventana.mostrarMensaje("Nombre actualizado", "Name updated", MensajeFlotante.Tipo.EXITO);
        } else {
            ventana.mostrarResultado(resultado, MensajeFlotante.Tipo.ERROR);
        }
        repintar();
    }

    private void cambiarContrasena() {
        GestorUsuarios.Resultado resultado = ventana.getGestorUsuarios().cambiarContrasena(
                campoActual.getTexto(), campoNueva.getTexto(), campoConfirmacion.getTexto());
        if (resultado == GestorUsuarios.Resultado.OK) {
            campoActual.limpiar();
            campoNueva.limpiar();
            campoConfirmacion.limpiar();
            ventana.mostrarMensaje("Contraseña actualizada", "Password updated", MensajeFlotante.Tipo.EXITO);
        } else {
            ventana.mostrarResultado(resultado, MensajeFlotante.Tipo.ERROR);
        }
    }

    private void eliminarCuenta() {
        int primera = JOptionPane.showConfirmDialog(ventana,
                ventana.texto("¿Seguro que quieres eliminar tu cuenta?\nSe borrarán tu perfil, tus partidas y tus estadísticas.\nNo se puede deshacer.",
                        "Are you sure you want to delete your account?\nYour profile, games and statistics will be erased.\nThis cannot be undone."),
                "FreeFlow", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (primera != JOptionPane.YES_OPTION) {
            return;
        }
        JPasswordField confirmacion = new JPasswordField();
        JPanel contenidoDialogo = new JPanel(new BorderLayout(0, 8));
        contenidoDialogo.add(new JLabel(ventana.texto("Escribe tu contraseña para confirmar:",
                "Type your password to confirm:")), BorderLayout.NORTH);
        contenidoDialogo.add(confirmacion, BorderLayout.CENTER);
        int segunda = JOptionPane.showConfirmDialog(ventana, contenidoDialogo, "FreeFlow",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if (segunda != JOptionPane.OK_OPTION) {
            return;
        }
        GestorUsuarios.Resultado resultado = ventana.getGestorUsuarios().eliminarCuenta(new String(confirmacion.getPassword()));
        if (resultado == GestorUsuarios.Resultado.OK) {
            ventana.alEliminarCuenta();
        } else {
            ventana.mostrarResultado(resultado, MensajeFlotante.Tipo.ERROR);
        }
    }

    private void cargarAudio() {
        Preferencias p = getPreferencias();
        actualizando = true;
        barraMusica.setValue(p == null ? 70 : p.getVolumenMusica());
        barraEfectos.setValue(p == null ? 80 : p.getVolumenEfectos());
        actualizando = false;
        actualizarBotonesAudio();
    }

    private void cambiarVolumen() {
        Preferencias p = getPreferencias();
        if (actualizando || p == null) {
            return;
        }
        p.setVolumenMusica(barraMusica.getValue());
        p.setVolumenEfectos(barraEfectos.getValue());
        ventana.getGestorSonido().actualizarVolumen();
        if (!barraMusica.getValueIsAdjusting() && !barraEfectos.getValueIsAdjusting()) {
            ventana.getGestorUsuarios().guardarUsuarioActual();
        }
        repintar();
    }

    private void aplicarAudio() {
        ventana.getGestorSonido().actualizarVolumen();
        ventana.getGestorUsuarios().guardarUsuarioActual();
        actualizarBotonesAudio();
        repintar();
    }

    private void actualizarBotonesAudio() {
        Preferencias p = getPreferencias();
        boolean musica = p == null || p.isMusicaActiva();
        boolean silencio = p != null && p.estaSilenciado();
        botonMusica.setText(musica ? ventana.texto("Música: sí", "Music: on") : ventana.texto("Música: no", "Music: off"));
        botonSilencio.setText(silencio ? ventana.texto("Silencio: sí", "Mute: on") : ventana.texto("Silencio: no", "Mute: off"));
        barraMusica.setEnabled(musica && !silencio);
        barraEfectos.setEnabled(!silencio);
    }

    private int filaPista(int y, int x) {
        if (x < 30 || x > 400 || y < PISTAS_Y) {
            return -1;
        }
        int fila = (y - PISTAS_Y) / PISTA_ALTO;
        return fila < ventana.getGestorSonido().getPistasMenu().size() ? fila : -1;
    }

    private void elegirPista(int fila) {
        Preferencias p = getPreferencias();
        if (p == null) {
            return;
        }
        p.setPistaMenu(fila);
        escuchando = null;
        ventana.getGestorSonido().reproducirMenu();
        ventana.getGestorUsuarios().guardarUsuarioActual();
        repintar();
    }

    private void escuchar(int fila) {
        GestorSonido sonido = ventana.getGestorSonido();
        Pista pista = sonido.getPistasMenu().get(fila);
        if (pista.equals(escuchando)) {
            escuchando = null;
            sonido.reproducirMenu();
        } else {
            escuchando = pista;
            sonido.cambiarMusica(pista);
        }
        repintar();
    }

    private void cambiarIdioma(String idioma) {
        ventana.setIdioma(idioma);
        ventana.getGestorUsuarios().guardarUsuarioActual();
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
        g.fillRoundRect(activa.getX() + 14, activa.getY() + activa.getHeight() + 5, activa.getWidth() - 28, 4, 4, 4);
    }

    private void dibujarDato(Graphics2D g, String titulo, String valor, int y) {
        g.setFont(RecursosImagenes.getFuenteTexto(15f));
        g.setColor(RecursosImagenes.TEXTO_SUAVE);
        g.drawString(titulo, 44, y);
        g.setFont(RecursosImagenes.getFuenteSubtitulo(16f));
        g.setColor(RecursosImagenes.DORADO_CLARO);
        g.drawString(valor, 386 - g.getFontMetrics().stringWidth(valor), y);
    }

    private void dibujarDatos(Graphics2D g, Usuario usuario) {
        g.setFont(RecursosImagenes.getFuenteSubtitulo(18f));
        g.setColor(RecursosImagenes.DORADO);
        g.drawString(ventana.texto("Tu cuenta", "Your account"), 44, 226);
        dibujarDato(g, ventana.texto("Usuario", "Username"), "@" + usuario.getNombreUsuario(), 250);
        dibujarDato(g, ventana.texto("Registro", "Joined"), formatoFecha.format(new Date(usuario.getFechaRegistro())), 272);
        dibujarDato(g, ventana.texto("Última sesión", "Last session"), formatoFecha.format(new Date(usuario.getUltimoAcceso())), 294);
        g.setStroke(new BasicStroke(1f));
        g.setColor(new Color(201, 151, 63, 90));
        g.drawLine(44, 430, 386, 430);
        dibujarReglas(g);
        dibujarCoincidencia(g);
    }

    private String textoRegla(ValidadorContrasena.Regla regla) {
        switch (regla) {
            case LONGITUD:
                return ventana.texto("8 caracteres", "8 characters");
            case MAYUSCULA:
                return ventana.texto("Una mayúscula", "An uppercase");
            case MINUSCULA:
                return ventana.texto("Una minúscula", "A lowercase");
            case NUMERO:
                return ventana.texto("Un número", "A number");
            default:
                return ventana.texto("Un símbolo", "A symbol");
        }
    }

    private void dibujarMarca(Graphics2D g, int x, int y, boolean cumplida) {
        g.setStroke(new BasicStroke(2f));
        if (cumplida) {
            g.setColor(RecursosImagenes.EXITO);
            g.fillOval(x, y, 16, 16);
            g.setColor(RecursosImagenes.MORADO_OSCURO);
            g.drawLine(x + 4, y + 8, x + 7, y + 11);
            g.drawLine(x + 7, y + 11, x + 12, y + 5);
        } else {
            g.setColor(RecursosImagenes.TEXTO_SUAVE);
            g.drawOval(x + 1, y + 1, 14, 14);
            g.drawLine(x + 5, y + 5, x + 11, y + 11);
            g.drawLine(x + 11, y + 5, x + 5, y + 11);
        }
    }

    private void dibujarReglas(Graphics2D g) {
        Set<ValidadorContrasena.Regla> cumplidas = ValidadorContrasena.reglasCumplidas(campoNueva.getTexto());
        g.setFont(RecursosImagenes.getFuenteTexto(14f));
        int i = 0;
        for (ValidadorContrasena.Regla regla : ValidadorContrasena.Regla.values()) {
            int x = 50 + (i % 2) * 170;
            int y = REGLAS_Y + (i / 2) * 22;
            boolean cumplida = cumplidas.contains(regla);
            dibujarMarca(g, x, y, cumplida);
            g.setColor(cumplida ? RecursosImagenes.EXITO : RecursosImagenes.TEXTO_SUAVE);
            g.drawString(textoRegla(regla), x + 24, y + 13);
            i++;
        }
    }

    private void dibujarCoincidencia(Graphics2D g) {
        String confirmacion = campoConfirmacion.getTexto();
        if (confirmacion.isEmpty()) {
            return;
        }
        boolean coinciden = confirmacion.equals(campoNueva.getTexto());
        dibujarMarca(g, 50, COINCIDEN_Y, coinciden);
        g.setFont(RecursosImagenes.getFuenteTexto(14f));
        g.setColor(coinciden ? RecursosImagenes.EXITO : RecursosImagenes.ERROR);
        g.drawString(coinciden
                ? ventana.texto("Las contraseñas coinciden", "Passwords match")
                : ventana.texto("Las contraseñas no coinciden", "Passwords do not match"), 74, COINCIDEN_Y + 13);
    }

    private void dibujarImagenes(Graphics2D g, Usuario usuario) {
        int x = (getAncho() - AVATAR_TAMANO) / 2;
        int y = 250;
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
            g.setFont(RecursosImagenes.getFuenteTitulo(56f));
            g.setColor(RecursosImagenes.DORADO);
            dibujarTextoCentrado(g, inicial, y + AVATAR_TAMANO / 2 + 20);
        }
        g.setStroke(new BasicStroke(4f));
        g.setColor(RecursosImagenes.DORADO);
        g.draw(circulo);
        g.setFont(RecursosImagenes.getFuenteTexto(15f));
        g.setColor(RecursosImagenes.TEXTO_SUAVE);
        dibujarTextoCentrado(g, ventana.texto("Tu avatar aparece en el menú y al jugar",
                "Your avatar shows in the menu and in game"), y + AVATAR_TAMANO + 40);
    }

    private void dibujarAudio(Graphics2D g, Preferencias p) {
        GestorSonido sonido = ventana.getGestorSonido();
        List<Pista> pistas = sonido.getPistasMenu();
        int elegida = p == null ? 0 : p.getPistaMenu();
        boolean ingles = Preferencias.INGLES.equals(ventana.getIdioma());
        g.setFont(RecursosImagenes.getFuenteSubtitulo(17f));
        g.setColor(RecursosImagenes.DORADO);
        g.drawString(ventana.texto("Música del menú y del mapa", "Menu and map music"), 44, 230);
        for (int i = 0; i < pistas.size(); i++) {
            Pista pista = pistas.get(i);
            int y = PISTAS_Y + i * PISTA_ALTO;
            Rectangle fila = new Rectangle(34, y + 3, getAncho() - 68, PISTA_ALTO - 6);
            boolean marcada = i == elegida;
            if (marcada || i == pistaEncima) {
                g.setColor(marcada ? new Color(245, 201, 90, 45) : new Color(203, 187, 232, 25));
                g.fillRoundRect(fila.x, fila.y, fila.width, fila.height, 18, 18);
            }
            g.setStroke(new BasicStroke(2f));
            g.setColor(RecursosImagenes.DORADO);
            g.drawOval(48, y + 12, 16, 16);
            if (marcada) {
                g.fillOval(52, y + 16, 8, 8);
            }
            g.setFont(RecursosImagenes.getFuenteSubtitulo(16f));
            g.setColor(marcada ? RecursosImagenes.DORADO_CLARO : RecursosImagenes.TEXTO);
            g.drawString(pista.getNombre(ingles), 78, y + 26);
            boolean suena = pista.equals(escuchando);
            g.setColor(suena ? RecursosImagenes.DORADO_CLARO : RecursosImagenes.DORADO);
            if (suena) {
                g.fillRect(350, y + 12, 5, 16);
                g.fillRect(360, y + 12, 5, 16);
            } else {
                g.fillPolygon(new int[]{350, 350, 366}, new int[]{y + 11, y + 29, y + 20}, 3);
            }
            g.setFont(RecursosImagenes.getFuenteTexto(12f));
            String texto = suena ? ventana.texto("parar", "stop") : ventana.texto("oír", "play");
            g.drawString(texto, 372, y + 25);
        }
        int finPistas = PISTAS_Y + pistas.size() * PISTA_ALTO;
        g.setFont(RecursosImagenes.getFuenteTexto(15f));
        g.setColor(RecursosImagenes.TEXTO);
        g.drawString(ventana.texto("Música ", "Music ") + barraMusica.getValue() + "%", 44, finPistas + 42);
        g.drawString(ventana.texto("Efectos ", "Effects ") + barraEfectos.getValue() + "%", 44, finPistas + 82);
    }

    private void dibujarIdioma(Graphics2D g) {
        g.setFont(RecursosImagenes.getFuenteSubtitulo(18f));
        g.setColor(RecursosImagenes.DORADO);
        dibujarTextoCentrado(g, ventana.texto("Elige el idioma del juego", "Choose the game language"), 270);
        g.setFont(RecursosImagenes.getFuenteTexto(15f));
        g.setColor(RecursosImagenes.TEXTO_SUAVE);
        dibujarTextoCentrado(g, ventana.texto("Se guarda en tu perfil", "It is saved in your profile"), 298);
        BotonImagen activo = Preferencias.INGLES.equals(ventana.getIdioma()) ? botonIngles : botonEspanol;
        g.setStroke(new BasicStroke(3f));
        g.setColor(RecursosImagenes.DORADO);
        g.drawRoundRect(activo.getX() - 5, activo.getY() - 5, activo.getWidth() + 10, activo.getHeight() + 10,
                activo.getHeight() + 10, activo.getHeight() + 10);
        int cx = activo.getX() + activo.getWidth() - 34;
        int cy = activo.getY() + activo.getHeight() / 2;
        g.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawPolyline(new int[]{cx - 9, cx - 2, cx + 10}, new int[]{cy, cy + 7, cy - 7}, 3);
    }

    @Override
    protected void dibujar(Graphics2D g) {
        dibujarTitulo(g, ventana.texto("Configuración", "Settings"), 110, 34f);
        dibujarPestanas(g);
        dibujarTarjeta(g);
        Usuario usuario = getUsuario();
        if (usuario == null) {
            return;
        }
        switch (seccion) {
            case DATOS:
                dibujarDatos(g, usuario);
                break;
            case IMAGENES:
                dibujarImagenes(g, usuario);
                break;
            case AUDIO:
                dibujarAudio(g, usuario.getPreferencias());
                break;
            default:
                dibujarIdioma(g);
                break;
        }
    }
}