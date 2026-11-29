/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package audio;

/**
 *
 * @author USER
 */

public enum Efecto {

    CLIC("clic"),
    ACIERTO("acierto"),
    FALLO("fallo"),
    VICTORIA("victoria");

    private static final String CARPETA = "/recursos/audio/efectos/";

    private final String archivo;

    Efecto(String archivo) {
        this.archivo = archivo;
    }

    public String getRuta() {
        return CARPETA + archivo + ".wav";
    }
}