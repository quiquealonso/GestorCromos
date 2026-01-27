package application.model;

/**
 * Entidad que cuantifica el rendimiento deportivo asociado a un Cromo.
 * <p>
 * Almacena métricas de desempeño estándar (partidos, goles, asistencias) y una 
 * calificación global. Esta clase actúa como un objeto de valor opcional dentro 
 * de {@link Cromo}, permitiendo separar los datos biográficos de los estadísticos.
 * </p>
 *
 * <h4>Uso en la Interfaz</h4>
 * <p>
 * Los valores de esta clase son consumidos habitualmente por controladores de 
 * visualización de datos para generar gráficos comparativos o indicadores de nivel.
 * </p>
 *
 * @author Quique Alonso
 * @version 1.0
 */
public class Estadistica {

    /** Volumen total de encuentros disputados en la temporada. */
    private int partidos;

    /** Cantidad de tantos marcados por el jugador. */
    private int goles;

    /** Número de pases de gol realizados. */
    private int asistencias;

    /** * Calificación de desempeño general. 
     * <p>Escala sugerida: 0.0 a 10.0 puntos.</p> 
     */
    private double valoracion;

    /**
     * Constructor por defecto.
     * <p>Inicializa una instancia con todas las métricas en cero.</p>
     */
    public Estadistica() {}

    /**
     * Constructor parametrizado para la asignación completa de métricas.
     *
     * @param partidos    Número de partidos oficiales jugados.
     * @param goles       Total de goles anotados.
     * @param asistencias Total de asistencias proporcionadas.
     * @param valoracion  Puntuación de calidad media (0.0 - 10.0).
     */
    public Estadistica(int partidos, int goles, int asistencias, double valoracion) {
        this.partidos = partidos;
        this.goles = goles;
        this.asistencias = asistencias;
        this.valoracion = valoracion;
    }

    /** @return El recuento de partidos jugados. */
    public int getPartidos() { return partidos; }

    /** @param partidos Cantidad de partidos a registrar. */
    public void setPartidos(int partidos) { this.partidos = partidos; }

    /** @return El total de goles marcados. */
    public int getGoles() { return goles; }

    /** @param goles Cantidad de goles a registrar. */
    public void setGoles(int goles) { this.goles = goles; }

    /** @return El número de asistencias registradas. */
    public int getAsistencias() { return asistencias; }

    /** @param asistencias Cantidad de asistencias a registrar. */
    public void setAsistencias(int asistencias) { this.asistencias = asistencias; }

    /** @return La valoración media del profesional. */
    public double getValoracion() { return valoracion; }

    /** @param valoracion Nueva puntuación de rendimiento. */
    public void setValoracion(double valoracion) { this.valoracion = valoracion; }

    /**
     * Genera un resumen textual de las métricas.
     * <p>Utilizado primordialmente para diagnósticos y depuración en consola.</p>
     *
     * @return Cadena formateada con el desglose de valores.
     */
    @Override
    public String toString() {
        return "Estadistica{" +
                "partidos=" + partidos +
                ", goles=" + goles +
                ", asistencias=" + asistencias +
                ", valoracion=" + valoracion +
                '}';
    }
}