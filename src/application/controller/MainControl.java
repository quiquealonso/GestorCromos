package application.controller;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.Objects;

import application.model.Coleccion;
import application.model.Cromo;
import application.model.TipoCarta;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.CustomMenuItem;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.TextArea;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.control.Tooltip;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.image.ImageView;
import javafx.scene.control.Accordion;
import javafx.scene.Parent;
import javafx.stage.Window;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Pane;

/**
 * Controlador principal de la aplicación GestorCromos.
 *
 * Gestiona la carga e interacción de colecciones, la renderización de
 * cromos en la vista principal, el manejo de menús y temas, y la apertura
 * de ventanas de estadística. Contiene los campos inyectados desde FXML
 * y la lógica para evitar condiciones de carrera durante la carga asíncrona
 * de colecciones.
 */
public class MainControl {

    // -- FXML fields (kept as in original FXML) --

    /** Elemento de menú que agrupa las acciones de estadística. */
    @FXML private Menu menuEstadistica;

    /** Barra de menú principal de la aplicación. */
    @FXML private MenuBar menuBar;

    /** Elemento de menú personalizado que abre la estadística anual. */
    @FXML private CustomMenuItem estadisticaAnualItem;

    /** Label asociado al item de estadística anual (usado para tooltips/hover). */
    @FXML private Label lblEstadisticaAnualItem;

    /** Item de menú que abre la estadística total. */
    @FXML private MenuItem estadisticaTotal;

    /** Radio item para seleccionar el tema claro. */
    @FXML private RadioMenuItem themeLight;

    /** Radio item para seleccionar el tema oscuro. */
    @FXML private RadioMenuItem themeDark;

    /** Radio item para seleccionar el tema Dracula. */
    @FXML private RadioMenuItem themeDracula;

    /** Item de menú para ampliar la ventana principal. */
    @FXML private MenuItem ampliarPantallaItem;

    /** Item de menú para restaurar/minimizar la ventana principal. */
    @FXML private MenuItem minimizarPantallaItem;

    /** TitledPane para el año 2025 en el panel izquierdo. */
    @FXML private TitledPane dosveinticinco;
    /** TitledPane para el año 2024 en el panel izquierdo. */
    @FXML private TitledPane dosveinticuatro;
    /** TitledPane para el año 2023 en el panel izquierdo. */
    @FXML private TitledPane dosveintitres;
    /** TitledPane para el año 2022 en el panel izquierdo. */
    @FXML private TitledPane dosveintidos;
    /** TitledPane para el año 2020 en el panel izquierdo. */
    @FXML private TitledPane dosveinte;
    /** TitledPane para el año 2021 en el panel izquierdo. */
    @FXML private TitledPane dosventiuno;
    /** TitledPane para el año 2019 en el panel izquierdo. */
    @FXML private TitledPane dosdiecinueve;
    /** TitledPane para el año 2018 en el panel izquierdo. */
    @FXML private TitledPane dosdieciocho;
    /** TitledPane para el año 2017 en el panel izquierdo. */
    @FXML private TitledPane dosdiecisiete;
    /** TitledPane para el año 2016 en el panel izquierdo. */
    @FXML private TitledPane dosdieciseis;

    /** Panel donde se insertan los tiles (cromos). */
    @FXML private FlowPane Content;

    /** ScrollPane que contiene el área principal de contenido. */
    @FXML private javafx.scene.control.ScrollPane scrollPane;

    /** ComboBox para filtrar por equipo. */
    @FXML private ComboBox<String> comboEquipo;

    /** SplitPane principal de la ventana. */
    @FXML private javafx.scene.control.SplitPane mainSplit;

    /** Caja superior (barra) del layout. */
    @FXML private VBox topBox;

    /** Caja inferior (footer) del layout. */
    @FXML private HBox footerBox;

    /** Barra de progreso usada durante la carga y renderizado. */
    @FXML private ProgressBar progressBar;

    /** Indicador circular de actividad (spinner). */
    @FXML private ProgressIndicator spinner;

    /** Label que muestra mensajes de progreso. */
    @FXML private Label progressLabel;

    /** Label que muestra el nombre de la colección actualmente seleccionada. */
    @FXML private Label lblColeccion;

    /** Label de bienvenida mostrado al inicio. */
    @FXML private Label lblBienvenida;

    // some type/category labels (declare generically so FXML injection works)
    /** Etiqueta BDO para 2020. */
    @FXML private Label bdo20, bdo21, bdo22, bdo23, bdo24, bdo25;
    /** Etiquetas Entrenador por año. */
    @FXML private Label entrenador20, entrenador21, entrenador22, entrenador23, entrenador24, entrenador25;
    /** Etiquetas Especial por año. */
    @FXML private Label especial20, especial21, especial22, especial23, especial24, especial25;
    /** Etiquetas Normal por año. */
    @FXML private Label normal20, normal21, normal22, normal23, normal24, normal25;
    /** Etiquetas Favorito por año. */
    @FXML private Label favorito20, favorito21, favorito22, favorito23, favorito24, favoritos25;

    // state
    /** Colecciones cargadas en memoria; puede ser null hasta cargarlas. */
    private List<Coleccion> colecciones = null;

    /** Año actualmente mostrado en la UI (null si no hay selección). */
    private Integer currentYearDisplayed = null;

    /** Filtro de tipo actualmente activo (NORMAL, BDO, etc.). */
    private TipoCarta currentFiltro = null;

    /** Indicador de si sólo se muestran favoritos. */
    private boolean currentFavoritosOnly = false;

    /** Equipo seleccionado actualmente en el filtro (puede ser null). */
    private volatile String currentTeamSelected = null;

    /** Ruta/archivo de tema CSS actualmente aplicado; puede ser null. */
    private String currentThemeFile = null;

    /** Indica si la carga de colecciones está en curso (evita cargas concurrentes). */
    private volatile boolean collectionsLoading = false;

    /** Etiqueta de tipo actualmente seleccionada visualmente en el acordeón. */
    private Label selectedTypeLabel = null;

    /** Cache para evitar repoblar equipos para el mismo año repetidamente. */
    private final java.util.Map<Integer, Boolean> teamsPopulated = new java.util.concurrent.ConcurrentHashMap<>();

    /** Mapa que recuerda la selección de equipo por año para persistir filtros por año. */
    private final java.util.Map<Integer, String> teamSelectionPerYear = new java.util.concurrent.ConcurrentHashMap<>();

    /** Evita manejar eventos del combo mientras se actualizan programáticamente. */
    private volatile boolean suppressComboEvents = false;

    /** Lock para serializar el inicio de la carga de colecciones. */
    private final Object collectionsLock = new Object();

    /** Callbacks pendientes que deben ejecutarse cuando las colecciones estén listas. */
    private final List<Runnable> pendingLoadCallbacks = new ArrayList<>();

    /** Generación de render actual para evitar batches concurrentes. */
    private volatile long renderGeneration = 0L;

    /** Marca temporal de cuándo se mostró el spinner por última vez (ms). */
    private volatile long spinnerShownAt = 0L;

    /** Duración mínima que debe mostrarse el spinner (ms). */
    private static final long MIN_SPINNER_MS = 6000L; // 6 seconds

    /** Helper para garantizar que el spinner permanezca visible el tiempo mínimo. */
    private PauseTransition spinnerHold = null;

    /** Indica si se programó ocultar el spinner mientras se mantenía la retención. */
    private volatile boolean spinnerHidePending = false;

    /** Nodo origen para operaciones de drag-and-drop. */
    private Node dragSourceNode = null;

    /** Id de la fuente de arrastre usada en DnD. */
    private String dragSourceId = null;

    /** Constructor por defecto. */
    public MainControl() {
        // default constructor
    }

