# :material-cog: Instalación

Sigue estos pasos para configurar el entorno de ejecución en tu equipo.

### Requisitos previos
Es necesario tener instalado el Java Development Kit (JDK) versión 21 o superior.

### Configuración por Sistema Operativo

=== "Windows"
    1. Descarga el archivo `.zip` del release.
    2. Descomprime en `C:\Program Files\GestorCromos`.
    3. Ejecuta el archivo `.exe`.

=== "Linux"
    1. Abre la terminal y otorga permisos de ejecución:
       ```bash
       chmod +x GestorCromos.jar
       ```
    2. Lanza la aplicación:
       ```bash
       java -jar GestorCromos.jar
       ```

=== "macOS"
    1. Arrastra la aplicación a la carpeta de `Applications`.
    2. Ve a *Ajustes de Seguridad* para permitir la ejecución de desarrolladores no identificados.

!!! danger "Advertencia"
    No intentes ejecutar el archivo sin haber configurado previamente las variables de entorno de JavaFX, o la interfaz no se cargará correctamente.