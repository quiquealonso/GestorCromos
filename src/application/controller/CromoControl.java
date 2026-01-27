package application.controller;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.CheckBox;
import javafx.scene.image.ImageView;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.input.MouseEvent;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import javafx.scene.image.PixelWriter;
import javafx.scene.paint.Color;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Region;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextArea;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Modality;
import javafx.fxml.FXMLLoader;

import application.model.Cromo;
import application.model.Equipo;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.ByteArrayInputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.io.PrintWriter;
import java.io.StringWriter;
import javafx.concurrent.Task;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

/**
 * <h2>Controlador Detallado</h2>
 * <p>Gestión de la vista principal del cromo.</p>
 */

public class CromoControl {

    
	/**
     * Límite máximo de objetos {@link javafx.scene.image.Image} que se mantendrán en memoria.
     * <p>
     * Mantener este umbral bajo ({@value #IMAGE_CACHE_MAX}) es crítico para prevenir errores 
     * de <b>OutOfMemoryError (OOM)</b>, especialmente en entornos donde las imágenes 
     * poseen altas resoluciones.
     * </p>
     */
    private static final int IMAGE_CACHE_MAX = 100;

    /**
     * Caché de imágenes compartida con política de expulsión <b>LRU (Least Recently Used)</b>.
     * <p>
     * Este mapa está diseñado para ser:
     * <ul>
     * <li><b>Seguro para hilos:</b> Envuelto en {@link java.util.Collections#synchronizedMap}.</li>
     * <li><b>Auto-limpiable:</b> Sobrescribe {@code removeEldestEntry} para eliminar la imagen 
     * menos consultada cuando el tamaño supera {@link #IMAGE_CACHE_MAX}.</li>
     * </ul>
     * </p>
     * * @see java.util.LinkedHashMap
     */
    private static final Map<String, Image> imageCache = java.util.Collections.synchronizedMap(
        new java.util.LinkedHashMap<String, Image>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(java.util.Map.Entry<String, Image> eldest) {
                return size() > IMAGE_CACHE_MAX;
            }
        }
    );

    /**
     * Pool de hilos dedicado exclusivamente a la carga de imágenes en segundo plano.
     * <p>
     * Utiliza un {@link java.util.concurrent.FixedThreadPool} cuyo tamaño se calcula dinámicamente:
     * <code>Math.max(2, procesadoresDisponibles / 2)</code>.
     * </p>
     * <b>Beneficios:</b>
     * <ul>
     * <li>Evita el bloqueo del <i>JavaFX Application Thread</i> durante la lectura de disco/red.</li>
     * <li>Previene la creación excesiva de hilos que degraden el rendimiento del sistema.</li>
     * </ul>
     */
    private static final ExecutorService imageLoaderExecutor = Executors.newFixedThreadPool(
        Math.max(2, Runtime.getRuntime().availableProcessors() / 2)
    );

    
 // --- ELEMENTOS DE LA INTERFAZ (FXML) ---

    /**
     * Contenedor raíz del componente (layout principal).
     * <p>
     * Se utiliza para gestionar el tamaño dinámico del cromo y aplicar los 
     * estilos CSS definidos en {@code application.temas}.
     * </p>
     */
    @FXML
    private javafx.scene.layout.BorderPane rootPane;

    /**
     * Marco visual principal donde se renderiza la imagen del cromo.
     * <p>
     * Soporta carga asíncrona mediante {@link #imageLoaderExecutor} para 
     * no bloquear la interfaz mientras se procesan archivos pesados.
     * </p>
     */
    @FXML
    private ImageView imagenCromo;

    /**
     * Miniatura o escudo del equipo asociado al cromo.
     * <p>
     * Esta imagen se carga optimizada (reescalada) para minimizar el impacto 
     * en el consumo de memoria de la aplicación.
     * </p>
     */
    @FXML 
    private ImageView equipoImg;

    /**
     * Icono interactivo que indica si el cromo es marcado como favorito.
     * <p>
     * Cambia dinámicamente según el estado de la propiedad {@code esFavorito} del modelo.
     * </p>
     */
    @FXML
    private ImageView favorito;

    /**
     * Casilla de verificación para indicar la posesión del cromo.
     * <p>
     * Permite al usuario marcar de forma rápida si ya tiene este cromo en su colección física.
     * </p>
     */
    @FXML
    private CheckBox checkLoTengo;

    /** Etiqueta de texto que muestra el nombre oficial del equipo. */
    @FXML
    private Label equipo;

    /** Etiqueta de texto que muestra el nombre completo del jugador. */
    @FXML
    private Label jugador;

    /** Botón de acción para desplegar la ventana de estadísticas detalladas. */
    @FXML
    private Button estadistica;

    /** Botón para reproducir o visualizar la jugada destacada asociada. */
    @FXML
    private Button jugada;

    /** Botón que abre el módulo de consulta de precios actuales en el mercado. */
    @FXML
    private Button precio;

    
    /**
     * Modelo de datos del cromo asociado actualmente a este control.
     * <p>
     * Este objeto contiene toda la información de negocio (jugador, equipo, estadísticas) 
     * que se mapea a los elementos de la interfaz mediante el método {@link #setCromo(Cromo)}.
     * </p>
     */
    private Cromo cromo;

    /**
     * Registro de rutas de archivos intentadas durante el proceso de carga de la imagen.
     * <p>
     * Se utiliza con fines de <b>diagnóstico</b>. Si una imagen no se encuentra, esta lista 
     * almacena todas las variantes de nombres y extensiones probadas para generar 
     * un informe de error detallado en el log.
     * </p>
     */
    private List<String> lastTriedCandidates = new ArrayList<>();

    /**
     * Respaldo de la imagen original del cromo.
     * <p>
     * Se almacena aquí para poder restaurar la vista original después de que el usuario 
     * realice acciones temporales, como pasar el ratón por encima para ver la 
     * <i>posición</i> o una imagen de ayuda.
     * </p>
     * @see #showingPositionImage
     */
    private Image originalImage = null;

    /**
     * Almacena la ruta o identificador original del recurso de imagen.
     * <p>
     * Sirve como referencia base para los algoritmos de reintento de carga y para 
     * la gestión de la {@link #imageCache}.
     * </p>
     */
    private String originalRuta = null;

    /**
     * Indicador de estado de la visualización actual.
     * <ul>
     * <li>{@code true}: Se está mostrando la imagen técnica de la posición del jugador.</li>
     * <li>{@code false}: Se está mostrando la imagen artística del cromo.</li>
     * </ul>
     */
    private boolean showingPositionImage = false;

    
    

    /**
     * Despliega la ventana modal de estadísticas detalladas del cromo.
     * <p>
     * Este método es invocado automáticamente por el motor de JavaFX al interactuar 
     * con el botón de estadísticas ({@code onAction="#abrirEstadistica"}).
     * </p>
     * * <h3>Flujo de ejecución:</h3>
     * <ol>
     * <li>Verifica la existencia de un objeto {@link #cromo} cargado.</li>
     * <li>Carga de forma dinámica la vista {@code estadistica.fxml}.</li>
     * <li>Inyecta el modelo actual en el controlador de destino ({@code EstadisticaControl}).</li>
     * <li><b>Herencia de Estilos:</b> Copia las hojas de estilo de la escena principal para 
     * mantener la coherencia del tema visual (<i>Dark/Light mode</i>).</li>
     * <li>Configura la ventana como <b>Modal</b> para bloquear la interacción con la principal.</li>
     * </ol>
     *
     * @param event El evento de acción capturado desde la interfaz de usuario.
     * @see application.controller.EstadisticaControl
     * @see #showError(String, String, String, Exception)
     */
    @FXML
    void abrirEstadistica(ActionEvent event) {
        if (cromo == null) {
            showError("Sin jugador", "No hay jugador seleccionado",
                    "No se puede abrir la estadística porque no hay un cromo asignado.", null);
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/application/view/estadistica.fxml"));
            Parent root = loader.load();
            EstadisticaControl ec = loader.getController();
            ec.setCromo(cromo);

            Scene s = new Scene(root);
            // inherit styles from parent scene so the theme is kept
            if (imagenCromo != null && imagenCromo.getScene() != null) {
                s.getStylesheets().addAll(imagenCromo.getScene().getStylesheets());
            }

            Stage st = new Stage();
            st.setScene(s);
            st.initModality(Modality.APPLICATION_MODAL);
            if (imagenCromo != null && imagenCromo.getScene() != null) {
                st.initOwner(imagenCromo.getScene().getWindow());
            }
            st.setTitle("Estadísticas - " + cromo.getNombre());
            st.showAndWait();
        } catch (Exception e) {
            showError("Error abriendo estadística", "No se pudo abrir la ventana de estadística",
                    e.getMessage(), e);
        }
    }
    

    /**
     * Gestiona la apertura de la visualización de la "Jugada Destacada".
     * <p>
     * Este método actúa como el <i>handler</i> vinculado al botón de jugada en el archivo FXML. 
     * Está diseñado para proporcionar una experiencia multimedia relacionada con el cromo actual.
     * </p>
     *
     * <blockquote style="border: 1px solid #ccc; padding: 10px; background-color: #f9f9f9;">
     * <b>Nota de desarrollo:</b> Actualmente este método es un <i>placeholder</i>. 
     * Las futuras implementaciones podrán incluir:
     * <ul>
     * <li>Reproducción de video clips de la jugada.</li>
     * <li>Animaciones personalizadas del jugador.</li>
     * <li>Galería de fotos de momentos clave.</li>
     * </ul>
     * </blockquote>
     *
     * @param event El {@link ActionEvent} disparado por la interacción del usuario.
     * @implNote La lógica de carga multimedia deberá ser asíncrona para no bloquear el hilo de la UI.
     */
    @FXML
    void abrirJugada(ActionEvent event) {
        // Implementación futura
    }

    /**
     * Despliega una ventana emergente con la información de mercado del cromo.
     * <p>
     * Esta ventana se lanza de forma <b>modal vinculada</b> ({@link Modality#WINDOW_MODAL}), 
     * lo que permite visualizar el precio sin bloquear completamente la aplicación, pero 
     * manteniendo el foco en la relación con la ventana principal.
     * </p>
     *
     * <h3>Características Especiales:</h3>
     * <ul>
     * <li><b>Persistencia Temporal:</b> La ventana incluye una {@link javafx.animation.PauseTransition} 
     * que cierra automáticamente el Stage tras <b>5 segundos</b> de inactividad.</li>
     * <li><b>Consistencia Visual:</b> Hereda las hojas de estilo de la escena actual para 
     * garantizar que el tema (Claro/Oscuro) se mantenga uniforme.</li>
     * <li><b>Seguridad de Tipos:</b> Realiza una verificación {@code instanceof} sobre el 
     * controlador {@code PrecioControl} antes de la inyección de datos.</li>
     * </ul>
     *
     * @param event El evento de acción disparado por el botón de precio.
     * @see application.controller.PrecioControl
     * @see javafx.animation.PauseTransition
     */
    @FXML
    void abrirPrecio(ActionEvent event) {
        if (cromo == null) {
            showError("Sin jugador", "No hay jugador seleccionado",
                    "No se puede mostrar el precio porque no hay un cromo asignado.", null);
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/application/view/precio.fxml"));
            Parent root = loader.load();
            // controller will set the labels
            Object ctrl = loader.getController();
            if (ctrl instanceof PrecioControl) {
                ((PrecioControl) ctrl).setCromo(cromo);
            }

            Scene s = new Scene(root);
            // inherit styles from parent scene so the theme is kept
            if (imagenCromo != null && imagenCromo.getScene() != null) {
                s.getStylesheets().addAll(imagenCromo.getScene().getStylesheets());
            }

            Stage st = new Stage();
            st.setScene(s);
            // show as utility/modal attached to parent window but allow interaction
            if (imagenCromo != null && imagenCromo.getScene() != null) {
                st.initOwner(imagenCromo.getScene().getWindow());
            }
            st.setTitle("Precio - " + cromo.getNombre());
            st.initModality(Modality.WINDOW_MODAL);
            st.show();

            // close automatically after 5 seconds
            PauseTransition pt = new PauseTransition(Duration.seconds(5));
            pt.setOnFinished(ae -> {
                try { st.close(); } catch (Exception ignored) {}
            });
            pt.play();
        } catch (Exception e) {
            showError("Error abriendo precio", "No se pudo abrir la ventana de precio",
                    e.getMessage(), e);
        }
    }

    /**
     * Alterna el estado de "Favorito" del cromo actual y gestiona su respuesta visual.
     * <p>
     * Este método realiza una transición de estado en el modelo y dispara una 
     * secuencia de actualización en la interfaz que incluye soporte para animaciones.
     * </p>
     *
     * <h3>Proceso de actualización:</h3>
     * <ol>
     * <li>Invierte el valor booleano en el objeto {@link #cromo}.</li>
     * <li>Intenta cargar una animación <b>GIF</b> desde los recursos del sistema.</li>
     * <li>Si el recurso existe, se reproduce durante 800ms mediante una {@link javafx.animation.PauseTransition}.</li>
     * <li>Al finalizar la animación (o en caso de error/ausencia del recurso), se invoca 
     * {@link #updateFavoritoImage()} para fijar el icono estático definitivo.</li>
     * </ol>
     *
     * <h3>Gestión de Recursos:</h3>
     * <p>
     * El método utiliza un bloque {@code finally} para asegurar el cierre del 
     * {@link java.io.InputStream}, evitando fugas de memoria (memory leaks) al 
     * acceder al sistema de archivos.
     * </p>
     *
     * @param event El {@link MouseEvent} capturado al hacer clic sobre el icono de favorito.
     * @see #updateFavoritoImage()
     * @see javafx.scene.image.Image
     */
    
    @FXML
    void agregarQuitarFavorito(MouseEvent event) {
        if (cromo == null) return;
        boolean nuevo = !cromo.isFavorito();
        cromo.setFavorito(nuevo);

        // Try to play an animated GIF when toggling favorite. If not available, just update immediately.
        InputStream gifIs = null;
        try {
            gifIs = getClass().getResourceAsStream("/resources/images/gifs/estrellasimple.gif");
            if (gifIs != null) {
                Image gif = new Image(gifIs);
                favorito.setImage(gif);
                // After animation time, set final static image. Use 800ms as reasonable default.
                PauseTransition pt = new PauseTransition(Duration.millis(800));
                pt.setOnFinished(ae -> updateFavoritoImage());
                pt.play();
                return;
            }
        } catch (Exception e) {
            // Inform the user about the failure to load the animation
            showError("Error recurso favorito", "No se pudo cargar la animación de favorito",
                e.getMessage(), e);
        } finally {
            try { if (gifIs != null) gifIs.close(); } catch (Exception ignored) {}
        }

        // Fallback: set static image immediately
        updateFavoritoImage();
    }

    /**
     * Sincroniza la interfaz gráfica con el estado de "favorito" del modelo.
     * <p>
     * Este método actualiza dinámicamente el {@link ImageView} cargando el recurso 
     * correspondiente (estrella iluminada o blanca) desde el sistema de archivos empaquetado.
     * </p>
     *
     * <h3>Lógica de Selección de Recursos:</h3>
     * <table border="1">
     * <tr>
     * <th>Estado del Cromo</th>
     * <th>Recurso Cargado</th>
     * </tr>
     * <tr>
     * <td>{@code isFavorito() == true}</td>
     * <td>{@code estrellailuminada.png}</td>
     * </tr>
     * <tr>
     * <td>{@code isFavorito() == false}</td>
     * <td>{@code estrellablanca.png}</td>
     * </tr>
     * </table>
     *
     * <h3>Gestión de Errores y Robustez:</h3>
     * <ul>
     * <li>Si el recurso no se encuentra ({@code is == null}), la imagen se limpia para evitar estados inconsistentes.</li>
     * <li>En caso de excepción durante la lectura, se dispara un diálogo de error mediante {@link #showError}.</li>
     * <li>Garantiza la liberación del flujo de datos invocando {@code is.close()}.</li>
     * </ul>
     *
     * @see #agregarQuitarFavorito(MouseEvent)
     */
   
    private void updateFavoritoImage() {
        if (favorito == null) return;
        try {
            String file = (cromo != null && cromo.isFavorito()) ? "estrellailuminada.png" : "estrellablanca.png";
            InputStream is = getClass().getResourceAsStream("/resources/images/" + file);
            if (is != null) {
                Image img = new Image(is);
                favorito.setImage(img);
                is.close();
            } else {
                // fallback: clear image
                favorito.setImage(null);
            }
        } catch (Exception e) {
            // Inform the user about the failure to load the favorite image
            showError("Error recurso favorito", "No se pudo cargar la imagen de favorito",
                e.getMessage(), e);
            favorito.setImage(null);
        }
    }

    /**
     * Gestiona la rotación visual del cromo hacia su vista posterior.
     * <p>
     * Este <i>handler</i> es invocado por el botón de giro derecho en la interfaz. 
     * Su función es alternar la visualización entre la imagen artística del jugador 
     * y la imagen técnica que representa su posición en el campo.
     * </p>
     * * <h3>Mecánica de Intercambio:</h3>
     * <p>
     * El método actúa como un interruptor (toggle). Al ser pulsado, delega la lógica 
     * en {@link #togglePositionImage()}, el cual intercambia el contenido del 
     * {@link #imagenCromo} y actualiza el flag de estado {@link #showingPositionImage}.
     * </p>
     *
     * @param event El evento de acción disparado por el control {@code Button}.
     * @see #togglePositionImage()
     * @see #darVueltaIzquierda(ActionEvent)
     */
    @FXML
    void darVueltaDerecha(ActionEvent event) {
        // Toggle position image when button pressed
        togglePositionImage();
     
     }
     
    /**
     * Gestiona la rotación visual del cromo hacia su vista anterior (izquierda).
     * <p>
     * Al igual que {@link #darVueltaDerecha(ActionEvent)}, este <i>handler</i> permite al usuario 
     * alternar entre la cara principal del cromo y su información técnica de posición.
     * </p>
     * * <h3>Comportamiento Simétrico:</h3>
     * <p>
     * Aunque en la interfaz se presenta como un botón de dirección opuesta, este método 
     * ejecuta el mismo mecanismo de <i>toggle</i> mediante {@link #togglePositionImage()}. 
     * Esto asegura que el estado de la vista se mantenga consistente independientemente 
     * del sentido del giro seleccionado por el usuario.
     * </p>
     *
     * @param event El evento de acción disparado por el control {@code Button} izquierdo.
     * @see #darVueltaDerecha(ActionEvent)
     * @see #togglePositionImage()
     */
    @FXML
     void darVueltaIzquierda(ActionEvent event) {
        // Mirror behavior: also toggle position image
        togglePositionImage();
    
    }

    /**
     * Alterna la visualización de la imagen del cromo entre su diseño artístico y su información de posición.
     * <p>
     * Este método implementa la lógica de "giro" del cromo. Gestiona el intercambio de texturas en el 
     * {@link #imagenCromo} y mantiene la coherencia del estado mediante el flag {@link #showingPositionImage}.
     * </p>
     * * <h3>Flujo de Estados:</h3>
     * <ul>
     * <li><b>Si se muestra el frontal:</b> Busca la posición en el modelo, intenta cargar su imagen 
     * específica y guarda la original en {@link #originalImage} para el retorno.</li>
     * <li><b>Si se muestra la posición:</b> Restaura la imagen original. Si esta se ha perdido de memoria, 
     * intenta una recarga robusta mediante {@link #loadImageRobust}.</li>
     * </ul>
     *
     * <h3>Gestión de Errores:</h3>
     * <p>
     * El método es resiliente; si no encuentra la imagen de posición o el dato es nulo, 
     * utiliza {@link #showError} para informar al usuario y mantiene la vista actual 
     * para evitar que el cromo se quede "en blanco".
     * </p>
     *
     * @see #darVueltaDerecha(ActionEvent)
     * @see #darVueltaIzquierda(ActionEvent)
     * @see #originalImage
     */
    private void togglePositionImage() {
        if (cromo == null) return;
        if (!showingPositionImage) {
            String pos = cromo.getPosicion();
            if (pos == null || pos.isBlank()) {
                showError("Posición no disponible", "No hay posición para este cromo",
                        "El cromo '" + cromo.getNombre() + "' no tiene definida una posición.", null);
                return;
            }
            Image posImg = loadPositionImage(pos);
            if (posImg == null) {
                showError("Imagen de posición no encontrada", "No se encontró la imagen de posición",
                     "No se pudo localizar una imagen para la posición '" + pos + "' (ej. resources/images/" + pos + ".jpg o .png).", null);
                return;
            }
            imagenCromo.setImage(posImg);
            showingPositionImage = true;
        } else {
            // revert to original image if we have it, otherwise try reloading from originalRuta
            if (originalImage != null) {
                imagenCromo.setImage(originalImage);
                showingPositionImage = false;
                return;
            }
            try {
                Image reloaded = loadImageRobust(originalRuta, cromo.getEquipo());
                if (reloaded != null) {
                    imagenCromo.setImage(reloaded);
                    originalImage = reloaded;
                } else {
                    imagenCromo.setImage(ImageLoader.createPlaceholderImage(260, 420));
                }
            } catch (Exception e) {
                showError("Error restaurando imagen", "No se pudo restaurar la imagen original",
                        e.getMessage(), e);
            } finally {
                showingPositionImage = false;
            }
        }
    }

    /**
     * Localiza y carga la representación gráfica de una posición específica del campo.
     * <p>
     * Este método implementa un sistema de búsqueda recursiva y multiformato para 
     * asegurar que se encuentre una imagen adecuada para la posición (ej. "Delantero", "Portero").
     * </p>
     *
     * <h3>Jerarquía de Búsqueda (Orden de Prioridad):</h3>
     * <ol>
     * <li>Recurso interno empaquetado en formato <b>.jpg</b> bajo {@code /resources/images/}.</li>
     * <li>Recurso interno empaquetado en formato <b>.png</b> bajo {@code /resources/images/}.</li>
     * <li>Carga externa mediante {@link #loadImageRobust(String, String)} si los recursos internos fallan.</li>
     * </ol>
     *
     * <h3>Detalles Técnicos:</h3>
     * <ul>
     * <li>Utiliza bloques <i>try-with-resources</i> para garantizar el cierre de los {@link InputStream}.</li>
     * <li>Ignora excepciones internas de carga para permitir que el algoritmo continúe con el siguiente candidato.</li>
     * <li>Devuelve {@code null} solo tras agotar todas las rutas y formatos posibles.</li>
     * </ul>
     *
     * @param posicion El identificador o nombre de la posición (ej. "defensa").
     * @return Un objeto {@link Image} si la carga es exitosa; {@code null} en caso contrario.
     * @see #loadImageRobust(String, String)
     */
    private Image loadPositionImage(String posicion) {
        if (posicion == null || posicion.isBlank()) return null;
        String base = "/resources/images/" + posicion;
        try (InputStream isJ = getClass().getResourceAsStream(base + ".jpg")) {
            if (isJ != null) return new Image(isJ);
        } catch (Exception ignored) {}
        try (InputStream isP = getClass().getResourceAsStream(base + ".png")) {
            if (isP != null) return new Image(isP);
        } catch (Exception ignored) {}

        // fallback: attempt robust loader with filename
        try {
            String candidate = "resources/images/" + posicion + ".jpg";
            Image fromRobust = loadImageRobust(candidate, null);
            if (fromRobust != null) return fromRobust;
            candidate = "resources/images/" + posicion + ".png";
            return loadImageRobust(candidate, null);
        } catch (Exception ignored) {
            return null;
        }
    }

    /**
     * Sincroniza el estado de posesión del cromo entre la vista y el modelo.
     * <p>
     * Este método es el <i>handler</i> vinculado al componente {@link #checkLoTengo}. 
     * Se dispara cada vez que el usuario interactúa con la casilla de verificación, 
     * actualizando inmediatamente la propiedad lógica en el objeto {@link Cromo}.
     * </p>
     *
     * <h3>Mecánica de Sincronización:</h3>
     * <ul>
     * <li><b>Captura:</b> Obtiene el valor booleano actual mediante {@code isSelected()}.</li>
     * <li><b>Persistencia en memoria:</b> Traslada dicho estado al modelo mediante {@code cromo.setLoTengo()}.</li>
     * <li><b>Seguridad:</b> Realiza una comprobación de nulidad para asegurar que tanto el modelo 
     * como el componente FXML estén correctamente inicializados.</li>
     * </ul>
     *
     * @param event El {@link ActionEvent} generado al conmutar el estado del CheckBox.
     * @see application.model.Cromo#setLoTengo(boolean)
     */
    @FXML
    void loTengo(ActionEvent event) {
        if (cromo != null && checkLoTengo != null) {
            boolean owned = checkLoTengo.isSelected();
            cromo.setLoTengo(owned);
        }
    }

    /**
     * Inicializa y vincula los datos del modelo {@link Cromo} con los componentes de la interfaz.
     * <p>
     * Este método actúa como el constructor lógico del componente visual. No solo rellena campos de texto, 
     * sino que gestiona el ciclo de vida de la memoria gráfica y la carga de recursos pesados.
     * </p>
     * * <h4>Operaciones Realizadas:</h4>
     * <ol>
     * <li><b>Reset de Estado:</b> Limpia marcadores internos del {@link ImageView} mediante {@code ImageLoader} 
     * para forzar una recarga limpia de memoria.</li>
     * <li><b>Mapeo de Datos:</b> Sincroniza nombres, equipos y el precio con formato moneda ({@code PVP 0.00€}).</li>
     * <li><b>Carga de Identidad:</b> Procesa el logo del equipo de forma escalada (80x80) para optimizar el consumo de RAM.</li>
     * <li><b>Carga Asíncrona:</b> Dispara la carga de la imagen principal en un hilo separado para evitar el bloqueo 
     * del <i>JavaFX Application Thread</i>, estableciendo un <i>placeholder</i> temporal.</li>
     * <li><b>Bindings Geométricos:</b> Configura el auto-escalado de la imagen para que se ajuste dinámicamente al 
     * tamaño del contenedor raíz ({@code rootPane}).</li>
     * </ol>
     * * <h4>Notas de Rendimiento:</h4>
     * <p>
     * La carga de imágenes utiliza un sistema de <i>callbacks</i>. Una vez que la imagen está lista, 
     * se almacena en {@link #originalImage} para permitir las funciones de rotación instantánea.
     * </p>
     *
     * @param c El objeto {@link Cromo} que contiene los datos a representar. Si es {@code null}, la operación se aborta.
     * @see ImageLoader
     * @see #updateFavoritoImage()
     */
    public void setCromo(Cromo c) {
        this.cromo = c;
        if (c == null) return;

        // Ensure the ImageView internal markers/state are reset so ImageLoader will perform
        // a fresh load when this heavy component is created after a hover restore.
        // Without this, the ImageView can keep a '__imageFinalized' marker from a previous
        // lightweight load and ImageLoader will skip loading the image the next time.
        try { ImageLoader.resetImageView(imagenCromo); } catch (Exception ignored) {}

        Equipo eq = cromo.getEquipo();
        jugador.setText(c.getNombre());
        equipo.setText(c.getEquipo() != null ? c.getEquipo().getNombre() : "");

        // Load team logo safely; fallback to placeholder if missing
        try {
            if (eq != null && eq.getImage() != null && !eq.getImage().isBlank()) {
                InputStream logoIs = getClass().getResourceAsStream("/resources/images/" + eq.getImage());
                if (logoIs != null) {
                    // load a scaled logo to reduce memory usage
                    Image logo = new Image(logoIs, 80, 80, true, true);
                     equipoImg.setImage(logo);
                     logoIs.close();
                } else {
                    equipoImg.setImage(ImageLoader.createPlaceholderImage(80, 80));
                }
            } else {
                equipoImg.setImage(ImageLoader.createPlaceholderImage(80, 80));
            }
        } catch (Exception ex) {
            // Inform user about logo loading issue
            showError("Error recurso equipo", "No se pudo cargar el logo del equipo",
                ex.getMessage(), ex);
            equipoImg.setImage(ImageLoader.createPlaceholderImage(80, 80));
        }

        precio.setText(String.format("PVP %.2f€", c.getPrecio()));

        // Sync ownership checkbox
        try { if (checkLoTengo != null) checkLoTengo.setSelected(c.isLoTengo()); } catch (Exception ignored) {}

        // Update favorito icon
        updateFavoritoImage();

        // Async image loading with caching to avoid UI freezes
        String ruta = c.getRutaImagen();
        originalRuta = ruta;
        // placeholder immediately (match detailed view size)
        Image placeholder = ImageLoader.createPlaceholderImage(414, 420);
        imagenCromo.setImage(placeholder);

        // Use the centralized ImageLoader so hover and detailed tiles behave the same.
        try {
            ImageLoader.loadIntoImageView(imagenCromo, ruta, eq, 414, 420, rootPane, img -> {
                // callback executed on FX thread by ImageLoader
                try {
                    this.originalImage = img;
                    // keep originalRuta already assigned
                } catch (Exception ignored) {}
            });
        } catch (Exception e) {
            // keep placeholder
        }

        // Ensure the ImageView fitHeight follows the component height so images scale to tile height
        try {
            Platform.runLater(() -> {
                try {
                    if (imagenCromo != null && rootPane != null) {
                        imagenCromo.fitHeightProperty().unbind();
                        imagenCromo.fitHeightProperty().bind(rootPane.heightProperty());
                        // keep preserve ratio so width adjusts automatically
                        imagenCromo.setPreserveRatio(true);
                        // keep image slightly narrower than the component to avoid overflow
                        imagenCromo.fitWidthProperty().unbind();
                        imagenCromo.fitWidthProperty().bind(rootPane.widthProperty().subtract(34.0));
                    }
                } catch (Exception ignored) {}
            });
        } catch (Exception ignored) {}
    }

    /**
     * Implementa un motor de búsqueda exhaustivo y robusto para la carga de imágenes.
     * <p>
     * Este método es el corazón del sistema de recuperación de recursos. Ante la gran variedad 
     * de entornos de ejecución (IDE, JAR empaquetado, producción), este algoritmo agota todas 
     * las vías posibles para evitar que el usuario vea un cromo vacío.
     * </p>
     * * <h3>Estrategia de Búsqueda (Algoritmo de Prioridad):</h3>
     * <ol>
     * <li><b>Recursos del ClassLoader:</b> Búsqueda optimizada en el flujo de recursos del hilo actual.</li>
     * <li><b>Recursos de Clase:</b> Acceso directo mediante {@link Class#getResource(String)} para prefijos comunes.</li>
     * <li><b>Entorno de Desarrollo:</b> Escaneo de rutas físicas típicas de proyectos Java ({@code /src/}, {@code /bin/}, {@code /resources/}).</li>
     * <li><b>Ruta Directa:</b> Intento final utilizando la ruta absoluta o relativa proporcionada.</li>
     * </ol>
     *
     * <h3>Gestión Crítica de Memoria:</h3>
     * <p>
     * El método está diseñado para ser <b>extremadamente seguro</b> frente a errores de memoria:
     * <ul>
     * <li><b>Escalado en Stream:</b> Las imágenes se reescalan a 414x420 <i>mientras</i> se cargan, minimizando el impacto en el Heap.</li>
     * <li><b>Recuperación de OOM:</b> Captura {@link OutOfMemoryError}, limpia la {@link #imageCache} y solicita una recolección de basura ({@link System#gc()}) antes de abortar.</li>
     * </ul>
     * </p>
     *
     * <h3>Diagnóstico:</h3>
     * <p>
     * Cada intento fallido, incluyendo la razón del error, se registra en {@link #lastTriedCandidates}. 
     * Esto permite realizar auditorías post-mortem si una imagen no se visualiza.
     * </p>
     *
     * @param ruta   Ruta sugerida o nombre del archivo de imagen.
     * @param equipo {@link Equipo} asociado, utilizado para intentar rutas basadas en la estructura de carpetas por equipo.
     * @return Un objeto {@link Image} escalado si se localiza; {@code null} si se agotan todos los candidatos.
     */
    private Image loadImageRobust(String ruta, Equipo equipo) {
        // Fast, optimistic attempts first: avoid expensive classpath scans
        try {
            String filename = (ruta != null && !ruta.isBlank()) ? new File(ruta).getName() : null;

            // 1) Try direct resource paths that are most likely to exist
            String[] resourceCandidates = new String[] {
                "resources/images/" + (filename != null ? filename : ""),
                "images/" + (filename != null ? filename : ""),
                "resources/images/" + (equipo != null && equipo.getNombre() != null ? equipo.getNombre().trim().toLowerCase().replaceAll("\\s+", "") + "/" + (filename != null ? filename : "") : ""),
            };

            ClassLoader cl = Thread.currentThread().getContextClassLoader();
            for (String cand : resourceCandidates) {
                if (cand == null || cand.trim().isEmpty()) continue;
                InputStream is = null;
                try {
                    is = cl.getResourceAsStream(cand.startsWith("/") ? cand.substring(1) : cand);
                    if (is != null) {
                        // load a scaled image directly from stream to avoid copying full bytes into heap
                        Image img = new Image(is, 414, 420, true, true);
                        return img;
                    }
                } catch (OutOfMemoryError oom) {
                    lastTriedCandidates.add("OOM loading resource: " + cand + " -> " + oom.getMessage());
                    try { imageCache.clear(); } catch (Exception ignored) {}
                    System.gc();
                    return null;
                } catch (Exception e) {
                    // record attempt and continue
                    lastTriedCandidates.add("fast resource try failed: " + cand + " -> " + e.getMessage());
                } finally {
                    try { if (is != null) is.close(); } catch (Exception ignored) {}
                }
            }

            // 2) Try getResource on this class for a couple of common prefixes
            String[] classCandidates = new String[] {
                "/resources/images/" + (filename != null ? filename : ""),
                "/images/" + (filename != null ? filename : "")
            };
            for (String path : classCandidates) {
                InputStream is = null;
                try {
                    URL url = getClass().getResource(path);
                    if (url != null) {
                        is = url.openStream();
                        Image img = new Image(is, 414, 420, true, true);
                        return img;
                    }
                } catch (OutOfMemoryError oom) {
                    lastTriedCandidates.add("OOM loading class resource: " + path + " -> " + oom.getMessage());
                    try { imageCache.clear(); } catch (Exception ignored) {}
                    System.gc();
                    return null;
                } catch (Exception e) {
                    lastTriedCandidates.add("getClass resource failed: " + path + " -> " + e.getMessage());
                } finally {
                    try { if (is != null) is.close(); } catch (Exception ignored) {}
                }
            }

            // 3) Quick filesystem attempts (likely in dev/run from IDE)
            if (filename != null) {
                String teamFolder = null;
                try { if (equipo != null && equipo.getNombre() != null) teamFolder = equipo.getNombre().trim().toLowerCase().replaceAll("\\s+", ""); } catch (Exception ignored) {}
                List<String> quick = new ArrayList<>();
                quick.add(System.getProperty("user.dir") + File.separator + "resources" + File.separator + "images" + File.separator + filename);
                quick.add(System.getProperty("user.dir") + File.separator + "src" + File.separator + "resources" + File.separator + "images" + File.separator + filename);
                quick.add(System.getProperty("user.dir") + File.separator + "bin" + File.separator + "resources" + File.separator + "images" + File.separator + filename);
                if (teamFolder != null && !teamFolder.isBlank()) {
                    quick.add(System.getProperty("user.dir") + File.separator + "resources" + File.separator + "images" + File.separator + teamFolder + File.separator + filename);
                    quick.add(System.getProperty("user.dir") + File.separator + "src" + File.separator + "resources" + File.separator + "images" + File.separator + teamFolder + File.separator + filename);
                }
                for (String p : quick) {
                    InputStream is = null;
                    try {
                        File f = new File(p);
                        lastTriedCandidates.add("fs try: " + p + " exists=" + f.exists());
                        if (f.exists() && f.isFile()) {
                            is = new FileInputStream(f);
                            Image img = new Image(is, 414, 420, true, true);
                            return img;
                        }
                    } catch (OutOfMemoryError oom) {
                        lastTriedCandidates.add("OOM loading file: " + p + " -> " + oom.getMessage());
                        try { imageCache.clear(); } catch (Exception ignored) {}
                        System.gc();
                        return null;
                    } catch (Exception e) {
                        lastTriedCandidates.add("fs attempt failed: " + p + " -> " + e.getMessage());
                    } finally {
                        try { if (is != null) is.close(); } catch (Exception ignored) {}
                    }
                }
            }

            // 4) As a last resort, if ruta looks like a direct path, try it once
            if (ruta != null && !ruta.isBlank()) {
                try {
                    File f = new File(ruta);
                    lastTriedCandidates.add("direct ruta try: " + ruta + " exists=" + f.exists());
                    if (f.exists() && f.isFile()) {
                        try (InputStream is = new FileInputStream(f)) {
                            Image img = new Image(is, 414, 420, true, true);
                            return img;
                        }
                    }
                } catch (OutOfMemoryError oom) {
                    lastTriedCandidates.add("OOM direct ruta: " + oom.getMessage());
                    try { imageCache.clear(); } catch (Exception ignored) {}
                    System.gc();
                    return null;
                } catch (Exception e) {
                    lastTriedCandidates.add("direct ruta failed: " + e.getMessage());
                }
             }

             // nothing found quickly
             lastTriedCandidates.add("no fast candidate matched for ruta=" + ruta);
             return null;
         } catch (Throwable t) {
             lastTriedCandidates.add("loadImageRobust unexpected error: " + t.getMessage());
             return null;
         }
     }

    /**
     * Corrige la orientación física de la imagen basándose en los metadatos EXIF.
     * <p>
     * Debido a que muchas cámaras graban la imagen en crudo y añaden un marcador de orientación, 
     * este método procesa los píxeles individualmente para rotar la imagen y asegurar que 
     * se visualice correctamente en la interfaz.
     * </p>
     *
     * <h3>Matriz de Transformación (Pixel-by-Pixel):</h3>
     * <table border="1">
     * <tr>
     * <th>Código EXIF</th>
     * <th>Rotación</th>
     * <th>Descripción Técnica</th>
     * <th>Cambio de Dimensiones</th>
     * </tr>
     * <tr>
     * <td>{@code 1}</td>
     * <td>0°</td>
     * <td>Orientación normal (No-op).</td>
     * <td>Ninguno.</td>
     * </tr>
     * <tr>
     * <td>{@code 3}</td>
     * <td>180°</td>
     * <td>Inversión total de ejes X e Y.</td>
     * <td>Mantiene {@code W x H}.</td>
     * </tr>
     * <tr>
     * <td>{@code 6}</td>
     * <td>90° CW</td>
     * <td>Rotación horaria. El ancho original pasa a ser el alto.</td>
     * <td><b>Transpuesta:</b> {@code H x W}.</td>
     * </tr>
     * <tr>
     * <td>{@code 8}</td>
     * <td>270° CW</td>
     * <td>Rotación anti-horaria.</td>
     * <td><b>Transpuesta:</b> {@code H x W}.</td>
     * </tr>
     * </table>
     *
     * <h3>Rendimiento y Seguridad:</h3>
     * <ul>
     * <li>Utiliza {@link javafx.scene.image.PixelReader} y {@link WritableImage} para una manipulación directa en memoria.</li>
     * <li>En caso de error en el procesamiento (ej. falta de memoria para la nueva imagen), 
     * el método devuelve la imagen original (<i>Graceful degradation</i>).</li>
     * </ul>
     *
     * @param img La imagen original cargada del recurso o disco.
     * @param orientation El código de orientación EXIF (1, 3, 6 u 8).
     * @return Una nueva {@link Image} con los píxeles reordenados, o la original si no requiere cambios.
     */     private Image applyOrientation(Image img, int orientation) {
         if (img == null) return null;
         if (orientation <= 1) return img;
         try {
             int ow = (int) Math.round(img.getWidth());
             int oh = (int) Math.round(img.getHeight());
             javafx.scene.image.PixelReader pr = img.getPixelReader();
             WritableImage ri;
             javafx.scene.image.PixelWriter pw;
             switch (orientation) {
                 case 3: // 180
                     ri = new WritableImage(ow, oh);
                     pw = ri.getPixelWriter();
                     for (int x = 0; x < ow; x++) for (int y = 0; y < oh; y++) pw.setColor(ow-1-x, oh-1-y, pr.getColor(x,y));
                     return ri;
                 case 6: // 90 CW (standard EXIF)
                     ri = new WritableImage(oh, ow);
                     pw = ri.getPixelWriter();
                     // old(x,y) -> new(y, ow-1-x)
                     for (int x = 0; x < ow; x++) {
                         for (int y = 0; y < oh; y++) {
                             pw.setColor(y, ow - 1 - x, pr.getColor(x, y));
                         }
                     }
                     return ri;
                 case 8: // 270 CW (standard EXIF)
                     ri = new WritableImage(oh, ow);
                     pw = ri.getPixelWriter();
                     // old(x,y) -> new(oh-1-y, x)
                     for (int x = 0; x < ow; x++) {
                         for (int y = 0; y < oh; y++) {
                             pw.setColor(oh - 1 - y, x, pr.getColor(x, y));
                         }
                     }
                     return ri;
                 default:
                     return img;
             }
         } catch (Exception e) {
             return img;
         }
     }

     /**
      * Normaliza la relación de aspecto de la imagen para ajustarla al formato vertical (Portrait) del cromo.
      * <p>
      * Este método detecta si una imagen es de tipo <i>landscape</i> (más ancha que alta) y realiza 
      * una rotación automática de 90° en sentido anti-horario. El objetivo es maximizar el uso 
      * del espacio vertical del componente y evitar márgenes negros excesivos.
      * </p>
      *
      * <h3>Lógica de Decisión:</h3>
      * <ul>
      * <li><b>Imágenes Verticales o Cuadradas:</b> Se mantienen intactas (No-op).</li>
      * <li><b>Imágenes Horizontales (ow > oh):</b> Se transponen sus píxeles para convertirlas a vertical.</li>
      * </ul>
      *
      * <h3>Algoritmo de Rotación:</h3>
      * <p>
      * Se aplica la transformación de coordenadas <code>(x, y) &rarr; (oh - 1 - y, x)</code> utilizando 
      * {@link javafx.scene.image.PixelReader} para garantizar una manipulación precisa sin pérdida de calidad.
      * </p>
      *
      * @param img La imagen original cargada.
      * @return Una {@link Image} normalizada en formato vertical, o la original si ya cumplía el criterio.
      * @see #applyOrientation(Image, int)
      */    
     	private Image normalizeImage(Image img) {
        if (img == null) return null;
        int ow = (int) Math.round(img.getWidth());
        int oh = (int) Math.round(img.getHeight());
        if (ow <= 0 || oh <= 0) return img;
        if (ow <= oh) return img; // already portrait or square
        try {
            javafx.scene.image.PixelReader pr = img.getPixelReader();
            // Rotate 90° counter-clockwise so landscape images appear upright in portrait-oriented tiles.
            WritableImage ri = new WritableImage(oh, ow);
            javafx.scene.image.PixelWriter pw = ri.getPixelWriter();
            // rotate 90° CCW: old(x,y) -> new(oh-1-y, x)
            for (int x = 0; x < ow; x++) {
                for (int y = 0; y < oh; y++) {
                    pw.setColor(oh - 1 - y, x, pr.getColor(x, y));
                }
            }
            return ri;
        } catch (Exception e) {
            return img;
        }
    }

     	/**
         * Despliega un diálogo de alerta para informar sobre errores o excepciones críticas.
         * <p>
         * Este método garantiza la seguridad de hilos al utilizar {@link Platform#runLater(Runnable)}, 
         * permitiendo que sea invocado de forma segura desde hilos secundarios (como los de carga de imágenes) 
         * sin bloquear el <i>JavaFX Application Thread</i>.
         * </p>
         *
         * <h3>Características del Diálogo:</h3>
         * <ul>
         * <li><b>Modo Expandible:</b> Si se proporciona un objeto {@link Throwable}, el diálogo habilita 
         * una sección expandible con el <i>Stack Trace</i> completo detallado en un {@link TextArea}.</li>
         * <li><b>Diagnóstico detallado:</b> Utiliza {@link StringWriter} para capturar la traza de la excepción, 
         * facilitando la depuración en tiempo real.</li>
         * <li><b>Formateo Dinámico:</b> Ajusta automáticamente el tamaño del panel para acomodar el contenido 
         * sin recortar información relevante.</li>
         * </ul>
         *
         * @param title   Título de la ventana del diálogo. Si es {@code null}, se muestra "Error".
         * @param header  Texto de cabecera que resume el problema.
         * @param content Descripción detallada del error o mensaje de ayuda para el usuario.
         * @param t       La excepción o error capturado (opcional). Si se incluye, se mostrará la traza técnica.
         * * @see javafx.scene.control.Alert
         */
    private void showError(String title, String header, String content, Throwable t) {
        Platform.runLater(() -> {
            Alert alert = new Alert(AlertType.ERROR, "", ButtonType.OK);
            alert.setTitle(title != null ? title : "Error");
            alert.setHeaderText(header);
            alert.setContentText(content);
            if (t != null) {
                StringWriter sw = new StringWriter();
                PrintWriter pw = new PrintWriter(sw);
                t.printStackTrace(pw);
                String exceptionText = sw.toString();

                TextArea textArea = new TextArea(exceptionText);
                textArea.setEditable(false);
                textArea.setWrapText(true);
                textArea.setMaxWidth(Double.MAX_VALUE);
                textArea.setMaxHeight(Double.MAX_VALUE);
                textArea.setPrefWidth(600);
                textArea.setPrefHeight(200);

                alert.getDialogPane().setExpandableContent(textArea);
                alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
            }
            alert.showAndWait();
        });
    }

}
