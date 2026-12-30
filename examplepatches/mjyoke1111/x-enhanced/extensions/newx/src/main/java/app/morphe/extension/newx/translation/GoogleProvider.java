package app.morphe.extension.newx.translation;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class GoogleProvider implements TranslationProvider {
    static final int MAX_BATCH_ITEMS = 8;
    static final int MAX_BATCH_CODE_POINTS = 1_200;
    static final int DICT_MAX_BATCH_ITEMS = 12;
    static final int DICT_MAX_BATCH_CODE_POINTS = 2_400;
    static final String BATCH_SENTINEL_PREFIX = "<<<";
    static final String BATCH_SENTINEL_SUFFIX = ">>>";

    static final List<String> DICT_ENDPOINTS = Collections.unmodifiableList(Arrays.asList(
            "https://clients5.google.com/translate_a/t?client=dict-chrome-ex",
            "https://translate.googleapis.com/translate_a/t?client=dict-chrome-ex",
            "https://translate.google.com/translate_a/t?client=dict-chrome-ex"
    ));
    private static final String DICT_USER_AGENT =
            "Mozilla/5.0 (Linux; Android 15; Pixel 9 Pro) AppleWebKit/537.36 "
                    + "(KHTML, like Gecko) Chrome/134.0.0.0 Mobile Safari/537.36";
    private static final String DICT_ACCEPT = "application/json, */*";

    private static final String TRANSLATE_ENDPOINT =
            "https://translate.googleapis.com/translate_a/single";
    // Same request headers as the legacy Twitter GTranslate provider.
    private static final String USER_AGENT =
            "Mozilla/5.0 (X11; Ubuntu; Linux i686; rv:56.0) Gecko/20100101 Firefox/56.0";
    private static final String ACCEPT =
            "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8";
    private static final int MAX_TRANSLATION_CHUNK_CODE_POINTS = 1_500;
    private static final int MAX_INDIVIDUAL_REPAIRS = 4;
    private static final int MAX_PARALLEL_REPAIRS = 3;
    private static final int BATCH_BASE_START = 901001;
    private static final int BATCH_BASE_STEP = 100;
    private static final Pattern BATCH_SENTINEL_PATTERN =
            Pattern.compile("<<<\\s*(\\d+)\\s*>>>");
    private static final Semaphore CONCURRENCY_LIMIT = new Semaphore(4);
    private static volatile int preferredHostIndex;
    private static final AtomicLong REPAIR_THREAD_ID = new AtomicLong();
    private static final ThreadPoolExecutor REPAIR_EXECUTOR = createRepairExecutor();

    private static ThreadPoolExecutor createRepairExecutor() {
        ThreadPoolExecutor executor = new ThreadPoolExecutor(
                MAX_PARALLEL_REPAIRS,
                MAX_PARALLEL_REPAIRS,
                30L,
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(),
                runnable -> {
                    Thread thread = new Thread(
                            runnable,
                            "Piko-Google-Repair-" + REPAIR_THREAD_ID.incrementAndGet()
                    );
                    thread.setDaemon(true);
                    return thread;
                }
        );
        executor.allowCoreThreadTimeOut(true);
        return executor;
    }

    @FunctionalInterface
    interface RequestExecutor {
        String postForm(String url, Map<String, String> headers, Map<String, String> form) throws IOException;
    }

    @FunctionalInterface
    interface MultiFormExecutor {
        String postFormPairs(
                String url,
                Map<String, String> headers,
                List<Map.Entry<String, String>> formFields
        ) throws IOException;
    }

    private final MultiFormExecutor multiFormExecutor;
    private final RequestExecutor requestExecutor;

    public GoogleProvider() {
        this(TranslationHttp::postFormPairs, TranslationHttp::postForm);
    }

    GoogleProvider(RequestExecutor requestExecutor) {
        this(null, requestExecutor);
    }

    GoogleProvider(MultiFormExecutor multiFormExecutor, RequestExecutor legacyExecutor) {
        this.multiFormExecutor = multiFormExecutor;
        this.requestExecutor = legacyExecutor;
    }

    static int preferredHostIndexForTest() {
        return preferredHostIndex;
    }

    static void resetPreferredHostForTest() {
        preferredHostIndex = 0;
    }

    @Override
    public String id() {
        return TranslatorConfig.GOOGLE_ID;
    }

    @Override
    public String displayName() {
        return "Google";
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
        return "https://clients5.google.com/generate_204";
    }

    @Override
    public List<TranslationResult> translateBatch(
            List<String> texts,
            String sourceHint,
            String targetLanguage
    ) throws IOException {
        if (googleTarget(targetLanguage).isEmpty()) {
            throw new IOException("Unsupported Google target language: " + targetLanguage);
        }
        if (texts == null || texts.isEmpty()) {
            return Collections.emptyList();
        }
        if (texts.size() == 1) {
            String single = texts.get(0);
            return Collections.singletonList(
                    translateText(single == null ? "" : single, sourceHint, targetLanguage)
            );
        }
        if (multiFormExecutor != null) {
            return translateBatchDictWithFallback(texts, sourceHint, targetLanguage);
        }
        return translateBatchLegacy(texts, sourceHint, targetLanguage);
    }

    private List<TranslationResult> translateBatchDictWithFallback(
            List<String> texts,
            String sourceHint,
            String targetLanguage
    ) throws IOException {
        TranslationResult[] results = new TranslationResult[texts.size()];
        List<Integer> batchIndices = new ArrayList<>(DICT_MAX_BATCH_ITEMS);
        List<String> batchItems = new ArrayList<>(DICT_MAX_BATCH_ITEMS);
        int batchCodePoints = 0;

        for (int index = 0; index < texts.size(); index++) {
            String item = texts.get(index);
            if (item == null || item.trim().isEmpty()) {
                results[index] = new TranslationResult(item == null ? "" : item, null);
                continue;
            }
            int codePoints = item.codePointCount(0, item.length());
            if (codePoints > DICT_MAX_BATCH_CODE_POINTS) {
                flushDictBatch(batchIndices, batchItems, sourceHint, targetLanguage, results);
                batchCodePoints = 0;
                results[index] = translateText(item, sourceHint, targetLanguage);
                continue;
            }
            if (!batchIndices.isEmpty()
                    && (batchIndices.size() >= DICT_MAX_BATCH_ITEMS
                    || batchCodePoints + codePoints > DICT_MAX_BATCH_CODE_POINTS)) {
                flushDictBatch(batchIndices, batchItems, sourceHint, targetLanguage, results);
                batchCodePoints = 0;
            }
            batchIndices.add(index);
            batchItems.add(item);
            batchCodePoints += codePoints;
        }
        flushDictBatch(batchIndices, batchItems, sourceHint, targetLanguage, results);
        return new ArrayList<>(Arrays.asList(results));
    }

    private void flushDictBatch(
            List<Integer> batchIndices,
            List<String> batchItems,
            String sourceHint,
            String targetLanguage,
            TranslationResult[] results
    ) throws IOException {
        if (batchIndices.isEmpty()) return;
        try {
            if (batchItems.size() == 1) {
                results[batchIndices.get(0)] = translateText(batchItems.get(0), sourceHint, targetLanguage);
                return;
            }
            List<TranslationResult> translated;
            try {
                // Multi-q /translate_a/t requires sl=auto (explicit sl returns ["",""]).
                translated = requestDict(batchItems, "auto", targetLanguage);
            } catch (IOException dictFailure) {
                if (requestExecutor == null || Thread.currentThread().isInterrupted()) {
                    throw dictFailure;
                }
                translated = translateBatchLegacy(new ArrayList<>(batchItems), sourceHint, targetLanguage);
            }
            for (int i = 0; i < batchIndices.size(); i++) {
                results[batchIndices.get(i)] = translated.get(i);
            }
        } finally {
            batchIndices.clear();
            batchItems.clear();
        }
    }

    private List<TranslationResult> translateBatchLegacy(
            List<String> texts,
            String sourceHint,
            String targetLanguage
    ) throws IOException {
        TranslationResult[] results = new TranslationResult[texts.size()];
        boolean groupByScript = "auto".equals(googleSource(sourceHint));
        Map<String, BatchBucket> buckets = new LinkedHashMap<>();

        for (int index = 0; index < texts.size(); index++) {
            String item = texts.get(index);
            if (item == null || item.trim().isEmpty()) {
                results[index] = new TranslationResult(item == null ? "" : item, null);
                continue;
            }
            int codePoints = item.codePointCount(0, item.length());
            if (codePoints > MAX_BATCH_CODE_POINTS) {
                flushAllBuckets(buckets, sourceHint, targetLanguage, results);
                results[index] = translateTextLegacy(item, sourceHint, targetLanguage);
                continue;
            }
            String bucketKey = groupByScript ? dominantScriptBucket(item) : "EXPLICIT";
            BatchBucket bucket = buckets.computeIfAbsent(bucketKey, ignored -> new BatchBucket());
            if (!bucket.indices.isEmpty()
                    && (bucket.indices.size() >= MAX_BATCH_ITEMS
                    || bucket.codePoints + codePoints > MAX_BATCH_CODE_POINTS)) {
                flushBucket(bucket, sourceHint, targetLanguage, results);
            }
            bucket.indices.add(index);
            bucket.texts.add(item);
            bucket.codePoints += codePoints;
        }

        flushAllBuckets(buckets, sourceHint, targetLanguage, results);

        return new ArrayList<>(Arrays.asList(results));
    }

    private void flushAllBuckets(
            Map<String, BatchBucket> buckets,
            String sourceHint,
            String targetLanguage,
            TranslationResult[] results
    ) throws IOException {
        for (BatchBucket bucket : buckets.values()) {
            flushBucket(bucket, sourceHint, targetLanguage, results);
        }
    }

    private void flushBucket(
            BatchBucket bucket,
            String sourceHint,
            String targetLanguage,
            TranslationResult[] results
    ) throws IOException {
        if (bucket.indices.isEmpty()) return;
        translateSubBatch(bucket.indices, bucket.texts, sourceHint, targetLanguage, results);
        bucket.indices.clear();
        bucket.texts.clear();
        bucket.codePoints = 0;
    }

    /**
     * Groups unhinted {@code sl=auto} Google batches by dominant script (distinguishing Japanese
     * kana from pure-Han Chinese) so one script never forces Google's auto-detector to apply the
     * wrong translation model across unrelated posts in the same batch.
     */
    static String dominantScriptBucket(String text) {
        Map<Character.UnicodeScript, Integer> counts = new LinkedHashMap<>();
        for (int index = 0; index < text.length(); ) {
            int skipEnd = TranslatorConfig.nonContentTokenEnd(text, index);
            if (skipEnd > index) {
                index = skipEnd;
                continue;
            }
            int codePoint = text.codePointAt(index);
            index += Character.charCount(codePoint);
            if (!Character.isLetter(codePoint)) continue;
            Character.UnicodeScript script = Character.UnicodeScript.of(codePoint);
            if (script == Character.UnicodeScript.COMMON
                    || script == Character.UnicodeScript.INHERITED
                    || script == Character.UnicodeScript.UNKNOWN) {
                continue;
            }
            if (script == Character.UnicodeScript.HIRAGANA
                    || script == Character.UnicodeScript.KATAKANA) {
                return "JA_KANA";
            }
            counts.put(script, counts.getOrDefault(script, 0) + 1);
        }
        Character.UnicodeScript best = null;
        int bestCount = 0;
        for (Map.Entry<Character.UnicodeScript, Integer> entry : counts.entrySet()) {
            if (entry.getValue() > bestCount) {
                bestCount = entry.getValue();
                best = entry.getKey();
            }
        }
        return best == null ? "OTHER" : best.name();
    }

    private static final class BatchBucket {
        final List<Integer> indices = new ArrayList<>(MAX_BATCH_ITEMS);
        final List<String> texts = new ArrayList<>(MAX_BATCH_ITEMS);
        int codePoints;
    }

    private void translateSubBatch(
            List<Integer> indices,
            List<String> items,
            String sourceHint,
            String targetLanguage,
            TranslationResult[] results
    ) throws IOException {
        int count = items.size();
        if (count == 1) {
            results[indices.get(0)] = translateTextLegacy(items.get(0), sourceHint, targetLanguage);
            return;
        }

        int base = chooseBatchBase(items);
        StringBuilder payload = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) payload.append("\n\n");
            payload.append(BATCH_SENTINEL_PREFIX)
                    .append(base + i)
                    .append(BATCH_SENTINEL_SUFFIX)
                    .append('\n')
                    .append(items.get(i));
        }

        ParsedResponse parsed = requestChunkDetailed(
                payload.toString(),
                targetLanguage,
                googleSource(sourceHint)
        );
        List<String> pieces = extractSentinelPieces(parsed.joinedTranslation(), base, count);
        if (pieces == null) {
            for (int i = 0; i < count; i++) {
                results[indices.get(i)] = translateTextLegacy(items.get(i), sourceHint, targetLanguage);
            }
            return;
        }

        boolean rateLimited = false;
        for (int i = 0; i < count; i++) {
            String piece = pieces.get(i);
            if (!rateLimited && containsUntranslatedForeignScript(piece, targetLanguage)) {
                try {
                    TranslationResult repaired = translateTextLegacy(items.get(i), sourceHint, targetLanguage);
                    String itemSource = repaired.sourceLanguage != null
                            ? repaired.sourceLanguage
                            : parsed.sourceLanguage;
                    results[indices.get(i)] = new TranslationResult(repaired.text, itemSource);
                    continue;
                } catch (TranslationHttp.HttpStatusException statusException) {
                    if (statusException.statusCode == 429) {
                        rateLimited = true;
                    }
                } catch (IOException ignored) {
                    // Preserve the valid batch piece if repairing a single item fails transiently.
                }
            }
            results[indices.get(i)] = new TranslationResult(piece, parsed.sourceLanguage);
        }
    }

    static int chooseBatchBase(List<String> items) {
        int base = BATCH_BASE_START;
        while (anyItemContainsToken(items, base)) {
            base += BATCH_BASE_STEP;
        }
        return base;
    }

    private static boolean anyItemContainsToken(List<String> items, int base) {
        int count = items.size();
        for (int i = 0; i < count; i++) {
            String token = String.valueOf(base + i);
            for (String item : items) {
                if (item != null && item.contains(token)) {
                    return true;
                }
            }
        }
        return false;
    }

    static List<String> extractSentinelPieces(String joined, int base, int count) {
        if (joined == null || joined.isEmpty() || count <= 0) return null;
        Matcher matcher = BATCH_SENTINEL_PATTERN.matcher(joined);
        List<SentinelMatch> matches = new ArrayList<>(count);
        while (matcher.find()) {
            matches.add(new SentinelMatch(matcher.start(), matcher.end(), matcher.group(1)));
            if (matches.size() > count) {
                return null;
            }
        }
        if (matches.size() != count) {
            return null;
        }
        if (!joined.substring(0, matches.get(0).start).trim().isEmpty()) {
            return null;
        }
        List<String> pieces = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            SentinelMatch match = matches.get(i);
            if (!String.valueOf(base + i).equals(match.id)) {
                return null;
            }
            int pieceStart = match.end;
            int pieceEnd = (i + 1 < count) ? matches.get(i + 1).start : joined.length();
            String piece = joined.substring(pieceStart, pieceEnd).trim();
            if (piece.isEmpty()) {
                return null;
            }
            pieces.add(piece);
        }
        return pieces;
    }

    @Override
    public TranslationResult translateText(
            String text,
            String sourceHint,
            String targetLanguage
    ) throws IOException {
        return translateTextInternal(text, sourceHint, targetLanguage, multiFormExecutor != null);
    }

    private TranslationResult translateTextLegacy(
            String text,
            String sourceHint,
            String targetLanguage
    ) throws IOException {
        return translateTextInternal(text, sourceHint, targetLanguage, false);
    }

    private TranslationResult translateTextInternal(
            String text,
            String sourceHint,
            String targetLanguage,
            boolean tryDictFirst
    ) throws IOException {
        if (googleTarget(targetLanguage).isEmpty()) {
            throw new IOException("Unsupported Google target language: " + targetLanguage);
        }
        SegmentedText segmented = splitIntoChunks(text == null ? "" : text);
        StringBuilder translated = new StringBuilder();
        String detectedSource = null;
        translated.append(segmented.prefix);
        for (TranslationChunk chunk : segmented.chunks) {
            if (chunk.text.trim().isEmpty()) {
                translated.append(chunk.text).append(chunk.separator);
                continue;
            }
            TranslationResult result = translateChunk(chunk.text, targetLanguage, sourceHint, tryDictFirst);
            translated.append(result.text);
            translated.append(chunk.separator);
            if (detectedSource == null && result.sourceLanguage != null) {
                detectedSource = result.sourceLanguage;
            }
        }
        translated.append(segmented.suffix);
        return new TranslationResult(translated.toString(), detectedSource);
    }

    @Override
    public TranslationResult translatePost(String postId, String postText, String targetLanguage) throws IOException {
        return translateText(postText, null, targetLanguage);
    }

    private TranslationResult translateChunk(
            String text,
            String targetLanguage,
            String sourceLanguageHint,
            boolean tryDictFirst
    ) throws IOException {
        String sourceLanguage = googleSource(sourceLanguageHint);
        if (tryDictFirst && multiFormExecutor != null) {
            try {
                List<TranslationResult> dictResults = requestDict(
                        Collections.singletonList(text),
                        sourceLanguage,
                        targetLanguage
                );
                return dictResults.get(0);
            } catch (IOException dictFailure) {
                if (requestExecutor == null || Thread.currentThread().isInterrupted()) {
                    throw dictFailure;
                }
            }
        }
        ParsedResponse parsed = requestChunkDetailed(text, targetLanguage, sourceLanguage);
        return repairMissedLines(text, parsed, targetLanguage, sourceLanguageHint);
    }

    static String googleLanguage(String languageTag) {
        if (languageTag == null) return "";
        String trimmed = languageTag.trim();
        if (trimmed.isEmpty()) return "";
        if ("auto".equalsIgnoreCase(trimmed)) return "auto";
        String primary = TranslatorConfig.primaryLanguage(trimmed);
        if (primary.isEmpty()) return "";
        Locale locale = Locale.forLanguageTag(trimmed.replace('_', '-'));
        String country = locale.getCountry();
        String script = locale.getScript();
        if ("zh".equals(primary)) {
            boolean traditional = "Hant".equalsIgnoreCase(script)
                    || (script.isEmpty() && ("TW".equalsIgnoreCase(country)
                    || "HK".equalsIgnoreCase(country)
                    || "MO".equalsIgnoreCase(country)));
            return traditional ? "zh-TW" : "zh-CN";
        }
        if ("nb".equals(primary) || "nn".equals(primary)) {
            return "no";
        }
        if ("fil".equals(primary)) {
            return "tl";
        }
        return primary;
    }

    static String googleSource(String sourceHint) {
        if (sourceHint == null || sourceHint.trim().isEmpty()) return "auto";
        String mapped = googleLanguage(sourceHint);
        return mapped.isEmpty() ? "auto" : mapped;
    }

    static String googleTarget(String targetLanguage) {
        String mapped = googleLanguage(targetLanguage);
        if (mapped.isEmpty() || "auto".equals(mapped)) {
            return targetLanguage == null ? "" : targetLanguage.trim();
        }
        return mapped;
    }

    static String buildEndpointUrl(String sourceLanguage, String targetLanguage) throws IOException {
        String normalizedSource = googleSource(sourceLanguage);
        String normalizedTarget = googleTarget(targetLanguage);
        String encodedTarget = URLEncoder.encode(normalizedTarget, StandardCharsets.UTF_8.name());
        String encodedSource = URLEncoder.encode(normalizedSource, StandardCharsets.UTF_8.name());
        return TRANSLATE_ENDPOINT
                + "?client=gtx&sl=" + encodedSource
                + "&tl=" + encodedTarget
                + "&dj=1&dt=t";
    }

    static String buildDictEndpointUrl(
            String baseEndpoint,
            String sourceLanguage,
            String targetLanguage
    ) throws IOException {
        String normalizedSource = googleSource(sourceLanguage);
        String normalizedTarget = googleTarget(targetLanguage);
        String encodedTarget = URLEncoder.encode(normalizedTarget, StandardCharsets.UTF_8.name());
        String encodedSource = URLEncoder.encode(normalizedSource, StandardCharsets.UTF_8.name());
        return baseEndpoint
                + "&sl=" + encodedSource
                + "&tl=" + encodedTarget;
    }

    private List<TranslationResult> requestDict(
            List<String> texts,
            String sourceLanguage,
            String targetLanguage
    ) throws IOException {
        // Verified live: explicit sl=... on multi-q returns ["",""]; always pass sl=auto for batches.
        String effectiveSource = texts.size() > 1 ? "auto" : googleSource(sourceLanguage);
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("User-Agent", DICT_USER_AGENT);
        headers.put("Accept", DICT_ACCEPT);

        List<Map.Entry<String, String>> formFields = new ArrayList<>(texts.size());
        for (String item : texts) {
            formFields.add(new AbstractMap.SimpleImmutableEntry<>("q", item));
        }

        int hostCount = DICT_ENDPOINTS.size();
        int startIndex = preferredHostIndex;
        if (startIndex < 0 || startIndex >= hostCount) {
            startIndex = 0;
        }

        IOException lastFailure = null;
        for (int offset = 0; offset < hostCount; offset++) {
            int hostIndex = (startIndex + offset) % hostCount;
            String url = buildDictEndpointUrl(DICT_ENDPOINTS.get(hostIndex), effectiveSource, targetLanguage);
            try {
                String response = executeWithConcurrencyLimit(
                        () -> multiFormExecutor.postFormPairs(url, headers, formFields)
                );
                List<TranslationResult> parsed = parseDictResponse(response, texts.size(), effectiveSource);
                preferredHostIndex = hostIndex;
                return parsed;
            } catch (IOException failure) {
                lastFailure = failure;
                if (Thread.currentThread().isInterrupted()) {
                    throw failure;
                }
            }
        }
        throw lastFailure != null ? lastFailure : new IOException("Google Translate hosts failed");
    }

    static List<TranslationResult> parseDictResponse(
            String response,
            int expectedCount,
            String fallbackSource
    ) throws IOException {
        if (expectedCount <= 0) {
            return Collections.emptyList();
        }
        if (response == null || !response.trim().startsWith("[")) {
            throw new IOException("Malformed Google Translate response");
        }
        try {
            JSONArray items = new JSONArray(response);
            if (items.length() != expectedCount) {
                throw new IOException("Google Translate batch count mismatch");
            }
            String normalizedFallback = (fallbackSource == null
                    || fallbackSource.trim().isEmpty()
                    || "auto".equalsIgnoreCase(fallbackSource.trim()))
                    ? null
                    : TranslatorConfig.normalizeLanguage(fallbackSource);

            List<TranslationResult> results = new ArrayList<>(expectedCount);
            for (int index = 0; index < expectedCount; index++) {
                JSONArray pair = items.optJSONArray(index);
                String translated;
                String detectedSource = null;
                if (pair != null) {
                    translated = optNonNullArrayString(pair, 0);
                    String rawDetected = optNonNullArrayString(pair, 1);
                    if (rawDetected != null && !"auto".equalsIgnoreCase(rawDetected.trim())) {
                        detectedSource = TranslatorConfig.normalizeLanguage(rawDetected);
                    }
                } else {
                    translated = optNonNullArrayString(items, index);
                }
                if (translated == null || translated.isEmpty()) {
                    throw new IOException("Google Translate returned empty text");
                }
                if (detectedSource == null) {
                    detectedSource = normalizedFallback;
                }
                results.add(new TranslationResult(translated, detectedSource));
            }
            return results;
        } catch (IOException exception) {
            throw exception;
        } catch (JSONException exception) {
            throw new IOException("Malformed Google Translate response", exception);
        }
    }

    private static String optNonNullArrayString(JSONArray array, int index) {
        if (array == null || index < 0 || index >= array.length() || array.isNull(index)) {
            return null;
        }
        Object raw = array.opt(index);
        return raw instanceof String ? (String) raw : null;
    }

    private static String executeWithConcurrencyLimit(TranslationHttp.IoSupplier<String> call) throws IOException {
        try {
            CONCURRENCY_LIMIT.acquire();
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IOException("Google Translate request interrupted", interrupted);
        }
        try {
            return call.get();
        } finally {
            CONCURRENCY_LIMIT.release();
        }
    }

    private ParsedResponse requestChunkDetailed(
            String text,
            String targetLanguage,
            String sourceLanguage
    ) throws IOException {
        if (requestExecutor == null) {
            throw new IOException("Google Translate legacy executor is unavailable");
        }
        String url = buildEndpointUrl(sourceLanguage, targetLanguage);
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("User-Agent", USER_AGENT);
        headers.put("Accept", ACCEPT);
        String response = executeWithConcurrencyLimit(() -> requestExecutor.postForm(
                url,
                headers,
                Collections.singletonMap("q", text)
        ));
        return parseResponseDetailed(response);
    }

    static TranslationResult parseResponse(String response) throws IOException {
        ParsedResponse parsed = parseResponseDetailed(response);
        return new TranslationResult(parsed.joinedTranslation(), parsed.sourceLanguage);
    }

    static ParsedResponse parseResponseDetailed(String response) throws IOException {
        try {
            JSONObject json = new JSONObject(response);
            JSONArray sentences = json.optJSONArray("sentences");
            if (sentences == null) throw new IOException("Google Translate response has no sentences");

            List<SentenceSegment> segments = new ArrayList<>(sentences.length());
            int translatedLength = 0;
            for (int index = 0; index < sentences.length(); index++) {
                JSONObject sentence = sentences.optJSONObject(index);
                if (sentence == null) continue;
                String trans = TranslationHttp.optNonNullString(sentence, "trans", "");
                if (trans.isEmpty()) continue;
                String orig = TranslationHttp.optNonNullString(sentence, "orig", "");
                boolean untranslatable = sentence.optBoolean("has_untranslatable_chunk", false);
                segments.add(new SentenceSegment(orig, trans, untranslatable));
                translatedLength += trans.length();
            }
            if (translatedLength == 0) throw new IOException("Google Translate returned empty text");

            String source = TranslationHttp.optNonNullString(json, "src");
            return new ParsedResponse(segments, TranslatorConfig.normalizeLanguage(source));
        } catch (IOException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new IOException("Malformed Google Translate response", exception);
        }
    }

    /**
     * Google's `gtx` endpoint occasionally drops translation on bulleted, emoji-prefixed, or
     * mixed-script lines (`trans == orig`, often flagged `has_untranslatable_chunk`) even while
     * translating surrounding paragraphs. Detects verbatim untranslated lines, strips leading
     * bullet/emoji markers, and repairs them in one batched call (plus bounded per-line fallback).
     */
    private TranslationResult repairMissedLines(
            String chunkText,
            ParsedResponse parsed,
            String targetLanguage,
            String sourceLanguageHint
    ) {
        String detectedSource = parsed.sourceLanguage;
        boolean targetMatchesDetected = detectedSource != null
                && TranslatorConfig.sameTranslationLanguage(detectedSource, targetLanguage);
        if (targetMatchesDetected
                && !LanguageDetector.shouldAutoTranslateText(chunkText, targetLanguage, Collections.emptySet())) {
            return new TranslationResult(parsed.joinedTranslation(), detectedSource);
        }

        boolean anyTranslated = false;
        for (SentenceSegment segment : parsed.segments) {
            if (!segment.orig.isEmpty() && !segment.orig.trim().equals(segment.trans.trim())) {
                anyTranslated = true;
                break;
            }
        }

        List<String> pieces = new ArrayList<>();
        List<MissedLine> missed = new ArrayList<>();
        for (SentenceSegment segment : parsed.segments) {
            if (segment.orig.isEmpty()) {
                pieces.add(segment.trans);
                continue;
            }
            boolean verbatimSegment = segment.orig.trim().equals(segment.trans.trim());
            if (!verbatimSegment) {
                if (segment.orig.indexOf('\n') < 0 || segment.trans.indexOf('\n') < 0) {
                    pieces.add(segment.trans);
                    continue;
                }
                Set<String> origLines = new HashSet<>();
                for (String origLine : splitPreservingLines(segment.orig)) {
                    String trimmed = origLine.trim();
                    if (!trimmed.isEmpty()) origLines.add(trimmed);
                }
                for (String line : splitPreservingLines(segment.trans)) {
                    int pieceIndex = pieces.size();
                    pieces.add(line);
                    String trimmed = line.trim();
                    if (!trimmed.isEmpty() && origLines.contains(trimmed)) {
                        maybeQueueMissedLine(
                                pieceIndex,
                                line,
                                segment.hasUntranslatableChunk,
                                true,
                                targetLanguage,
                                missed
                        );
                    }
                }
                continue;
            }

            for (String line : splitPreservingLines(segment.trans)) {
                int pieceIndex = pieces.size();
                pieces.add(line);
                maybeQueueMissedLine(
                        pieceIndex,
                        line,
                        segment.hasUntranslatableChunk,
                        anyTranslated,
                        targetLanguage,
                        missed
                );
            }
        }

        if (missed.isEmpty()) {
            return new TranslationResult(parsed.joinedTranslation(), detectedSource);
        }

        StringBuilder sampleCores = new StringBuilder();
        for (MissedLine item : missed) {
            if (sampleCores.length() > 0) sampleCores.append('\n');
            sampleCores.append(item.affixes.core);
        }
        String repairSource = chooseRepairSource(
                detectedSource,
                sourceLanguageHint,
                targetLanguage,
                sampleCores.toString()
        );

        String[] repaired = new String[missed.size()];
        if (missed.size() > 1) {
            StringBuilder batchBuilder = new StringBuilder();
            for (int index = 0; index < missed.size(); index++) {
                if (index > 0) batchBuilder.append("\n\n");
                batchBuilder.append(missed.get(index).affixes.core);
            }
            try {
                ParsedResponse batchResponse = requestChunkDetailed(
                        batchBuilder.toString(),
                        targetLanguage,
                        repairSource
                );
                if (detectedSource == null && batchResponse.sourceLanguage != null) {
                    detectedSource = batchResponse.sourceLanguage;
                }
                List<String> parts = splitBatchRepairParts(batchResponse.joinedTranslation(), missed.size());
                if (parts != null) {
                    for (int index = 0; index < missed.size(); index++) {
                        String candidate = parts.get(index).trim();
                        MissedLine item = missed.get(index);
                        if (isAcceptedRepair(candidate, item.affixes.core, targetLanguage)) {
                            repaired[index] = candidate;
                        }
                    }
                }
            } catch (IOException ignored) {
                // Keep initial translation and fall through only if single-line repair is warranted.
                if (ignored instanceof TranslationHttp.HttpStatusException
                        && ((TranslationHttp.HttpStatusException) ignored).statusCode == 429) {
                    return new TranslationResult(parsed.joinedTranslation(), detectedSource);
                }
            }
        }

        List<Integer> remaining = new ArrayList<>(MAX_INDIVIDUAL_REPAIRS);
        for (int index = 0; index < missed.size() && remaining.size() < MAX_INDIVIDUAL_REPAIRS; index++) {
            if (repaired[index] == null) {
                remaining.add(index);
            }
        }

        if (remaining.size() == 1) {
            int index = remaining.get(0);
            MissedLine item = missed.get(index);
            try {
                ParsedResponse single = requestChunkDetailed(item.affixes.core, targetLanguage, repairSource);
                if (detectedSource == null && single.sourceLanguage != null) {
                    detectedSource = single.sourceLanguage;
                }
                String candidate = single.joinedTranslation().trim();
                if (!candidate.isEmpty() && !candidate.equalsIgnoreCase(item.affixes.core)) {
                    repaired[index] = candidate;
                }
            } catch (IOException ignored) {
                // Keep partial progress and already-translated paragraphs.
            }
        } else if (remaining.size() > 1) {
            detectedSource = repairMissedLinesParallel(
                    missed,
                    remaining,
                    repaired,
                    targetLanguage,
                    repairSource,
                    detectedSource
            );
        }

        for (int index = 0; index < missed.size(); index++) {
            if (repaired[index] == null) continue;
            MissedLine item = missed.get(index);
            pieces.set(item.pieceIndex, item.affixes.prefix + repaired[index] + item.affixes.suffix);
        }

        StringBuilder rebuilt = new StringBuilder();
        for (String piece : pieces) {
            rebuilt.append(piece);
        }
        return new TranslationResult(rebuilt.toString(), detectedSource);
    }

    private String repairMissedLinesParallel(
            List<MissedLine> missed,
            List<Integer> remaining,
            String[] repaired,
            String targetLanguage,
            String repairSource,
            String detectedSource
    ) {
        AtomicBoolean stopRequested = new AtomicBoolean(false);
        ExecutorCompletionService<RepairOutcome> completionService =
                new ExecutorCompletionService<>(REPAIR_EXECUTOR);
        List<Future<RepairOutcome>> futures = new ArrayList<>(remaining.size());

        for (int missedIndex : remaining) {
            MissedLine item = missed.get(missedIndex);
            futures.add(completionService.submit(() -> {
                if (stopRequested.get()) {
                    return null;
                }
                try {
                    ParsedResponse single = requestChunkDetailed(
                            item.affixes.core,
                            targetLanguage,
                            repairSource
                    );
                    String candidate = single.joinedTranslation().trim();
                    String accepted = (!candidate.isEmpty()
                            && !candidate.equalsIgnoreCase(item.affixes.core))
                            ? candidate
                            : null;
                    return new RepairOutcome(missedIndex, accepted, single.sourceLanguage, false);
                } catch (TranslationHttp.HttpStatusException statusException) {
                    if (statusException.statusCode == 429) {
                        stopRequested.set(true);
                        return new RepairOutcome(missedIndex, null, null, true);
                    }
                    return null;
                } catch (IOException ignored) {
                    return null;
                } finally {
                    // Clear interrupt state on the pooled daemon thread before reuse.
                    Thread.interrupted();
                }
            }));
        }

        String resolvedSource = detectedSource;
        try {
            for (int i = 0; i < futures.size(); i++) {
                Future<RepairOutcome> completed = completionService.take();
                RepairOutcome outcome;
                try {
                    outcome = completed.get();
                } catch (ExecutionException | CancellationException ignored) {
                    continue;
                }
                if (outcome == null) continue;
                if (resolvedSource == null && outcome.sourceLanguage != null) {
                    resolvedSource = outcome.sourceLanguage;
                }
                if (outcome.repairedText != null) {
                    repaired[outcome.missedIndex] = outcome.repairedText;
                }
                if (outcome.rateLimited) {
                    stopRequested.set(true);
                    cancelRemaining(futures);
                    break;
                }
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            stopRequested.set(true);
            cancelRemaining(futures);
        }
        return resolvedSource;
    }

    private static void cancelRemaining(List<Future<RepairOutcome>> futures) {
        for (Future<RepairOutcome> future : futures) {
            future.cancel(true);
        }
    }

    private static void maybeQueueMissedLine(
            int pieceIndex,
            String line,
            boolean hasUntranslatableChunk,
            boolean anyTranslatedInChunk,
            String targetLanguage,
            List<MissedLine> missed
    ) {
        LineAffixes affixes = peelLineAffixes(line);
        if (affixes.core.isEmpty()) return;
        if (needsLineRepair(affixes.core, targetLanguage, hasUntranslatableChunk, anyTranslatedInChunk)) {
            missed.add(new MissedLine(pieceIndex, affixes));
        }
    }

    private static boolean isAcceptedRepair(String candidate, String originalCore, String targetLanguage) {
        if (candidate == null || candidate.isEmpty()) return false;
        if (candidate.equalsIgnoreCase(originalCore)) return false;
        return !containsUntranslatedForeignScript(candidate, targetLanguage);
    }

    private static String chooseRepairSource(
            String detectedSource,
            String sourceLanguageHint,
            String targetLanguage,
            String missedText
    ) {
        if (isUsableRepairSource(detectedSource, targetLanguage, missedText)) {
            return googleSource(detectedSource);
        }
        if (isUsableRepairSource(sourceLanguageHint, targetLanguage, missedText)) {
            return googleSource(sourceLanguageHint);
        }
        return "auto";
    }

    private static boolean isUsableRepairSource(
            String candidate,
            String targetLanguage,
            String missedText
    ) {
        if (candidate == null || candidate.trim().isEmpty()) return false;
        if ("auto".equalsIgnoreCase(candidate.trim())) return false;
        if (TranslatorConfig.sameTranslationLanguage(candidate, targetLanguage)) return false;
        return !LanguageDetector.conflictsWithTextScript(candidate, missedText);
    }

    private static List<String> splitBatchRepairParts(String batchResponse, int expectedCount) {
        if (batchResponse == null) return null;
        String trimmed = batchResponse.trim();
        if (trimmed.isEmpty()) return null;
        List<String> paragraphParts = splitOnParagraphBreaks(trimmed);
        if (paragraphParts.size() == expectedCount) {
            return paragraphParts;
        }
        List<String> nonBlank = splitNonBlankLines(trimmed);
        return nonBlank.size() == expectedCount ? nonBlank : null;
    }

    private static List<String> splitOnParagraphBreaks(String text) {
        List<String> parts = new ArrayList<>();
        int len = text.length();
        int partStart = 0;
        for (int i = 0; i < len; ) {
            char c = text.charAt(i);
            if (c == '\r' || c == '\n') {
                int breakEnd = ArticleTranslator.paragraphBreakEnd(text, i);
                if (breakEnd > i) {
                    parts.add(text.substring(partStart, i));
                    partStart = breakEnd;
                    i = breakEnd;
                    continue;
                }
            }
            i++;
        }
        parts.add(text.substring(partStart));
        return parts;
    }

    private static List<String> splitNonBlankLines(String text) {
        List<String> nonBlank = new ArrayList<>();
        int len = text.length();
        int start = 0;
        while (start <= len) {
            int nl = text.indexOf('\n', start);
            int end = nl < 0 ? len : (nl > start && text.charAt(nl - 1) == '\r' ? nl - 1 : nl);
            String line = text.substring(start, end);
            if (!line.trim().isEmpty()) nonBlank.add(line);
            if (nl < 0) break;
            start = nl + 1;
        }
        return nonBlank;
    }

    static boolean needsLineRepair(
            String core,
            String targetLanguage,
            boolean hasUntranslatableChunk,
            boolean anyTranslatedInChunk
    ) {
        if (core == null || core.trim().isEmpty()) return false;
        if (containsUntranslatedForeignScript(core, targetLanguage)) return true;
        if (LanguageDetector.shouldAutoTranslateText(core, targetLanguage, Collections.emptySet())) return true;
        return hasUntranslatableChunk && anyTranslatedInChunk && countTranslatableLetters(core) >= 2;
    }

    static boolean containsUntranslatedForeignScript(String text, String targetLanguage) {
        if (text == null || text.trim().isEmpty() || targetLanguage == null) return false;
        Set<Character.UnicodeScript> targetScripts = TranslatorConfig.scriptsForLanguage(targetLanguage);
        if (targetScripts == null || targetScripts.isEmpty()) return false;
        int compactForeign = 0;
        int otherForeign = 0;
        for (int index = 0; index < text.length(); ) {
            int skipEnd = TranslatorConfig.nonContentTokenEnd(text, index);
            if (skipEnd > index) {
                index = skipEnd;
                continue;
            }
            int codePoint = text.codePointAt(index);
            index += Character.charCount(codePoint);
            if (!Character.isLetter(codePoint)) continue;
            Character.UnicodeScript script = Character.UnicodeScript.of(codePoint);
            if (script == Character.UnicodeScript.COMMON
                    || script == Character.UnicodeScript.INHERITED
                    || script == Character.UnicodeScript.UNKNOWN) {
                continue;
            }
            if (!targetScripts.contains(script)) {
                if (isCompactScript(script)) {
                    compactForeign++;
                } else {
                    otherForeign++;
                }
            }
        }
        return compactForeign >= 1 || otherForeign >= 2;
    }

    private static boolean isCompactScript(Character.UnicodeScript script) {
        return script == Character.UnicodeScript.HAN
                || script == Character.UnicodeScript.HIRAGANA
                || script == Character.UnicodeScript.KATAKANA
                || script == Character.UnicodeScript.HANGUL
                || script == Character.UnicodeScript.THAI
                || script == Character.UnicodeScript.LAO
                || script == Character.UnicodeScript.KHMER
                || script == Character.UnicodeScript.MYANMAR
                || script == Character.UnicodeScript.TIBETAN;
    }

    private static int countTranslatableLetters(String text) {
        int letters = 0;
        for (int index = 0; index < text.length(); ) {
            int skipEnd = TranslatorConfig.nonContentTokenEnd(text, index);
            if (skipEnd > index) {
                index = skipEnd;
                continue;
            }
            int codePoint = text.codePointAt(index);
            index += Character.charCount(codePoint);
            if (Character.isLetter(codePoint)) letters++;
        }
        return letters;
    }

    static List<String> splitPreservingLines(String text) {
        List<String> lines = new ArrayList<>();
        int start = 0;
        int length = text.length();
        for (int index = 0; index < length; index++) {
            if (text.charAt(index) == '\n') {
                lines.add(text.substring(start, index + 1));
                start = index + 1;
            }
        }
        if (start < length) {
            lines.add(text.substring(start));
        }
        return lines;
    }

    static LineAffixes peelLineAffixes(String line) {
        int end = line.length();
        while (end > 0) {
            int codePoint = line.codePointBefore(end);
            if (!Character.isWhitespace(codePoint)) break;
            end -= Character.charCount(codePoint);
        }

        int start = 0;
        while (start < end) {
            int previousStart = start;
            int codePoint = line.codePointAt(start);
            int charCount = Character.charCount(codePoint);
            if (Character.isWhitespace(codePoint)) {
                start += charCount;
                continue;
            }
            int keycapEnd = consumeKeycapSequence(line, start, end);
            if (keycapEnd > start) {
                start = keycapEnd;
                continue;
            }
            if (isDecorationBulletCodePoint(codePoint)) {
                start += charCount;
                continue;
            }
            if ((codePoint == '-' || codePoint == '*' || codePoint == '+' || codePoint == '>')
                    && start + charCount < end
                    && Character.isWhitespace(line.codePointAt(start + charCount))) {
                start += charCount;
                continue;
            }
            int numberedEnd = numberedListPrefixEnd(line, start, end);
            if (numberedEnd > start) {
                start = numberedEnd;
                continue;
            }
            if (start == previousStart) break;
        }
        return new LineAffixes(
                line.substring(0, start),
                line.substring(start, end),
                line.substring(end)
        );
    }

    private static int numberedListPrefixEnd(String s, int start, int end) {
        if (start >= end) return -1;
        char first = s.charAt(start);
        if (first >= '0' && first <= '9') {
            int digitsEnd = scanAsciiDigits(s, start, end, 3);
            if (digitsEnd >= end) return -1;
            char delim = s.charAt(digitsEnd);
            int afterDelim = digitsEnd + 1;
            if (delim == '\u3001' || delim == ')' || delim == '\uFF09') {
                return skipRegexSpaces(s, afterDelim, end);
            }
            if (delim == '.' || delim == ':') {
                int afterSpaces = skipRegexSpaces(s, afterDelim, end);
                return afterSpaces > afterDelim ? afterSpaces : -1;
            }
            return -1;
        }
        if (first == '(' || first == '\uFF08' || first == '[') {
            int dStart = start + 1;
            int digitsEnd = scanAsciiDigits(s, dStart, end, 3);
            if (digitsEnd == dStart || digitsEnd >= end) return -1;
            char close = s.charAt(digitsEnd);
            if (close == ')' || close == '\uFF09' || close == ']') {
                return skipRegexSpaces(s, digitsEnd + 1, end);
            }
        }
        return -1;
    }

    private static int scanAsciiDigits(String s, int start, int end, int maxDigits) {
        int pos = start;
        int limit = Math.min(end, start + maxDigits);
        while (pos < limit && s.charAt(pos) >= '0' && s.charAt(pos) <= '9') {
            pos++;
        }
        return pos;
    }

    private static int skipRegexSpaces(String s, int pos, int end) {
        while (pos < end && TranslatorConfig.isRegexSpace(s.charAt(pos))) {
            pos++;
        }
        return pos;
    }

    private static int consumeKeycapSequence(String text, int start, int end) {
        int cp = text.codePointAt(start);
        if (!((cp >= '0' && cp <= '9') || cp == '#' || cp == '*')) return start;
        int next = start + Character.charCount(cp);
        if (next < end && text.codePointAt(next) == 0xFE0F) {
            next += Character.charCount(0xFE0F);
        }
        if (next < end && text.codePointAt(next) == 0x20E3) {
            return next + Character.charCount(0x20E3);
        }
        return start;
    }

    private static boolean isDecorationBulletCodePoint(int codePoint) {
        int type = Character.getType(codePoint);
        return type == Character.OTHER_SYMBOL
                || type == Character.OTHER_NUMBER
                || type == Character.FORMAT
                || type == Character.NON_SPACING_MARK
                || type == Character.ENCLOSING_MARK
                || codePoint == '\u2022'
                || codePoint == '\u00B7'
                || codePoint == '\u2023'
                || codePoint == '\u2192'
                || codePoint == '\u21D2';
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
            if (remainingCodePoints <= MAX_TRANSLATION_CHUNK_CODE_POINTS) {
                chunks.add(new TranslationChunk(text.substring(start, contentEnd), ""));
                break;
            }

            int limit = text.offsetByCodePoints(start, MAX_TRANSLATION_CHUNK_CODE_POINTS);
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

    static int findSentenceBoundary(String text, int start, int limit) {
        for (int index = limit - 1; index > start; index--) {
            char character = text.charAt(index);
            if (character == '\u3002' || character == '\uFF01' || character == '\uFF1F') {
                return index + 1;
            }
            if (character == '\n') {
                return index;
            }
            if ((character == '.' || character == '!' || character == '?') &&
                    index + 1 < text.length() && Character.isWhitespace(text.charAt(index + 1))) {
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

    static final class SentenceSegment {
        final String orig;
        final String trans;
        final boolean hasUntranslatableChunk;

        SentenceSegment(String orig, String trans, boolean hasUntranslatableChunk) {
            this.orig = orig;
            this.trans = trans;
            this.hasUntranslatableChunk = hasUntranslatableChunk;
        }
    }

    static final class ParsedResponse {
        final List<SentenceSegment> segments;
        final String sourceLanguage;

        ParsedResponse(List<SentenceSegment> segments, String sourceLanguage) {
            this.segments = segments;
            this.sourceLanguage = sourceLanguage;
        }

        String joinedTranslation() {
            StringBuilder builder = new StringBuilder();
            for (SentenceSegment segment : segments) {
                builder.append(segment.trans);
            }
            return builder.toString();
        }
    }

    static final class LineAffixes {
        final String prefix;
        final String core;
        final String suffix;

        LineAffixes(String prefix, String core, String suffix) {
            this.prefix = prefix;
            this.core = core;
            this.suffix = suffix;
        }
    }

    private static final class MissedLine {
        final int pieceIndex;
        final LineAffixes affixes;

        MissedLine(int pieceIndex, LineAffixes affixes) {
            this.pieceIndex = pieceIndex;
            this.affixes = affixes;
        }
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

    private static final class SentinelMatch {
        final int start;
        final int end;
        final String id;

        SentinelMatch(int start, int end, String id) {
            this.start = start;
            this.end = end;
            this.id = id;
        }
    }

    private static final class RepairOutcome {
        final int missedIndex;
        final String repairedText;
        final String sourceLanguage;
        final boolean rateLimited;

        RepairOutcome(
                int missedIndex,
                String repairedText,
                String sourceLanguage,
                boolean rateLimited
        ) {
            this.missedIndex = missedIndex;
            this.repairedText = repairedText;
            this.sourceLanguage = sourceLanguage;
            this.rateLimited = rateLimited;
        }
    }
}
