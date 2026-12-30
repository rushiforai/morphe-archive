package app.morphe.extension.newx.translation;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import app.morphe.extension.newx.translation.TranslatorConfig.CustomProvider;

public final class DeepLProvider implements TranslationProvider {
    private static final String FREE_ENDPOINT = "https://api-free.deepl.com/v2/translate";
    private static final String PRO_ENDPOINT = "https://api.deepl.com/v2/translate";
    private static final Set<String> SUPPORTED_SOURCE_LANGS = new HashSet<>(Arrays.asList(
            "AR", "BG", "CS", "DA", "DE", "EL", "EN", "ES", "ET", "FI", "FR", "HE", "HU", "ID",
            "IT", "JA", "KO", "LT", "LV", "NB", "NL", "PL", "PT", "RO", "RU", "SK", "SL", "SV",
            "TH", "TR", "UK", "VI", "ZH"
    ));

    private final CustomProvider provider;

    public DeepLProvider(CustomProvider provider) {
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
    public boolean supportsNativeBatch() {
        return true;
    }

    @Override
    public TranslationResult translateText(
            String text,
            String sourceHint,
            String targetLanguage
    ) throws IOException {
        List<TranslationResult> results = translateBatch(
                Collections.singletonList(text),
                sourceHint,
                targetLanguage
        );
        if (results.isEmpty()) throw new IOException(provider.name + " returned no translation");
        return results.get(0);
    }

    @Override
    public List<TranslationResult> translateBatch(
            List<String> texts,
            String sourceHint,
            String targetLanguage
    ) throws IOException {
        if (texts == null || texts.isEmpty()) return Collections.emptyList();
        // Free-plan keys end in ":fx" and only work on the free host.
        String endpoint = provider.apiKey.endsWith(":fx") ? FREE_ENDPOINT : PRO_ENDPOINT;
        Map<String, String> headers = Collections.singletonMap("Authorization", "DeepL-Auth-Key " + provider.apiKey);
        String source = deeplSource(sourceHint);
        try {
            JSONObject body = buildRequestBody(texts, source, targetLanguage);
            String response;
            try {
                response = TranslationHttp.postJson(endpoint, headers, body);
            } catch (TranslationHttp.HttpStatusException exception) {
                if (exception.statusCode == 400 && source != null) {
                    JSONObject fallbackBody = buildRequestBody(texts, null, targetLanguage);
                    response = TranslationHttp.postJson(endpoint, headers, fallbackBody);
                } else {
                    throw exception;
                }
            }
            return parseBatchResponse(response, texts.size());
        } catch (JSONException exception) {
            throw new IOException("Could not build the " + provider.name + " request", exception);
        }
    }

    @Override
    public TranslationResult translatePost(String postId, String postText, String targetLanguage) throws IOException {
        return translateText(postText, null, targetLanguage);
    }

    static JSONObject buildRequestBody(
            List<String> texts,
            String deeplSourceCode,
            String targetLanguage
    ) throws JSONException {
        JSONArray textArray = new JSONArray();
        for (String item : texts) {
            textArray.put(item == null ? "" : item);
        }
        JSONObject body = new JSONObject()
                .put("text", textArray)
                .put("target_lang", deeplTarget(targetLanguage));
        if (deeplSourceCode != null && !deeplSourceCode.isEmpty()) {
            body.put("source_lang", deeplSourceCode);
        }
        return body;
    }

    static String deeplTarget(String languageTag) {
        String language = TranslatorConfig.primaryLanguage(languageTag);
        Locale locale = Locale.forLanguageTag(languageTag == null ? "" : languageTag.trim().replace('_', '-'));
        String country = locale.getCountry();
        String script = locale.getScript();
        if ("en".equals(language)) return "GB".equalsIgnoreCase(country) ? "EN-GB" : "EN-US";
        if ("pt".equals(language)) return "PT".equalsIgnoreCase(country) ? "PT-PT" : "PT-BR";
        if ("no".equals(language)) return "NB";
        if ("zh".equals(language)) {
            boolean traditional = "Hant".equalsIgnoreCase(script) ||
                    (script.isEmpty() && ("TW".equalsIgnoreCase(country)
                            || "HK".equalsIgnoreCase(country)
                            || "MO".equalsIgnoreCase(country)));
            return traditional ? "ZH-HANT" : "ZH-HANS";
        }
        return language.toUpperCase(Locale.ROOT);
    }

    static String deeplSource(String sourceHint) {
        if (sourceHint == null || sourceHint.trim().isEmpty()) return null;
        String primary = TranslatorConfig.primaryLanguage(sourceHint);
        if (primary.isEmpty()) return null;
        String code = "no".equals(primary) ? "NB" : primary.toUpperCase(Locale.ROOT);
        return SUPPORTED_SOURCE_LANGS.contains(code) ? code : null;
    }

    List<TranslationResult> parseBatchResponse(String response, int expectedCount) throws IOException {
        try {
            JSONArray translations = new JSONObject(response).optJSONArray("translations");
            if (translations == null || translations.length() < expectedCount) {
                throw new IOException(provider.name + " returned no translation");
            }
            List<TranslationResult> results = new ArrayList<>(expectedCount);
            for (int index = 0; index < expectedCount; index++) {
                JSONObject item = translations.optJSONObject(index);
                String text = TranslationHttp.optNonNullString(item, "text", "");
                if (text.isEmpty()) throw new IOException(provider.name + " returned no translation");
                String detected = TranslationHttp.optNonNullString(item, "detected_source_language");
                results.add(new TranslationResult(text, TranslatorConfig.normalizeLanguage(detected)));
            }
            return results;
        } catch (JSONException exception) {
            throw new IOException("Malformed " + provider.name + " response", exception);
        }
    }
}
