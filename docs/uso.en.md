# User guide :fontawesome-regular-futbol-ball:

Welcome to the **GestorCromos** user guide. Here you'll learn how to browse your collection and manage your statistics.

## 1.1 Main interface
The application is split into three key areas: the top menu, the side navigation panel and the central sticker viewer.

### :material-dock-top: Top menu (toolbar)

From here you control global settings:

* **View:** Adjust the window size and customise the **application theme** (light/dark mode). :material-palette:
* **Total statistics:** See the overall progress of your collection across every available year. :material-chart-donut:

### :material-compass-outline: Navigation and filters

Use the side panel to move around your collection:

1. **Year selection:** Click a year to load its stickers. :material-calendar-search:
2. **Team filter:** Once a year is selected, use the side *ComboBox* to look for a specific team. :material-filter-variant:
3. **Type filter:** Within each year, you can filter by category: :material-layers-outline:

    * Regular, Special or Ballon d'Or.
    * Coaches or Favourites. :material-star:



## 1.2 Step-by-step explanation
The application is split into three key areas: the top menu, the side navigation panel and the central sticker viewer.

### :material-dock-top: Top menu (toolbar)
From here you control global settings:

- **View:** Adjust the window size and customise the **application theme** (light/dark mode). :material-palette:
- **Total statistics:** See the overall progress of your collection across every available year. :material-chart-donut:

### :material-compass-outline: Navigation and filters
Use the side panel to move around your collection:
1. **Year selection:** Click a year to load its stickers. :material-calendar-search:
2. **Team filter:** Once a year is selected, use the side *ComboBox* to look for a specific team. :material-filter-variant:
3. **Type filter:** Within each year, you can filter by category: :material-layers-outline:
    * Regular, Special or Ballon d'Or.
    * Coaches or Favourites. :material-star:

---

## 2. How it works: diagrams

### :material-sitemap: Application workflow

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

!!! tip "Note"
    Step (1) lets you change the visual theme at any time.<br>
    Step (2) enables the advanced filters once the year's stickers are loaded.

### :material-graph: Class architecture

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

    Coleccion "1" -- "*" Cromo : contains
    GestorController --> Coleccion : manages
```

!!! info "Note"
    The `precio` (price) attribute (1) is used to work out the total value of the collection.<br>
    The `actualizarVista()` method (2) refreshes the interface after any change.

---

## 3. Tooltips and hints

When you hover over the application's icons and buttons, you'll see explanatory pop-up messages (tooltips) such as:

- **Flip:** "See the back of the sticker."
- **Price:** "Check the current market value."
- **Favourite:** "Mark this sticker as a favourite."
- **Owned:** "Shows whether you already have this sticker."
- **Statistics:** "See the player's performance."

!!! tip "Extra tip"
    You can customise the tooltips from the advanced settings in the top menu.

---

## 4. Annual statistics

!!! tip
    The **Annual statistics** button in the top menu is only enabled once you've selected a specific year in the side menu.

This view shows what percentage of that year's collection you've completed.
