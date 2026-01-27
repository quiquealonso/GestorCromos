package application.model;

/**
 * Entidad que representa un Club o Selección Nacional.
 * <p>
 * Este objeto actúa como una referencia categórica para los cromos. Además de 
 * almacenar la identidad nominal del equipo, contiene la ruta al recurso gráfico 
 * de su escudo o emblema oficial.
 * </p>
 *
 * <h4>Uso en el Ecosistema</h4>
 * <ul>
 * <li><b>Resolución de Archivos:</b> El nombre del equipo es utilizado por 
 * {@code ImageLoader} para localizar imágenes en directorios específicos.</li>
 * <li><b>Identidad Visual:</b> Proporciona el recurso necesario para mostrar 
 * el logo del club en tarjetas de detalle y cabeceras.</li>
 * </ul>
 *
 * @author Quique Alonso
 * @version 1.0
 */
public class Equipo {

    /** Nombre oficial o comercial del equipo. */
    private String nombre;

    /** * Localizador del recurso gráfico del escudo. 
     * <p>Puede ser una ruta de sistema de archivos o una ruta interna de recursos.</p> 
     */
    private String image;

    /**
     * Constructor parametrizado para la creación de equipos.
     *
     * @param nombre Denominación legible del equipo (ej: "Real Madrid").
     * @param image  Ruta o identificador del recurso para el logo/escudo.
     */
    public Equipo(String nombre, String image) {
        this.nombre = nombre;
        this.image = image;
    }

    /**
     * Recupera el nombre del equipo.
     * @return Cadena con el nombre descriptivo.
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Actualiza la denominación del equipo.
     * @param nombre Nuevo nombre oficial.
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Obtiene el puntero al recurso visual del escudo.
     * @return Ruta de la imagen del equipo.
     */
    public String getImage() {
        return image;
    }

    /**
     * Asigna una nueva ruta para el logo del equipo.
     * @param image Nueva ruta de recurso gráfico.
     */
    public void setImage(String image) {
        this.image = image;
    }

    /**
     * Representación textual simplificada.
     * <p>
     * Se sobreescribe para facilitar la integración con componentes de UI como 
     * ComboBox o etiquetas de texto, devolviendo únicamente el nombre del equipo.
     * </p>
     *
     * @return El nombre del equipo.
     */
    @Override
    public String toString() {
        return nombre;
    }
}