    /**
     * Inicializador del controlador invocado por la carga del FXML.
     *
     * Configura listeners, estados iniciales de controles y comportamientos
     * por defecto (como tooltips, bindings y estilos). Se ejecuta automáticamente
     * después de cargar el fichero FXML.
     *
     */
    @FXML
    public void initialize() {
        // basic safe initialization
        if (Content != null) Content.getChildren().clear();
        if (lblColeccion != null) lblColeccion.setText("");
        // estadisticaAnual (per-year) is disabled until the user opens a collection
        if (estadisticaAnualItem != null) estadisticaAnualItem.setDisable(true);

        // Ensure the team filter combobox is visible and wired
        try {
            if (comboEquipo != null) {
                // Keep the combo hidden at startup; it will be shown when a collection is opened
                comboEquipo.setVisible(false);
                comboEquipo.setPromptText("Filtrar por equipo");
                comboEquipo.setOnAction(ev -> {
                    try {
                        if (suppressComboEvents) return; // ignore programmatic changes
                        String sel = comboEquipo.getValue();
                        System.out.println("[DEBUG] combo action: sel='" + sel + "' currentTeamSelected='" + currentTeamSelected + "' currentYearDisplayed=" + currentYearDisplayed);
                        // If collections are already loaded and the requested year is present, render immediately
                        if (currentYearDisplayed != null && colecciones != null && !colecciones.isEmpty()) {
                            Optional<Coleccion> opt = colecciones.stream().filter(c -> c.getAnio() == currentYearDisplayed).findFirst();
                            if (opt.isPresent()) {
                                currentTeamSelected = sel;
                                try { teamSelectionPerYear.put(currentYearDisplayed, sel); } catch (Exception ignored) {}
                                Coleccion col = opt.get();
                                // render directly on FX thread (do not show spinner for combo changes)
                                Platform.runLater(() -> renderCollection(col, currentFiltro, currentFavoritosOnly, false));
                                return;
                            }
                        }

                        // Fallback: delegate to mostrarCromosDeColeccion which will ensure collections are loaded then render
                        if (currentYearDisplayed != null) {
                            mostrarCromosDeColeccion(currentYearDisplayed, currentFiltro, currentFavoritosOnly, sel);
                        } else {
                            // no collection active: just update and persist for future
                            currentTeamSelected = sel;
                            try { teamSelectionPerYear.putIfAbsent(currentYearDisplayed, sel); } catch (Exception ignored) {}
                        }
                    } catch (Exception ignored) {}
                });
            }
        } catch (Exception ignored) {}

        // Ensure progressBar participates in layout and can expand to available space
        try {
            if (progressBar != null) {
                progressBar.setManaged(true);
                progressBar.setPrefWidth(Double.MAX_VALUE);
            }
        } catch (Exception ignored) {}

        // bind all labels inside the left accordion so clicks trigger collection loading
        try {
            Platform.runLater(() -> {
                bindAllAccordionLabels();
                // fallback: also attempt to bind known label ids via scene lookup (helps when nodes not yet attached)
                bindKnownLabels();
                // bind titled pane headers (so clicking the year header loads the collection)
                bindTitledPane(dosveinticinco);
                bindTitledPane(dosveinticuatro);
                bindTitledPane(dosveintitres);
                bindTitledPane(dosveintidos);
                bindTitledPane(dosveinte);
                bindTitledPane(dosventiuno);
                bindTitledPane(dosdiecinueve);
                bindTitledPane(dosdieciocho);
                bindTitledPane(dosdiecisiete);
                bindTitledPane(dosdieciseis);
                // attach listener to the left Accordion so collapsing all panes clears cromos
                attachAccordionListener();
                // setup maximize/restore menu enabled state once scene/window available
                try { setupWindowMenuState(); } catch (Exception ignored) {}
             });
        } catch (Exception ignored) {}

        // show initial welcome message if label is present
        try {
            if (lblBienvenida != null) {
                lblBienvenida.setText("Bienvenido al gestor de cromos, pulsa una coleccion para continuar");
                lblBienvenida.setVisible(true);
                lblBienvenida.setOpacity(0);
                try {
                    FadeTransition ft = new FadeTransition(Duration.millis(600), lblBienvenida);
                    ft.setFromValue(0);
                    ft.setToValue(1);
                    ft.play();
                } catch (Exception ignored) {}

                // auto-hide after 10 seconds
                try {
                    PauseTransition autoHide = new PauseTransition(Duration.seconds(5));
                    autoHide.setOnFinished(e -> hideWelcomeAnimated());
                    autoHide.play();
                } catch (Exception ignored) {}
            }
        } catch (Exception ignored) {}

        // simple hover tooltip for anual label
        try {
            if (lblEstadisticaAnualItem != null) {
                Tooltip hoverTip = new Tooltip("has de entrar a una coleccion");
                lblEstadisticaAnualItem.setOnMouseEntered(ev -> {
                    try {
                        if (estadisticaAnualItem != null && estadisticaAnualItem.isDisable()) {
                            Bounds b = lblEstadisticaAnualItem.localToScreen(lblEstadisticaAnualItem.getBoundsInLocal());
                            hoverTip.show(lblEstadisticaAnualItem, b.getMinX() + 10, b.getMinY() + 10);
                        }
                    } catch (Exception ignored) {}
                });
                lblEstadisticaAnualItem.setOnMouseExited(ev -> { try { hoverTip.hide(); } catch (Exception ignored) {} });
                lblEstadisticaAnualItem.setOnMouseClicked(ev -> {
                    if (estadisticaAnualItem == null || estadisticaAnualItem.isDisable()) {
                        showError("Sin colección", null, "has de entrar a una coleccion", null);
                    } else {
                        abrirEstadisticaAnual(new ActionEvent(ev.getSource(), ev.getTarget()));
                    }
                });
            }
        } catch (Exception ignored) {}

        // group theme radio items
        try {
            ToggleGroup tg = new ToggleGroup();
            if (themeLight != null) themeLight.setToggleGroup(tg);
            if (themeDark != null) themeDark.setToggleGroup(tg);
            if (themeDracula != null) themeDracula.setToggleGroup(tg);
        } catch (Exception ignored) {}

        // wire some example label clicks if present
        List<Label> labels = Arrays.asList(normal20, especial20, entrenador20, bdo20, normal21, especial21, entrenador21, bdo21);
        labels.forEach(l -> { if (l != null) bindLabel(l); });

        if (estadisticaTotal != null) {
            estadisticaTotal.setOnAction(ev -> abrirEstadisticaTotal(ev));
        }

        // Removed automatic opening of Estadística total at startup — window will be created
        // only when the user clicks the menu item (abrirEstadisticaTotal).
    }

    // ---- Minimal helper/utility methods to satisfy references and compile ----

    /**
     * Muestra un diálogo de error en la interfaz con información opcional de excepción.
     *
     * @param title  Título del diálogo; si es null se usa "Error".
     * @param header Texto de cabecera; puede ser null.
     * @param content Texto principal a mostrar; puede ser null.
     * @param t Throwable opcional cuya traza se incluirá en contenido expandible; puede ser null.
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
                TextArea ta = new TextArea(sw.toString());
                ta.setEditable(false);
                ta.setWrapText(true);
                ta.setMaxWidth(Double.MAX_VALUE);
                ta.setMaxHeight(Double.MAX_VALUE);
                alert.getDialogPane().setExpandableContent(ta);
                alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
            }
            alert.showAndWait();
        });
    }

    /**
     * Muestra un diálogo informativo no crítico (por ejemplo cuando no existen colecciones).
     *
     * @param title  Título del diálogo; si es null se usa "Info".
     * @param header Cabecera opcional; puede ser null.
     * @param content Mensaje principal a mostrar; puede ser null.
     */
    private void showInfo(String title, String header, String content) {
        Platform.runLater(() -> {
            Alert alert = new Alert(AlertType.INFORMATION, "", ButtonType.OK);
            alert.setTitle(title != null ? title : "Info");
            alert.setHeaderText(header);
            alert.setContentText(content);
            alert.showAndWait();
        });
    }

    /**
     * Vincula un Label de tipo (por ejemplo "normal23") para que al hacer clic
     * cargue la colección correspondiente y aplique el filtro adecuado.
     *
     * @param lbl Label a vincular; si es null no se realiza ninguna acción.
     */
    private void bindLabel(Label lbl) {
        if (lbl == null) return;
        lbl.setOnMouseClicked(evt -> {
            try {
                String id = lbl.getId();
                if (id == null) return;
                // extract trailing year digits
                String digits = id.replaceAll("\\D", "");
                if (digits.isEmpty()) return;
                int year;
                try {
                    if (digits.length() <= 2) year = 2000 + Integer.parseInt(digits);
                    else year = Integer.parseInt(digits);
                } catch (NumberFormatException nfe) { return; }

                // extract alphabetic prefix (type) and normalize
                String typePrefix = id.replaceAll("\\d", "").toLowerCase().trim();
                boolean favoritos = false;
                TipoCarta filtro = null;
                if (typePrefix != null && !typePrefix.isEmpty()) {
                    switch (typePrefix) {
                        case "bdo": filtro = TipoCarta.BDO; break;
                        case "normal": filtro = TipoCarta.NORMAL; break;
                        case "especial": filtro = TipoCarta.ESPECIAL; break;
                        case "entrenador": filtro = TipoCarta.ENTRENADOR; break;
                        case "favorito":
                        case "favoritos": favoritos = true; break;
                        default: filtro = null; break;
                    }
                }
                // Always call with explicit favoritos flag. If favoritos==true the filtro is ignored.
                if (favoritos) {
                    // Show progress to the user when they explicitly click a collection/type
                    mostrarCromosDeColeccion(year, null, true, null, true);
                } else {
                    // Show progress to the user when they explicitly click a collection/type
                    mostrarCromosDeColeccion(year, filtro, false, null, true);
                }

                // Visually mark this label as selected so the user knows which type is active
                try { setSelectedTypeLabel(lbl); } catch (Exception ignored) {}

                // prevent parent/title click handlers from also handling this event and
                // clearing the filter; consume the event after we've processed it
                try { evt.consume(); } catch (Exception ignored) {}
            } catch (Exception ignored) {}
        });
    }

