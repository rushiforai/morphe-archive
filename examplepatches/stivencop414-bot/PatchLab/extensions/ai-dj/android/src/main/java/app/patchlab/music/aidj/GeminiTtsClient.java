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
import java.util.function.BooleanSupplier;

/**
 * Modular HTTPS client for Gemini 3.8 Flash TTS (`gemini-3.8-flash-tts`) with Charon voice
 * and separate `speech_metadata.style` annotations via `POST /v1beta/interactions`.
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

        private TtsResult(boolean ok, byte[] audioBytes, String mimeType, long latencyMs, int httpCode,
                          String errorMessage, String fallbackProvider) {
            this.ok = ok;
            this.audioBytes = audioBytes;
            this.mimeType = mimeType;
            this.latencyMs = latencyMs;
            this.httpCode = httpCode;
            this.errorMessage = errorMessage;
            this.fallbackProvider = fallbackProvider;
        }

        public static TtsResult success(byte[] bytes, String mimeType, long latencyMs) {
            return new TtsResult(true, bytes, mimeType, latencyMs, 200, "", "");
        }

        TtsResult asFallback(String provider) {
            return new TtsResult(ok, audioBytes, mimeType, latencyMs, httpCode, errorMessage, provider);
        }

        public static TtsResult fail(int httpCode, String msg, long latencyMs) {
            return new TtsResult(false, null, "", latencyMs, httpCode, DjSecurity.redactText(msg), "");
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
     * Validates the user's BYOK API key against the official Gemini models metadata endpoint.
     */
    public ValidationResult validateApiKey(String apiKey) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            return new ValidationResult(false, 0, 0, "API Key vacía");
        }
        long start = System.currentTimeMillis();
        HttpURLConnection conn = null;
        try {
            String model = DjSettings.getGeminiTtsModel();
            URL url = new URL(MODELS_BASE_URL + model);
            conn = (HttpURLConnection) url.openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(10_000);
            conn.setRequestProperty("x-goog-api-key", apiKey.trim());
            int code = conn.getResponseCode();
            long elapsed = System.currentTimeMillis() - start;
            if (code == 200) {
                return new ValidationResult(true, code, elapsed, "Conectado a " + model + " (" + elapsed + " ms)");
            }
            if (code == 400 || code == 401 || code == 403) {
                return new ValidationResult(false, code, elapsed, "API Key inválida o sin permisos (HTTP " + code + ")");
            }
            if (code == 404) {
                return new ValidationResult(false, code, elapsed, "Modelo " + model + " no disponible en esta cuenta (HTTP 404)");
            }
            if (code == 429) {
                return new ValidationResult(false, code, elapsed, "Cuota agotada o límite de frecuencia (HTTP 429)");
            }
            return new ValidationResult(false, code, elapsed, "Error HTTP " + code);
        } catch (Throwable t) {
            return new ValidationResult(false, 0, System.currentTimeMillis() - start,
                    "Sin conexión: " + t.getClass().getSimpleName());
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    /**
     * Synthesizes spoken text using `gemini-3.8-flash-tts` + `Charon` with bounded retry (max 1 on 5xx).
     */
    public TtsResult synthesize(
            String apiKey,
            String spokenText,
            String styleInstructions,
            String voiceName,
            BooleanSupplier isCancelled
    ) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            return TtsResult.fail(0, "Falta API Key de Gemini", 0);
        }
        if (spokenText == null || spokenText.trim().isEmpty()) {
            return TtsResult.fail(0, "Guión vacío", 0);
        }

        TtsResult first = synthesizeOnceInteractions(apiKey.trim(), spokenText.trim(), styleInstructions, voiceName, isCancelled);
        if (first.ok) return first;
        if (isCancelled != null && isCancelled.getAsBoolean()) {
            return TtsResult.fail(0, "Cancelado", first.latencyMs);
        }
        if (first.httpCode >= 500 || first.httpCode == 408) {
            try { Thread.sleep(600L); } catch (InterruptedException ignored) { return TtsResult.fail(0, "Interrumpido", first.latencyMs); }
            if (isCancelled != null && isCancelled.getAsBoolean()) {
                return TtsResult.fail(0, "Cancelado", first.latencyMs);
            }
            return synthesizeOnceInteractions(apiKey.trim(), spokenText.trim(), styleInstructions, voiceName, isCancelled);
        }
        return first;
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

    private TtsResult synthesizeOnceInteractions(
            String apiKey,
            String spokenText,
            String styleInstructions,
            String voiceName,
            BooleanSupplier isCancelled
    ) {
        long start = System.currentTimeMillis();
        HttpURLConnection conn = null;
        try {
            if (isCancelled != null && isCancelled.getAsBoolean()) {
                return TtsResult.fail(0, "Cancelado", 0);
            }
            JSONObject payload = buildInteractionsPayload(
                    DjSettings.getGeminiTtsModel(),
                    spokenText,
                    styleInstructions,
                    voiceName
            );

            URL url = new URL(INTERACTIONS_URL);
            conn = (HttpURLConnection) url.openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setRequestProperty("x-goog-api-key", apiKey);

            byte[] outBytes = payload.toString().getBytes(StandardCharsets.UTF_8);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(outBytes);
            }

            if (isCancelled != null && isCancelled.getAsBoolean()) {
                return TtsResult.fail(0, "Cancelado", System.currentTimeMillis() - start);
            }

            int code = conn.getResponseCode();
            long elapsed = System.currentTimeMillis() - start;
            if (code != 200) {
                String errBody = readLimited(conn.getErrorStream(), 8192);
                String reason = classifyHttpError(code, errBody);
                return TtsResult.fail(code, reason, elapsed);
            }

            String resp = readLimited(conn.getInputStream(), MAX_RESPONSE_BYTES);
            if (isCancelled != null && isCancelled.getAsBoolean()) {
                return TtsResult.fail(0, "Cancelado", System.currentTimeMillis() - start);
            }
            return parseAudioResponse(resp, System.currentTimeMillis() - start);
        } catch (Throwable t) {
            return TtsResult.fail(0, "Error de red TTS: " + t.getClass().getSimpleName(), System.currentTimeMillis() - start);
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    /**
     * Parses audio payload from Interactions API (`steps[].content[]`, `output_audio`, legacy `outputs[]`)
     * or GenerateContent (`candidates[].content.parts[].inlineData`).
     */
    public static TtsResult parseAudioResponse(String jsonBody, long latencyMs) {
        try {
            JSONObject root = new JSONObject(jsonBody);
            String b64 = null;
            String mime = "audio/wav";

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
                        if (!data.isEmpty() && ("audio".equalsIgnoreCase(item.optString("type")) || item.optString("mime_type").startsWith("audio/"))) {
                            b64 = data;
                            mime = item.optString("mime_type", item.optString("mimeType", "audio/wav"));
                            break;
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

            if (b64 == null) {
                JSONArray cands = root.optJSONArray("candidates");
                if (cands != null && cands.length() > 0) {
                    JSONObject content = cands.getJSONObject(0).optJSONObject("content");
                    if (content != null) {
                        JSONArray parts = content.optJSONArray("parts");
                        if (parts != null) {
                            for (int i = 0; i < parts.length(); i++) {
                                JSONObject inline = parts.getJSONObject(i).optJSONObject("inlineData");
                                if (inline != null && !inline.optString("data", "").isEmpty()) {
                                    b64 = inline.optString("data");
                                    mime = inline.optString("mimeType", "audio/wav");
                                    break;
                                }
                            }
                        }
                    }
                }
            }

            if (b64 == null || b64.isEmpty()) {
                return TtsResult.fail(200, "Respuesta sin bloque de audio", latencyMs);
            }

            byte[] audio = Base64.decode(b64, Base64.DEFAULT);
            if (audio == null || audio.length < MIN_AUDIO_BYTES) {
                return TtsResult.fail(200, "Audio recibido incompleto o inválido", latencyMs);
            }
            return TtsResult.success(audio, mime, latencyMs);
        } catch (Throwable t) {
            return TtsResult.fail(200, "JSON de respuesta inválido: " + t.getClass().getSimpleName(), latencyMs);
        }
    }

    private static String classifyHttpError(int code, String body) {
        if (code == 401 || code == 403) return "API Key inválida o sin acceso (HTTP " + code + ")";
        if (code == 429) return "Cuota de Gemini agotada (HTTP 429)";
        if (code == 400) return "Solicitud rechazada (HTTP 400)";
        if (code >= 500) return "Servicio Gemini temporalmente no disponible (HTTP " + code + ")";
        return "Error HTTP " + code + (body != null && !body.isEmpty() ? ": " + body.substring(0, Math.min(100, body.length())) : "");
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
