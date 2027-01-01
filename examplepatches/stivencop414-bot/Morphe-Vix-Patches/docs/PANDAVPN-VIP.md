# PandaVPN: parches VIP/Premium y guía para versiones futuras

> **Baseline documentada:** PandaVPN `10.3.1` (`versionCode 26122301`).
> **Alcance:** VIP/Premium por conexión con reward; no se demostró una autorización nativa de VIP+/Premium+.
> **Estado de la integración:** los cinco parches están integrados en `main` de PatchLab; este documento describe su baseline y el procedimiento para futuras versiones.

Este documento sirve como referencia técnica y como punto de partida para adaptar los parches a una versión nueva de PandaVPN. No debe leerse como una afirmación de que la cuenta tiene una suscripción VIP o Premium+ permanente.

**Convenciones:** *reward* es la recompensa de un anuncio, no un pago. *Nativo* significa que el backend devolvió una configuración para ese plan. *Fallback híbrido* significa que se reutilizó una respuesta VIP/FREE completa para atender un canal GAME/SVIP/IPLC.

---

## 1. Resumen ejecutivo

PatchLab incluye **cinco parches independientes**, todos activos por defecto y seleccionables por separado en Morphe:

1. VIP/Premium principal, con reward, reintento y fallback para canales Premium+.
2. Modo oscuro AMOLED.
3. Recursos AMOLED en negro puro.
4. Interfaz VIP sin promociones.
5. Layout VIP que oculta los elementos promocionales.

La distinción importante es:

- **VIP/Premium:** se validó una conexión VIP nativa obtenida con reward.
- **VIP+/Premium+:** no se demostró una autorización nativa de pago o de una suscripción permanente.
- **GAME/SVIP/IPLC:** el código usa un fallback con una configuración VIP/FREE completa; no debe presentarse como una respuesta nativa de esos planes.
- **FREE:** conserva la respuesta nativa y también fue probado.

No se realizó ningún pago ni cargo para demostrar Premium+.

---

## 2. Compatibilidad de la baseline

| Campo | Valor de la baseline |
|---|---|
| Paquete | `com.pandavpn.androidproxy` |
| Nombre visible | PandaVPN |
| Versión | `10.3.1` |
| `versionCode` | `26122301` |
| `minSdk` declarado en el parche | `32` |
| `targetSdk` observado en el APK de referencia | `36` |
| Formato declarado | XAPK |
| Firma SHA-256 del certificado original | `a0bf2f4af5094a9addea7489c37b2302cfbcac04ac9c887ee6d38ed3a509df8a` |

La compatibilidad está definida en:

```text
patches/src/main/kotlin/app/morphe/patches/pandavpn/Compatibility.kt
```

**Precauciones:**

- La firma indicada es la del APK original; al resignarlo cambia la firma del archivo resultante.
- La prueba de integración de PatchLab usó `PandaVPN-10.3.1-original-signed.apk`, una base re firmada con el certificado debug `f169fa12…`; no valida la firma original `a0bf2f4a…`.
- El XAPK original extraído en `original/` conserva `a0bf2f4a…` en la base y en los splits `arm64_v8a` y `xxhdpi` presentes en esa copia. La prueba independiente `final27` también instaló un XAPK con base, cuatro splits ABI y recursos `xxhdpi`.
- No reutilizar esta compatibilidad en otra versión sin comprobar paquete, `versionCode`, firma y estructura del APK/XAPK.

---

## 3. Inventario de los cinco parches

Todos los archivos están en:

```text
patches/src/main/kotlin/app/morphe/patches/pandavpn/
```

| Archivo | Nombre visible en Morphe | Tipo | Función |
|---|---|---|---|
| `PandaVpnPatch.kt` | `PandaVPN: VIP/Premium (no VIP+/Premium+ nativo)` | Bytecode | Reward, reintento, selección de canal, fallback VIP/FREE, heartbeat y diálogos. |
| `PandaVpnAmoledPatch.kt` | `PandaVPN: AMOLED dark mode` | Bytecode | Fuerza el tema oscuro existente del APK. |
| `PandaVpnAmoledResources.kt` | `PandaVPN: AMOLED black resources` | Recursos | Cambia fondos y superficies oscuras a negro puro. |
| `PandaVpnInterfacePatch.kt` | `PandaVPN: VIP interface without promotions` | Bytecode | Vacía banners, oculta el póster y limpia la cápsula de compra. |
| `PandaVpnInterfaceResources.kt` | `PandaVPN: VIP home layout` | Recursos XML | Oculta cápsula/corona y colapsa el banner promocional. |

