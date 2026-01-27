package application.controller;

import application.model.Coleccion;
import application.model.Cromo;
import application.model.TipoCarta;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.Group;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.geometry.Pos;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.Pane;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.scene.layout.HBox;
import javafx.scene.text.Font;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

/**
 * Controlador que gestiona la visualización de estadísticas temporales mediante un gráfico de barras.
 * <p>
 * Esta clase se encarga de segmentar la colección de cromos por años, construir las series 
 * de datos para el {@link javafx.scene.chart.BarChart} y calcular la representatividad 
 * porcentual de cada periodo respecto al total.
 * </p>
 *
 * <h2>Lógica de Visualización</h2>
 * <ul>
 * <li><b>Construcción de Series:</b> Agrupa los cromos por su atributo de año y genera los nodos visuales.</li>
 * <li><b>Ajuste de Ejes:</b> Configura dinámicamente el rango del eje Y basado en el volumen máximo de datos.</li>
 * <li><b>Etiquetado Dinámico:</b> Implementa lógica para posicionar etiquetas de porcentaje relativas a la altura de cada barra.</li>
 * </ul>
 *
 * @author Quique Alonso
 * @version 1.0
 * @see application.model.Coleccion
 * @see EstadisticaControl
 */
public class EstadisticaAnyoControl {

	/**
     * Componente visual principal para la representación de datos temporales.
     * <p>
     * Este {@link BarChart} organiza los cromos en series basadas en su año de lanzamiento. 
     * Está configurado con tipos {@code <String, Number>} para representar los años en el 
     * eje horizontal y las cantidades en el vertical.
     * </p>
     */
    @FXML
    private BarChart<String, Number> chart;

    /**
     * Eje de abscisas encargado de las categorías temporales.
     * <p>
     * Define la escala de los años como cadenas de texto, permitiendo una 
     * separación clara entre las diferentes temporadas de la colección.
     * </p>
     */
    @FXML
    private CategoryAxis xAxis;

    /**
     * Eje de ordenadas para la magnitud cuantitativa.
     * <p>
     * Escala numérica que representa el volumen total de cromos. Se ajusta 
     * dinámicamente según el valor máximo encontrado en la serie de datos.
     * </p>
     */
    @FXML
    private NumberAxis yAxis;

    /**
     * Capa de dibujo personalizada para información estadística adicional.
     * <p>
     * Este {@link Pane} se sitúa por encima del gráfico para permitir el posicionamiento 
     * absoluto de etiquetas de porcentaje. Facilita la lectura directa del peso 
     * relativo de cada año sin necesidad de consultar el eje Y.
     * </p>
     */
    @FXML
    private Pane labelsPane;

    /**
     * Contenedor de seguridad para visualización de metadatos.
     * <p>
     * Utilizado como mecanismo de <i>fallback</i> (degradación suave). Si la superposición 
     * en el {@code labelsPane} no es posible debido al redimensionamiento, estas 
     * etiquetas se muestran de forma ordenada en la base del gráfico.
     * </p>
     */
    @FXML
    private HBox bottomLabels;

    // Limits as requested
    /** * Capacidad máxima permitida para cromos de tipo estándar. 
     * <p>Representa el límite físico de la categoría "Normales" en la colección.</p>
     */
    private static final int LIMIT_NORMALES = 100;

    /** * Capacidad máxima para cromos de edición Balón de Oro (BDO). 
     * <p>Límite restrictivo debido a la alta rareza de estos ejemplares.</p>
     */
    private static final int LIMIT_BDO = 10;

    /** * Capacidad máxima para la categoría de cromos especiales. 
     * <p>Define el tope para insertos, ediciones limitadas y cartas brillantes.</p>
     */
    private static final int LIMIT_ESPECIALES = 50;

    /** * Capacidad máxima para cromos de la categoría de personal técnico. 
     * <p>Establece el límite de cartas correspondientes a entrenadores y staff.</p>
     */
    private static final int LIMIT_ENTRENADORES = 20;

