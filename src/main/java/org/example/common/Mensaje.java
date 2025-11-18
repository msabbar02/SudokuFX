package org.example.common;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Mensaje implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Tipo {
        INIT, MOVIMIENTO, UPDATE_TABLERO, UPDATE_DATOS, VALIDAR, RESULTADO, REINICIAR
    }

    public Tipo tipo;
    public int[][] tableroFijo;
    public int[][] tableroActual;
    public int fila, col, valor;
    public String texto;
    public List<String> listaJugadores = new ArrayList<>();
    public Map<String, Integer> puntuaciones = new HashMap<>();

    public Mensaje(Tipo tipo) {
        this.tipo = tipo;
    }
}