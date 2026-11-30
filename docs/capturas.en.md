# :material-camera: Gestor de Cromos gallery

This section shows visually how the interface and the collection management tools work. :soccer:

## :material-monitor: Main interface and themes
The application lets you fully customise your workspace to suit your preferences.

| Light view (default) | Dark mode view |
| :---: | :---: |
| ![Main screen](assets/principal.png) | ![Dark mode](assets/modoOscuro.png) |
| *Standard access to the collection.* | *Interface optimised for low light.* |

---

## Working with the stickers

* **Market value:** Check the _[current price]_{title="Shows the value in euros based on today's collector market"} by clicking the price button. :material-currency-eur:
* **Favourites:** Add cards to your _[priority list]_{title="Special filter that groups your favourite cards from every team"} for quick access. :material-star:
* **Owned:** Already have it? Tick _[I have it]_{title="Marks whether the sticker is already in your physical album"} to add it to your collection.

---

## Statistics and loading panel
The application gives a detailed breakdown both overall and per season.

### :material-chart-pie: Collection statistics
For in-depth analysis, there are two key views:

=== "Total statistics"
    ![Total statistics](assets/estadisticaTotal.png)
    Shows the accumulated progress for every year available in the database. :material-chart-pie:

=== "Annual statistics"
    ![Annual statistics](assets/estadisticaAnual.png)
    Percentage breakdown of the collection for the currently selected year. :material-chart-bar:

### Loading process
![Loading stickers](assets/cargadoDeCromos.png)
*The image and data indexing process when a new season is selected.*

---

!!! info "Dynamic resource management"
    As the project structure shows, the application loads the team crests (Athletic, Barcelona, Madrid, etc.) dynamically from the `resources.images` folder. This means new seasons can be added without changing the source code. :material-folder-refresh:
