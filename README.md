# Paraules — demo Android

Aplicación sencilla de comunicación para móvil, hecha con Kotlin y Jetpack Compose a partir del diseño `Pantalla2Movil` de Figma.

## Abrir en Android Studio

1. Abre esta carpeta con **Open**.
2. Deja que Gradle sincronice el proyecto.
3. Ejecuta la configuración `app` en un móvil o emulador. La aplicación se abre en horizontal.

## Funcionamiento

- La pantalla principal contiene dos paneles.
- El panel izquierdo muestra las 16 categorías. Al tocar una, aparecen sus palabras y un botón inferior permite volver a las categorías.
- Las categorías y sus palabras se muestran en listas desplazables. El diccionario incluye 300 sustantivos catalanes.
- Las palabras elegidas aparecen en orden en el panel derecho. Al tocar una palabra elegida otra vez, se quita de la selección.
- Se pueden seleccionar hasta 10 palabras. El botón de papelera limpia la selección y vuelve a las categorías.

La aplicación usa la tipografía Atkinson Hyperlegible y conserva previews de los modos de categorías, palabras y selección.
