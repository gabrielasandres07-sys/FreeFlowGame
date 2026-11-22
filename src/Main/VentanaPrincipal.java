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
import componentes.RecursosImagenes;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import pantallas.GestorNavegacion;
import pantallas.PantallaCarga;
import usuarios.GestorUsuarios;
import usuarios.Preferencias;

public class VentanaPrincipal extends JFrame {

    public static final int ANCHO = 430;
    public static final int ALTO = 932;
    public static final String PANTALLA_LOGIN = "login";

    private final GestorArchivos gestorArchivos;
    private final GestorUsuarios gestorUsuarios;
    private final GestorNavegacion navegacion;
    private String idioma = Preferencias.ESPANOL;

    public VentanaPrincipal() {
        super("FreeFlow");
        gestorArchivos = new GestorArchivos();
        gestorUsuarios = new GestorUsuarios(gestorArchivos);
        navegacion = new GestorNavegacion();

        navegacion.getContenedor().setPreferredSize(new Dimension(ANCHO, ALTO));
        setContentPane(navegacion.getContenedor());
        setResizable(false);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salir();
            }
        });

        registrarPantallas();
        pack();
        setLocationRelativeTo(null);
    }

    private void registrarPantallas() {
        navegacion.registrar(new PantallaCarga(this));
    }

    public void iniciar() {
        setVisible(true);
        navegacion.irSinRegreso(PantallaCarga.NOMBRE);
    }

    public void terminarCarga() {
        if (navegacion.estaRegistrada(PANTALLA_LOGIN)) {
            navegacion.irSinRegreso(PANTALLA_LOGIN);
        }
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
        gestorUsuarios.cerrarSesion();
        navegacion.liberarTodo();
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
            if (gestorUsuarios.haySesion()) {
                gestorUsuarios.getUsuarioActual().getPreferencias().setIdioma(idioma);
            }
            repaint();
        }
    }

    public GestorArchivos getGestorArchivos() {
        return gestorArchivos;
    }

    public GestorUsuarios getGestorUsuarios() {
        return gestorUsuarios;
    }

    public GestorNavegacion getNavegacion() {
        return navegacion;
    }
}