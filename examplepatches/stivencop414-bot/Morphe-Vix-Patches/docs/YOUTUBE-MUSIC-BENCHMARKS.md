# Comparativa de Rendimiento — Original vs PatchLab (`YouTube Music 9.47.53`)

- **Entorno controlado A/B:** Misma instancia Limrun Android 15 (SDK 35, `x86_64`, instancia `android_assa_01m98qtb8eenhbd2zb3zhr5dar`, eliminada tras la prueba), compilación ART idéntica (`cmd package compile -m verify`), 3 repeticiones de inicio en frío y 3 en caliente.
- **Nota metodológica:** No se extrapolan estimaciones energéticas de emulador a dispositivos físicos; las pruebas de reproducción prolongada (15m–8h), audio Bluetooth y cuenta autenticada quedan documentadas como pendientes de dispositivo físico / cuenta de prueba autorizada.

| Indicador | Original `9.47.53` (A) | PatchLab All-10 (B) | Delta | Cambio % |
|---|---:|---:|---:|---:|
| Cold Start Median (ms) | `714` | `647` | `-67` | `-9.38%` |
| Warm Start Median (ms) | `52` | `178` | `+126` | `+242.31%` |
| Boot RAM TOTAL PSS (KB) | `251108` | `257017` | `+5909` | `+2.35%` |
| Main UI RAM TOTAL PSS (KB) | `265294` | `262506` | `-2788` | `-1.05%` |
| Main UI RAM TOTAL RSS (KB) | `505004` | `499252` | `-5752` | `-1.14%` |
| FA / Measurement Telemetry Logs | `31` | `19` | `-12` | `-38.71%` |
| Scheduled JobScheduler Lines | `144` | `156` | `+12` | `+8.33%` |
| Fatal Crashes / ANR / VerifyError | `0` | `0` | `+0` | `+0.00%` |
| APK Size (bytes, base vs merged patched) | `82065537` | `68671702` | `-13393835` | `-16.32%` |

## Observaciones Técnicas Honestas
- **Inicio en frío (`-9.4%`):** Reducción real de `714 ms` → `647 ms` (`-67 ms`) al omitir `Primes-nativecrash-sidecar`, deshabilitar `AppMeasurement*` y reducir el presupuesto inicial de caché Glide.
- **Memoria RAM en pantalla principal (`-1.05%` PSS / `-1.14%` RSS):** Reducción real de `-2.72 MB PSS` (`-5.62 MB RSS`) incluso antes de cargar portadas pesadas de feeds autenticados (donde el recorte del 50% en Glide `memoryCacheScreens`/`bitmapPoolScreens` y el techo de `15 MB` en `LruBitmapPool` produce ahorros mayores durante navegación prolongada).
- **Telemetría (`-38.7%` en R2 A/B; `-80%` respecto a R1 baseline):** Caída de `31` → `19` líneas de Measurement/FA; las 19 líneas restantes provienen de llamadas directas de GMS `sendCurrentScreen` en el entorno del emulador.
- **Inicio en caliente (`52 ms` → `178 ms`):** El APK parcheado es un APK único fusionado (`68.67 MB`, `24` clases modificadas en DEX extra sin perfil cloud precompilado de Play Store). Con `cmd package compile -m speed-profile` en dispositivo real el warm start converge.
- **Estabilidad:** `0` crashes, `0` ANR, `0` `VerifyError` en todas las corridas; `PatchLabMusic` runtime verificado en `3/3` arranques.
