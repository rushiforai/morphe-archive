package app.patchlab.music.aidj;

import android.content.Context;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/**
 * Resilient multi-tier voice provider manager supporting ALL studio voice engines:
 * - Google Gemini TTS (2.5 Flash/Pro & 3.1/3.8 Flash with dynamic mood-adaptive vocal direction)
 * - ElevenLabs (Flash v2.5 / Multilingual v2, raw PCM 24kHz, mood-adaptive voice_settings)
 * - Deepgram Aura-2 (ultra-low latency with ES/EN code-switching voices: Celeste, Aquila, Diana, Javier)
 * - OpenAI Audio Speech / Custom TTS (`gpt-4o-mini-tts` with dynamic `instructions` + native `speed`)
 * - Android Neural / Offline TTS (warm reusable instance, preferring Google Neural voices)
 *
 * Guarantees seamless multi-tier cloud & local fallback without ever interrupting music playback.
 */
public final class VoiceProviderManager {

    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 25_000;

    private final GeminiTtsClient geminiClient = new GeminiTtsClient();
    private final AndroidTtsClient androidClient = new AndroidTtsClient();
    private volatile Context appContext;

    void init(Context context) {
        appContext = context;
    }

    void shutdown() {
        androidClient.shutdown();
    }

    public GeminiTtsClient.TtsResult synthesize(String spokenText, String language, BooleanSupplier isCancelled) {
        return synthesize(
                spokenText,
                language,
                DjSettings.getSessionMood(),
                DjSettings.getEnergyLevel(),
                false,
                isCancelled
        );
    }

    public GeminiTtsClient.TtsResult synthesize(
            String spokenText,
            String language,
            DjSettings.Mood mood,
            int energyLevel,
            boolean isMidSong,
            BooleanSupplier isCancelled
    ) {
        if (isCancelledNow(isCancelled)) {
            return GeminiTtsClient.TtsResult.fail(0, DjI18n.t("Cancelado", "Cancelled"), 0);
        }
        String cleaned = cleanTextForTts(spokenText);
        if (cleaned.isEmpty()) {
            return GeminiTtsClient.TtsResult.fail(0, DjI18n.t("Guión vacío", "Empty script"), 0);
        }

        DjSettings.VoiceProvider primary = DjSettings.getVoiceProvider();
        if (primary == DjSettings.VoiceProvider.ANDROID_LOCAL) {
            return androidClient.synthesize(appContext, cleaned, language, isCancelled);
        }

        GeminiTtsClient.TtsResult first = synthesizeForProvider(primary, cleaned, language, mood, energyLevel, isMidSong, isCancelled);
        if (first.ok || isCancelledNow(isCancelled)) return first;

        // Multi-tier cloud fallback across any other configured provider with an API key
        if (DjSettings.isCloudVoiceFallbackEnabled()) {
            DjSettings.VoiceProvider[] backupOrder = new DjSettings.VoiceProvider[] {
                    DjSettings.VoiceProvider.ELEVENLABS,
                    DjSettings.VoiceProvider.GOOGLE_GEMINI,
                    DjSettings.VoiceProvider.DEEPGRAM,
                    DjSettings.VoiceProvider.OPENAI_COMPATIBLE_TTS
            };
            for (DjSettings.VoiceProvider backup : backupOrder) {
                if (backup == primary || isCancelledNow(isCancelled)) continue;
                if (!hasCredentialsFor(backup)) continue;
                GeminiTtsClient.TtsResult backupRes = synthesizeForProvider(
                        backup, cleaned, language, mood, energyLevel, isMidSong, isCancelled);
                if (backupRes.ok) {
                    String backupName = shortProviderName(backup);
                    DjDiagnostics.logEvent(shortProviderName(primary) + DjI18n.t(" falló (", " failed (") + first.errorMessage
                            + DjI18n.t(") · respaldo ", ") · fallback ") + backupName + DjI18n.t(" usado", " used"));
                    return backupRes.asFallback(backupName);
                }
                first = GeminiTtsClient.TtsResult.fail(
                        backupRes.httpCode != 0 ? backupRes.httpCode : first.httpCode,
                        shortProviderName(primary) + ": " + first.errorMessage
                                + " · " + shortProviderName(backup) + ": " + backupRes.errorMessage,
                        first.latencyMs + backupRes.latencyMs);
            }
        }
        return tryLocalFallback(first, cleaned, language, isCancelled);
    }

