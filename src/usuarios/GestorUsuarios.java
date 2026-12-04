/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package usuarios;

/**
 *
 * @author USER
 */

import archivos.GestorArchivos;
import java.io.File;
import java.io.IOException;

public class GestorUsuarios {

    public static final String ARCHIVO_PERFIL = "perfil.dat";
    public static final String ARCHIVO_PREFERENCIAS = "preferencias.dat";
    public static final String ARCHIVO_ESTADISTICAS = "estadisticas.dat";
    public static final String ARCHIVO_ANTIGUO = "usuario.dat";
    public static final int LONGITUD_MAXIMA_USUARIO = 20;

    public enum Resultado {
        OK,
        USUARIO_VACIO,
        USUARIO_CON_ESPACIOS,
        USUARIO_INVALIDO,
        USUARIO_EXISTE,
        NOMBRE_VACIO,
        CONTRASENA_VACIA,
        CONTRASENA_DEBIL,
        CONTRASENAS_NO_COINCIDEN,
        USUARIO_NO_EXISTE,
        CONTRASENA_INCORRECTA,
        SIN_SESION,
        ARCHIVO_DANADO,
        ERROR_GUARDADO
    }

    private final GestorArchivos archivos;
    private Usuario usuarioActual;

    public GestorUsuarios(GestorArchivos archivos) {
        this.archivos = archivos;
    }

    public Resultado validarNombreUsuario(String nombreUsuario) {
        if (nombreUsuario == null || nombreUsuario.isEmpty()) {
            return Resultado.USUARIO_VACIO;
        }
        for (char c : nombreUsuario.toCharArray()) {
            if (Character.isWhitespace(c)) {
                return Resultado.USUARIO_CON_ESPACIOS;
            }
        }
        if (nombreUsuario.length() > LONGITUD_MAXIMA_USUARIO || !nombreUsuario.matches("[A-Za-z0-9_]+")) {
            return Resultado.USUARIO_INVALIDO;
        }
        return Resultado.OK;
    }

    public synchronized boolean existeUsuario(String nombreUsuario) {
        return validarNombreUsuario(nombreUsuario) == Resultado.OK
                && archivos.getCarpetaUsuario(nombreUsuario).isDirectory();
    }

