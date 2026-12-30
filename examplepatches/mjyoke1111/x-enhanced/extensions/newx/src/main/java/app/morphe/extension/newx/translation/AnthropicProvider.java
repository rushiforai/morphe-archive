package app.morphe.extension.newx.translation;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

import app.morphe.extension.newx.translation.TranslatorConfig.CustomProvider;
import app.morphe.extension.newx.translation.TranslatorConfig.CustomType;

public final class AnthropicProvider implements TranslationProvider {
    public static final String DEFAULT_URL = "https://api.anthropic.com";
    static final String ANTHROPIC_VERSION = "2023-06-01";
    private static final int MAX_TOKENS = 2048;

    private final CustomProvider provider;

    public AnthropicProvider(CustomProvider provider) {
        this.provider = provider;
    }

    @Override
    public String id() {
        return provider.id;
    }

    @Override
    public String displayName() {
        return provider.name;
    }

    @Override
    public boolean supportsText() {
        return true;
    }

    @Override
    public TranslationResult translateText(
            String text,
            String sourceHint,
            String targetLanguage
    ) throws IOException {
        try {
            JSONObject body = buildRequestBody(text, sourceHint, targetLanguage);
            String endpoint = resolveEndpoint(provider.url);
            String response = TranslationHttp.postJson(endpoint, buildHeaders(), body);
            return parseResponse(response);
        } catch (JSONException exception) {
            throw new IOException("Could not build the " + provider.name + " request", exception);
        }
    }

    @Override
    public TranslationResult translatePost(String postId, String postText, String targetLanguage) throws IOException {
        return translateText(postText, null, targetLanguage);
    }

    static String resolveEndpoint(String url) {
        String baseUrl = TranslatorConfig.normalizeCustomUrl(CustomType.ANTHROPIC, url);
        return baseUrl + "/v1/messages";
    }

    Map<String, String> buildHeaders() {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("anthropic-version", ANTHROPIC_VERSION);
        if (provider.apiKey != null && !provider.apiKey.isEmpty()) {
            headers.put("x-api-key", provider.apiKey);
        }
        return headers;
    }

    JSONObject buildRequestBody(
            String text,
            String sourceHint,
            String targetLanguage
    ) throws JSONException {
        String system = OpenAiCompatibleProvider.buildSystemPrompt(
                provider.systemPrompt,
                sourceHint,
                targetLanguage
        );
        return new JSONObject()
                .put("model", provider.model)
                .put("max_tokens", MAX_TOKENS)
                .put("system", system)
                .put("messages", new JSONArray()
                        .put(new JSONObject()
                                .put("role", "user")
                                .put("content", text == null ? "" : text)));
    }

    TranslationResult parseResponse(String response) throws IOException {
        if (response == null || response.trim().isEmpty()) {
            throw new IOException(provider.name + " returned no translation");
        }
        try {
            JSONObject json = new JSONObject(response);
            JSONArray content = json.optJSONArray("content");
            if (content == null) {
                JSONObject error = json.optJSONObject("error");
                String errorMessage = TranslationHttp.optNonNullString(error, "message");
                if (errorMessage != null && !errorMessage.isEmpty()) {
                    throw new IOException(provider.name + " error: " + errorMessage);
                }
                throw new IOException(provider.name + " returned no translation");
            }
            StringBuilder textBuilder = new StringBuilder();
            for (int index = 0; index < content.length(); index++) {
                JSONObject block = content.optJSONObject(index);
                if (block == null) continue;
                if (!"text".equals(TranslationHttp.optNonNullString(block, "type"))) continue;
                textBuilder.append(TranslationHttp.optNonNullString(block, "text", ""));
            }
            String translated = OpenAiCompatibleProvider.stripReasoningTags(textBuilder.toString());
            if (translated.isEmpty()) {
                throw new IOException(provider.name + " returned no translation");
            }
            return new TranslationResult(translated, null);
        } catch (JSONException exception) {
            throw new IOException("Malformed " + provider.name + " response", exception);
        }
    }
}
