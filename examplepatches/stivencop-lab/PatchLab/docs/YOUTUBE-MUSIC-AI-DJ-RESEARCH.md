# Investigación Preparatoria — Futura Integración de AI DJ Musical (Solo Documentación)

> **ESTADO:** `AI_DJ_DEVELOPMENT_ENABLED=false` — **NO SE HA IMPLEMENTADO** ninguna llamada a Gemini, generación de locuciones ni mezcla de audio en esta fase. Este documento registra exclusivamente los puntos técnicos confirmados en `YouTube Music 9.47.53` para la Etapa 2.

## 1. Puntos de Integración Confirmados en Bytecode (`YouTube Music 9.47.53`)

| Capacidad requerida | Clase / Método confirmado en `9.47.53` | Rol técnico |
|---|---|---|
| **Metadatos de pista actual** | `Ldefpackage/fg;->...` (`fbVar.a.setMetadata(MediaMetadata)` línea 190) y `MediaMetadataCompat` | Entrega título, artista, álbum, duración (`METADATA_KEY_DURATION`) y carátula en cada cambio de pista |
| **Estado de reproducción y posición** | `Ldefpackage/fg;->...` (`mediaSession.setPlaybackState(PlaybackState)` línea 233) | Entrega estado (`STATE_PLAYING`, `STATE_PAUSED`, `STATE_BUFFERING`), posición en ms y velocidad |
| **Cola de reproducción (Queue)** | `Ldefpackage/hdz;` (`MediaSessionCompat$QueueItem` línea 154) | Construye los ítems próximos de la cola (permite anticipar la siguiente canción para pre-generación de locución) |
| **Control de MediaController** | `MusicBrowserService` (`MediaSessionCompat$Token`) y `Ldefpackage/aiak;` (`setMediaController`) | Permite observar cambios y despachar controles autorizados de transporte |
| **AudioFocus y Ducking** | `Lbkt;.<init>` (Media3) y `Lbgy;.<init>` (AudioAttributesCompat) + `Lbks;` (`AudioManager.requestAudioFocus` / `abandonAudioFocusRequest`) | Punto exacto para ducking suave de la música durante una locución del AI DJ sin pausar la pista |
| **Volumen / AudioTrack / Mezcla** | `AudioManager` / `AudioTrack` (o `MediaPlayer` con `USAGE_ASSISTANT` / `AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK`) | Permite atenuar música suavemente (`ducking`) mientras se reproduce el flujo PCM/WAV de la voz del DJ |

## 2. Verificación de APIs y Modelo de Voz (Investigación Documental)
- **Modelo verificado:** `gemini-3.8-flash-tts` (y `gemini-3.8-flash-lite-tts`), disponible en Google AI / Gemini API (`v1beta`, `interactions` endpoint con `response_format: {"type": "audio"}` y `speech_config: [{"voice": "Charon"}]`).
- **Voz:** `Charon` (prebuilt voice oficial de Gemini Flash TTS, tono informativo y registro grave) con soporte para `speech_metadata` / style instructions y eventos vocales inline.
- **Seguridad BYOK (plan para Etapa 2):** Almacenar la API Key del usuario exclusivamente en **Android Keystore (`AES/GCM/NoPadding`)** (patrón ya validado en `PatchLab` Obsidian), nunca en texto plano ni en logs.
- **Compatibilidad Morphe:** Se implementará en Etapa 2 como un parche opcional separado (`PatchLab AI DJ`, `default = false`) dependiente de `PatchLab Music settings`, con hook ligero en `MediaSession.setMetadata` / `setPlaybackState` (patrón análogo a `MediaSessionHookPatch` de Morphe).
