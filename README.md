# 🧩 SudokuFX Multiplayer

Una aplicación de Sudoku multijugador en tiempo real desarrollada en **Java** y **JavaFX**.
Este proyecto implementa una arquitectura **Cliente-Servidor** utilizando Sockets TCP para la comunicación y sincronización entre múltiples jugadores.

## 🚀 Características Principales

* **Arquitectura Cliente-Servidor:** Lógica del juego centralizada en el servidor.
* **Multijugador en Tiempo Real:** Los movimientos de un jugador se reflejan instantáneamente en las pantallas de los demás (Broadcast).
* **Sistema de Puntuación:**
    * ✅ +10 puntos por acierto.
    * ❌ -5 puntos por error.
* **Gestión de Concurrencia:** El servidor es *Thread-Safe* y gestiona múltiples conexiones simultáneas.
* **Interfaz Gráfica:** Construida con JavaFX y FXML, con estilos CSS personalizados.

## 🛠️ Tecnologías Utilizadas

* **Lenguaje:** Java (JDK 17+)
* **UI Framework:** JavaFX
* **Red:** Java Sockets (TCP/IP), Serialización de Objetos.
* **Herramienta de Construcción:** Maven.

## 📂 Estructura del Proyecto

El código está organizado en paquetes para separar responsabilidades:

* `org.example.server`: Contiene el `SudokuServer` y la lógica del juego (`SudokuGrid`).
* `org.example.client`: Contiene la interfaz de usuario (`MainApp`, `Controlador`, `view.fxml`).
* `org.example.common`: Clases compartidas entre cliente y servidor (`Mensaje`).

## ▶️ Cómo Ejecutar el Proyecto

### Requisitos previos
* IntelliJ IDEA (Recomendado) o Eclipse.
* Java JDK instalado.

### Pasos en IntelliJ IDEA

1.  **Iniciar el Servidor:**
    * Abre la clase `org.example.server.SudokuServer`.
    * Ejecuta el archivo (Run `SudokuServer.main()`).
    * *Verás en consola: "SERVIDOR INICIADO EN PUERTO 9999".*

2.  **Iniciar el Cliente (Jugador 1):**
    * Abre la clase `org.example.MainApp`.
    * Ejecuta el archivo (Run `MainApp.main()`).

3.  **Iniciar más Clientes (Jugador 2, 3...):**
    * Vuelve a ejecutar `MainApp`.
    * **Nota:** Asegúrate de tener activada la opción **"Allow multiple instances"** en la configuración de ejecución de IntelliJ.

## 📸 Capturas de Pantalla
<img width="1680" height="1110" alt="Captura de pantalla 2025-11-19 002311" src="https://github.com/user-attachments/assets/2bf08ee3-0586-471c-ac44-43f390528ea3" />


---
Desarrollado por Mohamed Sabbar. 
