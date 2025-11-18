module SudokuFx {

    // Dependencias
    requires javafx.controls;
    requires javafx.fxml;

    // 1. Exporta el paquete principal
    // Hace que las clases de org.example (MainApp, MainController) sean visibles
    // para otros módulos. Esto es esencial para que la aplicación JavaFX pueda
    // arrancar el módulo y encontrar la clase MainApp.
    exports org.example;

    // 2. Abre el paquete principal
    // Permite que el cargador de FXML use reflexión para:
    // a) Instanciar el MainController (si MainController está en org.example).
    // b) Inyectar elementos @FXML en el controlador.
    // Basta con abrirlo a javafx.fxml.
    // Abrirlo a javafx.graphics no suele ser necesario si ya estás exportando.
    opens org.example to javafx.fxml;

    // 3. (Opcional) Abrir otros paquetes de controladores
    // Si tuvieras un paquete de controladores separado:
    // opens org.example.controladores to javafx.fxml;

    // 4. (Opcional) Abrir paquetes de recursos o modelos a FXML
    // Si usaras inyección @FXML en clases de modelo o si tuvieras otros recursos
    // que necesitan reflexión.
    // opens org.example.modelo to javafx.fxml;
}