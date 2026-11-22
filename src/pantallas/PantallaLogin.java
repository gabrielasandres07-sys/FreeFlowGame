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
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import usuarios.GestorUsuarios;
import usuarios.Preferencias;

public class PantallaLogin extends Pantalla {

    public static final String NOMBRE = VentanaPrincipal.PANTALLA_LOGIN;

    private final JLabel etiquetaUsuario;
    private final JTextField campoUsuario;
    private final JLabel etiquetaContrasena;
    private final CampoContrasena campoContrasena;
    private final JLabel mensajeError;
    private final BotonImagen botonEntrar;
    private final BotonImagen botonRegistro;
    private final BotonImagen botonSalir;
    private final BotonImagen botonIdioma;

    public PantallaLogin(VentanaPrincipal ventana) {
        super(ventana, "menu");
        etiquetaUsuario = crearEtiqueta();
        campoUsuario = crearCampoTexto();
        etiquetaContrasena = crearEtiqueta();
        campoContrasena = new CampoContrasena();
        mensajeError = new JLabel("", SwingConstants.CENTER);
        mensajeError.setForeground(RecursosImagenes.ERROR);
        mensajeError.setFont(RecursosImagenes.getFuenteTexto(14f));
        botonEntrar = new BotonImagen("", BotonImagen.Estilo.PRINCIPAL);
        botonRegistro = new BotonImagen("", BotonImagen.Estilo.ENLACE);
        botonSalir = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
        botonIdioma = new BotonImagen("", BotonImagen.Estilo.SECUNDARIO);
        botonIdioma.setFont(RecursosImagenes.getFuenteSubtitulo(15f));

        agregar(botonIdioma, 344, 48, 70, 40);
        agregar(etiquetaUsuario, 56, 336, 318, 22);
        agregar(campoUsuario, 50, 362, 330, 54);
        agregar(etiquetaContrasena, 56, 432, 318, 22);
        agregar(campoContrasena, 50, 458, 330, 54);
        agregar(mensajeError, 40, 518, 350, 42);
        agregar(botonEntrar, 50, 566, 330, 58);
        agregar(botonRegistro, 50, 638, 330, 36);
        agregar(botonSalir, 115, 812, 200, 50);

        campoUsuario.addActionListener(e -> campoContrasena.enfocar());
        campoContrasena.addActionListener(e -> entrar());
        botonEntrar.addActionListener(e -> entrar());
        botonRegistro.addActionListener(e -> irARegistro());
        botonSalir.addActionListener(e -> ventana.salir());
        botonIdioma.addActionListener(e -> cambiarIdioma());
    }

    @Override
    public String getNombre() {
        return NOMBRE;
    }

    @Override
    public void actualizarTextos() {
        etiquetaUsuario.setText(ventana.texto("Usuario", "Username"));
        etiquetaContrasena.setText(ventana.texto("Contraseña", "Password"));
        botonEntrar.setText(ventana.texto("Entrar", "Sign in"));
        botonRegistro.setText(ventana.texto("¿No tienes cuenta? Regístrate", "No account? Sign up"));
        botonSalir.setText(ventana.texto("Salir", "Exit"));
        botonIdioma.setText(ventana.texto("EN", "ES"));
        mensajeError.setText("");
        repintar();
    }

    @Override
    protected void alMostrar() {
        campoContrasena.limpiar();
        mensajeError.setText("");
        SwingUtilities.invokeLater(campoUsuario::requestFocusInWindow);
    }

    private void entrar() {
        String usuario = campoUsuario.getText().trim();
        GestorUsuarios.Resultado resultado = ventana.getGestorUsuarios()
                .iniciarSesion(usuario, campoContrasena.getTexto());
        if (resultado == GestorUsuarios.Resultado.OK) {
            campoUsuario.setText("");
            campoContrasena.limpiar();
            mensajeError.setText("");
            ventana.alIniciarSesion();
            return;
        }
        mostrarError(ventana.textoResultado(resultado));
        if (resultado == GestorUsuarios.Resultado.CONTRASENA_INCORRECTA
                || resultado == GestorUsuarios.Resultado.CONTRASENA_VACIA) {
            campoContrasena.limpiar();
            campoContrasena.enfocar();
        } else {
            campoUsuario.requestFocusInWindow();
        }
    }

    private void irARegistro() {
        if (ventana.getNavegacion().estaRegistrada(VentanaPrincipal.PANTALLA_REGISTRO)) {
            ventana.getNavegacion().ir(VentanaPrincipal.PANTALLA_REGISTRO);
        } 
    }

    private void cambiarIdioma() {
        ventana.setIdioma(ventana.texto(Preferencias.INGLES, Preferencias.ESPANOL));
    }

    private void mostrarError(String mensaje) {
        mensajeError.setText("<html><div style='text-align:center'>" + mensaje + "</div></html>");
    }

    @Override
    protected void dibujar(Graphics2D g) {
        int ancho = getAncho();
        g.setColor(new Color(20, 13, 44, 170));
        g.fillRoundRect(30, 300, ancho - 60, 400, 36, 36);
        g.setStroke(new BasicStroke(1.5f));
        g.setColor(new Color(201, 151, 63, 140));
        g.drawRoundRect(30, 300, ancho - 60, 400, 36, 36);

        dibujarTitulo(g, "FreeFlow", 200, 52f);
        g.setFont(RecursosImagenes.getFuenteTexto(16f));
        g.setColor(RecursosImagenes.TEXTO_SUAVE);
        dibujarTextoCentrado(g, ventana.texto("Inicia sesión para continuar", "Sign in to continue"), 244);
    }
}