package app.patchlab.music.aidj;

import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;

/**
 * Dual-protocol HTTPS client for Google Gemini TTS:
 * 1) Standard official `POST /v1beta/models/{model}:generateContent` with `responseModalities: ["AUDIO"]`
 *    and `speechConfig.voiceConfig.prebuiltVoiceConfig` (works on ALL standard Google AI Studio keys
 *    with `gemini-2.5-flash-preview-tts`, `gemini-2.5-pro-preview-tts`, `gemini-3.1-flash-tts`).
 * 2) Preview `POST /v1beta/interactions` with `speech_metadata.style` annotations (`gemini-3.8-flash-tts`).
 *
 * Automatically cascades protocol/model on HTTP 400/404 so users never hit dead endpoints!
 */
public final class GeminiTtsClient {

    public static final String INTERACTIONS_URL = "https://generativelanguage.googleapis.com/v1beta/interactions";
    private static final String MODELS_BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/";
    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 25_000;
    private static final int MAX_RESPONSE_BYTES = 12 * 1024 * 1024;
    private static final int MIN_AUDIO_BYTES = 1024;

    public static final class TtsResult {
        public final boolean ok;
        public final byte[] audioBytes;
        public final String mimeType;
        public final long latencyMs;
        public final int httpCode;
        public final String errorMessage;
        public final String fallbackProvider;
        public final boolean nativeSpeedApplied;

        private TtsResult(boolean ok, byte[] audioBytes, String mimeType, long latencyMs, int httpCode,
                          String errorMessage, String fallbackProvider, boolean nativeSpeedApplied) {
            this.ok = ok;
            this.audioBytes = audioBytes;
            this.mimeType = mimeType;
            this.latencyMs = latencyMs;
            this.httpCode = httpCode;
            this.errorMessage = errorMessage;
            this.fallbackProvider = fallbackProvider;
            this.nativeSpeedApplied = nativeSpeedApplied;
        }

        public static TtsResult success(byte[] bytes, String mimeType, long latencyMs) {
            return new TtsResult(true, bytes, mimeType, latencyMs, 200, "", "", false);
        }

        public static TtsResult success(byte[] bytes, String mimeType, long latencyMs, boolean nativeSpeedApplied) {
            return new TtsResult(true, bytes, mimeType, latencyMs, 200, "", "", nativeSpeedApplied);
        }

        TtsResult asFallback(String provider) {
            return new TtsResult(ok, audioBytes, mimeType, latencyMs, httpCode, errorMessage, provider, nativeSpeedApplied);
        }

        public static TtsResult fail(int httpCode, String msg, long latencyMs) {
            return new TtsResult(false, null, "", latencyMs, httpCode, DjSecurity.redactText(msg), "", false);
        }
    }

    public static final class ValidationResult {
        public final boolean valid;
        public final int httpCode;
        public final long latencyMs;
        public final String message;

        public ValidationResult(boolean valid, int httpCode, long latencyMs, String message) {
            this.valid = valid;
            this.httpCode = httpCode;
            this.latencyMs = latencyMs;
            this.message = DjSecurity.redactText(message);
        }
    }

