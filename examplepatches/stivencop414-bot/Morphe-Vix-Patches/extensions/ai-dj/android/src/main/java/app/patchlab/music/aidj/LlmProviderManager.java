package app.patchlab.music.aidj;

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
import java.util.Iterator;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * Multi-provider LLM client with dedicated adapters for:
 * - OpenAI Chat Completions API
 * - OpenAI Responses API
 * - Anthropic Messages API
 * - Google Gemini API
 * - OpenAI-Compatible & local endpoints (Ollama, llama.cpp, vLLM, LM Studio, DeepSeek, Groq, OpenRouter, VPS/Colab)
 * Supports capability checks, real model listing, connection/reasoning/structured-JSON tests,
 * bounded retries, HTTP error classification, and automatic fallback to a secondary provider.
 */
public final class LlmProviderManager {

    private static final int MAX_RESP_BYTES = 2 * 1024 * 1024;

    public static final class LlmResult {
        public final boolean ok;
        public final String text;
        public final int httpCode;
        public final long latencyMs;
        public final int promptTokens;
        public final int completionTokens;
        public final String providerUsed;
        public final String errorMessage;

        public LlmResult(boolean ok, String text, int httpCode, long latencyMs,
                         int promptTokens, int completionTokens, String providerUsed, String errorMessage) {
            this.ok = ok;
            this.text = text == null ? "" : text;
            this.httpCode = httpCode;
            this.latencyMs = latencyMs;
            this.promptTokens = Math.max(0, promptTokens);
            this.completionTokens = Math.max(0, completionTokens);
            this.providerUsed = providerUsed == null ? "" : providerUsed;
            this.errorMessage = DjSecurity.redactText(errorMessage);
        }

        public static LlmResult fail(int code, long ms, String provider, String err) {
            return new LlmResult(false, "", code, ms, 0, 0, provider, err);
        }
    }

    public static final class ModelsResult {
        public final boolean ok;
        public final List<String> modelIds;
        public final long latencyMs;
        public final String message;

        public ModelsResult(boolean ok, List<String> modelIds, long latencyMs, String message) {
            this.ok = ok;
            this.modelIds = modelIds;
            this.latencyMs = latencyMs;
            this.message = DjSecurity.redactText(message);
        }
    }

    public LlmResult completeConfiguredBrain(
            String systemPrompt, String userPrompt, boolean expectJson, BooleanSupplier isCancelled
    ) {
        LlmProviderConfig config = DjSettings.getBrainPrimaryConfig();
        LlmResult result = complete(config, DjSecurity.resolveBrainApiKey(config, false),
                systemPrompt, userPrompt, expectJson, isCancelled);
        if (result.ok) {
            ResourceCostManager.recordBrainUsage(result.promptTokens, result.completionTokens);
            return result;
        }
        if (isCancelled != null && isCancelled.getAsBoolean()) {
            return result;
        }
        // Automatically cascade to configured Brain Fallback provider if enabled!
        if (DjSettings.isBrainFallbackEnabled()) {
            LlmProviderConfig fallback = DjSettings.getBrainFallbackConfig();
            String fbKey = DjSecurity.resolveBrainApiKey(fallback, true);
            if (fallback != null && fallback.modelId != null && !fallback.modelId.trim().isEmpty()
                    && (!fallback.requiresApiKey || (fbKey != null && !fbKey.trim().isEmpty()))) {
                LlmResult fbRes = complete(fallback, fbKey, systemPrompt, userPrompt, expectJson, isCancelled);
                if (fbRes.ok) {
                    ResourceCostManager.recordBrainUsage(fbRes.promptTokens, fbRes.completionTokens);
                    DjDiagnostics.logEvent(DjI18n.t("Cerebro primario falló (", "Primary brain failed (") + result.errorMessage
                            + DjI18n.t(") · respaldo ", ") · fallback ") + fallback.name + DjI18n.t(" usado", " used"));
                    return new LlmResult(true, fbRes.text, fbRes.httpCode, fbRes.latencyMs,
                            fbRes.promptTokens, fbRes.completionTokens, fallback.name + DjI18n.t(" (respaldo)", " (fallback)"), "");
                }
                return LlmResult.fail(
                        fbRes.httpCode != 0 ? fbRes.httpCode : result.httpCode,
                        result.latencyMs + fbRes.latencyMs,
                        config.name + " -> " + fallback.name,
                        result.errorMessage + DjI18n.t(" · Respaldo: ", " · Fallback: ") + fbRes.errorMessage
                );
            }
        }
        return result;
    }

