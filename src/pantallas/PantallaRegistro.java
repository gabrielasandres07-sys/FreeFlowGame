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
import componentes.CampoContrasena;
import componentes.RecursosImagenes;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Set;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import usuarios.GestorUsuarios;
import usuarios.Preferencias;
import usuarios.ValidadorContrasena;

public class PantallaRegistro extends Pantalla {

    public static final String NOMBRE = VentanaPrincipal.PANTALLA_REGISTRO;
    private static final int REGLAS_Y = 466;
    private static final int COINCIDEN_Y = 628;

    private final JLabel etiquetaUsuario;
    private final JTextField campoUsuario;
    private final JLabel etiquetaNombre;
    private final JTextField campoNombre;
    private final JLabel etiquetaContrasena;
    private final CampoContrasena campoContrasena;
    private final JLabel etiquetaConfirmacion;
    private final CampoContrasena campoConfirmacion;
    private final JLabel mensajeError;
    private final BotonImagen botonCrear;
    private final BotonImagen botonVolver;
    private final BotonImagen botonIdioma;

    public PantallaRegistro(VentanaPrincipal ventana) {
        super(ventana, "menu");
        etiquetaUsuario = crearEtiqueta();
        campoUsuario = crearCampoTexto();
        etiquetaNombre = crearEtiqueta();
        campoNombre = crearCampoTexto();
        etiquetaContrasena = crearEtiqueta();
        campoContrasena = new CampoContrasena();
        etiquetaConfirmacion = crearEtiqueta();
        campoConfirmacion = new CampoContrasena();
        mensajeError = new JLabel("", SwingConstants.CENTER);
        mensajeError.setForeground(RecursosImagenes.ERROR);
        mensajeError.setFont(RecursosImagenes.getFuenteTexto(14f));
        botonCrear = new BotonImagen("", BotonImagen.Estilo.PRINCIPAL);
        botonVolver = new BotonImagen("", BotonImagen.Estilo.ENLACE);
        botonIdioma = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
        botonIdioma.setFont(RecursosImagenes.getFuenteSubtitulo(15f));

        agregar(botonIdioma, 344, 48, 70, 40);
        agregar(etiquetaUsuario, 56, 204, 318, 22);
        agregar(campoUsuario, 50, 228, 330, 50);
        agregar(etiquetaNombre, 56, 288, 318, 22);
        agregar(campoNombre, 50, 312, 330, 50);
        agregar(etiquetaContrasena, 56, 372, 318, 22);
        agregar(campoContrasena, 50, 396, 330, 50);
        agregar(etiquetaConfirmacion, 56, 544, 318, 22);
        agregar(campoConfirmacion, 50, 568, 330, 50);
        agregar(mensajeError, 40, 646, 350, 38);
        agregar(botonCrear, 50, 686, 330, 58);
        agregar(botonVolver, 50, 754, 330, 36);

        campoUsuario.addActionListener(e -> campoNombre.requestFocusInWindow());
        campoNombre.addActionListener(e -> campoContrasena.enfocar());
        campoContrasena.addActionListener(e -> campoConfirmacion.enfocar());
        campoConfirmacion.addActionListener(e -> crearCuenta());
        botonCrear.addActionListener(e -> crearCuenta());
        botonVolver.addActionListener(e -> volver());
        botonIdioma.addActionListener(e -> ventana.setIdioma(ventana.texto(Preferencias.INGLES, Preferencias.ESPANOL)));

        DocumentListener cambios = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                alEscribir();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                alEscribir();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                alEscribir();
            }
        };
        campoUsuario.getDocument().addDocumentListener(cambios);
        campoNombre.getDocument().addDocumentListener(cambios);
        campoContrasena.getCampo().getDocument().addDocumentListener(cambios);
        campoConfirmacion.getCampo().getDocument().addDocumentListener(cambios);
    }

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    @Override
    public void actualizarTextos() {
        etiquetaUsuario.setText(ventana.texto("Usuario (sin espacios)", "Username (no spaces)"));
        etiquetaNombre.setText(ventana.texto("Nombre completo", "Full name"));
        etiquetaContrasena.setText(ventana.texto("Contraseña", "Password"));
        etiquetaConfirmacion.setText(ventana.texto("Confirmar contraseña", "Confirm password"));
        botonCrear.setText(ventana.texto("Crear cuenta", "Create account"));
        botonVolver.setText(ventana.texto("¿Ya tienes cuenta? Inicia sesión", "Have an account? Sign in"));
        botonIdioma.setText(ventana.texto("ES", "EN"));
        mensajeError.setText("");
        repintar();
    }

    @Override
    protected void alMostrar() {
        limpiar();
        SwingUtilities.invokeLater(campoUsuario::requestFocusInWindow);
    }

    private void alEscribir() {
        mensajeError.setText("");
        repintar();
    }

    private void limpiar() {
        campoUsuario.setText("");
        campoNombre.setText("");
        campoContrasena.limpiar();
        campoConfirmacion.limpiar();
        campoContrasena.setContrasenaVisible(false);
        campoConfirmacion.setContrasenaVisible(false);
        mensajeError.setText("");
    }

    private void crearCuenta() {
        String usuario = campoUsuario.getText().trim();
        String contrasena = campoContrasena.getTexto();
        GestorUsuarios gestor = ventana.getGestorUsuarios();
        GestorUsuarios.Resultado resultado = gestor.registrar(usuario, campoNombre.getText(),
                contrasena, campoConfirmacion.getTexto());
        if (resultado != GestorUsuarios.Resultado.OK) {
            enfocarCampoDe(resultado);
            mensajeError.setText("<html><div style='text-align:center'>" + ventana.textoResultado(resultado) + "</div></html>");
            return;
        }
        GestorUsuarios.Resultado sesion = gestor.iniciarSesion(usuario, contrasena);
        limpiar();
        if (sesion == GestorUsuarios.Resultado.OK) {
            ventana.alIniciarSesion();
        } else {
            volver();
        }
    }

    private void enfocarCampoDe(GestorUsuarios.Resultado resultado) {
        switch (resultado) {
            case NOMBRE_VACIO:
                campoNombre.requestFocusInWindow();
                break;
            case CONTRASENA_VACIA:
            case CONTRASENA_DEBIL:
                campoContrasena.enfocar();
                break;
            case CONTRASENAS_NO_COINCIDEN:
                campoConfirmacion.limpiar();
                campoConfirmacion.enfocar();
                break;
            default:
                campoUsuario.requestFocusInWindow();
                break;
        }
    }

    private void volver() {
        if (!ventana.getNavegacion().regresar()) {
            ventana.getNavegacion().irSinRegreso(VentanaPrincipal.PANTALLA_LOGIN);
        }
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
        Set<ValidadorContrasena.Regla> cumplidas = ValidadorContrasena.reglasCumplidas(campoContrasena.getTexto());
        g.setFont(RecursosImagenes.getFuenteTexto(14f));
        int i = 0;
        for (ValidadorContrasena.Regla regla : ValidadorContrasena.Regla.values()) {
            int x = 60 + (i % 2) * 165;
            int y = REGLAS_Y + (i / 2) * 24;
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
        boolean coinciden = confirmacion.equals(campoContrasena.getTexto());
        dibujarMarca(g, 60, COINCIDEN_Y, coinciden);
        g.setFont(RecursosImagenes.getFuenteTexto(14f));
        g.setColor(coinciden ? RecursosImagenes.EXITO : RecursosImagenes.ERROR);
        g.drawString(coinciden
                ? ventana.texto("Las contraseñas coinciden", "Passwords match")
                : ventana.texto("Las contraseñas no coinciden", "Passwords do not match"), 84, COINCIDEN_Y + 13);
    }

    @Override
    protected void dibujar(Graphics2D g) {
        int ancho = getAncho();
        g.setColor(new Color(20, 13, 44, 185));
        g.fillRoundRect(30, 184, ancho - 60, 624, 36, 36);
        g.setStroke(new BasicStroke(1.5f));
        g.setColor(new Color(201, 151, 63, 140));
        g.drawRoundRect(30, 184, ancho - 60, 624, 36, 36);

        dibujarTitulo(g, "FreeFlow", 110, 46f);
        g.setFont(RecursosImagenes.getFuenteTexto(16f));
        g.setColor(RecursosImagenes.TEXTO_SUAVE);
        dibujarTextoCentrado(g, ventana.texto("Crea tu cuenta", "Create your account"), 150);

        dibujarReglas(g);
        dibujarCoincidencia(g);
    }
}