`Compatibility.kt` no es un sexto parche: es la declaración compartida de compatibilidad usada por los cinco.

---

## 4. Alcance real de VIP, Premium y Premium+

| Canal o plan | Estado documentado | Qué significa |
|---|---|---|
| VIP/Premium con reward | **VIP nativo por conexión** | Se obtuvo una respuesta VIP y un túnel real; no implica cambio permanente de rol. |
| FREE | **Nativo en la evidencia API disponible** | La investigación SVIP documenta `/connect` FREE `200` con `data.meta` y configuración; la fila Gravelines de la matriz solo contiene evidencia de red. |
| VIP+/Premium+ | **Sin autorización nativa demostrada** | No hay prueba de una suscripción pagada o de un rol VIP+/Premium+ permanente. |
| GAME | **Fallback híbrido VIP/FREE** | Se solicita una configuración VIP/FREE completa; no es una respuesta GAME nativa. |
| SVIP | **Fallback híbrido VIP/FREE** | El backend directo con reward regular respondió `406/006`; no se demostró SVIP genuino. |
| IPLC | **Fallback previsto, sin prueba directa** | No aparece en el catálogo autorizado actual y no se afirma una conexión IPLC. |

### Regla para interpretar las pruebas

Una conexión no se considera nativa de un plan solo porque la UI muestre ese nombre. Para afirmarlo se necesita una respuesta `/connect` con `data.meta` y una configuración nativa del plan correspondiente, además del túnel y las sondas de red.

---

## 5. Cómo funciona el parche VIP principal

Archivo: `PandaVpnPatch.kt`.

### 5.1 Reward dinámico

El parche no fija un header de reward en el código:

- Guarda el header recibido en campos estáticos del interceptor.
- Persiste el valor en `SharedPreferences` con el archivo `panda_vip` y la clave `panda_reward_header` para que los procesos principal y `:proxy` compartan el valor más reciente.
- Usa el header HTTP `AD-CB-DE-FX-ID`.
- Si no hay un header no vacío, solicita uno nuevo al endpoint de reward del APK de referencia. El código reutiliza cualquier header no vacío; no comprueba su validez o expiración antes de reutilizarlo:

```text
https://d186yr8dwo64lx.cloudfront.net/api/advertisement/admob-reward-duration
```

- El reintento se activa cuando la respuesta tiene HTTP `400` y el cuerpo contiene literalmente `"code":"007"`; no comprueba explícitamente que la URL sea `/connect`. Si se cumplen esas condiciones, limpia el header guardado, solicita uno fresco y repite **una sola vez** la petición original.
- Si no corresponde ese caso, conserva la respuesta original.

El valor del header, los tokens y las credenciales no se incluyen en este documento.

### 5.2 Selección de canal y fallback Premium+

El fallback se antepone para canales `GAME`, `SVIP` y `IPLC`, y para grupos negativos distintos de `-10002`, `-10003`, `-10004` y `-10102`. Para esos casos solicita una configuración VIP/FREE completa en lugar de inventar una. Los demás canales conservan el flujo original de `ka0.a()`.

El mapa de referencia contiene estas correspondencias; deben revisarse en una versión nueva porque los IDs y gateways pueden rotar:

```text
directGateways:
  216.227.177.1    -> 2419
  67.159.52.1      -> 2082
  194.156.102.1    -> 1964
  93.152.207.1     -> 1966
  45.141.234.1     -> 1955
  89.185.82.1      -> 1954
  62.133.61.1      -> 1983
  64.233.174.229   -> 2263
  91.223.223.1     -> 2079
  66.163.114.1     -> 2193
  216.152.148.1    -> 2198
  216.152.155.1    -> 2199
  23.146.144.89    -> 2231
  192.178.109.239  -> 1101
  209.85.248.229   -> 1409

countryGroups:
  sg -> 84, fi -> 57, ie -> 47, mk -> 131, nl -> 58,
  pl -> 54, ch -> 70, ua -> 73, us -> 2

countryDirect:
  de -> 1101, gb -> 1409, it -> 1742
```

