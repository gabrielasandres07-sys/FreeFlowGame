/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package audio;

/**
 *
 * @author USER
 */

public class Pista {

    public enum Tipo {
        MENU, NIVEL
    }

    private static final String CARPETA = "/recursos/audio/musica/";

    private final String id;
    private final String espanol;
    private final String ingles;
    private final Tipo tipo;

    public Pista(String id, String espanol, String ingles, Tipo tipo) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("La pista necesita un archivo");
        }
        this.id = id;
        this.espanol = espanol;
        this.ingles = ingles;
        this.tipo = tipo;
    }

    public String getRuta() {
        return CARPETA + id + ".wav";
    }

    public String getNombre(boolean enIngles) {
        return enIngles ? ingles : espanol;
    }

    public String getId() {
        return id;
    }

    public Tipo getTipo() {
        return tipo;
    }

    @Override
    public boolean equals(Object otro) {
        return otro instanceof Pista && ((Pista) otro).id.equals(id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Pista[" + id + ", " + tipo + "]";
    }
}