package application.controller;

import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.PixelReader;
import javafx.scene.image.ImageView;
import javafx.application.Platform;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Color;

import application.model.Equipo;

import java.io.InputStream;
import java.io.File;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.concurrent.Semaphore;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Motor de gestión y optimización de recursos gráficos de la aplicación.
 * <p>
 * Esta utilidad centraliza la carga de imágenes, implementando un sistema de 
 * caché en memoria y múltiples estrategias de decodificación para equilibrar 
 * el rendimiento de la UI con el consumo de recursos del sistema.
 * </p>
 *
 * <h2>Capacidades de Gestión Gráfica</h2>
 * <ul>
 * <li><b>Caché Inteligente:</b> Almacenamiento en memoria con políticas de limpieza para evitar fugas (Memory Leaks).</li>
 * <li><b>Carga Multi-estrategia:</b> Diferentes niveles de prioridad y velocidad (Standard, Fast, UltraFast).</li>
 * <li><b>Control de Concurrencia:</b> Bloqueos internos para evitar que una misma ruta se decodifique varias veces simultáneamente.</li>
 * <li><b>Tratamiento Post-carga:</b> Normalización de orientación y generación de marcadores de posición (placeholders).</li>
 * </ul>
 *
 * @author Quique Alonso
 * @version 1.0
 * @see javafx.scene.image.Image
 * @see javafx.scene.image.ImageView
 */
public class ImageLoader {
	/**
     * Semáforo de control para la serialización de procesos de decodificación.
     * <h3>Gestión de Recursos Nativos</h3>
     * <p>
     * Limita el acceso concurrente a los decodificadores de imagen del sistema operativo. 
     * Al permitir solo una decodificación simultánea, se previene la fragmentación de la 
     * memoria y se reduce la presión sobre el procesador en galerías con muchos elementos.
     * </p>
     */
    private static final Semaphore decodeSemaphore = new Semaphore(1);

    /**
     * Límite de capacidad para la caché de imágenes en memoria principal.
     */
    private static final int IMAGE_CACHE_MAX = 40;