    private GeminiTtsClient.TtsResult synthesizeForProvider(
            DjSettings.VoiceProvider provider,
            String cleanedText,
            String language,
            DjSettings.Mood mood,
            int energyLevel,
            boolean isMidSong,
            BooleanSupplier isCancelled
    ) {
        switch (provider) {
            case ELEVENLABS:
                return synthesizeElevenLabs(cleanedText, mood, energyLevel, isCancelled);
            case DEEPGRAM:
                return synthesizeDeepgram(cleanedText, language, isCancelled);
            case GOOGLE_GEMINI: {
                String dynamicStyle = DjPersonalityEngine.resolveDynamicStyleInstructions(
                        mood, energyLevel, language, isMidSong);
                return geminiClient.synthesize(
                        DjSecurity.resolveVoiceApiKey(DjSettings.VoiceProvider.GOOGLE_GEMINI),
                        cleanedText,
                        dynamicStyle,
                        DjSettings.getGeminiVoiceName(),
                        isCancelled
                );
            }
            case OPENAI_COMPATIBLE_TTS:
                return synthesizeOpenAiCompatible(
                        DjSecurity.resolveVoiceApiKey(DjSettings.VoiceProvider.OPENAI_COMPATIBLE_TTS),
                        cleanedText,
                        DjSettings.getVoiceName(),
                        mood,
                        energyLevel,
                        language,
                        isMidSong,
                        isCancelled
                );
            case ANDROID_LOCAL:
            default:
                return androidClient.synthesize(appContext, cleanedText, language, isCancelled);
        }
    }

    private static boolean hasCredentialsFor(DjSettings.VoiceProvider provider) {
        switch (provider) {
            case ELEVENLABS:
            case GOOGLE_GEMINI:
            case DEEPGRAM:
                return DjSecurity.hasResolvedVoiceKey(provider);
            case OPENAI_COMPATIBLE_TTS:
                return DjSecurity.hasResolvedVoiceKey(provider)
                        || !DjSettings.getVoiceEndpoint().isEmpty();
            default:
                return false;
        }
    }

    private static String shortProviderName(DjSettings.VoiceProvider p) {
        switch (p) {
            case ELEVENLABS: return "ElevenLabs";
            case GOOGLE_GEMINI: return "Gemini";
            case DEEPGRAM: return "Deepgram";
            case OPENAI_COMPATIBLE_TTS: return "OpenAI TTS";
            case ANDROID_LOCAL: return "Android";
            default: return DjI18n.t("Voz", "Voice");
        }
    }

    private GeminiTtsClient.TtsResult tryLocalFallback(
            GeminiTtsClient.TtsResult priorError, String spokenText, String language, BooleanSupplier isCancelled
    ) {
        if (isCancelledNow(isCancelled) || !DjSettings.isLocalVoiceFallbackEnabled() || appContext == null) {
            return priorError;
        }
        GeminiTtsClient.TtsResult local = androidClient.synthesize(appContext, spokenText, language, isCancelled);
        if (local.ok) {
            DjDiagnostics.logEvent(DjI18n.t("Voz de respaldo Android utilizada", "Android fallback voice used"));
            return local.asFallback("Android");
        }
        return GeminiTtsClient.TtsResult.fail(
                priorError.httpCode,
                priorError.errorMessage + " · Android: " + local.errorMessage,
                priorError.latencyMs + local.latencyMs);
    }

    /**
     * Cascades to Deepgram on ANY non-cancelled Gemini failure (preserved for compatibility).
     */
    static GeminiTtsClient.TtsResult withDeepgramFallback(
            GeminiTtsClient.TtsResult gemini, Supplier<GeminiTtsClient.TtsResult> deepgram,
            BooleanSupplier cancelled
    ) {
        if (gemini.ok || isCancelledNow(cancelled)) return gemini;
        GeminiTtsClient.TtsResult backup = deepgram.get();
        if (backup.ok) return backup.asFallback("Deepgram");
        return GeminiTtsClient.TtsResult.fail(
                backup.httpCode != 0 ? backup.httpCode : gemini.httpCode,
                "Gemini: " + gemini.errorMessage + " · Deepgram: " + backup.errorMessage,
                gemini.latencyMs + backup.latencyMs);
    }