Si no hay una coincidencia específica, se usa la selección automática del backend con el grupo US `2` como respaldo de referencia.

El parche conserva los datos que el backend devuelve en `ChannelConfig`, incluidos `d`, `j`, puerto, contraseña y `channel_session_id`. No sobrescribe esos valores con una configuración ficticia.

### 5.3 Conexión, DNS, heartbeat y diálogos

El parche principal también:

- Admite localmente la selección del canal y evita que una actualización de `DataStore` de una cuenta expirada bloquee el flujo.
- Para los canales que no entran en el fallback, conserva el comportamiento original de `ka0.a()` y no fuerza todos los canales a FREE `1101`. El fallback antepone una selección VIP/FREE solo para `GAME`/`SVIP`/`IPLC` y los grupos negativos excepto `-10002`, `-10003`, `-10004` y `-10102`.
- Usa la lista DNS del backend `Lic3.e` en lugar de la lista vacía `Lic3.s`.
- Configura la política DNS como `dual` para combinar resolución directa y por túnel.
- Devuelve un heartbeat local válido para evitar que una cuenta expirada derribe el VPN; esto no demuestra una suscripción del backend.
- Oculta o cierra los diálogos de expiración, actualización y canal prohibido, incluidos los restaurados por `FragmentManager`.
- No afirma una configuración nativa ni una IP pública para GAME/IPLC cuando el backend todavía responde `006`.

---

## 6. AMOLED y ocultación de promociones

### 6.1 Modo oscuro AMOLED

`PandaVpnAmoledPatch.kt` usa el fingerprint de:

```text
Lzc2;.a(Landroid/content/Context;Lke;)V
```

Al inicio del método inserta:

```smali
sget-object p1, Lke;->t:Lke;
```

Así se selecciona el enum oscuro ya existente en el APK de referencia y se conserva el flujo normal de persistencia y configuración del tema.

### 6.2 Recursos AMOLED

`PandaVpnAmoledResources.kt` modifica:

- `res/values/colors.xml`:
  - `home_background_idle`
  - `mode_navigation_bar`
  - `home_connected_gradient_bottom`
  - `home_connected_gradient_top`
- `res/values-night/colors.xml`:
  - `cardBackground`
  - `contentBackground`
  - `dialogBackground`
  - `channel_row_even`
  - `channel_row_leaf`
  - `channel_row_odd`
  - `chat_received_surface`
  - `mode_action_bar_surface`
  - `mode_card`
  - `mode_surface`
  - `mode_toolbar_scrolled_surface`
  - `orderBackGroundNormal`
  - `toolbarSurface`

Esos colores se cambian a `#ff000000`. Para conservar jerarquía visual, `inputSurface` y `orderBackGroundDark` usan `#ff111111`.

Si no existe exactamente un color con el nombre esperado, el parche lanza `PatchException`; no debe silenciarse un recurso ausente en una versión nueva.

### 6.3 Promociones en bytecode

`PandaVpnInterfacePatch.kt`:

- Devuelve una lista vacía desde `vm.c()` para eliminar los banners promocionales sin eliminar el elemento de tráfico.
- Fuerza `GONE` al póster `ivDefaultPoster` antes de su actualización de visibilidad y también durante `onMeasure`.
- Pasa `null` al estilo de `HomePurchaseCapsuleView.setCapsuleStyle` para que el setter original limpie el estado.

Colapsar `bannerFragment` o `bannerContainer` con `GONE` provocó un ANR en una prueba anterior; por eso se usa `invisible` con altura `0dp` para el primero y se conserva el contenedor.

### 6.4 Promociones en layouts

`PandaVpnInterfaceResources.kt` modifica:

- `res/layout/layout_main.xml`:
  - `purchaseTipsCapsule`: `android:visibility="gone"`.
  - `vipButton`: `android:visibility="gone"`.
  - `bannerFragment`: `android:visibility="invisible"` y `android:layout_height="0dp"`.
- `res/layout/fragment_banner.xml`:
  - `ivDefaultPoster`: `android:visibility="gone"`.

