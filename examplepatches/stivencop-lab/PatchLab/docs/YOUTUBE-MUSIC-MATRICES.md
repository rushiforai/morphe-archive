# Matrices de Compatibilidad, Dependencias y Conflictos — PatchLab YouTube Music (`v0.21`)

## 1. Matriz de Compatibilidad
- **Aplicación:** YouTube Music (`com.google.android.apps.youtube.music`)
- **Versión objetivo verificada:** `9.47.53` (`versionCode = 94753240`, `minSdk = 32`, `arm64-v8a`)
- **Firmas oficiales admitidas:** `6a2f65ec694a6a632acdcb5080912a565f903d4b8d83f0eb8e44fbdf2660d8e1` (API 33+) y `a2a1ad7ba7f41dfca4514e2afeb90691719af6d0fdbed4b09bbf0ed897701ceb` (API 24–32)
- **Soporte MicroG-RE (GmsCore):** Requerido en instalaciones sin root (`app.revanced.android.gms`, SHA-1 spoofed `afb0fed5eeaebdd86f56a97742f4b6b33ef59875`)
- **Compatibilidad Morphe:** `morphe-patcher 2.4.0`, `Morphe Manager >= 2.6.0`, `morphe-desktop 2.6.3`
- **Impacto sobre apps previas de PatchLab (Ditu, Obsidian, TV Colombia Play, ViX, YouTube):** **0 regresiones** (`ExtensionSmaliCheckKt` valida `11/11` extensiones: incluye `YouTube Music` + `YouTube Music AV switch`).

## 2. Matriz de Parches (`15`), Dependencias y Estado de Pruebas

| Parche | Categoría | Default | Dependencias | Prueba Individual | Prueba Combinada + Limrun Autenticado |
|---|---|---:|---|---|---|
| **GmsCore support** | Misc | `True` *(REQUIRED non-root)* | None | **PASS** | **PASS (Login real con cuenta Google vía MicroG-RE 7.5.0, `gservices` OK)** |
| **Stability and startup fixes** | Misc | `True` | None | **PASS** | **PASS (`ContentProviderPutAll` null-map + Litho loop; 0 crashes / 0 ANR)** |
| **Change package name** | Misc | `True` | None | **PASS** | **PASS (paquete paralelo + fallback `.fileprovider` corregido)** |
| **PatchLab Music settings** | Misc | `True` | None | **PASS** | **PASS (diálogo en español con 15 toggles verificado en vivo)** |
| **Hide ads and promotional UI** | Ads | `True` | PatchLab Music settings | **PASS** | **PASS (10 capas: 0 anuncios de audio/video y 0 overlays en 5+ pistas)** |
| **Remove background playback restrictions** | Playback | `True` | PatchLab Music settings | **PASS** | **PASS (`MediaSession active=true` + `AudioTrack state:started` en segundo plano)** |
| **Enable audio/video switch and exclusive audio** | Playback | `True` | PatchLab Music settings | **PASS** | **PASS (Song ↔ Video verificado en vivo en 2 pistas con cuenta gratuita)** |
| **AI DJ MediaSession bridge** | Interaction | `True` *(toggle off por defecto)* | PatchLab Music settings | **PASS** | **PASS (activado en vivo: `Track metadata` + `Playback state=3` en logcat)** |
| **Optimize memory and image cache** | Performance | `True` | PatchLab Music settings | **PASS** | **PASS (SDK verified + `meminfo` medido en vivo)** |
| **Optimize startup, CPU, and battery** | Performance | `True` | PatchLab Music settings | **PASS** | **PASS (arranque en frío `736 ms`, `resourceXml` binary AXML)** |
| **Disable analytics and telemetry** | Privacy | `True` | PatchLab Music settings | **PASS** | **PASS (`resourceXml` binary AXML, `AD_ID` eliminado)** |
| **Optimize network and QUIC** | Network | `True` | PatchLab Music settings | **PASS** | **PASS (HTTP/2 preservado al desactivar QUIC)** |
| **Disable DRC audio compression** | Audio | `True` | PatchLab Music settings | **PASS** | **PASS (SDK verified + reproducción verificada)** |
| **Disable audio ducking pause** | Audio | `False` | PatchLab Music settings | **PASS** | **PASS (standalone + SDK verified)** |
| **Allow screenshots and screen recording** | Interaction | `True` | PatchLab Music settings | **PASS** | **PASS (9 capturas en vivo verificadas)** |

## 3. Matriz de Conflictos
- **Conflictos internos entre los 15 parches PatchLab Music:** **Ninguno** (`14` por defecto + `1` opcional verificados con `--validate --verify-with-sdk`, `37,499` clases en `8` DEX).
- **Conflictos conocidos si se combina con `MorpheApp/morphe-patches`:** No activar duplicados de `GmsCore support`, `Change package name`, `Hide music video ads`, `Remove background playback restrictions`, `Enable exclusive audio playback`, `Disable DRC audio`, `Disable QUIC protocol` ni `Disable audio ducking`.
