/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package usuarios;

/**
 *
 * @author USER
 */

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String AVATAR_POR_DEFECTO = "inicial";

    private final String nombreUsuario;
    private String nombreCompleto;
    private String sal;
    private String hashContrasena;
    private String avatar = AVATAR_POR_DEFECTO;
    private final long fechaRegistro;
    private long ultimoAcceso;
    private transient Preferencias preferencias = new Preferencias();
    private transient Estadisticas estadisticas = new Estadisticas();

    public Usuario(String nombreUsuario, String nombreCompleto, String contrasena) {
        this.nombreUsuario = nombreUsuario;
        this.nombreCompleto = nombreCompleto;
        this.fechaRegistro = System.currentTimeMillis();
        this.ultimoAcceso = fechaRegistro;
        this.sal = generarSal();
        this.hashContrasena = hashear(contrasena, sal);
    }

    public synchronized boolean verificarContrasena(String contrasena) {
        if (contrasena == null) {
            return false;
        }
        byte[] calculado = hashear(contrasena, sal).getBytes(StandardCharsets.UTF_8);
        byte[] guardado = hashContrasena.getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(calculado, guardado);
    }

    public synchronized void cambiarContrasena(String nueva) {
        sal = generarSal();
        hashContrasena = hashear(nueva, sal);
    }

    private static String generarSal() {
        byte[] bytes = new byte[16];
        new SecureRandom().nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }

    private static String hashear(String contrasena, String sal) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(Base64.getDecoder().decode(sal));
            byte[] hash = digest.digest(contrasena.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }

    public synchronized void registrarAcceso() {
        ultimoAcceso = System.currentTimeMillis();
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public synchronized String getNombreCompleto() {
        return nombreCompleto;
    }

    public synchronized void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public synchronized String getAvatar() {
        return avatar;
    }

    public synchronized void setAvatar(String avatar) {
        if (avatar != null && !avatar.trim().isEmpty()) {
            this.avatar = avatar;
        }
    }

    public long getFechaRegistro() {
        return fechaRegistro;
    }

    public synchronized long getUltimoAcceso() {
        return ultimoAcceso;
    }

    public synchronized Preferencias getPreferencias() {
        if (preferencias == null) {
            preferencias = new Preferencias();
        }
        return preferencias;
    }

    public synchronized Estadisticas getEstadisticas() {
        if (estadisticas == null) {
            estadisticas = new Estadisticas();
        }
        return estadisticas;
    }

    synchronized void setPreferencias(Preferencias preferencias) {
        this.preferencias = preferencias == null ? new Preferencias() : preferencias;
    }

    synchronized void setEstadisticas(Estadisticas estadisticas) {
        this.estadisticas = estadisticas == null ? new Estadisticas() : estadisticas;
    }

    @Override
    public synchronized String toString() {
        return "Usuario[" + nombreUsuario + ", " + nombreCompleto + ", avatar=" + avatar + "]";
    }
}