Se conservan los IDs y clases originales para no romper view binding ni los controles de conexión.

---

## 7. Evidencia de validación

### 7.1 Prueba integrada en PatchLab

Prueba realizada el **2027-01-01 UTC** sobre la base PatchLab `v0.42.1`. Se compiló y empaquetó el bundle `patches-0.42.1.mpp` y se aplicó sobre una base PandaVPN `10.3.1` re firmada con certificado debug, usando Morphe Desktop y `--validate`.

Resultado completo del JSON generado:

```json
{
  "success": true,
  "outputPath": "/tmp/opencode/PandaVPN-patchlab-current-unsigned.apk",
  "packageName": "com.pandavpn.androidproxy",
  "packageVersion": "10.3.1",
  "isMount": false,
  "appliedPatches": [
    "PandaVPN: AMOLED black resources",
    "PandaVPN: AMOLED dark mode",
    "PandaVPN: VIP home layout",
    "PandaVPN: VIP interface without promotions",
    "PandaVPN: VIP/Premium (no VIP+/Premium+ nativo)"
  ],
  "failedPatches": [],
  "stepResults": [
    { "step": "PATCHING", "success": true },
    { "step": "REBUILDING", "success": true }
  ]
}
```

También se verificó `zipalign` sobre el APK resultante. Esta prueba demuestra que el bundle integrado aplica y reconstruye correctamente; no sustituye las pruebas de red y UI en dispositivo.

Comando usado en este entorno:

```bash
java -jar /root/vps-toolchain/morphe-desktop.jar patch \
  -p /root/work/patchlab-pandavpn/patches/build/libs/patches-0.42.1.mpp \
  --unsigned --validate \
  -o /tmp/opencode/PandaVPN-patchlab-current-unsigned.apk \
  -r /tmp/opencode/PandaVPN-patchlab-current-result.json \
  /root/work/vip/PandaVPN_10.3.1/output/PandaVPN-10.3.1-original-signed.apk
```

**Firma de la entrada:** `PandaVPN-10.3.1-original-signed.apk` está firmada con el certificado debug `f169fa12c75a96335b8c18436bdd65469992b188afd80237d351716ba7f31bb5`, no con el original `a0bf2f4af5094a9addea7489c37b2302cfbcac04ac9c887ee6d38ed3a509df8a`. Por tanto, esta prueba valida la aplicación y reconstrucción sobre una base re firmada, no la compatibilidad de la firma original. Para validarla hay que usar el APK/XAPK original y comprobar su certificado con `apksigner`.

### 7.2 Referencia independiente `final27`

Pruebas de referencia realizadas el **2026-12-31 UTC**. La variante independiente `final27` fue compilada, firmada y verificada previamente con:

- 5 parches aplicados y 0 fallidos.
- 23 clases mutables.
- 28 bibliotecas nativas, 7 por ABI.
- APK canónico SHA-256:
  `f7140d6d398944af769beb20fc49b2bb86352e5c5ead5f4de6ad5a608de5f47c`.
- `zipalign` y `apksigner verify` correctos en los artefactos firmados; esos artefactos usan el certificado debug `f169fa12…`, por lo que no demuestran por sí solos la firma original `a0bf2f4a…`.

Esta referencia es anterior a la integración en PatchLab; no debe confundirse con el commit actual del repositorio.

### 7.3 Matriz de conexiones

**Alcance de la evidencia:** los archivos `final27-*-network.json` de Ashburn, FREE, Singapur, Cairo y GAME Ashburn contienen UI, túnel y sondas HTTP/HTTPS, pero no incluyen `/connect`, `data.meta` ni la configuración descifrada. Las frases «respuesta VIP/FREE completa» de la matriz independiente son clasificación del informe, no evidencia API contenida en esos archivos. Chicago sí tiene evidencia API en `final27-vip-chicago-api.json` y `final27-vip-chicago-native.json`.

