package org.example.server;

import org.example.common.Mensaje;
import org.example.modelo.SudokuGrid;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class SudokuServer {
    private static final int PORT = 9999;
    private static final List<ObjectOutputStream> clientes = Collections.synchronizedList(new ArrayList<>());
    private static final Map<String, Integer> puntuaciones = new ConcurrentHashMap<>();
    private static SudokuGrid modelo;
    private static int[][] tableroActual;

    public static void main(String[] args) {
        System.out.println(">>> SERVIDOR PUERTO " + PORT);
        modelo = new SudokuGrid();
        tableroActual = copiar(modelo.getInitialBoard());

        try (ServerSocket server = new ServerSocket(PORT)) {
            int id = 1;
            while (true) {
                Socket s = server.accept();
                String nombre = "Jugador " + id++;
                new Thread(new Handler(s, nombre)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    static class Handler implements Runnable {
        private Socket s;
        private ObjectOutputStream out;
        private ObjectInputStream in;
        private String nom;

        public Handler(Socket s, String n) {
            this.s = s;
            this.nom = n;
        }

        public void run() {
            try {
                out = new ObjectOutputStream(s.getOutputStream());
                in = new ObjectInputStream(s.getInputStream());
                clientes.add(out);
                puntuaciones.put(nom, 0);

                Mensaje init = new Mensaje(Mensaje.Tipo.INIT);
                init.tableroFijo = modelo.getInitialBoard();
                init.tableroActual = tableroActual;
                init.texto = nom;
                enviar(out, init);
                broadcastDatos();

                while (true) {
                    Mensaje m = (Mensaje) in.readObject();
                    synchronized (modelo) {
                        if (m.tipo == Mensaje.Tipo.MOVIMIENTO) {
                            if (m.fila >= 0 && m.fila < 9 && m.col >= 0 && m.col < 9) {
                                tableroActual[m.fila][m.col] = m.valor;
                                int pts = puntuaciones.get(nom);
                                int sol = modelo.getSolutionBoard()[m.fila][m.col];
                                if (m.valor == sol) pts += 10;
                                else if (m.valor != 0) pts -= 5;
                                puntuaciones.put(nom, pts);
                                broadcastTablero(m.fila, m.col, m.valor);
                                broadcastDatos();
                            }
                        } else if (m.tipo == Mensaje.Tipo.VALIDAR) {
                            boolean ok = modelo.validarSolucion(tableroActual);
                            Mensaje res = new Mensaje(Mensaje.Tipo.RESULTADO);
                            res.texto = ok ? "¡CORRECTO!" : "INCORRECTO";
                            enviar(out, res);
                        } else if (m.tipo == Mensaje.Tipo.REINICIAR) {
                            modelo.generatingNewGame();
                            tableroActual = copiar(modelo.getInitialBoard());
                            for (String k : puntuaciones.keySet()) puntuaciones.put(k, 0);
                            Mensaje re = new Mensaje(Mensaje.Tipo.INIT);
                            re.tableroFijo = modelo.getInitialBoard();
                            re.tableroActual = tableroActual;
                            re.texto = "REINICIO";
                            broadcast(re);
                            broadcastDatos();
                        }
                    }
                }
            } catch (Exception e) {
                clientes.remove(out);
                puntuaciones.remove(nom);
                broadcastDatos();
            }
        }
    }

    static void broadcast(Mensaje m) {
        synchronized (clientes) {
            for (ObjectOutputStream o : clientes) {
                enviar(o, m);
            }
        }
    }

    static void broadcastTablero(int f, int c, int v) {
        Mensaje m = new Mensaje(Mensaje.Tipo.UPDATE_TABLERO);
        m.fila = f;
        m.col = c;
        m.valor = v;
        broadcast(m);
    }

    static void broadcastDatos() {
        Mensaje m = new Mensaje(Mensaje.Tipo.UPDATE_DATOS);
        m.listaJugadores = new ArrayList<>(puntuaciones.keySet());
        m.puntuaciones = new HashMap<>(puntuaciones);
        broadcast(m);
    }

    static void enviar(ObjectOutputStream o, Mensaje m) {
        try {
            o.reset();
            o.writeObject(m);
            o.flush();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static int[][] copiar(int[][] o) {
        int[][] n = new int[9][9];
        for (int i = 0; i < 9; i++) {
            System.arraycopy(o[i], 0, n[i], 0, 9);
        }
        return n;
    }
}