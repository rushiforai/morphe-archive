# Roa's Patches

Parches de **Morphe** para mejorar **GitHub Mobile (`com.github.android`)** con estética **Catppuccin Mocha / `system24`** (acento Mauve `#cba6f7`, bordes rectos `0px`, tipografía monoespaciada), feed diario de repositorios en tendencia, puente a funciones exclusivas de navegador y un menú de ajustes modular, además de compatibilidad con **Android 11–13 (API 30–33)** para **Google Antigravity (`com.google.android.apps.antigravity`)**.

### Añadir a Morphe Manager

Pulsa para añadir esta fuente: https://morphe.software/add-source?github=Roaham/Roas-Patches

## Parches incluidos

<!-- PATCHES_START EXPANDED -->
> **[v1.4.0](https://github.com/Roaham/Roas-Patches/releases/tag/v1.4.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**8 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**GitHub**](PATCHES.md#github-comgithubandroid) | 6 | `1.289.1` | [`com.github.android`](https://play.google.com/store/apps/details?id=com.github.android) |
| 2 | [**Google Antigravity**](PATCHES.md#google-antigravity-comgoogleandroidappsantigravity) | 2 | `2026.12.18.1048586977` | [`com.google.android.apps.antigravity`](https://play.google.com/store/apps/details?id=com.google.android.apps.antigravity) |
<!-- PATCHES_END -->

### Google Antigravity (`com.google.android.apps.antigravity`)

| Parche | Por defecto | Qué hace |
| --- | --- | --- |
| **Android 11 compatibility** | Sí | Baja `minSdkVersion` de `34` a `30` (Android 11) y sustituye llamadas a métodos y campos de API 31–34 (`SplashScreen`, `Gainmap`, `AccessibilityAction`, `Build.SOC_*`, `Configuration.fontWeightAdjustment`, `BroadcastOptions`, `PackageInfoFlags`, `getParcelableExtra` de 2 argumentos, etc.) por shims seguros en `ApiCompat`. |
| **MicroG support** | Sí | Redirige Google Play Services, Phenotype y el login de cuentas (`GoogleAuthAangService`, `AccountContentProvider`) a **Morphe MicroG 8.0.2+** (`app.morphe.android.gms`), añade `SPOOFED_PACKAGE_NAME` / `SPOOFED_PACKAGE_SIGNATURE` (SHA-1 `23508e20...`), añade `<queries>` y el permiso `GET_ACCOUNTS` (y lo solicita en tiempo de ejecución). |

## Compatibilidad verificada

- **GitHub Mobile (`com.github.android`)**: `v1.289.1` (versionCode `961`, `minSdk 32`, XAPK) + soporte experimental para futuras versiones.
  - Certificado original SHA-256: `df08c9f2d809189d9d506497c15745a7395a41536efb433e3aee1aedbe11b261`.
- **Google Antigravity (`com.google.android.apps.antigravity`)**: `v2026.12.18.1048586977` (versionCode `1000000144`, `minSdk 34 → 30`, APKM) + soporte experimental para futuras versiones.
  - Certificado original SHA-256: `618fbe3ba053b7bc58d8b0e9899af7074af6f8a4005b4980d91d8ea842813215` (SHA-1: `23508e20330e66922857b7be3ad8a227a147ff11`).
  - Requiere **Morphe MicroG 8.0.2+** (`app.morphe.android.gms`) y aceptar el permiso `GET_ACCOUNTS` al abrir la app para cargar e iniciar sesión con cuentas de Google.

## Menú de ajustes modular

Funciona a dos niveles:
1. **En Morphe Manager / CLI (tiempo de parcheo):** activa o desactiva cada parche de forma independiente (y configura las opciones del tema).
2. **Dentro de la app (`Ajustes → roa's patches :: ajustes`):** solo aparecen las opciones de los parches realmente aplicados (reescrito automáticamente en `finalize` sobre `RoaSettings.getIncludedSettings()`).

## Compilar y parchear en local

Requiere **JDK 17** y Android SDK.

```bash
# Compilar el bundle .mpp y validar API Android (AnimalSniffer)
JAVA_HOME=/usr/lib/jvm/java-17-openjdk ./gradlew buildAndroid

# Resultado en: patches/build/libs/patches-*.mpp
```

Parchear con `morphe-desktop`:

```bash
java -jar morphe-desktop-2.9.0-all.jar patch \
  --validate \
  -p patches/build/libs/patches-1.0.0.mpp \
  -o GitHub_patched.apk \
  GitHub_1.289.1_APKPure.xapk
```

## Licencia

Roa's Patches está licenciado bajo [GNU General Public License v3.0](LICENSE).
