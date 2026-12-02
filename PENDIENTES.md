# Núcleo de combate (Rodion) — estado y pendientes

Todo lo de `limbusmod.core` es Java puro (sin Minecraft), probado con `./run_tests.sh` (98 pruebas, incluye 200 000 ejecuciones aleatorias sin errores).

## Verificado contra datos publicados
- Rangos de daño de los 6 skills de ataque (Uptie IV, nivel 65, objetivo del mismo nivel): coinciden exactos.
- Modelo de monedas: el poder se acumula con las caras (base + poder de moneda × caras hasta esa moneda), redondeo al entero más cercano por moneda.

## POR CONFIRMAR (implementado de forma provisional)
1. Cuenta inicial de un estado al crearse con "Inflict X" (se asume 1; luego solo suben los "+Count").
2. Poise: solo baja 1 de Count por crítico (no decae por turno).
3. Tremor: baja 1 de Count al final de cada turno virtual.
4. Duración de Shin: 1 turno virtual.
5. Tremor Burst: sube el umbral de stagger solo durante el turno virtual actual.
6. Tremor - Scorch: daño = (Potency Tremor + Potency Burn) / 2, y -1 de Count de Burn. "Amplitude Conversion" se modela como activar Scorch en el objetivo.
7. Reload = subir la munición hasta 5. Munición inicial = 5.
8. Cervo y Disposal NO cuentan como "Base Skill" para los bonos de Shin/Palermo.
9. La pasiva La Spada di Palermo está desactivada por defecto (`palermoOwned = false`).

## Versión 0.2 (capa de Minecraft)
- Tecla Z, teclas R/G/V, HUD, paquetes cliente-servidor y ropa: escritos con las APIs de 1.21.11 de la documentación de Fabric, SIN compilar aquí.
- La ID equipada se guarda en el mundo (players.json). La lógica de guardado está probada; la escritura de archivos en Minecraft no.
- Ropa y arma ligadas a la ID: aparecen al activarla y se retiran al desactivarla. Si mueres, se vuelven a poner al reaparecer.
- El HUD muestra cuentas regresivas de los enfriamientos y los requisitos del 3-2; aún no muestra el stagger del objetivo.
- El arma de Rodion es solo un ítem decorativo (los ataques son los skills).

## Aún no incluido
- Skills de defensa (Fuck Off!, Precognition), clash, pasiva Saikai, pasiva de soporte.
- La capa de Minecraft (proyecto Fabric 1.21.11, ítem de ID, ranura).
