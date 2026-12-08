package app.patchlab.music.aidj;

import android.content.Context;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/** Selects the voice provider and keeps synthesis failures separate from music playback. */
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
        if (provider == DjSettings.VoiceProvider.GOOGLE_GEMINI) {
            GeminiTtsClient.TtsResult primary = geminiClient.synthesize(
                    DjSecurity.getApiKeyInternal(), spokenText, DjSettings.getStyleInstructionsV41(),
                    DjSettings.getGeminiVoiceName(), isCancelled);
            if (!DjSecurity.hasSecret(DjSecurity.SLOT_DEEPGRAM_VOICE_KEY)) return primary;
            GeminiTtsClient.TtsResult result = withDeepgramFallback(primary,
                    () -> synthesizeDeepgram(spokenText, language, isCancelled), isCancelled);
            if ("Deepgram".equals(result.fallbackProvider)) {
                DjDiagnostics.logEvent("Voz de respaldo Deepgram utilizada");
            }
            return result;
        }
        GeminiTtsClient.TtsResult result = synthesizeOpenAiCompatible(
                DjSecurity.getSecretInternal(DjSecurity.SLOT_CUSTOM_VOICE_KEY), spokenText, DjSettings.getVoiceName(), isCancelled);
        if (result.httpCode == 429 && DjSettings.isLocalVoiceFallbackEnabled()) {
            GeminiTtsClient.TtsResult local = androidClient.synthesize(appContext, spokenText, language, isCancelled);
            if (local.ok) {
                DjDiagnostics.logEvent("Cuota de voz agotada · voz de Android utilizada");
                return local.asFallback("Android");
            }
            return GeminiTtsClient.TtsResult.fail(429, "Cuota de voz agotada. " + local.errorMessage, result.latencyMs);
        }
        return result;
    }

    static GeminiTtsClient.TtsResult withDeepgramFallback(
            GeminiTtsClient.TtsResult gemini, Supplier<GeminiTtsClient.TtsResult> deepgram,
            BooleanSupplier cancelled
    ) {
        int code = gemini.httpCode;
        if (gemini.ok || (cancelled != null && cancelled.getAsBoolean())
                || (code != 0 && code != 408 && code != 429 && code < 500)) return gemini;
        GeminiTtsClient.TtsResult backup = deepgram.get();
        if (backup.ok) return backup.asFallback("Deepgram");
        return GeminiTtsClient.TtsResult.fail(backup.httpCode,
                "Gemini: " + gemini.errorMessage + " · " + backup.errorMessage, gemini.latencyMs + backup.latencyMs);
    }

    GeminiTtsClient.TtsResult synthesizeDeepgram(String text, String language, BooleanSupplier cancelled) {
        String key = DjSecurity.getSecretInternal(DjSecurity.SLOT_DEEPGRAM_VOICE_KEY);
        if (key == null || key.trim().isEmpty()) {
            return GeminiTtsClient.TtsResult.fail(0, "Falta la clave API de Deepgram", 0);
        }
        try {
            String spoken = text.replaceAll("<[^>]{1,80}>", " ").trim();
            JSONObject payload = new JSONObject().put("text", spoken);
            return requestWav(deepgramUrl(language), "Token " + key.trim(), payload, "Deepgram", cancelled);
        } catch (Exception e) {
            return GeminiTtsClient.TtsResult.fail(0, "No se pudo preparar la solicitud Deepgram", 0);
        }
    }

    static String deepgramUrl(String language) {
        boolean english = language != null && language.toLowerCase(java.util.Locale.ROOT).startsWith("en");
        String model = english ? "aura-2-thalia-en" : "aura-2-celeste-es";
        return "https://api.deepgram.com/v1/speak?model=" + model
                + "&encoding=linear16&container=wav&sample_rate=24000";
    }

    public GeminiTtsClient.ValidationResult validateVoiceProvider() {
        DjSettings.VoiceProvider provider = DjSettings.getVoiceProvider();
        if (provider == DjSettings.VoiceProvider.GOOGLE_GEMINI) {
            return geminiClient.validateApiKey(DjSecurity.getApiKeyInternal());
        }
        String language = DjSettings.getLanguage() == DjSettings.Language.EN ? "en" : "es";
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
                    .put("input", spokenText)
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
            if (isCancelled != null && isCancelled.getAsBoolean()) {
                return GeminiTtsClient.TtsResult.fail(0, "Cancelado", 0);
            }
            conn = (HttpURLConnection) new URL(endpoint.trim()).openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            if (!authorization.isEmpty()) conn.setRequestProperty("Authorization", authorization);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(payload.toString().getBytes(StandardCharsets.UTF_8));
            }
            if (isCancelled != null && isCancelled.getAsBoolean()) {
                return GeminiTtsClient.TtsResult.fail(0, "Cancelado", System.currentTimeMillis() - start);
            }
            int code = conn.getResponseCode();
            long elapsed = System.currentTimeMillis() - start;
            if (code >= 200 && code < 300) {
                byte[] audio = readBytes(conn.getInputStream(), 8 * 1024 * 1024);
                if (isCancelled != null && isCancelled.getAsBoolean()) {
                    return GeminiTtsClient.TtsResult.fail(0, "Cancelado", elapsed);
                }
                if (!DjAudioEngine.isWav(audio)) {
                    return GeminiTtsClient.TtsResult.fail(code, provider + " no devolvió audio WAV", elapsed);
                }
                return GeminiTtsClient.TtsResult.success(audio, "audio/wav", elapsed);
            }
            return GeminiTtsClient.TtsResult.fail(code, provider + " HTTP " + code, elapsed);
        } catch (Exception e) {
            return GeminiTtsClient.TtsResult.fail(0, "Error " + provider + ": " + e.getClass().getSimpleName(),
                    System.currentTimeMillis() - start);
        } finally {
            if (conn != null) conn.disconnect();
        }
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
