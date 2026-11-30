## :material-sitemap: Application workflow

Below is the technical interaction between the system's components. You can copy the diagram's source code with the button on the right.

### Diagram source code

```mermaid
sequenceDiagram
    autonumber
    actor U as User :person_fencing:
    participant M as Top menu :rowboat:
    participant L as Side panel :sidebar:
    participant C as Controller :gear:
    participant D as Data (JSON/Images) :file_folder:

    Note over U, M: Interface settings
    U->>M: Click View (Theme/Screen)
    M->>C: cambiarTema() // (1)
    C-->>M: Apply dark/light mode

    Note over U, L: Browsing the collection
    U->>L: Select a specific year
    L->>C: cargarCromos(año)
    C->>D: Read that year's resources
    D-->>C: Return the sticker list
    C-->>L: Enable team ComboBox and type filter // (2)
    C-->>M: Enable the "Annual statistics" button

    Note over U, C: Filtering and details
    U->>L: Filter by team (ComboBox) or type (Ballon d'Or...)
    L->>C: filtrarColeccion()
    C-->>U: Show the filtered stickers in the viewer

    U->>C: Hover over a sticker (see its details)
    C-->>U: Show buttons: Price, Flip, Statistics, Favourite :star:

    U->>C: Click the player's statistics
    C-->>U: Dialog with matches, goals, assists and rating
```

## :material-graph: Class architecture

To understand how the Java code of **GestorCromos** is structured, this class diagram shows the actual relationship between the models and the control logic.

### Source code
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

    Coleccion "1" -- "*" Cromo : contains
    Cromo --> Equipo : belongs to
    Cromo --> TipoCarta : classified as
    Cromo --> Estadistica : has
```

A typical user interaction for marking a sticker as a favourite and checking its statistics:

```mermaid
usecaseDiagram
    actor User
    User --> (Search sticker by name)
    User --> (Mark sticker as favourite)
    User --> (Check the sticker's statistics)
    (Search sticker by name) --> (Filter by team)
    (Check the sticker's statistics) --> (See details: goals, matches, rating)
```

!!! annotation "Use case notes"
    - The user can search for stickers by name or filter by team and year.
    - Marking a sticker as a favourite gives quick access from the main interface.
    - The statistics view shows the sticker's sporting and financial data.
