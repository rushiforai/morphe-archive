# PatchLab — AI DJ Intelligence 2.0 (Informe de Ingeniería y Verificación)

- **Rama:** `feature/ai-dj-intelligence-2` (desde `main` `9328bea` / `v0.22.0`)
- **Target verificado:** YouTube Music Android `9.47.53` (`versionCode=94753240`, `app.patchlab.android.apps.youtube.music`)
- **Módulo AI DJ:** `2.0.0` (`patchlab-aidj-ext.dex`, `236,216 bytes`, Java 11 / min-API 26)
- **GitHub Actions CI:** `Run 47939630538` → **SUCCESS** (`patches-c68d0539a3a9297c655e3b5cd0f15f0fb8aeba5e`)
- **Respaldo permanente en Google Drive:** `MUSIC PRO/AI_DJ/v2.0.0/` + `MUSIC PRO/PROJECT_STATE.json`

## 1. Arquitectura Dual-Engine Implementada (22 módulos Java activos)

### Motor A — AI DJ Brain (Multiproveedor + Fallback Automático)
- `LlmProviderConfig.java` + `LlmProviderManager.java`:
  - **5 protocolos soportados:** `GOOGLE_GEMINI`, `OPENAI_CHAT`, `OPENAI_RESPONSES`, `ANTHROPIC_MESSAGES`, `OPENAI_COMPATIBLE` (local/custom).
  - **13 presets editables:** Google Gemini (`gemini-2.5-flash`), OpenAI Chat (`gpt-4.1-mini`), OpenAI Responses, Anthropic Claude, DeepSeek, OpenRouter, Groq, Mistral, Together AI, Ollama local (sin API Key), LM Studio local, vLLM/llama.cpp local/LAN y Custom VPS/Colab.
  - **Diagnósticos reales:** `Listar modelos`, `Probar conexión`, `Probar razonamiento`, `Probar JSON estricto`.
  - **Fallback automático** al proveedor secundario ante errores HTTP `5xx`/`429`/timeout/red.
- `DjBrainContract.java`: System Prompt oficial 2.0, validación estricta JSON, reparación acotada (máx. 1 intento), bloqueo de más de 1 saludo por sesión y filtro estricto de `queue_candidate_ids` (rechaza cualquier ID alucinado).
- `DjOrchestrator.java`: Ciclo agéntico completo `OBSERVAR → ANALIZAR → PLANIFICAR → DECIDIR → VALIDAR → EJECUTAR → APRENDER` con cancelación cooperativa por token (`AtomicLong`) y **0 hilos en segundo plano cuando está desactivado**.
- `DjDecisionEngine.java`: Frecuencia predeterminada `SMART` (~3–6 canciones, **mínimo 12 minutos / 720 s**), 8 modos de frecuencia (`ON_DEMAND` hasta `SILENT`), backoff ante skips rápidos y control de presupuesto.
- `DjMemoryEngine.java` + `SemanticRepetitionDetector.java`: Memoria de sesión + largo plazo persistente (`patchlab_aidj_memory_v2.json`), detector local anti-repetición (normalización ASCII, clichés bloqueados, aperturas/cierres repetidos, Jaccard de bigramas ≥ 0.45, coseno TF-IDF ≥ 0.52; máx. 1 regeneración o silencio).
- `ResourceCostManager.java`: Control horario/diario de solicitudes, presupuesto diario de tokens y estimación de coste USD.

### Motor B — Voice Engine (Desacoplado)
- `VoiceProviderManager.java` + `GeminiTtsClient.java` + `DjPersonalityEngine.java`:
  - **Predeterminado validado:** Google Gemini **`gemini-3.8-flash-tts`**, voz **`Charon`** (Single Speaker), **`Style Instructions V4.1 Signature DJ`** precargadas verbatim en `annotations[type="speech_metadata"].style` (nunca en el texto hablado).
  - **Proveedor alternativo:** `OPENAI_COMPATIBLE_TTS` (`POST /v1/audio/speech`, `response_format: "wav"`).
- `DjAudioMixer.java` + `DjAudioEngine.java` + `DjCacheManager.java`: Mezcla en vivo con rampa coseno (`25%` ducking, `700 ms` fade-in, `900 ms` fade-out) sobre `AudioTrack` (streaming) y `MediaPlayer` (archivos locales).

### Inteligencia Musical, Seguridad y UI Centralizada
- `ListeningProfileEngine.java`: Decaimiento temporal (vida media 14 días), favoritos consolidados vs emergentes vs throwbacks, exclusiones explícitas, y tolerancia a un único skip temprano (no banea artistas por un solo skip).
- `MusicCandidateRetrieval.java` + `MusicRecommendationEngine.java`: Recuperación **100 % real** desde YouTube Music `WEB_REMIX` (`/youtubei/v1/search` y `/youtubei/v1/next` radio) con validación estricta de `videoId` de 11 caracteres, 8 modos musicales (`Smart Mix`, `Discovery`, `My Favorites`, `Throwback`, `Mood Session`, `Surprise Me`, `Flow Mix`, `Custom AI Session`) y fallback determinista local.
- `PlaybackQueueController.java` + `FeedbackLearningEngine.java`: Bloque curado verificado + lanzamiento autorizado mediante `Intent.ACTION_VIEW` interno + **13 acciones de feedback inmediato**.
- `DjSecurity.java`: Android Keystore AES-256-GCM independiente en 3 slots (`SLOT_VOICE_KEY`, `SLOT_BRAIN_PRIMARY_KEY`, `SLOT_BRAIN_FALLBACK_KEY`), HTTPS obligatorio en hosts remotos (HTTP solo localhost/LAN bajo opt-in explícito), redacción multiproveedor y sanitización contra prompt injection.
- `DjSettingsDialog.java` + `DjFeedbackDialog.java` + `DjUiController.java`: Menú centralizado PatchLab en tema oscuro con **7 secciones reales** (`General`, `AI DJ`, `AI Brain`, `Voice Engine`, `Music Intelligence`, `Memoria y Privacidad`, `Advanced`) + exportación/importación JSON **sin secretos**.

