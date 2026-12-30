package app.morphe.extension.newx.translation;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import app.morphe.extension.newx.translation.TranslatorConfig.CustomProvider;
import app.morphe.extension.newx.translation.TranslatorConfig.CustomType;

public final class LingvaProvider implements TranslationProvider {
    public static final String DEFAULT_URL = "https://lingva.ml";
    static final List<String> BUILT_IN_MIRRORS = Collections.unmodifiableList(Arrays.asList(
            DEFAULT_URL,
            "https://lingva.lunar.icu",
            "https://lingva.thedaviddelta.com",
            "https://translate.plausibility.cloud"
    ));
    static final String MIRRORS_DOWN_MESSAGE =
            "Public Lingva instances are currently blocked or down; add a self-hosted Lingva URL in Translator settings";
    private static final String USER_AGENT =
            "Mozilla/5.0 (Linux; Android 15; Pixel 9 Pro) AppleWebKit/537.36 "
                    + "(KHTML, like Gecko) Chrome/134.0.0.0 Mobile Safari/537.36";
    private static final String ACCEPT = "application/json";
    private static final int MAX_CHUNK_CODE_POINTS = 1_500;

    @FunctionalInterface
    interface GetExecutor {
        String get(String url, Map<String, String> headers) throws IOException;
    }

    private final String id;
    private final String displayName;
    private final String baseUrl;
    private final String apiKey;
    private final boolean isBuiltInMirrorChain;
    private final GetExecutor getExecutor;

    public LingvaProvider() {
        this((GetExecutor) TranslationHttp::get);
    }

    LingvaProvider(GetExecutor getExecutor) {
        this.id = TranslatorConfig.LINGVA_ID;
        this.displayName = "Lingva";
        this.baseUrl = DEFAULT_URL;
        this.apiKey = "";
        this.isBuiltInMirrorChain = true;
        this.getExecutor = getExecutor;
    }

    public LingvaProvider(CustomProvider provider) {
        this(provider, TranslationHttp::get);
    }

    LingvaProvider(CustomProvider provider, GetExecutor getExecutor) {
        this.id = provider.id;
        this.displayName = provider.name;
        this.baseUrl = TranslatorConfig.normalizeCustomUrl(CustomType.LINGVA, provider.url);
        this.apiKey = provider.apiKey == null ? "" : provider.apiKey;
        this.isBuiltInMirrorChain = false;
        this.getExecutor = getExecutor;
    }

    @Override
    public String id() {
        return id;
    }

    @Override
    public String displayName() {
        return displayName;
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
        if (text == null || text.isEmpty()) {
            return new TranslationResult("", TranslatorConfig.normalizeLanguage(sourceHint));
        }
        SegmentedText segmented = splitIntoChunks(text);
        StringBuilder translated = new StringBuilder();
        String detectedSource = null;
        translated.append(segmented.prefix);
        Map<String, String> headers = buildHeaders();
        for (TranslationChunk chunk : segmented.chunks) {
            if (chunk.text.trim().isEmpty()) {
                translated.append(chunk.text).append(chunk.separator);
                continue;
            }
            TranslationResult result = translateChunk(chunk.text, sourceHint, targetLanguage, headers);
            translated.append(result.text);
            translated.append(chunk.separator);
            if (detectedSource == null && result.sourceLanguage != null) {
                detectedSource = result.sourceLanguage;
            }
        }
        translated.append(segmented.suffix);
        return new TranslationResult(translated.toString(), detectedSource);
    }

    private TranslationResult translateChunk(
            String chunkText,
            String sourceHint,
            String targetLanguage,
            Map<String, String> headers
    ) throws IOException {
        if (!isBuiltInMirrorChain) {
            String url = buildEndpointUrl(baseUrl, sourceHint, targetLanguage, chunkText);
            return parseResponse(getExecutor.get(url, headers));
        }
        IOException lastFailure = null;
        for (String mirror : BUILT_IN_MIRRORS) {
            try {
                String url = buildEndpointUrl(mirror, sourceHint, targetLanguage, chunkText);
                return parseResponse(getExecutor.get(url, headers));
            } catch (IOException failure) {
                lastFailure = failure;
            }
        }
        throw new IOException(MIRRORS_DOWN_MESSAGE, lastFailure);
    }

    @Override
    public TranslationResult translatePost(String postId, String postText, String targetLanguage) throws IOException {
        return translateText(postText, null, targetLanguage);
    }

    Map<String, String> buildHeaders() {
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("User-Agent", USER_AGENT);
        headers.put("Accept", ACCEPT);
        if (apiKey != null && !apiKey.isEmpty()) {
            headers.put("Authorization", "Bearer " + apiKey);
        }
        return Collections.unmodifiableMap(headers);
    }

    static String lingvaLanguage(String languageTag) {
        if (languageTag == null || languageTag.trim().isEmpty()) return "auto";
        String primary = TranslatorConfig.primaryLanguage(languageTag);
        if (primary.isEmpty()) return "auto";
        if ("zh".equals(primary)) {
            Locale locale = Locale.forLanguageTag(languageTag.trim().replace('_', '-'));
            String country = locale.getCountry();
            String script = locale.getScript();
            boolean traditional = "Hant".equalsIgnoreCase(script)
                    || (script.isEmpty() && ("TW".equalsIgnoreCase(country)
                    || "HK".equalsIgnoreCase(country)
                    || "MO".equalsIgnoreCase(country)));
            return traditional ? "zh_HANT" : "zh";
        }
        return primary;
    }

