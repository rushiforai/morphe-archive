# PatchLab YouTube Music — Informe de Entrega (`v0.21` Bloqueo Completo de Anuncios + Segundo Plano + Cambio Canción/Video)

- **Rama / Estado:** `feat/music-ads-audiovideo-v21` (`v0.21.0`) — **Verificada en vivo con cuenta autenticada vía MicroG-RE 7.5.0 en Limrun Android 15 (SDK 35)**
- **Nuevas capacidades y mejoras frente a `v0.20.0`:**
  1. **Bloqueo completo de anuncios de audio, video y promociones (10 capas en `Hide ads and promotional UI`):**
     - `MusicShowVideoAdsFingerprint` (`Laciq;->bw` → `Laclt;->d(Z)V` vía `PatchLabMusicPrefs.allowVideoAds(Z)Z`).
     - `MusicVideoAdTriggerFilterFingerprint` (`Lrmo;->q(Ljava/util/List;)V`, descarta triggers de anuncios in-stream).
     - `MusicAdBreakSlotLayoutBuildFingerprint` (`Lrpb;->a(Ljava/lang/Object;)V`, cancela la construcción de slots de pausa publicitaria).
     - `MusicAdSlotExtractorFingerprint` (`Lrui;->a(Lagri;Lsaz;)Lagri;`, fuerza recuento de slots publicitarios a `0`).
     - `MusicAdOverlayInflateFingerprint` (`Labiv;->c()V`, oculta overlays publicitarios en el reproductor).
     - `MusicInterstitialsContainerFingerprint` (`Lsrj;->d(Ljava/lang/Object;)V`) + `MusicFullscreenDialogFingerprint` (`Ladib;->d([BLmeu;)V`) + `MusicFloatingLayoutFingerprint` (`MusicActivity;->d()Landroid/view/View;`, bloquea upsells/intersticiales Premium).
     - `MusicLithoComponentCreateFingerprint` (`Lmjz;->a(...)Lfdc;` + `EmptyComponent` `Lfmt;->aE(Lfdh;)Lfms;`, filtra 28 patrones Litho de anuncios/promociones).
     - Hooks originales de vistas (`AdDisclosureBannerView`, `AdProgressTextView`, `AdCountdownTextView`, `MusicMealbar$MealbarLayout`).
  2. **Nuevo parche `Remove background playback restrictions`:**
     - `MusicBackgroundPlaybackDisableFingerprint` (`Laakx;->k(Lamda;)Z`) habilita reproducción con pantalla apagada o en segundo plano.
     - `MusicKidsBackgroundPlaybackPolicyControllerFingerprint` (`Ljlr;->c(ILhux;Z)V`) evita pausas por política de segundo plano.
  3. **Nuevo parche `Enable audio/video switch and exclusive audio` (`AudioVideoSwitchPatch` + `PatchLabMusicAvSwitchHelper`):**
     - `MusicAllowExclusiveAudioPlaybackFingerprint` (`Ljmm;->G()Z` → `true`) + `MusicExternalAudioRestrictionFingerprint` (`Lgao;->a(Ljava/lang/Object;)V`).
     - `MusicAudioVideoSwitchSetAvailableFingerprint` (`Lhvk;->j(Z)V`) + `MusicAudioVideoSwitchIconTintFingerprint` (`AudioVideoSwitcherToggleView;->k(Z)`) mantienen el selector Canción/Video siempre habilitado (`alpha = 1.0f`).
     - `MusicAudioVideoToggleFingerprint` (`Lhvf;->d()V`) + `MusicAudioVideoUnavailableFingerprint` (`Lhvf;->c()V`) delegan en `PatchLabMusicAvSwitch.handleSwitchTap(...)`, que resuelve el equivalente `MUSIC_VIDEO_TYPE_OMV` ↔ `MUSIC_VIDEO_TYPE_ATV` en cuentas gratuitas (con caché bidireccional) y cambia instantáneamente mediante `Intent.ACTION_VIEW` interno al propio paquete.
  4. **Menú `Ajustes → PatchLab Music` ampliado a 15 toggles en español** (añade `Bloquear anuncios de audio y video`, `Reproducción en segundo plano` y `Cambio Canción / Video y solo audio`, activos por defecto) y puente **AI DJ** verificado en tiempo real.

