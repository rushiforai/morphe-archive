package app.morphe.extension.newx.translation;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.Nullable;

import java.io.IOException;
import java.lang.ref.Reference;
import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.newx.settings.NewXLogger;

/**
 * Automatically translates quoted posts rendered by X's shared quote-card composable
 * ({@code com.x.ui.common.post.quote}) when both main auto-translate and
 * {@code newx.translation.quoted_auto} are enabled. Always re-spans {@code PostEntityList} and
 * recomputes {@code DisplayTextRange} to match the translated text's code-point length so Compose
 * {@code AnnotatedString} rendering never sees stale indices.
 */
public final class QuotedPostTranslator {
    public static final String QUOTED_AUTO_SETTING = "newx.translation.quoted_auto";
    public static final String NESTED_QUOTED_AUTO_SETTING = "newx.translation.nested_quoted_auto";

    static final long RETRY_TTL_MS = 30_000L;
    private static final int QUOTED_QUEUE_CAPACITY = 64;
    private static final int QUOTED_ON_SCREEN_BATCH_SIZE = 12;

    private static volatile Handler mainHandler;
    private static volatile Object quotedEpochState;
    private static final AtomicLong QUOTED_EPOCH = new AtomicLong();
    private static final Object QUOTED_SKIPPED = new Object();
    static volatile QuotedResultBuilderForTest quotedResultBuilderForTest;

