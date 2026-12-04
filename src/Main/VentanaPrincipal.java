/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Main;

/**
 *
 * @author USER
 */
import archivos.GestorArchivos;
import archivos.GestorRanking;
import audio.Efecto;
import audio.GestorSonido;
import componentes.BotonImagen;
import componentes.MensajeFlotante;
import componentes.RecursosImagenes;
import hilos.HiloAudio;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.UIManager;
import juego.Partida;
import niveles.GestorNiveles;
import niveles.NivelBase;
import niveles.Universo;
import pantallas.GestorNavegacion;
import pantallas.Pantalla;
import pantallas.PantallaAvatar;
import pantallas.PantallaCarga;
import pantallas.PantallaConfiguracion;
import pantallas.PantallaEstadisticas;
import pantallas.PantallaInicio;
import pantallas.PantallaJuego;
import pantallas.PantallaLogin;
import pantallas.PantallaMapa;
import pantallas.PantallaMenu;
import pantallas.PantallaPartidas;
import pantallas.PantallaRegistro;
import usuarios.GestorUsuarios;
import usuarios.Preferencias;
import usuarios.Usuario;

public class VentanaPrincipal extends JFrame {

    public static final int ANCHO = 430;
    public static final int ALTO = 932;
    public static final String PANTALLA_LOGIN = "login";
    public static final String PANTALLA_REGISTRO = "registro";
    public static final String PANTALLA_MENU = "menu";
    public static final String PANTALLA_PARTIDAS = "partidas";
    public static final String PANTALLA_CONFIGURACION = "configuracion";
    public static final String PANTALLA_ESTADISTICAS = "estadisticas";
    public static final String PANTALLA_MAPA = "mapa";
    public static final String PANTALLA_AVATAR = "avatar";
    public static final String PANTALLA_JUEGO = "juego";
    public static final String AVATAR_PROPIO = "propio";

    private final GestorArchivos gestorArchivos;
    private final GestorRanking gestorRanking;
    private final GestorUsuarios gestorUsuarios;
    private final GestorNavegacion navegacion;
    private final GestorNiveles gestorNiveles;
    private final MensajeFlotante mensajes;
    private final GestorSonido gestorSonido;
    private final HiloAudio hiloAudio;
    private PantallaCarga carga;
    private PantallaJuego pantallaJuego;
    private Partida partidaActual;
    private Universo mundoActual;
    private BufferedImage fotoPropia;
    private String duenoFoto;
    private String idioma = Preferencias.ESPANOL;
    private boolean idiomaElegidoSinSesion;

