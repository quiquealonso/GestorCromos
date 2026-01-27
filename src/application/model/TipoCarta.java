package application.model;

/**
 * Clasificación categórica de la tipología de cromos.
 * <p>
 * Este enumerado define las distintas series o categorías técnicas a las que puede 
 * pertenecer un {@link Cromo}. Es el eje central para las funciones de filtrado 
 * y organización visual de la colección.
 * </p>
 *
 * <h4>Impacto en el Negocio</h4>
 * <ul>
 * <li><b>Filtrado:</b> Utilizado por {@link Coleccion#filtrarPorTipo(TipoCarta)} para segmentar el álbum.</li>
 * <li><b>Estética:</b> Permite a la interfaz aplicar diferentes estilos o bordes según la rareza de la carta.</li>
 * </ul>
 *
 * @author Quique Alonso
 * @version 1.0
 */
public enum TipoCarta {

    /** * Serie especial de alto valor (Balón de Oro / Best of...). 
     * <p>Representa los cromos de mayor rareza y puntuación en la colección.</p>
     */
    BDO,

    /** * Cromo de serie regular o estándar. 
     * <p>Categoría base para la mayoría de los jugadores de la plantilla.</p>
     */
    NORMAL,

    /** * Ediciones conmemorativas o variantes brillantes. 
     * <p>Incluye cartas con efectos visuales especiales o tiradas limitadas.</p>
     */
    ESPECIAL,

    /** * Representación técnica del cuerpo técnico. 
     * <p>Categoría específica para entrenadores y preparadores, diferenciándolos de los jugadores activos.</p>
     */
    ENTRENADOR
}