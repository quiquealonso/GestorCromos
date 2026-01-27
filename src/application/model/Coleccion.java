package application.model;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Entidad que representa un álbum o temporada completa de cromos.
 * <p>
 * Esta clase organiza los cromos por año y proporciona mecanismos reactivos 
 * (mediante {@link ObservableList}) para la gestión de la colección. Actúa como 
 * el modelo de datos principal para las vistas de estadísticas y galerías.
 * </p>
 *
 * @author Quique Alonso
 * @version 1.0
 */
public class Coleccion {

    /** * Identificador temporal de la colección. 
     * <p>Representa la temporada o año de lanzamiento de los cromos.</p> 
     */
    private int anio;

    /** * Contenedor reactivo de cromos. 
     * <p>Permite la vinculación directa con componentes visuales de JavaFX como ListView o TableView.</p> 
     */
    private ObservableList<Cromo> cromos;

    /**
     * Constructor principal de la colección.
     * <p>Inicializa la lista de cromos como un {@code observableArrayList} vacío.</p>
     *
     * @param anio El año asociado a la nueva colección.
     */
    public Coleccion(int anio) {
        this.anio = anio;
        this.cromos = FXCollections.observableArrayList();
    }

    // ------------------------
    // MÉTODOS DE GESTIÓN Y FILTRADO
    // ------------------------

    /**
     * Incorpora un nuevo elemento a la colección actual.
     * <h4>Persistencia en Memoria</h4>
     * <p>
     * Al añadir un cromo a la lista observable, se disparan automáticamente los 
     * eventos de actualización en cualquier vista que esté escuchando esta colección.
     * </p>
     *
     * @param cromo La instancia de {@link Cromo} a registrar.
     */
    public void agregarCromo(Cromo cromo) {
        cromos.add(cromo);
    }

    /**
     * Genera una vista filtrada basada en la categoría técnica del cromo.
     * <h4>Filtrado Funcional</h4>
     * <p>
     * Utiliza predicados internos de JavaFX para devolver una lista que solo 
     * contiene cromos de un {@link TipoCarta} específico (ej. Oro, Ídolo, etc.).
     * </p>
     *
     * @param tipo El criterio de tipo para el filtrado.
     * @return Una {@link ObservableList} que envuelve los resultados coincidentes.
     */
    public ObservableList<Cromo> filtrarPorTipo(TipoCarta tipo) {
        return cromos.filtered(c -> c.getTipoCarta() == tipo);
    }

    /**
     * Obtiene el volumen total de la colección.
     * @return Cantidad total de registros de cromos, poseídos o no.
     */
    public long contarCromos() {
        return cromos.size();
    }

    /**
     * Calcula el progreso real de la colección.
     * <h4>Métrica de Posesión</h4>
     * <p>
     * Realiza un recuento mediante <i>streams</i> de todos los cromos cuya 
     * propiedad {@code isLoTengo()} sea verdadera. Este valor es la base para 
     * los cálculos de porcentaje en la interfaz.
     * </p>
     *
     * @return Número de cromos marcados como "en posesión".
     */
    public long contarCromosQueTengo() {
        return cromos.stream().filter(Cromo::isLoTengo).count();
    }

    /**
     * Recupera los cromos pertenecientes a un club específico.
     * <h4>Organización por Equipos</h4>
     * <p>
     * Este método es vital para la navegación por carpetas o secciones de la 
     * interfaz, permitiendo aislar la plantilla de un {@link Equipo} concreto.
     * </p>
     *
     * @param e El equipo objetivo para el filtrado.
     * @return Lista observable con los cromos del equipo seleccionado.
     */
    public ObservableList<Cromo> filtrarPorEquipo(Equipo e) {
        return cromos.filtered(c -> c.getEquipo().equals(e));
    }

    // ------------------------
    // MÉTODOS DE ACCESO (GETTERS/SETTERS)
    // ------------------------

    /** @return El año de la temporada. */
    public int getAnio() { return anio; }

    /** @param anio El nuevo año de la colección. */
    public void setAnio(int anio) { this.anio = anio; }

    /** @return El listado completo de cromos. */
    public ObservableList<Cromo> getCromos() { return cromos; }

    /** @param cromos Nueva lista observable para reemplazar la actual. */
    public void setCromos(ObservableList<Cromo> cromos) { this.cromos = cromos; }
}