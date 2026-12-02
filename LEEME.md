# Limbus Mod (Fabric 1.21.11) — cómo obtener el .jar

Hay DOS caminos. Elige uno.

## Camino B (sin instalar nada y sin subir carpetas): GitHub construye el .jar
Necesitas SOLO dos archivos: `proyecto.zip` (este proyecto) y `build.yml`.
1. Crea un repositorio nuevo en github.com y sube `proyecto.zip` con "Add file -> Upload files" (el zip se sube sin descomprimir).
2. "Add file -> Create new file". En el nombre escribe exactamente `.github/workflows/build.yml` (al escribir "/" GitHub crea las carpetas solo). Pega dentro el texto de `build.yml` y pulsa "Commit changes".
3. Pestaña **Actions** -> **build** -> espera a que termine (o "Run workflow").
4. Entra a la ejecución y descarga el artefacto **limbusmod-jar**: dentro está `limbusmod-0.1.0.jar` (ignora el que termina en `-sources`).

## Camino A (en tu PC)

Necesitas: JDK 21, internet (la primera compilación descarga Minecraft y Fabric API).

## 1. Archivos del wrapper de Gradle
Este proyecto NO trae `gradlew` (no se puede generar sin internet). Lo más fácil:
1. Entra a https://fabricmc.net/develop/template y genera una plantilla para Minecraft 1.21.11 (mappings: Mojang).
2. Copia de esa plantilla a esta carpeta: `gradlew`, `gradlew.bat` y la carpeta `gradle/`.
   (No copies su `src/`, `build.gradle` ni `gradle.properties`; usa los de aquí.)
3. Si Gradle protesta por la versión de Loom/Loader/Fabric API, copia los valores de la plantilla a `gradle.properties`.

## 2. Compilar
    ./gradlew build        (Windows: gradlew.bat build)
El mod queda en `build/libs/limbusmod-0.1.0.jar` (NO uses el que termina en `-sources`).

## 3. Instalar
Copia ese .jar y `fabric-api-0.141.3+1.21.11.jar` a la carpeta `mods` de tu Minecraft con Fabric 1.21.11.

## 4. Probar (versión 0.3)
- Creativo: pestaña "Limbus: IDs" -> SOLO el ítem de la ID de Rodion. Con eso basta: la ropa y el arma salen solas al activarla.
- **Z** (configurable en Controles > "Limbus Mod"): activa la ID (hace falta tener el ítem en el inventario). Se pone el HUD de Limbus
  (se ocultan corazones, comida y armadura; el hotbar y la mira se quedan), se te viste con la ropa de Rodion (solo en ranuras de armadura
  vacías, nunca reemplaza otra armadura) y se te entrega su arma. **Z otra vez**: vuelve el HUD normal y la ropa y el arma desaparecen
  (se crean de nuevo al activarla, así que no se pierde nada).
- **R / G / V**: skills 1, 2 y 3 (configurables). Atacan a la entidad que tengas al frente (hasta 4.5 bloques).
- **Enfriamientos**: cada tarjeta muestra una cuenta regresiva en segundos (se edita en el JSON de la ID: `cooldownSeconds` por skill).
  Sobre las tarjetas: "3-2 al agotar el Ojo: faltan N", "OVERHEAT: el Ojo vuelve en Xs" y "3-2 LISTO" cuando el skill potenciado está disponible.
- **Guardado**: la ID equipada se guarda en `<mundo>/limbusmod/players.json` (cada 10 s, al salir y al cerrar el servidor). Si ese archivo se
  daña, se respalda como `players.json.bak` y el servidor sigue sin caerse.
- También funcionan: clic derecho al ítem de la ID, `/limbus skill 1|2|3`, `/limbus info`, `/limbus unequip`.
- Si algo falla, manda `logs/latest.log` (busca "limbusmod" o el error de compilación completo).

## Cambiar las texturas de la ropa
Reemplaza estos PNG manteniendo el nombre y el tamaño exacto, y vuelve a compilar:
- `assets/limbusmod/textures/entity/equipment/humanoid/rodion.png` (64x32): gorra, abrigo y botas puestos.
- `assets/limbusmod/textures/entity/equipment/humanoid_leggings/rodion.png` (64x32): pantalón puesto.
- `assets/limbusmod/textures/item/rodion_*.png` (16x16): iconos de los ítems (rodion_id, rodion_helmet, rodion_chestplate, rodion_leggings, rodion_boots, rodion_weapon).

## Pruebas del núcleo (sin Minecraft)
    sh run_tests.sh      -> debe terminar con "passed=98 failed=0"
