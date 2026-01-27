# Guía de uso :fontawesome-regular-futbol-ball:

Bienvenido a la guía de uso de **GestorCromos**. Aquí aprenderás a navegar por tu colección y gestionar tus estadísticas.

## 1.1 Interfaz Principal
La aplicación se divide en tres zonas clave: el menú superior, el panel lateral de navegación y el visor central de cromos.

### :material-dock-top: Menú Superior (Barra de herramientas)

Desde aquí puedes controlar aspectos globales:

* **View:** Ajusta el tamaño de la ventana y personaliza el **Tema de la aplicación** (Modo claro/oscuro). :material-palette:
* **Estadísticas Totales:** Visualiza el progreso global de tu colección a través de todos los años disponibles. :material-chart-donut:

### :material-compass-outline: Navegación y Filtros

Utiliza el panel lateral para moverte por tu colección:

1. **Selección de Año:** Haz clic en un año para cargar los cromos correspondientes. :material-calendar-search:
2. **Filtro por Equipo:** Una vez seleccionado el año, usa el *ComboBox* lateral para buscar un equipo específico. :material-filter-variant:
3. **Filtro por Tipo:** Dentro de cada año, puedes filtrar por categorías: :material-layers-outline:

    * Normales, Especiales o Balones de Oro.
    * Entrenadores o Favoritos. :material-star:



## 1.2 Explicación paso a paso
La aplicación se divide en tres zonas clave: el menú superior, el panel lateral de navegación y el visor central de cromos.

### :material-dock-top: Menú Superior (Barra de herramientas)
Desde aquí puedes controlar aspectos globales:

- **View:** Ajusta el tamaño de la ventana y personaliza el **Tema de la aplicación** (Modo claro/oscuro). :material-palette:
- **Estadísticas Totales:** Visualiza el progreso global de tu colección a través de todos los años disponibles. :material-chart-donut:

### :material-compass-outline: Navegación y Filtros
Utiliza el panel lateral para moverte por tu colección:
1. **Selección de Año:** Haz clic en un año para cargar los cromos correspondientes. :material-calendar-search:
2. **Filtro por Equipo:** Una vez seleccionado el año, usa el *ComboBox* lateral para buscar un equipo específico. :material-filter-variant:
3. **Filtro por Tipo:** Dentro de cada año, puedes filtrar por categorías: :material-layers-outline:
    * Normales, Especiales o Balones de Oro.
    * Entrenadores o Favoritos. :material-star:

---

## 2. Diagramas de funcionamiento

### :material-sitemap: Flujo de Trabajo de la Aplicación

```mermaid
sequenceDiagram
    autonumber
    actor U as Usuario :person_fencing:
    participant M as Menú Superior :rowboat:
    participant L as Panel Lateral :sidebar:
    participant C as Controlador :gear:
    participant D as Datos (JSON/Images) :file_folder:

    Note over U, M: Configuración de Interfaz
    U->>M: Clic en View (Tema/Pantalla)
    M->>C: cambiarTema() // (1)
    C-->>M: Aplicar Modo Oscuro/Claro

    Note over U, L: Navegación de la Colección
    U->>L: Selecciona un Año específico
    L->>C: cargarCromos(año)
    C->>D: Leer recursos del año
    D-->>C: Retornar lista de cromos
    C-->>L: Habilitar ComboBox Equipo y Filtro Tipo // (2)
    C-->>M: Habilitar botón "Estadística Anual"

    Note over U, C: Filtrado y Detalle
    U->>L: Filtra por Equipo (ComboBox) o Tipo (Balón de Oro...)
    L->>C: filtrarColeccion()
    C-->>U: Mostrar cromos filtrados en el visor
    
    U->>C: Hover sobre Cromo (Ver características)
    C-->>U: Mostrar botones: Precio, Voltear, Estadísticas, Favorito :star:
    
    U->>C: Clic en Estadísticas del Jugador
    C-->>U: Modal con Partidos, Goles, Asistencias y Valoración
```

!!! tip "Anotación"
    El paso (1) permite cambiar el tema visual en cualquier momento.<br>
    El paso (2) habilita los filtros avanzados tras cargar los cromos del año.

### :material-graph: Arquitectura de Clases

```mermaid
classDiagram
    class Cromo {
        +String nombre
        +String equipo
        +int año
        +double precio // (1)
        +boolean esFavorito
        +voltear()
        +marcarComoTengo()
    }

    class Coleccion {
        +int temporada
        +List~Cromo~ listaCromos
        +filtrarPorEquipo(String equipo)
        +getEstadisticasAnuales()
    }

    class GestorController {
        +Coleccion modeloActual
        +cambiarTema(String tema)
        +actualizarVista() // (2)
    }

    Coleccion "1" -- "*" Cromo : contiene
    GestorController --> Coleccion : gestiona
```

!!! info "Anotación"
    El atributo `precio` (1) permite calcular el valor total de la colección.<br>
    El método `actualizarVista()` (2) refresca la interfaz tras cualquier cambio.

---

## 3. Tooltips y anotaciones

Al pasar el ratón sobre los iconos y botones de la aplicación, verás mensajes emergentes explicativos (tooltips) como:

- **Voltear:** "Ver el reverso del cromo."
- **Precio:** "Consulta el valor de mercado actual."
- **Favorito:** "Marca este cromo como favorito."
- **Propiedad:** "Indica si ya tienes este cromo."
- **Estadísticas:** "Ver el rendimiento del jugador."

!!! tip "Sugerencia extra"
    Puedes personalizar los tooltips desde la configuración avanzada del menú superior.

---

## 4. Estadísticas Anuales

!!! tip  
    El botón de **Estadísticas Anuales** en el menú superior solo se habilitará cuando hayas seleccionado un año específico en el menú lateral. 

Esta vista te permite ver qué porcentaje de la colección de ese año concreto has completado.