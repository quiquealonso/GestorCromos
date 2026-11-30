# :material-cog: Installation

Follow these steps to set up the runtime environment on your computer.

### Prerequisites
You need the Java Development Kit (JDK) version 21 or later installed.

### Setup by operating system

=== "Windows"
    1. Download the release's `.zip` file.
    2. Unzip it into `C:\Program Files\GestorCromos`.
    3. Run the `.exe` file.

=== "Linux"
    1. Open the terminal and make the file executable:
       ```bash
       chmod +x GestorCromos.jar
       ```
    2. Launch the application:
       ```bash
       java -jar GestorCromos.jar
       ```

=== "macOS"
    1. Drag the application into the `Applications` folder.
    2. Go to *Security settings* to allow apps from unidentified developers.

!!! danger "Warning"
    Don't try to run the file without first setting up the JavaFX environment variables, or the interface won't load properly.