    /** * Límite compuesto para la sección de favoritos.
     * <p>
     * Se calcula dinámicamente como la suma de todos los límites individuales 
     * ({@code LIMIT_NORMALES + LIMIT_BDO + LIMIT_ESPECIALES + LIMIT_ENTRENADORES}), 
     * permitiendo una vista global de los elementos destacados de cada categoría.
     * </p>
     */
    private static final int LIMIT_FAVORITOS = LIMIT_NORMALES + LIMIT_BDO + LIMIT_ESPECIALES + LIMIT_ENTRENADORES;
    /**
     * Configura el estado inicial del controlador y ajusta dinámicamente las dimensiones de la ventana.
     * <p>
     * Este método implementa una lógica de redimensionado automático mediante observadores (listeners). 
     * Dado que el tamaño de la ventana ({@link javafx.stage.Stage}) no está disponible en el momento 
     * exacto de la inicialización, se utiliza {@link javafx.application.Platform#runLater} para 
     * esperar a que el gráfico se adjunte a la jerarquía visual.
     * </p>
     *
     * <h4>Proceso de Ajuste de Ventana</h4>
     * <ul>
     * <li><b>Detección de Escena:</b> Monitorea cuando el {@code chart} se añade a una {@link javafx.scene.Scene}.</li>
     * <li><b>Detección de Stage:</b> Captura la ventana contenedora una vez que la escena es vinculada.</li>
     * <li><b>Dimensionamiento:</b> Establece un tamaño base de 700x500 píxeles y define restricciones mínimas (600x400) para evitar roturas en el diseño.</li>
     * </ul>
     *
     */
    @FXML
    public void initialize() {
        // When the chart is attached to a scene/window, reduce the Stage size so the overall window is smaller.
        Platform.runLater(() -> {
            if (chart != null) {
                chart.sceneProperty().addListener((obs, oldS, newS) -> {
                    if (newS != null) {
                        newS.windowProperty().addListener((o, oldW, newW) -> {
                            if (newW instanceof Stage) {
                                Stage s = (Stage) newW;
                                try {
                                    s.setWidth(700);   // desired width
                                    s.setHeight(500);  // desired height
                                    s.setMinWidth(600);
                                    s.setMinHeight(400);
                                } catch (Exception ignored) {}
                            }
                        });
                    }
                });
            }
        });
    }

    /**
     * Inyecta la colección de datos y dispara el proceso de renderizado del gráfico.
     * <p>
     * Este método actúa como el punto de entrada de datos para el controlador. La operación 
     * se delega al hilo de aplicación de JavaFX mediante {@link javafx.application.Platform#runLater} 
     * para asegurar que la manipulación de los nodos del gráfico sea segura y no produzca 
     * excepciones de concurrencia.
     * </p>
     *
     * <h4>Flujo de Ejecución</h4>
     * <ul>
     * <li><b>Validación:</b> Si el parámetro es {@code null}, la operación se aborta silenciosamente 
     * para evitar errores de puntero nulo en las gráficas.</li>
     * <li><b>Sincronización:</b> Se encola la llamada a {@code populateChart} en el ciclo 
     * de renderizado de JavaFX.</li>
     * </ul>
     *
     * @param coleccion Objeto {@link application.model.Coleccion} que contiene los cromos 
     * necesarios para el cálculo de estadísticas.
     * @see #populateChart(Coleccion)
     */
    public void setColeccion(Coleccion coleccion) {
        Platform.runLater(() -> populateChart(coleccion));
    }