    /**
     * Almacén de imágenes con política de expulsión por antigüedad de uso (LRU).
     * <h4>Estrategia de Memoria</h4>
     * <p>
     * Utiliza un {@link LinkedHashMap} sincronizado que elimina automáticamente la entrada 
     * más antigua cuando el tamaño excede {@link #IMAGE_CACHE_MAX}. Esto garantiza que las 
     * imágenes más consultadas (como las de la página actual) permanezcan disponibles.
     * </p>
     */
    private static final Map<String, Image> imageCache = Collections.synchronizedMap(
            new LinkedHashMap<String, Image>(16, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Image> eldest) {
                    return size() > IMAGE_CACHE_MAX;
                }
            }
    );
    
    

    /**
     * Interruptor maestro para el diagnóstico del sistema de carga.
     * <p>Cuando está activo ({@code true}), habilita la salida detallada por consola 
     * sobre el ciclo de vida de cada imagen (carga, caché, errores y tiempos).</p>
     */
    private static final boolean VERBOSE_LOG = true;

    /**
     * Registro de auditoría para aciertos de caché.
     * <p>Evita la saturación del log almacenando las rutas que ya han sido 
     * reportadas como "cache hit", asegurando que cada acierto se notifique 
     * una sola vez por ejecución si {@link #VERBOSE_LOG} está activo.</p>
     */
    private static final Set<String> cacheHitLogged = Collections.synchronizedSet(new HashSet<>());

    /**
    * Depósito secundario para patrones de sustitución (Placeholders).
    * <p>Almacena las imágenes de tablero generadas dinámicamente según sus dimensiones. 
    * La clave sigue el formato {@code "{width}x{height}"} para maximizar la reutilización.</p>
    */
   private static final Map<String, Image> placeholderCache = Collections.synchronizedMap(new HashMap<>());

   /**
    * Definición cromática para la base del patrón visual de carga.
    * <p>Tono gris claro utilizado en el tablero de ajedrez inicial.</p>
    */
   private static final Color PLACEHOLDER_COLOR_A = Color.rgb(0xEE, 0xEE, 0xEE);

   /**
    * Definición cromática para el contraste del patrón visual de carga.
    * <p>Tono gris medio que complementa a {@link #PLACEHOLDER_COLOR_A}.</p>
    */
   private static final Color PLACEHOLDER_COLOR_B = Color.rgb(0xDD, 0xDD, 0xDD);

   /**
    * Motor de ejecución asíncrona para la gestión de hilos de carga.
    * <h4>Aislamiento del Hilo de Interfaz (UI)</h4>
    * <p>
    * Utiliza un {@link ExecutorService} configurado con un pool de hilo único ({@code FixedThreadPool(1)}). 
    * Esta arquitectura asegura que la lectura de disco y la decodificación no compitan por recursos 
    * de I/O, evitando micro-tirones en la interfaz de usuario mientras se procesan los cromos.
    * </p>
    */
   private static final ExecutorService imageLoaderExecutor = Executors.newFixedThreadPool(1);

   /**
    * Registro de trazabilidad para la gestión de peticiones activas.
    * <h4>Solución al Problema de Reutilización de Nodos</h4>
    * <p>
    * Emplea un {@link WeakHashMap} sincronizado para asociar cada {@link ImageView} con su 
    * ruta de imagen solicitada más reciente. Al usar referencias débiles, se permite que 
    * el Garbage Collector libere los componentes de la vista si la ventana se cierra, 
    * incluso si hay una carga de imagen pendiente. 
    * </p>
    * <p>
    * <b>Nota:</b> Es fundamental para evitar el error visual donde una imagen antigua aparece 
    * brevemente en un cromo distinto debido al reciclaje de celdas en listas.
    * </p>
    */
   private static final Map<ImageView, String> currentRequests = Collections.synchronizedMap(new WeakHashMap<>());

    /**
     * Map concurrente que almacena CompletableFuture en vuelo para una clave
     * de caché, evitando decodificaciones duplicadas.
     */
    private static final Map<String, CompletableFuture<Image>> inflightLoads = new ConcurrentHashMap<>();

    /**
     * Identificadores de estado para metadatos de nodos.
     * <h4>Propiedades de Control de UI</h4>
     * <ul>
     * <li><b>PROP_FINAL_IMAGE:</b> Marca booleana que indica si el {@link ImageView} 
     * ya contiene la imagen definitiva del cromo.</li>
     * <li><b>PROP_FINAL_IMAGE_KEY:</b> Almacena el identificador único de la imagen 
     * cargada para validar que no haya cambiado durante procesos asíncronos.</li>
     * </ul>
     */
    private static final String PROP_FINAL_IMAGE = "__imageFinalized";
    private static final String PROP_FINAL_IMAGE_KEY = "__imageFinalizedKey";

    /**
     * Sistema de control de frecuencia para la asignación de marcadores.
     * <h4>Prevención de Parpadeo (Anti-Flicker)</h4>
     * <p>
     * Almacena marcas de tiempo asociadas a cada {@link ImageView} para implementar 
     * un mecanismo de <i>throttling</i>. Si una petición de placeholder ocurre 
     * antes de {@link #PLACEHOLDER_THROTTLE_MS} desde la última asignación, la 
     * petición se ignora para estabilizar visualmente la interfaz durante el scroll.
     * </p>
     */
    private static final Map<ImageView, Long> lastPlaceholderSet = Collections.synchronizedMap(new WeakHashMap<>());

    /**
     * Umbral de tiempo mínimo (200ms) entre actualizaciones de estado temporal.
     */
    private static final long PLACEHOLDER_THROTTLE_MS = 200;

    /**
     * Punto de entrada principal para la asignación de recursos gráficos a la interfaz.
     * <p>
     * Este método actúa como una sobrecarga simplificada del cargador maestro. Se encarga 
     * de coordinar la búsqueda del recurso, el reescalado en tiempo de decodificación y 
     * la gestión de errores visuales mediante tooltips.
     * </p>
     *
     * <h4>Flujo de Trabajo del Cargador</h4>
     * <ul>
     * <li><b>Resolución de Ruta:</b> Utiliza el nombre del fichero y el equipo para localizar el recurso en el sistema de archivos.</li>
     * <li><b>Optimización de Memoria:</b> Los parámetros {@code reqWidth} y {@code reqHeight} aseguran que la imagen se decodifique al tamaño exacto de la vista, evitando cargar píxeles innecesarios en el heap de Java.</li>
     * <li><b>Retroalimentación al Usuario:</b> En caso de fallo en la carga, utiliza el {@code rootForTooltip} para notificar visualmente el error.</li>
     * </ul>
     *
     * @param target         Componente {@link javafx.scene.image.ImageView} que recibirá la imagen final.
     * @param ruta           Nombre del archivo de imagen o ruta relativa (soporta valores {@code null}).
     * @param equipo         Objeto {@link application.model.Equipo} para contextualizar la búsqueda en subdirectorios.
     * @param reqWidth       Anchura objetivo para el proceso de muestreo (sampling) de la imagen.
     * @param reqHeight      Altura objetivo para el proceso de muestreo (sampling) de la imagen.
     * @param rootForTooltip Contenedor raíz para el anclaje de mensajes flotantes de diagnóstico.
     */
    public static void loadIntoImageView(ImageView target, String ruta, Equipo equipo, int reqWidth, int reqHeight, BorderPane rootForTooltip) {
        loadIntoImageView(target, ruta, equipo, reqWidth, reqHeight, rootForTooltip, null);
    }

    /**
     * Motor maestro de carga asíncrona con gestión de ciclo de vida y callbacks.
     * <p>
     * Este método implementa la lógica central de renderizado de imágenes, incluyendo 
     * políticas de reuso de componentes, carga en segundo plano, semáforos de 
     * decodificación y gestión de caché en varios niveles.
     * </p>
     *
     * <h4>Sincronización y Prevención de Colisiones</h4>
     * <ul>
     * <li><b>Detección de Reuso:</b> Verifica las propiedades {@code PROP_FINAL_IMAGE} para 
     * determinar si el {@link ImageView} ha sido reciclado y limpiar estados obsoletos.</li>
     * <li><b>Filtro de Duplicados:</b> Utiliza {@code currentRequests} para abortar peticiones 
     * idénticas en curso, ahorrando ciclos de CPU.</li>
     * <li><b>Validación de Identidad:</b> Antes de aplicar la imagen final en el hilo de UI, 
     * comprueba que la {@code cacheKey} siga siendo la esperada para ese componente.</li>
     * </ul>
     *
     * <h4>Estrategia de Búsqueda y Decodificación</h4>
     * <p>
     * El sistema realiza una búsqueda exhaustiva en múltiples prefijos de recursos ({@code /resources/images/}, 
     * {@code /application/resources/...}, etc.), priorizando subcarpetas organizadas por el nombre 
     * del equipo en minúsculas y sin espacios. La decodificación está protegida por un 
     * {@link java.util.concurrent.Semaphore} para evitar picos de consumo de memoria nativa.
     * </p>
     *
     * <h4>Retroalimentación y Estados</h4>
     * <p>
     * Durante la espera, se aplica un <i>placeholder</i> mediante un mecanismo de <i>throttling</i>. 
     * Si la carga falla, se genera un diagnóstico técnico que se inyecta como {@link Tooltip} 
     * en el contenedor raíz proporcionado.
     * </p>
     *
     * @param target         Componente visual de destino.
     * @param ruta           Ruta relativa o nombre del archivo.
     * @param equipo         Modelo de equipo para resolución de subdirectorios.
     * @param reqWidth       Ancho de muestreo para la decodificación.
     * @param reqHeight      Alto de muestreo para la decodificación.
     * @param rootForTooltip Contenedor para mensajes de error (opcional).
     * @param onLoaded       Callback {@link java.util.function.Consumer} que se ejecuta 
     * al completar la carga exitosamente.
     */
    public static void loadIntoImageView(ImageView target, String ruta, Equipo equipo, int reqWidth, int reqHeight, BorderPane rootForTooltip, Consumer<Image> onLoaded) {
        if (target == null) return;
        // If a final image marker is present but corresponds to a different cacheKey, clear it so new loads can proceed.
        // This handles cases where ImageView instances are reused between lightweight/heavy components.
        final String filenameCheck = (ruta != null && !ruta.isBlank()) ? new File(ruta).getName() : "";
        final String teamNameCheck = (equipo != null && equipo.getNombre() != null) ? equipo.getNombre() : "";
        final String normalizedRutaCheck = (ruta != null && !ruta.isBlank()) ? ruta : filenameCheck;
        final String cacheKeyCheck = "default:" + normalizedRutaCheck + "|" + teamNameCheck;
        if (Boolean.TRUE.equals(target.getProperties().get(PROP_FINAL_IMAGE))) {
            Object existing = target.getProperties().get(PROP_FINAL_IMAGE_KEY);
            if (existing == null || !cacheKeyCheck.equals(existing)) {
                // clear stale finalized marker so this ImageView can be reused
                try { target.getProperties().remove(PROP_FINAL_IMAGE); } catch (Exception ignored) {}
                try { target.getProperties().remove(PROP_FINAL_IMAGE_KEY); } catch (Exception ignored) {}
                try { currentRequests.remove(target); } catch (Exception ignored) {}
            } else {
                // same final image already present; nothing to do
                return;
            }
        }
        final String teamName = (equipo != null && equipo.getNombre() != null) ? equipo.getNombre() : "";
        final String filename = (ruta != null && !ruta.isBlank()) ? new File(ruta).getName() : "";
        final String normalizedRuta = (ruta != null && !ruta.isBlank()) ? ruta : filename;
        final String cacheKey = "default:" + normalizedRuta + "|" + teamName;

        // skip duplicate requests for same ImageView
        String prev = currentRequests.get(target);
        if (cacheKey.equals(prev)) {
            if (VERBOSE_LOG) System.out.println("[ImageLoader] duplicate request skipped for key=" + cacheKey);
            return;
        }
        currentRequests.put(target, cacheKey);

        // configure view properties (once)
        runOnFx(() -> {
            try { target.setPreserveRatio(true); } catch (Exception ignored) {}
            try { target.setSmooth(true); } catch (Exception ignored) {}
            try { target.setVisible(true); } catch (Exception ignored) {}
            try { target.setManaged(true); } catch (Exception ignored) {}
            try { target.setFitWidth(reqWidth); } catch (Exception ignored) {}
            try { target.setFitHeight(reqHeight); } catch (Exception ignored) {}
        });

        Image placeholder = createPlaceholderImage(Math.max(10, reqWidth), Math.max(10, reqHeight));
        setPlaceholderThrottled(target, placeholder, cacheKey);

        // quick cache hit
        Image cached = imageCache.get(cacheKey);
        if (cached != null) {
            runOnFx(() -> {
                if (!cacheKey.equals(currentRequests.get(target))) return;
                target.setImage(cached);
                // mark as final so we don't overwrite later
                try { target.getProperties().put(PROP_FINAL_IMAGE, true); } catch (Exception ignored) {}
                try { target.getProperties().put(PROP_FINAL_IMAGE_KEY, cacheKey); } catch (Exception ignored) {}
                if (onLoaded != null) try { onLoaded.accept(cached); } catch (Exception ignored) {}
                currentRequests.remove(target, cacheKey);
            });
            if (VERBOSE_LOG && cacheHitLogged.add(cacheKey)) System.out.println("[ImageLoader] cache hit: " + cacheKey);
            return;
        }

        imageLoaderExecutor.submit(() -> {
            try {
                decodeSemaphore.acquire();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            Image img = null;
            List<String> tried = new ArrayList<>();
            try {
                if (!filename.isBlank()) {
                    String teamFolder = "";
                    if (equipo != null && equipo.getNombre() != null && !equipo.getNombre().isBlank()) {
                        teamFolder = equipo.getNombre().trim().toLowerCase().replaceAll("\\s+", "") + "/";
                    }
                    String[] prefixes = new String[] { "/resources/images/" , "/application/resources/images/", "/images/", "resources/images/" };
                    for (String pref : prefixes) {
                        try (InputStream is = ImageLoader.class.getResourceAsStream(pref + (teamFolder.isEmpty() ? filename : teamFolder + filename))) {
                            if (is != null) { img = new Image(is, reqWidth, reqHeight, true, true); img = ensurePortrait(img); if (VERBOSE_LOG) System.out.println("[ImageLoader] resource found: " + pref + (teamFolder.isEmpty() ? filename : teamFolder + filename)); break; }
                            else tried.add("not found: " + pref);
                        } catch (Exception ex) {
                            tried.add(pref + " -> " + ex.getMessage());
                        }
                    }
                }
            } catch (Throwable t) {
                tried.add("unexpected: " + t.getMessage());
                img = null;
            } finally {
                try { decodeSemaphore.release(); } catch (Exception ignored) {}
            }

            final Image result = img;
            if (result != null) {
                imageCache.put(cacheKey, result);
                runOnFx(() -> {
                    if (!cacheKey.equals(currentRequests.get(target))) return;
                    try { target.setPreserveRatio(true); } catch (Exception ignored) {}
                    target.setImage(result);
                    try { target.getProperties().put(PROP_FINAL_IMAGE, true); } catch (Exception ignored) {}
                    try { target.getProperties().put(PROP_FINAL_IMAGE_KEY, cacheKey); } catch (Exception ignored) {}
                    if (onLoaded != null) try { onLoaded.accept(result); } catch (Exception ignored) {}
                    currentRequests.remove(target, cacheKey);
                });
            } else {
                // show tooltip with reasons if provided
                if (rootForTooltip != null && !tried.isEmpty()) {
                    runOnFx(() -> {
                        if (!cacheKey.equals(currentRequests.get(target))) return;
                        try {
                            Tooltip t = new Tooltip(String.join("\n", tried));
                            Tooltip.install(rootForTooltip, t);
                        } catch (Exception ignored) {}
                    });
                }
                currentRequests.remove(target, cacheKey);
            }
        });
    }

    /**
     * Variante de alto rendimiento optimizada para la carga masiva y concurrente de recursos.
     * <p>
     * A diferencia del cargador estándar, esta implementación utiliza un sistema de 
     * deduplicación de tareas en vuelo. Si se solicitan múltiples instancias de la misma 
     * imagen antes de que la primera termine de decodificarse, el sistema suscribe las 
     * peticiones adicionales a una única promesa ({@link CompletableFuture}), evitando 
     * el sobrecoste de I/O y CPU de decodificaciones redundantes.
     * </p>
     *
     * <h4>Mecanismo de Deduplicación (In-Flight Loading)</h4>
     * <ul>
     * <li><b>Gestión de Promesas:</b> Registra cada carga nueva en {@code inflightLoads}. 
     * Las peticiones concurrentes para la misma {@code cacheKey} se vinculan al 
     * {@link CompletableFuture} existente mediante {@code thenAccept}.</li>
     * <li><b>Identificación Diferenciada:</b> Utiliza el prefijo {@code "fast:"} en la 
     * clave de caché para separar estos recursos de la estrategia de carga estándar.</li>
     * <li><b>Finalización Atómica:</b> Una vez que el {@code executor} completa la decodificación, 
     * se notifica simultáneamente a todos los observadores y se libera la clave del mapa de tareas activas.</li>
     * </ul>
     *
     * <h4>Resiliencia en Reutilización de Nodos</h4>
     * <p>
     * Al igual que la versión estándar, implementa una limpieza agresiva de marcadores 
     * de finalización ({@code PROP_FINAL_IMAGE}) para asegurar que si un {@link ImageView} 
     * es reutilizado por el motor de JavaFX, no se bloquee la actualización de la nueva imagen.
     * </p>
     *
     * @param target         Componente {@link ImageView} de destino.
     * @param ruta           Nombre del archivo o ruta del recurso.
     * @param equipo         Contexto de equipo para la resolución de rutas.
     * @param reqWidth       Ancho de muestreo solicitado.
     * @param reqHeight      Alto de muestreo solicitado.
     * @param rootForTooltip Contenedor para notificaciones de error.
     * @param onLoaded       Callback opcional ejecutado al finalizar la carga.
     */
    public static void loadIntoImageViewFast(ImageView target, String ruta, Equipo equipo, int reqWidth, int reqHeight, BorderPane rootForTooltip, Consumer<Image> onLoaded) {
        if (target == null) return;
        // Allow reuse: clear stale finalized marker if it belongs to different cache key
        final String filenameCheckF = (ruta != null && !ruta.isBlank()) ? new File(ruta).getName() : "";
        final String teamNameCheckF = (equipo != null && equipo.getNombre() != null) ? equipo.getNombre() : "";
        final String normalizedRutaCheckF = (ruta != null && !ruta.isBlank()) ? ruta : filenameCheckF;
        final String cacheKeyCheckF = "fast:" + normalizedRutaCheckF + "|" + teamNameCheckF;
        if (Boolean.TRUE.equals(target.getProperties().get(PROP_FINAL_IMAGE))) {
            Object existing = target.getProperties().get(PROP_FINAL_IMAGE_KEY);
            if (existing == null || !cacheKeyCheckF.equals(existing)) {
                try { target.getProperties().remove(PROP_FINAL_IMAGE); } catch (Exception ignored) {}
                try { target.getProperties().remove(PROP_FINAL_IMAGE_KEY); } catch (Exception ignored) {}
                try { currentRequests.remove(target); } catch (Exception ignored) {}
            } else return;
        }
        final String teamName = (equipo != null && equipo.getNombre() != null) ? equipo.getNombre() : "";
        final String filename = (ruta != null && !ruta.isBlank()) ? new File(ruta).getName() : "";
        final String normalizedRuta = (ruta != null && !ruta.isBlank()) ? ruta : filename;
        final String cacheKey = "fast:" + normalizedRuta + "|" + teamName;

        String prev = currentRequests.get(target);
        if (cacheKey.equals(prev)) {
            if (VERBOSE_LOG) System.out.println("[ImageLoader-fast] duplicate request skipped for key=" + cacheKey);
            return;
        }
        currentRequests.put(target, cacheKey);

        runOnFx(() -> {
            try { target.setPreserveRatio(true); } catch (Exception ignored) {}
            try { target.setSmooth(true); } catch (Exception ignored) {}
            try { target.setFitWidth(reqWidth); } catch (Exception ignored) {}
            try { target.setFitHeight(reqHeight); } catch (Exception ignored) {}
        });

        Image placeholder = createPlaceholderImage(Math.max(10, reqWidth), Math.max(10, reqHeight));
        setPlaceholderThrottled(target, placeholder, cacheKey);

        Image cached = imageCache.get(cacheKey);
        if (cached != null) {
            runOnFx(() -> {
                if (!cacheKey.equals(currentRequests.get(target))) return;
                target.setImage(cached);
                try { target.getProperties().put(PROP_FINAL_IMAGE, true); } catch (Exception ignored) {}
                try { target.getProperties().put(PROP_FINAL_IMAGE_KEY, cacheKey); } catch (Exception ignored) {}
                if (onLoaded != null) try { onLoaded.accept(cached); } catch (Exception ignored) {}
                currentRequests.remove(target, cacheKey);
            });
            return;
        }

        // If a load for this cacheKey is already in-flight, attach to it and avoid duplicate decode
        CompletableFuture<Image> existing = inflightLoads.get(cacheKey);
        if (existing != null) {
            existing.thenAccept(img -> runOnFx(() -> {
                try {
                    if (!cacheKey.equals(currentRequests.get(target))) return;
                    if (img != null) {
                        target.setImage(img);
                        try { target.getProperties().put(PROP_FINAL_IMAGE, true); } catch (Exception ignored) {}
                        try { target.getProperties().put(PROP_FINAL_IMAGE_KEY, cacheKey); } catch (Exception ignored) {}
                    }
                    if (onLoaded != null) try { onLoaded.accept(img); } catch (Exception ignored) {}
                } finally {
                    currentRequests.remove(target, cacheKey);
                }
            }));
            return;
        }

        // Start a new in-flight load and register future so concurrent requests reuse it
        CompletableFuture<Image> cf = new CompletableFuture<>();
        inflightLoads.put(cacheKey, cf);

        imageLoaderExecutor.submit(() -> {
            try { decodeSemaphore.acquire(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            Image img = null;
            try {
                if (!filename.isBlank()) {
                    String teamFolder = "";
                    if (equipo != null && equipo.getNombre() != null && !equipo.getNombre().isBlank()) teamFolder = equipo.getNombre().trim().toLowerCase().replaceAll("\\s+", "") + "/";
                    String[] prefixes = new String[] { "/resources/images/", "/application/resources/images/", "/images/", "resources/images/" };
                    for (String pref : prefixes) {
                        try (InputStream is = ImageLoader.class.getResourceAsStream(pref + (teamFolder.isEmpty() ? filename : teamFolder + filename))) {
                            if (is != null) { img = new Image(is, reqWidth, reqHeight, true, true); img = ensurePortrait(img); break; }
                        } catch (Exception ignored) {}
                    }
                }
            } catch (Throwable t) { img = null; } finally { try { decodeSemaphore.release(); } catch (Exception ignored) {} }

            final Image result = img;
            if (result != null) {
                imageCache.put(cacheKey, result);
                // complete future for all waiters
                try { cf.complete(result); } catch (Exception ignored) {}
                // remove from inflight map
                inflightLoads.remove(cacheKey);
                // apply to the original target if still relevant
                runOnFx(() -> {
                    if (!cacheKey.equals(currentRequests.get(target))) { currentRequests.remove(target, cacheKey); return; }
                    if (result != null) {
                        target.setImage(result);
                        try { target.getProperties().put(PROP_FINAL_IMAGE, true); } catch (Exception ignored) {}
                        try { target.getProperties().put(PROP_FINAL_IMAGE_KEY, cacheKey); } catch (Exception ignored) {}
                    }
                    if (onLoaded != null) try { onLoaded.accept(result); } catch (Exception ignored) {}
                    currentRequests.remove(target, cacheKey);
                });
            } else {
                currentRequests.remove(target, cacheKey);
                if (rootForTooltip != null) runOnFx(() -> { try { Tooltip t = new Tooltip("Image not found: " + (ruta != null ? ruta : filename)); Tooltip.install(rootForTooltip, t); } catch (Exception ignored) {} });
            }
        });
    }

    /**
     * Motor de carga de máxima prioridad optimizado para el procesamiento masivo de miniaturas.
     * <p>
     * Esta versión reduce las validaciones de seguridad al mínimo y especializa la clave de caché 
     * incluyendo las dimensiones de decodificación. Está diseñado específicamente para su uso 
     * en componentes de cuadrícula (grids) o scroll infinito donde el rendimiento es crítico.
     * </p>
     *
     * <h4>Especialización de la Clave de Caché</h4>
     * <ul>
     * <li><b>Granularidad por Tamaño:</b> A diferencia de los modos estándar, la clave incluye 
     * el sufijo {@code reqWidth x reqHeight}. Esto permite cachear versiones reescaladas de la 
     * misma imagen original sin que una sobrescriba a la otra.</li>
     * <li><b>Prefijo UltraFast:</b> Aísla estos recursos en un espacio de nombres ({@code ultrafast:}) 
     * para evitar colisiones con cargas de pantalla completa.</li>
     * </ul>
     *
     * <h4>Optimización de Carga Masiva</h4>
     * <p>
     * Implementa la misma lógica de <i>In-Flight Loading</i> que la versión Fast, asegurando que 
     * si cien celdas solicitan el mismo escudo de equipo simultáneamente, solo se realice 
     * un acceso a disco y una decodificación nativa. Se omiten los diagnósticos pesados de 
     * tooltips para ahorrar ciclos de CPU.
     * </p>
     *
     * @param target    Componente visual que alojará el recurso.
     * @param ruta      Nombre del archivo o ruta de imagen.
     * @param equipo    Entidad de equipo para la resolución contextual de directorios.
     * @param reqWidth  Ancho objetivo para la optimización de memoria.
     * @param reqHeight Alto objetivo para la optimización de memoria.
     * @param onLoaded  Callback opcional de finalización.
     */
    public static void loadIntoImageViewUltraFast(ImageView target, String ruta, Equipo equipo, int reqWidth, int reqHeight, Consumer<Image> onLoaded) {
        if (target == null) return;
        final String filenameCheckU = (ruta != null && !ruta.isBlank()) ? new File(ruta).getName() : "";
        final String teamNameCheckU = (equipo != null && equipo.getNombre() != null) ? equipo.getNombre() : "";
        final String normalizedRutaCheckU = (ruta != null && !ruta.isBlank()) ? ruta : filenameCheckU;
        final String cacheKeyCheckU = "ultrafast:" + normalizedRutaCheckU + "|" + teamNameCheckU + "|" + reqWidth + "x" + reqHeight;
        if (Boolean.TRUE.equals(target.getProperties().get(PROP_FINAL_IMAGE))) {
            Object existing = target.getProperties().get(PROP_FINAL_IMAGE_KEY);
            if (existing == null || !cacheKeyCheckU.equals(existing)) {
                try { target.getProperties().remove(PROP_FINAL_IMAGE); } catch (Exception ignored) {}
                try { target.getProperties().remove(PROP_FINAL_IMAGE_KEY); } catch (Exception ignored) {}
                try { currentRequests.remove(target); } catch (Exception ignored) {}
            } else return;
        }
        final String teamName = (equipo != null && equipo.getNombre() != null) ? equipo.getNombre() : "";
        final String filename = (ruta != null && !ruta.isBlank()) ? new File(ruta).getName() : "";
        final String normalizedRuta = (ruta != null && !ruta.isBlank()) ? ruta : filename;
        final String cacheKey = "ultrafast:" + normalizedRuta + "|" + teamName + "|" + reqWidth + "x" + reqHeight;

        String prev = currentRequests.get(target);
        if (cacheKey.equals(prev)) {
            if (VERBOSE_LOG) System.out.println("[ImageLoader-ultrafast] duplicate request skipped for key=" + cacheKey);
            return;
        }
        currentRequests.put(target, cacheKey);

        runOnFx(() -> {
            try { target.setPreserveRatio(true); } catch (Exception ignored) {}
            try { target.setSmooth(true); } catch (Exception ignored) {}
            try { target.setFitWidth(reqWidth); } catch (Exception ignored) {}
            try { target.setFitHeight(reqHeight); } catch (Exception ignored) {}
        });

        Image placeholder = createPlaceholderImage(Math.max(10, reqWidth), Math.max(10, reqHeight));
        setPlaceholderThrottled(target, placeholder, cacheKey);

        Image cached = imageCache.get(cacheKey);
        if (cached != null) {
            runOnFx(() -> {
                if (!cacheKey.equals(currentRequests.get(target))) return;
                target.setImage(cached);
                try { target.getProperties().put(PROP_FINAL_IMAGE, true); } catch (Exception ignored) {}
                try { target.getProperties().put(PROP_FINAL_IMAGE_KEY, cacheKey); } catch (Exception ignored) {}
                if (onLoaded != null) try { onLoaded.accept(cached); } catch (Exception ignored) {}
                currentRequests.remove(target, cacheKey);
            });
            return;
        }

        // If a load for this cacheKey is already in-flight, attach to it and avoid duplicate decode
        CompletableFuture<Image> existing = inflightLoads.get(cacheKey);
        if (existing != null) {
            existing.thenAccept(img -> runOnFx(() -> {
                try {
                    if (!cacheKey.equals(currentRequests.get(target))) return;
                    if (img != null) {
                        target.setImage(img);
                        try { target.getProperties().put(PROP_FINAL_IMAGE, true); } catch (Exception ignored) {}
                        try { target.getProperties().put(PROP_FINAL_IMAGE_KEY, cacheKey); } catch (Exception ignored) {}
                    }
                    if (onLoaded != null) try { onLoaded.accept(img); } catch (Exception ignored) {}
                } finally {
                    currentRequests.remove(target, cacheKey);
                }
            }));
            return;
        }

        // Start a new in-flight load and register future so concurrent requests reuse it
        CompletableFuture<Image> cf = new CompletableFuture<>();
        inflightLoads.put(cacheKey, cf);

        imageLoaderExecutor.submit(() -> {
            try { decodeSemaphore.acquire(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            Image img = null;
            try {
                if (!filename.isBlank()) {
                    String teamFolder = "";
                    if (equipo != null && equipo.getNombre() != null && !equipo.getNombre().isBlank()) teamFolder = equipo.getNombre().trim().toLowerCase().replaceAll("\\s+", "") + "/";
                    String[] prefixes = new String[] { "/resources/images/", "/application/resources/images/", "/images/", "resources/images/" };
                    for (String pref : prefixes) {
                        try (InputStream is = ImageLoader.class.getResourceAsStream(pref + (teamFolder.isEmpty() ? filename : teamFolder + filename))) {
                            if (is != null) { img = new Image(is, reqWidth, reqHeight, true, true); img = ensurePortrait(img); if (VERBOSE_LOG) System.out.println("[ImageLoader-ultrafast] resource found: " + pref + (teamFolder.isEmpty() ? filename : teamFolder + filename)); break; }
                        } catch (Exception ignored) { if (VERBOSE_LOG) System.out.println("[ImageLoader-ultrafast] error reading: " + pref + filename + " -> " + ignored.getMessage()); }
                    }
                }
            } catch (Throwable t) { img = null; } finally { try { decodeSemaphore.release(); } catch (Exception ignored) {} }

            final Image result = img;
            if (result != null) imageCache.put(cacheKey, result);
            // complete future for all waiters
            try { cf.complete(result); } catch (Exception ignored) {}
            // remove from inflight map
            inflightLoads.remove(cacheKey);
            // apply to the original target if still relevant
            runOnFx(() -> {
                if (!cacheKey.equals(currentRequests.get(target))) { currentRequests.remove(target, cacheKey); return; }
                if (result != null) {
                    try { target.setPreserveRatio(true); } catch (Exception ignored) {}
                    target.setImage(result);
                    try { target.getProperties().put(PROP_FINAL_IMAGE, true); } catch (Exception ignored) {}
                    try { target.getProperties().put(PROP_FINAL_IMAGE_KEY, cacheKey); } catch (Exception ignored) {}
                }
                if (onLoaded != null) try { onLoaded.accept(result); } catch (Exception ignored) {}
                currentRequests.remove(target, cacheKey);
            });
        });
    }

    /**
     * Normaliza el estado de un componente visual para su reintegración en el flujo de carga.
     * <p>
     * Este método realiza un "reset" profundo de los metadatos y configuraciones del {@link ImageView}. 
     * Es crítico llamarlo cuando un nodo se recicla (por ejemplo, en las celdas de una {@code ListView}) 
     * para asegurar que no queden rastros de la imagen anterior que puedan bloquear o distorsionar 
     * el renderizado de la nueva solicitud.
     * </p>
     *
     * <h4>Acciones de Limpieza</h4>
     * <ul>
     * <li><b>Remoción de Marcas:</b> Elimina las propiedades {@code PROP_FINAL_IMAGE} y 
     * {@code PROP_FINAL_IMAGE_KEY}, permitiendo que los cargadores asíncronos vuelvan a tomar 
     * el control del componente.</li>
     * <li><b>Cancelación de Solicitudes:</b> Purga cualquier entrada en {@code currentRequests}, 
     * invalidando cualquier hilo de carga que intentara escribir en este componente.</li>
     * <li><b>Restablecimiento Geométrico:</b> Elimina cualquier {@link javafx.geometry.Rectangle2D} 
     * del <i>Viewport</i> para asegurar que la nueva imagen se muestre completa y con su relación 
     * de aspecto original activada.</li>
     * </ul>
     *
     * @param target El {@link ImageView} que se desea liberar para una nueva asignación.
     */
    public static void resetImageView(ImageView target) {
        if (target == null) return;
        try {
            target.getProperties().remove(PROP_FINAL_IMAGE);
            target.getProperties().remove(PROP_FINAL_IMAGE_KEY);
        } catch (Exception ignored) {}
        try {
            currentRequests.remove(target);
        } catch (Exception ignored) {}
        try { target.setViewport(null); } catch (Exception ignored) {}
        try { target.setPreserveRatio(true); } catch (Exception ignored) {}
    }

    /**
     * Gestiona la asignación controlada de imágenes temporales para estabilizar la interfaz.
     * <p>
     * Implementa un mecanismo de <i>throttling</i> (estrangulamiento de frecuencia) que impide 
     * actualizaciones visuales excesivas en un mismo componente. Si las solicitudes de 
     * cambio de imagen ocurren en intervalos menores a {@link #PLACEHOLDER_THROTTLE_MS}, 
     * la operación se descarta para mantener la fluidez del hilo de renderizado.
     * </p>
     *
     * <h4>Lógica de Protección Visual</h4>
     * <ul>
     * <li><b>Verificación de Estado Final:</b> Si el componente ya ha marcado una imagen como 
     * definitiva ({@code PROP_FINAL_IMAGE}), este método aborta cualquier intento de 
     * sobreescritura con un placeholder.</li>
     * <li><b>Validación de Petición:</b> Comprueba que la {@code cacheKey} actual coincida 
     * con la registrada en {@code currentRequests}. Esto evita que un placeholder de una 
     * carga antigua aparezca cuando el usuario ya ha solicitado un cromo distinto.</li>
     * <li><b>Control de Frecuencia:</b> Utiliza el registro de timestamps en {@code lastPlaceholderSet} 
     * para asegurar que el usuario no perciba parpadeos innecesarios durante el scroll rápido.</li>
     * </ul>
     *
     * @param target      El componente {@link ImageView} que recibirá el recurso temporal.
     * @param placeholder La instancia de {@link Image} (normalmente un patrón de tablero) a mostrar.
     * @param cacheKey    Identificador único de la solicitud de carga actual.
     */
    private static void setPlaceholderThrottled(ImageView target, Image placeholder, String cacheKey) {
        if (target == null || placeholder == null) return;
        // don't overwrite if final image already set
        if (Boolean.TRUE.equals(target.getProperties().get(PROP_FINAL_IMAGE))) return;
        if (!cacheKey.equals(currentRequests.get(target))) return;
        long now = System.currentTimeMillis();
        Long last = lastPlaceholderSet.get(target);
        if (last != null && (now - last) < PLACEHOLDER_THROTTLE_MS) return;
        lastPlaceholderSet.put(target, now);
        runOnFx(() -> {
            if (!cacheKey.equals(currentRequests.get(target))) return;
            try { target.setImage(placeholder); } catch (Exception ignored) {}
        });
    }

    /**
     * Asegura la ejecución de tareas dentro del hilo de despacho de eventos de JavaFX (EDT).
     * <p>
     * Este método actúa como un despachador inteligente para garantizar la seguridad de hilos 
     * (Thread-safety). Debido a que JavaFX no permite modificaciones en el Grafo de Escena 
     * desde hilos externos, {@code runOnFx} evalúa el contexto de ejecución actual para 
     * aplicar la estrategia más eficiente.
     * </p>
     *
     * <h4>Lógica de Despacho</h4>
     * <ul>
     * <li><b>Ejecución Síncrona:</b> Si el hilo actual ya es el de la aplicación JavaFX 
     * (verificado mediante {@link Platform#isFxApplicationThread()}), el {@link Runnable} 
     * se ejecuta inmediatamente para evitar el overhead de la cola de eventos.</li>
     * <li><b>Ejecución Asíncrona:</b> Si se invoca desde un hilo de fondo (como el 
     * {@code imageLoaderExecutor}), la tarea se registra en {@link Platform#runLater} 
     * para su procesamiento seguro en el siguiente ciclo de renderizado.</li>
     * </ul>
     *
     * @param r Tarea de interfaz de usuario a ejecutar. No debe ser {@code null}.
     */
    private static void runOnFx(Runnable r) {
        if (Platform.isFxApplicationThread()) r.run(); else Platform.runLater(r);
    }

    /**
     * Aplica una transformación de rotación física para forzar el formato vertical (Portrait).
     * <p>
     * Este helper realiza una transposición de píxeles a bajo nivel. Si detecta que la imagen 
     * de entrada es más ancha que alta (formato apaisado/landscape), genera una nueva 
     * instancia rotada 90 grados en sentido horario.
     * </p>
     *
     * <h4>Algoritmo de Rotación Manual</h4>
     * <p>
     * A diferencia de una rotación visual (CSS o transform), este método reconstruye la imagen:
     * </p>
     * <ul>
     * <li><b>Acceso a Píxeles:</b> Utiliza {@link javafx.scene.image.PixelReader} para extraer 
     * la información cromática punto a punto.</li>
     * <li><b>Mapeo de Coordenadas:</b> La posición {@code (x, y)} de la imagen original se proyecta 
     * a {@code (ih - 1 - y, x)} en la nueva superficie, logrando el giro físico del mapa de bits.</li>
     * <li><b>Eficiencia:</b> Dado que es una operación de coste $O(W \times H)$, se excluye de las 
     * rutas de carga <i>UltraFast</i> para evitar latencia en visualizaciones masivas.</li>
     * </ul>
     *
     * @param img La instancia de {@link Image} a normalizar. Soporta valores {@code null}.
     * @return Una {@link WritableImage} con las dimensiones invertidas si la original era horizontal; 
     * la referencia original en caso contrario o si ocurre un error de procesamiento.
     */
    private static Image normalizeImage(Image img) {
        if (img == null) return null;
        double iw = img.getWidth();
        double ih = img.getHeight();
        if (!(iw > 0 && ih > 0)) return img;
        if (iw <= ih) return img;
        try {
            PixelReader pr = img.getPixelReader();
            WritableImage ri = new WritableImage((int) ih, (int) iw);
            PixelWriter pw = ri.getPixelWriter();
            for (int x = 0; x < (int) iw; x++) {
                for (int y = 0; y < (int) ih; y++) pw.setColor((int) (ih - 1 - y), x, pr.getColor(x, y));
            }
            return ri;
        } catch (Exception e) { return img; }
    }

    /**
     * Validador de orientación para la estandarización del catálogo visual.
     * <p>
     * Este método actúa como un envoltorio de seguridad (wrapper) para asegurar que 
     * todos los cromos se presenten en formato vertical (Portrait). Es esencial para 
     * mantener la coherencia del diseño en la interfaz, evitando que imágenes 
     * apaisadas rompan la cuadrícula de la colección.
     * </p>
     *
     * <h4>Lógica de Negocio Visual</h4>
     * <ul>
     * <li><b>Detección Automática:</b> Analiza las proporciones de la imagen de entrada.</li>
     * <li><b>Transformación Condicional:</b> Solo invoca el proceso de rotación física 
     * mediante {@link #normalizeImage(Image)} si la anchura supera a la altura.</li>
     * <li><b>Gestión de Errores Silenciosa:</b> Implementa una política de "mejor esfuerzo"; 
     * si la transformación falla por falta de memoria o corrupción del recurso, se 
     * retorna la imagen original para no interrumpir la experiencia del usuario.</li>
     * </ul>
     *
     * @param img La instancia de {@link Image} que se desea validar. Soporta valores {@code null}.
     * @return La imagen rotada a formato vertical, o la referencia original si ya 
     * cumplía con el formato o si el proceso de rotación no pudo completarse.
     */
    public static Image ensurePortrait(Image img) {
        if (img == null) return null;
        try {
            return normalizeImage(img);
        } catch (Exception ignored) {
            return img;
        }
    }

    /**
     * Generador dinámico de patrones visuales para estados de carga.
     * <p>
     * Crea una imagen en memoria con un patrón de tablero de ajedrez (checkerboard) 
     * utilizando los colores corporativos definidos en {@link #PLACEHOLDER_COLOR_A} 
     * y {@link #PLACEHOLDER_COLOR_B}. Este recurso sirve como indicador visual de 
     * que un cromo está en proceso de carga.
     * </p>
     *
     * <h4>Optimización y Renderizado</h4>
     * <ul>
     * <li><b>Caché de Dimensiones:</b> Utiliza {@code placeholderCache} para evitar regenerar 
     * patrones con las mismas dimensiones. Si dos cromos tienen el mismo tamaño, 
     * comparten la misma instancia de imagen en memoria.</li>
     * <li><b>Algoritmo de Patrón:</b> Implementa una lógica de paridad {@code (x + y) % 2} 
     * para alternar colores, creando una textura neutra que no distrae al usuario.</li>
     * <li><b>Robustez:</b> Normaliza dimensiones negativas o nulas a un mínimo de 1x1 píxel 
     * para prevenir excepciones en la instanciación de {@link WritableImage}.</li>
     * </ul>
     *
     * @param width  Anchura objetivo del patrón. Si es {@code <= 0}, se ajusta a 1.
     * @param height Altura objetivo del patrón. Si es {@code <= 0}, se ajusta a 1.
     * @return Una {@link WritableImage} generada por software o la instancia cacheada 
     * si ya existía para esas dimensiones.
     */
    public static Image createPlaceholderImage(int width, int height) {
        final int w = Math.max(1, width);
        final int h = Math.max(1, height);
        final String key = w + "x" + h;
        Image cached = placeholderCache.get(key);
        if (cached != null) return cached;
        try {
            WritableImage wi = new WritableImage(w, h);
            PixelWriter pw = wi.getPixelWriter();
            for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) pw.setColor(x, y, ((x + y) % 2 == 0) ? PLACEHOLDER_COLOR_A : PLACEHOLDER_COLOR_B);
            placeholderCache.put(key, wi);
            return wi;
        } catch (Exception e) { return null; }
    }

}