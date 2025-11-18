package org.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        // Ruta basada en tu foto: resources/org.example.main/view.fxml
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/main/view.fxml"));
        Scene scene = new Scene(loader.load());

        // Cargar CSS
        String css = getClass().getResource("/org/example/main/app.css").toExternalForm();
        scene.getStylesheets().add(css);

        stage.setTitle("Sudoku Cliente");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
        stage.setOnCloseRequest(e -> System.exit(0));
    }

    public static void main(String[] args) {
        launch(args);
    }
}