## Artefactos Verificados (`v0.21`) y Hashes SHA-256

| Artefacto | Ubicación en Google Drive (`MUSIC PRO`) | Tamaño | SHA-256 |
|---|---|---:|---|
| **APKM Original (intacto)** | `YT music 9.47.53.apkm` | `42,111,191 B` | `364a683bf2bb245be646df7794c9375aea0eba3dbaa84952deb378f655e3da6d` |
| **Bundle Morphe `.mpp` (`v0.21`)** | `07_Builds/patches-0.21.0-ytm.mpp` | `1,506,636 B` | `d9ab4680785ce5167cb20b56a6d8d6d38ec31043cacddc58ab2ec9dc663967bc` |
| **APK Parcheado con MicroG-RE (`v0.21`)** | `07_Builds/ytm_9.47.53_patchlab_v21.apk` | `69,052,630 B` | `c07acd388b2925a09061147f6d1b413362a03ea7f55eee775ffe3eea83288c6e` |

## Verificación Real en Vivo con Cuenta Autenticada (Limrun Android 15 + MicroG-RE 7.5.0)
- **Instancia:** `android_useb_01m98zzxjdek88hxj937xypt55` (eliminada al concluir; `0` activas).
- **Verificación de build (Colab):** `--validate --verify-with-sdk` OK (`37,499` clases en `8` DEX), `apksigner verify` VALID, `dexdump -c` 100% limpio.
- **Inicio de sesión real vía MicroG-RE 7.5.0:** Exitoso y autenticado (`MicroG-RE OK: el provider gservices responde`, arranque en frío `736 ms`, `PatchLab Music runtime initialized`).
- **Anuncios comprobados en reproducción:** **`0` anuncios** de audio/video y **`0` overlays publicitarios** tras 5+ cargas y cambios de pista.
- **Cambio Canción ↔ Video en vivo (cuenta gratuita):**
  - *Pista 1 (`Blinding Lights` — The Weeknd):* `Now playing songs` (`3:21`) → toque en **Video** (`Switching Song->Video: -> 4NRXx6U8ABQ`) → **`Now playing videos`** (`4:22`, pantalla completa `[0,157][720,765]`) → toque en **Song** (`Switching Video->Song: -> J7p4bzqLvCw`) → **`Now playing songs`** (`3:21`).
  - *Pista 2 (`Heat Waves` — Glass Animals):* `Now playing songs` (`3:58`) → toque en **Video** (`Switching Song->Video: -> mRD0-GxqHVo`) → **`Now playing videos`** (`3:55`, pantalla completa `[0,157][720,765]`).
- **Reproducción en segundo plano:** Tras `KEYCODE_HOME` + `6s`, `MediaSession active=true` y `AudioTrack state:started usage=USAGE_MEDIA content=CONTENT_TYPE_MUSIC sampleRate=48000`.
- **Menú `Ajustes → PatchLab Music` + Puente AI DJ en vivo:** Los 15 toggles en español visibles y operativos; activado `Puente AI DJ` y verificado en logcat (`Track metadata` + `Playback state=3`).
- **Estabilidad y memoria:** `0` `FATAL EXCEPTION`, `0` `VerifyError`, `0` `ANR`; `TOTAL PSS: 670,184 KB` con video activo + UI.
- **Evidencias en Google Drive:** `10_Limrun_Tests/v21_auth_avswitch_test/` (capturas `rc2_01_song.png`..`rc2_09_patchlab_dialog_bottom.png`, `rc2_full_logcat.txt`, `meminfo_v21.txt`).

## Requisitos para Instalar en Dispositivo Físico (Sin Root)
1. Instalar **MicroG-RE** (`https://github.com/MorpheApp/MicroG-RE/releases/latest`), añadir tu cuenta Google y desactivar la optimización de batería para MicroG-RE.
2. Parchear `YT music 9.47.53.apkm` en **Morphe Manager (`>= 2.6.0`)** usando el nuevo `.mpp` `v0.21.0` o instalar `07_Builds/ytm_9.47.53_patchlab_v21.apk`.
