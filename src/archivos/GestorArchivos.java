/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package archivos;

/**
 *
 * @author USER
 */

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

public class GestorArchivos {

    public static final String CARPETA_USUARIOS = "usuarios";
    public static final String CARPETA_PARTIDAS = "partidas";
    public static final String EXTENSION_DANADO = ".danado";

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
        Files.move(temporal.toPath(), archivo.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    public synchronized <T> T leer(File archivo, Class<T> tipo) throws IOException {
        if (!archivo.isFile()) {
            return null;
        }
        Object leido;
        try (FileInputStream archivoEntrada = new FileInputStream(archivo);
                ObjectInputStream entrada = new ObjectInputStream(new BufferedInputStream(archivoEntrada))) {
            leido = entrada.readObject();
        } catch (IOException | ClassNotFoundException e) {
            apartarDanado(archivo);
            throw new IOException("Archivo dañado: " + archivo.getName(), e);
        }
        if (!tipo.isInstance(leido)) {
            apartarDanado(archivo);
            throw new IOException("Archivo con datos incorrectos: " + archivo.getName());
        }
        return tipo.cast(leido);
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