| Prueba | Resultado observado | Alcance de la evidencia |
|---|---|---|
| Chicago `2199` | `/api/v4/channels/2199/connect` con reward fresco devolvió `200`; `data.meta` y configuración descifradas; gateway `216.152.155.1`, servidor `216.152.155.207`; HTTP/HTTPS coincidentes. | VIP nativo por reward; evidencia API y de red. |
| Ashburn `2419` | Túnel y HTTP/HTTPS con `216.227.177.6`; el JSON citado no incluye `/connect`, `data.meta` ni configuración. | VIP según la matriz independiente; no hay prueba API en ese JSON. |
| FREE Gravelines | Túnel, endpoint `137.74.118.130:4433` y sondas; el JSON citado no incluye `/connect`, `data.meta` ni configuración. | FREE según la matriz; la investigación SVIP sí documenta otra respuesta FREE nativa con API. |
| GAME Ashburn `2416` | Túnel y endpoint `216.227.177.6:2165`; la matriz dice respuesta VIP `2419` completa, pero el JSON citado no incluye API ni configuración. | Fallback híbrido; no respuesta GAME nativa ni prueba API en ese JSON. |
| GAME Singapur `2102` | Túnel y endpoint `67.159.52.230:2666`; la matriz dice respuesta VIP `2082` completa, pero el JSON citado no incluye API ni configuración. | Fallback híbrido con coincidencia de gateway; no respuesta GAME/SVIP nativa ni prueba API en ese JSON. |
| GAME Cairo `2246` | La UI conservó Cairo y el endpoint fue `216.227.177.6:4102` con selección VIP US. | Fallback híbrido; no es una respuesta GAME/SVIP nativa. |
| Reward vencido | Primera respuesta `400/007`, reward `200` y reintento con éxito de red. | Recuperación de reward; la captura no contiene configuración nativa (`config_seen=false`). |

Los puertos, `sessionId`, headers y algunos IDs de canal rotan. Los valores anteriores son evidencia de una ejecución, no constantes que deban fijarse en una versión futura.

La cuenta posterior a Chicago siguió con `role=TRIER` y `expireRemindType=EXPIRED`. Por eso se documenta **VIP por conexión**, no una suscripción VIP permanente.

### 7.4 DNS y criterios de red

- La consulta UDP real se hizo al resolvedor `198.19.0.2:53` y tuvo ruta por `tun0`.
- La matriz general documenta esa validación independiente en FREE Gravelines; no se repitió para cada canal.
- El informe de Chicago también registra una consulta UDP en el túnel VIP; para futuras versiones conviene repetirla por canal.
- `dns_http` es una petición HTTP al hostname, no una respuesta DNS.
- `dns_ping` usa el resolvedor local de Android y no demuestra DNS remoto del túnel.
- `tun0` por sí solo no basta: se requiere túnel/VPN y sondas HTTP/HTTPS con IP pública coincidente.

### 7.5 SVIP y Premium+ sin pago

La investigación independiente no demostró SVIP nativo:

- El token web modificado con `role=SVIP` y la misma firma fue rechazado con `403/005`.
- Las cuentas trial probadas siguieron `TRIER`.
- GAME con reward fresco después de una conexión siguió devolviendo `406/006` en los casos documentados.
- `PandaVPN30M` siguió con `400/019` al canjear con los parámetros correctos.
- No se encontró una ruta o UI actual de Daily Check-In en las fuentes descompiladas; los GET de check-in devolvieron `404`. El endpoint `GET /api/redemption-codes/redeem` devolvió `405` con `Allow: POST`, por lo que el canje Premium es una ruta distinta.
- No se envió un POST de check-in ni se usó un código Premium real.
- En el dispositivo de prueba no había cuenta de Google ni servicio de facturación de Play para validar una suscripción anual.

### 7.6 Limitaciones que deben conservar estas pruebas

- No se documentó una prueba completa de arranque en frío y persistencia después del build.
- En algunas capturas la UI quedó desactualizada con `Swipe up to connect` aunque el túnel y las sondas estaban activos.
- En la captura del reward vencido, `config_seen=false`; no se afirma que esa captura mostrara la configuración nativa.
- `groupId=36&type=1` sí fue sondeado en `premiumplus-matrix.json` y devolvió `429/004` (rate limiting, resultado inconcluso); también hay filas para `type=2` y `type=3` con el mismo resultado. `groupId=114&type=1` no aparece en esa matriz, por lo que no se documenta una prueba directa de ese caso.
- IPLC no aparece en el catálogo autorizado actual.
- No se realizó un pago para demostrar Premium+.

