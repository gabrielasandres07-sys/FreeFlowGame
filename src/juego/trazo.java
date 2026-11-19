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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class trazo implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Map<Integer, List<Celda>> caminosGuardados = new HashMap<>();

    public trazo(Collection<Camino> caminos) {
        for (Camino camino : caminos) {
            caminosGuardados.put(camino.getColor(), new ArrayList<>(camino.getCeldas()));
        }
    }

    public void restaurar(Collection<Camino> caminos) {
        for (Camino camino : caminos) {
            camino.borrar();
        }
        for (Camino camino : caminos) {
            List<Celda> guardadas = caminosGuardados.get(camino.getColor());
            if (guardadas == null || guardadas.isEmpty()) {
                continue;
            }
            camino.iniciar(guardadas.get(0));
            for (int i = 1; i < guardadas.size(); i++) {
                camino.extenderA(guardadas.get(i));
            }
        }
    }
}