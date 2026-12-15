package app.patchlab.music.aidj;

import org.json.JSONObject;

/**
 * Provider-agnostic configuration for any AI DJ Brain LLM (Primary or Fallback).
 * Supports OpenAI Chat Completions, OpenAI Responses, Anthropic Messages, Google Gemini,
 * and OpenAI-compatible local/custom endpoints (Ollama, LM Studio, vLLM, DeepSeek, Groq,
 * OpenRouter, Mistral, Together, VPS, Colab). Never stores API keys in serialized JSON.
 */
public final class LlmProviderConfig {

    public enum Protocol {
        GOOGLE_GEMINI("Google Gemini API"),
        OPENAI_CHAT("OpenAI Chat Completions"),
        OPENAI_RESPONSES("OpenAI Responses API"),
        ANTHROPIC_MESSAGES("Anthropic Messages API"),
        OPENAI_COMPATIBLE("OpenAI-Compatible / Local");

        public final String label;
        Protocol(String label) { this.label = label; }

        public static Protocol fromName(String n) {
            if (n != null) {
                for (Protocol p : values()) {
                    if (p.name().equalsIgnoreCase(n)) return p;
                }
            }
            return GOOGLE_GEMINI;
        }
    }

    public enum SamplingMode {
        STANDARD("Habitual del DJ", "DJ default"),
        FIXED("Temperatura fija", "Fixed temperature"),
        SERVER_DEFAULT("Valor del servidor", "Server default");

        public final String labelEs;
        public final String labelEn;

        SamplingMode(String labelEs, String labelEn) {
            this.labelEs = labelEs;
            this.labelEn = labelEn;
        }

        public String label() { return DjI18n.t(labelEs, labelEn); }

        static SamplingMode fromName(String name) {
            for (SamplingMode mode : values()) {
                if (mode.name().equals(name)) return mode;
            }
            return STANDARD;
        }
    }

    public enum Preset {
        GEMINI("Google Gemini (Default)", "Google Gemini (Default)", Protocol.GOOGLE_GEMINI, "https://generativelanguage.googleapis.com", "", "gemini-2.5-flash", true, true, false),
        OPENAI("OpenAI (GPT)", "OpenAI (GPT)", Protocol.OPENAI_CHAT, "https://api.openai.com", "/v1/chat/completions", "gpt-4.1-mini", true, true, false),
        OPENAI_RESPONSES("OpenAI (Responses API)", "OpenAI (Responses API)", Protocol.OPENAI_RESPONSES, "https://api.openai.com", "/v1/responses", "gpt-4.1-mini", true, true, false),
        ANTHROPIC("Anthropic Claude", "Anthropic Claude", Protocol.ANTHROPIC_MESSAGES, "https://api.anthropic.com", "/v1/messages", "claude-3-7-sonnet-latest", true, false, false),
        DEEPSEEK("DeepSeek", "DeepSeek", Protocol.OPENAI_COMPATIBLE, "https://api.deepseek.com", "/v1/chat/completions", "deepseek-chat", true, true, false),
        OPENROUTER("OpenRouter", "OpenRouter", Protocol.OPENAI_COMPATIBLE, "https://openrouter.ai/api", "/v1/chat/completions", "openrouter/free", true, false, false),
        GROQ("Groq", "Groq", Protocol.OPENAI_COMPATIBLE, "https://api.groq.com/openai", "/v1/chat/completions", "llama-3.3-70b-versatile", true, true, false),
        MISTRAL("Mistral AI", "Mistral AI", Protocol.OPENAI_COMPATIBLE, "https://api.mistral.ai", "/v1/chat/completions", "mistral-small-latest", true, true, false),
        TOGETHER("Together AI", "Together AI", Protocol.OPENAI_COMPATIBLE, "https://api.together.xyz", "/v1/chat/completions", "meta-llama/Meta-Llama-3.1-8B-Instruct-Turbo", true, true, false),
        OLLAMA("Ollama (Local sin API Key)", "Ollama (Local, no API key)", Protocol.OPENAI_COMPATIBLE, "http://127.0.0.1:11434", "/v1/chat/completions", "llama3.2", false, false, true),
        LM_STUDIO("LM Studio (Local sin API Key)", "LM Studio (Local, no API key)", Protocol.OPENAI_COMPATIBLE, "http://127.0.0.1:1234", "/v1/chat/completions", "local-model", false, false, true),
        VLLM("vLLM / llama.cpp (Local/LAN)", "vLLM / llama.cpp (Local/LAN)", Protocol.OPENAI_COMPATIBLE, "http://127.0.0.1:8000", "/v1/chat/completions", "default", false, false, true),
        CUSTOM("Endpoint personalizado", "Custom endpoint", Protocol.OPENAI_COMPATIBLE, "https://your-endpoint.example.com", "/v1/chat/completions", "custom-model", true, false, false);

