# Parche de privacidad — Quetta Browser 2.2.7 (1560295)

Corresponde al pendiente **"0. En P2: poner `cloak_block_yt_proxy` en verdadero por
defecto"** y a los candidatos de Mixpanel/ping diario/informes de la
**Parte 3** de `gracie-quetta-v15-lista-datos.md`.

## Qué cambia (2 instrucciones, en 2 archivos)

| Archivo | Método | Antes | Después | Efecto |
|---|---|---|---|---|
| `base/apktool/smali/ft.smali` (línea 55) | `Lft;->a(Landroid/content/Context;)V` | `const/4 v2, 0x1` | `const/4 v2, 0x0` | Las tres claves `cloak_report_crash_enable`, `cloak_report_daily_enable` y `cloak_report_analytics_enable` pasan de valer `true` por defecto a `false`. Esto apaga el interruptor maestro de Mixpanel (`Ll25;->b`), el ping diario (`Ll25;->e`) y el flag de informes de fallos, **sin tocar el resto del método** |
| `split_chrome/apktool/smali/mdq.smali` (línea 209) | `Lmdq;->b(...)V` | `const/4 v1, 0x0` | `const/4 v1, 0x1` | `cloak_block_yt_proxy` pasa de "permitido" a "bloqueado" por defecto → el túnel `yt-proxy` (parte 4: puede usar tu internet de intermediario, reenvía cookies si falla un video) queda cerrado salvo que el usuario lo reactive a mano |

Ambos cambios son **el valor por defecto**, no una eliminación de la
función: si en el teléfono ya existe una preferencia guardada (por
ejemplo porque ya tocaste el interruptor en Settings), esa preferencia
sigue mandando. Solo cambia lo que pasa quien nunca tocó el ajuste —
que, según la lista, es el caso por defecto de la app tal como se
instala desde la Play Store.

Verificado: cada constante es la única ocurrencia de ese patrón exacto
en su archivo (ver el diff de abajo), así que no hay riesgo de haber
tocado otra cosa sin querer.

```diff
--- base/apktool/smali/ft.smali
+++ base/apktool/smali/ft.smali (parcheado)
-    const/4 v2, 0x1
+    const/4 v2, 0x0

--- split_chrome/apktool/smali/mdq.smali
+++ split_chrome/apktool/smali/mdq.smali (parcheado)
-    const/4 v1, 0x0
+    const/4 v1, 0x1
```

## Qué NO cambia todavía (para no romper nada sin probarlo)

- **Favicon vía `f.quetta.net`** (`cp9.java`): la URL se construye
  siempre, sin leer ningún ajuste en ese punto del código. Apagarlo
  significa interceptar antes de esa llamada; no lo toqué porque no
  alcancé a confirmar qué pasa en la UI si el favicon nunca llega
  (¿ícono roto, o ya hay un *fallback* local?). Candidato para la
  siguiente entrega.
- **Sesión y sincronización** (`online-sync.quetta.net`): la propia
  lista lo deja para una entrega aparte ("después se modifique la app
  para quitar la sesión y la sincronización"), y mientras tanto
  recomienda cerrar sesión/apagar sync desde los ajustes — que es lo
  que, según la lista, ya hiciste.
- **`ACCESS_ADSERVICES_AD_ID` / `ACCESS_ADSERVICES_ATTRIBUTION` /
  `QUERY_ALL_PACKAGES`**: son permisos del manifiesto, no un default en
  código; quitarlos puede romper cosas que no se probaron
  (ej. detectar qué apps abren un enlace). La lista pide comprobar
  antes qué se rompe — lo dejo pendiente igual que lo tenías.
- **Firebase Analytics**: ya se apaga como efecto colateral de A)
  cuando tanto estadísticas como ping diario quedan en `false` (`ft.java`
  enciende Firebase si cualquiera de los dos está activo), así que no
  hacía falta un tercer cambio aparte.

## Cómo aplicarlo (ruta rápida, sin pasar por Gradle)

Como ya tienes `decompiled.zip` con `apktool` corrido sobre las 4
particiones, la vía más corta es reconstruir solo los dos módulos que
cambian:

```bash
# 1) Reemplaza los dos archivos smali por los de smali-patched/ en tu
#    copia de trabajo del zip (NO en el zip original, por si hay que volver atrás)

# 2) Reconstruye cada módulo tocado
apktool b decompiled/base/apktool          -o base-patched.apk
apktool b decompiled/split_chrome/apktool  -o split_chrome-patched.apk

# 3) Firma TODOS los módulos (los tocados y los que no) con la MISMA
#    clave nueva — una app re-empaquetada no puede usar la firma
#    original de Quetta
apksigner sign --ks tu-keystore.jks base-patched.apk
apksigner sign --ks tu-keystore.jks split_chrome-patched.apk
apksigner sign --ks tu-keystore.jks split_on_demand.apk        # sin tocar, pero hay que firmarlo igual
apksigner sign --ks tu-keystore.jks split_config.en.apk        # sin tocar, pero hay que firmarlo igual

# 4) Desinstala la Quetta original primero (firma distinta) e instala el set completo
adb uninstall net.quetta.browser
adb install-multiple base-patched.apk split_chrome-patched.apk split_on_demand.apk split_config.en.apk
```

Antes de desinstalar la original: guarda marcadores y contraseñas
(ya lo tenías anotado en "Decisiones y suposiciones" de la lista),
porque se pierden los datos locales de la app actual y la versión
parcheada no se va a actualizar sola desde la Play Store.

## Patch Morphe para `gracie-patches` (listo para `Drop-Files/`)

`quetta-disable-default-tracking.zip` trae **un solo archivo**, ya en
su ruta real dentro de tu repo:

```
patches/src/main/kotlin/app/template/patches/quetta/DisableDefaultTrackingPatch.kt
```

(revisé tu `UnlockPremiumPatch.kt` de puzzleskids que ya está compilando
ahí, no la plantilla genérica de `examples/` — por eso el paquete es
`app.template.patches.quetta` y no `app.morphe.patches...`, y por eso
uso `Compatibility`/`AppTarget`/`ApkFileType.APKS_REQUIRED` como ya
haces para Puzzles Kids, en vez de un `compatibleWith("string")` suelto).

Como el ZIP ya trae la carpeta completa, **Sort Uploads la coloca sola**
al soltarlo en `Drop-Files/` — no hace falta tocar `ROUTES.txt`. La
carpeta `morphe-repo-files/` de esta entrega es la misma ruta sin
comprimir, por si prefieres copiarla a mano.

Hace exactamente el mismo cambio que el diff de smali de arriba (los
mismos dos literales), pero localizando cada instrucción por patrón
—busca la cadena de la clave y toma la instrucción siguiente, lee el
registro real en vez de asumir `v2`/`v1`— en vez de por número de línea
fijo, para que no se rompa si una build futura de Quetta reordena
código sin cambiar la lógica. `apkFileType = APKS_REQUIRED` porque los
dos métodos tocados viven en splits distintos (`ft` en `base`, `mdq`
en `split_chrome`): hace falta pasarle el conjunto completo de splits
al patcher, no solo `base.apk`.

No lo pude compilar aquí (no tengo el entorno Gradle del patcher
montado, ni el `.mpp` de `gracie-patches` para correrlo contra el APK
real). El diff de smali de la sección anterior es el que sé con
certeza que es correcto porque lo leí línea por línea del propio zip;
trata el `.kt` como el patch a soltar en `Drop-Files/` y deja que tu
pipeline de Release lo compile — si algo no calza (nombre de import,
versión del patcher), el log de `generatePatchesList`/Release te lo va
a señalar exactamente.

## Siguiente paso sugerido

Con esto puesto, el PCAPdroid de la Parte "Comprobar en el teléfono"
de la lista debería dejar de mostrar tráfico hacia `bcp.quetta.net` y
`yt-proxy.quetta.net` en una sesión normal (favicon seguirá llamando a
`f.quetta.net` hasta la siguiente entrega). Esa prueba de tráfico sigue
siendo la única forma de confirmarlo de verdad, como ya dice la lista.
