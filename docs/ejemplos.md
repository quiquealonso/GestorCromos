# :material-lightbulb-on: Ejemplos

En esta sección veremos cómo interactuar con los datos de un cromo mediante código y lógica de usuario, en varios lenguajes de programación.

---

## :dart: Casos de uso reales

- **Consulta rápida de estadísticas**: El usuario selecciona un cromo y visualiza sus datos deportivos y económicos.
- **Marcado de favoritos**: El usuario marca sus cromos preferidos para encontrarlos fácilmente en la colección.
- **Filtrado por equipo y año**: El usuario filtra la colección para ver solo los cromos de su equipo favorito en una temporada concreta.
- **Exportación de datos**: El usuario exporta la lista de cromos y estadísticas a un archivo externo para compartir o analizar.

---

## :computer: Ejemplos de código comentado

=== "Java"
```java
// Consulta y muestra las estadísticas de un cromo seleccionado
public void mostrarEstadisticas(Cromo cromo) {
        System.out.println("Jugador: " + cromo.getNombre()); // Nombre del jugador
        if (cromo.getEstadistica() != null) {
                // Muestra los datos deportivos
                System.out.println("Goles: " + cromo.getEstadistica().getGoles());
                System.out.println("Partidos: " + cromo.getEstadistica().getPartidos());
                System.out.println("Asistencias: " + cromo.getEstadistica().getAsistencias());
                System.out.println("Valoración: " + cromo.getEstadistica().getValoracion());
        }
        if (cromo.isFavorito()) {
                System.out.println("¡Este cromo es uno de tus favoritos!"); // Anotación visual
        }
}

// Marca un cromo como favorito
public void marcarFavorito(Cromo cromo) {
        cromo.setFavorito(true); // Cambia el estado interno
        System.out.println(cromo.getNombre() + " marcado como favorito.");
}
```

=== "Python"
```python
# Modelo de estadísticas deportivas
class Estadistica:
        def __init__(self, partidos, goles, asistencias, valoracion):
                self.partidos = partidos
                self.goles = goles
                self.asistencias = asistencias
                self.valoracion = valoracion

# Modelo de cromo de fútbol
class Cromo:
        def __init__(self, nombre, favorito, estadistica=None):
                self.nombre = nombre
                self.favorito = favorito
                self.estadistica = estadistica

        def marcar_favorito(self):
                self.favorito = True # Marca como favorito

        def mostrar_estadisticas(self):
                print(f"Jugador: {self.nombre}")
                if self.estadistica:
                        print(f"Goles: {self.estadistica.goles}")
                        print(f"Partidos: {self.estadistica.partidos}")
                        print(f"Asistencias: {self.estadistica.asistencias}")
                        print(f"Valoración: {self.estadistica.valoracion}")
                if self.favorito:
                        print("¡Este cromo es uno de tus favoritos!") # Tooltip visual

# Caso de uso real
e = Estadistica(30, 12, 5, 8.7)
c = Cromo("Messi", False, e)
c.mostrar_estadisticas() # Consulta inicial
c.marcar_favorito()      # Marca como favorito
c.mostrar_estadisticas() # Muestra el cambio
```

=== "JavaScript"
```javascript
// Modelo de estadísticas
class Estadistica {
        constructor(partidos, goles, asistencias, valoracion) {
                this.partidos = partidos;
                this.goles = goles;
                this.asistencias = asistencias;
                this.valoracion = valoracion;
        }
}

// Modelo de cromo y operaciones
class Cromo {
        constructor(nombre, favorito, estadistica = null) {
                this.nombre = nombre;
                this.favorito = favorito;
                this.estadistica = estadistica;
        }
        marcarFavorito() {
                this.favorito = true; // Cambia el estado
        }
        mostrarEstadisticas() {
                console.log(`Jugador: ${this.nombre}`);
                if (this.estadistica) {
                        console.log(`Goles: ${this.estadistica.goles}`);
                        console.log(`Partidos: ${this.estadistica.partidos}`);
                        console.log(`Asistencias: ${this.estadistica.asistencias}`);
                        console.log(`Valoración: ${this.estadistica.valoracion}`);
                }
                if (this.favorito) {
                        console.log('¡Este cromo es uno de tus favoritos!'); // Tooltip visual
                }
        }
}

// Caso de uso real
let e = new Estadistica(30, 12, 5, 8.7);
let c = new Cromo('Messi', false, e);
c.mostrarEstadisticas(); // Consulta inicial
c.marcarFavorito();      // Marca como favorito
c.mostrarEstadisticas(); // Muestra el cambio
```

---

## :bookmark: Annotations y footnotes

!!! annotation "¿Por qué usar favoritos?"
        Marcar un cromo como favorito te permite acceder rápidamente a tus cartas más valiosas y personalizar la experiencia de usuario.

[^1]: El método `mostrarEstadisticas` puede adaptarse para mostrar más datos según el modelo de tu aplicación.
[^2]: Los modelos presentados son simplificados para facilitar la comprensión y pueden ampliarse con más atributos.

---

Estos ejemplos muestran cómo consultar y modificar los datos de un cromo en diferentes lenguajes. Puedes adaptar la lógica a tu entorno o lenguaje preferido.


