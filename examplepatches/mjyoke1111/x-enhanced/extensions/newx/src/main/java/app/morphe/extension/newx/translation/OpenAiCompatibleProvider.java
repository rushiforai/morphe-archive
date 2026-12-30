package app.morphe.extension.newx.translation;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

import app.morphe.extension.newx.translation.TranslatorConfig.CustomProvider;
import app.morphe.extension.newx.translation.TranslatorConfig.CustomType;

public final class OpenAiCompatibleProvider implements TranslationProvider {
    private static final Pattern THINK_BLOCK_PATTERN =
            Pattern.compile("(?is)<think\\b[^>]*>.*?</think>\\s*");

    private final CustomProvider provider;

    public OpenAiCompatibleProvider(CustomProvider provider) {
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
            String baseUrl = TranslatorConfig.normalizeCustomUrl(CustomType.OPENAI, provider.url);
            Map<String, String> headers = provider.apiKey == null || provider.apiKey.isEmpty()
                    ? Collections.emptyMap()
                    : Collections.singletonMap("Authorization", "Bearer " + provider.apiKey);
            String response = TranslationHttp.postJson(
                    baseUrl + "/chat/completions",
                    headers,
                    body
            );
            return parseResponse(response);
        } catch (JSONException exception) {
            throw new IOException("Could not build the " + provider.name + " request", exception);
        }
    }

    @Override
    public TranslationResult translatePost(String postId, String postText, String targetLanguage) throws IOException {
        return translateText(postText, null, targetLanguage);
    }

    JSONObject buildRequestBody(
            String text,
            String sourceHint,
            String targetLanguage
    ) throws JSONException {
        String system = buildSystemPrompt(provider.systemPrompt, sourceHint, targetLanguage);
        JSONObject body = new JSONObject().put("model", provider.model);
        if (!isReasoningModel(provider.model)) {
            body.put("temperature", 0);
        }
        body.put("messages", new JSONArray()
                .put(new JSONObject().put("role", "system").put("content", system))
                .put(new JSONObject().put("role", "user").put("content", text)));
        return body;
    }

    static String buildSystemPrompt(String customPrompt, String sourceHint, String targetLanguage) {
        String languageName = Locale.forLanguageTag(targetLanguage).getDisplayName(Locale.ENGLISH);
        if (languageName == null || languageName.isEmpty()) languageName = targetLanguage;

        String sourceName = "";
        if (sourceHint != null && !sourceHint.trim().isEmpty()) {
            String resolved = Locale.forLanguageTag(sourceHint).getDisplayName(Locale.ENGLISH);
            if (resolved != null && !resolved.isEmpty()) sourceName = resolved;
        }

        if (customPrompt != null && !customPrompt.trim().isEmpty()) {
            String sourceReplacement = sourceName.isEmpty() ? "auto-detected language" : sourceName;
            return customPrompt.trim()
                    .replace("{target}", languageName)
                    .replace("{source}", sourceReplacement);
        }

        String system = "You are a translation engine. Translate the user's message into " + languageName +
                ". Output only the translation. Preserve line breaks, emoji, URLs, @mentions and #hashtags " +
                "unchanged. If it is already in " + languageName + ", return it unchanged.";
        if (!sourceName.isEmpty()) {
            system += " The source language is " + sourceName + ".";
        }
        return system;
    }

    static boolean isReasoningModel(String model) {
        if (model == null || model.trim().isEmpty()) return false;
        String normalized = model.trim().toLowerCase(Locale.ROOT);
        int slash = normalized.lastIndexOf('/');
        String base = slash >= 0 ? normalized.substring(slash + 1) : normalized;
        return matchesReasoningPrefix(base, "o1")
                || matchesReasoningPrefix(base, "o3")
                || matchesReasoningPrefix(base, "o4")
                || base.startsWith("gpt-5")
                || normalized.contains("/o1")
                || normalized.contains("/o3")
                || normalized.contains("/o4")
                || normalized.contains("/gpt-5");
    }

    private static boolean matchesReasoningPrefix(String value, String prefix) {
        if (!value.startsWith(prefix)) return false;
        if (value.length() == prefix.length()) return true;
        char next = value.charAt(prefix.length());
        return next == '-' || next == '.' || next == '_' || next == ':';
    }

    static String stripReasoningTags(String content) {
        if (content == null) return "";
        return THINK_BLOCK_PATTERN.matcher(content).replaceAll("").trim();
    }

    TranslationResult parseResponse(String response) throws IOException {
        try {
            JSONArray choices = new JSONObject(response).optJSONArray("choices");
            JSONObject first = choices == null ? null : choices.optJSONObject(0);
            JSONObject message = first == null ? null : first.optJSONObject("message");
            String rawContent = TranslationHttp.optNonNullString(message, "content", "");
            String content = stripReasoningTags(rawContent);
            if (content.isEmpty()) throw new IOException(provider.name + " returned no translation");
            return new TranslationResult(content, null);
        } catch (JSONException exception) {
            throw new IOException("Malformed " + provider.name + " response", exception);
        }
    }
}