    /**
     * Establece visualmente la etiqueta de tipo seleccionada (aplica estilos inline).
     *
     * @param lbl Label a marcar como seleccionado; si es null se limpia la selección.
     */
    private void setSelectedTypeLabel(Label lbl) {
        try {
            // Clear previous inline style if different
            if (selectedTypeLabel != null && selectedTypeLabel != lbl) {
                try { selectedTypeLabel.setStyle(""); } catch (Exception ignored) {}
            }

            if (lbl != null) {
                boolean light = false;
                try {
                    if (themeLight != null && themeLight.isSelected()) light = true;
                    // fallback: inspect applied stylesheets for a known light-theme file name
                    if (!light && menuBar != null && menuBar.getScene() != null) {
                        for (String s : menuBar.getScene().getStylesheets()) {
                            if (s != null && s.toLowerCase().contains("cupertino-light.css")) { light = true; break; }
                        }
                    }
                } catch (Exception ignored) {}

                if (light) {
                    try { lbl.setStyle("-fx-text-fill: #1e90ff;"); } catch (Exception ignored) {}
                } else {
                    try { lbl.setStyle(""); } catch (Exception ignored) {}
                }
                selectedTypeLabel = lbl;
            } else {
                selectedTypeLabel = null;
            }
        } catch (Exception ignored) {}
    }

    /**
     * Limpia la selección visual en la etiqueta de tipo.
     */
    private void clearSelectedTypeLabel() { setSelectedTypeLabel(null); }

    /**
     * Actualiza el estilo inline de la etiqueta seleccionada de acuerdo al tema activo.
     */
    private void updateSelectedLabelStyle() {
        try {
            if (selectedTypeLabel == null) return;
            boolean light = false;
            try {
                if (themeLight != null && themeLight.isSelected()) light = true;
                if (!light && menuBar != null && menuBar.getScene() != null) {
                    for (String s : menuBar.getScene().getStylesheets()) {
                        if (s != null && s.toLowerCase().contains("cupertino-light.css")) { light = true; break; }
                    }
                }
            } catch (Exception ignored) {}
            if (light) {
                try { selectedTypeLabel.setStyle("-fx-text-fill: #1e90ff;"); } catch (Exception ignored) {}
            } else {
                try { selectedTypeLabel.setStyle(""); } catch (Exception ignored) {}
            }
        } catch (Exception ignored) {}
    }

    // ---- Minimal helper/utility methods to satisfy references and compile ----

    /**
     * Variante simplificada para mostrar cromos de una colección sin mostrar el spinner.
     *
     * @param anio Año de la colección a mostrar.
     * @param filtro Filtro de tipo a aplicar; puede ser null.
     */
    private void mostrarCromosDeColeccion(int anio, TipoCarta filtro) { mostrarCromosDeColeccion(anio, filtro, false, currentTeamSelected, false); }

    /**
     * Variante que permite indicar si sólo se muestran favoritos.
     *
     * @param anio Año de la colección.
     * @param filtro Filtro por TipoCarta; puede ser null.
     * @param favoritosOnly true para mostrar sólo favoritos.
     */
    private void mostrarCromosDeColeccion(int anio, TipoCarta filtro, boolean favoritosOnly) {
        // Delegate to the full variant passing the current team selection and no spinner by default
        mostrarCromosDeColeccion(anio, filtro, favoritosOnly, currentTeamSelected, false);
    }

    /**
     * Variante que acepta un equipo solicitado explícito (pero no cambia el spinner por defecto).
     *
     * @param anio Año de la colección.
     * @param filtro Filtro por TipoCarta; puede ser null.
     * @param favoritosOnly true para mostrar sólo favoritos.
     * @param teamRequested Equipo solicitado; puede ser null.
     */
    private void mostrarCromosDeColeccion(int anio, TipoCarta filtro, boolean favoritosOnly, String teamRequested) {
        // preserve previous behaviour: no spinner
        mostrarCromosDeColeccion(anio, filtro, favoritosOnly, teamRequested, false);
    }

    /**
     * Variante principal que controla la carga y renderizado de la colección solicitada.
     *
     * @param anio Año solicitado.
     * @param filtro Filtro por tipo (puede ser null si no se aplica).
     * @param favoritosOnly true si sólo deben mostrarse favoritos.
     * @param teamRequested Equipo solicitado para filtrar; puede ser null.
     * @param showSpinner true para mostrar el spinner durante la operación.
     */
    private void mostrarCromosDeColeccion(int anio, TipoCarta filtro, boolean favoritosOnly, String teamRequested, boolean showSpinner) {
         System.out.println("[DEBUG] mostrarCromosDeColeccion called: year=" + anio + " filtro=" + filtro + " favoritos=" + favoritosOnly + " teamRequested='" + teamRequested + "' currentTeamSelected='" + currentTeamSelected + "' currentYearDisplayed=" + currentYearDisplayed);

         // prevent redundant renders: if the UI already showing the same year, same filter, same favoritos and same team, skip
         Integer prevYear = currentYearDisplayed;
         TipoCarta prevFiltro = currentFiltro;
         boolean prevFavoritos = currentFavoritosOnly;
         String prevTeam = currentTeamSelected;

         // If nothing changed (year/filter/favoritos/team) don't re-render
         if (prevYear != null && prevYear == anio && Objects.equals(prevFiltro, filtro) && prevFavoritos == favoritosOnly && Objects.equals(prevTeam, teamRequested)) {
             return;
         }

         // hide the welcome message as soon as the user requests a collection
         try { hideWelcomeAnimated(); } catch (Exception ignored) {}

         // remember current selection so other UI interactions (combo) can re-render
         currentYearDisplayed = anio;
         currentFiltro = filtro;
         currentFavoritosOnly = favoritosOnly;
         // update team selection to the requested value (may be null)
         currentTeamSelected = teamRequested;

         // No queuing: always handle the user's request immediately. Simpler and deterministic behavior.

          // Ensure collections are loaded then check if requested year exists
          ensureCollectionsLoadedAndThen(() -> {
               Platform.runLater(() -> {
                   try { if (lblColeccion != null) lblColeccion.setText("coleccion " + anio); } catch (Exception ignored) {}

                  // If loading failed or returned no collections, show a clear error
                  if (colecciones == null || colecciones.isEmpty()) {
                     // Use informational dialog rather than error to avoid alarming the user
                     showInfo("Sin colecciones", null, "No se han cargado colecciones.");
                     return;
                 }

                 Optional<Coleccion> opt = colecciones.stream().filter(c -> c.getAnio() == anio).findFirst();
                 if (opt.isPresent()) {
                     Coleccion col = opt.get();

                     // enable the per-year estadistica menu item now that a collection is active
                     try { if (estadisticaAnualItem != null) estadisticaAnualItem.setDisable(false); } catch (Exception ignored) {}

                     // Expand the corresponding TitledPane in the left accordion so the user sees the list
                     try { expandTitledPaneForYear(anio); } catch (Exception ignored) {}

                     // Populate the team combobox with teams present in this collection
                     try {
                         if (comboEquipo != null) {
                             // Update combo based on current filtro/favoritos - ensures click order doesn't matter
                             updateTeamComboForCollection(col, filtro, favoritosOnly);
                          }
                      } catch (Exception ignored) {}

                     // Render cromos into the Content FlowPane
                     // ensure combo reflects any stored team selection for this year even if already populated
                     try {
                         if (comboEquipo != null && teamsPopulated.containsKey(col.getAnio())) {
                             String prev = teamSelectionPerYear.get(col.getAnio());
                             if (prev != null && comboEquipo.getItems() != null && comboEquipo.getItems().contains(prev)) {
                                 suppressComboEvents = true; try { comboEquipo.setValue(prev); currentTeamSelected = prev; } finally { suppressComboEvents = false; }
                             }
                         }
                     } catch (Exception ignored) {}
                     // persist the requested team for this year
                     try { if (currentYearDisplayed != null) teamSelectionPerYear.put(currentYearDisplayed, currentTeamSelected); } catch (Exception ignored) {}
                     // Pass showSpinner flag to control whether spinner is displayed for this render
                     renderCollection(col, filtro, favoritosOnly, showSpinner);
                  } else {
                     // Show an alert instead of embedding a label in the content area
                     try { if (Content != null) Content.getChildren().clear(); } catch (Exception ignored) {}
                     // no collection active -> disable anual estadistica
                     try { if (estadisticaAnualItem != null) estadisticaAnualItem.setDisable(true); } catch (Exception ignored) {}
                     showInfo("Sin colección", null, "No existe la colección " + anio + ".");
                 }
             });
         }, showSpinner);
      }