    /**
     * Validates the user's BYOK API key against the configured Gemini TTS model,
     * falling back to `gemini-2.5-flash-preview-tts` if an experimental model returns 404.
     */
    public ValidationResult validateApiKey(String apiKey) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            return new ValidationResult(false, 0, 0, DjI18n.t("API Key vacía", "Empty API key"));
        }
        String primaryModel = DjSettings.getGeminiTtsModel();
        ValidationResult first = probeModelMetadata(apiKey.trim(), primaryModel);
        if (first.valid || first.httpCode != 404) {
            return first;
        }
        // Selected experimental model not available on this key -> probe standard Gemini 2.5 Flash TTS
        String fallbackModel = DjSettings.DEFAULT_TTS_MODEL;
        if (!fallbackModel.equalsIgnoreCase(primaryModel)) {
            ValidationResult second = probeModelMetadata(apiKey.trim(), fallbackModel);
            if (second.valid) {
                return new ValidationResult(true, 200, second.latencyMs,
                        DjI18n.t("Clave OK · usando ", "Key OK · using ") + fallbackModel
                                + DjI18n.t(" (respaldo automático de ", " (auto-fallback from ") + primaryModel + ")");
            }
        }
        return first;
    }

    private ValidationResult probeModelMetadata(String apiKey, String model) {
        long start = System.currentTimeMillis();
        HttpURLConnection conn = null;
        try {
            URL url = new URL(MODELS_BASE_URL + model);
            conn = (HttpURLConnection) url.openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(10_000);
            conn.setRequestProperty("x-goog-api-key", apiKey);
            int code = conn.getResponseCode();
            long elapsed = System.currentTimeMillis() - start;
            if (code == 200) {
                return new ValidationResult(true, code, elapsed, DjI18n.t("Conectado a ", "Connected to ") + model + " (" + elapsed + " ms)");
            }
            if (code == 400 || code == 401 || code == 403) {
                return new ValidationResult(false, code, elapsed, DjI18n.t("API Key inválida o sin permisos (HTTP ", "Invalid API key or no permissions (HTTP ") + code + ")");
            }
            if (code == 404) {
                return new ValidationResult(false, code, elapsed, DjI18n.t("Modelo ", "Model ") + model + DjI18n.t(" no disponible (HTTP 404)", " not available (HTTP 404)"));
            }
            if (code == 429) {
                return new ValidationResult(false, code, elapsed, DjI18n.t("Cuota agotada o límite de frecuencia (HTTP 429)", "Quota exhausted or rate limit (HTTP 429)"));
            }
            return new ValidationResult(false, code, elapsed, "HTTP " + code);
        } catch (Throwable t) {
            return new ValidationResult(false, 0, System.currentTimeMillis() - start,
                    DjI18n.t("Sin conexión: ", "Offline: ") + t.getClass().getSimpleName());
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    /**
     * Synthesizes spoken text using the selected Gemini TTS model with smart dual-protocol
     * routing (`generateContent` <-> `interactions`), automatic model fallback on 400/404,
     * and bounded retry on transient 5xx/408 errors.
     */
    public TtsResult synthesize(
            String apiKey,
            String spokenText,
            String styleInstructions,
            String voiceName,
            BooleanSupplier isCancelled
    ) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            return TtsResult.fail(0, DjI18n.t("Falta API Key de Gemini", "Missing Gemini API key"), 0);
        }
        if (spokenText == null || spokenText.trim().isEmpty()) {
            return TtsResult.fail(0, DjI18n.t("Guión vacío", "Empty script"), 0);
        }
        String key = apiKey.trim();
        String text = spokenText.trim();
        String selectedModel = DjSettings.getGeminiTtsModel();
        String voice = (voiceName == null || voiceName.trim().isEmpty()) ? DjSettings.DEFAULT_VOICE : voiceName.trim();

        boolean preferInteractions = shouldPreferInteractions(selectedModel);
        List<String> modelChain = buildModelFallbackChain(selectedModel);

        TtsResult lastErr = null;
        if (preferInteractions) {
            TtsResult interRes = synthesizeWithRetry(
                    () -> synthesizeOnceInteractions(key, selectedModel, text, styleInstructions, voice, isCancelled),
                    isCancelled);
            if (interRes.ok || isCancelledNow(isCancelled)) return interRes;
            lastErr = interRes;
            // On auth/quota errors, do not spam other models
            if (interRes.httpCode == 401 || interRes.httpCode == 403 || interRes.httpCode == 429) {
                return interRes;
            }
        }

        for (String model : modelChain) {
            if (isCancelledNow(isCancelled)) {
                return TtsResult.fail(0, DjI18n.t("Cancelado", "Cancelled"), lastErr != null ? lastErr.latencyMs : 0);
            }
            // Skip calling generateContent on gemini-3.8-flash-tts if interactions already failed on it
            if (preferInteractions && model.equalsIgnoreCase(selectedModel)) {
                continue;
            }
            TtsResult res = synthesizeWithRetry(
                    () -> synthesizeOnceGenerateContent(key, model, text, styleInstructions, voice, isCancelled),
                    isCancelled);
            if (res.ok || isCancelledNow(isCancelled)) return res;
            lastErr = res;
            // Stop cascading on auth/quota failures
            if (res.httpCode == 401 || res.httpCode == 403 || res.httpCode == 429) {
                return res;
            }
        }
        return lastErr != null ? lastErr : TtsResult.fail(0, DjI18n.t("No se pudo sintetizar con Gemini TTS", "Could not synthesize with Gemini TTS"), 0);
    }

    static boolean shouldPreferInteractions(String model) {
        if (model == null) return false;
        String lower = model.toLowerCase(Locale.ROOT);
        return lower.contains("3.8") || lower.contains("interactions");
    }

    static List<String> buildModelFallbackChain(String selectedModel) {
        List<String> chain = new ArrayList<>();
        if (selectedModel != null && !selectedModel.trim().isEmpty()) {
            chain.add(selectedModel.trim());
        }
        addIfMissing(chain, "gemini-2.5-flash-preview-tts");
        addIfMissing(chain, "gemini-2.5-flash-tts");
        return chain;
    }

    private static void addIfMissing(List<String> list, String value) {
        for (String existing : list) {
            if (existing.equalsIgnoreCase(value)) return;
        }
        list.add(value);
    }

    private interface Attempt {
        TtsResult run();
    }

    private TtsResult synthesizeWithRetry(Attempt attempt, BooleanSupplier isCancelled) {
        TtsResult first = attempt.run();
        if (first.ok || isCancelledNow(isCancelled)) return first;
        if (first.httpCode >= 500 || first.httpCode == 408) {
            try {
                Thread.sleep(500L);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
                return TtsResult.fail(0, DjI18n.t("Interrumpido", "Interrupted"), first.latencyMs);
            }
            if (isCancelledNow(isCancelled)) {
                return TtsResult.fail(0, DjI18n.t("Cancelado", "Cancelled"), first.latencyMs);
            }
            return attempt.run();
        }
        return first;
    }

    /**
     * Builds the official Gemini `generateContent` Audio TTS payload (`responseModalities: ["AUDIO"]`
     * + `speechConfig.voiceConfig.prebuiltVoiceConfig.voiceName`).
     */
    public static JSONObject buildGenerateContentPayload(
            String spokenText,
            String styleInstructions,
            String voiceName
    ) throws Exception {
        String voice = (voiceName == null || voiceName.trim().isEmpty()) ? DjSettings.DEFAULT_VOICE : voiceName.trim();
        String promptText = formatGenerateContentPrompt(spokenText, styleInstructions);

        JSONObject part = new JSONObject().put("text", promptText);
        JSONObject content = new JSONObject()
                .put("role", "user")
                .put("parts", new JSONArray().put(part));

        JSONObject prebuilt = new JSONObject().put("voiceName", voice);
        JSONObject voiceConfig = new JSONObject().put("prebuiltVoiceConfig", prebuilt);
        JSONObject speechConfig = new JSONObject().put("voiceConfig", voiceConfig);

        JSONObject genConfig = new JSONObject()
                .put("responseModalities", new JSONArray().put("AUDIO"))
                .put("speechConfig", speechConfig);

        return new JSONObject()
                .put("contents", new JSONArray().put(content))
                .put("generationConfig", genConfig);
    }

    /**
     * Formats acting style direction cleanly for Gemini 2.5/3.1 TTS using the official
     * `Say <style>:\n\n<transcript>` convention so the model applies vocal expression
     * without reading the instructions aloud.
     */
    static String formatGenerateContentPrompt(String spokenText, String styleInstructions) {
        String cleanSpoken = spokenText == null ? "" : spokenText.trim();
        if (styleInstructions == null || styleInstructions.trim().isEmpty()) {
            return cleanSpoken;
        }
        String compactStyle = styleInstructions
                .replace('\n', ' ')
                .replace('\r', ' ')
                .replaceAll("\\s+", " ")
                .trim();
        if (compactStyle.length() > 320) {
            int cut = compactStyle.lastIndexOf('.', 310);
            compactStyle = cut > 120 ? compactStyle.substring(0, cut + 1) : compactStyle.substring(0, 310);
        }
        return "Read aloud following this vocal direction (" + compactStyle + "):\n\n" + cleanSpoken;
    }

    public static JSONObject buildInteractionsPayload(String model, String spokenText, String styleInstructions, String voiceName) throws Exception {
        JSONObject textBlock = new JSONObject();
        textBlock.put("type", "text");
        textBlock.put("text", spokenText);
        if (styleInstructions != null && !styleInstructions.trim().isEmpty()) {
            JSONArray annotations = new JSONArray();
            annotations.put(new JSONObject()
                    .put("type", "speech_metadata")
                    .put("style", styleInstructions.trim()));
            textBlock.put("annotations", annotations);
        }

        JSONObject userInput = new JSONObject();
        userInput.put("type", "user_input");
        userInput.put("content", new JSONArray().put(textBlock));

        JSONObject speechEntry = new JSONObject();
        speechEntry.put("voice", (voiceName == null || voiceName.isEmpty()) ? DjSettings.DEFAULT_VOICE : voiceName);

        JSONObject root = new JSONObject();
        root.put("model", (model == null || model.isEmpty()) ? DjSettings.DEFAULT_TTS_MODEL : model);
        root.put("input", new JSONArray().put(userInput));
        root.put("response_format", new JSONObject().put("type", "audio"));
        root.put("generation_config", new JSONObject()
                .put("speech_config", new JSONArray().put(speechEntry)));
        return root;
    }

    private TtsResult synthesizeOnceGenerateContent(
            String apiKey,
            String model,
            String spokenText,
            String styleInstructions,
            String voiceName,
            BooleanSupplier isCancelled
    ) {
        long start = System.currentTimeMillis();
        HttpURLConnection conn = null;
        try {
            if (isCancelledNow(isCancelled)) {
                return TtsResult.fail(0, DjI18n.t("Cancelado", "Cancelled"), 0);
            }
            JSONObject payload = buildGenerateContentPayload(spokenText, styleInstructions, voiceName);
            URL url = new URL(MODELS_BASE_URL + model + ":generateContent");
            conn = openJsonPost(url, apiKey);
            writeUtf8(conn, payload.toString());

            if (isCancelledNow(isCancelled)) {
                return TtsResult.fail(0, DjI18n.t("Cancelado", "Cancelled"), System.currentTimeMillis() - start);
            }
            int code = conn.getResponseCode();
            long elapsed = System.currentTimeMillis() - start;
            if (code != 200) {
                String errBody = readLimited(conn.getErrorStream(), 8192);
                return TtsResult.fail(code, classifyHttpError(code, errBody), elapsed);
            }
            String resp = readLimited(conn.getInputStream(), MAX_RESPONSE_BYTES);
            if (isCancelledNow(isCancelled)) {
                return TtsResult.fail(0, DjI18n.t("Cancelado", "Cancelled"), System.currentTimeMillis() - start);
            }
            return parseAudioResponse(resp, System.currentTimeMillis() - start);
        } catch (Throwable t) {
            return TtsResult.fail(0, DjI18n.t("Error de red Gemini TTS: ", "Gemini TTS network error: ") + t.getClass().getSimpleName(),
                    System.currentTimeMillis() - start);
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private TtsResult synthesizeOnceInteractions(
            String apiKey,
            String model,
            String spokenText,
            String styleInstructions,
            String voiceName,
            BooleanSupplier isCancelled
    ) {
        long start = System.currentTimeMillis();
        HttpURLConnection conn = null;
        try {
            if (isCancelledNow(isCancelled)) {
                return TtsResult.fail(0, DjI18n.t("Cancelado", "Cancelled"), 0);
            }
            JSONObject payload = buildInteractionsPayload(model, spokenText, styleInstructions, voiceName);
            URL url = new URL(INTERACTIONS_URL);
            conn = openJsonPost(url, apiKey);
            writeUtf8(conn, payload.toString());

            if (isCancelledNow(isCancelled)) {
                return TtsResult.fail(0, DjI18n.t("Cancelado", "Cancelled"), System.currentTimeMillis() - start);
            }

            int code = conn.getResponseCode();
            long elapsed = System.currentTimeMillis() - start;
            if (code != 200) {
                String errBody = readLimited(conn.getErrorStream(), 8192);
                return TtsResult.fail(code, classifyHttpError(code, errBody), elapsed);
            }

            String resp = readLimited(conn.getInputStream(), MAX_RESPONSE_BYTES);
            if (isCancelledNow(isCancelled)) {
                return TtsResult.fail(0, DjI18n.t("Cancelado", "Cancelled"), System.currentTimeMillis() - start);
            }
            return parseAudioResponse(resp, System.currentTimeMillis() - start);
        } catch (Throwable t) {
            return TtsResult.fail(0, DjI18n.t("Error de red TTS: ", "TTS network error: ") + t.getClass().getSimpleName(), System.currentTimeMillis() - start);
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static HttpURLConnection openJsonPost(URL url, String apiKey) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setInstanceFollowRedirects(false);
        conn.setRequestMethod("POST");
        conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
        conn.setReadTimeout(READ_TIMEOUT_MS);
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        conn.setRequestProperty("x-goog-api-key", apiKey);
        return conn;
    }

    private static void writeUtf8(HttpURLConnection conn, String body) throws Exception {
        byte[] outBytes = body.getBytes(StandardCharsets.UTF_8);
        try (OutputStream os = conn.getOutputStream()) {
            os.write(outBytes);
        }
    }

    /**
     * Parses audio payload from GenerateContent (`candidates[].content.parts[].inlineData`)
     * OR Interactions API (`steps[].content[]`, `output_audio`, `outputs[]`).
     * Automatically detects WAV vs raw PCM16 24kHz.
     */
    public static TtsResult parseAudioResponse(String jsonBody, long latencyMs) {
        try {
            JSONObject root = new JSONObject(jsonBody);
            String b64 = null;
            String mime = "audio/L16;rate=24000";

            // 1) Official generateContent format (most common)
            JSONArray cands = root.optJSONArray("candidates");
            if (cands != null && cands.length() > 0) {
                JSONObject content = cands.getJSONObject(0).optJSONObject("content");
                if (content != null) {
                    JSONArray parts = content.optJSONArray("parts");
                    if (parts != null) {
                        for (int i = 0; i < parts.length(); i++) {
                            JSONObject p = parts.optJSONObject(i);
                            if (p == null) continue;
                            JSONObject inline = p.optJSONObject("inlineData");
                            if (inline == null) inline = p.optJSONObject("inline_data");
                            if (inline != null && !inline.optString("data", "").isEmpty()) {
                                b64 = inline.optString("data");
                                mime = inline.optString("mimeType", inline.optString("mime_type", "audio/L16;rate=24000"));
                                break;
                            }
                        }
                    }
                }
            }

            // 2) Interactions API formats
            if (b64 == null) {
                JSONArray steps = root.optJSONArray("steps");
                if (steps != null) {
                    for (int i = 0; i < steps.length() && b64 == null; i++) {
                        JSONObject step = steps.optJSONObject(i);
                        if (step == null) continue;
                        JSONArray content = step.optJSONArray("content");
                        if (content == null) continue;
                        for (int j = 0; j < content.length(); j++) {
                            JSONObject item = content.optJSONObject(j);
                            if (item == null) continue;
                            String data = item.optString("data", "");
                            if (!data.isEmpty() && ("audio".equalsIgnoreCase(item.optString("type"))
                                    || item.optString("mime_type").startsWith("audio/"))) {
                                b64 = data;
                                mime = item.optString("mime_type", item.optString("mimeType", "audio/wav"));
                                break;
                            }
                        }
                    }
                }
            }

            if (b64 == null) {
                JSONObject outAudio = root.optJSONObject("output_audio");
                if (outAudio != null) {
                    String data = outAudio.optString("data", "");
                    if (!data.isEmpty()) {
                        b64 = data;
                        mime = outAudio.optString("mime_type", outAudio.optString("mimeType", "audio/wav"));
                    }
                }
            }

            if (b64 == null) {
                JSONArray outputs = root.optJSONArray("outputs");
                if (outputs != null) {
                    for (int i = 0; i < outputs.length(); i++) {
                        JSONObject o = outputs.optJSONObject(i);
                        if (o == null) continue;
                        String data = o.optString("data", "");
                        if (!data.isEmpty()) {
                            b64 = data;
                            mime = o.optString("mime_type", o.optString("mimeType", "audio/wav"));
                            break;
                        }
                    }
                }
            }

            if (b64 == null || b64.isEmpty()) {
                return TtsResult.fail(200, DjI18n.t("Respuesta sin bloque de audio", "Response missing audio data"), latencyMs);
            }

            byte[] audio = Base64.decode(b64, Base64.DEFAULT);
            if (audio == null || audio.length < MIN_AUDIO_BYTES) {
                return TtsResult.fail(200, DjI18n.t("Audio recibido incompleto o inválido", "Received audio is incomplete or invalid"), latencyMs);
            }
            if (DjAudioEngine.isWav(audio)) {
                mime = "audio/wav";
            } else if (mime == null || mime.trim().isEmpty()) {
                mime = "audio/L16;rate=24000";
            }
            return TtsResult.success(audio, mime, latencyMs);
        } catch (Throwable t) {
            return TtsResult.fail(200, DjI18n.t("JSON de respuesta inválido: ", "Invalid response JSON: ") + t.getClass().getSimpleName(), latencyMs);
        }
    }

    private static boolean isCancelledNow(BooleanSupplier isCancelled) {
        return isCancelled != null && isCancelled.getAsBoolean();
    }

    private static String classifyHttpError(int code, String body) {
        if (code == 401 || code == 403) return DjI18n.t("API Key inválida o sin acceso (HTTP ", "Invalid API key or no access (HTTP ") + code + ")";
        if (code == 404) return DjI18n.t("Modelo TTS no disponible en esta cuenta (HTTP 404)", "TTS model not available on this account (HTTP 404)");
        if (code == 429) return DjI18n.t("Cuota de Gemini agotada (HTTP 429)", "Gemini quota exceeded (HTTP 429)");
        if (code == 400) return DjI18n.t("Solicitud rechazada (HTTP 400)", "Request rejected (HTTP 400)");
        if (code >= 500) return DjI18n.t("Servicio Gemini temporalmente no disponible (HTTP ", "Gemini service temporarily unavailable (HTTP ") + code + ")";
        return "HTTP " + code + (body != null && !body.isEmpty() ? ": " + body.substring(0, Math.min(100, body.length())) : "");
    }

    private static String readLimited(InputStream is, int maxBytes) throws Exception {
        if (is == null) return "";
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            char[] buf = new char[8192];
            int n;
            int total = 0;
            while ((n = br.read(buf)) != -1 && total < maxBytes) {
                sb.append(buf, 0, n);
                total += n;
            }
        }
        return sb.toString();
    }
}
