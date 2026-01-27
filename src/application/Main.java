package application;

import data.DataLoader;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;

/**
 * <h2>Gestor de Cromos - Punto de Entrada</h2>
 * <p>
 * Esta es la clase principal que inicia la ejecución de la aplicación <b>GestorCromos</b>.
 * Se encarga de la configuración inicial del entorno gráfico de JavaFX, la carga de la 
 * interfaz de usuario (UI) y la gestión de las hojas de estilo.
 * </p>
 * <h3>Estrategia de Carga</h3>
 * <p>
 * La aplicación implementa una <b>carga perezosa (lazy loading)</b>: las colecciones 
 * no se cargan al iniciar el programa para mejorar la velocidad de respuesta inicial. 
 * Los datos se procesan a través de {@link data.DataLoader} solo cuando el usuario lo solicita.
 * </p>
 * @author Quique Alonso
 * @version 1.0
 * @see javafx.application.Application
 * @see data.DataLoader
 */
public class Main extends Application {

    /**
     * Inicializa y despliega la ventana principal de la aplicación.
     * <p>
     * Este método realiza las siguientes acciones:
     * <ol>
     * <li>Instancia el cargador para el archivo FXML principal ({@code main.fxml}).</li>
     * <li>Configura la {@link Scene} con dimensiones fijas de 1100x620 píxeles.</li>
     * <li>Aplica {@code application.css} como base para garantizar la integridad visual.</li>
     * <li>Inyecta el tema visual específico (ej. <i>Cupertino Light</i>) sobre la base.</li>
     * </ol>
     * 
     * @param primaryStage El escenario principal proporcionado por el runtime de JavaFX.
     *
     */
    @Override
    public void start(Stage primaryStage) {
        try {
            // Nota: La carga mediante DataLoader.cargarColecciones() se realiza bajo demanda.
            
            FXMLLoader loader = new FXMLLoader(getClass().getResource("view/main.fxml"));
            Pane root = loader.load();
            Scene scene = new Scene(root, 1100, 620);
            
            // Estilos: Base primero, tema después para permitir sobreescritura correcta
            scene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());
            scene.getStylesheets().add(getClass().getResource("temas/cupertino-light.css").toExternalForm());
            
            primaryStage.setScene(scene);
            primaryStage.setTitle("Gestor de Cromos");
            primaryStage.show();
            
        } catch(Exception e) {
            System.err.println("Error al iniciar la aplicación: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Lanzador estándar de la aplicación.
     * <p>
     * Invoca el método {@code launch} de la superclase para iniciar el ciclo de vida de JavaFX.
     * </p>
     *
     * @param args Argumentos de la línea de comandos (actualmente no utilizados).
     */
    public static void main(String[] args) {
        launch(args);
    }
}