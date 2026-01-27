package application.model;

/**
 * Modelo de datos fundamental que representa un Cromo individual.
 * <p>
 * Esta clase encapsula tanto la información estática del cromo (nombre, equipo, tipo) 
 * como el estado dinámico dentro de la colección del usuario (precio, posesión, estadísticas). 
 * Actúa como el nexo de unión entre el motor de persistencia y la interfaz gráfica.
 * </p>
 *
 * <h4>Atributos de Identificación y Juego</h4>
 * <ul>
 * <li><b>Datos Personales:</b> Nombre del profesional y su demarcación o {@code posicion}.</li>
 * <li><b>Vínculos Deportivos:</b> Asociación con un {@link Equipo} y una categoría técnica en {@link TipoCarta}.</li>
 * <li><b>Contexto Temporal:</b> El {@code anio} determina la edición o temporada del cromo.</li>
 * </ul>
 *
 * <h4>Atributos de Coleccionismo y Multimedia</h4>
 * <ul>
 * <li><b>Estado de Colección:</b> Seguimiento de posesión ({@code loTengo}) y marcado de favoritos.</li>
 * <li><b>Valoración Económica:</b> Gestión de costes mediante el atributo {@code precio}.</li>
 * <li><b>Recursos Gráficos:</b> Referencia a la {@code rutaImagen} para el {@code ImageLoader}.</li>
 * </ul>
 *
 * @author Quique Alonso
 * @version 1.0
 */
public class Cromo {

	/** Identidad del jugador o entrenador representado en la estampa. */
    private String nombre; 

    /** Club o selección nacional al que pertenece el cromo. */
    private Equipo equipo;

    /** Clasificación del cromo según su rareza o categoría (Ej: Básico, Ídolo, Supercrack). */
    private TipoCarta tipoCarta;

    /** Año de edición de la colección. */
    private int anio;

    /** Valor monetario estimado o precio de adquisición del cromo. */
    private double precio;

    /** * Flag de estado de posesión. 
     * <p>{@code true} si el usuario ya ha incorporado este cromo a su álbum físico.</p> 
     */
    private boolean loTengo;

    /** * Descriptor de ruta del recurso gráfico. 
     * <p>Utilizado por el sistema de carga asíncrona para localizar la imagen en disco o recursos.</p> 
     */
    private String rutaImagen;

    /** * Datos analíticos de rendimiento. 
     * <p>Objeto opcional que contiene las métricas para las gráficas de barras.</p> 
     */
    private Estadistica estadistica;

    /** * Descripción textual de la ubicación táctica en el campo. 
     * <p>Ejemplo: "Portero", "Delantero", "Entrenador".</p> 
     */
    private String posicion;

    /** * Marcador de preferencia del usuario. 
     * <p>Permite destacar cromos específicos dentro de la galería general.</p> 
     */
    private boolean favorito;

    /**
     * Constructor completo para la instanciación parametrizada de un Cromo.
     * <p>
     * Se utiliza principalmente durante el proceso de carga de datos inicial 
     * (deserialización) para reconstruir el estado completo del objeto desde 
     * la persistencia.
     * </p>
     *
     * @param nombre      Identidad nominal del sujeto.
     * @param equipo      Instancia de {@link Equipo} vinculada.
     * @param tipoCarta   Clasificación técnica (rareza/categoría).
     * @param anio        Edición cronológica.
     * @param precio      Valoración de mercado asignada.
     * @param loTengo     Estado de posesión inicial.
     * @param rutaImagen  Localizador de recurso gráfico.
     * @param estadistica Contenedor de métricas de rendimiento (puede ser {@code null}).
     * @param posicion    Demarcación táctica (ej: "Mediocentro").
     * @param favorito    Estado de preferencia del usuario.
     */
    public Cromo(String nombre, Equipo equipo, TipoCarta tipoCarta, int anio, double precio, boolean loTengo,
            String rutaImagen, Estadistica estadistica, String posicion, boolean favorito) {
        this.nombre = nombre;
        this.equipo = equipo;
        this.tipoCarta = tipoCarta;
        this.anio = anio;
        this.precio = precio;
        this.loTengo = loTengo;
        this.rutaImagen = rutaImagen;
        this.estadistica = estadistica;
        this.posicion = posicion;
        this.favorito = favorito;
    }
    

