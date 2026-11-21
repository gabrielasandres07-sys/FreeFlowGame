/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package usuarios;

/**
 *
 * @author USER
 */


import java.util.EnumSet;
import java.util.Set;

public class ValidadorContrasena {

    public static final int LONGITUD_MINIMA = 8;

    public enum Regla {
        LONGITUD, MAYUSCULA, MINUSCULA, NUMERO, SIMBOLO
    }

    private ValidadorContrasena() {
    }

    public static Set<Regla> reglasCumplidas(String contrasena) {
        Set<Regla> cumplidas = EnumSet.noneOf(Regla.class);
        if (contrasena == null) {
            return cumplidas;
        }
        if (contrasena.length() >= LONGITUD_MINIMA) {
            cumplidas.add(Regla.LONGITUD);
        }
        for (char c : contrasena.toCharArray()) {
            if (Character.isUpperCase(c)) {
                cumplidas.add(Regla.MAYUSCULA);
            } else if (Character.isLowerCase(c)) {
                cumplidas.add(Regla.MINUSCULA);
            } else if (Character.isDigit(c)) {
                cumplidas.add(Regla.NUMERO);
            } else if (!Character.isWhitespace(c)) {
                cumplidas.add(Regla.SIMBOLO);
            }
        }
        return cumplidas;
    }

    public static Set<Regla> reglasFaltantes(String contrasena) {
        Set<Regla> faltantes = EnumSet.allOf(Regla.class);
        faltantes.removeAll(reglasCumplidas(contrasena));
        return faltantes;
    }

    public static boolean cumple(String contrasena, Regla regla) {
        return reglasCumplidas(contrasena).contains(regla);
    }

    public static boolean esValida(String contrasena) {
        return reglasCumplidas(contrasena).size() == Regla.values().length;
    }
}
