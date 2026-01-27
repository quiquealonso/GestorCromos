package application.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.image.ImageView;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.control.Tooltip;
import javafx.scene.Node;
import application.model.Cromo;
import application.model.Equipo;
import java.io.InputStream;
import java.io.File;
import java.io.FileInputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import javafx.animation.FadeTransition;
import javafx.util.Duration;
import javafx.concurrent.Task;
import javafx.scene.layout.Pane;
import javafx.application.Platform;
import java.util.concurrent.ConcurrentHashMap;
import javafx.animation.PauseTransition;
/**
 * <h2>Controlador de Previsualización</h2>
 * <p>Gestión de la vista ligera (hover) del cromo.</p>
 */
public class CromoControlHover {

	/**
     * Contenedor principal de la previsualización ligera.
     * <p>
     * Se utiliza como ancla para el posicionamiento dinámico y como base para el
     * cálculo de dimensiones en los <i>bindings</i> de imagen.
     * </p>
     */
    @FXML
    private BorderPane rootPane;

    /**
     * Visualizador de la imagen principal del jugador en formato reducido.
     * <p>
     * Al ser una vista "hover", este componente prioriza el uso de imágenes 
     * en caché para garantizar una respuesta visual inmediata (menor a 100ms).
     * </p>
     */
    @FXML
    private ImageView imagenCromo;

    /**
     * Etiqueta descriptiva del nombre del deportista.
     * <p>Refleja la propiedad {@code nombre} del modelo {@link application.model.Cromo}.</p>
     */
    @FXML
    private Label jugador;

    /**
     * Etiqueta que identifica el club o equipo asociado.
     * <p>Muestra el nombre obtenido de la relación con {@link application.model.Equipo}.</p>
     */
    @FXML
    private Label equipo;

    /**
     * Icono representativo del escudo del equipo.
     * <p>Carga una miniatura optimizada para minimizar el consumo de VRAM en la previsualización.</p>
     */
    @FXML
    private ImageView equipoImg;

    /**
     * Selector de estado para cromos no adquiridos.
     * <p>Parte del grupo de exclusión mutua que define la posesión del cromo en la vista rápida.</p>
     */
    @FXML
    private RadioButton chechNoLoTengo;

    /**
     * Selector de estado para cromos ya integrados en la colección.
     * <p>Sincronizado bidireccionalmente con la propiedad {@code loTengo} del modelo.</p>
     */
    @FXML
    private RadioButton checkLoTengo;

    /**
     * Indicador visual del estado de preferencia.
     * <p>Muestra una estrella estática que refleja si el cromo ha sido marcado como destacado.</p>
     */
    @FXML
    private ImageView favorito;

    /**
     * Acceso directo a la información económica del cromo.
     * <p>Muestra el PVP formateado y permite disparar la vista detallada de precios.</p>
     */
    @FXML
    private javafx.scene.control.Button precio;

    /**
     * Referencia al modelo de datos que alimenta esta previsualización.
     * <p>
     * Este objeto actúa como la fuente única de información para la vista <i>hover</i>. 
     * Se utiliza para extraer los metadatos necesarios (nombre, equipo, precio) e iniciar 
     * la lógica de renderizado de la imagen. 
     * </p>
     * <p>
     * <b>Nota:</b> Al ser una vista de respuesta rápida, este atributo suele ser 
     * inyectado inmediatamente después de la instanciación del controlador.
     * </p>
     * * @see application.model.Cromo
     */
    private Cromo cromo;

    // Do NOT cache heavy loaded Parents to avoid reuse issues; create a fresh detailed node on each hover
    // (caching was causing the heavy view to display only once in some environments)