    /**
     * Variante conveniente que no muestra el spinner por defecto.
     *
     * @param callback Runnable que se ejecutará cuando las colecciones estén cargadas.
     */
    private void ensureCollectionsLoadedAndThen(Runnable callback) { ensureCollectionsLoadedAndThen(callback, false); }

    /**
     * Asegura que las colecciones estén cargadas; si no lo están lanza una carga
     * en background y ejecuta los callbacks cuando finalice.
     *
     * @param callback Runnable a ejecutar cuando las colecciones estén disponibles.
     * @param showSpinner true para mostrar el spinner mientras se cargan.
     * @throws IllegalStateException Si ocurre un error grave durante la carga asincrónica.
     */
    private void ensureCollectionsLoadedAndThen(Runnable callback, boolean showSpinner) {
         if (colecciones != null && !colecciones.isEmpty()) {
             try { callback.run(); } catch (Exception ignored) {}
             return;
         }

         synchronized (collectionsLock) {
             if (colecciones != null && !colecciones.isEmpty()) {
                 try { callback.run(); } catch (Exception ignored) {}
                 return;
             }
             // If a load is already in progress, queue the callback
             if (collectionsLoading) {
                 try { pendingLoadCallbacks.add(callback); } catch (Exception ignored) {}
                 return;
             }
             // mark loading and queue this callback
             collectionsLoading = true;
             pendingLoadCallbacks.add(callback);
         }

         // show UI feedback for loading
         // Only show the spinner (the overlay wheel) when requested (e.g. collection 2023).
         if (showSpinner) showSpinnerNowOrFallback();
         startProgressAnimation();

         // Load in background thread
         Thread loader = new Thread(() -> {
             try {
                 // Use DataLoader with progress updates
                 java.util.function.Consumer<Double> progress = (p) -> {
                     try {
                         Platform.runLater(() -> {
                             try {
                                 if (progressBar != null) {
                                     progressBar.setVisible(true);
                                     progressBar.setManaged(true);
                                     progressBar.setProgress(p == null ? -1 : p.doubleValue());
                                 }
                                 // Update textual status with a percentage if available
                                 try {
                                     if (progressLabel != null) {
                                         if (p == null) {
                                             progressLabel.setText("Cargando colecciones...");
                                         } else {
                                             int pct = (int) Math.round((p.doubleValue()) * 100.0);
                                             progressLabel.setText("Cargando colecciones... " + pct + "%");
                                         }
                                     }
                                 } catch (Exception ignored) {}
                             } catch (Exception ignored) {}
                         });
                     } catch (Exception ignored) {}
                 };
                 java.util.List<Coleccion> loaded = data.DataLoader.cargarColecciones(progress);
                 colecciones = loaded != null ? new ArrayList<>(loaded) : new ArrayList<>();
             } catch (Throwable t) {
                 try { System.err.println("Failed to load collections: " + t.getMessage()); } catch (Exception ignored) {}
             } finally {
                 // Run pending callbacks on FX thread
                 List<Runnable> toRun;
                 synchronized (collectionsLock) {
                     toRun = new ArrayList<>(pendingLoadCallbacks);
                     pendingLoadCallbacks.clear();
                     collectionsLoading = false;
                 }
                 Platform.runLater(() -> {
                     try {
                         // hide progress UI if any
                         try { if (progressBar != null) { progressBar.setVisible(false); progressBar.setManaged(false); } } catch (Exception ignored) {}
                         try { stopProgressAnimation(); } catch (Exception ignored) {}
                         // ensure spinner stays visible minimum time then hide
                         try { hideSpinnerAfterMinDuration(); } catch (Exception ignored) {}
                         // Execute callbacks
                         for (Runnable r : toRun) { try { r.run(); } catch (Exception ignored) {} }
                     } catch (Exception ignored) {}
                 });
             }
         }, "Colecciones-Loader");
         loader.setDaemon(true);
         loader.start();
     }

    /**
     * Oculta la etiqueta de bienvenida con una animación de desvanecimiento.
     */
    private void hideWelcomeAnimated() {
        try {
            if (lblBienvenida == null) return;
            Platform.runLater(() -> {
                try {
                    FadeTransition ft = new FadeTransition(Duration.millis(400), lblBienvenida);
                    ft.setFromValue(lblBienvenida.getOpacity());
                    ft.setToValue(0);
                    ft.setOnFinished(e -> {
                        try { lblBienvenida.setVisible(false); } catch (Exception ignored) {}
                    });
                    ft.play();
                } catch (Exception ignored) {}
            });
        } catch (Exception ignored) {}
    }

    /**
     * Abre la ventana de estadística anual para la colección actualmente seleccionada
     * o para la primera colección disponible si no hay selección.
     *
     * @param ev Evento de acción que desencadena la apertura; puede ser usado para contextualizar.
     * @throws RuntimeException Si ocurre un error al cargar la vista FXML o inicializar el controlador.
     */
    @FXML
    private void abrirEstadisticaAnual(ActionEvent ev) {
        try {
            // determine which collection to show: prefer the currently displayed year
            Coleccion target = null;
            try {
                if (colecciones != null && currentYearDisplayed != null) {
                    for (Coleccion c : colecciones) {
                        if (c != null && c.getAnio() == currentYearDisplayed) { target = c; break; }
                    }
                }
                // fallback to first collection if none selected
                if (target == null && colecciones != null && !colecciones.isEmpty()) target = colecciones.get(0);
            } catch (Exception ignored) {}

            if (target == null) {
                showInfo("Sin colección", null, "No hay colección activa para mostrar estadísticas.");
                return;
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/application/view/estadisticaAnyo.fxml"));
            Parent root = loader.load();

            // If controller exists, pass the selected collection
            try {
                Object ctrl = loader.getController();
                if (ctrl instanceof application.controller.EstadisticaAnyoControl) {
                    try { ((application.controller.EstadisticaAnyoControl) ctrl).setColeccion(target); } catch (Exception ignored) {}
                }
            } catch (Exception ignored) {}

            Scene s = new Scene(root);
            // inherit styles from current main scene so the new window matches the selected theme
            try {
                if (menuBar != null && menuBar.getScene() != null) {
                    s.getStylesheets().addAll(menuBar.getScene().getStylesheets());
                }
            } catch (Exception ignored) {}

            Stage st = new Stage();
            st.setScene(s);
            st.setTitle("Estadística anual - " + target.getAnio());
            // open at a larger fixed physical size
            try {
                st.setWidth(1200);
                st.setHeight(700);
                st.setMinWidth(800);
                st.setMinHeight(480);
                st.setResizable(false);
            } catch (Exception ignored) {}
             try {
                 if (menuBar != null && menuBar.getScene() != null) st.initOwner(menuBar.getScene().getWindow());
             } catch (Exception ignored) {}
            st.initModality(Modality.WINDOW_MODAL);
            st.show();
            // Force reposition of percentage labels after the window is shown
            try {
                Object ctrl = loader.getController();
                if (ctrl instanceof application.controller.EstadisticaAnyoControl) {
                    Platform.runLater(() -> {
                        try { ((application.controller.EstadisticaAnyoControl) ctrl).repositionLabels(); } catch (Exception ignored) {}
                    });
                }
            } catch (Exception ignored) {}
         } catch (Exception e) {
             showError("Error abriendo estadística anual", "No se pudo abrir la ventana de estadística anual", e.getMessage(), e);
         }
     }

    /**
     * Abre la ventana de estadística total. Si las colecciones no están cargadas
     * intenta una carga síncrona de respaldo y si sigue sin datos inicia la carga asíncrona.
     *
     * @param ev Evento de acción que desencadena la apertura.
     */
    @FXML
    private void abrirEstadisticaTotal(ActionEvent ev) {
        try {
            System.out.println("[DEBUG] abrirEstadisticaTotal: colecciones currently=" + (colecciones == null ? "null" : colecciones.size()));
            // If collections are not loaded yet, try a quick synchronous load as a fallback so
            // the statistics window always receives data immediately. This avoids a race where
            // the user opens the window before the background loader has finished.
            if (colecciones == null || colecciones.isEmpty()) {
                try {
                    System.out.println("[DEBUG] abrirEstadisticaTotal: attempting synchronous DataLoader.cargarColecciones() fallback");
                    java.util.List<Coleccion> loaded = data.DataLoader.cargarColecciones();
                    colecciones = loaded != null ? new ArrayList<>(loaded) : new ArrayList<>();
                    System.out.println("[DEBUG] abrirEstadisticaTotal: loaded colecciones size=" + (colecciones == null ? "null" : colecciones.size()));
                } catch (Throwable t) {
                    System.out.println("[DEBUG] abrirEstadisticaTotal: synchronous load failed: " + t.getMessage());
                    // ignore: we'll fall back to the async loader below
                }
            }

            // Now open the EstadisticaTotal window on the FX thread. If colecciones is still
            // empty the ensureCollectionsLoadedAndThen above will handle async loading.
            Platform.runLater(() -> {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/application/view/estadisticaTotal.fxml"));
                    Parent root = loader.load();
                    Object ctrl = null;
                    try { ctrl = loader.getController(); } catch (Exception ignored) {}

                    Scene s = new Scene(root);
                    try {
                        if (menuBar != null && menuBar.getScene() != null) {
                            s.getStylesheets().addAll(menuBar.getScene().getStylesheets());
                        }
                    } catch (Exception ignored) {}

                    Stage st = new Stage();
                    st.setScene(s);
                    st.setTitle("Estadística total");
                    try {
                        st.setWidth(1200);
                        st.setHeight(700);
                        st.setMinWidth(800);
                        st.setMinHeight(480);
                        st.setResizable(false);
                    } catch (Exception ignored) {}
                    try { if (menuBar != null && menuBar.getScene() != null) st.initOwner(menuBar.getScene().getWindow()); } catch (Exception ignored) {}
                    st.initModality(Modality.WINDOW_MODAL);
                    st.show();

                    // If colecciones are still empty, fall back to async loader; otherwise pass them now
                    if (colecciones == null || colecciones.isEmpty()) {
                        System.out.println("[DEBUG] abrirEstadisticaTotal: colecciones still empty, registering async callback");
                        ensureCollectionsLoadedAndThen(() -> {
                            try {
                                System.out.println("[DEBUG] abrirEstadisticaTotal: async callback running, colecciones size=" + (colecciones == null ? "null" : colecciones.size()));
                                if (loader.getController() instanceof application.controller.EstadisticaTotalControl) {
                                    ((application.controller.EstadisticaTotalControl) loader.getController()).setColecciones(colecciones);
                                    ((application.controller.EstadisticaTotalControl) loader.getController()).repositionLabels();
                                }
                            } catch (Exception ignored) {}
                        }, true);
                    } else {
                        try {
                            if (ctrl instanceof application.controller.EstadisticaTotalControl) {
                                application.controller.EstadisticaTotalControl etc = (application.controller.EstadisticaTotalControl) ctrl;
                                etc.setColecciones(colecciones);
                                etc.repositionLabels();
                            }
                        } catch (Exception ignored) {}
                    }
                } catch (Exception e) {
                    showError("Error abriendo estadística total", "No se pudo abrir la ventana de estadística total", e.getMessage(), e);
                }
            });
        } catch (Exception e) {
            showError("Error abriendo estadística total", "No se pudo abrir la ventana de estadística total", e.getMessage(), e);
        }
    }

