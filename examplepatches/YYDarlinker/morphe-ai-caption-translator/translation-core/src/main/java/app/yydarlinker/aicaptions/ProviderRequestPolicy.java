package app.yydarlinker.aicaptions;

import static app.yydarlinker.aicaptions.EndpointCapabilities.BudgetField.*;
import static app.yydarlinker.aicaptions.EndpointCapabilities.ResponseFormat.JSON_OBJECT;
import static app.yydarlinker.aicaptions.EndpointCapabilities.ResponseFormat.JSON_SCHEMA;
import static app.yydarlinker.aicaptions.EndpointCapabilities.ThinkingAction.*;

import app.yydarlinker.aicaptions.EndpointCapabilities.ThinkingAction;
import app.yydarlinker.aicaptions.EndpointCapabilities.ThinkingPolicy;

import java.util.Locale;
import java.util.regex.Pattern;

import org.json.JSONArray;
import org.json.JSONObject;

/** Builds a request from independent capability decisions for the configured endpoint and model. */
final class ProviderRequestPolicy {
    private enum Provider {
        OPENAI, GEMINI, ROUTER, TOGETHER, GROQ, XAI, EFFORT, ENABLE, DEEPSEEK,
        TYPED, MINIMAX, NIM, ANTHROPIC, UNKNOWN
    }

    private static final Pattern CHANNEL_TAGS = Pattern.compile("^(?:\\[[^\\]]+\\]\\s*)+");
    private static final Pattern FAMILY_START = Pattern.compile(
            "(?:^|[-_])(?=gemini|gpt|o[134]|grok|kimi|glm|minimax|qwen|deepseek|doubao|hunyuan|nemotron|granite)");

    private final Provider provider;
    private final String host, model;
    private final boolean bailianSchema;

    ProviderRequestPolicy(TranslationSettings config) {
        host = ProviderEndpoint.host(config.baseUrl);
        String original = config.model;
        String tail = original.substring(original.lastIndexOf('/') + 1).toLowerCase(Locale.ROOT);
        provider = provider(host);
        model = provider == Provider.UNKNOWN ? gatewayModel(tail) : tail;
        bailianSchema = ProviderEndpoint.bailian(host) && model.startsWith("qwen3.8-flash");
    }

    private static String gatewayModel(String tail) {
        String untagged = CHANNEL_TAGS.matcher(tail.trim()).replaceFirst("");
        var family = FAMILY_START.matcher(untagged);
        return family.find() ? untagged.substring(family.end()) : untagged;
    }

    private static Provider provider(String host) {
        if (ProviderEndpoint.azure(host) || ProviderEndpoint.openAi(host)) return Provider.OPENAI;
        if (ProviderEndpoint.gemini(host)) return Provider.GEMINI;
        if (ProviderEndpoint.bailian(host) || ProviderEndpoint.qianfan(host)) return Provider.ENABLE;
        if (ProviderEndpoint.zhipu(host) || ProviderEndpoint.ark(host)) return Provider.TYPED;
        return switch (host) {
            case "openrouter.ai" -> Provider.ROUTER;
            case "api.together.ai", "api.together.xyz" -> Provider.TOGETHER;
            case "api.groq.com" -> Provider.GROQ;
            case "api.x.ai" -> Provider.XAI;
            case "api.cerebras.ai", "api.fireworks.ai", "api.mistral.ai" -> Provider.EFFORT;
            case "api.siliconflow.cn", "api.siliconflow.com" -> Provider.ENABLE;
            case "api.deepseek.com" -> Provider.DEEPSEEK;
            case "api.moonshot.cn", "api.moonshot.ai" -> Provider.TYPED;
            case "api.minimax.io", "api.minimaxi.com" -> Provider.MINIMAX;
            case "integrate.api.nvidia.com" -> Provider.NIM;
            case "api.anthropic.com" -> Provider.ANTHROPIC;
            default -> Provider.UNKNOWN;
        };
    }

    EndpointCapabilities initial() {
        return new EndpointCapabilities(
                provider == Provider.ANTHROPIC ? EndpointCapabilities.ResponseFormat.OMIT
                        : bailianSchema ? JSON_SCHEMA : JSON_OBJECT,
                new ThinkingPolicy(initialThinking()),
                provider == Provider.OPENAI ? MAX_COMPLETION_TOKENS : MAX_TOKENS,
                false, false, false, false, EndpointCapabilities.ReasoningObservation.UNKNOWN);
    }

    private ThinkingAction initialThinking() {
        if (starts("gpt-4o", "gpt-4.1", "gpt-4-turbo", "gpt-3.5")) return OMIT;
        return switch (provider) {
            case OPENAI -> openAiEffort();
            case GEMINI -> geminiEffort();
            case ROUTER -> ROUTER_DISABLED;
            case TOGETHER -> starts("gpt-oss", "deepseek-v4-pro") ? LOW : ROUTER_DISABLED;
            case GROQ -> starts("gpt-oss") ? LOW : NONE;
            case XAI -> grok4RequiresEffort() || starts("grok-3-mini") ? LOW : NONE;
            case ENABLE -> ENABLE_FALSE;
            case DEEPSEEK -> DISABLED;
            case TYPED -> glmOrKimiRequiresEffort() || starts("kimi-k2.7") ? LOW : DISABLED;
            case MINIMAX -> starts("m3.1", "minimax-m3.1") ? LOW : DISABLED;
            case NIM -> TEMPLATE_FALSE;
            case ANTHROPIC -> OMIT;
            case EFFORT -> NONE;
            case UNKNOWN -> gatewayEffort();
        };
    }

    private ThinkingAction openAiEffort() {
        if (starts("o1", "o3", "o4", "gpt-6")) return LOW;
        return model.equals("gpt-5") ? MINIMAL : NONE;
    }

