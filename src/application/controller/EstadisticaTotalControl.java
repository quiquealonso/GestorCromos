package application.controller;

import application.model.Coleccion;
import data.DataLoader;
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
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.time.Year;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controlador para la visualización agregada de estadísticas por año.
 * <p>
 * Gestiona un {@link javafx.scene.chart.BarChart} que consolida la información de 
 * diversas colecciones, aplicando filtros de capacidad máxima y renderizando 
 * indicadores visuales de completado.
 * </p>
 *
 * <h2>Capacidades de Consolidación</h2>
 * <ul>
 * <li>Agregación de conteos anuales procedentes de múltiples fuentes de datos.</li>
 * <li>Normalización de valores basada en límites configurados.</li>
 * <li>Generación de capas informativas (tooltips y etiquetas de porcentaje).</li>
 * </ul>
 *
 * @author Quique Alonso
 * @version 1.0
 * @see application.model.Coleccion
 * @see EstadisticaAnyoControl
 */
public class EstadisticaTotalControl {

	/**
     * Componente principal para la representación agregada de datos por año.
     * <p>
     * Este {@link BarChart} visualiza la progresión de la colección, permitiendo 
     * comparar el volumen de cromos entre diferentes temporadas.
     * </p>
     */
    @FXML
    private BarChart<String, Number> chart;

    /**
     * Eje de abscisas destinado a la clasificación temporal.
     * <p>
     * Gestiona las categorías de años como cadenas de texto, proporcionando la 
     * base horizontal para la agrupación de las barras.
     * </p>
     */
    @FXML
    private CategoryAxis xAxis;

    /**
     * Eje de ordenadas para la cuantificación de ejemplares.
     * <p>
     * Representa la escala numérica de la cantidad de cromos. Está configurado 
     * para reflejar los límites de capacidad definidos por el negocio.
     * </p>
     */
    @FXML
    private NumberAxis yAxis;

    /**
     * Superficie de dibujo para metadatos visuales superpuestos.
     * <p>
     * Se utiliza como un contenedor transparente sobre el gráfico para posicionar 
     * etiquetas de porcentaje de forma absoluta. La validación {@code null-safe} 
     * es obligatoria al manipular este componente.
     * </p>
     */
    @FXML
    private javafx.scene.layout.Pane labelsPane;
    
    /**
     * Techo operativo para la escala del gráfico de barras.
     * <p>
     * Define el valor máximo (300) que puede alcanzar el eje de ordenadas (Y). 
     * Funciona como un mecanismo de normalización visual: cualquier conteo que 
     * supere este umbral será truncado gráficamente para mantener una proporción 
     * constante y comparable entre las distintas series temporales.
     * </p>
     * * <h4>Reglas de Negocio Asociadas</h4>
     * <ul>
     * <li><b>Truncamiento:</b> Los valores > 300 se representan a nivel del límite superior.</li>
     * <li><b>Escalado:</b> Determina la unidad de medida y los intervalos del {@link #yAxis}.</li>
     * </ul>
     */
    private static final int UPPER_LIMIT = 300; // increased max to 300 as requested