    private static final LinkedHashMap<String, Object> QUOTED_STATES =
            new LinkedHashMap<String, Object>(128, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Object> eldest) {
                    return size() > 512;
                }
            };
    private static final Set<String> QUOTED_IN_FLIGHT = ConcurrentHashMap.newKeySet();
    private static final List<OnScreenQuotedItem> PENDING_ON_SCREEN = new ArrayList<>();
    private static boolean onScreenFlushScheduled;
    private static final ReferenceQueue<Object> BUNDLE_REF_QUEUE = new ReferenceQueue<>();
    private static final ConcurrentHashMap<IdentityWeakRef, QuotedOriginal> ORIGINAL_BUNDLES =
            new ConcurrentHashMap<>();
    private static final Map<Object, QuotedOriginal> WAITING_QUOTED_ORIGINALS =
            Collections.synchronizedMap(new WeakHashMap<>());

    private static final ThreadPoolExecutor QUOTED_EXECUTOR = new ThreadPoolExecutor(
            4,
            4,
            30L,
            TimeUnit.SECONDS,
            new BoundedLifoQueue(QUOTED_QUEUE_CAPACITY),
            new QuotedThreadFactory(),
            (runnable, executor) -> {
                if (runnable instanceof QuotedTask task) {
                    task.onDropped();
                }
            }
    );

    static {
        QUOTED_EXECUTOR.allowCoreThreadTimeOut(true);
        TranslationCache.addClearListener(QuotedPostTranslator::clearStates);
    }

    private QuotedPostTranslator() {
    }

    private static Handler mainHandler() {
        Handler current = mainHandler;
        if (current == null) {
            current = new Handler(Looper.getMainLooper());
            mainHandler = current;
        }
        return current;
    }

    static void clearStates() {
        final List<Object> holders;
        synchronized (QUOTED_STATES) {
            holders = new ArrayList<>(QUOTED_STATES.values());
            QUOTED_STATES.clear();
        }
        synchronized (PENDING_ON_SCREEN) {
            PENDING_ON_SCREEN.clear();
            onScreenFlushScheduled = false;
        }
        QUOTED_IN_FLIGHT.clear();
        WAITING_QUOTED_ORIGINALS.clear();
        drainBundleRefs();
        long nextEpoch = QUOTED_EPOCH.incrementAndGet();
        Object epochHolder = quotedEpochState;
        if (epochHolder != null) {
            PostTranslator.postWriteComposeState(epochHolder, nextEpoch);
        }
        if (!holders.isEmpty()) {
            PostTranslator.postResetComposeStates(holders);
        }
    }

    /**
     * Active when main auto-translation is enabled and the user has not turned off quoted-post
     * auto-translation separately.
     */
    public static boolean isEnabled() {
        return PostTranslator.autoTranslateAllEnabled()
                || (PostTranslator.autoTranslateEnabled()
                && SettingsRegistry.getBooleanOrDefault(QUOTED_AUTO_SETTING, true));
    }

    /**
     * Active when main auto-translation is enabled and the user has not turned off nested
     * quoted-post auto-translation separately.
     */
    public static boolean isNestedEnabled() {
        return PostTranslator.autoTranslateAllEnabled()
                || (PostTranslator.autoTranslateEnabled()
                && SettingsRegistry.getBooleanOrDefault(NESTED_QUOTED_AUTO_SETTING, true));
    }

    /**
     * Hooked inside X's quoted-post composable right after {@code startRestartGroup}. Returns
     * {@code null} when the original text/range/entities should remain untouched, or a
     * {@link QuotedResult} carrying synchronized {@code (text, displayTextRange, entityList)}.
     */
    @Nullable
    public static Object translateQuotedPost(
            @Nullable String text,
            @Nullable Object displayTextRange,
            @Nullable Object entityList
    ) {
        return translateQuotedPostWithEnabled(text, displayTextRange, entityList, isEnabled());
    }

    /**
     * Hooked inside X's nested quoted-post composable ({@code com.x.ui.common.post.quote.nested})
     * when {@link #isNestedEnabled()} is active. Returns {@code null} when the original
     * text/range/entities should remain untouched, or a {@link QuotedResult} carrying synchronized
     * {@code (text, displayTextRange, entityList)}.
     */
    @Nullable
    public static Object translateNestedQuotedPost(
            @Nullable String text,
            @Nullable Object displayTextRange,
            @Nullable Object entityList
    ) {
        return translateQuotedPostWithEnabled(text, displayTextRange, entityList, isNestedEnabled());
    }

    @Nullable
    private static Object translateQuotedPostWithEnabled(
            @Nullable String text,
            @Nullable Object displayTextRange,
            @Nullable Object entityList,
            boolean enabled
    ) {
        if (text == null) return null;
        try {
            QuotedOriginal unwrapped = lookupOriginalBundle(entityList);
            boolean wasTranslated = unwrapped != null;
            String origText = wasTranslated ? unwrapped.text : text;
            Object origRange = wasTranslated ? unwrapped.displayTextRange : displayTextRange;
            Object origEntities = wasTranslated ? unwrapped.entityList : entityList;

            if (!enabled) {
                Object existingEpoch = quotedEpochState;
                if (existingEpoch != null) {
                    try {
                        PostTranslator.readComposeStateValue(existingEpoch);
                    } catch (RuntimeException ignored) {
                    }
                }
                return wasTranslated ? new QuotedResult(origText, origRange, origEntities) : null;
            }

            subscribeQuotedEpoch();

            String visible = extractQuotedVisibleText(origText, origRange, origEntities);
            if (visible == null || visible.trim().isEmpty()) {
                return wasTranslated ? new QuotedResult(origText, origRange, origEntities) : null;
            }

            String target = PostTranslator.resolveTargetLanguage();
            Set<String> excluded = TranslatorConfig.shared().excludedLanguages();
            if (!shouldAutoTranslateQuotedText(visible, target, excluded)) {
                return wasTranslated ? new QuotedResult(origText, origRange, origEntities) : null;
            }
            PostTranslator.notifyVisiblePostRendered(null, visible);

            TranslationProvider provider = PostTranslator.inlineTextProvider();
            boolean bilingual = PostTranslator.bilingualEnabled();
            String stateKey = quotedStateKey(provider, target, bilingual, visible);

            Object stateHolder = getExistingState(stateKey);
            if (stateHolder != null) {
                Object current = PostTranslator.readComposeStateValue(stateHolder);
                if (current == QUOTED_SKIPPED) {
                    return wasTranslated ? new QuotedResult(origText, origRange, origEntities) : null;
                }
                if (current instanceof FailedEntry failed) {
                    if (System.currentTimeMillis() - failed.failedAtMs < RETRY_TTL_MS) {
                        return wasTranslated ? new QuotedResult(origText, origRange, origEntities) : null;
                    }
                } else if (current instanceof QuotedResult ready) {
                    return ready;
                }
                String cachedDisplay = lookupCachedQuotedText(provider, visible, target, bilingual, excluded);
                if (cachedDisplay != null) {
                    QuotedResult ready = buildTranslatedResult(cachedDisplay, origText, origRange, origEntities);
                    PostTranslator.postWriteComposeState(stateHolder, ready);
                    return ready;
                }
                WAITING_QUOTED_ORIGINALS.put(stateHolder, new QuotedOriginal(origText, origRange, origEntities));
                PostTranslator.readComposeStateValue(stateHolder);
            } else {
                String cachedDisplay = lookupCachedQuotedText(provider, visible, target, bilingual, excluded);
                if (cachedDisplay != null) {
                    QuotedResult ready = buildTranslatedResult(cachedDisplay, origText, origRange, origEntities);
                    stateHolder = getOrCreateState(stateKey, ready);
                    Object existing = PostTranslator.readComposeStateValue(stateHolder);
                    if (existing == null || existing instanceof FailedEntry) {
                        PostTranslator.postWriteComposeState(stateHolder, ready);
                    }
                    return ready;
                }
                stateHolder = getOrCreateState(stateKey, null);
                WAITING_QUOTED_ORIGINALS.put(stateHolder, new QuotedOriginal(origText, origRange, origEntities));
                PostTranslator.readComposeStateValue(stateHolder);
            }

            String lateCached = lookupCachedQuotedText(provider, visible, target, bilingual, excluded);
            if (lateCached != null) {
                QuotedResult ready = buildTranslatedResult(lateCached, origText, origRange, origEntities);
                postQuotedStateIfPending(stateHolder, ready);
                return ready;
            }

            if (PostTranslator.isTextPrefetchActive(provider, visible, target)) {
                return wasTranslated ? new QuotedResult(origText, origRange, origEntities) : null;
            }

            if (QUOTED_IN_FLIGHT.add(stateKey)) {
                final Object targetHolder = stateHolder;
                if (provider.supportsNativeBatch()) {
                    enqueueOnScreenQuotedItem(new OnScreenQuotedItem(
                            stateKey,
                            targetHolder,
                            provider,
                            visible,
                            origText,
                            origRange,
                            origEntities,
                            target,
                            excluded,
                            bilingual
                    ));
                } else {
                    QUOTED_EXECUTOR.execute(new QuotedTask(
                            Collections.singletonList(stateKey),
                            () -> runQuotedTranslation(
                                    stateKey,
                                    targetHolder,
                                    provider,
                                    visible,
                                    origText,
                                    origRange,
                                    origEntities,
                                    target,
                                    excluded,
                                    bilingual
                            )
                    ));
                }
            }
            return wasTranslated ? new QuotedResult(origText, origRange, origEntities) : null;
        } catch (RuntimeException exception) {
            NewXLogger.printException(() -> "NewX quoted-post auto-translation failed", exception);
            return null;
        }
    }

    public static String resultText(Object result) {
        return ((QuotedResult) result).text;
    }

    public static Object resultDisplayTextRange(Object result) {
        return ((QuotedResult) result).displayTextRange;
    }

    public static Object resultEntityList(Object result) {
        return ((QuotedResult) result).entityList;
    }

    static boolean shouldAutoTranslateQuotedText(
            @Nullable String visibleText,
            @Nullable String target,
            Set<String> excluded
    ) {
        if (visibleText == null || visibleText.trim().isEmpty()) return false;
        if (target == null || target.isEmpty()) return false;
        return LanguageDetector.shouldAutoTranslateText(visibleText, target, excluded);
    }

    @Nullable
    static String extractQuotedVisibleText(
            @Nullable String rawText,
            @Nullable Object displayTextRange,
            @Nullable Object entityList
    ) {
        if (rawText == null || rawText.isEmpty()) return rawText;
        int start = 0;
        int end = rawText.codePointCount(0, rawText.length());
        if (displayTextRange != null) {
            try {
                start = PostTranslator.readRangeStart(displayTextRange);
                end = PostTranslator.readRangeEnd(displayTextRange);
            } catch (RuntimeException ignored) {
            }
        }
        String visible = PostTranslator.selectVisibleText(rawText, null, start, end);
        if (entityList != null) {
            try {
                return PostTranslator.replaceUrlEntitiesWithDisplayUrls(visible, entityList);
            } catch (RuntimeException ignored) {
            }
        }
        return visible == null ? null : visible.trim();
    }

    @Nullable
    static String lookupCachedQuotedText(
            TranslationProvider provider,
            String visibleText,
            String targetLanguage,
            boolean bilingual
    ) {
        return lookupCachedQuotedText(
                provider,
                visibleText,
                targetLanguage,
                bilingual,
                TranslatorConfig.shared().excludedLanguages()
        );
    }

    @Nullable
    static String lookupCachedQuotedText(
            TranslationProvider provider,
            String visibleText,
            String targetLanguage,
            boolean bilingual,
            Set<String> excluded
    ) {
        TranslationCache.CachedHit hit = TranslationCache.getWithFallbacks(
                provider,
                PostTranslator.fallbackProvidersFor(provider),
                null,
                targetLanguage,
                visibleText
        );
        return hit == null ? null : formatQuotedResultIfValid(
                hit.result, visibleText, targetLanguage, bilingual, excluded
        );
    }

    @Nullable
    private static String formatQuotedResultIfValid(
            @Nullable TranslationResult result,
            String visibleText,
            String targetLanguage,
            boolean bilingual,
            Set<String> excluded
    ) {
        if (result == null) return null;
        if (result.sourceLanguage != null
                && (TranslatorConfig.sameTranslationLanguage(result.sourceLanguage, targetLanguage)
                || TranslatorConfig.isLanguageExcluded(result.sourceLanguage, excluded))) {
            return null;
        }
        if (result.text == null || result.text.trim().isEmpty()) return null;
        if (ArticleTranslator.normalizedEquals(visibleText, result.text)) return null;
        return PostTranslator.formatBilingual(result.text, visibleText, bilingual);
    }

    static boolean isCachedOrInFlight(
            TranslationProvider provider,
            String visibleText,
            String targetLanguage,
            boolean bilingual
    ) {
        if (visibleText == null || visibleText.trim().isEmpty()) return true;
        String stateKey = quotedStateKey(provider, targetLanguage, bilingual, visibleText);
        if (QUOTED_IN_FLIGHT.contains(stateKey)) return true;
        Object holder = getExistingState(stateKey);
        if (holder != null) {
            try {
                Object current = PostTranslator.readComposeStateValue(holder);
                if (current == QUOTED_SKIPPED || current instanceof QuotedResult) {
                    return true;
                }
            } catch (RuntimeException ignored) {
            }
        }
        return TranslationCache.getWithFallbacks(
                provider,
                PostTranslator.fallbackProvidersFor(provider),
                null,
                targetLanguage,
                visibleText
        ) != null;
    }

    static void onPrefetchedTranslation(
            TranslationProvider provider,
            String visibleText,
            String targetLanguage,
            TranslationResult result
    ) {
        if (provider == null || visibleText == null || targetLanguage == null || result == null) {
            return;
        }
        boolean bilingual = PostTranslator.bilingualEnabled();
        Object stateHolder = getExistingState(quotedStateKey(provider, targetLanguage, bilingual, visibleText));
        if (stateHolder == null) {
            TranslationProvider primary = PostTranslator.inlineTextProvider();
            if (primary != null && !primary.id().equals(provider.id())) {
                stateHolder = getExistingState(quotedStateKey(primary, targetLanguage, bilingual, visibleText));
            }
        }
        if (stateHolder == null) return;

        Set<String> excluded = TranslatorConfig.shared().excludedLanguages();
        String displayText = formatQuotedResultIfValid(
                result, visibleText, targetLanguage, bilingual, excluded
        );
        Object payload;
        if (displayText == null) {
            payload = QUOTED_SKIPPED;
        } else {
            QuotedOriginal orig = WAITING_QUOTED_ORIGINALS.get(stateHolder);
            if (orig == null) return;
            payload = buildTranslatedResult(displayText, orig.text, orig.displayTextRange, orig.entityList);
        }
        postQuotedStateIfPending(stateHolder, payload);
    }

    static void onPrefetchedFailure(
            TranslationProvider provider,
            String visibleText,
            String targetLanguage
    ) {
        if (provider == null || visibleText == null || targetLanguage == null) return;
        boolean bilingual = PostTranslator.bilingualEnabled();
        Object stateHolder = getExistingState(quotedStateKey(provider, targetLanguage, bilingual, visibleText));
        if (stateHolder == null) {
            TranslationProvider primary = PostTranslator.inlineTextProvider();
            if (primary != null && !primary.id().equals(provider.id())) {
                stateHolder = getExistingState(quotedStateKey(primary, targetLanguage, bilingual, visibleText));
            }
        }
        if (stateHolder == null) return;
        postQuotedStateIfPending(stateHolder, new FailedEntry(System.currentTimeMillis()));
    }

    /**
     * Pure-JVM helper translating a quoted post's visible text with caching, Google fallback,
     * excluded-language filtering, and optional bilingual formatting. Returns {@code null} when the
     * post should remain untranslated.
     */
    @Nullable
    static String translateQuotedText(
            TranslationProvider provider,
            String visibleText,
            String targetLanguage,
            Set<String> excluded,
            boolean bilingual
    ) throws IOException {
        if (!shouldAutoTranslateQuotedText(visibleText, targetLanguage, excluded)) {
            return null;
        }
        PostTranslator.ProviderTextResult response = PostTranslator.translateTextCachedWithFallback(
                provider,
                visibleText,
                null,
                targetLanguage
        );
        String detected = response.result.sourceLanguage;
        if (detected != null
                && (TranslatorConfig.sameTranslationLanguage(detected, targetLanguage)
                || TranslatorConfig.isLanguageExcluded(detected, excluded))) {
            return null;
        }
        String translated = response.result.text;
        if (translated == null || translated.trim().isEmpty()) return null;
        if (ArticleTranslator.normalizedEquals(visibleText, translated)) return null;
        return PostTranslator.formatBilingual(translated, visibleText, bilingual);
    }

    private static QuotedResult buildTranslatedResult(
            String displayText,
            String origText,
            @Nullable Object origRange,
            @Nullable Object origEntities
    ) {
        QuotedResultBuilderForTest testBuilder = quotedResultBuilderForTest;
        if (testBuilder != null) {
            QuotedResult built = testBuilder.build(displayText, origText, origRange, origEntities);
            if (built.entityList != null) {
                rememberOriginalBundle(built.entityList, new QuotedOriginal(origText, origRange, origEntities));
            }
            return built;
        }
        int cpCount = displayText.codePointCount(0, displayText.length());
        Object newRange = createDisplayTextRange(0, cpCount);
        Object newEntities = PostEntitySpanner.respanEntityList(displayText, origEntities);
        if (newEntities != null) {
            rememberOriginalBundle(newEntities, new QuotedOriginal(origText, origRange, origEntities));
        }
        return new QuotedResult(displayText, newRange, newEntities);
    }

    static void runQuotedTranslationForTest(
            TranslationProvider provider,
            String visibleText,
            String origText,
            @Nullable Object origRange,
            @Nullable Object origEntities,
            String targetLanguage,
            Set<String> excluded,
            boolean bilingual
    ) {
        String stateKey = quotedStateKey(provider, targetLanguage, bilingual, visibleText);
        Object stateHolder = getOrCreateState(stateKey, null);
        QUOTED_IN_FLIGHT.add(stateKey);
        runQuotedTranslation(
                stateKey,
                stateHolder,
                provider,
                visibleText,
                origText,
                origRange,
                origEntities,
                targetLanguage,
                excluded,
                bilingual
        );
    }

    static Object registerWaitingStateForTest(
            TranslationProvider provider,
            String visibleText,
            String targetLanguage,
            boolean bilingual,
            String origText,
            @Nullable Object origRange,
            @Nullable Object origEntities
    ) {
        String stateKey = quotedStateKey(provider, targetLanguage, bilingual, visibleText);
        Object holder = getOrCreateState(stateKey, null);
        WAITING_QUOTED_ORIGINALS.put(holder, new QuotedOriginal(origText, origRange, origEntities));
        return holder;
    }

    private static boolean postToMainLooper(Runnable action) {
        try {
            Looper looper = Looper.getMainLooper();
            return looper != null && mainHandler().post(action);
        } catch (RuntimeException | LinkageError ignored) {
            return false;
        }
    }

    private static void runOnMainOrTestBridge(Runnable action) {
        if (!postToMainLooper(action)
                && (quotedResultBuilderForTest != null || PostTranslator.composeBridgeForTest != null)) {
            action.run();
        }
    }

    private static void enqueueOnScreenQuotedItem(OnScreenQuotedItem item) {
        boolean shouldSchedule;
        synchronized (PENDING_ON_SCREEN) {
            PENDING_ON_SCREEN.add(item);
            shouldSchedule = !onScreenFlushScheduled;
            if (shouldSchedule) {
                onScreenFlushScheduled = true;
            }
        }
        if (shouldSchedule && !postToMainLooper(QuotedPostTranslator::flushPendingOnScreenQuotedBatch)) {
            flushPendingOnScreenQuotedBatch();
        }
    }

    static void flushPendingOnScreenQuotedBatch() {
        final List<OnScreenQuotedItem> drained;
        synchronized (PENDING_ON_SCREEN) {
            onScreenFlushScheduled = false;
            if (PENDING_ON_SCREEN.isEmpty()) return;
            drained = new ArrayList<>(PENDING_ON_SCREEN);
            PENDING_ON_SCREEN.clear();
        }
        Map<OnScreenQuotedKey, List<OnScreenQuotedItem>> grouped = new LinkedHashMap<>();
        for (OnScreenQuotedItem item : drained) {
            OnScreenQuotedKey key = new OnScreenQuotedKey(
                    item.provider.id(),
                    item.provider.displayName(),
                    item.targetLanguage,
                    item.bilingual
            );
            grouped.computeIfAbsent(key, ignored -> new ArrayList<>()).add(item);
        }
        for (List<OnScreenQuotedItem> group : grouped.values()) {
            for (int start = 0; start < group.size(); start += QUOTED_ON_SCREEN_BATCH_SIZE) {
                int end = Math.min(start + QUOTED_ON_SCREEN_BATCH_SIZE, group.size());
                List<OnScreenQuotedItem> chunk = new ArrayList<>(group.subList(start, end));
                List<String> chunkKeys = new ArrayList<>(chunk.size());
                for (OnScreenQuotedItem item : chunk) {
                    chunkKeys.add(item.stateKey);
                }
                QuotedTask task = new QuotedTask(chunkKeys, () -> runQuotedBatchTranslation(chunk));
                try {
                    QUOTED_EXECUTOR.execute(task);
                } catch (RuntimeException ignored) {
                    task.onDropped();
                }
            }
        }
    }

    private static void runQuotedBatchTranslation(List<OnScreenQuotedItem> batch) {
        if (batch == null || batch.isEmpty()) return;
        OnScreenQuotedItem first = batch.get(0);
        TranslationProvider primaryProvider = first.provider;
        String targetLanguage = first.targetLanguage;

        Object[] resolvedPayloads = new Object[batch.size()];
        List<String> uniqueMissTexts = new ArrayList<>(batch.size());
        Map<String, Integer> missTextToIndex = new LinkedHashMap<>();
        int[] itemMissIdx = new int[batch.size()];
        for (int i = 0; i < itemMissIdx.length; i++) {
            itemMissIdx[i] = -1;
        }

        try {
            for (int i = 0; i < batch.size(); i++) {
                OnScreenQuotedItem item = batch.get(i);
                TranslationCache.CachedHit cachedHit = TranslationCache.getWithFallbacks(
                        item.provider,
                        PostTranslator.fallbackProvidersFor(item.provider),
                        null,
                        targetLanguage,
                        item.visibleText
                );
                if (cachedHit != null) {
                    String cachedDisplay = formatQuotedResultIfValid(
                            cachedHit.result, item.visibleText, targetLanguage, item.bilingual, item.excluded
                    );
                    resolvedPayloads[i] = cachedDisplay == null
                            ? QUOTED_SKIPPED
                            : buildTranslatedResult(cachedDisplay, item.origText, item.origRange, item.origEntities);
                    continue;
                }

                String platformDetected = LanguageDetector.detectWithPlatformClassifier(item.visibleText);
                if (platformDetected != null
                        && !TranslatorConfig.hasDistinctForeignScript(item.visibleText, targetLanguage, item.excluded)
                        && (TranslatorConfig.sameTranslationLanguage(platformDetected, targetLanguage)
                        || TranslatorConfig.isLanguageExcluded(platformDetected, item.excluded))) {
                    resolvedPayloads[i] = QUOTED_SKIPPED;
                    continue;
                }

                Integer existingIdx = missTextToIndex.get(item.visibleText);
                if (existingIdx != null) {
                    itemMissIdx[i] = existingIdx;
                } else {
                    int newIdx = uniqueMissTexts.size();
                    uniqueMissTexts.add(item.visibleText);
                    missTextToIndex.put(item.visibleText, newIdx);
                    itemMissIdx[i] = newIdx;
                }
            }

            if (!uniqueMissTexts.isEmpty()) {
                long startEpoch = TranslationCache.currentEpoch();
                List<TranslationResult> fetched;
                TranslationProvider producingProvider;
                if (uniqueMissTexts.size() == 1) {
                    PostTranslator.ProviderTextResult single = PostTranslator.translateTextCachedWithFallback(
                            primaryProvider, uniqueMissTexts.get(0), null, targetLanguage
                    );
                    producingProvider = single.provider;
                    fetched = Collections.singletonList(single.result);
                } else {
                    PostTranslator.ProviderBatchResult batchResult = PostTranslator.translateBatchWithFallback(
                            primaryProvider, uniqueMissTexts, null, targetLanguage
                    );
                    producingProvider = batchResult.provider;
                    fetched = batchResult.results;
                    if (fetched == null || fetched.size() < uniqueMissTexts.size()) {
                        throw new IOException("Quoted translation batch returned incomplete results");
                    }
                    for (int u = 0; u < uniqueMissTexts.size(); u++) {
                        TranslationResult res = fetched.get(u);
                        if (res == null) {
                            throw new IOException("Quoted translation batch returned a null result");
                        }
                        TranslationCache.putIfEpoch(
                                startEpoch,
                                producingProvider,
                                null,
                                targetLanguage,
                                uniqueMissTexts.get(u),
                                res
                        );
                    }
                }
                for (int i = 0; i < batch.size(); i++) {
                    int missIdx = itemMissIdx[i];
                    if (missIdx < 0) continue;
                    OnScreenQuotedItem item = batch.get(i);
                    TranslationResult res = fetched.get(missIdx);
                    String displayText = formatQuotedResultIfValid(
                            res, item.visibleText, targetLanguage, item.bilingual, item.excluded
                    );
                    resolvedPayloads[i] = displayText == null
                            ? QUOTED_SKIPPED
                            : buildTranslatedResult(displayText, item.origText, item.origRange, item.origEntities);
                }
            }

            List<Object> holders = new ArrayList<>(batch.size());
            List<Object> payloads = new ArrayList<>(batch.size());
            for (int i = 0; i < batch.size(); i++) {
                holders.add(batch.get(i).stateHolder);
                payloads.add(resolvedPayloads[i]);
            }
            postQuotedBatchUpdates(holders, payloads);
        } catch (Exception exception) {
            NewXLogger.printException(() -> "NewX quoted-post batch translation request failed", exception);
            FailedEntry failed = new FailedEntry(System.currentTimeMillis());
            List<Object> holders = new ArrayList<>(batch.size());
            List<Object> payloads = new ArrayList<>(batch.size());
            for (int i = 0; i < batch.size(); i++) {
                holders.add(batch.get(i).stateHolder);
                payloads.add(resolvedPayloads[i] != null ? resolvedPayloads[i] : failed);
            }
            postQuotedBatchUpdates(holders, payloads);
        } finally {
            for (OnScreenQuotedItem item : batch) {
                QUOTED_IN_FLIGHT.remove(item.stateKey);
            }
        }
    }

    private static void postQuotedBatchUpdates(List<Object> holders, List<Object> payloads) {
        if (holders.isEmpty()) return;
        runOnMainOrTestBridge(() -> {
            for (int i = 0; i < holders.size(); i++) {
                try {
                    PostTranslator.writeComposeStateValue(holders.get(i), payloads.get(i));
                } catch (RuntimeException exception) {
                    NewXLogger.printException(() -> "Failed to publish NewX quoted-post translation", exception);
                }
            }
        });
    }

    private static void postQuotedState(Object stateHolder, @Nullable Object payload) {
        runOnMainOrTestBridge(() -> {
            try {
                PostTranslator.writeComposeStateValue(stateHolder, payload);
            } catch (RuntimeException exception) {
                NewXLogger.printException(() -> "Failed to publish NewX quoted-post translation", exception);
            }
        });
    }

    private static void postQuotedStateIfPending(Object stateHolder, @Nullable Object payload) {
        runOnMainOrTestBridge(() -> {
            try {
                Object current = PostTranslator.readComposeStateValue(stateHolder);
                if (current == null || current instanceof FailedEntry) {
                    PostTranslator.writeComposeStateValue(stateHolder, payload);
                }
            } catch (RuntimeException ignored) {
            }
        });
    }

    private static void runQuotedTranslation(
            String stateKey,
            Object stateHolder,
            TranslationProvider provider,
            String visibleText,
            String origText,
            @Nullable Object origRange,
            @Nullable Object origEntities,
            String targetLanguage,
            Set<String> excluded,
            boolean bilingual
    ) {
        try {
            TranslationCache.CachedHit cachedHit = TranslationCache.getWithFallbacks(
                    provider,
                    PostTranslator.fallbackProvidersFor(provider),
                    null,
                    targetLanguage,
                    visibleText
            );
            if (cachedHit != null) {
                String cachedDisplay = formatQuotedResultIfValid(
                        cachedHit.result, visibleText, targetLanguage, bilingual, excluded
                );
                Object payload = cachedDisplay == null
                        ? QUOTED_SKIPPED
                        : buildTranslatedResult(cachedDisplay, origText, origRange, origEntities);
                postQuotedState(stateHolder, payload);
                return;
            }

            // Confirm on-device off the UI thread so same-script target/excluded text avoids network calls.
            String platformDetected = LanguageDetector.detectWithPlatformClassifier(visibleText);
            if (platformDetected != null
                    && !TranslatorConfig.hasDistinctForeignScript(visibleText, targetLanguage, excluded)
                    && (TranslatorConfig.sameTranslationLanguage(platformDetected, targetLanguage)
                    || TranslatorConfig.isLanguageExcluded(platformDetected, excluded))) {
                postQuotedState(stateHolder, QUOTED_SKIPPED);
                return;
            }
            String displayText = translateQuotedText(provider, visibleText, targetLanguage, excluded, bilingual);
            Object payload = displayText == null
                    ? QUOTED_SKIPPED
                    : buildTranslatedResult(displayText, origText, origRange, origEntities);
            postQuotedState(stateHolder, payload);
        } catch (Exception exception) {
            NewXLogger.printException(() -> "NewX quoted-post translation request failed", exception);
            postQuotedState(stateHolder, new FailedEntry(System.currentTimeMillis()));
        } finally {
            QUOTED_IN_FLIGHT.remove(stateKey);
        }
    }

    private static void subscribeQuotedEpoch() {
        Object holder = quotedEpochState;
        if (holder == null) {
            synchronized (QUOTED_EPOCH) {
                holder = quotedEpochState;
                if (holder == null) {
                    holder = PostTranslator.createComposeStateValue(QUOTED_EPOCH.get());
                    quotedEpochState = holder;
                }
            }
        }
        PostTranslator.readComposeStateValue(holder);
    }

    static String quotedPrefetchKey(
            TranslationProvider provider,
            String targetLanguage,
            boolean bilingual,
            String visibleText
    ) {
        return "P|" + quotedStateKey(provider, targetLanguage, bilingual, visibleText);
    }

    private static String quotedStateKey(
            TranslationProvider provider,
            String targetLanguage,
            boolean bilingual,
            String visibleText
    ) {
        return "Q|" + provider.id() + "|" + provider.displayName() + "|" + targetLanguage
                + "|" + (bilingual ? "B" : "S") + "|" + visibleText.length()
                + ":" + Integer.toHexString(visibleText.hashCode());
    }

    @Nullable
    private static Object getExistingState(String stateKey) {
        synchronized (QUOTED_STATES) {
            return QUOTED_STATES.get(stateKey);
        }
    }

    private static Object getOrCreateState(String stateKey, @Nullable Object initialValue) {
        synchronized (QUOTED_STATES) {
            Object existing = QUOTED_STATES.get(stateKey);
            if (existing != null) return existing;
            Object created = PostTranslator.createComposeStateValue(initialValue);
            QUOTED_STATES.put(stateKey, created);
            return created;
        }
    }

    @Nullable
    private static QuotedOriginal lookupOriginalBundle(@Nullable Object entityList) {
        if (entityList == null) return null;
        drainBundleRefs();
        return ORIGINAL_BUNDLES.get(new IdentityWeakRef(entityList, null));
    }

    private static void rememberOriginalBundle(Object translatedEntities, QuotedOriginal original) {
        if (translatedEntities == null || original == null) return;
        drainBundleRefs();
        ORIGINAL_BUNDLES.put(new IdentityWeakRef(translatedEntities, BUNDLE_REF_QUEUE), original);
    }

    private static void drainBundleRefs() {
        Reference<?> ref;
        while ((ref = BUNDLE_REF_QUEUE.poll()) != null) {
            ORIGINAL_BUNDLES.remove(ref);
        }
    }

    // Replaced at patch time by QuotedPostTranslationHooks with X's DisplayTextRange.<init>(II)V.
    static Object createDisplayTextRange(int startIdx, int endIdx) {
        throw new IllegalStateException("Unpatched quoted-post translation bridge");
    }

    private static final class IdentityWeakRef extends WeakReference<Object> {
        private final int identityHash;

        IdentityWeakRef(Object referent, @Nullable ReferenceQueue<Object> queue) {
            super(referent, queue);
            this.identityHash = System.identityHashCode(referent);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof IdentityWeakRef ref)) return false;
            if (identityHash != ref.identityHash) return false;
            Object mine = get();
            return mine != null && mine == ref.get();
        }

        @Override
        public int hashCode() {
            return identityHash;
        }
    }

    @FunctionalInterface
    interface QuotedResultBuilderForTest {
        QuotedResult build(String displayText, String origText, @Nullable Object origRange, @Nullable Object origEntities);
    }

    private static final class QuotedOriginal {
        final String text;
        @Nullable
        final Object displayTextRange;
        @Nullable
        final Object entityList;

        QuotedOriginal(String text, @Nullable Object displayTextRange, @Nullable Object entityList) {
            this.text = text;
            this.displayTextRange = displayTextRange;
            this.entityList = entityList;
        }
    }

    static final class QuotedResult {
        final String text;
        final Object displayTextRange;
        final Object entityList;

        QuotedResult(String text, Object displayTextRange, Object entityList) {
            this.text = text;
            this.displayTextRange = displayTextRange;
            this.entityList = entityList;
        }
    }

    private static final class FailedEntry {
        final long failedAtMs;

        FailedEntry(long failedAtMs) {
            this.failedAtMs = failedAtMs;
        }
    }

    private static final class OnScreenQuotedItem {
        final String stateKey;
        final Object stateHolder;
        final TranslationProvider provider;
        final String visibleText;
        final String origText;
        @Nullable final Object origRange;
        @Nullable final Object origEntities;
        final String targetLanguage;
        final Set<String> excluded;
        final boolean bilingual;

        OnScreenQuotedItem(
                String stateKey,
                Object stateHolder,
                TranslationProvider provider,
                String visibleText,
                String origText,
                @Nullable Object origRange,
                @Nullable Object origEntities,
                String targetLanguage,
                Set<String> excluded,
                boolean bilingual
        ) {
            this.stateKey = stateKey;
            this.stateHolder = stateHolder;
            this.provider = provider;
            this.visibleText = visibleText;
            this.origText = origText;
            this.origRange = origRange;
            this.origEntities = origEntities;
            this.targetLanguage = targetLanguage;
            this.excluded = excluded;
            this.bilingual = bilingual;
        }
    }

    private static final class OnScreenQuotedKey {
        final String providerId;
        final String providerDisplayName;
        final String targetLanguage;
        final boolean bilingual;

        OnScreenQuotedKey(
                String providerId,
                String providerDisplayName,
                String targetLanguage,
                boolean bilingual
        ) {
            this.providerId = providerId;
            this.providerDisplayName = providerDisplayName;
            this.targetLanguage = targetLanguage;
            this.bilingual = bilingual;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof OnScreenQuotedKey that)) return false;
            return bilingual == that.bilingual
                    && Objects.equals(providerId, that.providerId)
                    && Objects.equals(providerDisplayName, that.providerDisplayName)
                    && Objects.equals(targetLanguage, that.targetLanguage);
        }

        @Override
        public int hashCode() {
            return Objects.hash(providerId, providerDisplayName, targetLanguage, bilingual);
        }
    }

    private static final class QuotedTask implements Runnable {
        private final List<String> stateKeys;
        private final Runnable delegate;

        QuotedTask(List<String> stateKeys, Runnable delegate) {
            this.stateKeys = stateKeys;
            this.delegate = delegate;
        }

        void onDropped() {
            QUOTED_IN_FLIGHT.removeAll(stateKeys);
        }

        @Override
        public void run() {
            delegate.run();
        }
    }

    private static final class BoundedLifoQueue extends LinkedBlockingDeque<Runnable> {
        private static final long serialVersionUID = 1L;

        BoundedLifoQueue(int capacity) {
            super(capacity);
        }

        @Override
        public boolean offer(Runnable runnable) {
            for (int attempts = 0; attempts < 8; attempts++) {
                if (offerFirst(runnable)) return true;
                Runnable dropped = pollLast();
                if (dropped instanceof QuotedTask task) {
                    task.onDropped();
                }
            }
            return offerFirst(runnable);
        }
    }

    private static final class QuotedThreadFactory implements ThreadFactory {
        private final AtomicLong nextId = new AtomicLong();

        @Override
        public Thread newThread(Runnable runnable) {
            Thread thread = new Thread(runnable, "Piko-Translate-Quoted-" + nextId.incrementAndGet());
            thread.setDaemon(true);
            return thread;
        }
    }
}
