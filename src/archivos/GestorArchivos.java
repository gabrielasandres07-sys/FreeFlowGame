/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package archivos;

/**
 *
 * @author USER
 */

import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

public class GestorArchivos {

    public static final String CARPETA_USUARIOS = "usuarios";
    public static final String CARPETA_PARTIDAS = "partidas";
    public static final String EXTENSION_DANADO = ".danado";
    public static final String EXTENSION_RESPALDO = ".bak";
    public static final String ARCHIVO_AVATAR = "avatar.png";

    private final File raiz;

    public GestorArchivos() {
        this(new File("datos"));
    }

    public GestorArchivos(File raiz) {
        this.raiz = raiz;
    }

    public File getRaiz() {
        return raiz;
    }

    public File getCarpetaUsuarios() {
        return new File(raiz, CARPETA_USUARIOS);
    }

    public File getCarpetaUsuario(String nombreUsuario) {
        return new File(getCarpetaUsuarios(), nombreUsuario.toLowerCase());
    }

    public File getCarpetaPartidas(String nombreUsuario) {
        return new File(getCarpetaUsuario(nombreUsuario), CARPETA_PARTIDAS);
    }

    public File getArchivoAvatar(String nombreUsuario) {
        return new File(getCarpetaUsuario(nombreUsuario), ARCHIVO_AVATAR);
    }

    public synchronized boolean crearCarpetasUsuario(String nombreUsuario) {
        File partidas = getCarpetaPartidas(nombreUsuario);
        return partidas.isDirectory() || partidas.mkdirs();
    }

    public synchronized void guardar(File archivo, Serializable objeto) throws IOException {
        File carpeta = archivo.getAbsoluteFile().getParentFile();
        if (!carpeta.isDirectory() && !carpeta.mkdirs()) {
            throw new IOException("No se pudo crear la carpeta " + carpeta);
        }
        File temporal = new File(carpeta, archivo.getName() + ".tmp");
        try (ObjectOutputStream salida = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(temporal)))) {
            salida.writeObject(objeto);
        }
        if (archivo.isFile()) {
            Files.copy(archivo.toPath(), getRespaldo(archivo).toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
        Files.move(temporal.toPath(), archivo.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    public File getRespaldo(File archivo) {
        return new File(archivo.getPath() + EXTENSION_RESPALDO);
    }

    public synchronized <T> T leer(File archivo, Class<T> tipo) throws IOException {
        File respaldo = getRespaldo(archivo);
        if (!archivo.isFile()) {
            return respaldo.isFile() ? recuperar(archivo, respaldo, tipo) : null;
        }
        try {
            return leerDirecto(archivo, tipo);
        } catch (IOException e) {
            apartarDanado(archivo);
            if (respaldo.isFile()) {
                return recuperar(archivo, respaldo, tipo);
            }
            throw e;
        }
    }

    private <T> T recuperar(File archivo, File respaldo, Class<T> tipo) throws IOException {
        T recuperado = leerDirecto(respaldo, tipo);
        Files.copy(respaldo.toPath(), archivo.toPath(), StandardCopyOption.REPLACE_EXISTING);
        return recuperado;
    }

    private <T> T leerDirecto(File archivo, Class<T> tipo) throws IOException {
        Object leido;
        try (FileInputStream archivoEntrada = new FileInputStream(archivo);
                ObjectInputStream entrada = new ObjectInputStream(new BufferedInputStream(archivoEntrada))) {
            leido = entrada.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new IOException("Archivo dañado: " + archivo.getName(), e);
        }
        if (!tipo.isInstance(leido)) {
            throw new IOException("Archivo con datos incorrectos: " + archivo.getName());
        }
        return tipo.cast(leido);
    }

    public synchronized void guardarImagen(File archivo, BufferedImage imagen) throws IOException {
        File carpeta = archivo.getAbsoluteFile().getParentFile();
        if (!carpeta.isDirectory() && !carpeta.mkdirs()) {
            throw new IOException("No se pudo crear la carpeta " + carpeta);
        }
        File temporal = new File(carpeta, archivo.getName() + ".tmp");
        if (!ImageIO.write(imagen, "png", temporal)) {
            temporal.delete();
            throw new IOException("No se pudo escribir la imagen " + archivo.getName());
        }
        Files.move(temporal.toPath(), archivo.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    public synchronized BufferedImage leerImagen(File archivo) throws IOException {
        if (!archivo.isFile()) {
            return null;
        }
        BufferedImage imagen = ImageIO.read(archivo);
        if (imagen == null) {
            throw new IOException("El archivo no es una imagen: " + archivo.getName());
        }
        return imagen;
    }

    private void apartarDanado(File archivo) {
        File respaldo = new File(archivo.getPath() + EXTENSION_DANADO);
        try {
            Files.move(archivo.toPath(), respaldo.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            archivo.delete();
        }
    }

    public synchronized boolean existe(File archivo) {
        return archivo.isFile();
    }

    public synchronized boolean borrar(File archivo) {
        File respaldo = getRespaldo(archivo);
        if (respaldo.exists()) {
            respaldo.delete();
        }
        return !archivo.exists() || archivo.delete();
    }

    public synchronized boolean borrarRecursivo(File archivo) {
        if (archivo == null || !archivo.exists()) {
            return true;
        }
        File[] hijos = archivo.listFiles();
        if (hijos != null) {
            for (File hijo : hijos) {
                if (!borrarRecursivo(hijo)) {
                    return false;
                }
            }
        }
        return archivo.delete();
    }

    public synchronized List<String> listarUsuarios() {
        List<String> nombres = new ArrayList<>();
        File[] carpetas = getCarpetaUsuarios().listFiles(File::isDirectory);
        if (carpetas != null) {
            for (File carpeta : carpetas) {
                nombres.add(carpeta.getName());
            }
        }
        return nombres;
    }
}