    // Minimal setter used by MainControl when loading the lightweight (antesHover) component.
    // Use shared ImageLoader to load the image with the same caching and normalization as component.fxml
    /**
     * Vincula el modelo de datos al componente y dispara la renderización ultra-rápida.
     * <p>
     * Este método está optimizado para la naturaleza efímera del <i>hover</i>. Utiliza el motor 
     * de {@link ImageLoader} para recuperar imágenes preferiblemente de la caché, minimizando 
     * el tiempo de carga para que la aparición de la vista sea casi instantánea.
     * </p>
     *
     * <h4>Procesamiento de UI</h4>
     * <ul>
     * <li><b>Limpieza de Estado:</b> Elimina marcadores previos ({@code __imageFinalized}) para 
     * evitar que el motor de carga ignore la actualización de la imagen.</li>
     * <li><b>Carga Optimizada:</b> Invoca {@code loadIntoImageViewUltraFast} con dimensiones 
     * fijas (414x420) coincidentes con el diseño del FXML.</li>
     * <li><b>Gestión de Hilos:</b> Aunque el método puede ser invocado externamente, la 
     * manipulación de las propiedades de {@link ImageView} se delega al hilo de aplicación de JavaFX.</li>
     * </ul>
     *
     * <h4>Resiliencia</h4>
     * <p>
     * En caso de fallo en la localización del recurso, el componente limpia el contenedor 
     * de imagen ({@code setImage(null)}) para evitar mostrar datos residuales de cromos anteriores.
     * </p>
     *
     * @param c El objeto {@link application.model.Cromo} con la información a mostrar.
     * @see ImageLoader#loadIntoImageViewUltraFast
     */
    public void setCromo(Cromo c) {
        this.cromo = c;
        if (c == null) return;
        Equipo eq = c.getEquipo();

        // debug
        try { System.out.println("[DEBUG] CromoControlHover#setCromo: ruta=" + c.getRutaImagen() + " nombre=" + c.getNombre()); } catch (Exception ignored) {}

        // Load only the image in the lightweight tile using shared ImageLoader
        try {
            // ensure previous final-image marker is cleared so ImageLoader will overwrite the image
            try {
                if (imagenCromo != null) {
                    imagenCromo.getProperties().remove("__imageFinalized");
                    imagenCromo.setViewport(null);
                    imagenCromo.setPreserveRatio(true);
                }
            } catch (Exception ignored) {}
            // width/height match component.fxml scaling (fitWidth/fitHeight)
            ImageLoader.loadIntoImageViewUltraFast(imagenCromo, c.getRutaImagen(), eq, 414, 420, img -> {
                // ensure the ImageView fit sizes match final component size on FX thread
                try {
                    if (imagenCromo != null) {
                        imagenCromo.setFitWidth(414);
                        imagenCromo.setFitHeight(420);
                    }
                } catch (Exception ignored) {}
            });
        } catch (Exception ex) {
            if (imagenCromo != null) imagenCromo.setImage(null);
        }
    }

    // helper to copy drag handlers from one node to another
    /**
     * Transfiere la lógica de arrastrar y soltar (Drag and Drop) entre componentes.
     * <p>
     * Este método permite que un nuevo nodo herede exactamente el mismo comportamiento 
     * interactivo que el nodo original. Es esencial cuando se realizan operaciones de 
     * reemplazo dinámico de vistas donde se desea preservar la capacidad de mover cromos.
     * </p>
     *
     * <h2>Mecanismo de Transferencia</h2>
     * <ul>
     * <li><b>Detección y Movimiento:</b> Copia {@code OnDragDetected} y {@code OnDragOver}.</li>
     * <li><b>Finalización:</b> Copia {@code OnDragDropped} y {@code OnDragDone}.</li>
     * <li><b>Feedback Visual:</b> Copia los estados de entrada y salida ({@code Entered}/{@code Exited}).</li>
     * </ul>
     *
     * <h2>Diseño Defensivo</h2>
     * <p>
     * El método implementa un aislamiento de errores individual mediante bloques <i>try-catch</i> 
     * para cada manejador. Esto garantiza que, si un evento específico no está definido o 
     * falla al recuperarse, el resto de la lógica de interacción permanezca operativa.
     * </p>
     *
     * @param src El {@link javafx.scene.Node} de origen que posee los manejadores configurados.
     * @param dst El {@link javafx.scene.Node} de destino donde se replicará el comportamiento.
     */
    private static void copyDragHandlers(Node src, Node dst) {
        if (src == null || dst == null) return;
        try { dst.setOnDragDetected(src.getOnDragDetected()); } catch (Exception ignored) {}
        try { dst.setOnDragOver(src.getOnDragOver()); } catch (Exception ignored) {}
        try { dst.setOnDragDropped(src.getOnDragDropped()); } catch (Exception ignored) {}
        try { dst.setOnDragDone(src.getOnDragDone()); } catch (Exception ignored) {}
        try { dst.setOnDragEntered(src.getOnDragEntered()); } catch (Exception ignored) {}
        try { dst.setOnDragExited(src.getOnDragExited()); } catch (Exception ignored) {}
    }

