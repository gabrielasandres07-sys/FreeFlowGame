/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package niveles;

/**
 *
 * @author USER
 */

public enum Universo {

    NARNIA("Narnia", "narnia", 1, 2),
    HOGWARTS("Hogwarts", "hogwarts", 3, 4),
    STAR_WARS("Star Wars", "starwars", 5, 5);

    private final String nombre;
    private final String fondo;
    private final int primerNivel;
    private final int ultimoNivel;

    Universo(String nombre, String fondo, int primerNivel, int ultimoNivel) {
        this.nombre = nombre;
        this.fondo = fondo;
        this.primerNivel = primerNivel;
        this.ultimoNivel = ultimoNivel;
    }

    public static Universo deNivel(int nivel) {
        for (Universo universo : values()) {
            if (universo.contiene(nivel)) {
                return universo;
            }
        }
        throw new IllegalArgumentException("No hay un mundo para el nivel " + nivel);
    }

    public boolean contiene(int nivel) {
        return nivel >= primerNivel && nivel <= ultimoNivel;
    }

    public boolean esPrimerNivel(int nivel) {
        return nivel == primerNivel;
    }

    public int getIndice() {
        return ordinal();
    }

    public String getNombre() {
        return nombre;
    }

    public String getFondo() {
        return fondo;
    }

    public int getPrimerNivel() {
        return primerNivel;
    }

    public int getUltimoNivel() {
        return ultimoNivel;
    }

    public int getCantidadNiveles() {
        return ultimoNivel - primerNivel + 1;
    }

    @Override
    public String toString() {
        return nombre;
    }
}