    static String encodePathSegment(String segment) throws IOException {
        return URLEncoder.encode(segment == null ? "" : segment, StandardCharsets.UTF_8.name())
                .replace("+", "%20");
    }

    static String buildEndpointUrl(
            String baseUrl,
            String sourceHint,
            String targetLanguage,
            String text
    ) throws IOException {
        String normalizedBase = TranslatorConfig.normalizeCustomUrl(CustomType.LINGVA, baseUrl);
        String source = (sourceHint == null || sourceHint.trim().isEmpty())
                ? "auto"
                : lingvaLanguage(sourceHint);
        String target = lingvaLanguage(targetLanguage);
        if ("auto".equals(target)) {
            target = targetLanguage == null || targetLanguage.trim().isEmpty() ? "en" : targetLanguage.trim();
        }
        return normalizedBase + "/api/v1/"
                + encodePathSegment(source) + "/"
                + encodePathSegment(target) + "/"
                + encodePathSegment(text);
    }

    TranslationResult parseResponse(String response) throws IOException {
        if (response == null || !response.trim().startsWith("{")) {
            throw new IOException("Malformed " + displayName + " response");
        }
        try {
            JSONObject json = new JSONObject(response);
            String translation = TranslationHttp.optNonNullString(json, "translation", "");
            if (translation.isEmpty()) {
                String error = TranslationHttp.optNonNullString(json, "error", "");
                if (!error.isEmpty()) {
                    throw new IOException(displayName + " error: " + error);
                }
                throw new IOException(displayName + " returned no translation");
            }
            JSONObject info = json.optJSONObject("info");
            String detected = TranslationHttp.optNonNullString(info, "detectedSource");
            return new TranslationResult(translation, TranslatorConfig.normalizeLanguage(detected));
        } catch (JSONException exception) {
            throw new IOException("Malformed " + displayName + " response", exception);
        }
    }

    static List<String> splitChunkTextsForTest(String text) {
        SegmentedText segmented = splitIntoChunks(text);
        List<String> result = new ArrayList<>(segmented.chunks.size());
        for (TranslationChunk chunk : segmented.chunks) {
            result.add(chunk.text);
        }
        return result;
    }

    private static SegmentedText splitIntoChunks(String text) {
        int contentStart = 0;
        while (contentStart < text.length()) {
            int codePoint = text.codePointAt(contentStart);
            if (!Character.isWhitespace(codePoint)) break;
            contentStart += Character.charCount(codePoint);
        }

        int contentEnd = text.length();
        while (contentEnd > contentStart) {
            int codePoint = text.codePointBefore(contentEnd);
            if (!Character.isWhitespace(codePoint)) break;
            contentEnd -= Character.charCount(codePoint);
        }

        String prefix = text.substring(0, contentStart);
        String suffix = text.substring(contentEnd);
        List<TranslationChunk> chunks = new ArrayList<>();
        int start = contentStart;
        while (start < contentEnd) {
            int remainingCodePoints = text.codePointCount(start, contentEnd);
            if (remainingCodePoints <= MAX_CHUNK_CODE_POINTS) {
                chunks.add(new TranslationChunk(text.substring(start, contentEnd), ""));
                break;
            }

            int limit = text.offsetByCodePoints(start, MAX_CHUNK_CODE_POINTS);
            if (limit > contentEnd) limit = contentEnd;
            int split = findSentenceBoundary(text, start, limit);
            if (split <= start) split = findWhitespaceBoundary(text, start, limit);
            if (split <= start) split = limit;

            int separatorEnd = split;
            while (separatorEnd < contentEnd && Character.isWhitespace(text.charAt(separatorEnd))) {
                separatorEnd++;
            }
            chunks.add(new TranslationChunk(
                    text.substring(start, split),
                    text.substring(split, separatorEnd)
            ));
            start = separatorEnd;
        }
        return new SegmentedText(prefix, chunks, suffix);
    }

    private static int findSentenceBoundary(String text, int start, int limit) {
        for (int index = limit - 1; index > start; index--) {
            char character = text.charAt(index);
            if (character == '\u3002' || character == '\uFF01' || character == '\uFF1F') {
                return index + 1;
            }
            if (character == '\n') {
                return index;
            }
            if ((character == '.' || character == '!' || character == '?')
                    && index + 1 < text.length()
                    && Character.isWhitespace(text.charAt(index + 1))) {
                return index + 1;
            }
        }
        return -1;
    }

    private static int findWhitespaceBoundary(String text, int start, int limit) {
        for (int index = limit - 1; index > start; index--) {
            if (Character.isWhitespace(text.charAt(index))) return index;
        }
        return -1;
    }

    private static final class SegmentedText {
        final String prefix;
        final List<TranslationChunk> chunks;
        final String suffix;

        SegmentedText(String prefix, List<TranslationChunk> chunks, String suffix) {
            this.prefix = prefix;
            this.chunks = chunks;
            this.suffix = suffix;
        }
    }

    private static final class TranslationChunk {
        final String text;
        final String separator;

        TranslationChunk(String text, String separator) {
            this.text = text;
            this.separator = separator;
        }
    }
}