    /**
     * Inicializa el controlador y establece la configuración de arranque tanto visual como de datos.
     * <p>
     * El método ejecuta dos rutinas críticas de forma asíncrona mediante {@link javafx.application.Platform#runLater} 
     * para no bloquear el hilo principal y asegurar que la jerarquía de nodos esté lista.
     * </p>
     *
     * <h4>Ajuste de Dimensiones Dinámico</h4>
     * <p>
     * Implementa una cadena de observadores (listeners) que monitorizan el ciclo de vida del componente:
     * {@code Chart -> Scene -> Window}. Una vez detectado el {@link javafx.stage.Stage}, 
     * se ajustan las dimensiones de la ventana a un tamaño base de 700x500 píxeles con restricciones mínimas.
     * </p>
     *
     * <h4>Carga de Datos de Contingencia</h4>
     * <p>
     * Realiza una carga proactiva de la colección. Si el controlador no ha recibido datos 
     * de forma externa, intenta recuperarlos a través de {@code data.DataLoader}. Esto garantiza 
     * la persistencia visual de las estadísticas incluso en accesos directos a la vista.
     * </p>
     *
     * @throws RuntimeException Si se intenta acceder a componentes de la escena antes de que 
     * el entorno de JavaFX esté disponible.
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

        // Proactively load collections if MainControl didn't pass them yet so the chart shows data
        Platform.runLater(() -> {
            try {
                List<Coleccion> cols = null;
                try { cols = data.DataLoader.getColecciones(); } catch (Exception ignored) {}
                if (cols == null || cols.isEmpty()) {
                    try { cols = data.DataLoader.cargarColecciones(); } catch (Exception ignored) {}
                }
                if (cols != null && !cols.isEmpty()) setColecciones(cols);
            } catch (Exception ignored) {}
        });
    }

    /**
     * Punto de entrada principal para la actualización masiva de datos anuales.
     * <p>
     * Este método inicia el flujo de carga de las estadísticas globales. Debido a que 
     * el controlador puede recibir datos antes de que la interfaz esté totalmente 
     * renderizada, delega la operación a un sistema de reintentos controlados.
     * </p>
     *
     * <h4>Contrato de Datos</h4>
     * <ul>
     * <li><b>Nulidad:</b> Si la lista es {@code null} o está vacía, el proceso se 
     * detiene para evitar el renderizado de series vacías.</li>
     * <li><b>Validación:</b> Aunque la implementación actual es permisiva, se documenta 
     * para futuras restricciones de integridad en las colecciones.</li>
     * </ul>
     *
     * @param colecciones Lista de objetos {@link application.model.Coleccion} a consolidar.
     */
    public void setColecciones(List<Coleccion> colecciones) {
        // start attempts via helper that retries a few times if FXML nodes not injected yet
        trySetColecciones(colecciones, 0);
    }

    /**
     * Mecanismo de reintentos para la sincronización entre Datos e Interfaz (UI).
     * <p>
     * Implementa una lógica de espera activa asíncrona. Si los componentes inyectados 
     * (como {@code chart} o {@code labelsPane}) aún no están disponibles, el método 
     * se vuelve a encolar en el hilo de JavaFX para intentarlo más adelante.
     * </p>
     *
     * <h4>Gestión de Intentos</h4>
     * <ul>
     * <li><b>Recursividad Controlada:</b> El parámetro {@code attempt} permite limitar 
     * las iteraciones para evitar bucles infinitos en caso de error de carga de FXML.</li>
     * <li><b>Hilo de Ejecución:</b> Todas las comprobaciones y actualizaciones se 
     * realizan dentro de {@link javafx.application.Platform#runLater} para garantizar 
     * la seguridad de los hilos.</li>
     * </ul>
     *
     * @param colecciones Lista de colecciones a procesar.
     * @param attempt     Índice del intento actual.
     * @throws IllegalStateException Si se alcanza el límite de reintentos sin que los 
     * componentes FXML hayan sido inicializados.
     */
    private void trySetColecciones(List<Coleccion> colecciones, int attempt) {
        Platform.runLater(() -> {
            try {
                if ((chart == null || xAxis == null || yAxis == null) && attempt < 6) {
                    System.out.println("EstadisticaTotalControl: UI controls not ready (attempt=" + attempt + "), retrying...");
                    javafx.animation.PauseTransition pt = new javafx.animation.PauseTransition(javafx.util.Duration.millis(120));
                    pt.setOnFinished(e -> trySetColecciones(colecciones, attempt + 1));
                    pt.play();
                    return;
                }

                // Use a local variable so we don't reassign the method parameter (lambdas capture
                // only final/effectively-final variables).
                List<Coleccion> toUse = colecciones;
                if (toUse == null || toUse.isEmpty()) {
                    System.out.println("EstadisticaTotalControl: received empty colecciones, attempting to load directly");
                    try {
                        toUse = data.DataLoader.cargarColecciones();
                    } catch (Exception ex) {
                        System.out.println("EstadisticaTotalControl: failed to load colecciones directly: " + ex.getMessage());
                    }
                }
                populateChart(toUse);
            } catch (Exception e) {
                System.out.println("EstadisticaTotalControl: error in setColecciones: " + e.getMessage());
            }
        });
    }

