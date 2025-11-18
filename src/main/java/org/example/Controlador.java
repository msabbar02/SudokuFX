package org.example;

import javafx.application.Platform;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import org.example.common.Mensaje;

import java.io.*;
import java.net.Socket;
import java.util.Map;

public class Controlador {

    @FXML
    private GridPane tableroGridPane;
    @FXML
    private Button validarButton, reiniciarButton;
    @FXML
    private TableView<Map.Entry<String, Integer>> tablaPuntuaciones;
    @FXML
    private TableColumn<Map.Entry<String, Integer>, String> colJugador;
    @FXML
    private TableColumn<Map.Entry<String, Integer>, Integer> colPuntos;
    @FXML
    private ListView<String> listaClientes;

    private TextField[][] celdas = new TextField[9][9];
    private ObjectOutputStream out;
    private boolean ignorarEventos = false;

    public void initialize() {
        if (colJugador != null) {
            colJugador.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getKey()));
            colPuntos.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getValue()).asObject());
        }

        new Thread(this::conectar).start();
        validarButton.setOnAction(e -> enviar(new Mensaje(Mensaje.Tipo.VALIDAR)));
        reiniciarButton.setOnAction(e -> enviar(new Mensaje(Mensaje.Tipo.REINICIAR)));
    }

    private void conectar() {
        try {
            Socket socket = new Socket("localhost", 9999);
            out = new ObjectOutputStream(socket.getOutputStream());
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
            while (true) {
                Mensaje m = (Mensaje) in.readObject();
                Platform.runLater(() -> procesar(m));
            }
        } catch (Exception e) {
            Platform.runLater(() -> alerta("Error", "Sin conexión al servidor"));
        }
    }

    private void procesar(Mensaje m) {
        ignorarEventos = true;
        switch (m.tipo) {
            case INIT:
                construirTablero(m.tableroFijo, m.tableroActual);
                if (m.texto != null && !m.texto.equals("REINICIO"))
                    ((javafx.stage.Stage) validarButton.getScene().getWindow()).setTitle("Sudoku - " + m.texto);
                break;
            case UPDATE_TABLERO:
                if (celdas[m.fila][m.col] != null) {
                    String t = m.valor == 0 ? "" : String.valueOf(m.valor);
                    celdas[m.fila][m.col].setText(t);
                }
                break;
            case UPDATE_DATOS:
                if (listaClientes != null) listaClientes.getItems().setAll(m.listaJugadores);
                if (tablaPuntuaciones != null) tablaPuntuaciones.getItems().setAll(m.puntuaciones.entrySet());
                break;
            case RESULTADO:
                alerta("Resultado", m.texto);
                break;
        }
        ignorarEventos = false;
    }

    private void construirTablero(int[][] fijos, int[][] actual) {
        tableroGridPane.getChildren().clear();
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                TextField tf = new TextField();
                tf.setPrefSize(40, 40);

                // --- APLICANDO CLASES CSS (NO setStyle) ---
                tf.getStyleClass().add("sudoku-celda"); // Clase base

                // Clases para patrón ajedrezado (bloques 3x3)
                if (((i / 3) + (j / 3)) % 2 == 0) {
                    tf.getStyleClass().add("sudoku-bloque-claro");
                } else {
                    tf.getStyleClass().add("sudoku-bloque-oscuro");
                }

                final int r = i, c = j;
                if (fijos[i][j] != 0) {
                    tf.setText(String.valueOf(fijos[i][j]));
                    tf.setEditable(false);
                    tf.getStyleClass().add("celda-fija"); // Clase para celdas fijas
                } else {
                    if (actual[i][j] != 0) tf.setText(String.valueOf(actual[i][j]));

                    tf.textProperty().addListener((obs, ov, nv) -> {
                        if (ignorarEventos) return;
                        if (!nv.matches("[1-9]?")) tf.setText(ov);
                        int val = tf.getText().isEmpty() ? 0 : Integer.parseInt(tf.getText());
                        enviarMovimiento(r, c, val);
                    });
                }
                celdas[i][j] = tf;
                tableroGridPane.add(tf, j, i);
            }
        }
    }

    private void enviarMovimiento(int r, int c, int v) {
        Mensaje m = new Mensaje(Mensaje.Tipo.MOVIMIENTO);
        m.fila = r;
        m.col = c;
        m.valor = v;
        enviar(m);
    }

    private void enviar(Mensaje m) {
        try {
            out.reset();
            out.writeObject(m);
            out.flush();
        } catch (Exception e) {
        }
    }

    private void alerta(String t, String c) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(t);
        a.setContentText(c);
        a.show();
    }
}