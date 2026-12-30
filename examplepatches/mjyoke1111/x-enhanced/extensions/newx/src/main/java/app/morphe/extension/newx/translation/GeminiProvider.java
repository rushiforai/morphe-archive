package app.morphe.extension.newx.translation;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;

import app.morphe.extension.newx.translation.TranslatorConfig.CustomProvider;
import app.morphe.extension.newx.translation.TranslatorConfig.CustomType;

public final class GeminiProvider implements TranslationProvider {
    public static final String DEFAULT_URL = "https://generativelanguage.googleapis.com";

    private final CustomProvider provider;

    public GeminiProvider(CustomProvider provider) {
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
            String endpoint = resolveEndpoint(provider.url, provider.model);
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

    static String resolveEndpoint(String url, String model) throws IOException {
        String baseUrl = TranslatorConfig.normalizeCustomUrl(CustomType.GEMINI, url);
        String cleanModel = model == null ? "" : model.trim();
        if (cleanModel.startsWith("models/")) {
            cleanModel = cleanModel.substring("models/".length());
        }
        String encodedModel = URLEncoder.encode(cleanModel, StandardCharsets.UTF_8.name())
                .replace("+", "%20");
        return baseUrl + "/v1beta/models/" + encodedModel + ":generateContent";
    }

    Map<String, String> buildHeaders() {
        if (provider.apiKey == null || provider.apiKey.isEmpty()) {
            return Collections.emptyMap();
        }
        return Collections.singletonMap("x-goog-api-key", provider.apiKey);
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
                .put("systemInstruction", new JSONObject()
                        .put("parts", new JSONArray()
                                .put(new JSONObject().put("text", system))))
                .put("contents", new JSONArray()
                        .put(new JSONObject()
                                .put("role", "user")
                                .put("parts", new JSONArray()
                                        .put(new JSONObject().put("text", text == null ? "" : text)))));
    }

    TranslationResult parseResponse(String response) throws IOException {
        if (response == null || response.trim().isEmpty()) {
            throw new IOException(provider.name + " returned no translation");
        }
        try {
            JSONObject json = new JSONObject(response);
            JSONArray candidates = json.optJSONArray("candidates");
            if (candidates == null || candidates.length() == 0) {
                JSONObject error = json.optJSONObject("error");
                String errorMessage = TranslationHttp.optNonNullString(error, "message");
                if (errorMessage != null && !errorMessage.isEmpty()) {
                    throw new IOException(provider.name + " error: " + errorMessage);
                }
                throw new IOException(provider.name + " returned no translation");
            }
            JSONObject first = candidates.optJSONObject(0);
            JSONObject content = first == null ? null : first.optJSONObject("content");
            JSONArray parts = content == null ? null : content.optJSONArray("parts");
            if (parts == null) {
                throw new IOException(provider.name + " returned no translation");
            }
            StringBuilder textBuilder = new StringBuilder();
            for (int index = 0; index < parts.length(); index++) {
                JSONObject part = parts.optJSONObject(index);
                if (part == null || part.optBoolean("thought", false)) continue;
                textBuilder.append(TranslationHttp.optNonNullString(part, "text", ""));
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