    public LlmResult complete(
            LlmProviderConfig cfg,
            String apiKey,
            String systemPrompt,
            String userPrompt,
            boolean expectJson,
            BooleanSupplier isCancelled
    ) {
        if (cfg == null) return LlmResult.fail(0, 0, "none", DjI18n.t("Configuración de proveedor nula", "Null provider configuration"));
        String urlErr = DjSecurity.validateEndpointUrl(cfg.resolvedEndpointUrl(), cfg.allowLocalHttp || DjSettings.isAllowLocalHttp());
        if (urlErr != null) return LlmResult.fail(0, 0, cfg.name, urlErr);
        if (cfg.requiresApiKey && (apiKey == null || apiKey.trim().isEmpty())) {
            return LlmResult.fail(401, 0, cfg.name, DjI18n.t("Falta API Key para ", "Missing API key for ") + cfg.name);
        }

        int maxAttempts = 1 + Math.max(0, Math.min(2, cfg.maxRetries));
        LlmResult last = null;
        for (int attempt = 0; attempt < maxAttempts; attempt++) {
            if (isCancelled != null && isCancelled.getAsBoolean()) {
                return LlmResult.fail(0, 0, cfg.name, DjI18n.t("Cancelado", "Cancelled"));
            }
            last = executeSingleAttempt(cfg, apiKey, systemPrompt, userPrompt, expectJson, isCancelled);
            if (last.ok) return last;
            // If HTTP 400 with response_format=json_object (common on Gemma/free/local models), retry without it!
            if (last.httpCode == 400 && expectJson && cfg.supportsStructuredJson) {
                LlmResult plain = executeSingleAttempt(cfg, apiKey, systemPrompt, userPrompt, false, isCancelled);
                if (plain.ok) return plain;
                last = plain;
            }
            if (last.httpCode == 400 || last.httpCode == 401 || last.httpCode == 403 || last.httpCode == 404) {
                return last;
            }
            if (attempt + 1 < maxAttempts) {
                try { Thread.sleep(last.httpCode == 429 ? 1200L : 500L); }
                catch (InterruptedException e) { Thread.currentThread().interrupt(); return last; }
            }
        }
        return last != null ? last : LlmResult.fail(0, 0, cfg.name, DjI18n.t("Error desconocido", "Unknown error"));
    }

