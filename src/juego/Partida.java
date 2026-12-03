/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package juego;

/**
 *
 * @author USER
 */
import java.io.Serializable;

public class Partida implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final int TOTAL_NIVELES = 5;
    public static final int SIN_NIVEL = 0;
    public static final int SIN_TIEMPO = -1;
    public static final int VIDAS_SIN_LIMITE = -1;

    private final int numero;
    private String nombre;
    private final long fechaCreacion;
    private long ultimaVez;

    private int nivelesDesbloqueados = 1;
    private final boolean[] completados = new boolean[TOTAL_NIVELES];
    private final int[] estrellas = new int[TOTAL_NIVELES];
    private final int[] mejorPuntaje = new int[TOTAL_NIVELES];
    private final int[] mejorTiempo = new int[TOTAL_NIVELES];
    private final int[] intentos = new int[TOTAL_NIVELES];

    private int nivelEnCurso = SIN_NIVEL;
    private int[][][] caminosEnCurso;
    private int segundosEnCurso;
    private int fallosEnCurso;
    private int vidasEnCurso = VIDAS_SIN_LIMITE;
    private long segundosJugados;

    public Partida(int numero, String nombre) {
        if (numero < 1) {
            throw new IllegalArgumentException("El número de partida empieza en 1");
        }
        this.numero = numero;
        this.nombre = nombreValido(nombre);
        this.fechaCreacion = System.currentTimeMillis();
        this.ultimaVez = fechaCreacion;
        for (int i = 0; i < TOTAL_NIVELES; i++) {
            mejorTiempo[i] = SIN_TIEMPO;
        }
    }

    private String nombreValido(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return "Partida " + numero;
        }
        return nombre.trim();
    }

    private int indice(int nivel) {
        if (nivel < 1 || nivel > TOTAL_NIVELES) {
            throw new IllegalArgumentException("Nivel fuera de rango: " + nivel);
        }
        return nivel - 1;
    }

    private void tocar() {
        ultimaVez = System.currentTimeMillis();
    }

    public synchronized void iniciarNivel(int nivel) {
        if (!estaDesbloqueado(nivel)) {
            throw new IllegalStateException("El nivel " + nivel + " está bloqueado");
        }
        intentos[indice(nivel)]++;
        if (nivelEnCurso != nivel) {
            segundosJugados += segundosEnCurso;
            limpiarProgreso();
            nivelEnCurso = nivel;
        }
        tocar();
    }

    public synchronized void registrarVictoria(int nivel, Puntaje puntaje) {
        int i = indice(nivel);
        completados[i] = true;
        estrellas[i] = Math.max(estrellas[i], puntaje.getEstrellas());
        mejorPuntaje[i] = Math.max(mejorPuntaje[i], puntaje.getPuntos());
        int segundos = puntaje.getSegundosUsados();
        if (mejorTiempo[i] == SIN_TIEMPO || segundos < mejorTiempo[i]) {
            mejorTiempo[i] = segundos;
        }
        if (nivel == nivelesDesbloqueados && nivel < TOTAL_NIVELES) {
            nivelesDesbloqueados++;
        }
        limpiarProgreso();
        tocar();
    }

    public synchronized void registrarDerrota(int nivel) {
        indice(nivel);
        limpiarProgreso();
        tocar();
    }

    public synchronized void sumarTiempo(int segundos) {
        segundosJugados += Math.max(0, segundos);
        tocar();
    }

    public synchronized void guardarProgreso(int nivel, int[][][] caminos, int segundos, int fallos, int vidas) {
        indice(nivel);
        nivelEnCurso = nivel;
        caminosEnCurso = copiar(caminos);
        segundosEnCurso = Math.max(0, segundos);
        fallosEnCurso = Math.max(0, fallos);
        vidasEnCurso = vidas < 0 ? VIDAS_SIN_LIMITE : vidas;
        tocar();
    }

    public synchronized void limpiarProgreso() {
        nivelEnCurso = SIN_NIVEL;
        caminosEnCurso = null;
        segundosEnCurso = 0;
        fallosEnCurso = 0;
        vidasEnCurso = VIDAS_SIN_LIMITE;
    }

    private static int[][][] copiar(int[][][] original) {
        if (original == null) {
            return null;
        }
        int[][][] copia = new int[original.length][][];
        for (int c = 0; c < original.length; c++) {
            if (original[c] == null) {
                continue;
            }
            copia[c] = new int[original[c].length][];
            for (int p = 0; p < original[c].length; p++) {
                copia[c][p] = original[c][p] == null ? null : original[c][p].clone();
            }
        }
        return copia;
    }

    public synchronized boolean tieneProgreso() {
        return nivelEnCurso != SIN_NIVEL;
    }

    public synchronized boolean estaDesbloqueado(int nivel) {
        return nivel >= 1 && nivel <= nivelesDesbloqueados;
    }

    public synchronized boolean estaCompletado(int nivel) {
        return completados[indice(nivel)];
    }

    public synchronized int getNivelesCompletados() {
        int total = 0;
        for (boolean completado : completados) {
            if (completado) {
                total++;
            }
        }
        return total;
    }

    public synchronized int getPorcentaje() {
        return getNivelesCompletados() * 100 / TOTAL_NIVELES;
    }

    public synchronized boolean estaTerminada() {
        return getNivelesCompletados() == TOTAL_NIVELES;
    }

    public synchronized int getSiguienteNivel() {
        for (int nivel = 1; nivel <= nivelesDesbloqueados; nivel++) {
            if (!completados[nivel - 1]) {
                return nivel;
            }
        }
        return nivelesDesbloqueados;
    }

    public synchronized int getEstrellasTotales() {
        int total = 0;
        for (int e : estrellas) {
            total += e;
        }
        return total;
    }

    public synchronized int getPuntajeTotal() {
        int total = 0;
        for (int p : mejorPuntaje) {
            total += p;
        }
        return total;
    }

    public synchronized int getEstrellas(int nivel) {
        return estrellas[indice(nivel)];
    }

    public synchronized int getMejorPuntaje(int nivel) {
        return mejorPuntaje[indice(nivel)];
    }

    public synchronized int getMejorTiempo(int nivel) {
        return mejorTiempo[indice(nivel)];
    }

    public synchronized int getIntentos(int nivel) {
        return intentos[indice(nivel)];
    }

    public synchronized int getNivelesDesbloqueados() {
        return nivelesDesbloqueados;
    }

    public synchronized int getNivelEnCurso() {
        return nivelEnCurso;
    }

    public synchronized int[][][] getCaminosEnCurso() {
        return copiar(caminosEnCurso);
    }

    public synchronized int getSegundosEnCurso() {
        return segundosEnCurso;
    }

    public synchronized int getFallosEnCurso() {
        return fallosEnCurso;
    }

    public synchronized int getVidasEnCurso() {
        return vidasEnCurso;
    }

    public synchronized long getSegundosJugados() {
        return segundosJugados;
    }

    public int getNumero() {
        return numero;
    }

    public synchronized String getNombre() {
        return nombre;
    }

    public synchronized void setNombre(String nombre) {
        this.nombre = nombreValido(nombre);
        tocar();
    }

    public long getFechaCreacion() {
        return fechaCreacion;
    }

    public synchronized long getUltimaVez() {
        return ultimaVez;
    }

    public String getNombreArchivo() {
        return "partida" + numero + ".dat";
    }

    @Override
    public synchronized String toString() {
        return "Partida[" + numero + ", " + nombre + ", completados=" + getNivelesCompletados() + "/" + TOTAL_NIVELES
                + ", estrellas=" + getEstrellasTotales() + ", puntaje=" + getPuntajeTotal() + "]";
    }
}