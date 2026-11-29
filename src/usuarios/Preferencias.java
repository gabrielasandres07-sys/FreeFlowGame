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

public class Preferencias implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String ESPANOL = "es";
    public static final String INGLES = "en";

    private String idioma = ESPANOL;
    private int volumenMusica = 70;
    private int volumenEfectos = 80;
    private boolean silenciado = false;
    private boolean musicaApagada = false;
    private int pistaMenu = 0;

    public synchronized String getIdioma() {
        return idioma;
    }

    public synchronized void setIdioma(String idioma) {
        if (ESPANOL.equals(idioma) || INGLES.equals(idioma)) {
            this.idioma = idioma;
        }
    }

    public synchronized int getVolumenMusica() {
        return volumenMusica;
    }

    public synchronized void setVolumenMusica(int volumen) {
        volumenMusica = limitar(volumen);
    }

    public synchronized int getVolumenEfectos() {
        return volumenEfectos;
    }

    public synchronized void setVolumenEfectos(int volumen) {
        volumenEfectos = limitar(volumen);
    }

    public synchronized boolean estaSilenciado() {
        return silenciado;
    }

    public synchronized void setSilenciado(boolean silenciado) {
        this.silenciado = silenciado;
    }

    public synchronized boolean isMusicaActiva() {
        return !musicaApagada;
    }

    public synchronized void setMusicaActiva(boolean activa) {
        musicaApagada = !activa;
    }

    public synchronized int getPistaMenu() {
        return pistaMenu;
    }

    public synchronized void setPistaMenu(int pista) {
        if (pista >= 0) {
            pistaMenu = pista;
        }
    }

    private int limitar(int valor) {
        return Math.max(0, Math.min(100, valor));
    }

    @Override
    public synchronized String toString() {
        return "Preferencias[idioma=" + idioma + ", musica=" + volumenMusica + ", efectos=" + volumenEfectos
                + ", silenciado=" + silenciado + ", musica=" + !musicaApagada + ", pista=" + pistaMenu + "]";
    }
}