    public ModelsResult listModels(LlmProviderConfig cfg, String apiKey) {
        long start = System.currentTimeMillis();
        List<String> out = new ArrayList<>();
        if (cfg == null) return new ModelsResult(false, out, 0, DjI18n.t("Configuración nula", "Null configuration"));
        String urlStr = cfg.resolvedModelsListUrl();
        String urlErr = DjSecurity.validateEndpointUrl(urlStr, cfg.allowLocalHttp || DjSettings.isAllowLocalHttp());
        if (urlErr != null) return new ModelsResult(false, out, 0, urlErr);

        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(Math.min(8000, cfg.timeoutMs));
            conn.setReadTimeout(Math.min(10000, cfg.timeoutMs));
            applyAuthAndHeaders(conn, cfg, apiKey);
            int code = conn.getResponseCode();
            long ms = System.currentTimeMillis() - start;
            if (code != 200) {
                return new ModelsResult(false, out, ms, classifyError(code, cfg.name, readLimited(conn.getErrorStream(), 2048)));
            }
            String body = readLimited(conn.getInputStream(), 512 * 1024);
            JSONObject root = new JSONObject(body);
            JSONArray data = root.optJSONArray("data");
            if (data != null) {
                for (int i = 0; i < data.length() && out.size() < 40; i++) {
                    JSONObject item = data.optJSONObject(i);
                    if (item != null && !item.optString("id", "").isEmpty()) out.add(item.optString("id"));
                }
            }
            JSONArray models = root.optJSONArray("models");
            if (models != null) {
                for (int i = 0; i < models.length() && out.size() < 40; i++) {
                    JSONObject item = models.optJSONObject(i);
                    if (item != null) {
                        String n = item.optString("name", item.optString("id", ""));
                        if (n.startsWith("models/")) n = n.substring(7);
                        if (!n.isEmpty()) out.add(n);
                    }
                }
            }
            return new ModelsResult(true, out, ms, "OK: " + out.size() + DjI18n.t(" modelos encontrados (", " models found (") + ms + " ms)");
        } catch (Throwable t) {
            return new ModelsResult(false, out, System.currentTimeMillis() - start,
                    DjI18n.t("Error listando modelos: ", "Error listing models: ") + t.getClass().getSimpleName());
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    public LlmResult testConnection(LlmProviderConfig cfg, String apiKey) {
        // First try lightweight models list; if unsupported (404), run minimal 10-token completion
        ModelsResult mr = listModels(cfg, apiKey);
        if (mr.ok) {
            return new LlmResult(true, mr.message, 200, mr.latencyMs, 0, 0, cfg.name, "");
        }
        LlmProviderConfig probe = LlmProviderConfig.fromJson(cfg.toJson().toString());
        probe.maxOutputTokens = 32;
        return complete(probe, apiKey, "Reply briefly.", "Say OK.", false, () -> false);
    }

    public LlmResult testReasoning(LlmProviderConfig cfg, String apiKey) {
        String langInstruction = DjI18n.isSpanish()
                ? "You are a concise music curator. Reply in 1 short sentence in Spanish."
                : "You are a concise music curator. Reply in 1 short sentence in English.";
        return complete(cfg, apiKey,
                langInstruction,
                "A user listened to upbeat electronic tracks and just tapped 'Less energy'. What vibe should come next?",
                false, () -> false);
    }

    public LlmResult testStructuredJson(LlmProviderConfig cfg, String apiKey) {
        String sys = "Return ONLY valid JSON matching: {\"decision\":\"silent\",\"reason\":\"short reason\",\"should_speak\":false,\"script\":\"\",\"queue_candidate_ids\":[]}";
        LlmResult res = complete(cfg, apiKey, sys, "Return the valid JSON test object now.", true, () -> false);
        if (!res.ok) return res;
        DjBrainContract.BrainDecision parsed = DjBrainContract.parseAndValidate(res.text, java.util.Collections.emptyList(), false);
        if (parsed != null && parsed.valid) {
            return new LlmResult(true, DjI18n.t("JSON válido (", "Valid JSON (") + parsed.decision + DjI18n.t(") en ", ") in ") + res.latencyMs + " ms · tokens: "
                    + res.promptTokens + "/" + res.completionTokens, 200, res.latencyMs, res.promptTokens, res.completionTokens, cfg.name, "");
        }
        return LlmResult.fail(200, res.latencyMs, cfg.name, DjI18n.t(
                "El modelo respondió texto no válido para el contrato JSON",
                "Model returned text that does not match the JSON contract"));
    }

    public static JSONObject buildRequestPayload(LlmProviderConfig cfg, String systemPrompt, String userPrompt, boolean expectJson) throws Exception {
        switch (cfg.protocol) {
            case GOOGLE_GEMINI:
                return buildGeminiPayload(cfg, systemPrompt, userPrompt, expectJson);
            case ANTHROPIC_MESSAGES:
                return buildAnthropicPayload(cfg, systemPrompt, userPrompt);
            case OPENAI_RESPONSES:
                return buildOpenAiResponsesPayload(cfg, systemPrompt, userPrompt, expectJson);
            case OPENAI_CHAT:
            case OPENAI_COMPATIBLE:
            default:
                return buildOpenAiChatPayload(cfg, systemPrompt, userPrompt, expectJson);
        }
    }

    private static JSONObject buildOpenAiChatPayload(LlmProviderConfig cfg, String sys, String usr, boolean expectJson) throws Exception {
        JSONObject root = new JSONObject();
        root.put("model", cfg.modelId);
        JSONArray msgs = new JSONArray();
        if (sys != null && !sys.isEmpty()) {
            msgs.put(new JSONObject().put("role", "system").put("content", sys));
        }
        msgs.put(new JSONObject().put("role", "user").put("content", usr));
        root.put("messages", msgs);
        applySampling(root, cfg, "top_p");
        root.put("max_tokens", cfg.maxOutputTokens);
        if (expectJson && cfg.supportsStructuredJson) {
            root.put("response_format", new JSONObject().put("type", "json_object"));
        }
        if (cfg.reasoningEffort != null && !cfg.reasoningEffort.isEmpty() && !"none".equalsIgnoreCase(cfg.reasoningEffort)) {
            root.put("reasoning_effort", cfg.reasoningEffort);
        }
        return root;
    }

    private static JSONObject buildOpenAiResponsesPayload(LlmProviderConfig cfg, String sys, String usr, boolean expectJson) throws Exception {
        JSONObject root = new JSONObject();
        root.put("model", cfg.modelId);
        if (sys != null && !sys.isEmpty()) root.put("instructions", sys);
        root.put("input", usr);
        root.put("max_output_tokens", cfg.maxOutputTokens);
        applySampling(root, cfg, null);
        if (expectJson && cfg.supportsStructuredJson) {
            root.put("text", new JSONObject().put("format", new JSONObject().put("type", "json_object")));
        }
        if (cfg.reasoningEffort != null && !cfg.reasoningEffort.isEmpty() && !"none".equalsIgnoreCase(cfg.reasoningEffort)) {
            root.put("reasoning", new JSONObject().put("effort", cfg.reasoningEffort));
        }
        return root;
    }

    private static JSONObject buildAnthropicPayload(LlmProviderConfig cfg, String sys, String usr) throws Exception {
        JSONObject root = new JSONObject();
        root.put("model", cfg.modelId);
        root.put("max_tokens", cfg.maxOutputTokens);
        applySampling(root, cfg, null);
        if (sys != null && !sys.isEmpty()) root.put("system", sys);
        JSONArray msgs = new JSONArray();
        msgs.put(new JSONObject().put("role", "user").put("content", usr));
        root.put("messages", msgs);
        return root;
    }

    private static JSONObject buildGeminiPayload(LlmProviderConfig cfg, String sys, String usr, boolean expectJson) throws Exception {
        JSONObject root = new JSONObject();
        if (sys != null && !sys.isEmpty()) {
            root.put("systemInstruction", new JSONObject().put("parts",
                    new JSONArray().put(new JSONObject().put("text", sys))));
        }
        root.put("contents", new JSONArray().put(
                new JSONObject().put("role", "user").put("parts",
                        new JSONArray().put(new JSONObject().put("text", usr)))));
        JSONObject gen = new JSONObject().put("maxOutputTokens", cfg.maxOutputTokens);
        applySampling(gen, cfg, "topP");
        if (expectJson && cfg.supportsStructuredJson) {
            gen.put("responseMimeType", "application/json");
        }
        root.put("generationConfig", gen);
        return root;
    }

    private static void applySampling(JSONObject payload, LlmProviderConfig config, String topPKey)
            throws org.json.JSONException {
        if (config.samplingMode == LlmProviderConfig.SamplingMode.SERVER_DEFAULT) return;
        payload.put("temperature", config.requestTemperature());
        if (config.samplingMode == LlmProviderConfig.SamplingMode.STANDARD && topPKey != null
                && config.topP > 0 && config.topP < 1) {
            payload.put(topPKey, config.topP);
        }
    }

    private LlmResult executeSingleAttempt(
            LlmProviderConfig cfg,
            String apiKey,
            String systemPrompt,
            String userPrompt,
            boolean expectJson,
            BooleanSupplier isCancelled
    ) {
        long start = System.currentTimeMillis();
        HttpURLConnection conn = null;
        try {
            JSONObject payload = buildRequestPayload(cfg, systemPrompt, userPrompt, expectJson);
            conn = (HttpURLConnection) new URL(cfg.resolvedEndpointUrl()).openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(Math.min(10_000, cfg.timeoutMs));
            conn.setReadTimeout(cfg.timeoutMs);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            applyAuthAndHeaders(conn, cfg, apiKey);

            byte[] out = payload.toString().getBytes(StandardCharsets.UTF_8);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(out);
            }
            if (isCancelled != null && isCancelled.getAsBoolean()) {
                return LlmResult.fail(0, System.currentTimeMillis() - start, cfg.name, DjI18n.t("Cancelado", "Cancelled"));
            }
            int code = conn.getResponseCode();
            long elapsed = System.currentTimeMillis() - start;
            if (code < 200 || code >= 300) {
                String err = readLimited(conn.getErrorStream(), 4096);
                return LlmResult.fail(code, elapsed, cfg.name, classifyError(code, cfg.name, err));
            }
            String body = readLimited(conn.getInputStream(), MAX_RESP_BYTES);
            return parseProviderResponse(cfg, body, elapsed);
        } catch (Throwable t) {
            return LlmResult.fail(0, System.currentTimeMillis() - start, cfg.name,
                    DjI18n.t("Error red (", "Network error (") + cfg.name + "): " + t.getClass().getSimpleName());
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    public static LlmResult parseProviderResponse(LlmProviderConfig cfg, String body, long elapsedMs) {
        try {
            JSONObject root = new JSONObject(body);
            String text = "";
            int inTok = 0;
            int outTok = 0;

            if (cfg.protocol == LlmProviderConfig.Protocol.GOOGLE_GEMINI) {
                JSONArray cands = root.optJSONArray("candidates");
                if (cands != null && cands.length() > 0) {
                    JSONObject content = cands.getJSONObject(0).optJSONObject("content");
                    if (content != null) {
                        JSONArray parts = content.optJSONArray("parts");
                        if (parts != null) {
                            StringBuilder sb = new StringBuilder();
                            for (int i = 0; i < parts.length(); i++) {
                                sb.append(parts.getJSONObject(i).optString("text", ""));
                            }
                            text = sb.toString();
                        }
                    }
                }
                JSONObject um = root.optJSONObject("usageMetadata");
                if (um != null) {
                    inTok = um.optInt("promptTokenCount", 0);
                    outTok = um.optInt("candidatesTokenCount", 0);
                }
            } else if (cfg.protocol == LlmProviderConfig.Protocol.ANTHROPIC_MESSAGES) {
                JSONArray content = root.optJSONArray("content");
                if (content != null) {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < content.length(); i++) {
                        JSONObject b = content.optJSONObject(i);
                        if (b != null && "text".equals(b.optString("type"))) {
                            sb.append(b.optString("text", ""));
                        }
                    }
                    text = sb.toString();
                }
                JSONObject u = root.optJSONObject("usage");
                if (u != null) {
                    inTok = u.optInt("input_tokens", 0);
                    outTok = u.optInt("output_tokens", 0);
                }
            } else if (cfg.protocol == LlmProviderConfig.Protocol.OPENAI_RESPONSES) {
                text = root.optString("output_text", "");
                if (text.isEmpty()) {
                    JSONArray output = root.optJSONArray("output");
                    if (output != null) {
                        StringBuilder sb = new StringBuilder();
                        for (int i = 0; i < output.length(); i++) {
                            JSONObject item = output.optJSONObject(i);
                            if (item == null) continue;
                            JSONArray content = item.optJSONArray("content");
                            if (content == null) continue;
                            for (int j = 0; j < content.length(); j++) {
                                JSONObject c = content.optJSONObject(j);
                                if (c != null && !c.optString("text", "").isEmpty()) {
                                    sb.append(c.optString("text"));
                                }
                            }
                        }
                        text = sb.toString();
                    }
                }
                JSONObject u = root.optJSONObject("usage");
                if (u != null) {
                    inTok = u.optInt("input_tokens", u.optInt("prompt_tokens", 0));
                    outTok = u.optInt("output_tokens", u.optInt("completion_tokens", 0));
                }
            } else {
                // OpenAI Chat Completions & OpenAI-Compatible
                JSONArray choices = root.optJSONArray("choices");
                if (choices != null && choices.length() > 0) {
                    JSONObject msg = choices.getJSONObject(0).optJSONObject("message");
                    if (msg != null) {
                        text = msg.optString("content", "");
                        if ((text == null || text.trim().isEmpty()) && msg.has("reasoning")) {
                            text = msg.optString("reasoning", "");
                        }
                        if ((text == null || text.trim().isEmpty()) && msg.has("reasoning_content")) {
                            text = msg.optString("reasoning_content", "");
                        }
                    }
                }
                JSONObject u = root.optJSONObject("usage");
                if (u != null) {
                    inTok = u.optInt("prompt_tokens", 0);
                    outTok = u.optInt("completion_tokens", 0);
                }
            }

            if (text == null || text.trim().isEmpty()) {
                return LlmResult.fail(200, elapsedMs, cfg.name, DjI18n.t("Respuesta vacía de ", "Empty response from ") + cfg.name);
            }
            return new LlmResult(true, text.trim(), 200, elapsedMs, inTok, outTok, cfg.name, "");
        } catch (Throwable t) {
            return LlmResult.fail(200, elapsedMs, cfg.name, DjI18n.t("Error parseando respuesta: ", "Response parse error: ") + t.getClass().getSimpleName());
        }
    }

    private static void applyAuthAndHeaders(HttpURLConnection conn, LlmProviderConfig cfg, String apiKey) {
        if (apiKey != null && !apiKey.trim().isEmpty()) {
            String k = apiKey.trim();
            if (cfg.protocol == LlmProviderConfig.Protocol.GOOGLE_GEMINI) {
                conn.setRequestProperty("x-goog-api-key", k);
            } else if (cfg.protocol == LlmProviderConfig.Protocol.ANTHROPIC_MESSAGES) {
                conn.setRequestProperty("x-api-key", k);
                conn.setRequestProperty("anthropic-version", "2023-06-01");
            } else {
                conn.setRequestProperty("Authorization", "Bearer " + k);
            }
        } else if (cfg.protocol == LlmProviderConfig.Protocol.ANTHROPIC_MESSAGES) {
            conn.setRequestProperty("anthropic-version", "2023-06-01");
        }
        if (cfg.extraHeadersJson != null && !cfg.extraHeadersJson.trim().isEmpty() && !"{}".equals(cfg.extraHeadersJson.trim())) {
            try {
                JSONObject h = new JSONObject(cfg.extraHeadersJson);
                Iterator<String> it = h.keys();
                while (it.hasNext()) {
                    String key = it.next();
                    String val = h.optString(key, "");
                    if (!key.isEmpty() && !val.isEmpty()) {
                        conn.setRequestProperty(key, val);
                    }
                }
            } catch (Throwable ignored) {}
        }
    }

    private static String classifyError(int code, String name, String body) {
        if (code == 401 || code == 403) return name + DjI18n.t(": credenciales inválidas o sin permiso (HTTP ", ": invalid credentials or unauthorized (HTTP ") + code + ")";
        if (code == 404) return name + DjI18n.t(": modelo o ruta no encontrada (HTTP 404)", ": model or endpoint not found (HTTP 404)");
        if (code == 429) return name + DjI18n.t(": cuota o límite de frecuencia excedido (HTTP 429)", ": quota or rate limit exceeded (HTTP 429)");
        if (code >= 500) return name + DjI18n.t(": error temporal del servidor (HTTP ", ": temporary server error (HTTP ") + code + ")";
        return name + ": HTTP " + code + (body != null && !body.isEmpty() ? " " + body.substring(0, Math.min(80, body.length())) : "");
    }

    private static String readLimited(InputStream is, int maxBytes) throws Exception {
        if (is == null) return "";
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            char[] buf = new char[4096];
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
