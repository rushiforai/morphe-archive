package app.template.extension.extension;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Lightweight BYOK HTTP client for Google Gemini REST and OpenRouter Chat Completions.
 * Uses only {@link HttpURLConnection} so no extra dependencies are added to the extension APK.
 */
final class AiClient {

    private AiClient() {}

    private static final String OPENROUTER_URL = "https://openrouter.ai/api/v1/chat/completions";
    private static final String OPENROUTER_MODELS_URL = "https://openrouter.ai/api/v1/models";
    private static final int TIMEOUT_MS = 25_000;
    private static final int MAX_LIST_ITEMS = 25;

    interface Callback {
        void onResult(String text, String error);
    }

    interface ModelsCallback {
        void onResult(List<String> models, String error);
    }

    static void ask(AiSettings.Config config, String systemPrompt, String userPrompt, Callback callback) {
        int maxTokens = config != null && config.responseMode == AiSettings.ResponseMode.DETAILED ? 720 : 320;
        runAsync(config, systemPrompt, userPrompt, maxTokens, callback);
    }

    static void testConnection(AiSettings.Config config, Callback callback) {
        runAsync(config, "Reply concisely.", "Reply with exactly: OK", 24, callback);
    }

    static void fetchModels(final AiSettings.Provider provider, final String apiKey,
                            final ModelsCallback callback) {
        if (callback == null) return;
        if (provider == AiSettings.Provider.GEMINI && (apiKey == null || apiKey.trim().isEmpty())) {
            postModels(callback, Collections.<String>emptyList(), "Enter your Gemini API key first.");
            return;
        }
        Thread t = new Thread(new Runnable() {
            @Override public void run() {
                try {
                    List<String> models = fetchModelsSync(provider, apiKey == null ? "" : apiKey.trim());
                    postModels(callback, models, null);
                } catch (Throwable e) {
                    String msg = e.getMessage();
                    postModels(callback, Collections.<String>emptyList(),
                        msg == null || msg.isEmpty() ? "Failed to fetch models" : msg);
                }
            }
        }, "morphe-ai-models");
        t.setDaemon(true);
        t.start();
    }

    static List<String> fetchModelsSync(AiSettings.Provider provider, String apiKey) throws Exception {
        String endpoint = provider == AiSettings.Provider.OPENROUTER
            ? OPENROUTER_MODELS_URL
            : "https://generativelanguage.googleapis.com/v1beta/models?key="
                + URLEncoder.encode(apiKey, "UTF-8");
        HttpURLConnection conn = (HttpURLConnection) new URL(endpoint).openConnection();
        conn.setConnectTimeout(TIMEOUT_MS);
        conn.setReadTimeout(TIMEOUT_MS);
        conn.setRequestMethod("GET");
        if (provider == AiSettings.Provider.OPENROUTER && !apiKey.isEmpty()) {
            conn.setRequestProperty("Authorization", "Bearer " + apiKey);
        }
        int code = conn.getResponseCode();
        InputStream is = code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream();
        String resp = readAll(is);
        if (code < 200 || code >= 300) {
            throw new IllegalStateException(parseError(code, resp));
        }
        return provider == AiSettings.Provider.OPENROUTER
            ? parseOpenRouterModels(resp)
            : parseGeminiModels(resp);
    }