    /**
     * @return {@code true} si el cromo ha sido destacado por el usuario.
     */
    public boolean isFavorito() { return favorito; }

    /**
     * Actualiza el marcador de preferencia.
     * @param favorito {@code true} para destacar el cromo.
     */
    public void setFavorito(boolean favorito) { this.favorito = favorito; }

    /**
     * Obtiene la posición táctica o rol del cromo.
     * @return Cadena descriptiva de la demarcación.
     */
    public String getPosicion() { return posicion; }

    /**
     * Define la posición en el campo.
     * @param posicion Nueva descripción de la posición.
     */
    public void setPosicion(String posicion) { this.posicion = posicion; }

    /** @return El nombre del jugador o profesional. */
    public String getNombre() { return nombre; }

    /** @param nombre El nombre a asignar. */
    public void setNombre(String nombre) { this.nombre = nombre; }

    /** @return El objeto {@link Equipo} propietario del cromo. */
    public Equipo getEquipo() { return equipo; }

    /** @param equipo El nuevo equipo a asociar. */
    public void setEquipo(Equipo equipo) { this.equipo = equipo; }

    /** @return La categoría actual del cromo. */
    public TipoCarta getTipoCarta() { return tipoCarta; }

    /** @param tipoCarta El nuevo {@link TipoCarta} a establecer. */
    public void setTipoCarta(TipoCarta tipoCarta) { this.tipoCarta = tipoCarta; }

    /** @return El año de edición. */
    public int getAnio() { return anio; }

    /** @param anio El año de la temporada. */
    public void setAnio(int anio) { this.anio = anio; }

    /** @return El precio de mercado actual. */
    public double getPrecio() { return precio; }

    /** @param precio Nuevo valor económico. */
    public void setPrecio(double precio) { this.precio = precio; }

    /**
     * Comprueba la disponibilidad del cromo en la colección física.
     * @return {@code true} si el usuario posee el cromo.
     */
    public boolean isLoTengo() { return loTengo; }

    /**
     * Cambia el estado de posesión.
     * @param loTengo {@code true} para marcar como obtenido.
     */
    public void setLoTengo(boolean loTengo) { this.loTengo = loTengo; }

    /**
     * Recupera la ubicación del archivo de imagen.
     * <h4>Uso en ImageLoader</h4>
     * <p>
     * Esta ruta es procesada por el cargador asíncrono para resolver el 
     * {@code InputStream} correspondiente.
     * </p>
     * @return Ruta relativa o nombre del recurso.
     */
    public String getRutaImagen() { return rutaImagen; }

    /** @param rutaImagen Nueva ruta al recurso gráfico. */
    public void setRutaImagen(String rutaImagen) { this.rutaImagen = rutaImagen; }

    /**
     * Obtiene el desglose estadístico.
     * @return Instancia de {@link Estadistica} o {@code null} si es un cromo sin datos (ej: Escudo).
     */
    public Estadistica getEstadistica() { return estadistica; }

    /** @param estadistica Nuevas métricas a asignar. */
    public void setEstadistica(Estadistica estadistica) { this.estadistica = estadistica; }

    /**
     * Genera una representación textual jerárquica del objeto Cromo.
     * <p>
     * Este método es esencial para labores de depuración (debugging) y auditoría 
     * en el log del sistema (especialmente cuando {@code VERBOSE_LOG} está activo 
     * en el {@code ImageLoader}). Incluye los atributos clave de identificación, 
     * estado de posesión y referencias a objetos complejos asociados.
     * </p>
     * * <h4>Detalle de la Salida</h4>
     * <ul>
     * <li><b>Campos Simples:</b> Nombre, año, precio y posesión.</li>
     * <li><b>Composición:</b> Invoca recursivamente los métodos {@code toString()} 
     * de {@link Equipo}, {@link TipoCarta} y {@link Estadistica}.</li>
     * </ul>
     *
     * @return Cadena de texto formateada con el estado actual de todas las propiedades.
     */
    @Override
    public String toString() {
        return "Cromo{" + "nombre='" + nombre + '\'' + ", equipo=" + equipo + ", tipoCarta=" + tipoCarta + ", anio="
                + anio + ", precio=" + precio + ", loTengo=" + loTengo + ", rutaImagen='" + rutaImagen + '\''
                + ", estadistica=" + estadistica + '}';
    }
}