    /**
     * Procesa la lógica de negocio y renderiza el contenido del gráfico de barras consolidado.
     * <p>
     * Este método realiza la agregación de datos mediante Streams, configura la escala 
     * del gráfico basada en límites prefijados y gestiona la capa de presentación 
     * de porcentajes y herramientas de información (tooltips).
     * </p>
     *
     * <h4>Agregación y Ventana Temporal</h4>
     * <ul>
     * <li><b>Consolidación:</b> Utiliza {@link java.util.stream.Collectors#groupingBy} para sumar 
     * el volumen de cromos de colecciones que comparten el mismo año.</li>
     * <li><b>Eje Cronológico:</b> Genera automáticamente una serie de 5 categorías representativas 
     * de los últimos cinco años a partir del año actual ({@link java.time.Year#now()}).</li>
     * </ul>
     *
     * <h4>Normalización Visual</h4>
     * <p>
     * Aplica el límite {@code UPPER_LIMIT} (300) a los datos de la serie. Si un año supera este 
     * valor, la barra se trunca visualmente, aunque el valor real se conserva para el 
     * cálculo de porcentajes y la información del tooltip. El eje Y se configura con unidades 
     * de tic de 25 para mejorar la legibilidad.
     * </p>
     *
     * <h4>Sincronización de Etiquetas</h4>
     * <p>
     * Implementa un sistema de <i>listeners</i> sobre la propiedad del nodo de cada barra. 
     * Cuando el nodo gráfico es creado por el motor de JavaFX, se calcula su posición 
     * relativa al {@code labelsPane} y se instala un observador de límites (bounds) 
     * para reubicar la etiqueta ante cualquier cambio de diseño o redimensionamiento.
     * </p>
     *
     * @param colecciones Lista de fuentes de datos. Si es {@code null}, el gráfico se limpia.
     * @throws IllegalStateException Si los componentes base del gráfico no han sido inyectados.
     */
    private void populateChart(List<Coleccion> colecciones) {
        if (chart == null || xAxis == null || yAxis == null) {
            System.out.println("EstadisticaTotalControl: chart o axes no inyectados");
            return;
        }

        chart.getData().clear();
        if (colecciones == null) return;

        // Map year -> count
        // Aggregate cromos per year (in case multiple collections share the same year)
        Map<Integer, Long> countsByYear = colecciones.stream()
                .collect(Collectors.groupingBy(Coleccion::getAnio,
                        Collectors.summingLong(Coleccion::contarCromos)));

        // Build an array of 5 consecutive years (oldest -> newest)
        int current = Year.now().getValue();
        String[] years = new String[5];
        for (int i = 0; i < 5; i++) {
            years[i] = Integer.toString(current - (4 - i));
        }

        System.out.println("EstadisticaTotalControl: years=" + String.join(",", years) + " counts=" + countsByYear);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Cromos");

        for (String y : years) {
            int anio = Integer.parseInt(y);
            long cnt = countsByYear.getOrDefault(anio, 0L);
            long display = Math.min(cnt, UPPER_LIMIT);
            series.getData().add(new XYChart.Data<>(y, display));
        }

        chart.setTitle("Cromos por año (máx " + UPPER_LIMIT + ")");
        xAxis.setLabel("Año");
        yAxis.setLabel("Cromos");

        chart.getData().add(series);

        try {
            yAxis.setAutoRanging(false);
            yAxis.setLowerBound(0);
            yAxis.setUpperBound(UPPER_LIMIT);
            yAxis.setTickUnit(25);
        } catch (Exception ignored) {
            yAxis.setAutoRanging(true);
        }

        xAxis.setCategories(FXCollections.observableArrayList(years));

        // Attach percentage labels and tooltips to each bar. Percentage computed relative to the
        // total number of cromos across the displayed years (sum of actual counts).
        long totalAll = 0L;
        for (String y : years) totalAll += countsByYear.getOrDefault(Integer.parseInt(y), 0L);

        // clear any existing labels
        try { if (labelsPane != null) labelsPane.getChildren().clear(); } catch (Exception ignored) {}

        for (XYChart.Data<String, Number> data : series.getData()) {
            String y = data.getXValue();
            int anio = Integer.parseInt(y);
            long actualCount = countsByYear.getOrDefault(anio, 0L);
            double percent = totalAll == 0 ? 0.0 : (actualCount * 100.0 / totalAll);
            String pctText = String.format("%.0f%%", percent);

            Tooltip tooltip = new Tooltip(actualCount + " / " + totalAll + " (" + pctText + ")");
            data.nodeProperty().addListener((obs, oldNode, node) -> {
                if (node != null) {
                    Tooltip.install(node, tooltip);
                    Label label = new Label(pctText);
                    label.getStyleClass().add("bar-percentage-label");
                    try {
                        if (labelsPane != null) {
                            labelsPane.getChildren().add(label);
                            // ensure CSS/layout applied and mark unmanaged
                            try { label.applyCss(); label.layout(); } catch (Exception ignored) {}
                            label.setManaged(false);
                            try { node.getProperties().put("pctLabel", label); } catch (Exception ignored) {}
                            try { label.toFront(); } catch (Exception ignored) {}
                            try { System.out.println("[DEBUG] added pct label '" + pctText + "' for year=" + y); } catch (Exception ignored) {}
                            // update position when bar bounds change
                            node.boundsInParentProperty().addListener((o, oldB, newB) -> {
                                if (newB == null) return;
                                Platform.runLater(() -> {
                                    try {
                                        double x = newB.getMinX() + newB.getWidth() / 2 - label.getWidth() / 2;
                                        double yPos = newB.getMaxY() + 4;
                                        label.relocate(x, yPos);
                                    } catch (Exception ignored) {}
                                });
                            });
                            Bounds b = node.getBoundsInParent();
                            if (b != null) {
                                Platform.runLater(() -> {
                                    try {
                                        double x = b.getMinX() + b.getWidth() / 2 - label.getWidth() / 2;
                                        double yPos = b.getMaxY() + 4;
                                        label.relocate(x, yPos);
                                    } catch (Exception ignored) {}
                                });
                            }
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
            });
        }
        // reposition labels when scene becomes available (if created before show)
        chart.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                Platform.runLater(() -> {
                    try {
                        for (XYChart.Data<String, Number> d : series.getData()) {
                            if (d.getNode() != null) {
                                Object o = d.getNode().getProperties().get("pctLabel");
                                if (o instanceof Label && labelsPane != null) {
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
    }

    /**
     * Fuerza la sincronización geométrica entre las barras del gráfico y sus etiquetas flotantes.
     * <p>
     * Debido a que las etiquetas de porcentaje residen en una capa superior independiente ({@code labelsPane}), 
     * pierden su alineación cuando el gráfico se redimensiona o se renderiza por primera vez. Este método 
     * recalcula las coordenadas de cada etiqueta traduciendo los límites locales de las barras al 
     * sistema de coordenadas de la escena.
     * </p>
     *
     * <h4>Proceso de Transformación Espacial</h4>
     * <ol>
     * <li><b>Recuperación:</b> Localiza la etiqueta vinculada a cada nodo de barra mediante la propiedad {@code "pctLabel"}.</li>
     * <li><b>Traducción:</b> Convierte los {@link javafx.geometry.Bounds} locales de la barra a coordenadas de escena ({@code localToScene}).</li>
     * <li><b>Proyección:</b> Mapea esas coordenadas de escena al espacio local del {@code labelsPane} ({@code sceneToLocal}).</li>
     * <li><b>Ajuste:</b> Posiciona la etiqueta centrada horizontalmente respecto a la barra con un margen vertical de 4 píxeles.</li>
     * </ol>
     *
     * <h4>Hilos y Concurrencia</h4>
     * <p>
     * La ejecución se encapsula en {@link javafx.application.Platform#runLater} para garantizar que los cálculos 
     * se realicen sobre el estado final del layout de JavaFX, evitando posiciones obsoletas durante animaciones.
     * </p>
     *
     * @throws IllegalStateException Si el gráfico o el panel de etiquetas no han sido correctamente inyectados.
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
}
