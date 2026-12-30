package app.morphe.extension.newx.translation;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class BingProvider implements TranslationProvider {
    static final String TRANSLATE_ENDPOINT =
            "https://edge.microsoft.com/translate/translatetext";
    static final int MAX_BATCH_ITEMS = 15;
    static final int MAX_BATCH_CHARS = 4_000;
    private static final String USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
                    + "(KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36 Edg/131.0.0.0";

    @FunctionalInterface
    interface BatchPoster {
        String post(String url, Map<String, String> headers, JSONArray body) throws IOException;
    }

    private final BatchPoster batchPoster;

    public BingProvider() {
        this(TranslationHttp::postJsonArray);
    }

    BingProvider(BatchPoster batchPoster) {
        this.batchPoster = batchPoster;
    }

    @Override
    public String id() {
        return TranslatorConfig.BING_ID;
    }

    @Override
    public String displayName() {
        return "Bing";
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
    public boolean supportsMixedLanguageBatch() {
        return true;
    }

    static String prewarmUrl() {
        return "https://edge.microsoft.com/";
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
        if (results.isEmpty()) throw new IOException("Bing returned no translation");
        return results.get(0);
    }

    @Override
    public List<TranslationResult> translateBatch(
            List<String> texts,
            String sourceHint,
            String targetLanguage
    ) throws IOException {
        if (texts == null || texts.isEmpty()) return Collections.emptyList();
        String target = bingLanguage(targetLanguage);
        if (target.isEmpty()) {
            throw new IOException("Unsupported Bing target language: " + targetLanguage);
        }
        String source = bingSource(sourceHint);

        List<TranslationResult> allResults = new ArrayList<>(texts.size());
        List<String> chunk = new ArrayList<>(Math.min(texts.size(), MAX_BATCH_ITEMS));
        int chunkChars = 0;

        for (String rawItem : texts) {
            String item = rawItem == null ? "" : rawItem;
            int itemChars = item.length();
            if (!chunk.isEmpty()
                    && (chunk.size() >= MAX_BATCH_ITEMS || chunkChars + itemChars > MAX_BATCH_CHARS)) {
                allResults.addAll(executeBatchChunk(source, target, chunk));
                chunk.clear();
                chunkChars = 0;
            }
            chunk.add(item);
            chunkChars += itemChars;
            if (itemChars > MAX_BATCH_CHARS) {
                allResults.addAll(executeBatchChunk(source, target, chunk));
                chunk.clear();
                chunkChars = 0;
            }
        }
        if (!chunk.isEmpty()) {
            allResults.addAll(executeBatchChunk(source, target, chunk));
        }
        return allResults;
    }

    private List<TranslationResult> executeBatchChunk(
            String source,
            String target,
            List<String> chunk
    ) throws IOException {
        JSONArray body = buildRequestBody(chunk);
        String response = executeRequest(source, target, body);
        return parseBatchResponse(response, chunk.size());
    }

    @Override
    public TranslationResult translatePost(String postId, String postText, String targetLanguage) throws IOException {
        return translateText(postText, null, targetLanguage);
    }

    private String executeRequest(
            String source,
            String target,
            JSONArray body
    ) throws IOException {
        String url = buildEndpointUrl(source, target);
        Map<String, String> headers = Collections.singletonMap("User-Agent", USER_AGENT);
        try {
            return batchPoster.post(url, headers, body);
        } catch (TranslationHttp.HttpStatusException exception) {
            if (exception.statusCode == 400 && source != null) {
                return executeRequest(null, target, body);
            }
            throw exception;
        }
    }

    static String bingLanguage(String languageTag) {
        if (languageTag == null || languageTag.trim().isEmpty()) return "";
        String primary = TranslatorConfig.primaryLanguage(languageTag);
        if (primary.isEmpty()) return "";
        Locale locale = Locale.forLanguageTag(languageTag.trim().replace('_', '-'));
        String country = locale.getCountry();
        String script = locale.getScript();
        if ("zh".equals(primary)) {
            boolean traditional = "Hant".equalsIgnoreCase(script)
                    || (script.isEmpty() && ("TW".equalsIgnoreCase(country)
                    || "HK".equalsIgnoreCase(country)
                    || "MO".equalsIgnoreCase(country)));
            return traditional ? "zh-Hant" : "zh-Hans";
        }
        if ("pt".equals(primary)) {
            return "PT".equalsIgnoreCase(country) ? "pt-pt" : "pt";
        }
        if ("no".equals(primary) || "nb".equals(primary) || "nn".equals(primary)) {
            return "nb";
        }
        if ("tl".equals(primary) || "fil".equals(primary)) {
            return "fil";
        }
        if ("fr".equals(primary) && "CA".equalsIgnoreCase(country)) {
            return "fr-ca";
        }
        if ("sr".equals(primary)) {
            return "Latn".equalsIgnoreCase(script) ? "sr-Latn" : "sr-Cyrl";
        }
        if ("ku".equals(primary)) {
            return "kmr";
        }
        if ("ckb".equals(primary)) {
            return "ku";
        }
        if ("mn".equals(primary)) {
            return "mn-Cyrl";
        }
        return primary;
    }

    static String bingSource(String sourceHint) {
        if (sourceHint == null || sourceHint.trim().isEmpty()) return null;
        String mapped = bingLanguage(sourceHint);
        return mapped.isEmpty() ? null : mapped;
    }

    static String buildEndpointUrl(String sourceCode, String targetCode) throws IOException {
        StringBuilder url = new StringBuilder(TRANSLATE_ENDPOINT)
                .append("?to=")
                .append(URLEncoder.encode(targetCode, StandardCharsets.UTF_8.name()));
        if (sourceCode != null && !sourceCode.isEmpty()) {
            url.append("&from=").append(URLEncoder.encode(sourceCode, StandardCharsets.UTF_8.name()));
        }
        return url.toString();
    }

    static JSONArray buildRequestBody(List<String> texts) {
        JSONArray array = new JSONArray();
        for (String item : texts) {
            array.put(item == null ? "" : item);
        }
        return array;
    }

    static List<TranslationResult> parseBatchResponse(String response, int expectedCount) throws IOException {
        if (response == null || !response.trim().startsWith("[")) {
            throw new IOException("Malformed Bing response");
        }
        try {
            JSONArray items = new JSONArray(response);
            if (items.length() < expectedCount) {
                throw new IOException("Bing returned no translation");
            }
            List<TranslationResult> results = new ArrayList<>(expectedCount);
            for (int index = 0; index < expectedCount; index++) {
                JSONObject item = items.optJSONObject(index);
                if (item == null) {
                    throw new IOException("Bing returned no translation");
                }
                JSONArray translations = item.optJSONArray("translations");
                JSONObject first = translations == null ? null : translations.optJSONObject(0);
                String translatedText = TranslationHttp.optNonNullString(first, "text", "");
                if (translatedText.isEmpty()) {
                    throw new IOException("Bing returned no translation");
                }
                JSONObject detected = item.optJSONObject("detectedLanguage");
                String detectedLanguage = TranslationHttp.optNonNullString(detected, "language");
                results.add(new TranslationResult(
                        translatedText,
                        TranslatorConfig.normalizeLanguage(detectedLanguage)
                ));
            }
            return results;
        } catch (JSONException exception) {
            throw new IOException("Malformed Bing response", exception);
        }
    }
}