    public synchronized Resultado registrar(String nombreUsuario, String nombreCompleto,
            String contrasena, String confirmacion) {
        Resultado validacion = validarNombreUsuario(nombreUsuario);
        if (validacion != Resultado.OK) {
            return validacion;
        }
        if (existeUsuario(nombreUsuario)) {
            return Resultado.USUARIO_EXISTE;
        }
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            return Resultado.NOMBRE_VACIO;
        }
        if (contrasena == null || contrasena.isEmpty()) {
            return Resultado.CONTRASENA_VACIA;
        }
        if (!ValidadorContrasena.esValida(contrasena)) {
            return Resultado.CONTRASENA_DEBIL;
        }
        if (!contrasena.equals(confirmacion)) {
            return Resultado.CONTRASENAS_NO_COINCIDEN;
        }
        Usuario nuevo = new Usuario(nombreUsuario, nombreCompleto.trim(), contrasena);
        if (!archivos.crearCarpetasUsuario(nombreUsuario)) {
            return Resultado.ERROR_GUARDADO;
        }
        try {
            guardarTodo(nuevo);
        } catch (IOException e) {
            archivos.borrarRecursivo(archivos.getCarpetaUsuario(nombreUsuario));
            return Resultado.ERROR_GUARDADO;
        }
        return Resultado.OK;
    }

    public synchronized Resultado iniciarSesion(String nombreUsuario, String contrasena) {
        if (nombreUsuario == null || nombreUsuario.trim().isEmpty()) {
            return Resultado.USUARIO_VACIO;
        }
        String nombre = nombreUsuario.trim();
        if (!existeUsuario(nombre)) {
            return Resultado.USUARIO_NO_EXISTE;
        }
        if (contrasena == null || contrasena.isEmpty()) {
            return Resultado.CONTRASENA_VACIA;
        }
        Usuario usuario;
        try {
            usuario = leerPerfil(nombre);
        } catch (IOException e) {
            return Resultado.ARCHIVO_DANADO;
        }
        if (usuario == null) {
            return Resultado.ARCHIVO_DANADO;
        }
        if (!usuario.verificarContrasena(contrasena)) {
            return Resultado.CONTRASENA_INCORRECTA;
        }
        cargarDatos(usuario);
        usuario.registrarAcceso();
        usuarioActual = usuario;
        guardarUsuarioActual();
        return Resultado.OK;
    }

    public synchronized Resultado cambiarContrasena(String actual, String nueva, String confirmacion) {
        if (usuarioActual == null) {
            return Resultado.SIN_SESION;
        }
        if (!usuarioActual.verificarContrasena(actual)) {
            return Resultado.CONTRASENA_INCORRECTA;
        }
        if (nueva == null || nueva.isEmpty()) {
            return Resultado.CONTRASENA_VACIA;
        }
        if (!ValidadorContrasena.esValida(nueva)) {
            return Resultado.CONTRASENA_DEBIL;
        }
        if (!nueva.equals(confirmacion)) {
            return Resultado.CONTRASENAS_NO_COINCIDEN;
        }
        usuarioActual.cambiarContrasena(nueva);
        return guardarUsuarioActual() ? Resultado.OK : Resultado.ERROR_GUARDADO;
    }

    public synchronized Resultado cambiarNombreCompleto(String nombreCompleto) {
        if (usuarioActual == null) {
            return Resultado.SIN_SESION;
        }
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            return Resultado.NOMBRE_VACIO;
        }
        usuarioActual.setNombreCompleto(nombreCompleto.trim());
        return guardarUsuarioActual() ? Resultado.OK : Resultado.ERROR_GUARDADO;
    }

    public synchronized Resultado cambiarAvatar(String avatar) {
        if (usuarioActual == null) {
            return Resultado.SIN_SESION;
        }
        usuarioActual.setAvatar(avatar);
        return guardarUsuarioActual() ? Resultado.OK : Resultado.ERROR_GUARDADO;
    }

    public synchronized Resultado eliminarCuenta(String contrasena) {
        if (usuarioActual == null) {
            return Resultado.SIN_SESION;
        }
        if (contrasena == null || contrasena.isEmpty()) {
            return Resultado.CONTRASENA_VACIA;
        }
        if (!usuarioActual.verificarContrasena(contrasena)) {
            return Resultado.CONTRASENA_INCORRECTA;
        }
        if (!archivos.borrarRecursivo(archivos.getCarpetaUsuario(usuarioActual.getNombreUsuario()))) {
            return Resultado.ERROR_GUARDADO;
        }
        usuarioActual = null;
        return Resultado.OK;
    }

    public synchronized Estadisticas leerEstadisticasDe(String nombreUsuario) {
        if (usuarioActual != null && usuarioActual.getNombreUsuario().equalsIgnoreCase(nombreUsuario)) {
            return usuarioActual.getEstadisticas();
        }
        if (validarNombreUsuario(nombreUsuario) != Resultado.OK) {
            return null;
        }
        try {
            return archivos.leer(archivoDe(nombreUsuario, ARCHIVO_ESTADISTICAS), Estadisticas.class);
        } catch (IOException e) {
            return null;
        }
    }

    public synchronized boolean guardarUsuarioActual() {
        if (usuarioActual == null) {
            return false;
        }
        try {
            guardarTodo(usuarioActual);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public synchronized void cerrarSesion() {
        guardarUsuarioActual();
        usuarioActual = null;
    }

    public synchronized boolean haySesion() {
        return usuarioActual != null;
    }

    public synchronized Usuario getUsuarioActual() {
        return usuarioActual;
    }

    private File archivoDe(String nombreUsuario, String archivo) {
        return new File(archivos.getCarpetaUsuario(nombreUsuario), archivo);
    }

    private void guardarTodo(Usuario usuario) throws IOException {
        String nombre = usuario.getNombreUsuario();
        archivos.guardar(archivoDe(nombre, ARCHIVO_PERFIL), usuario);
        archivos.guardar(archivoDe(nombre, ARCHIVO_PREFERENCIAS), usuario.getPreferencias());
        archivos.guardar(archivoDe(nombre, ARCHIVO_ESTADISTICAS), usuario.getEstadisticas());
    }

    private Usuario leerPerfil(String nombre) throws IOException {
        Usuario usuario = archivos.leer(archivoDe(nombre, ARCHIVO_PERFIL), Usuario.class);
        if (usuario != null) {
            return usuario;
        }
        File antiguo = archivoDe(nombre, ARCHIVO_ANTIGUO);
        usuario = archivos.leer(antiguo, Usuario.class);
        if (usuario != null) {
            guardarTodo(usuario);
            archivos.borrar(antiguo);
        }
        return usuario;
    }

    private void cargarDatos(Usuario usuario) {
        String nombre = usuario.getNombreUsuario();
        try {
            usuario.setPreferencias(archivos.leer(archivoDe(nombre, ARCHIVO_PREFERENCIAS), Preferencias.class));
        } catch (IOException e) {
            usuario.setPreferencias(null);
        }
        try {
            usuario.setEstadisticas(archivos.leer(archivoDe(nombre, ARCHIVO_ESTADISTICAS), Estadisticas.class));
        } catch (IOException e) {
            usuario.setEstadisticas(null);
        }
    }
}