    public VentanaPrincipal() {
        super("FreeFlow");
        gestorArchivos = new GestorArchivos();
        gestorRanking = new GestorRanking(gestorArchivos);
        gestorUsuarios = new GestorUsuarios(gestorArchivos);
        navegacion = new GestorNavegacion();
        gestorNiveles = new GestorNiveles();
        mensajes = new MensajeFlotante();
        gestorSonido = new GestorSonido();
        hiloAudio = new HiloAudio(gestorSonido);
        BotonImagen.setSonidoClic(() -> gestorSonido.reproducir(Efecto.CLIC));

        navegacion.getContenedor().setPreferredSize(new Dimension(ANCHO, ALTO));
        setContentPane(navegacion.getContenedor());
        setGlassPane(mensajes);
        mensajes.setVisible(true);
        setResizable(false);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salir();
            }
        });

        traducirVentanas();
        mensajes.setIngles(false);
        registrarPantallas();
        pack();
        setLocationRelativeTo(null);
    }

    private void registrarPantallas() {
        carga = new PantallaCarga(this);
        navegacion.registrar(new PantallaInicio(this));
        navegacion.registrar(carga);
        navegacion.registrar(new PantallaLogin(this));
        navegacion.registrar(new PantallaRegistro(this));
        navegacion.registrar(new PantallaMenu(this));
        navegacion.registrar(new PantallaPartidas(this));
        navegacion.registrar(new PantallaMapa(this));
        navegacion.registrar(new PantallaAvatar(this));
        navegacion.registrar(new PantallaConfiguracion(this));
        navegacion.registrar(new PantallaEstadisticas(this));
        pantallaJuego = new PantallaJuego(this);
        navegacion.registrar(pantallaJuego);
    }

    public void iniciar() {
        hiloAudio.start();
        setVisible(true);
        navegacion.irSinRegreso(PantallaInicio.NOMBRE);
    }

    public void viajar(int origen, int destino, String siguiente, boolean anunciarDestino) {
        carga.prepararViaje(origen, destino, siguiente, anunciarDestino);
        navegacion.irSinRegreso(PantallaCarga.NOMBRE);
    }

    public void terminarViaje(String siguiente) {
        if (navegacion.estaRegistrada(siguiente)) {
            navegacion.irSinRegreso(siguiente);
        }
    }

    public void alIniciarSesion() {
        Usuario usuario = gestorUsuarios.getUsuarioActual();
        gestorSonido.setPreferencias(usuario.getPreferencias());
        if (idiomaElegidoSinSesion) {
            usuario.getPreferencias().setIdioma(idioma);
            gestorUsuarios.guardarUsuarioActual();
        }
        idiomaElegidoSinSesion = false;
        setIdioma(usuario.getPreferencias().getIdioma());
        navegacion.irSinRegreso(PANTALLA_MENU);
        mostrarMensaje("¡Bienvenido, " + usuario.getNombreCompleto() + "!", "Welcome, " + usuario.getNombreCompleto() + "!",
                MensajeFlotante.Tipo.INFO);
    }

    public void cerrarSesion() {
        gestorUsuarios.cerrarSesion();
        volverAlLogin();
        mostrarMensaje("Sesión cerrada", "Signed out", MensajeFlotante.Tipo.INFO);
    }

    public void alEliminarCuenta() {
        volverAlLogin();
        mostrarMensaje("Cuenta eliminada", "Account deleted", MensajeFlotante.Tipo.INFO);
    }

    private void volverAlLogin() {
        gestorSonido.setPreferencias(null);
        idiomaElegidoSinSesion = false;
        partidaActual = null;
        mundoActual = null;
        fotoPropia = null;
        duenoFoto = null;
        mensajes.limpiar();
        navegacion.irSinRegreso(PANTALLA_LOGIN);
    }

    private File getArchivoPartida(int numero) {
        String usuario = gestorUsuarios.getUsuarioActual().getNombreUsuario();
        return new File(gestorArchivos.getCarpetaPartidas(usuario), "partida" + numero + ".dat");
    }

    public Partida cargarPartida(int numero) throws IOException {
        if (!gestorUsuarios.haySesion()) {
            return null;
        }
        return gestorArchivos.leer(getArchivoPartida(numero), Partida.class);
    }

    public boolean guardarPartida(Partida partida) {
        if (partida == null || !gestorUsuarios.haySesion()) {
            return false;
        }
        try {
            gestorArchivos.guardar(getArchivoPartida(partida.getNumero()), partida);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public boolean borrarPartida(int numero) {
        if (!gestorUsuarios.haySesion()) {
            return false;
        }
        if (partidaActual != null && partidaActual.getNumero() == numero) {
            partidaActual = null;
        }
        return gestorArchivos.borrar(getArchivoPartida(numero));
    }

    public void elegirPartida(Partida partida) {
        partidaActual = partida;
        mundoActual = null;
        if (navegacion.estaRegistrada(PANTALLA_MAPA)) {
            navegacion.ir(PANTALLA_MAPA);
        } else {
            jugarNivel(partida.tieneProgreso() ? partida.getNivelEnCurso() : partida.getSiguienteNivel());
        }
    }

    public void jugarNivel(int nivel) {
        if (partidaActual == null || !gestorNiveles.existe(nivel) || !partidaActual.estaDesbloqueado(nivel)) {
            mostrarMensaje("Ese nivel todavía está bloqueado", "That level is still locked", MensajeFlotante.Tipo.ERROR);
            return;
        }
        NivelBase datos = gestorNiveles.getNivel(nivel);
        Universo destino = datos.getUniverso();
        if (destino != mundoActual) {
            Universo origen = mundoActual == null ? Universo.values()[Math.max(0, destino.getIndice() - 1)] : mundoActual;
            mundoActual = destino;
            viajar(origen.getIndice(), destino.getIndice(), PANTALLA_JUEGO, true);
            pantallaJuego.prepararNivel(partidaActual, nivel, datos.crearJuego());
        } else {
            pantallaJuego.prepararNivel(partidaActual, nivel, datos.crearJuego());
            navegacion.ir(PANTALLA_JUEGO);
        }
    }

    public Partida getPartidaActual() {
        return partidaActual;
    }

    public BufferedImage getFotoPropia(Usuario usuario) {
        if (usuario == null) {
            return null;
        }
        String nombre = usuario.getNombreUsuario();
        if (!nombre.equals(duenoFoto)) {
            duenoFoto = nombre;
            try {
                fotoPropia = gestorArchivos.leerImagen(gestorArchivos.getArchivoAvatar(nombre));
            } catch (IOException e) {
                fotoPropia = null;
            }
        }
        return fotoPropia;
    }

    public BufferedImage getImagenAvatar(Usuario usuario) {
        if (usuario == null || Usuario.AVATAR_POR_DEFECTO.equals(usuario.getAvatar())) {
            return null;
        }
        if (AVATAR_PROPIO.equals(usuario.getAvatar())) {
            return getFotoPropia(usuario);
        }
        return RecursosImagenes.getAvatar(usuario.getAvatar());
    }

    public boolean guardarFotoPropia(BufferedImage foto) {
        if (foto == null || !gestorUsuarios.haySesion()) {
            return false;
        }
        String nombre = gestorUsuarios.getUsuarioActual().getNombreUsuario();
        try {
            gestorArchivos.guardarImagen(gestorArchivos.getArchivoAvatar(nombre), foto);
        } catch (IOException e) {
            return false;
        }
        duenoFoto = nombre;
        fotoPropia = foto;
        return true;
    }

    public void mostrarMensaje(String texto, MensajeFlotante.Tipo tipo) {
        mensajes.mostrar(texto, tipo);
    }

    public void mostrarMensaje(String espanol, String ingles, MensajeFlotante.Tipo tipo) {
        mensajes.mostrar(espanol, ingles, tipo);
    }

    public void mostrarResultado(GestorUsuarios.Resultado resultado, MensajeFlotante.Tipo tipo) {
        String[] par = parResultado(resultado);
        mostrarMensaje(par[0], par[1], tipo);
    }

    public void salir() {
        int opcion = JOptionPane.showConfirmDialog(this,
                texto("¿Seguro que quieres salir?", "Are you sure you want to exit?"),
                "FreeFlow", JOptionPane.YES_NO_OPTION);
        if (opcion == JOptionPane.YES_OPTION) {
            cerrar();
        }
    }

    public void cerrar() {
        navegacion.liberarTodo();
        hiloAudio.detenerYEsperar(500);
        gestorSonido.detener();
        gestorUsuarios.cerrarSesion();
        RecursosImagenes.liberar();
        dispose();
        System.exit(0);
    }

    public String texto(String espanol, String ingles) {
        return Preferencias.INGLES.equals(idioma) ? ingles : espanol;
    }

    public String getIdioma() {
        return idioma;
    }

    public void setIdioma(String idioma) {
        if (Preferencias.ESPANOL.equals(idioma) || Preferencias.INGLES.equals(idioma)) {
            this.idioma = idioma;
            traducirVentanas();
            mensajes.setIngles(Preferencias.INGLES.equals(idioma));
            if (gestorUsuarios.haySesion()) {
                gestorUsuarios.getUsuarioActual().getPreferencias().setIdioma(idioma);
            } else {
                idiomaElegidoSinSesion = true;
            }
            Pantalla actual = navegacion.getActual();
            if (actual != null) {
                actual.actualizarTextos();
            }
            repaint();
        }
    }

    private void traducirVentanas() {
        UIManager.put("OptionPane.yesButtonText", texto("Sí", "Yes"));
        UIManager.put("OptionPane.noButtonText", texto("No", "No"));
        UIManager.put("OptionPane.okButtonText", texto("Aceptar", "OK"));
        UIManager.put("OptionPane.cancelButtonText", texto("Cancelar", "Cancel"));
        UIManager.put("FileChooser.openDialogTitleText", texto("Abrir", "Open"));
        UIManager.put("FileChooser.openButtonText", texto("Abrir", "Open"));
        UIManager.put("FileChooser.openButtonToolTipText", texto("Abrir el archivo elegido", "Open selected file"));
        UIManager.put("FileChooser.cancelButtonText", texto("Cancelar", "Cancel"));
        UIManager.put("FileChooser.cancelButtonToolTipText", texto("Cerrar sin elegir", "Close without choosing"));
        UIManager.put("FileChooser.lookInLabelText", texto("Buscar en:", "Look in:"));
        UIManager.put("FileChooser.fileNameLabelText", texto("Nombre del archivo:", "File name:"));
        UIManager.put("FileChooser.filesOfTypeLabelText", texto("Tipo de archivo:", "Files of type:"));
        UIManager.put("FileChooser.acceptAllFileFilterText", texto("Todos los archivos", "All files"));
        UIManager.put("FileChooser.upFolderToolTipText", texto("Subir un nivel", "Up one level"));
        UIManager.put("FileChooser.homeFolderToolTipText", texto("Inicio", "Home"));
        UIManager.put("FileChooser.newFolderToolTipText", texto("Nueva carpeta", "New folder"));
        UIManager.put("FileChooser.listViewButtonToolTipText", texto("Lista", "List"));
        UIManager.put("FileChooser.detailsViewButtonToolTipText", texto("Detalles", "Details"));
        UIManager.put("FileChooser.fileNameHeaderText", texto("Nombre", "Name"));
        UIManager.put("FileChooser.fileSizeHeaderText", texto("Tamaño", "Size"));
        UIManager.put("FileChooser.fileDateHeaderText", texto("Modificado", "Modified"));
    }

    public String textoResultado(GestorUsuarios.Resultado resultado) {
        String[] par = parResultado(resultado);
        return texto(par[0], par[1]);
    }

    private String[] parResultado(GestorUsuarios.Resultado resultado) {
        switch (resultado) {
            case OK:
                return new String[]{"", ""};
            case USUARIO_VACIO:
                return new String[]{"Escribe tu nombre de usuario", "Enter your username"};
            case USUARIO_CON_ESPACIOS:
                return new String[]{"El usuario no puede tener espacios", "Username cannot contain spaces"};
            case USUARIO_INVALIDO:
                return new String[]{"Usa solo letras, números o _ (máx. 20)", "Use only letters, numbers or _ (max. 20)"};
            case USUARIO_EXISTE:
                return new String[]{"Ese usuario ya existe", "That username is already taken"};
            case NOMBRE_VACIO:
                return new String[]{"Escribe tu nombre completo", "Enter your full name"};
            case CONTRASENA_VACIA:
                return new String[]{"Escribe tu contraseña", "Enter your password"};
            case CONTRASENA_DEBIL:
                return new String[]{"La contraseña no cumple todas las reglas", "Password does not meet all the rules"};
            case CONTRASENAS_NO_COINCIDEN:
                return new String[]{"Las contraseñas no coinciden", "Passwords do not match"};
            case USUARIO_NO_EXISTE:
                return new String[]{"El usuario no existe", "User does not exist"};
            case CONTRASENA_INCORRECTA:
                return new String[]{"Contraseña incorrecta", "Incorrect password"};
            case SIN_SESION:
                return new String[]{"No hay una sesión iniciada", "No user is signed in"};
            case ARCHIVO_DANADO:
                return new String[]{"Los datos de este usuario están dañados", "This user's data is corrupted"};
            default:
                return new String[]{"No se pudo guardar la información", "Could not save the information"};
        }
    }

    public GestorArchivos getGestorArchivos() {
        return gestorArchivos;
    }

    public GestorRanking getGestorRanking() {
        return gestorRanking;
    }

    public GestorUsuarios getGestorUsuarios() {
        return gestorUsuarios;
    }

    public GestorSonido getGestorSonido() {
        return gestorSonido;
    }

    public GestorNiveles getGestorNiveles() {
        return gestorNiveles;
    }

    public GestorNavegacion getNavegacion() {
        return navegacion;
    }
}