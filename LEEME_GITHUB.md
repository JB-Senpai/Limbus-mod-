# Obtener el JAR de Limbus Mod usando GitHub

Este proyecto incluye un flujo de GitHub Actions para compilar el mod automáticamente. No necesitas instalar Java ni Gradle en tu PC.

## Pasos

1. Descomprime este ZIP en tu PC.
2. Entra a https://github.com/ y crea un repositorio nuevo (puede ser privado).
3. Dentro del repositorio, selecciona **Add file → Upload files**.
4. Arrastra TODO el contenido de la carpeta `limbus-mod` descomprimida, incluida la carpeta oculta `.github`.
   - Comprueba que `.github/workflows/build.yml` quede en esa ruta exacta dentro del repositorio.
   - No subas solamente el ZIP: GitHub debe recibir los archivos y carpetas del proyecto.
5. Pulsa **Commit changes**.
6. Abre la pestaña **Actions** del repositorio y entra en la ejecución llamada **build**.
7. Cuando termine con una marca verde, abre la ejecución y descarga el artefacto **limbusmod-jar**.
8. Dentro del ZIP descargado encontrarás `limbusmod-0.1.0.jar`. Ese es el mod; no necesitas el archivo `-sources.jar`.

## Instalar en Minecraft

Copia `limbusmod-0.1.0.jar` a la carpeta `mods` de tu perfil de Minecraft con Fabric para Minecraft 1.21.11. También necesitas Fabric API 0.141.3+1.21.11.

Si la ejecución de GitHub Actions termina en rojo, abre el registro de esa ejecución y comparte aquí el error para corregirlo.
