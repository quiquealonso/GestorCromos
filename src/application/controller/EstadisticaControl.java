package application.controller;

import application.model.Cromo;
import application.model.Estadistica;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.event.ActionEvent;

/**
 * Controlador encargado de la visualización detallada de las métricas de un cromo individual.
 * <p>
 * Esta clase gestiona una vista de detalle donde se exponen los atributos específicos, 
 * la información del equipo y los valores estadísticos que definen a un cromo dentro 
 * de la colección.
 * </p>
 *
 * <h2>Panel de Información Individual</h2>
 * <ul>
 * <li>Exhibición de identidad (Nombre y Equipo).</li>
 * <li>Visualización de indicadores de rendimiento o rareza.</li>
 * <li>Interfaz de cierre y retorno a la galería principal.</li>
 * </ul>
 *
 * @author Quique Alonso
 * @version 1.0
 * @see application.model.Cromo
 * @see MainControl
 */
public class EstadisticaControl {

	/**
     * Label que muestra el nombre del cromo.
     */
    @FXML
    private Label lblNombre;

    /**
     * Label que muestra el nombre del equipo del cromo. Muestra "-" si el equipo es null.
     */
    @FXML
    private Label lblEquipo;

    /**
     * Label que muestra el número de partidos disputados.
     */
    @FXML
    private Label lblPartidos;

    /**
     * Label que muestra el número de goles.
     */
    @FXML
    private Label lblGoles;

    /**
     * Label que muestra el número de asistencias.
     */
    @FXML
    private Label lblAsistencias;

    /**
     * Label que muestra la valoración (rating) del cromo formateada con dos decimales.
     */
    @FXML
    private Label lblValoracion;

    /**
     * Botón que cierra la ventana de estadísticas al pulsarlo.
     */
    @FXML
    private Button btnCerrar;

    /**
     * Referencia al modelo de datos que se está visualizando actualmente.
     * <p>
     * Este objeto actúa como la fuente de datos única para todos los componentes de la interfaz. 
     * Se mantiene en estado {@code null} hasta que el controlador principal invoca 
     * {@link #setCromo(Cromo)}, momento en el que se sincronizan las etiquetas visuales.
     * </p>
     * * <h4>Gestión de Estado</h4>
     * <ul>
     * <li><b>Ciclo de Vida:</b> Su valor debe ser asignado inmediatamente después de la carga del FXML.</li>
     * <li><b>Persistencia:</b> Las modificaciones realizadas en la vista no afectan a este objeto a menos que 
     * se implemente una lógica de guardado explícita.</li>
     * </ul>
     */
    private Cromo cromo;

    /**
     * Realiza la vinculación de datos entre el modelo Cromo y la interfaz gráfica.
     * <p>
     * Este método transfiere la información del objeto {@link application.model.Cromo} 
     * a las etiquetas de texto de la vista. Maneja de forma segura tanto la ausencia 
     * de datos como la posible falta de inicialización de los componentes visuales.
     * </p>
     *
     * <h4>Lógica de Formateo y Resiliencia</h4>
     * <ul>
     * <li><b>Validación FXML:</b> Verifica que los componentes inyectados por {@code @FXML} 
     * no sean nulos para prevenir errores de carga del archivo descriptivo.</li>
     * <li><b>Tratamiento de Nulos:</b> Si el equipo o las estadísticas no están definidos, 
     * el sistema utiliza el carácter {@code "-"} como marcador de posición.</li>
     * <li><b>Precisión Numérica:</b> La valoración se formatea estéticamente con dos 
     * posiciones decimales.</li>
     * </ul>
     *
     * @param c Instancia de {@link application.model.Cromo} cuyos datos se procesarán.
     * @throws IllegalStateException Si el método es invocado antes de que el 
     * {@code FXMLLoader} haya vinculado los componentes de la vista.
     */
    public void setCromo(Cromo c) {
        this.cromo = c;
        if (cromo == null) return;
        if (lblNombre == null || lblEquipo == null || lblPartidos == null || lblGoles == null
                || lblAsistencias == null || lblValoracion == null) {
            throw new IllegalStateException("Controles FXML no inicializados: asegurarse de cargar el FXML antes de llamar a setCromo().");
        }
        lblNombre.setText(cromo.getNombre());
        lblEquipo.setText(cromo.getEquipo() != null ? cromo.getEquipo().getNombre() : "-");
        Estadistica est = cromo.getEstadistica();
        if (est != null) {
            lblPartidos.setText(Integer.toString(est.getPartidos()));
            lblGoles.setText(Integer.toString(est.getGoles()));
            lblAsistencias.setText(Integer.toString(est.getAsistencias()));
            lblValoracion.setText(String.format("%.2f", est.getValoracion()));
        } else {
            lblPartidos.setText("-");
            lblGoles.setText("-");
            lblAsistencias.setText("-");
            lblValoracion.setText("-");
        }
    }

    /**
     * Gestiona el evento de cierre de la interfaz de estadísticas.
     * <p>
     * Este método localiza de forma dinámica la ventana contenedora (Stage) a través 
     * de la jerarquía de componentes del botón de cierre y procede a su finalización.
     * </p>
     *
     * <h4>Lógica de Cierre Seguro</h4>
     * <ul>
     * <li><b>Resolución de Jerarquía:</b> Accede al {@link javafx.stage.Stage} mediante el camino 
     * {@code btnCerrar -> Scene -> Window}, evitando acoplamientos innecesarios.</li>
     * <li><b>Validación de Contexto:</b> Verifica la existencia de la escena y la ventana 
     * antes de intentar la operación para prevenir fallos en entornos de ejecución inestables.</li>
     * </ul>
     *
     * @param event Instancia de {@link javafx.event.ActionEvent} disparada por la interacción del usuario.
     * @throws IllegalStateException Si los componentes visuales o la referencia a la ventana 
     * no son accesibles en el momento de la llamada.
     * @throws ClassCastException Si la ventana que contiene la escena no es una instancia 
     * válida de {@link javafx.stage.Stage}.
     */
    @FXML
    void cerrar(ActionEvent event) {
        if (btnCerrar == null || btnCerrar.getScene() == null || btnCerrar.getScene().getWindow() == null) {
            throw new IllegalStateException("No se puede cerrar la ventana: btnCerrar o su ventana no están disponibles.");
        }
        Stage s = (Stage) btnCerrar.getScene().getWindow();
        s.close();
    }
}