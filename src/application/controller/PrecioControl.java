package application.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import application.model.Cromo;

/**
 * Controlador de interfaz para la visualización detallada de costes.
 * <p>
 * Gestiona la lógica de presentación de la "tarjeta de precio" de un cromo, 
 * vinculando el modelo {@link application.model.Cromo} con una vista FXML específica. 
 * Se encarga del formateo de moneda y la disposición de etiquetas nominales.
 * </p>
 *
 * <h4>Ciclo de Vida y Uso</h4>
 * <p>
 * Este controlador es instanciado típicamente de forma dinámica (por ejemplo, 
 * dentro de una galería o un diálogo de detalles). La vinculación de datos 
 * se realiza mediante una llamada explícita a {@link #setCromo(Cromo)} tras 
 * la carga del archivo FXML.
 * </p>
 *
 * @author Quique Alonso
 * @version 1.0
 * @since 1.0
 */
public class PrecioControl {

    /**
     * Descriptor nominal del recurso.
     * <p>Muestra el nombre identificativo del cromo en la cabecera de la tarjeta.</p>
     */
    @FXML
    private Label lblNombre;

    /**
     * Indicador de valor económico.
     * <p>
     * Presenta el precio del cromo utilizando una máscara de formato de 
     * moneda europea (dos decimales y sufijo de unidad).
     * </p>
     */
    @FXML
    private Label lblPrecio;

    /**
     * Etiqueta descriptiva estática.
     * <p>Texto informativo definido en el diseño visual que no varía con el modelo.</p>
     */
    @FXML
    private Label texto1;

    /**
     * Etiqueta descriptiva estática secundaria.
     * <p>Complemento visual del diseño FXML para la estructuración de la información.</p>
     */
    @FXML
    private Label texto2;

    /**
     * Sincroniza la vista con los datos del modelo proporcionado.
     * <p>
     * Este método realiza la inyección de datos en los nodos del grafo de escena. 
     * Incluye una lógica de formateo para el precio y validaciones de seguridad 
     * para evitar excepciones de puntero nulo (NPE) si el FXML no se cargó correctamente.
     * </p>
     *
     * <h4>Formateo de Salida</h4>
     * <ul>
     * <li><b>Nombre:</b> Asignación directa de cadena.</li>
     * <li><b>Precio:</b> Transformación numérica a cadena mediante {@code "PVP %.2f€"}.</li>
     * </ul>
     *
     * @param c La entidad {@link application.model.Cromo} con la información a representar. 
     * Si es {@code null}, la operación se aborta de forma segura.
     */
    public void setCromo(Cromo c) {
        if (c == null) return;
        if (lblNombre != null) lblNombre.setText(c.getNombre());
        if (lblPrecio != null) {
            // Se aplica formato localizado para asegurar la visualización de céntimos
            lblPrecio.setText(String.format("PVP %.2f€", c.getPrecio()));
        }
    }
}