    private ThinkingAction geminiEffort() {
        if (!starts("gemini-2.5-pro", "gemini-3", "gemini-4")) return NONE;
        return model.contains("flash") || model.contains("lite") ? MINIMAL : LOW;
    }

    private boolean grok4RequiresEffort() {
        return starts("grok-4") && !starts("grok-4.3");
    }

    private boolean glmOrKimiRequiresEffort() {
        return starts("glm-5.3", "kimi-k3");
    }

    private ThinkingAction gatewayEffort() {
        ThinkingAction openAi = openAiEffort();
        if (openAi != NONE) return openAi;
        if (grok4RequiresEffort() || glmOrKimiRequiresEffort() || starts("minimax-m3.1")) return LOW;
        return geminiEffort();
    }

    ThinkingPolicy fallback(ThinkingPolicy thinking, boolean fieldRejected, boolean allowsMinimal) {
        ThinkingAction candidate = switch (thinking.action()) {
            case ROUTER_DISABLED -> provider == Provider.ROUTER ? ROUTER_LOW : LOW;
            case DISABLED -> provider == Provider.MINIMAX || provider == Provider.TYPED && !fieldRejected
                    ? LOW : OMIT;
            case TEMPLATE_FALSE -> provider == Provider.NIM ? NONE : OMIT;
            case NONE -> {
                if (provider == Provider.UNKNOWN && fieldRejected) yield nativeAlternative();
                if (fieldRejected || provider == Provider.NIM) yield OMIT;
                yield allowsMinimal && (provider == Provider.UNKNOWN || provider == Provider.OPENAI) ? MINIMAL : LOW;
            }
            case MINIMAL -> !fieldRejected ? LOW : provider == Provider.UNKNOWN ? nativeAlternative() : OMIT;
            case LOW -> provider == Provider.UNKNOWN ? nativeAlternative() : OMIT;
            default -> OMIT;
        };
        if (candidate == thinking.action() || thinking.attempted().contains(candidate)) candidate = OMIT;
        return new ThinkingPolicy(candidate, thinking.attempted(), null);
    }

    boolean speculative(ThinkingPolicy thinking) {
        return provider == Provider.UNKNOWN && thinking.action() == NONE;
    }

    ThinkingPolicy afterObservation(ThinkingPolicy thinking) {
        ThinkingAction candidate = nativeAlternative();
        return speculative(thinking) && candidate != OMIT && !thinking.attempted().contains(candidate)
                ? thinking.schedule(candidate) : thinking;
    }

    private ThinkingAction nativeAlternative() {
        if (starts("qwen", "hunyuan")) return ENABLE_FALSE;
        if (starts("deepseek", "glm", "kimi", "doubao", "minimax")) return DISABLED;
        if (model.contains("nemotron") || model.contains("granite") || local(host)) return TEMPLATE_FALSE;
        return OMIT;
    }

    private boolean starts(String... prefixes) {
        for (String prefix : prefixes) if (model.startsWith(prefix)) return true;
        return false;
    }

    private static boolean local(String host) {
        if (host.isEmpty()) return false;
        if (host.endsWith(".")) host = host.substring(0, host.length() - 1);
        if (host.startsWith("[")) {
            return host.matches("\\[(?:0*:)*0*1\\]") || host.matches("\\[(?:fc|fd|fe[89ab])[0-9a-f]*:.*");
        }
        if (host.equals("localhost") || host.endsWith(".localhost") || host.endsWith(".local")
                || host.indexOf('.') < 0) return true;
        return host.matches("(?:127|10|192\\.168|172\\.(?:1[6-9]|2[0-9]|3[01])|169\\.254)"
                + "(?:\\.\\d{1,3}){2,3}");
    }

    JSONObject request(TranslationSettings cfg, String prompt, JSONObject payload, int limit,
                       EndpointCapabilities capabilities, boolean streaming) throws Exception {
        JSONObject request = new JSONObject()
                .put("model", cfg.model)
                .put("stream", streaming)
                .put(capabilities.budgetField().field, limit)
                .put("messages", new JSONArray()
                        .put(new JSONObject().put("role", "system").put("content", "Return valid JSON only. " + prompt))
                        .put(new JSONObject().put("role", "user").put("content", payload.toString())));
        if (streaming) request.put("stream_options", new JSONObject().put("include_usage", true));
        switch (capabilities.responseFormat()) {
            case JSON_SCHEMA -> request.put("response_format", RebuildProtocol.schema());
            case JSON_OBJECT -> request.put("response_format", new JSONObject().put("type", "json_object"));
            case OMIT -> { }
        }
        if (bailianSchema && !capabilities.presencePenaltyDropped()) request.put("presence_penalty", 0);
        if (provider == Provider.MINIMAX) request.put("reasoning_split", true);
        ThinkingAction action = capabilities.thinkingPolicy().action();
        switch (action) {
            case NONE, MINIMAL, LOW -> request.put(action.field, action.name().toLowerCase(Locale.ROOT));
            case ROUTER_DISABLED -> request.put(action.field, new JSONObject().put("enabled", false));
            case ROUTER_LOW -> request.put(action.field, new JSONObject().put("effort", "low"));
            case DISABLED -> request.put(action.field, new JSONObject().put("type", "disabled"));
            case ENABLE_FALSE -> request.put(action.field, false);
            case TEMPLATE_FALSE -> request.put(action.field, new JSONObject().put("enable_thinking", false));
            case OMIT -> { }
        }
        return request;
    }

    static JSONObject request(TranslationSettings config, String prompt, JSONObject payload, int limit)
            throws Exception {
        ProviderRequestPolicy policy = new ProviderRequestPolicy(config);
        return policy.request(config, prompt, payload, limit, policy.initial(), false);
    }
}
