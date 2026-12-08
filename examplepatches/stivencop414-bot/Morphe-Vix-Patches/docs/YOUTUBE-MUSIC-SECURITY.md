# Informe de Seguridad y Análisis Estático/Dinámico

- **APK Original (`YT music 9.47.53.apkm`):** SHA-256 `364a683bf2bb245be646df7794c9375aea0eba3dbaa84952deb378f655e3da6d` (corroborado en APKMirror como bundle oficial YouTube Music `9.47.53`; firma `base.apk` verificada v3/v3.1/SourceStamp con certificados oficiales Google `6a2f65ec...` y `a2a1ad7b...`).
- **APK Generado (`ytm_9.47.53_patchlab_all.apk`):** SHA-256 `5d89b73bf476bc230944beecc957c0b97765abaad833c35f70c0fd8bbf2b0f2c` (firmado con clave de pruebas Morphe v2; `apksigner verify --min-sdk-version 32` = **VALID**; no falsifica firmas oficiales).
- **Bundle Morphe (`patches-0.19.0-ytm.mpp`):** SHA-256 `daaf771b67bf15412e5e9533e4e58a46b9dbc1d8cc472ff08ee357abe7dc32b6`.

## Resultados de Auditoría (`7/7 PASS`)
- Permisos eliminados: `com.google.android.gms.permission.AD_ID` (y permiso interno renombrado al nuevo paquete `app.patchlab.android.apps.youtube.music.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`).
- Permisos peligrosos añadidos: **0**.
- Componentes de telemetría deshabilitados en `AndroidManifest.xml` (`5`): `AppMeasurementReceiver`, `AppMeasurementService`, `AppMeasurementJobService`, `PhenotypeUpdateBackgroundBroadcastReceiver`, `LifeboatReceiver`.
- Bibliotecas nativas `.so`: **24/24** idénticas bit a bit (`SHA-256` 100% intacto).
- Extensión Java/Smali propia (`PatchLabMusicPrefs` + `PatchLabMusicMenu`, `9,268 bytes` DEX): **0** sockets de red, **0** carga dinámica de código, **0** reflexión, **0** credenciales/secretos embebidos.
- Verificación VirusTotal por hash: El hash SHA-256 del `.apkm` original coincide con el release oficial en APKMirror; el APK de pruebas privado **no** se subió a servicios externos de terceros conforme a la política de privacidad del proyecto.
- **Nota de rigor:** La ausencia de hallazgos estáticos y de crashes en Limrun no constituye garantía absoluta; se recomienda auditoría periódica con MobSF local en cada nueva versión de YTM.
