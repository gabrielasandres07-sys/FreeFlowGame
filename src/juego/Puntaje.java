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

public class Puntaje implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final int BASE = 1000;
    public static final int PENALIZACION_FALLO = 50;
    public static final int PENALIZACION_MOVIMIENTO_EXTRA = 20;
    public static final int BONO_TIEMPO_CON_LIMITE = 500;
    public static final int BONO_TIEMPO_SIN_LIMITE = 300;
    public static final int MINIMO = 100;

    private final int puntos;
    private final int estrellas;
    private final int segundosUsados;
    private final int fallos;
    private final int movimientos;

    public Puntaje(int segundosUsados, int tiempoLimite, int fallos, int movimientos, int cantidadColores) {
        this.segundosUsados = segundosUsados;
        this.fallos = fallos;
        this.movimientos = movimientos;

        int total = BASE;
        total -= fallos * PENALIZACION_FALLO;

        int movimientosExtra = Math.max(0, movimientos - cantidadColores);
        total -= movimientosExtra * PENALIZACION_MOVIMIENTO_EXTRA;

        if (tiempoLimite > 0) {
            int restantes = Math.max(0, tiempoLimite - segundosUsados);
            total += restantes * BONO_TIEMPO_CON_LIMITE / tiempoLimite;
        } else {
            total += Math.max(0, BONO_TIEMPO_SIN_LIMITE - segundosUsados);
        }

        this.puntos = Math.max(MINIMO, total);
        this.estrellas = calcularEstrellas(puntos, maximoPosible(tiempoLimite));
    }

    public static int maximoPosible(int tiempoLimite) {
        return BASE + (tiempoLimite > 0 ? BONO_TIEMPO_CON_LIMITE : BONO_TIEMPO_SIN_LIMITE);
    }

    private static int calcularEstrellas(int puntos, int maximo) {
        if (puntos >= maximo * 80 / 100) {
            return 3;
        }
        if (puntos >= maximo * 50 / 100) {
            return 2;
        }
        return 1;
    }

    public int getPuntos() {
        return puntos;
    }

    public int getEstrellas() {
        return estrellas;
    }

    public int getSegundosUsados() {
        return segundosUsados;
    }

    public int getFallos() {
        return fallos;
    }

    public int getMovimientos() {
        return movimientos;
    }

    @Override
    public String toString() {
        return "Puntaje{puntos=" + puntos + ", estrellas=" + estrellas + "}";
    }
}