        public final String label;
        public final String labelEn;
        public final Protocol protocol;
        public final String baseUrl;
        public final String endpointPath;
        public final String defaultModel;
        public final boolean requiresApiKey;
        public final boolean supportsStructuredJson;
        public final boolean allowLocalHttp;

        Preset(String label, String labelEn, Protocol protocol, String baseUrl, String endpointPath, String defaultModel,
               boolean requiresApiKey, boolean supportsStructuredJson, boolean allowLocalHttp) {
            this.label = label;
            this.labelEn = labelEn;
            this.protocol = protocol;
            this.baseUrl = baseUrl;
            this.endpointPath = endpointPath;
            this.defaultModel = defaultModel;
            this.requiresApiKey = requiresApiKey;
            this.supportsStructuredJson = supportsStructuredJson;
            this.allowLocalHttp = allowLocalHttp;
        }

        public String displayLabel() { return DjI18n.t(label, labelEn); }
    }

    public String name = "Google Gemini";
    public Protocol protocol = Protocol.GOOGLE_GEMINI;
    public String baseUrl = "https://generativelanguage.googleapis.com";
    public String endpointPath = "";
    public String modelId = "gemini-2.5-flash";
    public String extraHeadersJson = "{}";
    static final double DEFAULT_TEMPERATURE = 0.75;
    public SamplingMode samplingMode = SamplingMode.STANDARD;
    public double temperature = DEFAULT_TEMPERATURE;
    public double topP = 0.95;
    public int maxOutputTokens = 1500;
    public int contextWindow = 32768;
    public String reasoningEffort = ""; // "", "low", "medium", "high"
    public boolean streaming = false;
    public int timeoutMs = 15_000;
    public int maxRetries = 1;
    public boolean supportsStructuredJson = true;
    public boolean supportsToolCalling = false;
    public boolean requiresApiKey = true;
    public boolean allowLocalHttp = false;

    public static LlmProviderConfig fromPreset(Preset p) {
        LlmProviderConfig c = new LlmProviderConfig();
        if (p == null) return c;
        c.name = p.label;
        c.protocol = p.protocol;
        c.baseUrl = p.baseUrl;
        c.endpointPath = p.endpointPath;
        c.modelId = p.defaultModel;
        c.requiresApiKey = p.requiresApiKey;
        c.supportsStructuredJson = p.supportsStructuredJson;
        c.allowLocalHttp = p.allowLocalHttp;
        return c;
    }

    static int maxTemperature(Protocol protocol) {
        return protocol == Protocol.ANTHROPIC_MESSAGES ? 1 : 2;
    }

    static double parseFixedTemperature(String text, Protocol protocol) {
        double value = Double.parseDouble(text.trim().replace(',', '.'));
        if (!Double.isFinite(value) || value < 0 || value > maxTemperature(protocol)) {
            throw new NumberFormatException("Temperature outside provider range");
        }
        return value;
    }

    double requestTemperature() {
        double value = Double.isFinite(temperature) ? temperature : DEFAULT_TEMPERATURE;
        return Math.max(0.0, Math.min(maxTemperature(protocol), value));
    }

    boolean isCustomBrainProtocol() {
        return protocol == Protocol.OPENAI_COMPATIBLE || protocol == Protocol.OPENAI_CHAT
                || protocol == Protocol.ANTHROPIC_MESSAGES;
    }

    /**
     * Normalizes a user-entered endpoint URL into `[baseUrl, endpointPath]` so Gemini model changes
     * and `/models` listing always work even when the user pastes a full `:generateContent` URL.
     */
    public static String[] normalizeUserEndpoint(Protocol proto, String rawEndpoint) {
        String ep = rawEndpoint == null ? "" : rawEndpoint.trim();
        while (ep.endsWith("/")) ep = ep.substring(0, ep.length() - 1);
        if (ep.isEmpty()) return new String[] { "", "" };
        if (proto == Protocol.GOOGLE_GEMINI) {
            String stripped = ep.replaceFirst("(?i)/v1(?:beta)?/models(?:/[^/?#]+(?::[a-zA-Z]+)?)?$", "");
            return new String[] { stripped, "" };
        }
        String base = ep.replaceFirst("(?i)/v1/(?:chat/completions|responses|messages)$", "")
                .replaceFirst("(?i)/(?:chat/completions|responses|messages)$", "");
        return new String[] { base, ep };
    }