    /**
     * Establece el tema claro en todas las ventanas de la aplicación.
     *
     * @param ev Evento de acción generado por el menú de tema.
     */
    @FXML
    private void setTemaClaro(ActionEvent ev) {
        try {
            // Use the actual cupertino light stylesheet present in this project
            java.net.URL css = getClass().getResource("/application/temas/cupertino-light.css");
            if (css != null) {
                for (Window w : Window.getWindows()) {
                    if (w.getScene() != null) {
                        w.getScene().getStylesheets().clear();
                        w.getScene().getStylesheets().add(css.toExternalForm());
                    }
                }
            }
            // refresh inline selection styling to reflect the new theme
            Platform.runLater(() -> updateSelectedLabelStyle());
        } catch (Exception ignored) {}
    }

    /**
     * Establece el tema oscuro en todas las ventanas de la aplicación.
     *
     * @param ev Evento de acción generado por el menú de tema.
     */
    @FXML
    private void setTemaOscuro(ActionEvent ev) {
        try {
            // Use the actual cupertino dark stylesheet present in this project
            java.net.URL css = getClass().getResource("/application/temas/cupertino-dark.css");
            if (css != null) {
                for (Window w : Window.getWindows()) {
                    if (w.getScene() != null) {
                        w.getScene().getStylesheets().clear();
                        w.getScene().getStylesheets().add(css.toExternalForm());
                    }
                }
            }
            Platform.runLater(() -> updateSelectedLabelStyle());
        } catch (Exception ignored) {}
    }

    /**
     * Establece el tema Dracula en todas las ventanas de la aplicación.
     *
     * @param ev Evento de acción generado por el menú de tema.
     */
    @FXML
    private void setTemaDracula(ActionEvent ev) {
        try {
            java.net.URL css = getClass().getResource("/application/temas/dracula.css");
            if (css != null) {
                for (Window w : Window.getWindows()) {
                    if (w.getScene() != null) {
                        w.getScene().getStylesheets().clear();
                        w.getScene().getStylesheets().add(css.toExternalForm());
                    }
                }
            }
            Platform.runLater(() -> updateSelectedLabelStyle());
        } catch (Exception ignored) {}
    }

    /**
     * Maximiza la ventana principal y actualiza el estado de los items de menú.
     *
     * @param ev Evento de acción generado por el menú.
     */
    @FXML
    private void maximizeWindow(ActionEvent ev) {
        try {
            Stage st = null;
            if (menuBar != null && menuBar.getScene() != null) st = (Stage) menuBar.getScene().getWindow();
            else if (topBox != null && topBox.getScene() != null) st = (Stage) topBox.getScene().getWindow();
            if (st != null) {
                if (!st.isMaximized()) st.setMaximized(true);
                try { if (ampliarPantallaItem != null) ampliarPantallaItem.setDisable(true); } catch (Exception ignored) {}
                try { if (minimizarPantallaItem != null) minimizarPantallaItem.setDisable(false); } catch (Exception ignored) {}
            }
        } catch (Exception ignored) {}
    }

    /**
     * Restaura (des-maximiza) la ventana principal y actualiza el estado del menú.
     *
     * @param ev Evento de acción generado por el menú.
     */
    @FXML
    private void restoreWindow(ActionEvent ev) {
        try {
            Stage st = null;
            if (menuBar != null && menuBar.getScene() != null) st = (Stage) menuBar.getScene().getWindow();
            else if (topBox != null && topBox.getScene() != null) st = (Stage) topBox.getScene().getWindow();
            if (st != null) {
                if (st.isMaximized()) st.setMaximized(false);
                try { if (ampliarPantallaItem != null) ampliarPantallaItem.setDisable(false); } catch (Exception ignored) {}
                try { if (minimizarPantallaItem != null) minimizarPantallaItem.setDisable(true); } catch (Exception ignored) {}
            }
        } catch (Exception ignored) {}
    }

    /**
     * Inicializa el estado del menú de ventana (ampliar/minimizar) y escucha
     * cambios externos de maximizado en la ventana principal.
     */
    private void setupWindowMenuState() {
        try {
            if (menuBar == null) return;
            if (menuBar.getScene() == null) {
                menuBar.sceneProperty().addListener((obs, oldS, newS) -> {
                    if (newS != null) {
                        Stage s = (Stage) newS.getWindow();
                        if (s != null) {
                            updateWindowMenuState(s.isMaximized());
                            s.maximizedProperty().addListener((o, oldV, newV) -> Platform.runLater(() -> updateWindowMenuState(newV)));
                        }
                    }
                });
                return;
            }
            Stage st = (Stage) menuBar.getScene().getWindow();
            if (st != null) {
                updateWindowMenuState(st.isMaximized());
                st.maximizedProperty().addListener((o, oldV, newV) -> Platform.runLater(() -> updateWindowMenuState(newV)));
            }
        } catch (Exception ignored) {}
    }

    /**
     * Actualiza los elementos de menú ampliar/minimizar según el estado de maximizado.
     *
     * @param maximized true si la ventana está maximizada.
     */
    private void updateWindowMenuState(boolean maximized) {
        try {
            if (ampliarPantallaItem != null) ampliarPantallaItem.setDisable(maximized);
            if (minimizarPantallaItem != null) minimizarPantallaItem.setDisable(!maximized);
        } catch (Exception ignored) {}
    }

