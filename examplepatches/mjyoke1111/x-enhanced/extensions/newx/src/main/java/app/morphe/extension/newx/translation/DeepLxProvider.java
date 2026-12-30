package app.morphe.extension.newx.translation;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;

import app.morphe.extension.newx.translation.TranslatorConfig.CustomProvider;
import app.morphe.extension.newx.translation.TranslatorConfig.CustomType;

public final class DeepLxProvider implements TranslationProvider {
    public static final String DEFAULT_URL = "http://localhost:1188";

    private final CustomProvider provider;

    public DeepLxProvider(CustomProvider provider) {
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
        String clean = TranslatorConfig.normalizeCustomUrl(CustomType.DEEPLX, url);
        int queryIndex = clean.indexOf('?');
        String base = queryIndex >= 0
                ? clean.substring(0, queryIndex).replaceAll("/+$", "")
                : clean;
        String query = queryIndex >= 0 ? clean.substring(queryIndex) : "";
        String lower = base.toLowerCase(Locale.ROOT);
        if (lower.endsWith("/translate")) {
            return base + query;
        }
        return base + "/translate" + query;
    }

    Map<String, String> buildHeaders() {
        if (provider.apiKey == null || provider.apiKey.isEmpty()) {
            return Collections.emptyMap();
        }
        return Collections.singletonMap("Authorization", "Bearer " + provider.apiKey);
    }

    static JSONObject buildRequestBody(
            String text,
            String sourceHint,
            String targetLanguage
    ) throws JSONException {
        String source = DeepLProvider.deeplSource(sourceHint);
        return new JSONObject()
                .put("text", text == null ? "" : text)
                .put("source_lang", source == null ? "auto" : source)
                .put("target_lang", DeepLProvider.deeplTarget(targetLanguage));
    }

    TranslationResult parseResponse(String response) throws IOException {
        if (response == null || response.trim().isEmpty()) {
            throw new IOException(provider.name + " returned no translation");
        }
        try {
            JSONObject json = new JSONObject(response);
            if (json.has("code") && !json.isNull("code")) {
                int code = json.optInt("code", 200);
                if (code != 200) {
                    String message = TranslationHttp.optNonNullString(json, "message", "");
                    if (!message.isEmpty()) {
                        throw new IOException(provider.name + " error (" + code + "): " + message);
                    }
                    throw new IOException(provider.name + " returned error code " + code);
                }
            }
            String translated = TranslationHttp.optNonNullString(json, "data", "");
            if (translated.isEmpty()) {
                JSONArray alternatives = json.optJSONArray("alternatives");
                if (alternatives != null) {
                    for (int index = 0; index < alternatives.length(); index++) {
                        if (alternatives.isNull(index)) continue;
                        String candidate = alternatives.optString(index, "");
                        if (!candidate.isEmpty()) {
                            translated = candidate;
                            break;
                        }
                    }
                }
            }
            if (translated.isEmpty()) {
                throw new IOException(provider.name + " returned no translation");
            }
            String detected = TranslationHttp.optNonNullString(json, "source_lang");
            return new TranslationResult(translated, TranslatorConfig.normalizeLanguage(detected));
        } catch (JSONException exception) {
            throw new IOException("Malformed " + provider.name + " response", exception);
        }
    }
}