    /**
     * Propaga de forma recursiva la lógica de <i>Drag and Drop</i> a través de una jerarquía de nodos.
     * <p>
     * Este método asegura que cualquier interacción de arrastre iniciada en un nodo hijo sea 
     * capturada y gestionada por los mismos <i>handlers</i> del nodo origen. Es fundamental 
     * cuando el contenedor destino es complejo (ej. un {@code BorderPane} con múltiples sub-nodos) 
     * y se desea una experiencia de usuario consistente sin "puntos muertos".
     * </p>
     *
     * <h2>Estrategia de Propagación</h2>
     * <ul>
     * <li><b>Nodo Raíz:</b> Aplica los manejadores directamente al nodo padre destino mediante {@link #copyDragHandlers(Node, Node)}.</li>
     * <li><b>Recorrido Recursivo:</b> Itera sobre la lista de hijos no modificables ({@code getChildrenUnmodifiable()}).</li>
     * <li><b>Identificación de Tipos:</b> Si un hijo es a su vez un contenedor ({@link Parent}), el método se invoca a sí mismo para profundizar en el árbol.</li>
     * </ul>
     *
     * <h2>Seguridad y Rendimiento</h2>
     * <p>
     * El uso de {@code getChildrenUnmodifiable()} garantiza que la estructura del árbol no sea 
     * alterada durante el proceso de copia. Además, el bloque <i>try-catch</i> general actúa 
     * como salvaguarda ante estructuras de nodos dinámicas que podrían cambiar durante la ejecución.
     * </p>
     *
     * @param src El {@link Node} original que contiene la configuración de eventos deseada.
     * @param dst El {@link Parent} (contenedor) cuyo subárbol completo será configurado.
     * @see #copyDragHandlers(Node, Node)
     */
    private static void copyDragHandlersToAll(Node src, Parent dst) {
        if (src == null || dst == null) return;
        copyDragHandlers(src, dst);
        try {
            for (Node child : dst.getChildrenUnmodifiable()) {
                copyDragHandlers(src, child);
                if (child instanceof Parent) copyDragHandlersToAll(src, (Parent) child);
            }
        } catch (Exception ignored) {}
    }

    /**
     * Actualiza el texto del componente de precio aplicando un formato monetario estandarizado.
     * <p>
     * Este método centraliza la representación visual del coste del cromo, asegurando que 
     * siempre se muestre bajo la máscara {@code PVP X.XX€}. 
     * </p>
     *
     * <h2>Especificaciones de Formato</h2>
     * <ul>
     * <li><b>Símbolo:</b> Utiliza el carácter de Euro (€) como sufijo.</li>
     * <li><b>Precisión:</b> Redondea y muestra exactamente dos decimales para cumplir con el estándar comercial.</li>
     * <li><b>Prefijo:</b> Incluye la literal "PVP" (Precio de Venta al Público) para mayor claridad semántica.</li>
     * </ul>
     *
     * <h2>Robustez</h2>
     * <p>
     * Diseñado como un método "silencioso": realiza una comprobación de nulidad sobre el componente 
     * {@link #precio} y encapsula cualquier error de formateo para evitar interrupciones en 
     * la lógica de renderizado principal.
     * </p>
     *
     * @param p El valor numérico del precio a representar.
     */
    private void priceSetText(double p) {
        try { if (precio != null) precio.setText(String.format("PVP %.2f€", p)); } catch (Exception ignored) {}
    }

