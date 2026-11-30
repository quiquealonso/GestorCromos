# :material-lightbulb-on: Examples

In this section we'll see how to work with a sticker's data through code and user logic, in several programming languages.

---

## :dart: Real use cases

- **Quick statistics lookup**: the user selects a sticker and sees its sporting and financial data.
- **Marking favourites**: the user marks their favourite stickers to find them easily in the collection.
- **Filtering by team and year**: the user filters the collection to see only their favourite team's stickers in a given season.
- **Data export**: the user exports the list of stickers and statistics to an external file to share or analyse it.

---

## :computer: Commented code examples

=== "Java"
```java
// Looks up and prints the statistics of the selected sticker
public void mostrarEstadisticas(Cromo cromo) {
        System.out.println("Player: " + cromo.getNombre()); // Player name
        if (cromo.getEstadistica() != null) {
                // Prints the sporting data
                System.out.println("Goals: " + cromo.getEstadistica().getGoles());
                System.out.println("Matches: " + cromo.getEstadistica().getPartidos());
                System.out.println("Assists: " + cromo.getEstadistica().getAsistencias());
                System.out.println("Rating: " + cromo.getEstadistica().getValoracion());
        }
        if (cromo.isFavorito()) {
                System.out.println("This sticker is one of your favourites!"); // Visual hint
        }
}

// Marks a sticker as a favourite
public void marcarFavorito(Cromo cromo) {
        cromo.setFavorito(true); // Changes the internal state
        System.out.println(cromo.getNombre() + " marked as favourite.");
}
```

=== "Python"
```python
# Sporting statistics model
class Estadistica:
        def __init__(self, partidos, goles, asistencias, valoracion):
                self.partidos = partidos
                self.goles = goles
                self.asistencias = asistencias
                self.valoracion = valoracion

# Football sticker model
class Cromo:
        def __init__(self, nombre, favorito, estadistica=None):
                self.nombre = nombre
                self.favorito = favorito
                self.estadistica = estadistica

        def marcar_favorito(self):
                self.favorito = True # Marks it as a favourite

        def mostrar_estadisticas(self):
                print(f"Player: {self.nombre}")
                if self.estadistica:
                        print(f"Goals: {self.estadistica.goles}")
                        print(f"Matches: {self.estadistica.partidos}")
                        print(f"Assists: {self.estadistica.asistencias}")
                        print(f"Rating: {self.estadistica.valoracion}")
                if self.favorito:
                        print("This sticker is one of your favourites!") # Visual tooltip

# Real use case
e = Estadistica(30, 12, 5, 8.7)
c = Cromo("Messi", False, e)
c.mostrar_estadisticas() # First lookup
c.marcar_favorito()      # Mark as favourite
c.mostrar_estadisticas() # Shows the change
```

=== "JavaScript"
```javascript
// Statistics model
class Estadistica {
        constructor(partidos, goles, asistencias, valoracion) {
                this.partidos = partidos;
                this.goles = goles;
                this.asistencias = asistencias;
                this.valoracion = valoracion;
        }
}

// Sticker model and operations
class Cromo {
        constructor(nombre, favorito, estadistica = null) {
                this.nombre = nombre;
                this.favorito = favorito;
                this.estadistica = estadistica;
        }
        marcarFavorito() {
                this.favorito = true; // Changes the state
        }
        mostrarEstadisticas() {
                console.log(`Player: ${this.nombre}`);
                if (this.estadistica) {
                        console.log(`Goals: ${this.estadistica.goles}`);
                        console.log(`Matches: ${this.estadistica.partidos}`);
                        console.log(`Assists: ${this.estadistica.asistencias}`);
                        console.log(`Rating: ${this.estadistica.valoracion}`);
                }
                if (this.favorito) {
                        console.log('This sticker is one of your favourites!'); // Visual tooltip
                }
        }
}

// Real use case
let e = new Estadistica(30, 12, 5, 8.7);
let c = new Cromo('Messi', false, e);
c.mostrarEstadisticas(); // First lookup
c.marcarFavorito();      // Mark as favourite
c.mostrarEstadisticas(); // Shows the change
```

---

## :bookmark: Annotations and footnotes

!!! annotation "Why use favourites?"
        Marking a sticker as a favourite gives you quick access to your most valuable cards and personalises the experience.

[^1]: The `mostrarEstadisticas` method can be adapted to show more data depending on your application's model.
[^2]: The models shown are simplified to make them easier to understand and can be extended with more attributes.

---

These examples show how to read and change a sticker's data in different languages. You can adapt the logic to your own environment or preferred language.