    /**
     * Expande el TitledPane de la izquierda correspondiente al año solicitado.
     *
     * @param year Año cuyo TitledPane debe expandirse.
     */
    private void expandTitledPaneForYear(int year) {
        try {
            switch (year) {
                case 2025: if (dosveinticinco != null) { dosveinticinco.setExpanded(true); dosveinticinco.requestLayout(); return; }
                case 2024: if (dosveinticuatro != null) { dosveinticuatro.setExpanded(true); dosveinticuatro.requestLayout(); return; }
                case 2023: if (dosveintitres != null) { dosveintitres.setExpanded(true); dosveintitres.requestLayout(); return; }
                case 2022: if (dosveintidos != null) { dosveintidos.setExpanded(true); dosveintidos.requestLayout(); return; }
                case 2021: if (dosventiuno != null) { dosventiuno.setExpanded(true); dosventiuno.requestLayout(); return; }
                default: break;
            }
            // Fallback: try scene lookup by common ids (if any titled pane uses a different id)
            try {
                if (mainSplit != null && mainSplit.getScene() != null) {
                    String lookupId = "#" + year;
                    Node found = mainSplit.getScene().lookup(lookupId);
                    if (found instanceof TitledPane) {
                        ((TitledPane) found).setExpanded(true);
                        return;
                    }
                }
            } catch (Exception ignored) {}
        } catch (Exception ignored) {}
    }

    /**
     * Inicia la animación de progreso (modo indeterminado) en la progressBar.
     */
    private void startProgressAnimation() {
         if (progressBar == null) return;
         try {
             Platform.runLater(() -> {
                 try {
                     // -1 signals indeterminate mode in JavaFX ProgressBar
                     progressBar.setProgress(-1);
                     System.out.println("[UI] progressBar set to indeterminate");
                 } catch (Exception ignored) {}
             });
         } catch (Exception ignored) {}
     }
 
    /**
     * Detiene la animación de progreso y limpia etiquetas de estado.
     */
    private void stopProgressAnimation() {
        try {
            Platform.runLater(() -> {
                try { if (progressBar != null) progressBar.setProgress(0); } catch (Exception ignored) {}
                // Ensure spinner remains visible at least MIN_SPINNER_MS before hiding
                try { hideSpinnerAfterMinDuration(); } catch (Exception ignored) {}
                // Clear any lingering status text in the small status label so it doesn't report stale messages
                try { if (progressLabel != null) progressLabel.setText(""); } catch (Exception ignored) {}
                // Also hide the progress bar (managed) so it doesn't occupy space after completion
                try { if (progressBar != null) { progressBar.setVisible(false); progressBar.setManaged(false); } } catch (Exception ignored) {}
                System.out.println("[UI] progress animation stopped");
             });
        } catch (Exception ignored) {}
     }

    /**
     * Muestra el spinner inmediatamente o usa la progressBar como fallback.
     * Registra la hora de inicio para respetar la duración mínima visible.
     */
    private void showSpinnerNowOrFallback() {
        try {
            // record timestamp (non-FX thread) so code can reason about timing
            spinnerShownAt = System.currentTimeMillis();
            Platform.runLater(() -> {
                try {
                    if (spinner != null) {
                        System.out.println("[UI] showing spinner");
                        spinner.setVisible(true);
                        spinner.setProgress(ProgressIndicator.INDETERMINATE_PROGRESS);
                        spinner.toFront();

                        // cancel any previous hold and start a new one that guarantees
                        // the spinner remains visible for at least MIN_SPINNER_MS
                        try {
                            if (spinnerHold != null) {
                                spinnerHold.stop();
                            }
                        } catch (Exception ignored) {}
                        spinnerHidePending = false;
                        spinnerHold = new PauseTransition(Duration.millis(MIN_SPINNER_MS));
                        spinnerHold.setOnFinished(e -> {
                            // hold expired; if a hide was requested while holding, perform it now
                            try {
                                if (spinnerHidePending) {
                                    try { spinner.setVisible(false); } catch (Exception ignored) {}
                                    spinnerShownAt = 0L;
                                    spinnerHidePending = false;
                                }
                            } catch (Exception ignored) {}
                            spinnerHold = null;
                        });
                        spinnerHold.play();
                    } else if (progressBar != null) {
                        System.out.println("[UI] showing progress bar (fallback)");
                        progressBar.setVisible(true);
                        progressBar.setManaged(true);
                        startProgressAnimation();
                    }
                } catch (Exception ignored) {}
                try { if (progressLabel != null) progressLabel.setText("Cargando colecciones..."); } catch (Exception ignored) {}
            });
        } catch (Exception ignored) {}
    }

    /**
     * Oculta el spinner sólo después de que haya transcurrido el tiempo mínimo
     * MIN_SPINNER_MS desde su última visualización.
     */
    private void hideSpinnerAfterMinDuration() {
        try {
            Platform.runLater(() -> {
                try {
                    if (spinner == null) return;
                    long shown = spinnerShownAt;
                    long now = System.currentTimeMillis();
                    if (shown == 0L) {
                        // nothing recorded — hide immediately
                        try { spinner.setVisible(false); } catch (Exception ignored) {}
                        spinnerShownAt = 0L;
                        spinnerHidePending = false;
                        // cancel any hold
                        try { if (spinnerHold != null) { spinnerHold.stop(); spinnerHold = null; } } catch (Exception ignored) {}
                        return;
                    }
                    long elapsed = now - shown;
                    if (elapsed >= MIN_SPINNER_MS) {
                        // minimum already satisfied
                        try { spinner.setVisible(false); } catch (Exception ignored) {}
                        spinnerShownAt = 0L;
                        spinnerHidePending = false;
                        try { if (spinnerHold != null) { spinnerHold.stop(); spinnerHold = null; } } catch (Exception ignored) {}
                        return;
                    }
                    long remaining = MIN_SPINNER_MS - elapsed;
                    // If a hold transition is active, mark hide pending so the hold's onFinished will hide it.
                    if (spinnerHold != null) {
                        spinnerHidePending = true;
                        return;
                    }
                    // Otherwise schedule a transition to hide after remaining ms
                    PauseTransition pt = new PauseTransition(Duration.millis(remaining));
                    pt.setOnFinished(e -> {
                        try { spinner.setVisible(false); } catch (Exception ignored) {}
                        spinnerShownAt = 0L;
                        spinnerHidePending = false;
                    });
                    pt.play();
                } catch (Exception ignored) {}
            });
        } catch (Exception ignored) {}
    }

    /**
     * Busca un Accordion dentro del nodo izquierdo del SplitPane y adjunta
     * un listener que reacciona cuando no hay ningún pane expandido.
     */
    private void attachAccordionListener() {
        try {
            if (mainSplit == null || mainSplit.getItems().isEmpty()) return;
            Node left = mainSplit.getItems().get(0);
            Accordion acc = findAccordionRecursive(left);
            if (acc == null) return;
            acc.expandedPaneProperty().addListener((obs, oldPane, newPane) -> {
                try {
                    if (newPane == null) {
                        // no pane expanded -> clear content and reset UI state
                        Platform.runLater(() -> {
                            try { if (Content != null) Content.getChildren().clear(); } catch (Exception ignored) {}
                            try { if (lblColeccion != null) lblColeccion.setText(""); } catch (Exception ignored) {}
                            try { if (estadisticaAnualItem != null) estadisticaAnualItem.setDisable(true); } catch (Exception ignored) {}
                            try { if (comboEquipo != null) comboEquipo.setVisible(false); } catch (Exception ignored) {}
                            // reset internal filter state
                            currentYearDisplayed = null;
                            currentFiltro = null;
                            currentFavoritosOnly = false;
                            currentTeamSelected = null;
                            // clear any visual selection on the accordion labels
                            try { clearSelectedTypeLabel(); } catch (Exception ignored) {}
                        });
                    }
                } catch (Exception ignored) {}
            });
        } catch (Exception ignored) {}
    }

    /**
     * Busca recursivamente un Accordion dentro de un nodo.
     *
     * @param n Nodo raíz donde comenzar la búsqueda.
     * @return Accordion encontrado o null si no existe.
     */
    private Accordion findAccordionRecursive(Node n) {
        if (n == null) return null;
        if (n instanceof Accordion) return (Accordion) n;
        if (n instanceof Parent) {
            Parent p = (Parent) n;
            for (Node c : p.getChildrenUnmodifiable()) {
                Accordion found = findAccordionRecursive(c);
                if (found != null) return found;
            }
        }
        return null;
    }

    /**
     * Vincula todos los Label encontrados dentro de los panes del Accordion
     * izquierdo para que respondan a clics y carguen colecciones.
     */
    private void bindAllAccordionLabels() {
        try {
            if (mainSplit == null || mainSplit.getItems().isEmpty()) return;
            Node left = mainSplit.getItems().get(0);
            Accordion acc = findAccordionRecursive(left);
            if (acc == null) return;
            for (TitledPane tp : acc.getPanes()) {
                try {
                    Node content = tp.getContent();
                    if (content != null) bindLabelsRecursive(content);
                } catch (Exception ignored) {}
            }
        } catch (Exception ignored) {}
    }

    /**
     * Intenta enlazar etiquetas conocidas por id mediante lookup en la escena
     * como mecanismo de fallback cuando las inyecciones FXML no están listas.
     */
    private void bindKnownLabels() {
        try {
            if (mainSplit == null || mainSplit.getScene() == null) return;
            Scene s = mainSplit.getScene();
            String[] ids = new String[] {
                "normal20","especial20","entrenador20","bdo20","favoritos20",
                "normal21","especial21","entrenador21","bdo21","favorito21",
                "normal22","especial22","entrenador22","bdo22","favorito22",
                "normal23","especial23","entrenador23","bdo23","favorito23",
                "normal24","especial24","entrenador24","bdo24","favorito24",
                "normal25","especial25","entrenador25","bdo25","favoritos25"
            };
            for (String id : ids) {
                try {
                    Node n = s.lookup("#" + id);
                    if (n instanceof Label) bindLabel((Label) n);
                } catch (Exception ignored) {}
            }
        } catch (Exception ignored) {}
    }

    /**
     * Recorre recursivamente un nodo y vincula etiquetas encontradas para que
     * respondan a clics.
     *
     * @param n Nodo raíz para la búsqueda recursiva.
     */
    private void bindLabelsRecursive(Node n) {
        if (n == null) return;
        try {
            if (n instanceof Label) {
                bindLabel((Label) n);
                return;
            }
            if (n instanceof Parent) {
                Parent p = (Parent) n;
                for (Node c : p.getChildrenUnmodifiable()) bindLabelsRecursive(c);
            }
        } catch (Exception ignored) {}
    }

    /**
     * Actualiza los elementos del combo de equipos basado en el filtro activo
     * y la colección proporcionada.
     *
     * @param col Coleccion cuyo conjunto de cromos se analizará.
     * @param filtro Filtro por TipoCarta aplicado; puede ser null.
     * @param favoritosOnly true si sólo deben considerarse favoritos.
     */
    private void updateTeamComboForCollection(Coleccion col, TipoCarta filtro, boolean favoritosOnly) {
        if (comboEquipo == null || col == null) return;
        try {
            // Compute full team list (preserve order)
            List<String> allTeams = new ArrayList<>();
            for (Cromo c : col.getCromos()) {
                try {
                    String nombre = c != null && c.getEquipo() != null ? c.getEquipo().getNombre() : null;
                    if (nombre != null && !nombre.isBlank() && !allTeams.contains(nombre)) allTeams.add(nombre);
                } catch (Exception ignored) {}
            }

            // Determine teams that have at least one cromo matching the current filter (filtro/favoritos)
            java.util.LinkedHashSet<String> allowed = new java.util.LinkedHashSet<>();
            for (Cromo c : col.getCromos()) {
                try {
                    if (c == null) continue;
                    if (filtro != null && c.getTipoCarta() != filtro) continue;
                    if (favoritosOnly && !c.isFavorito()) continue;
                    String nombre = c.getEquipo() != null ? c.getEquipo().getNombre() : null;
                    if (nombre != null && !nombre.isBlank()) allowed.add(nombre);
                } catch (Exception ignored) {}
            }

            List<String> items = new ArrayList<>();
            items.add("Todos");
            if (filtro == null && !favoritosOnly) {
                items.addAll(allTeams);
            } else {
                items.addAll(allowed);
            }

            suppressComboEvents = true;
            try {
                comboEquipo.setItems(FXCollections.observableArrayList(items));
                // Try to restore previous selection for this year if valid
                String restored = teamSelectionPerYear.get(col.getAnio());
                if (restored != null && items.contains(restored)) {
                    comboEquipo.setValue(restored);
                    currentTeamSelected = restored;
                } else {
                    if (currentTeamSelected != null && items.contains(currentTeamSelected)) {
                        comboEquipo.setValue(currentTeamSelected);
                    } else {
                        comboEquipo.setValue("Todos");
                        currentTeamSelected = "Todos";
                    }
                }
                // persist
                try { if (currentYearDisplayed != null) teamSelectionPerYear.put(col.getAnio(), currentTeamSelected); } catch (Exception ignored) {}
            } finally {
                suppressComboEvents = false;
            }
            comboEquipo.setVisible(true);
            teamsPopulated.put(col.getAnio(), Boolean.TRUE);
        } catch (Exception ignored) {}
    }

