## :material-sitemap: Flujo de Trabajo de la Aplicación

A continuación se detalla la interacción técnica entre los componentes del sistema. Puedes copiar el código fuente del diagrama usando el botón de la derecha.

### Código Fuente del Diagrama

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

## :material-graph: Arquitectura de Clases

Para entender cómo se estructura el código Java de **GestorCromos**, este diagrama de clases muestra la relación entre los modelos y la lógica de control.

### Código fuente

Para entender cómo se estructura el código Java de **GestorCromos**, este diagrama de clases muestra la relación real entre los modelos y la lógica de control.

### Código fuente
```mermaid
classDiagram
    class Cromo {
        -String nombre
        -Equipo equipo
        -TipoCarta tipoCarta
        -int anio
        -double precio
        -boolean loTengo
        -String rutaImagen
        -Estadistica estadistica
        -String posicion
        -boolean favorito
        +Cromo(...)
        +getNombre()
        +getEquipo()
        +getTipoCarta()
        +getAnio()
        +getPrecio()
        +isLoTengo()
        +getRutaImagen()
        +getEstadistica()
        +getPosicion()
        +isFavorito()
        +setFavorito(boolean)
        +setLoTengo(boolean)
        +toString()
    }

    class Coleccion {
        -int anio
        -ObservableList~Cromo~ cromos
        +Coleccion(int)
        +agregarCromo(Cromo)
        +filtrarPorTipo(TipoCarta)
        +contarCromos()
        +contarCromosQueTengo()
        +filtrarPorEquipo(Equipo)
        +getAnio()
        +getCromos()
        +setCromos(ObservableList~Cromo~)
    }

    class Estadistica {
        -int partidos
        -int goles
        -int asistencias
        -double valoracion
        +Estadistica()
        +Estadistica(int, int, int, double)
        +getPartidos()
        +getGoles()
        +getAsistencias()
        +getValoracion()
        +toString()
    }

    class Equipo {
        -String nombre
        -String image
        +Equipo(String, String)
        +getNombre()
        +setNombre(String)
        +getImage()
        +setImage(String)
        +toString()
    }

    class TipoCarta {
        <<enumeration>>
        BDO
        NORMAL
        ESPECIAL
        ENTRENADOR
    }

    Coleccion "1" -- "*" Cromo : contiene
    Cromo --> Equipo : pertenece a
    Cromo --> TipoCarta : clasificado como
    Cromo --> Estadistica : tiene
```

Ejemplo de interacción típica de usuario para marcar un cromo como favorito y consultar sus estadísticas:

```mermaid
usecaseDiagram
    actor Usuario
    Usuario --> (Buscar cromo por nombre)
    Usuario --> (Marcar cromo como favorito)
    Usuario --> (Consultar estadísticas del cromo)
    (Buscar cromo por nombre) --> (Filtrar por equipo)
    (Consultar estadísticas del cromo) --> (Ver detalles: goles, partidos, valoración)
```

!!! annotation "Notas de caso de uso"
    - El usuario puede buscar cromos por nombre o filtrar por equipo y año.
    - Marcar como favorito permite acceso rápido desde la interfaz principal.
    - La consulta de estadísticas muestra los datos deportivos y económicos del cromo.