---

## 8. Cómo comenzar con una versión futura de PandaVPN

### Paso 1: fijar una baseline nueva

1. Descargar el XAPK/APK original y registrar paquete, versión, `versionCode`, `minSdk`, `targetSdk` y firma SHA-256.
2. Comprobar si el archivo es XAPK, APK universal o una base con splits.
3. No cambiar `Compatibility.kt` hasta verificar esos datos.
4. Si se quiere conservar compatibilidad con `10.3.1`, agregar un `AppTarget` nuevo en lugar de borrar el anterior.

### Paso 2: comparar el APK nuevo con la baseline

- Descompilar con jadx/apktool y comparar smali, DEX y recursos.
- Revisar especialmente las clases y métodos usados por los fingerprints de `PandaVpnPatch.kt`, `PandaVpnAmoledPatch.kt` y `PandaVpnInterfacePatch.kt`.
- Confirmar que los nombres ofuscados y las firmas de métodos no cambiaron.
- Confirmar que existen los colores y los IDs de `layout_main.xml` y `fragment_banner.xml`.

### Paso 3: actualizar compatibilidad y fingerprints

- Actualizar `AppTarget(version, versionCode, minSdk)` y la firma original.
- Revisar cada fingerprint con `--validate`; no asumir que un nombre ofuscado es estable.
- Si cambia una clase o un método, actualizar el fingerprint y el smali insertado, no solo la versión.
- Si cambia un recurso, actualizar el parche de recursos correspondiente.

### Paso 4: revisar el contrato del backend

- Capturar `/connect`, el endpoint de reward y las respuestas `400/007`, `406/006`, `403/005` y `429/004` cuando correspondan.
- Comprobar `data.meta` y la configuración descifrada antes de clasificar un canal.
- Revisar los mapas `directGateways`, `countryGroups` y `countryDirect`.
- No fijar puertos, `sessionId`, headers ni tokens como constantes.
- Distinguir siempre respuesta nativa VIP/FREE de fallback híbrido GAME/SVIP/IPLC.

### Paso 5: compilar y generar el catálogo

En PatchLab:

```bash
./gradlew :patches:compileKotlin \
  :patches:buildAndroid \
  :patches:generatePatchesList \
  --no-daemon
```

El bundle se genera en `patches/build/libs/` y `patches-list.json` se regenera desde ese bundle.

**Nota de dependencias:** PatchLab usa `app.morphe:morphe-patcher:2.4.0`; la referencia independiente `final27` usó `io.github.morpheapp:morphe-patcher:2.9.2`. Los parches de recursos usan APIs deprecadas en la versión actual de PatchLab, pero compilan. Antes de migrar a una versión nueva de Morphe, hay que recompilar y repetir todas las pruebas; no cambiar la dependencia de forma aislada.

Si GitHub Packages no está autenticado, el plugin `app.morphe.patches:2.1.1` y `morphe-patcher:2.4.0` pueden requerir credenciales o builds locales. No dejar rutas locales absolutas en `settings.gradle.kts` como cambio permanente.

### Paso 6: aplicar el bundle y revisar el resultado

Comando genérico:

```bash
morphe-desktop patch \
  -p patches/build/libs/patches-<version>.mpp \
  --unsigned --validate \
  -o /tmp/opencode/PandaVPN-new-unsigned.apk \
  -r /tmp/opencode/PandaVPN-new-result.json \
  /ruta/al/APK-original.apk

zipalign -c -p 4 /tmp/opencode/PandaVPN-new-unsigned.apk
```

En este VPS el ejecutable se invocó como:

```bash
java -jar /root/vps-toolchain/morphe-desktop.jar patch ...
```

Aceptar la prueba solo si:

- `success=true`.
- Los cinco parches aparecen en `appliedPatches`.
- `failedPatches=[]`.
- `PATCHING` y `REBUILDING` terminan correctamente.
- El APK resultante pasa `zipalign`.
- Al firmarlo, `apksigner verify` también pasa y se comprueba el certificado esperado; si se usa una base re firmada, se documenta que la prueba no valida la firma original.

### Paso 7: probar en dispositivo

Usar una matriz mínima:

| Prueba | Criterio de aceptación |
|---|---|
| Compatibilidad | Morphe reconoce paquete, versión y firma; no usa `--force` para ocultar una incompatibilidad. |
| VIP | `/connect` nativo, `data.meta`, túnel y HTTP/HTTPS con la misma IP pública. |
| FREE | Configuración FREE nativa y conexión real. |
| GAME/SVIP/IPLC | Clasificar por separado como nativo o fallback; no aceptar solo el nombre en la UI. |
| Reward vencido | `400/007` → reward fresco → un reintento; registrar si la captura conserva la respuesta `200`. |
| DNS | Consulta UDP real por `tun0`; no usar `dns_ping` como sustituto. |
| AMOLED | Tema oscuro forzado, fondos negros y contraste legible. |
| Promociones | Cápsula, corona y banners ocultos; sin ANR ni controles de conexión rotos. |
| Reinicio | Arranque en frío y persistencia del tema, reward y conexión. |
| XAPK | Instalar base y splits con `adb install-multiple -r`; no validar solo el APK base. |

### Paso 8: documentar y publicar

- Actualizar esta guía con la nueva baseline y la matriz de resultados.
- No editar a mano las secciones generadas de `patches-list.json`, `PATCHES.md`, `README.md`, `CHANGELOG.md` o `patches-bundle.json`; el proceso de publicación las regenera.
- Incluir evidencia de build, resultado de Morphe, red, DNS, UI y limitaciones.
- No incluir tokens, headers de reward, contraseñas ni credenciales en el repositorio.

---

## 9. Checklist rápido para una versión nueva

- [ ] Paquete, versión, `versionCode`, firma y formato verificados.
- [ ] `Compatibility.kt` actualizado sin perder la baseline anterior si se desea.
- [ ] Fingerprints y smali revisados contra el APK nuevo.
- [ ] Colores, layouts e IDs de vistas verificados.
- [ ] Mapas de gateways/canales revisados.
- [ ] Build y generación del catálogo correctos.
- [ ] Morphe con `--validate`: 5 aplicados, 0 fallidos.
- [ ] `zipalign` y firma verificados.
- [ ] VIP, FREE y Premium+ probados por separado.
- [ ] DNS UDP, reward vencido, AMOLED, promociones y reinicio probados.
- [ ] Limitaciones y evidencia actualizadas en este documento.

---

## 10. Archivos y evidencia de referencia

### Código fuente en PatchLab

```text
patches/src/main/kotlin/app/morphe/patches/pandavpn/Compatibility.kt
patches/src/main/kotlin/app/morphe/patches/pandavpn/PandaVpnPatch.kt
patches/src/main/kotlin/app/morphe/patches/pandavpn/PandaVpnAmoledPatch.kt
patches/src/main/kotlin/app/morphe/patches/pandavpn/PandaVpnAmoledResources.kt
patches/src/main/kotlin/app/morphe/patches/pandavpn/PandaVpnInterfacePatch.kt
patches/src/main/kotlin/app/morphe/patches/pandavpn/PandaVpnInterfaceResources.kt
```

### Evidencia independiente `final27`

Los archivos de trabajo están en `/root/work/vip/PandaVPN_10.3.1/` y no forman parte del repositorio:

- `reports/final27-validation-matrix.json`
- `reports/final27-build-verification.json`
- `reports/native-vip-chicago-validation.md`
- `reports/premiumplus-matrix.json`
- `reports/svip-investigation-final27.md`
- `output/PandaVPN-final27-report.md`

Informe VIP Chicago publicado:

<https://hermes.ticnofifys.shop/appcloner/native-vip-chicago-validation.md>

---

## 11. Reglas para no sobredimensionar los resultados

- No afirmar «todos los servidores son Premium+».
- No afirmar que VIP+/Premium+ tiene autorización nativa sin una respuesta del backend que lo demuestre.
- No confundir un fallback VIP/FREE con una configuración GAME/SVIP/IPLC nativa.
- No usar `config_seen=true` como prueba suficiente de SVIP.
- No usar `tun0`, `dns_http` o `dns_ping` como prueba única de conexión o DNS.
- No tratar puertos, session IDs, headers o IDs de canal como valores permanentes.
- No dar por probada la persistencia después de reiniciar si no se hizo esa prueba.
