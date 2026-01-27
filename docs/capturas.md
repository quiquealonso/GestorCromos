# :material-camera: Galería del Gestor de Cromos

En esta sección se detalla visualmente el funcionamiento de la interfaz y las herramientas de gestión de la colección. :soccer:

## :material-monitor: Interfaz Principal y Temas
La aplicación permite una personalización completa del entorno de trabajo para adaptarse a las preferencias del usuario.

| Vista Clara (Default) | Vista en Modo Oscuro |
| :---: | :---: |
| ![Pantalla Principal](assets/principal.png) | ![Modo Oscuro](assets/modoOscuro.png) |
| *Acceso estándar a la colección.* | *Interfaz optimizada para baja luminosidad.* |

---

## Interacción con los Cromos

* **Valor de Mercado:** Consulta la _[cotización actual]_{title="Muestra el valor en euros basado en el mercado de coleccionismo actual"} pulsando el botón de precio. :material-currency-eur:
* **Gestión de Favoritos:** Añade cartas a tu _[lista prioritaria]_{title="Filtro especial que agrupa tus cartas preferidas de todos los equipos"} para un acceso rápido. :material-star:
* **Propiedad:** ¿Ya lo tienes?  _[check lo tengo]_{title="Marca si el cromo ya forma parte de tu álbum físico"} para que forme parte de tu colección

---

## Panel de Estadísticas y Carga
La aplicación ofrece un desglose detallado tanto a nivel global como por temporada.

### :material-chart-pie: Estadísticas de Colección
Para un análisis profundo, disponemos de dos visualizaciones clave:

=== "Estadística Total"
    ![Estadística Total](assets/estadisticaTotal.png)
    Muestra el progreso acumulado de todos los años disponibles en la base de datos. :material-chart-pie:

=== "Estadística Anual"
    ![Estadística Anual](assets/estadisticaAnual.png)
    Desglose porcentual de la colección del año seleccionado actualmente. :material-chart-bar:

### Proceso de Carga
![Cargado de Cromos](assets/cargadoDeCromos.png)
*Visualización del proceso de indexación de imágenes y datos al seleccionar una nueva temporada.*

---

!!! info "Gestión de Recursos Dinámica"
    Como se observa en la estructura del proyecto, la aplicación carga dinámicamente los escudos de los equipos (Athletic, Barcelona, Madrid, etc.) desde la carpeta `resources.images`. Esto permite añadir nuevas temporadas sin necesidad de modificar el código fuente. :material-folder-refresh: