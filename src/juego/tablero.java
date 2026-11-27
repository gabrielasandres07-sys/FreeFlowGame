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
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class tablero implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int tamano;
    private final Celda[][] celdas;

    private final Map<Integer, Camino> caminos = new LinkedHashMap<>();
    private final Map<Integer, List<Celda>> puntos = new LinkedHashMap<>();
    private final List<ElementoJuego> elementos = new ArrayList<>();

    private Camino caminoActivo;
    private boolean trazoCambio;
    private int movimientos;
    private int fallos;

    public tablero(int tamano) {
        this.tamano = tamano;
        this.celdas = new Celda[tamano][tamano];
        for (int f = 0; f < tamano; f++) {
            for (int c = 0; c < tamano; c++) {
                celdas[f][c] = new Celda(f, c);
            }
        }
    }

    public void ponerPunto(int fila, int columna, int color) {
        Celda celda = celdas[fila][columna];
        celda.ponerPunto(color);
        caminos.putIfAbsent(color, new Camino(color));
        puntos.computeIfAbsent(color, k -> new ArrayList<>()).add(celda);
    }

    public void ponerRoca(int fila, int columna) {
        celdas[fila][columna].bloquear();
    }

    public void agregar(ElementoJuego elemento) {
        if (!dentro(elemento.getFila(), elemento.getColumna())) {
            throw new IllegalArgumentException("Elemento fuera del tablero: " + elemento);
        }
        elementos.add(elemento);
        if (elemento instanceof Punto) {
            ponerPunto(elemento.getFila(), elemento.getColumna(), ((Punto) elemento).getColor());
        } else if (elemento instanceof Obstaculo) {
            ponerRoca(elemento.getFila(), elemento.getColumna());
        }
    }

    private boolean permitePaso(Celda desde, Celda hacia, int color) {
        for (ElementoJuego elemento : elementos) {
            if (!elemento.permitePaso(desde.getFila(), desde.getColumna(), hacia.getFila(), hacia.getColumna(), color)) {
                return false;
            }
        }
        return true;
    }

    public boolean empezarTrazo(int fila, int columna) {
        if (!dentro(fila, columna)) {
            return false;
        }
        Celda celda = celdas[fila][columna];
        trazoCambio = false;

        if (celda.esPunto()) {
            caminoActivo = caminos.get(celda.getColorPunto());
            if (!caminoActivo.estaVacio()) {
                trazoCambio = true;
            }
            caminoActivo.iniciar(celda);
            return true;
        }

        int color = celda.getColorCamino();
        if (color != Celda.SIN_COLOR) {
            caminoActivo = caminos.get(color);
            trazoCambio = caminoActivo.retrocederHasta(celda);
            return true;
        }

        caminoActivo = null;
        return false;
    }

    public boolean moverTrazo(int fila, int columna) {
        if (caminoActivo == null || !dentro(fila, columna)) {
            return false;
        }
        Celda celda = celdas[fila][columna];

        if (caminoActivo.contiene(celda)) {
            boolean cambio = caminoActivo.extenderA(celda);
            trazoCambio |= cambio;
            return cambio;
        }

        if (caminoActivo.estaCompleto() || !caminoActivo.getUltima().esVecinaDe(celda)) {
            return false;
        }

        boolean puntoAjeno = celda.esPunto() && celda.getColorPunto() != caminoActivo.getColor();
        if (celda.esBloqueada() || puntoAjeno || !permitePaso(caminoActivo.getUltima(), celda, caminoActivo.getColor())) {
            fallos++;
            return false;
        }

        int otroColor = celda.getColorCamino();
        if (otroColor != Celda.SIN_COLOR && otroColor != caminoActivo.getColor()) {
            caminos.get(otroColor).cortarEn(celda);
        }

        boolean cambio = caminoActivo.extenderA(celda);
        trazoCambio |= cambio;
        return cambio;
    }

    public boolean terminarTrazo() {
        boolean huboCambio = caminoActivo != null && trazoCambio;
        if (huboCambio) {
            movimientos++;
        }
        caminoActivo = null;
        trazoCambio = false;
        return huboCambio;
    }

    public int getPorcentajeCompletado() {
        int ocupadas = 0;
        int llenables = 0;
        for (Celda[] fila : celdas) {
            for (Celda c : fila) {
                if (!c.esBloqueada() && !c.esPunto()) {
                    llenables++;
                    if (c.getColorCamino() != Celda.SIN_COLOR) {
                        ocupadas++;
                    }
                }
            }
        }
        return llenables == 0 ? 100 : ocupadas * 100 / llenables;
    }

    public boolean estaGanado() {
        for (Map.Entry<Integer, List<Celda>> par : puntos.entrySet()) {
            List<Celda> extremos = par.getValue();
            if (extremos.size() != 2) {
                return false;
            }
            boolean[][] visitadas = new boolean[tamano][tamano];
            if (!estaConectado(extremos.get(0), extremos.get(1), par.getKey(), visitadas)) {
                return false;
            }
        }
        for (Camino camino : caminos.values()) {
            if (!camino.estaCompleto()) {
                return false;
            }
        }
        return getPorcentajeCompletado() == 100;
    }

    private boolean estaConectado(Celda actual, Celda destino, int color, boolean[][] visitadas) {
        int f = actual.getFila();
        int c = actual.getColumna();
        if (visitadas[f][c] || actual.getColorCamino() != color) {
            return false;
        }
        if (actual == destino) {
            return true;
        }
        visitadas[f][c] = true;
        int[][] direcciones = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for (int[] d : direcciones) {
            int nf = f + d[0];
            int nc = c + d[1];
            if (dentro(nf, nc) && permitePaso(actual, celdas[nf][nc], color)
                    && estaConectado(celdas[nf][nc], destino, color, visitadas)) {
                return true;
            }
        }
        return false;
    }

    public int[][][] exportarCaminos() {
        int mayor = -1;
        for (int color : caminos.keySet()) {
            mayor = Math.max(mayor, color);
        }
        int[][][] datos = new int[mayor + 1][][];
        for (Camino camino : caminos.values()) {
            List<Celda> lista = camino.getCeldas();
            int[][] celdasCamino = new int[lista.size()][];
            for (int i = 0; i < lista.size(); i++) {
                celdasCamino[i] = new int[]{lista.get(i).getFila(), lista.get(i).getColumna()};
            }
            datos[camino.getColor()] = celdasCamino;
        }
        return datos;
    }

    public void restaurar(int[][][] datos, int fallos) {
        reiniciar();
        this.fallos = Math.max(0, fallos);
        if (datos == null) {
            return;
        }
        for (int color = 0; color < datos.length; color++) {
            Camino camino = caminos.get(color);
            if (camino == null || datos[color] == null || datos[color].length == 0) {
                continue;
            }
            int[] inicio = datos[color][0];
            if (!dentro(inicio[0], inicio[1]) || !celdas[inicio[0]][inicio[1]].esPunto()
                    || celdas[inicio[0]][inicio[1]].getColorPunto() != color) {
                continue;
            }
            camino.iniciar(celdas[inicio[0]][inicio[1]]);
            for (int i = 1; i < datos[color].length; i++) {
                int[] paso = datos[color][i];
                if (!dentro(paso[0], paso[1]) || !moverRestaurado(camino, celdas[paso[0]][paso[1]])) {
                    break;
                }
            }
        }
    }

    private boolean moverRestaurado(Camino camino, Celda celda) {
        if (celda.getColorCamino() != Celda.SIN_COLOR && celda.getColorCamino() != camino.getColor()) {
            return false;
        }
        if (!permitePaso(camino.getUltima(), celda, camino.getColor())) {
            return false;
        }
        return camino.extenderA(celda);
    }

    public void reiniciar() {
        for (Camino camino : caminos.values()) {
            camino.borrar();
        }
        caminoActivo = null;
        trazoCambio = false;
        movimientos = 0;
        fallos = 0;
    }

    public boolean dentro(int fila, int columna) {
        return fila >= 0 && fila < tamano && columna >= 0 && columna < tamano;
    }

    public Celda getCelda(int fila, int columna) {
        return celdas[fila][columna];
    }

    public int getTamano() {
        return tamano;
    }

    public List<ElementoJuego> getElementos() {
        return Collections.unmodifiableList(elementos);
    }

    public Collection<Camino> getCaminos() {
        return caminos.values();
    }

    public Camino getCaminoActivo() {
        return caminoActivo;
    }

    public int getMovimientos() {
        return movimientos;
    }

    public int getFallos() {
        return fallos;
    }

    public int getCantidadColores() {
        return caminos.size();
    }
}