    /**
     * Synthesizes ultra-natural speech with ElevenLabs (`pcm_24000` raw S16LE 24kHz)
     * using mood-adaptive `voice_settings` and native `speed` control.
     */
    public GeminiTtsClient.TtsResult synthesizeElevenLabs(
            String text,
            DjSettings.Mood mood,
            int energyLevel,
            BooleanSupplier cancelled
    ) {
        String key = DjSecurity.getSecretInternal(DjSecurity.SLOT_ELEVENLABS_VOICE_KEY);
        if (key == null || key.trim().isEmpty()) {
            return GeminiTtsClient.TtsResult.fail(401, DjI18n.t("Falta la clave API de ElevenLabs", "Missing ElevenLabs API key"), 0);
        }
        String spoken = cleanTextForTts(text);
        if (spoken.isEmpty()) {
            return GeminiTtsClient.TtsResult.fail(0, DjI18n.t("Guión vacío", "Empty script"), 0);
        }
        try {
            String voiceId = sanitizeElevenLabsVoiceId(DjSettings.getElevenLabsVoiceId());
            String modelId = DjSettings.getElevenLabsModelId();
            JSONObject payload = buildElevenLabsPayload(spoken, modelId, mood, energyLevel, DjSettings.getVoiceSpeed());
            String url = elevenLabsUrl(voiceId);

            GeminiTtsClient.TtsResult first = requestAudio(
                    url, "xi-api-key", key.trim(), payload, "ElevenLabs",
                    "audio/l16;rate=24000", true, cancelled);
            if (first.ok || isCancelledNow(cancelled)) return first;

            // If user entered a custom voice/model that returned 400/404, retry with default Flash v2.5 + George
            if ((first.httpCode == 400 || first.httpCode == 404)
                    && (!DjSettings.DEFAULT_ELEVENLABS_VOICE.equals(voiceId)
                    || !DjSettings.DEFAULT_ELEVENLABS_MODEL.equals(modelId))) {
                JSONObject fallbackPayload = buildElevenLabsPayload(
                        spoken, DjSettings.DEFAULT_ELEVENLABS_MODEL, mood, energyLevel, DjSettings.getVoiceSpeed());
                GeminiTtsClient.TtsResult second = requestAudio(
                        elevenLabsUrl(DjSettings.DEFAULT_ELEVENLABS_VOICE),
                        "xi-api-key", key.trim(), fallbackPayload, "ElevenLabs",
                        "audio/l16;rate=24000", true, cancelled);
                if (second.ok) return second;
            }
            if (first.httpCode >= 500 || first.httpCode == 408) {
                try { Thread.sleep(450L); } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return GeminiTtsClient.TtsResult.fail(0, DjI18n.t("Cancelado", "Cancelled"), first.latencyMs);
                }
                if (!isCancelledNow(cancelled)) {
                    return requestAudio(url, "xi-api-key", key.trim(), payload, "ElevenLabs",
                            "audio/l16;rate=24000", true, cancelled);
                }
            }
            return first;
        } catch (Exception e) {
            return GeminiTtsClient.TtsResult.fail(0, DjI18n.t("No se pudo preparar solicitud ElevenLabs", "Could not build ElevenLabs request"), 0);
        }
    }

    static String sanitizeElevenLabsVoiceId(String raw) {
        if (raw != null && raw.trim().matches("[A-Za-z0-9_\\-]{8,48}")) {
            return raw.trim();
        }
        return DjSettings.DEFAULT_ELEVENLABS_VOICE;
    }

    static String elevenLabsUrl(String voiceId) {
        return "https://api.elevenlabs.io/v1/text-to-speech/" + sanitizeElevenLabsVoiceId(voiceId)
                + "?output_format=pcm_24000";
    }

    static JSONObject buildElevenLabsPayload(
            String spokenText,
            String modelId,
            DjSettings.Mood mood,
            int energyLevel,
            float requestedSpeed
    ) throws Exception {
        double stability = DjSettings.getElevenLabsStabilityPercent() / 100.0;
        double style = DjSettings.getElevenLabsStylePercent() / 100.0;
        DjSettings.Mood eff = mood != null ? mood : DjSettings.Mood.AUTO;
        if (eff == DjSettings.Mood.PARTY || eff == DjSettings.Mood.WORKOUT || energyLevel >= 80) {
            stability = Math.max(0.32, stability - 0.08);
            style = Math.min(0.65, style + 0.14);
        } else if (eff == DjSettings.Mood.RELAX || eff == DjSettings.Mood.NIGHT || eff == DjSettings.Mood.FOCUS) {
            stability = Math.min(0.75, stability + 0.14);
            style = Math.max(0.12, style - 0.14);
        }
        double clampedSpeed = Math.max(0.75, Math.min(1.20, requestedSpeed));

        JSONObject voiceSettings = new JSONObject()
                .put("stability", round2(stability))
                .put("similarity_boost", 0.78)
                .put("style", round2(style))
                .put("use_speaker_boost", true)
                .put("speed", round2(clampedSpeed));

        return new JSONObject()
                .put("text", spokenText)
                .put("model_id", (modelId == null || modelId.trim().isEmpty())
                        ? DjSettings.DEFAULT_ELEVENLABS_MODEL : modelId.trim())
                .put("voice_settings", voiceSettings);
    }

    public GeminiTtsClient.TtsResult synthesizeDeepgram(String text, String language, BooleanSupplier cancelled) {
        String key = DjSecurity.getSecretInternal(DjSecurity.SLOT_DEEPGRAM_VOICE_KEY);
        if (key == null || key.trim().isEmpty()) {
            return GeminiTtsClient.TtsResult.fail(401, DjI18n.t("Falta la clave API de Deepgram", "Missing Deepgram API key"), 0);
        }
        String spoken = cleanTextForTts(text);
        if (spoken.isEmpty()) {
            return GeminiTtsClient.TtsResult.fail(0, DjI18n.t("Guión vacío", "Empty script"), 0);
        }
        try {
            JSONObject payload = new JSONObject().put("text", spoken);
            String url = deepgramUrl(language);
            GeminiTtsClient.TtsResult first = requestWav(url, "Token " + key.trim(), payload, "Deepgram", cancelled);
            if (first.ok || isCancelledNow(cancelled)) return first;

            if (first.httpCode == 400 || first.httpCode == 404) {
                String fallbackUrl = deepgramUrlForModel(defaultDeepgramVoice(language));
                if (!fallbackUrl.equals(url)) {
                    GeminiTtsClient.TtsResult second = requestWav(
                            fallbackUrl, "Token " + key.trim(), payload, "Deepgram", cancelled);
                    if (second.ok) return second;
                }
            }
            if (first.httpCode >= 500 || first.httpCode == 408) {
                try { Thread.sleep(450L); } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return GeminiTtsClient.TtsResult.fail(0, DjI18n.t("Cancelado", "Cancelled"), first.latencyMs);
                }
                if (!isCancelledNow(cancelled)) {
                    return requestWav(url, "Token " + key.trim(), payload, "Deepgram", cancelled);
                }
            }
            return first;
        } catch (Exception e) {
            return GeminiTtsClient.TtsResult.fail(0, DjI18n.t("No se pudo preparar la solicitud Deepgram", "Could not prepare Deepgram request"), 0);
        }
    }

    /**
     * Cleans scripts for natural spoken TTS delivery:
     * removes inline tags, markdown, URLs, YouTube metadata junk like `(Official Audio)`,
     * and normalizes punctuation so every TTS engine breathes naturally.
     */
    static String cleanTextForTts(String text) {
        if (text == null) return "";
        String s = text
                .replaceAll("<[^>]{1,80}>", " ")
                .replaceAll("https?://\\S+", " ")
                .replaceAll("(?i)\\s*[(\\[](?:official\\s+(?:music\\s+)?(?:video|audio|visualizer|lyric\\s+video)|video\\s+oficial|audio\\s+oficial|lyric\\s+video|visualizer|remastered(?:\\s+\\d{4})?|hd|4k|explicit|clean\\s+version|album\\s+version)[)\\]]", "")
                .replaceAll("[*_#`~]+", "")
                .replace("...", ", ")
                .replace("…", ", ")
                .replaceAll("\\s+([,.;!?])", "$1")
                .replaceAll("\\s+", " ")
                .trim();
        return s;
    }

    static String defaultDeepgramVoice(String language) {
        boolean english = language != null && language.toLowerCase(Locale.ROOT).startsWith("en");
        return english ? DjSettings.DEFAULT_DEEPGRAM_VOICE_EN : DjSettings.DEFAULT_DEEPGRAM_VOICE_ES;
    }

    static String deepgramUrl(String language) {
        String selected = DjSettings.getDeepgramVoiceForLanguage(language);
        if (selected == null || !selected.matches("[a-zA-Z0-9_\\-]{4,48}")) {
            selected = defaultDeepgramVoice(language);
        }
        return deepgramUrlForModel(selected);
    }

    static String deepgramUrlForModel(String model) {
        return "https://api.deepgram.com/v1/speak?model=" + model
                + "&encoding=linear16&container=wav&sample_rate=24000";
    }

    public GeminiTtsClient.ValidationResult validateVoiceProvider() {
        DjSettings.VoiceProvider provider = DjSettings.getVoiceProvider();
        String language = DjSettings.getLanguage() == DjSettings.Language.EN ? "en" : "es";
        if (provider == DjSettings.VoiceProvider.GOOGLE_GEMINI) {
            return geminiClient.validateApiKey(DjSecurity.resolveVoiceApiKey(DjSettings.VoiceProvider.GOOGLE_GEMINI));
        }
        if (provider == DjSettings.VoiceProvider.ELEVENLABS) {
            GeminiTtsClient.TtsResult probe = synthesizeElevenLabs(
                    "PatchLab DJ listo en cabina.", DjSettings.getSessionMood(), DjSettings.getEnergyLevel(), () -> false);
            return new GeminiTtsClient.ValidationResult(probe.ok, probe.httpCode, probe.latencyMs,
                    probe.ok ? "ElevenLabs OK (" + DjSettings.getElevenLabsModelId()
                            + " · " + probe.latencyMs + " ms)" : probe.errorMessage);
        }
        if (provider == DjSettings.VoiceProvider.DEEPGRAM) {
            GeminiTtsClient.TtsResult probe = synthesizeDeepgram("PatchLab DJ listo.", language, () -> false);
            return new GeminiTtsClient.ValidationResult(probe.ok, probe.httpCode, probe.latencyMs,
                    probe.ok ? "Deepgram OK (" + DjSettings.getDeepgramVoiceForLanguage(language)
                            + " · " + probe.latencyMs + " ms)" : probe.errorMessage);
        }
        GeminiTtsClient.TtsResult probe = provider == DjSettings.VoiceProvider.ANDROID_LOCAL
                ? androidClient.synthesize(appContext, "PatchLab DJ", language, () -> false)
                : synthesizeOpenAiCompatible(
                        DjSecurity.resolveVoiceApiKey(DjSettings.VoiceProvider.OPENAI_COMPATIBLE_TTS),
                        "PatchLab DJ listo.",
                        DjSettings.getVoiceName(),
                        DjSettings.getSessionMood(),
                        DjSettings.getEnergyLevel(),
                        language,
                        false,
                        () -> false);
        return new GeminiTtsClient.ValidationResult(probe.ok, probe.httpCode, probe.latencyMs,
                probe.ok ? DjI18n.t("Voz disponible (", "Voice available (") + probe.latencyMs + " ms)" : probe.errorMessage);
    }

    static JSONObject buildOpenAiTtsPayload(
            String model,
            String voiceName,
            String spokenText,
            String instructions,
            float requestedSpeed
    ) throws Exception {
        String effModel = (model == null || model.trim().isEmpty()) ? DjSettings.DEFAULT_OPENAI_TTS_MODEL : model.trim();
        String effVoice = (voiceName == null || voiceName.trim().isEmpty()) ? DjSettings.DEFAULT_OPENAI_VOICE : voiceName.trim();
        double speed = Math.max(0.5, Math.min(2.0, requestedSpeed));

        JSONObject payload = new JSONObject()
                .put("model", effModel)
                .put("voice", effVoice)
                .put("input", cleanTextForTts(spokenText))
                .put("response_format", "wav")
                .put("speed", round2(speed));

        if (supportsOpenAiInstructions(effModel) && instructions != null && !instructions.trim().isEmpty()) {
            payload.put("instructions", instructions.trim());
        }
        return payload;
    }

    static boolean supportsOpenAiInstructions(String model) {
        if (model == null) return false;
        String lower = model.toLowerCase(Locale.ROOT);
        return lower.contains("gpt-4o-mini-tts") || lower.contains("4o-audio") || lower.contains("instruct");
    }

    private GeminiTtsClient.TtsResult synthesizeOpenAiCompatible(
            String apiKey,
            String spokenText,
            String voiceName,
            DjSettings.Mood mood,
            int energyLevel,
            String language,
            boolean isMidSong,
            BooleanSupplier isCancelled
    ) {
        String endpoint = DjSettings.getVoiceEndpoint();
        if (endpoint == null || endpoint.trim().isEmpty()) {
            endpoint = DjSettings.DEFAULT_OPENAI_TTS_ENDPOINT;
        }
        String urlErr = DjSecurity.validateEndpointUrl(endpoint, DjSettings.isAllowLocalHttp());
        if (urlErr != null) {
            return GeminiTtsClient.TtsResult.fail(0, DjI18n.t("Endpoint TTS bloqueado: ", "TTS endpoint blocked: ") + urlErr, 0);
        }
        try {
            String instructions = DjPersonalityEngine.resolveShortVoiceDirection(mood, energyLevel, language, isMidSong);
            JSONObject payload = buildOpenAiTtsPayload(
                    DjSettings.getTtsModel(),
                    voiceName,
                    spokenText,
                    instructions,
                    DjSettings.getVoiceSpeed()
            );
            String auth = (apiKey == null || apiKey.trim().isEmpty()) ? "" : "Bearer " + apiKey.trim();
            return requestAudio(endpoint, "Authorization", auth, payload, "OpenAI TTS",
                    "audio/wav", true, isCancelled);
        } catch (Exception e) {
            return GeminiTtsClient.TtsResult.fail(0, DjI18n.t("No se pudo preparar la solicitud de voz", "Could not prepare voice request"), 0);
        }
    }

    static GeminiTtsClient.TtsResult requestWav(String endpoint, String authorization, JSONObject payload,
                                                String provider, BooleanSupplier isCancelled) {
        return requestAudio(endpoint, "Authorization", authorization, payload, provider,
                "audio/wav", false, isCancelled);
    }

    static GeminiTtsClient.TtsResult requestAudio(
            String endpoint,
            String authHeaderName,
            String authHeaderValue,
            JSONObject payload,
            String provider,
            String defaultRawMime,
            boolean nativeSpeedApplied,
            BooleanSupplier isCancelled
    ) {
        long start = System.currentTimeMillis();
        HttpURLConnection conn = null;
        try {
            if (isCancelledNow(isCancelled)) {
                return GeminiTtsClient.TtsResult.fail(0, DjI18n.t("Cancelado", "Cancelled"), 0);
            }
            conn = (HttpURLConnection) new URL(endpoint.trim()).openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            conn.setRequestProperty("Accept", "audio/wav, audio/pcm, audio/l16, */*");
            if (authHeaderName != null && !authHeaderName.isEmpty()
                    && authHeaderValue != null && !authHeaderValue.isEmpty()) {
                conn.setRequestProperty(authHeaderName, authHeaderValue);
            }
            try (OutputStream os = conn.getOutputStream()) {
                os.write(payload.toString().getBytes(StandardCharsets.UTF_8));
            }
            if (isCancelledNow(isCancelled)) {
                return GeminiTtsClient.TtsResult.fail(0, DjI18n.t("Cancelado", "Cancelled"), System.currentTimeMillis() - start);
            }
            int code = conn.getResponseCode();
            long elapsed = System.currentTimeMillis() - start;
            if (code >= 200 && code < 300) {
                byte[] audio = readBytes(conn.getInputStream(), 8 * 1024 * 1024);
                if (isCancelledNow(isCancelled)) {
                    return GeminiTtsClient.TtsResult.fail(0, DjI18n.t("Cancelado", "Cancelled"), elapsed);
                }
                if (audio.length < 128) {
                    return GeminiTtsClient.TtsResult.fail(code, provider + DjI18n.t(" devolvió audio vacío", " returned empty audio"), elapsed);
                }
                String contentType = conn.getContentType();
                if (DjAudioEngine.isWav(audio)) {
                    return GeminiTtsClient.TtsResult.success(audio, "audio/wav", elapsed, nativeSpeedApplied);
                }
                boolean looksRawPcm = (defaultRawMime != null && defaultRawMime.toLowerCase(Locale.ROOT).contains("l16"))
                        || (contentType != null && (contentType.toLowerCase(Locale.ROOT).contains("pcm")
                        || contentType.toLowerCase(Locale.ROOT).contains("l16")
                        || contentType.toLowerCase(Locale.ROOT).contains("octet-stream")));
                if (looksRawPcm) {
                    String mime = (defaultRawMime != null && !defaultRawMime.isEmpty())
                            ? defaultRawMime : "audio/l16;rate=24000";
                    return GeminiTtsClient.TtsResult.success(audio, mime, elapsed, nativeSpeedApplied);
                }
                return GeminiTtsClient.TtsResult.fail(code, provider + DjI18n.t(" no devolvió audio WAV/PCM válido", " did not return valid WAV/PCM audio"), elapsed);
            }
            String errDetail = readErrorDetail(conn.getErrorStream());
            return GeminiTtsClient.TtsResult.fail(code, classifyHttpError(provider, code, errDetail), elapsed);
        } catch (Exception e) {
            return GeminiTtsClient.TtsResult.fail(0, "Error " + provider + ": " + e.getClass().getSimpleName(),
                    System.currentTimeMillis() - start);
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static String classifyHttpError(String provider, int code, String detail) {
        if (code == 401 || code == 403) return provider + DjI18n.t(": clave API inválida o sin saldo (HTTP ", ": invalid API key or insufficient credits (HTTP ") + code + ")";
        if (code == 402) return provider + DjI18n.t(": saldo agotado en la cuenta (HTTP 402)", ": account credits exhausted (HTTP 402)");
        if (code == 429) return provider + DjI18n.t(": límite de solicitudes alcanzado (HTTP 429)", ": rate limit reached (HTTP 429)");
        if (code >= 500) return provider + DjI18n.t(": servicio temporalmente no disponible (HTTP ", ": service temporarily unavailable (HTTP ") + code + ")";
        String suffix = (detail != null && !detail.isEmpty()) ? " · " + detail : "";
        return provider + " HTTP " + code + suffix;
    }

    private static String readErrorDetail(InputStream errStream) {
        if (errStream == null) return "";
        try {
            byte[] raw = readBytes(errStream, 4096);
            if (raw.length == 0) return "";
            String body = new String(raw, StandardCharsets.UTF_8).trim();
            if (body.startsWith("{")) {
                JSONObject o = new JSONObject(body);
                JSONObject detailObj = o.optJSONObject("detail");
                if (detailObj != null) {
                    String dm = detailObj.optString("message", "");
                    if (!dm.isEmpty()) return dm.length() > 90 ? dm.substring(0, 90) : dm;
                }
                String msg = o.optString("err_msg", o.optString("message", o.optString("error", "")));
                if (!msg.isEmpty()) return msg.length() > 90 ? msg.substring(0, 90) : msg;
            }
            return body.length() > 90 ? body.substring(0, 90) : body;
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    private static boolean isCancelledNow(BooleanSupplier isCancelled) {
        return isCancelled != null && isCancelled.getAsBoolean();
    }

    static byte[] readBytes(InputStream is, int maxBytes) throws Exception {
        if (is == null) return new byte[0];
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int total = 0, r;
        try (InputStream input = is) {
            while ((r = input.read(buf)) != -1) {
                total += r;
                if (total > maxBytes) throw new java.io.IOException(DjI18n.t("Audio excede el tamaño máximo", "Audio exceeds maximum size"));
                out.write(buf, 0, r);
            }
        }
        return out.toByteArray();
    }
}
