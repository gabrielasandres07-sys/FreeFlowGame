/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package audio;

/**
 *
 * @author USER
 */

import hilos.ColaSincronizada;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import usuarios.Preferencias;

public class GestorSonido {

    private static final int FUNDIDO_SALIDA = 500;
    private static final int FUNDIDO_ENTRADA = 700;

    private enum Fase {
        ESTABLE, SALIENDO, ENTRANDO
    }

    private final List<Pista> pistasMenu;
    private final List<Pista> pistasNivel;
    private final Map<Efecto, Clip> efectos = new EnumMap<>(Efecto.class);
    private final ColaSincronizada<Efecto> colaEfectos = new ColaSincronizada<>();
    private Preferencias preferencias = new Preferencias();
    private Clip musica;
    private Pista pistaActual;
    private Pista pistaSiguiente;
    private double fundido;
    private Fase fase = Fase.ESTABLE;

    public GestorSonido() {
        pistasMenu = Collections.unmodifiableList(Arrays.asList(
                new Pista("menu1", "Pista 1", "Track 1", Pista.Tipo.MENU),
                new Pista("menu2", "Pista 2", "Track 2", Pista.Tipo.MENU),
                new Pista("menu3", "Pista 3", "Track 3", Pista.Tipo.MENU),
                new Pista("menu4", "Pista 4", "Track 4", Pista.Tipo.MENU),
                new Pista("menu5", "Pista 5", "Track 5", Pista.Tipo.MENU),
                new Pista("menu6", "Pista 6", "Track 6", Pista.Tipo.MENU),
                new Pista("menu7", "Pista 7", "Track 7", Pista.Tipo.MENU)));
        pistasNivel = Collections.unmodifiableList(Arrays.asList(
                new Pista("nivel1", "Narnia I", "Narnia I", Pista.Tipo.NIVEL),
                new Pista("nivel2", "Narnia II", "Narnia II", Pista.Tipo.NIVEL),
                new Pista("nivel3", "Hogwarts I", "Hogwarts I", Pista.Tipo.NIVEL),
                new Pista("nivel4", "Hogwarts II", "Hogwarts II", Pista.Tipo.NIVEL),
                new Pista("nivel5", "Star Wars", "Star Wars", Pista.Tipo.NIVEL)));
        for (Efecto efecto : Efecto.values()) {
            Clip clip = cargar(efecto.getRuta());
            if (clip != null) {
                efectos.put(efecto, clip);
            }
        }
    }

    private Clip cargar(String ruta) {
        try (InputStream entrada = GestorSonido.class.getResourceAsStream(ruta)) {
            if (entrada == null) {
                return null;
            }
            AudioInputStream audio = AudioSystem.getAudioInputStream(new BufferedInputStream(entrada));
            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            return clip;
        } catch (IOException | UnsupportedAudioFileException | LineUnavailableException
                | IllegalArgumentException | SecurityException e) {
            return null;
        }
    }

    public List<Pista> getPistasMenu() {
        return pistasMenu;
    }

    public Pista getPistaNivel(int nivel) {
        if (nivel < 1 || nivel > pistasNivel.size()) {
            return null;
        }
        return pistasNivel.get(nivel - 1);
    }

    public synchronized Pista getPistaMenuElegida() {
        int indice = preferencias.getPistaMenu();
        return pistasMenu.get(indice >= 0 && indice < pistasMenu.size() ? indice : 0);
    }

    public synchronized void setPreferencias(Preferencias nuevas) {
        preferencias = nuevas == null ? new Preferencias() : nuevas;
        actualizarVolumen();
    }

    public void reproducirMenu() {
        cambiarMusica(getPistaMenuElegida());
    }

    public void reproducirNivel(int nivel) {
        cambiarMusica(getPistaNivel(nivel));
    }

    public synchronized void cambiarMusica(Pista pista) {
        Pista destino = fase == Fase.SALIENDO ? pistaSiguiente : pistaActual;
        if (pista == null ? destino == null : pista.equals(destino)) {
            return;
        }
        pistaSiguiente = pista;
        fase = Fase.SALIENDO;
    }

    public void reproducir(Efecto efecto) {
        Preferencias actuales = getPreferencias();
        if (efecto == null || actuales.estaSilenciado() || actuales.getVolumenEfectos() == 0) {
            return;
        }
        colaEfectos.encolar(efecto);
    }

    public ColaSincronizada<Efecto> getColaEfectos() {
        return colaEfectos;
    }

    public synchronized void sonarAhora(Efecto efecto) {
        Clip clip = efectos.get(efecto);
        if (clip == null) {
            return;
        }
        clip.stop();
        clip.setFramePosition(0);
        ponerVolumen(clip, preferencias.getVolumenEfectos() / 100.0);
        clip.start();
    }

    public synchronized void avanzar(long milisegundos) {
        if (fase == Fase.SALIENDO) {
            fundido -= (double) milisegundos / FUNDIDO_SALIDA;
            if (musica == null || fundido <= 0) {
                cerrarMusica();
                pistaActual = pistaSiguiente;
                pistaSiguiente = null;
                fundido = 0;
                if (pistaActual != null) {
                    musica = cargar(pistaActual.getRuta());
                    if (musica != null) {
                        ponerVolumen(musica, 0);
                        musica.loop(Clip.LOOP_CONTINUOUSLY);
                    }
                }
                fase = Fase.ENTRANDO;
            }
        } else if (fase == Fase.ENTRANDO) {
            fundido += (double) milisegundos / FUNDIDO_ENTRADA;
            if (fundido >= 1) {
                fundido = 1;
                fase = Fase.ESTABLE;
            }
        }
        actualizarVolumen();
    }

    public synchronized void actualizarVolumen() {
        if (musica != null) {
            ponerVolumen(musica, getVolumenMusica() * fundido);
        }
    }

    private double getVolumenMusica() {
        if (preferencias.estaSilenciado() || !preferencias.isMusicaActiva()) {
            return 0;
        }
        return preferencias.getVolumenMusica() / 100.0;
    }

    private void ponerVolumen(Clip clip, double volumen) {
        if (!clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            return;
        }
        FloatControl control = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        float decibeles = volumen <= 0.001 ? control.getMinimum() : (float) (20 * Math.log10(volumen));
        control.setValue(Math.max(control.getMinimum(), Math.min(control.getMaximum(), decibeles)));
    }

    private void cerrarMusica() {
        if (musica != null) {
            musica.stop();
            musica.close();
            musica = null;
        }
    }

    public synchronized void detener() {
        colaEfectos.cerrar();
        cerrarMusica();
        for (Clip clip : efectos.values()) {
            clip.stop();
            clip.close();
        }
        efectos.clear();
        pistaActual = null;
        pistaSiguiente = null;
        fase = Fase.ESTABLE;
    }

    public synchronized Preferencias getPreferencias() {
        return preferencias;
    }

    public synchronized Pista getPistaActual() {
        return pistaActual;
    }

    public synchronized boolean estaSonando() {
        return musica != null && musica.isRunning();
    }

    public synchronized boolean estaEnTransicion() {
        return fase != Fase.ESTABLE;
    }

    public synchronized boolean tieneEfecto(Efecto efecto) {
        return efectos.containsKey(efecto);
    }
}