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
 * Automatically translates post captions rendered in X's fullscreen immersive video player
 * ({@code com.x.video.tab}) via {@code com.x.ui.common.text} when both main auto-translate and
 * {@code newx.translation.video_auto} are enabled. Always re-spans flat {@code TextEntity} lists
 * and recomputes {@code DisplayTextRange} (when non-null) to match the translated text's code-point
 * length so Compose {@code AnnotatedString} rendering never sees stale indices.
 */
public final class VideoCaptionTranslator {
    public static final String VIDEO_AUTO_SETTING = "newx.translation.video_auto";

    static final long RETRY_TTL_MS = 30_000L;
    private static final int VIDEO_QUEUE_CAPACITY = 64;

    private static volatile Handler mainHandler;
    private static volatile Object videoEpochState;
    private static final AtomicLong VIDEO_EPOCH = new AtomicLong();
    private static final Object VIDEO_SKIPPED = new Object();
    static volatile VideoResultBuilderForTest videoResultBuilderForTest;

    private static final LinkedHashMap<String, Object> VIDEO_STATES =
            new LinkedHashMap<String, Object>(128, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Object> eldest) {
                    return size() > 512;
                }
            };
    private static final Set<String> VIDEO_IN_FLIGHT = ConcurrentHashMap.newKeySet();
    private static final ReferenceQueue<Object> BUNDLE_REF_QUEUE = new ReferenceQueue<>();
    private static final ConcurrentHashMap<IdentityWeakRef, VideoOriginal> ORIGINAL_BUNDLES =
            new ConcurrentHashMap<>();
    private static final Map<Object, VideoOriginal> WAITING_VIDEO_ORIGINALS =
            Collections.synchronizedMap(new WeakHashMap<>());

    private static final ThreadPoolExecutor VIDEO_EXECUTOR = new ThreadPoolExecutor(
            4,
            4,
            30L,
            TimeUnit.SECONDS,
            new BoundedLifoQueue(VIDEO_QUEUE_CAPACITY),
            new VideoThreadFactory(),
            (runnable, executor) -> {
                if (runnable instanceof VideoTask task) {
                    task.onDropped();
                }
            }
    );

    static {
        VIDEO_EXECUTOR.allowCoreThreadTimeOut(true);
        TranslationCache.addClearListener(VideoCaptionTranslator::clearStates);
    }

    private VideoCaptionTranslator() {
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
        synchronized (VIDEO_STATES) {
            holders = new ArrayList<>(VIDEO_STATES.values());
            VIDEO_STATES.clear();
        }
        VIDEO_IN_FLIGHT.clear();
        WAITING_VIDEO_ORIGINALS.clear();
        drainBundleRefs();
        long nextEpoch = VIDEO_EPOCH.incrementAndGet();
        Object epochHolder = videoEpochState;
        if (epochHolder != null) {
            PostTranslator.postWriteComposeState(epochHolder, nextEpoch);
        }
        if (!holders.isEmpty()) {
            PostTranslator.postResetComposeStates(holders);
        }
    }

    /**
     * Active when the master toggle or main auto-translation is enabled and the user has not
     * turned off photo/video caption auto-translation separately.
     */
    public static boolean isEnabled() {
        return PostTranslator.autoTranslateAllEnabled()
                || (PostTranslator.autoTranslateEnabled()
                && SettingsRegistry.getBooleanOrDefault(VIDEO_AUTO_SETTING, true));
    }

    /**
     * Hooked immediately before X's flat-entity text composable calls inside {@code com.x.video.tab}
     * and {@code com.x.media}. Returns {@code null} when the original text/range/entities should
     * remain untouched, or a {@link VideoCaptionResult} carrying synchronized
     * {@code (text, displayTextRange, entities)}.
     */
    @Nullable
    public static Object translateVideoCaption(
            @Nullable String text,
            @Nullable Object displayTextRange,
            @Nullable List<?> flatEntities
    ) {
        return translateFlatCaption(text, displayTextRange, flatEntities, isEnabled());
    }

    /**
     * Hooked immediately before X's flat-entity text composable calls on bio surfaces
     * ({@code com.x.profile.miniprofile}, {@code com.x.profile}, {@code com.x.article.content})
     * when {@link PostTranslator#bioAutoTranslateEnabled()} or the master toggle is enabled.
     */
    @Nullable
    public static Object translateBioCaption(
            @Nullable String text,
            @Nullable Object displayTextRange,
            @Nullable List<?> flatEntities
    ) {
        return translateFlatCaption(
                text,
                displayTextRange,
                flatEntities,
                PostTranslator.bioAutoTranslateEnabled()
        );
    }

    @Nullable
    private static Object translateFlatCaption(
            @Nullable String text,
            @Nullable Object displayTextRange,
            @Nullable List<?> flatEntities,
            boolean enabled
    ) {
        if (text == null) return null;
        try {
            VideoOriginal unwrapped = lookupOriginalBundle(flatEntities);
            boolean wasTranslated = unwrapped != null;
            String origText = wasTranslated ? unwrapped.text : text;
            Object origRange = wasTranslated ? unwrapped.displayTextRange : displayTextRange;
            List<?> origEntities = wasTranslated ? unwrapped.entities : flatEntities;

            if (!enabled) {
                Object existingEpoch = videoEpochState;
                if (existingEpoch != null) {
                    try {
                        PostTranslator.readComposeStateValue(existingEpoch);
                    } catch (RuntimeException ignored) {
                    }
                }
                return wasTranslated ? new VideoCaptionResult(origText, origRange, origEntities) : null;
            }

            subscribeVideoEpoch();

            String visible = extractVideoVisibleText(origText, origRange);
            if (visible == null || visible.trim().isEmpty()) {
                return wasTranslated ? new VideoCaptionResult(origText, origRange, origEntities) : null;
            }

            String target = PostTranslator.resolveTargetLanguage();
            Set<String> excluded = TranslatorConfig.shared().excludedLanguages();
            if (!shouldAutoTranslateVideoText(visible, target, excluded)) {
                return wasTranslated ? new VideoCaptionResult(origText, origRange, origEntities) : null;
            }
            PostTranslator.notifyVisiblePostRendered(null, visible);

            TranslationProvider provider = PostTranslator.inlineTextProvider();
            boolean bilingual = PostTranslator.bilingualEnabled();
            String stateKey = videoStateKey(provider, target, bilingual, visible);

            Object stateHolder = getExistingState(stateKey);
            if (stateHolder != null) {
                Object current = PostTranslator.readComposeStateValue(stateHolder);
                if (current == VIDEO_SKIPPED) {
                    return wasTranslated ? new VideoCaptionResult(origText, origRange, origEntities) : null;
                }
                if (current instanceof FailedEntry failed) {
                    if (System.currentTimeMillis() - failed.failedAtMs < RETRY_TTL_MS) {
                        return wasTranslated ? new VideoCaptionResult(origText, origRange, origEntities) : null;
                    }
                } else if (current instanceof VideoCaptionResult ready) {
                    return ready;
                }
                String cachedDisplay = lookupCachedVideoText(provider, visible, target, bilingual, excluded);
                if (cachedDisplay != null) {
                    VideoCaptionResult ready = buildTranslatedResult(cachedDisplay, origText, origRange, origEntities);
                    PostTranslator.postWriteComposeState(stateHolder, ready);
                    return ready;
                }
                WAITING_VIDEO_ORIGINALS.put(stateHolder, new VideoOriginal(origText, origRange, origEntities));
                PostTranslator.readComposeStateValue(stateHolder);
            } else {
                String cachedDisplay = lookupCachedVideoText(provider, visible, target, bilingual, excluded);
                if (cachedDisplay != null) {
                    VideoCaptionResult ready = buildTranslatedResult(cachedDisplay, origText, origRange, origEntities);
                    stateHolder = getOrCreateState(stateKey, ready);
                    Object existing = PostTranslator.readComposeStateValue(stateHolder);
                    if (existing == null || existing instanceof FailedEntry) {
                        PostTranslator.postWriteComposeState(stateHolder, ready);
                    }
                    return ready;
                }
                stateHolder = getOrCreateState(stateKey, null);
                WAITING_VIDEO_ORIGINALS.put(stateHolder, new VideoOriginal(origText, origRange, origEntities));
                PostTranslator.readComposeStateValue(stateHolder);
            }

            String lateCached = lookupCachedVideoText(provider, visible, target, bilingual, excluded);
            if (lateCached != null) {
                VideoCaptionResult ready = buildTranslatedResult(lateCached, origText, origRange, origEntities);
                postVideoStateIfPending(stateHolder, ready);
                return ready;
            }

            if (PostTranslator.isTextPrefetchActive(provider, visible, target)) {
                return wasTranslated ? new VideoCaptionResult(origText, origRange, origEntities) : null;
            }

            if (VIDEO_IN_FLIGHT.add(stateKey)) {
                final Object targetHolder = stateHolder;
                VIDEO_EXECUTOR.execute(new VideoTask(stateKey, () -> runVideoTranslation(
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
                )));
            }
            return wasTranslated ? new VideoCaptionResult(origText, origRange, origEntities) : null;
        } catch (RuntimeException exception) {
            NewXLogger.printException(() -> "NewX video caption auto-translation failed", exception);
            return null;
        }
    }

    public static String resultText(Object result) {
        return ((VideoCaptionResult) result).text;
    }

    @Nullable
    public static Object resultDisplayTextRange(Object result) {
        return ((VideoCaptionResult) result).displayTextRange;
    }

    public static List<?> resultEntities(Object result) {
        return ((VideoCaptionResult) result).entities;
    }

    static boolean shouldAutoTranslateVideoText(
            @Nullable String visibleText,
            @Nullable String target,
            Set<String> excluded
    ) {
        if (visibleText == null || visibleText.trim().isEmpty()) return false;
        if (target == null || target.isEmpty()) return false;
        return LanguageDetector.shouldAutoTranslateText(visibleText, target, excluded);
    }

    @Nullable
    static String extractVideoVisibleText(
            @Nullable String rawText,
            @Nullable Object displayTextRange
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
        return visible == null ? null : visible.trim();
    }

    @Nullable
    static String lookupCachedVideoText(
            TranslationProvider provider,
            String visibleText,
            String targetLanguage,
            boolean bilingual
    ) {
        return lookupCachedVideoText(
                provider,
                visibleText,
                targetLanguage,
                bilingual,
                TranslatorConfig.shared().excludedLanguages()
        );
    }

    @Nullable
    static String lookupCachedVideoText(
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
        return hit == null ? null : formatVideoResultIfValid(
                hit.result, visibleText, targetLanguage, bilingual, excluded
        );
    }

    @Nullable
    private static String formatVideoResultIfValid(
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

    /**
     * Pure-JVM helper translating a video caption's visible text with caching, Google/Bing fallback,
     * excluded-language filtering, and optional bilingual formatting. Returns {@code null} when the
     * caption should remain untranslated.
     */
    @Nullable
    static String translateVideoText(
            TranslationProvider provider,
            String visibleText,
            String targetLanguage,
            Set<String> excluded,
            boolean bilingual
    ) throws IOException {
        if (!shouldAutoTranslateVideoText(visibleText, targetLanguage, excluded)) {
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
        Object stateHolder = getExistingState(videoStateKey(provider, targetLanguage, bilingual, visibleText));
        if (stateHolder == null) {
            TranslationProvider primary = PostTranslator.inlineTextProvider();
            if (primary != null && !primary.id().equals(provider.id())) {
                stateHolder = getExistingState(videoStateKey(primary, targetLanguage, bilingual, visibleText));
            }
        }
        if (stateHolder == null) return;

        Set<String> excluded = TranslatorConfig.shared().excludedLanguages();
        String displayText = formatVideoResultIfValid(
                result, visibleText, targetLanguage, bilingual, excluded
        );
        Object payload;
        if (displayText == null) {
            payload = VIDEO_SKIPPED;
        } else {
            VideoOriginal orig = WAITING_VIDEO_ORIGINALS.get(stateHolder);
            if (orig == null) return;
            payload = buildTranslatedResult(displayText, orig.text, orig.displayTextRange, orig.entities);
        }
        postVideoStateIfPending(stateHolder, payload);
    }

    static void onPrefetchedFailure(
            TranslationProvider provider,
            String visibleText,
            String targetLanguage
    ) {
        if (provider == null || visibleText == null || targetLanguage == null) return;
        boolean bilingual = PostTranslator.bilingualEnabled();
        Object stateHolder = getExistingState(videoStateKey(provider, targetLanguage, bilingual, visibleText));
        if (stateHolder == null) {
            TranslationProvider primary = PostTranslator.inlineTextProvider();
            if (primary != null && !primary.id().equals(provider.id())) {
                stateHolder = getExistingState(videoStateKey(primary, targetLanguage, bilingual, visibleText));
            }
        }
        if (stateHolder == null) return;
        postVideoStateIfPending(stateHolder, new FailedEntry(System.currentTimeMillis()));
    }

    static Object registerWaitingStateForTest(
            TranslationProvider provider,
            String visibleText,
            String targetLanguage,
            boolean bilingual,
            String origText,
            @Nullable Object origRange,
            @Nullable List<?> origEntities
    ) {
        String stateKey = videoStateKey(provider, targetLanguage, bilingual, visibleText);
        Object holder = getOrCreateState(stateKey, null);
        WAITING_VIDEO_ORIGINALS.put(holder, new VideoOriginal(origText, origRange, origEntities));
        return holder;
    }

    private static VideoCaptionResult buildTranslatedResult(
            String displayText,
            String origText,
            @Nullable Object origRange,
            @Nullable List<?> origEntities
    ) {
        VideoResultBuilderForTest testBuilder = videoResultBuilderForTest;
        if (testBuilder != null) {
            VideoCaptionResult built = testBuilder.build(displayText, origText, origRange, origEntities);
            if (built.entities != null) {
                // Ensure a unique list identity even if a test builder returned a shared empty list.
                List<?> uniqueEntities = built.entities == Collections.EMPTY_LIST
                        ? new ArrayList<>(built.entities)
                        : built.entities;
                VideoCaptionResult result = uniqueEntities == built.entities
                        ? built
                        : new VideoCaptionResult(built.text, built.displayTextRange, uniqueEntities);
                rememberOriginalBundle(result.entities, new VideoOriginal(origText, origRange, origEntities));
                return result;
            }
            return built;
        }
        Object newRange = null;
        if (origRange != null) {
            int cpCount = displayText.codePointCount(0, displayText.length());
            newRange = QuotedPostTranslator.createDisplayTextRange(0, cpCount);
        }
        List<?> respanned = PostEntitySpanner.respanFlatEntities(displayText, origEntities);
        // Allocate a fresh ArrayList so ORIGINAL_BUNDLES identity lookup never collides on empty lists.
        List<?> freshEntities = new ArrayList<>(respanned != null ? respanned : Collections.emptyList());
        rememberOriginalBundle(freshEntities, new VideoOriginal(origText, origRange, origEntities));
        return new VideoCaptionResult(displayText, newRange, freshEntities);
    }

    static void runVideoTranslationForTest(
            TranslationProvider provider,
            String visibleText,
            String origText,
            @Nullable Object origRange,
            @Nullable List<?> origEntities,
            String targetLanguage,
            Set<String> excluded,
            boolean bilingual
    ) {
        String stateKey = videoStateKey(provider, targetLanguage, bilingual, visibleText);
        Object stateHolder = getOrCreateState(stateKey, null);
        VIDEO_IN_FLIGHT.add(stateKey);
        runVideoTranslation(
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

    private static void postVideoState(Object stateHolder, @Nullable Object payload) {
        try {
            Looper looper = Looper.getMainLooper();
            if (looper != null && mainHandler().post(() -> {
                try {
                    PostTranslator.writeComposeStateValue(stateHolder, payload);
                } catch (RuntimeException exception) {
                    NewXLogger.printException(() -> "Failed to publish NewX video caption translation", exception);
                }
            })) {
                return;
            }
        } catch (RuntimeException | LinkageError ignored) {
        }
        if (videoResultBuilderForTest != null || PostTranslator.composeBridgeForTest != null) {
            PostTranslator.writeComposeStateValue(stateHolder, payload);
        }
    }

    private static void postVideoStateIfPending(Object stateHolder, @Nullable Object payload) {
        try {
            Looper looper = Looper.getMainLooper();
            if (looper != null && mainHandler().post(() -> {
                try {
                    Object current = PostTranslator.readComposeStateValue(stateHolder);
                    if (current == null || current instanceof FailedEntry) {
                        PostTranslator.writeComposeStateValue(stateHolder, payload);
                    }
                } catch (RuntimeException ignored) {
                }
            })) {
                return;
            }
        } catch (RuntimeException | LinkageError ignored) {
        }
        if (videoResultBuilderForTest != null || PostTranslator.composeBridgeForTest != null) {
            Object current = PostTranslator.readComposeStateValue(stateHolder);
            if (current == null || current instanceof FailedEntry) {
                PostTranslator.writeComposeStateValue(stateHolder, payload);
            }
        }
    }

    private static void runVideoTranslation(
            String stateKey,
            Object stateHolder,
            TranslationProvider provider,
            String visibleText,
            String origText,
            @Nullable Object origRange,
            @Nullable List<?> origEntities,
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
                String cachedDisplay = formatVideoResultIfValid(
                        cachedHit.result, visibleText, targetLanguage, bilingual, excluded
                );
                Object payload = cachedDisplay == null
                        ? VIDEO_SKIPPED
                        : buildTranslatedResult(cachedDisplay, origText, origRange, origEntities);
                postVideoState(stateHolder, payload);
                return;
            }

            // Confirm on-device off the UI thread so same-script target/excluded text avoids network calls.
            String platformDetected = LanguageDetector.detectWithPlatformClassifier(visibleText);
            if (platformDetected != null
                    && !TranslatorConfig.hasDistinctForeignScript(visibleText, targetLanguage, excluded)
                    && (TranslatorConfig.sameTranslationLanguage(platformDetected, targetLanguage)
                    || TranslatorConfig.isLanguageExcluded(platformDetected, excluded))) {
                postVideoState(stateHolder, VIDEO_SKIPPED);
                return;
            }
            String displayText = translateVideoText(provider, visibleText, targetLanguage, excluded, bilingual);
            Object payload = displayText == null
                    ? VIDEO_SKIPPED
                    : buildTranslatedResult(displayText, origText, origRange, origEntities);
            postVideoState(stateHolder, payload);
        } catch (Exception exception) {
            NewXLogger.printException(() -> "NewX video caption translation request failed", exception);
            postVideoState(stateHolder, new FailedEntry(System.currentTimeMillis()));
        } finally {
            VIDEO_IN_FLIGHT.remove(stateKey);
        }
    }

    private static void subscribeVideoEpoch() {
        Object holder = videoEpochState;
        if (holder == null) {
            synchronized (VIDEO_EPOCH) {
                holder = videoEpochState;
                if (holder == null) {
                    holder = PostTranslator.createComposeStateValue(VIDEO_EPOCH.get());
                    videoEpochState = holder;
                }
            }
        }
        PostTranslator.readComposeStateValue(holder);
    }

    private static String videoStateKey(
            TranslationProvider provider,
            String targetLanguage,
            boolean bilingual,
            String visibleText
    ) {
        return "V|" + provider.id() + "|" + provider.displayName() + "|" + targetLanguage
                + "|" + (bilingual ? "B" : "S") + "|" + visibleText.length()
                + ":" + Integer.toHexString(visibleText.hashCode());
    }

    @Nullable
    private static Object getExistingState(String stateKey) {
        synchronized (VIDEO_STATES) {
            return VIDEO_STATES.get(stateKey);
        }
    }

    private static Object getOrCreateState(String stateKey, @Nullable Object initialValue) {
        synchronized (VIDEO_STATES) {
            Object existing = VIDEO_STATES.get(stateKey);
            if (existing != null) return existing;
            Object created = PostTranslator.createComposeStateValue(initialValue);
            VIDEO_STATES.put(stateKey, created);
            return created;
        }
    }

    @Nullable
    private static VideoOriginal lookupOriginalBundle(@Nullable List<?> flatEntities) {
        if (flatEntities == null) return null;
        drainBundleRefs();
        return ORIGINAL_BUNDLES.get(new IdentityWeakRef(flatEntities, null));
    }

    private static void rememberOriginalBundle(List<?> translatedEntities, VideoOriginal original) {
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

    @FunctionalInterface
    interface VideoResultBuilderForTest {
        VideoCaptionResult build(
                String displayText,
                String origText,
                @Nullable Object origRange,
                @Nullable List<?> origEntities
        );
    }

    private static final class VideoOriginal {
        final String text;
        @Nullable
        final Object displayTextRange;
        @Nullable
        final List<?> entities;

        VideoOriginal(String text, @Nullable Object displayTextRange, @Nullable List<?> entities) {
            this.text = text;
            this.displayTextRange = displayTextRange;
            this.entities = entities;
        }
    }

    static final class VideoCaptionResult {
        final String text;
        @Nullable
        final Object displayTextRange;
        final List<?> entities;

        VideoCaptionResult(String text, @Nullable Object displayTextRange, List<?> entities) {
            this.text = text;
            this.displayTextRange = displayTextRange;
            this.entities = entities;
        }
    }

    private static final class FailedEntry {
        final long failedAtMs;

        FailedEntry(long failedAtMs) {
            this.failedAtMs = failedAtMs;
        }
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

    private static final class VideoTask implements Runnable {
        private final String stateKey;
        private final Runnable delegate;

        VideoTask(String stateKey, Runnable delegate) {
            this.stateKey = stateKey;
            this.delegate = delegate;
        }

        void onDropped() {
            VIDEO_IN_FLIGHT.remove(stateKey);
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
                if (dropped instanceof VideoTask task) {
                    task.onDropped();
                }
            }
            return offerFirst(runnable);
        }
    }

    private static final class VideoThreadFactory implements ThreadFactory {
        private final AtomicLong nextId = new AtomicLong();

        @Override
        public Thread newThread(Runnable runnable) {
            Thread thread = new Thread(runnable, "Piko-Translate-Video-" + nextId.incrementAndGet());
            thread.setDaemon(true);
            return thread;
        }
    }
}
