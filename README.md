# Friendly Creepers (Forge 1.20.1)

## Compilar en GitHub (sin instalar nada)
1. Crea un repositorio nuevo en github.com.
2. Sube TODO el contenido de esta carpeta (incluida `.github/workflows/build.yml`).
3. Pestaña **Actions** -> "Build mod" -> espera ~5 min.
4. Entra en la ejecución terminada -> **Artifacts** -> descarga `friendlycreepers-jar`.
5. Descomprime y copia `friendlycreepers-1.0.0.jar` a la carpeta `mods` de Minecraft 1.20.1 con Forge.

## Compilar en local
Necesitas JDK 17 y Gradle 8.1.1:  `gradle build`  -> jar en `build/libs/`.