    /**
     * Renderiza una colección en el FlowPane principal. Añade tiles en pequeños
     * lotes para mantener la UI responsiva.
     *
     * @param col Coleccion a renderizar; no debe ser null.
     * @param filtro Filtro de tipo a aplicar; puede ser null.
     * @param favoritosOnly true para mostrar sólo favoritos.
     * @param showSpinner true para mostrar el spinner durante el render.
     */
    private void renderCollection(Coleccion col, TipoCarta filtro, boolean favoritosOnly, boolean showSpinner) {
         // Non-blocking rendering: add tiles in small chunks per frame so the progress bar can animate
         if (Content == null) return;
         Content.getChildren().clear();

        // Group cromos by team in the appearance order from DataLoader and flatten preserving order
        List<Cromo> all = new ArrayList<>(col.getCromos());
        // Apply filters: type, favorites and team (team comes from currentTeamSelected)
        List<Cromo> filtered = new ArrayList<>();
        String teamFilter = currentTeamSelected == null ? null : currentTeamSelected;
        if (teamFilter != null && "Todos".equalsIgnoreCase(teamFilter)) teamFilter = null;
        for (Cromo c : all) {
            try {
                if (c == null) continue;
                // filter by TipoCarta if requested
                if (filtro != null && c.getTipoCarta() != filtro) continue;
                // filter by favoritos only
                if (favoritosOnly && !c.isFavorito()) continue;
                // filter by team if selected
                if (teamFilter != null) {
                    String nombre = c.getEquipo() != null ? c.getEquipo().getNombre() : null;
                    if (nombre == null || !nombre.equals(teamFilter)) continue;
                }
                filtered.add(c);
            } catch (Exception ignored) {}
        }
        // use filtered list for subsequent grouping/rendering
        List<Cromo> sourceList = filtered;
        if (sourceList == null || sourceList.isEmpty()) {
            try { if (Content != null) Content.getChildren().clear(); } catch (Exception ignored) {}
            String why = "La colección " + col.getAnio() + " no contiene cromos.";
            if (filtro != null) why = "No hay cromos de tipo " + filtro + " en la colección " + col.getAnio() + ".";
            else if (favoritosOnly) why = "No hay cromos marcados como favoritos en la colección " + col.getAnio() + ".";
            else if (currentTeamSelected != null && !"Todos".equalsIgnoreCase(currentTeamSelected)) why = "No hay cromos del equipo '" + currentTeamSelected + "' en la colección " + col.getAnio() + ".";
            Label empty = new Label(why);
            try { empty.setStyle("-fx-font-size:16px; -fx-text-fill: #444; -fx-padding: 20;"); Content.getChildren().add(empty); } catch (Exception ignored) {}
            return;
        }

        java.util.Map<String, List<Cromo>> byTeam = new java.util.LinkedHashMap<>();
        for (Cromo c : sourceList) {
            try {
                String team = c != null && c.getEquipo() != null ? c.getEquipo().getNombre() : "Sin equipo";
                byTeam.computeIfAbsent(team, k -> new ArrayList<>()).add(c);
            } catch (Exception ignored) {}
        }

        List<Cromo> flattened = new ArrayList<>();
        for (java.util.Map.Entry<String, List<Cromo>> e : byTeam.entrySet()) flattened.addAll(e.getValue());

         final int chunkSize = 8; // number of tiles added per frame — tune for smoothness
         final java.util.Iterator<Cromo> it = flattened.iterator();

         // ensure spinner is visible and animating during render only if requested
         if (showSpinner) {
             showSpinnerNowOrFallback();
             // Ensure the progress bar is visible for rendering progress as well
             try { if (progressBar != null) { progressBar.setVisible(true); progressBar.setManaged(true); progressBar.setProgress(0); } } catch (Exception ignored) {}
             try { if (progressLabel != null) progressLabel.setText("Renderizando cromos... 0%"); } catch (Exception ignored) {}
         }

         Timeline renderTimeline = new Timeline();
         renderTimeline.setCycleCount(Timeline.INDEFINITE);
         KeyFrame kf = new KeyFrame(Duration.millis(16), ev -> {
            int added = 0;
            while (it.hasNext() && added < chunkSize) {
                Cromo c = it.next();
                try {
                    Node tile = CromoControlHover.createLightweightTile(c);
                    // mark with an id so drag/drop can reference it
                    try { tile.getProperties().put("cromoId", c != null ? (c.getRutaImagen() != null ? c.getRutaImagen() : c.getNombre()) : String.valueOf(System.identityHashCode(tile))); } catch (Exception ignored) {}

                    // Attach drag handlers to allow the user to reorder tiles via drag-and-drop
                    try {
                        tile.setOnDragDetected(evt -> {
                            try {
                                Node srcNode = (Node) evt.getSource();
                                Dragboard db = srcNode.startDragAndDrop(TransferMode.MOVE);
                                ClipboardContent content = new ClipboardContent();
                                String id = (String) srcNode.getProperties().get("cromoId");
                                content.putString(id != null ? id : "");
                                db.setContent(content);
                                dragSourceNode = srcNode;
                                dragSourceId = id;
                            } catch (Exception ignored) {}
                            evt.consume();
                        });

                        tile.setOnDragOver(evt -> {
                            try {
                                Node targetNode = (Node) evt.getSource();
                                if (evt.getGestureSource() != targetNode && evt.getDragboard() != null && evt.getDragboard().hasString()) {
                                    evt.acceptTransferModes(TransferMode.MOVE);
                                }
                            } catch (Exception ignored) {}
                            evt.consume();
                        });

                        tile.setOnDragEntered(evt -> { try { Node targetNode = (Node) evt.getSource(); if (evt.getGestureSource() != targetNode) targetNode.setOpacity(0.6); } catch (Exception ignored) {} });
                        tile.setOnDragExited(evt -> { try { Node targetNode = (Node) evt.getSource(); targetNode.setOpacity(1.0); } catch (Exception ignored) {} });

                        tile.setOnDragDropped(evt -> {
                            try {
                                Dragboard db = evt.getDragboard();
                                boolean success = false;
                                if (db != null && db.hasString() && dragSourceNode != null) {
                                    Pane parent = (Pane) ((Node) evt.getSource()).getParent();
                                    if (parent != null) {
                                        int sourceIndex = parent.getChildren().indexOf(dragSourceNode);
                                        int targetIndex = parent.getChildren().indexOf((Node) evt.getSource());
                                        if (sourceIndex >= 0 && targetIndex >= 0) {
                                            parent.getChildren().remove(dragSourceNode);
                                            int insertAt = targetIndex;
                                            // If source was before target, after removal the target index will shift left by 1
                                            if (sourceIndex < targetIndex) insertAt = Math.max(0, targetIndex);
                                            parent.getChildren().add(insertAt, dragSourceNode);
                                            success = true;
                                        }
                                    }
                                }
                                evt.setDropCompleted(success);
                            } catch (Exception ignored) {}
                            evt.consume();
                        });

                        tile.setOnDragDone(evt -> { try { dragSourceNode = null; dragSourceId = null; Node srcNode = (Node) evt.getSource(); srcNode.setOpacity(1.0); } catch (Exception ignored) {} evt.consume(); });

                    } catch (Exception ignored) {}

                    try { tile.getProperties().put("cromoRuta", c != null ? c.getRutaImagen() : ""); } catch (Exception ignored) {}
                    Content.getChildren().add(tile);
                } catch (Throwable t) {
                    try { System.err.println("Failed to create component tile: " + t.getMessage()); } catch (Exception ignored) {}
                }
                added++;

                // Update rendering progress after each tile added
                try {
                    int total = flattened.size();
                    int done = Content.getChildren().size();
                    double prog = total == 0 ? 1.0 : ((double) done) / ((double) total);
                    if (progressBar != null) progressBar.setProgress(prog);
                    if (progressLabel != null) progressLabel.setText("Renderizando cromos... " + (int) Math.round(prog * 100.0) + "%");
                } catch (Exception ignored) {}
            }
            if (!it.hasNext()) {
                renderTimeline.stop();
                // finalize layout and stop progress
                try {
                    Content.applyCss(); Content.layout();
                    System.out.println("[RENDER COMPLETE] children=" + Content.getChildren().size());
                } catch (Exception ignored) {}
                try { stopProgressAnimation(); } catch (Exception ignored) {}
                // Do NOT hide spinner immediately here. stopProgressAnimation() will call
                // hideSpinnerAfterMinDuration() which ensures the spinner remains visible
                // at least MIN_SPINNER_MS to satisfy the minimum display requirement.
                 try {
                     if (progressBar != null) {
                         progressBar.setVisible(false);
                         progressBar.setManaged(false);
                         System.out.println("[UI DEBUG] hiding progressBar; managed=" + progressBar.isManaged() + " visible=" + progressBar.isVisible());
                     }
                 } catch (Exception ignored) {}
                  }
             });
             renderTimeline.getKeyFrames().add(kf);
             renderTimeline.play();
     }

    /**
     * Variante que acepta el TitledPane fuente para poder colapsarlo si la
     * colección solicitada no existe.
     *
     * @param anio Año solicitado.
     * @param filtro Filtro por tipo; puede ser null.
     * @param favoritosOnly true para mostrar sólo favoritos.
     * @param teamRequested Equipo solicitado; puede ser null.
     * @param showSpinner true para mostrar el spinner.
     * @param sourcePane TitledPane fuente que inició la petición; puede ser null.
     */
    private void mostrarCromosDeColeccion(int anio, TipoCarta filtro, boolean favoritosOnly, String teamRequested, boolean showSpinner, TitledPane sourcePane) {
        // Delegate to the existing implementation to perform the normal loading/rendering work
        mostrarCromosDeColeccion(anio, filtro, favoritosOnly, teamRequested, showSpinner);

        // Additionally, once collections are loaded, if the requested year doesn't exist collapse the source TitledPane
        try {
            ensureCollectionsLoadedAndThen(() -> {
                try {
                    boolean exists = false;
                    try {
                        exists = (colecciones != null) && colecciones.stream().anyMatch(c -> c != null && c.getAnio() == anio);
                    } catch (Exception ignored) {}

                    if (!exists && sourcePane != null) {
                        Platform.runLater(() -> {
                            try { sourcePane.setExpanded(false); } catch (Exception ignored) {}
                        });
                    }
                } catch (Exception ignored) {}
            }, showSpinner);
        } catch (Exception ignored) {}
    }

    /**
     * Vincula el header (título) de un TitledPane para que al hacer clic se
     * cargue la colección correspondiente.
     *
     * @param tp TitledPane cuyo header se debe vincular; si es null no hace nada.
     */
    private void bindTitledPane(TitledPane tp) {
        if (tp == null) return;

        // Try to attach the handler to the header node ('.title') so clicks on the header trigger loading
        Runnable attachHeader = () -> {
            try {
                Node header = tp.lookup(".title");
                if (header != null) {
                    header.setOnMouseClicked(evt -> {
                        try {
                            Integer year = parseYearFromId(tp.getId());
                            if (year != null) {
                                // Show spinner/progress when the user explicitly clicks the year header
                                boolean showSpinnerForThisYear = true;
                                // Pass the TitledPane so we can collapse it if the collection does not exist
                                mostrarCromosDeColeccion(year, null, false, null, showSpinnerForThisYear, tp);
                            }
                        } catch (Exception ignored) {}
                    });
                }
            } catch (Exception ignored) {}
        };

        // If scene is not yet set, add a listener; otherwise attach immediately.
        if (tp.getScene() == null) {
            tp.sceneProperty().addListener((obs, oldS, newS) -> {
                if (newS != null) Platform.runLater(attachHeader);
            });
        } else {
            Platform.runLater(attachHeader);
        }
    }

    /**
     * Extrae un año entero desde un id de nodo que contenga dígitos (por ejemplo "23" o "2023").
     *
     * @param id Id del nodo que puede contener dígitos.
     * @return Integer con el año parseado o null si no se puede determinar.
     */
    private Integer parseYearFromId(String id) {
        if (id == null) return null;
        String digits = id.replaceAll("\\D", "");
        if (digits.isEmpty()) return null;
        try {
            if (digits.length() <= 2) return 2000 + Integer.parseInt(digits);
            return Integer.parseInt(digits);
        } catch (NumberFormatException ex) { return null; }
    }
}
