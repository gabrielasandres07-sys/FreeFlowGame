/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package archivos;

/**
 *
 * @author USER
 */

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import juego.Partida;
import usuarios.GestorUsuarios;
import usuarios.Usuario;

public class GestorRanking {

    public static final int TOP = 10;

    public static class Entrada implements Comparable<Entrada> {

        private final String nombreUsuario;
        private String nombreCompleto;
        private String avatar = Usuario.AVATAR_POR_DEFECTO;
        private int puntaje;
        private int estrellas;
        private int nivelesCompletados;
        private boolean perfilLeido;

        private Entrada(String nombreUsuario) {
            this.nombreUsuario = nombreUsuario;
            this.nombreCompleto = nombreUsuario;
        }

        private void agregarPartida(Partida partida) {
            int puntos = partida.getPuntajeTotal();
            if (puntos > puntaje || (puntos == puntaje && partida.getEstrellasTotales() > estrellas)) {
                puntaje = puntos;
                estrellas = partida.getEstrellasTotales();
                nivelesCompletados = partida.getNivelesCompletados();
            }
        }

        public String getNombreUsuario() {
            return nombreUsuario;
        }

        public String getNombreCompleto() {
            return nombreCompleto;
        }

        public String getAvatar() {
            return avatar;
        }

        public int getPuntaje() {
            return puntaje;
        }

        public int getEstrellas() {
            return estrellas;
        }

        public int getNivelesCompletados() {
            return nivelesCompletados;
        }

        @Override
        public int compareTo(Entrada otra) {
            if (puntaje != otra.puntaje) {
                return Integer.compare(otra.puntaje, puntaje);
            }
            if (estrellas != otra.estrellas) {
                return Integer.compare(otra.estrellas, estrellas);
            }
            return nombreUsuario.compareTo(otra.nombreUsuario);
        }

        @Override
        public String toString() {
            return nombreUsuario + " " + puntaje + " pts, " + estrellas + " estrellas";
        }
    }

    private final GestorArchivos archivos;

    public GestorRanking(GestorArchivos archivos) {
        this.archivos = archivos;
    }

    public List<Entrada> getTop() {
        List<Entrada> todos = calcular();
        return Collections.unmodifiableList(new ArrayList<>(todos.subList(0, Math.min(TOP, todos.size()))));
    }

    public int getPosicion(String nombreUsuario) {
        if (nombreUsuario == null) {
            return 0;
        }
        List<Entrada> todos = calcular();
        for (int i = 0; i < todos.size(); i++) {
            if (todos.get(i).getNombreUsuario().equalsIgnoreCase(nombreUsuario)) {
                return i + 1;
            }
        }
        return 0;
    }

    public synchronized List<Entrada> calcular() {
        Map<String, Entrada> entradas = new LinkedHashMap<>();
        File carpetaUsuarios = archivos.getCarpetaUsuarios();
        File[] usuarios = carpetaUsuarios.listFiles(File::isDirectory);
        if (usuarios != null) {
            for (File carpeta : usuarios) {
                recorrer(carpeta, new Entrada(carpeta.getName()), entradas);
            }
        }
        List<Entrada> lista = new ArrayList<>();
        for (Entrada entrada : entradas.values()) {
            if (entrada.perfilLeido) {
                lista.add(entrada);
            }
        }
        Collections.sort(lista);
        return lista;
    }

    private void recorrer(File archivo, Entrada entrada, Map<String, Entrada> entradas) {
        if (archivo.isDirectory()) {
            entradas.putIfAbsent(entrada.nombreUsuario, entrada);
            File[] hijos = archivo.listFiles();
            if (hijos != null) {
                Arrays.sort(hijos);
                for (File hijo : hijos) {
                    recorrer(hijo, entrada, entradas);
                }
            }
            return;
        }
        String nombre = archivo.getName();
        try {
            if (nombre.equals(GestorUsuarios.ARCHIVO_PERFIL) || nombre.equals(GestorUsuarios.ARCHIVO_ANTIGUO)) {
                Usuario usuario = archivos.leer(archivo, Usuario.class);
                if (usuario != null) {
                    entrada.nombreCompleto = usuario.getNombreCompleto();
                    entrada.avatar = usuario.getAvatar();
                    entrada.perfilLeido = true;
                }
            } else if (nombre.startsWith("partida") && nombre.endsWith(".dat")) {
                Partida partida = archivos.leer(archivo, Partida.class);
                if (partida != null) {
                    entrada.agregarPartida(partida);
                }
            }
        } catch (IOException e) {
        }
    }
}