    static List<String> parseGeminiModels(String json) throws Exception {
        List<String> out = new ArrayList<>();
        JSONObject root = new JSONObject(json);
        JSONArray arr = root.optJSONArray("models");
        if (arr == null) return out;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject m = arr.optJSONObject(i);
            if (m == null) continue;
            JSONArray methods = m.optJSONArray("supportedGenerationMethods");
            boolean canGenerate = false;
            if (methods != null) {
                for (int j = 0; j < methods.length(); j++) {
                    if ("generateContent".equals(methods.optString(j))) {
                        canGenerate = true;
                        break;
                    }
                }
            }
            if (!canGenerate) continue;
            String name = m.optString("name", "").trim();
            if (name.startsWith("models/")) name = name.substring("models/".length());
            if (!name.isEmpty()) out.add(name);
        }
        return out;
    }

    static List<String> parseOpenRouterModels(String json) throws Exception {
        List<String> out = new ArrayList<>();
        JSONObject root = new JSONObject(json);
        JSONArray arr = root.optJSONArray("data");
        if (arr == null) return out;
        for (int i = 0; i < arr.length(); i++) {
            JSONObject m = arr.optJSONObject(i);
            if (m == null) continue;
            String id = m.optString("id", "").trim();
            if (!id.isEmpty()) out.add(id);
        }
        return out;
    }

    private static void postModels(final ModelsCallback callback, final List<String> models, final String error) {
        try {
            Looper looper = Looper.getMainLooper();
            if (looper != null) {
                new Handler(looper).post(new Runnable() {
                    @Override public void run() { callback.onResult(models, error); }
                });
                return;
            }
        } catch (Throwable ignored) {}
        callback.onResult(models, error);
    }

    private static void runAsync(AiSettings.Config config, String systemPrompt, String userPrompt,
                                 int maxTokens, Callback callback) {
        if (callback == null) return;
        if (config == null || !config.hasKey()) {
            String msg = AiSettings.missingConfigMessage(config);
            post(callback, null, msg != null ? msg : "No API key configured. Add one in Settings.");
            return;
        }
        Thread t = new Thread(new Runnable() {
            @Override public void run() {
                try {
                    String reply = executeSync(config, systemPrompt, userPrompt, maxTokens);
                    post(callback, reply, null);
                } catch (Throwable e) {
                    String msg = e.getMessage();
                    post(callback, null, msg == null || msg.isEmpty() ? "Request failed" : msg);
                }
            }
        }, "morphe-ai");
        t.setDaemon(true);
        t.start();
    }

    private static void post(Callback callback, String text, String error) {
        try {
            Looper looper = Looper.getMainLooper();
            if (looper != null) {
                new Handler(looper).post(new Runnable() {
                    @Override public void run() { callback.onResult(text, error); }
                });
                return;
            }
        } catch (Throwable ignored) {}
        callback.onResult(text, error);
    }

    static String executeSync(AiSettings.Config config, String systemPrompt, String userPrompt,
                              int maxTokens) throws Exception {
        String endpoint = config.provider == AiSettings.Provider.OPENROUTER
            ? OPENROUTER_URL
            : geminiEndpoint(config.activeModel(), config.activeKey());
        String body = config.provider == AiSettings.Provider.OPENROUTER
            ? buildOpenRouterBody(config.activeModel(), systemPrompt, userPrompt, maxTokens)
            : buildGeminiBody(systemPrompt + "\n\n" + userPrompt, maxTokens);

        HttpURLConnection conn = (HttpURLConnection) new URL(endpoint).openConnection();
        conn.setConnectTimeout(TIMEOUT_MS);
        conn.setReadTimeout(TIMEOUT_MS);
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        if (config.provider == AiSettings.Provider.OPENROUTER) {
            conn.setRequestProperty("Authorization", "Bearer " + config.activeKey());
            conn.setRequestProperty("HTTP-Referer", "https://github.com/shopping-morphe-patches");
            conn.setRequestProperty("X-Title", "Shopping Morphe");
        }
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        conn.setFixedLengthStreamingMode(bytes.length);
        try (OutputStream os = conn.getOutputStream()) {
            os.write(bytes);
        }

        int code = conn.getResponseCode();
        InputStream is = code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream();
        String resp = readAll(is);
        if (code < 200 || code >= 300) {
            throw new IllegalStateException(parseError(code, resp));
        }
        String text = config.provider == AiSettings.Provider.OPENROUTER
            ? parseOpenRouterResponse(resp)
            : parseGeminiResponse(resp);
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalStateException("Empty response from " + config.provider.label);
        }
        return text.trim();
    }

    static String geminiEndpoint(String model, String apiKey) {
        try {
            return "https://generativelanguage.googleapis.com/v1beta/models/"
                + URLEncoder.encode(model, "UTF-8")
                + ":generateContent?key="
                + URLEncoder.encode(apiKey, "UTF-8");
        } catch (Exception e) {
            return "https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent?key=" + apiKey;
        }
    }

    static String buildGeminiBody(String prompt, int maxTokens) throws Exception {
        JSONObject part = new JSONObject().put("text", prompt);
        JSONObject content = new JSONObject().put("parts", new JSONArray().put(part));
        JSONObject genCfg = new JSONObject()
            .put("temperature", 0.3)
            .put("maxOutputTokens", maxTokens);
        return new JSONObject()
            .put("contents", new JSONArray().put(content))
            .put("generationConfig", genCfg)
            .toString();
    }

    static String parseGeminiResponse(String json) throws Exception {
        JSONObject root = new JSONObject(json);
        JSONArray cands = root.optJSONArray("candidates");
        if (cands == null || cands.length() == 0) return null;
        JSONObject content = cands.getJSONObject(0).optJSONObject("content");
        if (content == null) return null;
        JSONArray parts = content.optJSONArray("parts");
        if (parts == null || parts.length() == 0) return null;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length(); i++) {
            String t = parts.getJSONObject(i).optString("text", "");
            if (!t.isEmpty()) {
                if (sb.length() > 0) sb.append('\n');
                sb.append(t);
            }
        }
        return sb.toString();
    }

    static String buildOpenRouterBody(String model, String systemPrompt, String userPrompt,
                                      int maxTokens) throws Exception {
        JSONArray messages = new JSONArray()
            .put(new JSONObject().put("role", "system").put("content", systemPrompt))
            .put(new JSONObject().put("role", "user").put("content", userPrompt));
        return new JSONObject()
            .put("model", model)
            .put("messages", messages)
            .put("temperature", 0.3)
            .put("max_tokens", maxTokens)
            .toString();
    }

    static String parseOpenRouterResponse(String json) throws Exception {
        JSONObject root = new JSONObject(json);
        JSONArray choices = root.optJSONArray("choices");
        if (choices == null || choices.length() == 0) return null;
        JSONObject msg = choices.getJSONObject(0).optJSONObject("message");
        return msg == null ? null : msg.optString("content", null);
    }

    static String parseError(int code, String body) {
        String detail = "";
        try {
            JSONObject err = new JSONObject(body).optJSONObject("error");
            if (err != null) detail = err.optString("message", "");
        } catch (Throwable ignored) {}
        if (code == 401 || code == 403) return "Auth failed (" + code + "): check your API key.";
        if (code == 404) return "Model not found (404): " + (detail.isEmpty() ? "check model ID." : detail);
        if (code == 429) return "Rate limited (429): try again shortly.";
        return "HTTP " + code + (detail.isEmpty() ? "" : ": " + detail);
    }

    static String systemPrompt(AiSettings.ResponseMode mode) {
        String base = "You are a sharp Indian e-commerce shopping assistant. Compare value, rating, "
            + "and review volume relative to the current search's median review count (never flag low "
            + "counts as suspicious when the whole category has low counts). Use INR (₹). Plain text only, no markdown tables. "
            + "When recommending products from a numbered list, end with a final line in the exact format: "
            + "PICKS: 1, 3 (using the 1-based item numbers you recommend, max 4).";
        if (mode == AiSettings.ResponseMode.DETAILED) {
            return base + " Give structured bullet points with clear pros, cons, and a final pick.";
        }
        return base + " Be very concise: 2-4 short sentences or bullets with a clear pick.";
    }

    static List<Integer> parsePickIndices(String raw, int maxSize) {
        List<Integer> out = new ArrayList<>();
        if (raw == null || maxSize <= 0) return out;
        String[] lines = raw.split("\\r?\\n");
        for (int i = lines.length - 1; i >= 0; i--) {
            String line = stripPickPrefix(lines[i]);
            if (line.toLowerCase(Locale.ROOT).startsWith("picks:")) {
                String rest = line.substring(6);
                java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\d+").matcher(rest);
                while (m.find()) {
                    try {
                        int idx = Integer.parseInt(m.group()) - 1;
                        if (idx >= 0 && idx < maxSize && !out.contains(idx)) {
                            out.add(idx);
                            if (out.size() >= 4) break;
                        }
                    } catch (NumberFormatException ignored) {}
                }
                break;
            }
        }
        if (out.isEmpty()) {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("#(\\d+)").matcher(raw);
            while (m.find()) {
                try {
                    int idx = Integer.parseInt(m.group(1)) - 1;
                    if (idx >= 0 && idx < maxSize && !out.contains(idx)) {
                        out.add(idx);
                        if (out.size() >= 4) break;
                    }
                } catch (NumberFormatException ignored) {}
            }
        }
        return out;
    }

    static String stripPicksLine(String raw) {
        if (raw == null) return "";
        String[] lines = raw.split("\\r?\\n");
        StringBuilder sb = new StringBuilder();
        for (String line : lines) {
            if (stripPickPrefix(line).toLowerCase(Locale.ROOT).startsWith("picks:")) continue;
            if (sb.length() > 0) sb.append('\n');
            sb.append(line);
        }
        return sb.toString().trim();
    }

    private static String stripPickPrefix(String line) {
        if (line == null) return "";
        return line.trim().replaceFirst("^[\\*\\-•`#\\s]+", "");
    }

    static String buildListPrompt(List<Product> items, String userQuery, boolean isSaved,
                                  AiSettings.ResponseMode mode, int medianCount) {
        StringBuilder sb = new StringBuilder();
        sb.append(isSaved ? "Saved shortlist (" : "Ranked search results (")
          .append(items == null ? 0 : items.size()).append(" items)");
        if (medianCount > 0) sb.append(", search median reviews: ").append(medianCount);
        sb.append(".\n\nItems:\n");
        if (items != null) {
            int limit = Math.min(items.size(), MAX_LIST_ITEMS);
            for (int i = 0; i < limit; i++) {
                Product p = items.get(i);
                sb.append(i + 1).append(". ").append(p.title);
                if (p.price > 0) sb.append(" | ₹").append(Math.round(p.price));
                if (p.hasRating()) sb.append(" | ").append(String.format(Locale.US, "%.1f★", p.rating));
                if (p.hasCount()) sb.append(" (").append(p.count).append(" reviews)");
                sb.append('\n');
            }
        }
        sb.append("\nUser question: ").append(userQuery == null ? "" : userQuery.trim());
        if (mode == AiSettings.ResponseMode.CONCISE) {
            sb.append("\nKeep it brief and name the #1 pick.");
        }
        return sb.toString();
    }

    static String buildPdpPrompt(Product target, String pageDetails, List<Product> peers,
                                 String userQuery, AiSettings.ResponseMode mode, int medianCount) {
        StringBuilder sb = new StringBuilder();
        sb.append("Current product:\n");
        if (target != null) {
            sb.append("- ").append(target.title);
            if (target.price > 0) sb.append(" | ₹").append(Math.round(target.price));
            if (target.hasRating()) sb.append(" | ").append(String.format(Locale.US, "%.1f★", target.rating));
            if (target.hasCount()) sb.append(" (").append(target.count).append(" reviews)");
            if (target.url != null) sb.append("\n- URL: ").append(target.url);
        }
        if (pageDetails != null && !pageDetails.trim().isEmpty()) {
            String trimmed = pageDetails.trim();
            if (trimmed.length() > 1500) trimmed = trimmed.substring(0, 1500);
            sb.append("\n\nOn-page specs, highlights & description:\n").append(trimmed);
        }
        if (medianCount > 0) {
            sb.append("\n\nSearch category median reviews: ").append(medianCount);
        }
        if (peers != null && !peers.isEmpty()) {
            sb.append("\n\nTop alternatives in this search:\n");
            int limit = Math.min(peers.size(), 4);
            for (int i = 0; i < limit; i++) {
                Product p = peers.get(i);
                if (target != null && target.id != null && target.id.equals(p.id)) continue;
                sb.append("- ").append(p.title);
                if (p.price > 0) sb.append(" | ₹").append(Math.round(p.price));
                if (p.hasRating()) sb.append(" | ").append(String.format(Locale.US, "%.1f★", p.rating));
                if (p.hasCount()) sb.append(" (").append(p.count).append(" reviews)");
                sb.append('\n');
            }
        }
        sb.append("\nUser question: ").append(userQuery == null ? "" : userQuery.trim());
        if (mode == AiSettings.ResponseMode.CONCISE) {
            sb.append("\nKeep it concise (3-4 lines max).");
        }
        return sb.toString();
    }

    private static String readAll(InputStream is) throws Exception {
        if (is == null) return "";
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
        }
        return sb.toString();
    }
}