    public String resolvedEndpointUrl() {
        String base = baseUrl == null ? "" : baseUrl.trim();
        while (base.endsWith("/")) base = base.substring(0, base.length() - 1);
        String path = endpointPath == null ? "" : endpointPath.trim();
        while (path.endsWith("/")) path = path.substring(0, path.length() - 1);
        if (protocol == Protocol.GOOGLE_GEMINI) {
            base = base.replaceFirst("(?i)/v1(?:beta)?/models(?:/[^/?#]+(?::[a-zA-Z]+)?)?$", "");
            String cleanModel = modelId == null ? "" : modelId.trim();
            if (!path.isEmpty() && !path.equalsIgnoreCase(base)
                    && !path.matches("(?i).*/v1(?:beta)?/models(?:/[^/?#]+(?::[a-zA-Z]+)?)?$")) {
                return path.startsWith("http") ? path : (base + (path.startsWith("/") ? path : "/" + path));
            }
            return base + "/v1beta/models/" + cleanModel + ":generateContent";
        }
        if (path.isEmpty()) {
            if (protocol == Protocol.OPENAI_RESPONSES) path = "/v1/responses";
            else if (protocol == Protocol.ANTHROPIC_MESSAGES) path = "/v1/messages";
            else path = "/v1/chat/completions";
        }
        if (path.startsWith("http://") || path.startsWith("https://")) return path;
        return base + (path.startsWith("/") ? path : "/" + path);
    }

    public String resolvedModelsListUrl() {
        String base = baseUrl == null ? "" : baseUrl.trim();
        while (base.endsWith("/")) base = base.substring(0, base.length() - 1);
        if (protocol == Protocol.GOOGLE_GEMINI) {
            base = base.replaceFirst("(?i)/v1(?:beta)?/models(?:/[^/?#]+(?::[a-zA-Z]+)?)?$", "");
            return base + "/v1beta/models";
        }
        base = base.replaceFirst("(?i)/(?:chat/completions|responses|messages)$", "");
        if (base.endsWith("/v1")) return base + "/models";
        return base + "/v1/models";
    }

    public JSONObject toJson() {
        JSONObject o = new JSONObject();
        try {
            o.put("name", name);
            o.put("protocol", protocol.name());
            o.put("baseUrl", baseUrl);
            o.put("endpointPath", endpointPath);
            o.put("modelId", modelId);
            o.put("extraHeadersJson", extraHeadersJson);
            o.put("samplingMode", samplingMode.name());
            o.put("temperature", temperature);
            o.put("topP", topP);
            o.put("maxOutputTokens", maxOutputTokens);
            o.put("contextWindow", contextWindow);
            o.put("reasoningEffort", reasoningEffort);
            o.put("streaming", streaming);
            o.put("timeoutMs", timeoutMs);
            o.put("maxRetries", maxRetries);
            o.put("supportsStructuredJson", supportsStructuredJson);
            o.put("supportsToolCalling", supportsToolCalling);
            o.put("requiresApiKey", requiresApiKey);
            o.put("allowLocalHttp", allowLocalHttp);
        } catch (Throwable ignored) {}
        return o;
    }

    public static LlmProviderConfig fromJson(String raw) {
        LlmProviderConfig c = new LlmProviderConfig();
        if (raw == null || raw.trim().isEmpty()) return c;
        try {
            JSONObject o = new JSONObject(raw);
            c.name = o.optString("name", c.name);
            c.protocol = Protocol.fromName(o.optString("protocol", c.protocol.name()));
            c.baseUrl = o.optString("baseUrl", c.baseUrl);
            c.endpointPath = o.optString("endpointPath", c.endpointPath);
            c.modelId = o.optString("modelId", c.modelId);
            c.extraHeadersJson = o.optString("extraHeadersJson", "{}");
            c.samplingMode = SamplingMode.fromName(o.optString("samplingMode", ""));
            c.temperature = o.optDouble("temperature", DEFAULT_TEMPERATURE);
            c.temperature = c.requestTemperature();
            c.topP = Math.max(0.05, Math.min(1.0, o.optDouble("topP", 0.95)));
            c.maxOutputTokens = Math.max(64, Math.min(4096, o.optInt("maxOutputTokens", 1500)));
            c.contextWindow = Math.max(2048, o.optInt("contextWindow", 32768));
            c.reasoningEffort = o.optString("reasoningEffort", "");
            c.streaming = o.optBoolean("streaming", false);
            c.timeoutMs = Math.max(3000, Math.min(60_000, o.optInt("timeoutMs", 15_000)));
            c.maxRetries = Math.max(0, Math.min(3, o.optInt("maxRetries", 1)));
            c.supportsStructuredJson = o.optBoolean("supportsStructuredJson", true);
            c.supportsToolCalling = o.optBoolean("supportsToolCalling", false);
            c.requiresApiKey = o.optBoolean("requiresApiKey", true);
            c.allowLocalHttp = o.optBoolean("allowLocalHttp", false);
        } catch (Throwable ignored) {}
        return c;
    }
}