## 2. Evidencia Real de Verificación

### A. Suite Automatizada de Integración y Mock HTTP Server (`25/25 PASS`)
- **Multiproveedor (HTTP `127.0.0.1` real):** OpenAI Chat (`200`, `210/85 tok`), `listModels`, OpenAI Responses (`200`, `180/44 tok`), Anthropic Messages (`200`, header `anthropic-version: 2023-06-01`, `240/72 tok`), Google Gemini (`200`, `150/35 tok`), Ollama local sin API Key (`Authorization: NONE`), bloqueo de `http://` remoto, manejo HTTP `401/429/500` y **fallback automático Primary(`500`) → Secondary(Anthropic `200`)**.
- **Contrato JSON + Anti-alucinación:** JSON válido y Markdown-fenced parseados; `cand_HALLUCINATED_99` descartado; JSON malformado rechazado; segundo saludo en misma sesión bloqueado.
- **Benchmark Anti-Repetición (30 locuciones + 8 trampas):** `30/30` locuciones diversas aceptadas (`avgCos=0.045`, `maxCos=0.158`), **`8/8` clichés, duplicados exactos y casi-duplicados bloqueados**.
- **YouTube Music en vivo (`WEB_REMIX`):** `/youtubei/v1/search` retornó `6` pistas reales con `videoId` de 11 caracteres (`J7p4bzqLvCw · Blinding Lights - The Weeknd`); `/youtubei/v1/next` radio retornó `6` pistas verificadas.
- **Perfil, Voz V4.1 y Seguridad:** Single skip bajó afinidad `4.00 → 3.65` sin excluir artista; payload `gemini-3.8-flash-tts` + `Charon` + `V4.1` (`801` chars únicamente en `speech_metadata.style`); WAV `24 kHz` decodificado en `/v1/audio/speech`; redacción de llaves y exportación JSON (`2,471` chars) con **0 secretos**.

### B. Parcheo, Morphe SDK Verify y Exclusión Modular
- **APK generado:** `ytm_9.47.53_patchlab_aidj2.apk` (`69,183,819 bytes`, SHA-256 `ce0f67ed425c16eeb42b626a3d33924e692d6ca78f74dccf92a2a74b3381510b`).
- **Paquete `.mpp`:** `patches-aidj-2.0.0.mpp` (`1,718,557 bytes`, SHA-256 `5b1e9ab50cfeaa45f874ff23361ca64162ad360870fb2ca576b59ae7cd06b071`).
- **Morphe `--validate --verify-with-sdk`:** `PASS` (`Cross-DEX class hierarchy verification: OK`, `37,700` clases en `10` archivos DEX).
- **`apksigner verify`:** `PASS` (APK Signature Scheme v2).
- **Permisos:** `36` originales → `35` parcheados (**0 permisos nuevos** añadidos por AI DJ; solo renombrado estándar GmsCore).
- **Exclusión modular (`-d "AI DJ - Signature Experience"`):** `EXIT 0` (`PASS`).

### C. Verificación E2E en Vivo en Limrun Android 15 (`android_useb_01m99gk5dff7csd0sbxmzjhpj9`)
- `cmd package compile -m verify`: `0 Success`; arranque en frío `876 ms`.
- **0 hilos `PatchLabAIDJ-*`** activos mientras el módulo está desactivado.
- **7/7 secciones del hub verificadas en vivo** + **Panel Rápido de 13 controles y Sesión AI Personalizada** + diálogo **`Exportar JSON (sin secretos)`** (12 capturas en `MUSIC PRO/AI_DJ/v2.0.0/limrun_e2e_evidence/`).
- **Voice Engine V4.1 precargado:** `gemini-3.8-flash-tts`, `Charon` y `Style Instructions V4.1 Signature DJ` visibles verbatim.
- **Mezcla/Ducking en tiempo real sobre `Sunset Groove` activa (`MediaSession PLAYING` antes y después):**
  - `Starting live ducking mix test (linkedMusicTracks=1, duck=25%, fadeIn=700ms, fadeOut=900ms)`
  - `Mezcla OK (3311 ms) · Pistas enlazadas: 1 · Ducking: 25% → Restaurado: 100%`
- **Estabilidad y privacidad:** `0` crashes (`FATAL EXCEPTION`), `0` `VerifyError`, `0` ANR, `0` fugas de claves en logs `PatchLabAIDJ`.

## 3. Limitaciones Reales y Alcance No Probado en Hardware Físico

1. **Cola privada de YouTube Music (`WatchNext`):** Android `MediaSession` no expone API pública para mutar la cola ofuscada interna de YouTube Music. `PlaybackQueueController` mantiene un bloque curado verificado y realiza el cambio autorizado mediante `Intent.ACTION_VIEW` interno dirigido al propio paquete (`https://music.youtube.com/watch?v=<videoId>`) cuando el usuario habilita la automatización, preservando su cola manual cuando está desactivada.
2. **Pruebas pendientes en dispositivo físico con llaves reales de usuario:**
   - Llamadas de producción con API keys de pago reales de OpenAI, Anthropic, DeepSeek, OpenRouter o Gemini 3.8 Flash TTS (verificadas mediante mock HTTP server fiel a cada protocolo y pruebas de contrato).
   - Sesiones continuas de >2 horas, reconexión Bluetooth/Android Auto y pruebas con cuenta Google iniciada en teléfono físico real.