    /**
     * Orquesta la generación integral del gráfico de barras y sus capas de información.
     * <p>
     * Este método realiza el procesamiento de datos en cuatro etapas críticas: 
     * filtrado de categorías, configuración de series, vinculación de capas de 
     * dibujo (overlay) y establecimiento de límites visuales.
     * </p>
     *
     * <h2>Lógica de Procesamiento</h2>
     * <ul>
     * <li><b>Segmentación de Datos:</b> Extrae conteos específicos para tipos {@link application.model.TipoCarta} 
     * (Normal, BDO, Especial, Entrenador) y filtra los elementos marcados como favoritos.</li>
     * <li><b>Control de Ejes:</b> Desactiva el auto-escalado del eje Y para forzar un límite 
     * estricto de 100 unidades con intervalos de 10, asegurando una visualización normalizada.</li>
     * <li><b>Gestión de Capas:</b> Vincula el tamaño de {@code labelsPane} al del gráfico 
     * mediante <i>properties binding</i> para garantizar que las etiquetas sigan al gráfico en redimensionados.</li>
     * </ul>
     *
     * <h2>Renderizado de Etiquetas</h2>
     * <p>
     * Implementa un sistema de coordenadas para transformar la posición de las barras en 
     * coordenadas locales del panel de etiquetas. Calcula los porcentajes basándose en el 
     * volumen total de la colección y genera tanto <i>tooltips</i> informativos como 
     * etiquetas de texto flotantes.
     * </p>
     *
     * <h2>Resiliencia Visual</h2>
     * <p>
     * Incluye <i>listeners</i> sobre las dimensiones del gráfico y la escena para 
     * disparar el reposicionamiento dinámico de los elementos decorativos, evitando 
     * desalineaciones cuando el usuario maximiza o restaura la ventana.
     * </p>
     *
     * @param coleccion La {@link application.model.Coleccion} fuente de los datos.
     */
    private void populateChart(Coleccion coleccion) {
        chart.getData().clear();
        if (coleccion == null) {
            return;
        }

        long countNormales = coleccion.filtrarPorTipo(TipoCarta.NORMAL).size();
        long countBdo = coleccion.filtrarPorTipo(TipoCarta.BDO).size();
        long countEspeciales = coleccion.filtrarPorTipo(TipoCarta.ESPECIAL).size();
        long countEntrenadores = coleccion.filtrarPorTipo(TipoCarta.ENTRENADOR).size();
        long countFavoritos = coleccion.getCromos().stream().filter(Cromo::isFavorito).count();

        // Prepare series (single series with five categories)
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Cromos actuales");
        series.getData().add(new XYChart.Data<>("Normales", countNormales));
        series.getData().add(new XYChart.Data<>("BDO", countBdo));
        series.getData().add(new XYChart.Data<>("Favoritos", countFavoritos));
        series.getData().add(new XYChart.Data<>("Especiales", countEspeciales));
        series.getData().add(new XYChart.Data<>("Entrenadores", countEntrenadores));

        chart.getData().add(series);

        // Ensure labelsPane covers the chart so labels are visible.
        try {
            if (labelsPane != null && chart != null) {
                labelsPane.prefWidthProperty().bind(chart.widthProperty());
                labelsPane.prefHeightProperty().bind(chart.heightProperty());
                try { System.out.println("[DEBUG] labelsPane bound to chart size: w=" + chart.getWidth() + " h=" + chart.getHeight()); } catch (Exception ignored) {}
            }
        } catch (Exception ignored) {}

        // Reposition labels based on axis/display positions whenever layout changes
        Runnable reposition = () -> {
            try {
                positionLabelsByCategory(series);
            } catch (Exception ignored) {}
        };
        chart.layoutBoundsProperty().addListener((o, oldB, newB) -> Platform.runLater(reposition));
        xAxis.widthProperty().addListener((o, oldV, newV) -> Platform.runLater(reposition));
        chart.sceneProperty().addListener((o, oldS, newS) -> { if (newS != null) Platform.runLater(reposition); });

        // If the chart's scene is not yet available (controller.setColeccion may be called
        // before the stage is shown), reposition labels once the chart is attached to a scene.
        chart.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                Platform.runLater(() -> {
                    try {
                        // ensure the overlay is visible and in front
                        try { if (labelsPane != null) { labelsPane.setVisible(true); labelsPane.toFront(); } } catch (Exception ignored) {}
                        // trigger a bounds update for all bars so listener placements run
                        for (XYChart.Data<String, Number> d : series.getData()) {
                            if (d.getNode() != null) {
                                // if we stored a label as node property, reposition it explicitly
                                Object o = d.getNode().getProperties().get("pctLabel");
                                if (o instanceof Label) {
                                    Label lab = (Label) o;
                                    try {
                                        Bounds sceneBounds = d.getNode().localToScene(d.getNode().getBoundsInLocal());
                                        Point2D localTopLeft = labelsPane.sceneToLocal(sceneBounds.getMinX(), sceneBounds.getMinY());
                                        double x = localTopLeft.getX() + sceneBounds.getWidth()/2 - lab.getWidth()/2;
                                        double y = localTopLeft.getY() + sceneBounds.getHeight() + 4;
                                        lab.relocate(x, y);
                                    } catch (Exception ignored) {}
                                }
                            }
                        }
                    } catch (Exception ignored) {}
                });
            }
        });

        // Configure axis bounds using the fixed limit 100 and tick unit 10 per user request
        try {
            yAxis.setAutoRanging(false);
            yAxis.setLowerBound(0);
            yAxis.setUpperBound(100); // fixed limit 100
            yAxis.setTickUnit(10);    // steps of 10
        } catch (Exception ignored) {
            yAxis.setAutoRanging(true);
        }

        // Ensure x-axis categories are shown in the desired order
        xAxis.setCategories(FXCollections.observableArrayList("Normales", "BDO", "Favoritos", "Especiales", "Entrenadores"));

        // Attach percentage labels and tooltips to each bar. Percentage computed relative to each
        // category's maximum capacity (limits defined above).
        // Now compute percentages relative to the total number of cromos in the collection
        long total = coleccion.getCromos() == null ? 0 : coleccion.getCromos().size();

        // clear any existing labels
        try { if (labelsPane != null) labelsPane.getChildren().clear(); } catch (Exception ignored) {}
        // clear bottom fallback labels
        try { if (bottomLabels != null) bottomLabels.getChildren().clear(); } catch (Exception ignored) {}

        for (XYChart.Data<String, Number> data : series.getData()) {
            long value = data.getYValue().longValue();
            double percent = total == 0 ? 0.0 : (value * 100.0 / total);
            String pctText = String.format("%.0f%%", Math.min(percent, 100.0));

            // create a small bottom label as a reliable fallback
            try {
                if (bottomLabels != null) {
                    Label bl = new Label(data.getXValue() + " - " + pctText);
                    bl.getStyleClass().add("bar-percentage-label");
                    bl.setFont(Font.font(12));
                    bottomLabels.getChildren().add(bl);
                }
            } catch (Exception ignored) {}

            Tooltip tooltip = new Tooltip(value + " / " + total + " (" + pctText + ")");
            data.nodeProperty().addListener((obs, oldNode, node) -> {
                if (node != null) {
                    try { installLabelForNode(node, labelFrom(pctText), tooltip, data, pctText); } catch (Exception ignored) {}
                }
            });
            // If node already exists (chart skin created bars before listener), handle it now
            if (data.getNode() != null) {
                try { installLabelForNode(data.getNode(), labelFrom(pctText), tooltip, data, pctText); } catch (Exception ignored) {}
            }
        }
    }

    /**
     * Factoría de etiquetas para la visualización de porcentajes.
     * <p>
     * Este método encapsula la creación y configuración inicial de los nodos {@link javafx.scene.control.Label} 
     * que se superponen al gráfico. Asegura que cada etiqueta reciba la clase de estilo CSS 
     * necesaria para mantener la consistencia visual en toda la interfaz.
     * </p>
     *
     * <h2>Especificaciones de Estilo</h2>
     * <ul>
     * <li><b>CSS Selector:</b> {@code .bar-percentage-label} (debe estar definido en el archivo .css vinculado al FXML).</li>
     * <li><b>Propósito:</b> Facilitar la lectura rápida del peso porcentual de la categoría sobre la barra correspondiente.</li>
     * </ul>
     *
     * @param pctText Cadena de texto formateada que representa el porcentaje (ej. "75%").
     * @return Una instancia de {@link javafx.scene.control.Label} lista para ser posicionada en el {@code labelsPane}.
     */
    private Label labelFrom(String pctText) {
        Label label = new Label(pctText);
        label.getStyleClass().add("bar-percentage-label");
        return label;
    }

    /**
     * Vincula y posiciona dinámicamente elementos informativos sobre los nodos del gráfico.
     * <p>
     * Este método realiza la integración de tres niveles de información para cada barra: 
     * un {@link javafx.scene.control.Tooltip} nativo, una {@link javafx.scene.control.Label} 
     * flotante y la lógica de seguimiento de coordenadas. 
     * </p>
     *
     * <h2>Gestión de Coordenadas y Espacio Local</h2>
     * <p>
     * Para garantizar que la etiqueta flote exactamente sobre la barra sin pertenecer a la 
     * jerarquía interna del gráfico, el método realiza una transformación de coordenadas:
     * {@code local -> scene -> local(labelsPane)}. Esto permite que las etiquetas sean 
     * independientes del scroll o zoom interno del gráfico pero mantengan su posición visual.
     * </p>
     *
     * <h2>Mecanismos de Sincronización</h2>
     * <ul>
     * <li><b>Property Binding:</b> Si no existe un panel de etiquetas dedicado, el método 
     * intenta vincularse al {@link javafx.scene.Group} o {@link javafx.scene.layout.StackPane} 
     * padre mediante propiedades de disposición.</li>
     * <li><b>Bounds Listener:</b> Se instala un observador en {@code boundsInParentProperty} 
     * para recalcular la posición de la etiqueta en tiempo real si la barra cambia de tamaño 
     * o posición debido a animaciones o redimensionado de ventana.</li>
     * <li><b>Propiedades Ad-hoc:</b> Utiliza {@code getProperties()} para almacenar referencias 
     * cruzadas entre el nodo de la barra y su etiqueta, facilitando limpiezas o actualizaciones futuras.</li>
     * </ul>
     *
     * @param node    Nodo gráfico (la barra física) generado por el Chart.
     * @param label   Instancia de la etiqueta creada por {@link #labelFrom(String)}.
     * @param tooltip Información emergente detallada.
     * @param data    Referencia a los datos originales para identificar la categoría.
     * @param pctText Valor porcentual para el registro de depuración.
     */
    private void installLabelForNode(javafx.scene.Node node, Label label, Tooltip tooltip, XYChart.Data<String, Number> data, String pctText) {
        try {
            Tooltip.install(node, tooltip);
            if (labelsPane != null) {
                labelsPane.getChildren().add(label);
                // mark category on the label so we can reposition by axis later
                try { label.getProperties().put("category", data.getXValue()); } catch (Exception ignored) {}

                try { label.applyCss(); label.layout(); } catch (Exception ignored) {}
                label.setManaged(false);
                try { node.getProperties().put("pctLabel", label); } catch (Exception ignored) {}
                try { label.toFront(); } catch (Exception ignored) {}
                try { System.out.println("[DEBUG] added pct label '" + pctText + "' for category=" + data.getXValue()); } catch (Exception ignored) {}

                ChangeListener<Bounds> boundsListener = (o, oldB, newB) -> {
                    if (newB == null) return;
                    Platform.runLater(() -> {
                        try {
                            Bounds sceneBounds = node.localToScene(node.getBoundsInLocal());
                            Point2D localTopLeft = labelsPane.sceneToLocal(sceneBounds.getMinX(), sceneBounds.getMinY());
                            double x = localTopLeft.getX() + sceneBounds.getWidth() / 2 - label.getWidth() / 2;
                            double y = localTopLeft.getY() + sceneBounds.getHeight() + 4;
                            label.relocate(x, y);
                        } catch (Exception ignored) {}
                    });
                };
                node.boundsInParentProperty().addListener(boundsListener);
                Platform.runLater(() -> {
                    try {
                        Bounds sceneBounds = node.localToScene(node.getBoundsInLocal());
                        Point2D localTopLeft = labelsPane.sceneToLocal(sceneBounds.getMinX(), sceneBounds.getMinY());
                        double x = localTopLeft.getX() + sceneBounds.getWidth() / 2 - label.getWidth() / 2;
                        double y = localTopLeft.getY() + sceneBounds.getHeight() + 4;
                        label.relocate(x, y);
                    } catch (Exception ignored) {}
                });
            } else {
                if (node.getParent() instanceof Group) {
                    ((Group) node.getParent()).getChildren().add(label);
                    label.layoutXProperty().bind(node.layoutXProperty().add(node.getBoundsInParent().getWidth()/2).subtract(label.widthProperty().divide(2)));
                    label.layoutYProperty().bind(node.layoutYProperty().add(node.getBoundsInParent().getHeight()).add(4));
                } else if (node.getParent() instanceof StackPane) {
                    ((StackPane) node.getParent()).getChildren().add(label);
                    StackPane.setAlignment(label, Pos.BOTTOM_CENTER);
                }
            }
        } catch (Exception ignored) {}
    }

    /**
     * Fuerza el recálculo geométrico y la reubicación de todas las etiquetas de porcentaje.
     * <p>
     * Este método es esencial para mantener la integridad visual del componente. Dado que las 
     * etiquetas residen en un {@link javafx.scene.layout.Pane} independiente ({@code labelsPane}), 
     * no se mueven automáticamente con las barras del gráfico. Este método sincroniza 
     * ambas capas traduciendo las coordenadas de cada barra al espacio local del panel superior.
     * </p>
     *
     * <h4>Escenarios de Uso</h4>
     * <ul>
     * <li><b>Redimensionado:</b> Cuando el usuario cambia el tamaño de la ventana y el gráfico se expande.</li>
     * <li><b>Actualización Manual:</b> Tras cambios en los datos que no disparan automáticamente un layout completo.</li>
     * <li><b>Cambios de Vista:</b> Al volver a la pestaña de estadísticas desde otra sección de la aplicación.</li>
     * </ul>
     *
     * <h4>Implementación Técnica</h4>
     * <p>
     * Utiliza {@link javafx.application.Platform#runLater} para asegurar que el cálculo se realice 
     * después de que JavaFX haya finalizado el ciclo de layout actual. Recupera las etiquetas 
     * mediante la propiedad {@code "pctLabel"} almacenada previamente en los nodos de las barras, 
     * evitando la necesidad de búsquedas costosas en la jerarquía de nodos.
     * </p>
     */
    public void repositionLabels() {
        Platform.runLater(() -> {
            try {
                if (chart == null || labelsPane == null) return;
                if (chart.getData() == null || chart.getData().isEmpty()) return;
                XYChart.Series<String, Number> series = chart.getData().get(0);
                for (XYChart.Data<String, Number> data : series.getData()) {
                    try {
                        javafx.scene.Node bar = data.getNode();
                        Object o = bar == null ? null : bar.getProperties().get("pctLabel");
                        if (o instanceof Label) {
                            Label lab = (Label) o;
                            Bounds sceneBounds = bar.localToScene(bar.getBoundsInLocal());
                            Point2D localTopLeft = labelsPane.sceneToLocal(sceneBounds.getMinX(), sceneBounds.getMinY());
                            double x = localTopLeft.getX() + sceneBounds.getWidth() / 2 - lab.getWidth() / 2;
                            double y = localTopLeft.getY() + sceneBounds.getHeight() + 4;
                            lab.relocate(x, y);
                        }
                    } catch (Exception ignored) {}
                }
            } catch (Exception ignored) {}
        });
    }

    /**
     * Realiza un posicionamiento alternativo de las etiquetas utilizando las coordenadas del eje categórico.
     * <p>
     * Este método actúa como un sistema de redundancia cuando los nodos físicos de las barras 
     * no están disponibles o sus límites (bounds) no son precisos. En lugar de basarse en la barra, 
     * utiliza la posición de visualización de la categoría en el {@link javafx.scene.chart.CategoryAxis}.
     * </p>
     *
     * <h2>Lógica de Referencia Espacial</h2>
     * <ul>
     * <li><b>Detección del Fondo:</b> Localiza el {@code .chart-plot-background} mediante selectores CSS 
     * para determinar el límite inferior exacto del área de dibujo.</li>
     * <li><b>Cálculo por Eje:</b> Obtiene la coordenada X mediante {@code getDisplayPosition(cat)}, 
     * garantizando que la etiqueta esté centrada con la marca del eje correspondiente.</li>
     * <li><b>Búsqueda de Nodos:</b> Implementa una estrategia de búsqueda doble; primero intenta 
     * recuperar la etiqueta desde las propiedades del nodo de la barra y, si falla, realiza una 
     * búsqueda por propiedad de categoría dentro del panel de etiquetas.</li>
     * </ul>
     *
     * <h2>Seguridad de Layout</h2>
     * <p>
     * Si no es posible determinar los límites del área de trazado, el método aplica un 
     * desplazamiento fijo desde la base del panel ({@code getHeight() - 20}) para evitar que 
     * las etiquetas queden fuera de la vista del usuario.
     * </p>
     *
     * @param series La serie de datos activa cuyas categorías definen la posición horizontal.
     */
    private void positionLabelsByCategory(XYChart.Series<String, Number> series) {
        try {
            if (chart == null || labelsPane == null || series == null) return;
            javafx.scene.Node plot = chart.lookup(".chart-plot-background");
            if (plot == null) plot = chart.lookup(".plot-background");
            Bounds plotSceneBounds = null;
            if (plot != null) {
                plotSceneBounds = plot.localToScene(plot.getBoundsInLocal());
            }

            for (XYChart.Data<String, Number> d : series.getData()) {
                try {
                    String cat = d.getXValue();
                    double axisX = xAxis.getDisplayPosition(cat);
                    Point2D axisScene = xAxis.localToScene(axisX, 0);
                    Point2D paneLocal = labelsPane.sceneToLocal(axisScene);

                    double y = 0;
                    if (plotSceneBounds != null) {
                        Point2D p = labelsPane.sceneToLocal(plotSceneBounds.getMinX(), plotSceneBounds.getMaxY());
                        y = p.getY() + 4;
                    } else {
                        // fallback: place near bottom of chart area
                        y = labelsPane.getHeight() - 20;
                    }

                    // find label: first try stored on bar node
                    javafx.scene.Node bar = d.getNode();
                    Label lab = null;
                    if (bar != null) {
                        Object o = bar.getProperties().get("pctLabel");
                        if (o instanceof Label) lab = (Label) o;
                    }
                    if (lab == null) {
                        // search labelsPane children by category property
                        for (javafx.scene.Node n : labelsPane.getChildren()) {
                            if (n instanceof Label) {
                                Object c = n.getProperties().get("category");
                                if (c != null && c.equals(cat)) { lab = (Label) n; break; }
                            }
                        }
                    }
                    if (lab != null) {
                        try { lab.applyCss(); lab.layout(); } catch (Exception ignored) {}
                        double lx = paneLocal.getX() - lab.getWidth() / 2;
                        lab.relocate(lx, y);
                    }
                } catch (Exception ignored) {}
            }
        } catch (Exception ignored) {}
    }
}