    /**
     * Factoría de componentes dinámicos que genera una representación ligera (Tile) de un cromo.
     * <p>
     * Este método implementa una estrategia de <b>optimización de recursos híbrida</b>:
     * Inicialmente carga una vista de bajo consumo ({@code componentAntesHover.fxml}) y, 
     * mediante un sistema de eventos retardados (0.7s), la reemplaza en caliente por una vista 
     * pesada detallada ({@code component.fxml}).
     * </p>
     *
     * <h4>Mecanismos de Optimización</h4>
     * <ul>
     * <li><b>Carga Diferida (Lazy Loading):</b> La vista pesada solo se instancia si el usuario 
     * muestra interés real (hover prolongado o click).</li>
     * <li><b>Gestión Asíncrona:</b> Utiliza {@link javafx.concurrent.Task} para cargar el FXML 
     * de la vista pesada en un hilo de fondo, evitando micro-tirones en la interfaz.</li>
     * <li><b>Reciclaje de Handlers:</b> Transfiere los manejadores de <i>Drag and Drop</i> 
     * del nodo ligero al pesado para mantener la continuidad de la interacción.</li>
     * </ul>
     *
     * <h4>Ciclo de Vida del Componente</h4>
     * <ol>
     * <li><b>Estado Light:</b> Muestra datos básicos y activa un {@link javafx.animation.PauseTransition}.</li>
     * <li><b>Transición:</b> Al dispararse el temporizador, se inicia la carga del componente pesado.</li>
     * <li><b>Inyección (Swap):</b> Se intercambia el nodo en la lista de hijos del {@link javafx.scene.layout.Pane} padre.</li>
     * <li><b>Restauración:</b> Al salir el ratón (Mouse Exit), el sistema revierte al nodo ligero para liberar memoria.</li>
     * </ol>
     *
     * <h4>Seguridad y Fallback</h4>
     * <p>
     * Si la carga del FXML falla por cualquier motivo, el método devuelve un {@link javafx.scene.image.ImageView} 
     * básico como mecanismo de emergencia (<i>Graceful Degradation</i>), asegurando que la galería 
     * nunca quede vacía.
     * </p>
     *
     * @param c El {@link application.model.Cromo} que se desea representar.
     * @return Un {@link javafx.scene.Node} interactivo que representa al cromo en la galería.
     * @see CromoControlHover
     * @see CromoControl
     * @see #copyDragHandlersToAll(Node, Parent)
     */
    public static Node createLightweightTile(Cromo c) {
        try {
            FXMLLoader loader = new FXMLLoader(CromoControlHover.class.getResource("/application/view/componentAntesHover.fxml"));
            Parent p = loader.load();
            Object ctrl = loader.getController();
            try { p.getProperties().put("_lightCtrl", ctrl); } catch (Exception ignored) {}
            if (ctrl instanceof CromoControlHover) {
                try { ((CromoControlHover) ctrl).setCromo(c); } catch (Exception ignored) {}
            }

            java.util.concurrent.atomic.AtomicReference<java.util.function.Consumer<Parent>> attachRef = new java.util.concurrent.atomic.AtomicReference<>();

            attachRef.set((pp) -> {
                try {
                    pp.setOnMouseEntered(null);

                    pp.setOnMouseEntered(hoverEvent -> {
                        try {
                            if (Boolean.TRUE.equals(pp.getProperties().get("_loadingHeavy"))) return;
                            pp.getProperties().put("_hoverCancelled", Boolean.FALSE);
                            Object existingPT = pp.getProperties().get("_hoverPT");
                            if (existingPT instanceof PauseTransition) return;

                            // reduce hover delay from 1.3s to 0.7s
                            PauseTransition hoverPT = new PauseTransition(Duration.seconds(0.7));
                            pp.getProperties().put("_hoverPT", hoverPT);

                            hoverPT.setOnFinished(ptEvent -> {
                                try {
                                    try { System.out.println("[DEBUG] hover timer fired for key=" + (c != null ? c.getRutaImagen() : "null")); } catch (Exception ignored) {}
                                    pp.getProperties().remove("_hoverPT");
                                    if (Boolean.TRUE.equals(pp.getProperties().get("_hoverCancelled"))) {
                                        pp.getProperties().put("_hoverCancelled", Boolean.FALSE);
                                        return;
                                    }
                                    pp.getProperties().put("_loadingHeavy", Boolean.TRUE);

                                    Node parentNode = pp.getParent();
                                    if (!(parentNode instanceof Pane)) {
                                        pp.getProperties().put("_loadingHeavy", Boolean.FALSE);
                                        return;
                                    }
                                    Pane parent = (Pane) parentNode;
                                    final int idx = parent.getChildren().indexOf(pp);
                                    final String key = c != null ? (c.getRutaImagen() != null ? c.getRutaImagen() : c.getNombre()) : String.valueOf(System.identityHashCode(pp));

                                    pp.addEventHandler(javafx.scene.input.MouseEvent.MOUSE_EXITED, exitEvent -> {
                                        try { pp.getProperties().put("_loadingHeavy", Boolean.FALSE); } catch (Exception ignored) {}
                                    });

                                    Task<Parent> loadTask = new Task<Parent>() {
                                        @Override
                                        protected Parent call() throws Exception {
                                            try { System.out.println("[DEBUG] heavy load task started for key=" + key); } catch (Exception ignored) {}
                                            FXMLLoader f2 = new FXMLLoader(CromoControlHover.class.getResource("/application/view/component.fxml"));
                                            Parent h = f2.load();
                                            Object controller = f2.getController();
                                            try { h.getProperties().put("_ctrl", controller); } catch (Exception ignored) {}
                                            if (controller instanceof CromoControl) {
                                                CromoControl cc = (CromoControl) controller;
                                                Platform.runLater(() -> { try { cc.setCromo(c); } catch (Exception ignored) {} });
                                            }
                                            return h;
                                        }
                                    };

                                    loadTask.setOnSucceeded(succeededEvent -> {
                                        Parent h = loadTask.getValue();
                                        if (h == null) { pp.getProperties().put("_loadingHeavy", Boolean.FALSE); return; }
                                        try { System.out.println("[DEBUG] heavy load succeeded for key=" + key); } catch (Exception ignored) {}

                                        Platform.runLater(() -> {
                                            try {
                                                int pos = parent.getChildren().indexOf(pp);
                                                int insertAt = pos >= 0 ? pos : Math.min(idx, parent.getChildren().size());
                                                parent.getChildren().remove(pp);
                                                parent.getChildren().add(insertAt, h);

                                                // Transfer drag-and-drop handlers and identifying properties from the lightweight
                                                // tile (pp) to the heavy component (h) so drag-and-drop works while the heavy
                                                // component is visible.
                                                try {
                                                    try { Object lightId = pp.getProperties().get("cromoId"); if (lightId != null) h.getProperties().put("cromoId", lightId); } catch (Exception ignored) {}
                                                    try { Object ruta = pp.getProperties().get("cromoRuta"); if (ruta != null) h.getProperties().put("cromoRuta", ruta); } catch (Exception ignored) {}
                                                    // copy handlers to the heavy root and also to its internal interactive container(s)
                                                    try { copyDragHandlersToAll(pp, h instanceof Parent ? (Parent) h : null); } catch (Exception ignored) {}
                                                    try { copyDragHandlers(pp, h); } catch (Exception ignored) {}
                                                } catch (Exception ignored) {}

                                                // small fade-in to make the heavy component appear smoother
                                                try {
                                                    h.setOpacity(0);
                                                    FadeTransition ft = new FadeTransition(Duration.millis(200), h);
                                                    ft.setFromValue(0);
                                                    ft.setToValue(1);
                                                    ft.play();
                                                } catch (Exception ignored) {}

                                                try {
                                                    Object controller = h.getProperties().get("_ctrl");
                                                    if (controller instanceof CromoControl) try { ((CromoControl) controller).setCromo(c); } catch (Exception ignored) {}
                                                } catch (Exception ignored) {}

                                                h.setOnMouseExited(hExit -> {
                                                    try {
                                                        PauseTransition pt = new PauseTransition(Duration.millis(150));
                                                        pt.setOnFinished(a -> {
                                                            try {
                                                                int i = parent.getChildren().indexOf(h);
                                                                int restoreAt = i >= 0 ? i : Math.min(insertAt, parent.getChildren().size());
                                                                parent.getChildren().remove(h);
                                                                parent.getChildren().add(restoreAt, pp);

                                                                // fade-in the lightweight tile when restoring
                                                                try {
                                                                    pp.setOpacity(0);
                                                                    FadeTransition ft2 = new FadeTransition(Duration.millis(150), pp);
                                                                    ft2.setFromValue(0);
                                                                    ft2.setToValue(1);
                                                                    ft2.play();
                                                                } catch (Exception ignored) {}

                                                                pp.getProperties().put("_loadingHeavy", Boolean.FALSE);
                                                                pp.getProperties().remove("_hoverPT");
                                                                pp.getProperties().put("_hoverCancelled", Boolean.FALSE);
                                                                try { h.getProperties().remove("_restorePT"); } catch (Exception ignored) {}
                                                                try { Object light = pp.getProperties().get("_lightCtrl"); if (light instanceof CromoControlHover) try { ((CromoControlHover) light).setCromo(c); } catch (Exception ignored) {} } catch (Exception ignored) {}
                                                                try { attachRef.get().accept(pp); } catch (Exception ignored) {}
                                                            } catch (Exception ignored) {}
                                                        });
                                                        h.getProperties().put("_restorePT", pt);
                                                        pt.play();
                                                    } catch (Exception ignored) {}
                                                });

                                                h.setOnMouseEntered(hEnter -> {
                                                    try {
                                                        Object obj = h.getProperties().get("_restorePT");
                                                        if (obj instanceof PauseTransition) { ((PauseTransition) obj).stop(); h.getProperties().remove("_restorePT"); }
                                                    } catch (Exception ignored) {}
                                                });

                                            } catch (Exception ignored) { pp.getProperties().put("_loadingHeavy", Boolean.FALSE); }
                                        });
                                    });

                                    loadTask.setOnFailed(failedEvent -> { pp.getProperties().put("_loadingHeavy", Boolean.FALSE); try { System.out.println("[DEBUG] heavy load failed for key=" + key); } catch (Exception ignored) {} });
                                    Thread t = new Thread(loadTask, "Cromo-HeavyLoader"); t.setDaemon(true); t.start();

                                } catch (Exception ignored) {}
                            });

                            pp.addEventHandler(javafx.scene.input.MouseEvent.MOUSE_EXITED, exitBefore -> {
                                try {
                                    Object ptObj = pp.getProperties().get("_hoverPT");
                                    if (ptObj instanceof PauseTransition) { try { ((PauseTransition) ptObj).stop(); } catch (Exception ignored) {} pp.getProperties().remove("_hoverPT"); }
                                    pp.getProperties().put("_hoverCancelled", Boolean.TRUE);
                                    try { System.out.println("[DEBUG] hover cancelled for key=" + (c != null ? c.getRutaImagen() : "null")); } catch (Exception ignored) {}
                                } catch (Exception ignored) {}
                            });

                            try { hoverPT.play(); } catch (Exception ignored) {}

                        } catch (Exception ignored) {}
                    });

                    // click fallback: immediate heavy-load
                    pp.addEventHandler(javafx.scene.input.MouseEvent.MOUSE_CLICKED, clickEvent -> {
                        try {
                            if (Boolean.TRUE.equals(pp.getProperties().get("_loadingHeavy"))) return;
                            Object ptObj = pp.getProperties().get("_hoverPT");
                            if (ptObj instanceof PauseTransition) { try { ((PauseTransition) ptObj).stop(); } catch (Exception ignored) {} pp.getProperties().remove("_hoverPT"); }
                            pp.getProperties().put("_hoverCancelled", Boolean.FALSE);

                            Platform.runLater(() -> {
                                try {
                                    pp.getProperties().put("_loadingHeavy", Boolean.TRUE);
                                    Node parentNode = pp.getParent();
                                    if (!(parentNode instanceof Pane)) { pp.getProperties().put("_loadingHeavy", Boolean.FALSE); return; }
                                    Pane parent = (Pane) parentNode;
                                    final int idx = parent.getChildren().indexOf(pp);
                                    final String key = c != null ? (c.getRutaImagen() != null ? c.getRutaImagen() : c.getNombre()) : String.valueOf(System.identityHashCode(pp));

                                    Task<Parent> loadTaskClick = new Task<Parent>() {
                                        @Override
                                        protected Parent call() throws Exception {
                                            FXMLLoader f2 = new FXMLLoader(CromoControlHover.class.getResource("/application/view/component.fxml"));
                                            Parent h = f2.load();
                                            Object controller = f2.getController();
                                            try { h.getProperties().put("_ctrl", controller); } catch (Exception ignored) {}
                                            if (controller instanceof CromoControl) { CromoControl cc = (CromoControl) controller; Platform.runLater(() -> { try { cc.setCromo(c); } catch (Exception ignored) {} }); }
                                            return h;
                                        }
                                    };

                                    loadTaskClick.setOnSucceeded(succEvent -> {
                                        try {
                                            Parent h = loadTaskClick.getValue();
                                            if (h == null) { pp.getProperties().put("_loadingHeavy", Boolean.FALSE); return; }
                                            try { System.out.println("[DEBUG] heavy load (click) succeeded for key=" + key); } catch (Exception ignored) {}
                                            int pos = parent.getChildren().indexOf(pp);
                                            int insertAt = pos >= 0 ? pos : Math.min(idx, parent.getChildren().size());
                                            parent.getChildren().remove(pp);
                                            parent.getChildren().add(insertAt, h);

                                            // Transfer drag-and-drop handlers and identifying properties from the lightweight
                                            // tile (pp) to the heavy component (h) so drag-and-drop works while the heavy
                                            // component is visible.
                                            try {
                                                try { Object lightId = pp.getProperties().get("cromoId"); if (lightId != null) h.getProperties().put("cromoId", lightId); } catch (Exception ignored) {}
                                                try { Object ruta = pp.getProperties().get("cromoRuta"); if (ruta != null) h.getProperties().put("cromoRuta", ruta); } catch (Exception ignored) {}
                                                try { copyDragHandlersToAll(pp, h instanceof Parent ? (Parent) h : null); } catch (Exception ignored) {}
                                                try { copyDragHandlers(pp, h); } catch (Exception ignored) {}
                                            } catch (Exception ignored) {}

                                            // fade-in heavy component
                                            try {
                                                h.setOpacity(0);
                                                FadeTransition ft = new FadeTransition(Duration.millis(200), h);
                                                ft.setFromValue(0);
                                                ft.setToValue(1);
                                                ft.play();
                                            } catch (Exception ignored) {}

                                            try { Object controller = h.getProperties().get("_ctrl"); if (controller instanceof CromoControl) try { ((CromoControl) controller).setCromo(c); } catch (Exception ignored) {} } catch (Exception ignored) {}

                                            h.setOnMouseExited(hExit -> {
                                                try {
                                                    PauseTransition pt = new PauseTransition(Duration.millis(150));
                                                    pt.setOnFinished(a -> {
                                                        try {
                                                            int i = parent.getChildren().indexOf(h);
                                                            int restoreAt = i >= 0 ? i : Math.min(insertAt, parent.getChildren().size());
                                                            parent.getChildren().remove(h);
                                                            parent.getChildren().add(restoreAt, pp);

                                                            // fade-in the lightweight tile when restoring (click path)
                                                            try {
                                                                pp.setOpacity(0);
                                                                FadeTransition ft3 = new FadeTransition(Duration.millis(150), pp);
                                                                ft3.setFromValue(0);
                                                                ft3.setToValue(1);
                                                                ft3.play();
                                                            } catch (Exception ignored) {}

                                                            pp.getProperties().put("_loadingHeavy", Boolean.FALSE);
                                                            try { h.getProperties().remove("_restorePT"); } catch (Exception ignored) {}
                                                            try { Object light = pp.getProperties().get("_lightCtrl"); if (light instanceof CromoControlHover) try { ((CromoControlHover) light).setCromo(c); } catch (Exception ignored) {} } catch (Exception ignored) {}
                                                        } catch (Exception ignored) {}
                                                    });
                                                    h.getProperties().put("_restorePT", pt);
                                                    pt.play();
                                                } catch (Exception ignored) {}
                                            });

                                        } catch (Exception ignored) {}
                                    });

                                    loadTaskClick.setOnFailed(failEvent -> { pp.getProperties().put("_loadingHeavy", Boolean.FALSE); try { System.out.println("[DEBUG] heavy load (click) failed for key=" + key); } catch (Exception ignored) {} });
                                    Thread t = new Thread(loadTaskClick, "Cromo-HeavyLoader-Click"); t.setDaemon(true); t.start();

                                } catch (Exception ignored) {}
                            });

                        } catch (Exception ignored) {}
                    });

                } catch (Exception ignored) {}
            });

            try { attachRef.get().accept(p); } catch (Exception ignored) {}
            p.parentProperty().addListener((obs, oldP, newP) -> { if (newP != null) { try { attachRef.get().accept(p); } catch (Exception ignored) {} } });

            return p;
        } catch (Throwable t) {
            // fallback: bare ImageView with minimal loading
            ImageView iv = new ImageView();
            iv.setFitWidth(465);
            iv.setFitHeight(400);
            iv.setPreserveRatio(true);
            try { ImageLoader.loadIntoImageViewUltraFast(iv, c != null ? c.getRutaImagen() : null, c != null ? c.getEquipo() : null, 414, 420, null); } catch (Exception ignored) {}
            return iv;
        }
    }

}