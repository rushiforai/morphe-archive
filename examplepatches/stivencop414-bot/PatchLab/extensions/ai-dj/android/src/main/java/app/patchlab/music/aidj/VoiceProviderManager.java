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
 * Resilient multi-tier voice provider manager supporting:
 * - Deepgram Aura-2 (first-class primary OR automatic backup with selectable ES/EN voices)
 * - Google Gemini TTS (expressive Style V4.1 primary OR automatic backup)
 * - OpenAI-compatible / Kokoro custom TTS endpoints
 * - Android on-device offline TTS fallback
 *
 * Guarantees that any non-cancelled failure (400/401/403/404/408/429/5xx/network/missing key)
 * seamlessly cascades to the next configured backup provider without ever interrupting music.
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

    public GeminiTtsClient.TtsResult synthesize(String spokenText, String language, BooleanSupplier isCancelled) {
        if (isCancelled != null && isCancelled.getAsBoolean()) {
            return GeminiTtsClient.TtsResult.fail(0, "Cancelado", 0);
        }
        DjSettings.VoiceProvider provider = DjSettings.getVoiceProvider();
        if (provider == DjSettings.VoiceProvider.ANDROID_LOCAL) {
            return androidClient.synthesize(appContext, spokenText, language, isCancelled);
        }

        if (provider == DjSettings.VoiceProvider.DEEPGRAM) {
            GeminiTtsClient.TtsResult primary = synthesizeDeepgram(spokenText, language, isCancelled);
            if (primary.ok || isCancelledNow(isCancelled)) return primary;

            if (DjSettings.isCloudVoiceFallbackEnabled() && DjSecurity.hasSecret(DjSecurity.SLOT_VOICE_KEY)) {
                GeminiTtsClient.TtsResult geminiBackup = geminiClient.synthesize(
                        DjSecurity.getApiKeyInternal(), spokenText, DjSettings.getStyleInstructionsV41(),
                        DjSettings.getGeminiVoiceName(), isCancelled);
                if (geminiBackup.ok) {
                    DjDiagnostics.logEvent("Deepgram falló (" + primary.errorMessage + ") · respaldo Gemini usado");
                    return geminiBackup.asFallback("Gemini");
                }
                primary = GeminiTtsClient.TtsResult.fail(
                        geminiBackup.httpCode != 0 ? geminiBackup.httpCode : primary.httpCode,
                        "Deepgram: " + primary.errorMessage + " · Gemini: " + geminiBackup.errorMessage,
                        primary.latencyMs + geminiBackup.latencyMs);
            }
            return tryLocalFallback(primary, spokenText, language, isCancelled);
        }

        if (provider == DjSettings.VoiceProvider.GOOGLE_GEMINI) {
            GeminiTtsClient.TtsResult primary = geminiClient.synthesize(
                    DjSecurity.getApiKeyInternal(), spokenText, DjSettings.getStyleInstructionsV41(),
                    DjSettings.getGeminiVoiceName(), isCancelled);
            if (primary.ok || isCancelledNow(isCancelled)) return primary;

            if (DjSettings.isCloudVoiceFallbackEnabled() && DjSecurity.hasSecret(DjSecurity.SLOT_DEEPGRAM_VOICE_KEY)) {
                GeminiTtsClient.TtsResult dgRes = withDeepgramFallback(primary,
                        () -> synthesizeDeepgram(spokenText, language, isCancelled), isCancelled);
                if (dgRes.ok) {
                    DjDiagnostics.logEvent("Gemini falló (" + primary.errorMessage + ") · respaldo Deepgram usado");
                    return dgRes;
                }
                primary = dgRes;
            }
            return tryLocalFallback(primary, spokenText, language, isCancelled);
        }

        // Custom OpenAI / Kokoro TTS endpoint
        GeminiTtsClient.TtsResult result = synthesizeOpenAiCompatible(
                DjSecurity.getSecretInternal(DjSecurity.SLOT_CUSTOM_VOICE_KEY),
                spokenText, DjSettings.getVoiceName(), isCancelled);
        if (result.ok || isCancelledNow(isCancelled)) return result;

        if (DjSettings.isCloudVoiceFallbackEnabled() && DjSecurity.hasSecret(DjSecurity.SLOT_DEEPGRAM_VOICE_KEY)) {
            GeminiTtsClient.TtsResult dgBackup = synthesizeDeepgram(spokenText, language, isCancelled);
            if (dgBackup.ok) {
                DjDiagnostics.logEvent("TTS personalizado falló · respaldo Deepgram usado");
                return dgBackup.asFallback("Deepgram");
            }
        }
        return tryLocalFallback(result, spokenText, language, isCancelled);
    }

    private GeminiTtsClient.TtsResult tryLocalFallback(
            GeminiTtsClient.TtsResult priorError, String spokenText, String language, BooleanSupplier isCancelled
    ) {
        if (isCancelledNow(isCancelled) || !DjSettings.isLocalVoiceFallbackEnabled() || appContext == null) {
            return priorError;
        }
        GeminiTtsClient.TtsResult local = androidClient.synthesize(appContext, spokenText, language, isCancelled);
        if (local.ok) {
            DjDiagnostics.logEvent("Voz de respaldo Android utilizada");
            return local.asFallback("Android");
        }
        return GeminiTtsClient.TtsResult.fail(
                priorError.httpCode,
                priorError.errorMessage + " · Android: " + local.errorMessage,
                priorError.latencyMs + local.latencyMs);
    }

    /**
     * Cascades to Deepgram on ANY non-cancelled Gemini failure (400/401/403/404/408/429/5xx/network/empty key).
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

    public GeminiTtsClient.TtsResult synthesizeDeepgram(String text, String language, BooleanSupplier cancelled) {
        String key = DjSecurity.getSecretInternal(DjSecurity.SLOT_DEEPGRAM_VOICE_KEY);
        if (key == null || key.trim().isEmpty()) {
            return GeminiTtsClient.TtsResult.fail(401, "Falta la clave API de Deepgram", 0);
        }
        String spoken = cleanTextForTts(text);
        if (spoken.isEmpty()) {
            return GeminiTtsClient.TtsResult.fail(0, "Guión vacío", 0);
        }
        try {
            JSONObject payload = new JSONObject().put("text", spoken);
            String url = deepgramUrl(language);
            GeminiTtsClient.TtsResult first = requestWav(url, "Token " + key.trim(), payload, "Deepgram", cancelled);
            if (first.ok || isCancelledNow(cancelled)) return first;

            // If user selected a voice model that returned 400/404, retry once with known-good default Aura-2 voice
            if (first.httpCode == 400 || first.httpCode == 404) {
                String fallbackUrl = deepgramUrlForModel(defaultDeepgramVoice(language));
                if (!fallbackUrl.equals(url)) {
                    GeminiTtsClient.TtsResult second = requestWav(
                            fallbackUrl, "Token " + key.trim(), payload, "Deepgram", cancelled);
                    if (second.ok) return second;
                }
            }
            // Retry once on transient 5xx / 408
            if (first.httpCode >= 500 || first.httpCode == 408) {
                try { Thread.sleep(450L); } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return GeminiTtsClient.TtsResult.fail(0, "Cancelado", first.latencyMs);
                }
                if (!isCancelledNow(cancelled)) {
                    return requestWav(url, "Token " + key.trim(), payload, "Deepgram", cancelled);
                }
            }
            return first;
        } catch (Exception e) {
            return GeminiTtsClient.TtsResult.fail(0, "No se pudo preparar la solicitud Deepgram", 0);
        }
    }

    static String cleanTextForTts(String text) {
        if (text == null) return "";
        return text
                .replaceAll("<[^>]{1,80}>", " ")
                .replaceAll("\\*+", "")
                .replaceAll("\\s+", " ")
                .trim();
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
            return geminiClient.validateApiKey(DjSecurity.getApiKeyInternal());
        }
        if (provider == DjSettings.VoiceProvider.DEEPGRAM) {
            GeminiTtsClient.TtsResult probe = synthesizeDeepgram("PatchLab DJ listo.", language, () -> false);
            return new GeminiTtsClient.ValidationResult(probe.ok, probe.httpCode, probe.latencyMs,
                    probe.ok ? "Deepgram OK (" + DjSettings.getDeepgramVoiceForLanguage(language)
                            + " · " + probe.latencyMs + " ms)" : probe.errorMessage);
        }
        GeminiTtsClient.TtsResult probe = provider == DjSettings.VoiceProvider.ANDROID_LOCAL
                ? androidClient.synthesize(appContext, "PatchLab DJ", language, () -> false)
                : synthesizeOpenAiCompatible(DjSecurity.getSecretInternal(DjSecurity.SLOT_CUSTOM_VOICE_KEY),
                        "PatchLab DJ", DjSettings.getVoiceName(), () -> false);
        return new GeminiTtsClient.ValidationResult(probe.ok, probe.httpCode, probe.latencyMs,
                probe.ok ? "Voz disponible (" + probe.latencyMs + " ms)" : probe.errorMessage);
    }

    private GeminiTtsClient.TtsResult synthesizeOpenAiCompatible(
            String apiKey,
            String spokenText,
            String voiceName,
            BooleanSupplier isCancelled
    ) {
        String endpoint = DjSettings.getVoiceEndpoint();
        String urlErr = DjSecurity.validateEndpointUrl(endpoint, DjSettings.isAllowLocalHttp());
        if (urlErr != null) {
            return GeminiTtsClient.TtsResult.fail(0, "Endpoint TTS bloqueado: " + urlErr, 0);
        }
        try {
            JSONObject payload = new JSONObject()
                    .put("model", DjSettings.getTtsModel())
                    .put("voice", voiceName)
                    .put("input", cleanTextForTts(spokenText))
                    .put("response_format", "wav");
            String auth = apiKey == null || apiKey.trim().isEmpty() ? "" : "Bearer " + apiKey.trim();
            return requestWav(endpoint, auth, payload, "TTS", isCancelled);
        } catch (Exception e) {
            return GeminiTtsClient.TtsResult.fail(0, "No se pudo preparar la solicitud de voz", 0);
        }
    }

    static GeminiTtsClient.TtsResult requestWav(String endpoint, String authorization, JSONObject payload,
                                                String provider, BooleanSupplier isCancelled) {
        long start = System.currentTimeMillis();
        HttpURLConnection conn = null;
        try {
            if (isCancelledNow(isCancelled)) {
                return GeminiTtsClient.TtsResult.fail(0, "Cancelado", 0);
            }
            conn = (HttpURLConnection) new URL(endpoint.trim()).openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            conn.setRequestProperty("Accept", "audio/wav, audio/l16, */*");
            if (!authorization.isEmpty()) conn.setRequestProperty("Authorization", authorization);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(payload.toString().getBytes(StandardCharsets.UTF_8));
            }
            if (isCancelledNow(isCancelled)) {
                return GeminiTtsClient.TtsResult.fail(0, "Cancelado", System.currentTimeMillis() - start);
            }
            int code = conn.getResponseCode();
            long elapsed = System.currentTimeMillis() - start;
            if (code >= 200 && code < 300) {
                byte[] audio = readBytes(conn.getInputStream(), 8 * 1024 * 1024);
                if (isCancelledNow(isCancelled)) {
                    return GeminiTtsClient.TtsResult.fail(0, "Cancelado", elapsed);
                }
                if (audio.length < 128) {
                    return GeminiTtsClient.TtsResult.fail(code, provider + " devolvió audio vacío", elapsed);
                }
                String contentType = conn.getContentType();
                if (DjAudioEngine.isWav(audio)) {
                    return GeminiTtsClient.TtsResult.success(audio, "audio/wav", elapsed);
                }
                if (contentType != null && contentType.toLowerCase(Locale.ROOT).contains("pcm")) {
                    return GeminiTtsClient.TtsResult.success(audio, "audio/l16;rate=24000", elapsed);
                }
                return GeminiTtsClient.TtsResult.fail(code, provider + " no devolvió audio WAV válido", elapsed);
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
        if (code == 401 || code == 403) return provider + ": clave API inválida o sin saldo (HTTP " + code + ")";
        if (code == 402) return provider + ": saldo agotado en la cuenta (HTTP 402)";
        if (code == 429) return provider + ": límite de solicitudes alcanzado (HTTP 429)";
        if (code >= 500) return provider + ": servicio temporalmente no disponible (HTTP " + code + ")";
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
                String msg = o.optString("err_msg", o.optString("message", o.optString("error", "")));
                if (!msg.isEmpty()) return msg.length() > 90 ? msg.substring(0, 90) : msg;
            }
            return body.length() > 90 ? body.substring(0, 90) : body;
        } catch (Throwable ignored) {
            return "";
        }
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
                if (total > maxBytes) throw new java.io.IOException("Audio excede el tamaño máximo");
                out.write(buf, 0, r);
            }
        }
        return out.toByteArray();
    }
}
