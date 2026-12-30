package app.morphe.extension.newx.translation;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.io.IOException;
import java.lang.ref.Reference;
import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.util.AbstractQueue;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.crimera.settings.SettingsUi;
import app.morphe.extension.crimera.theme.PikoTheme;
import app.morphe.extension.crimera.ui.ButtonView;
import app.morphe.extension.crimera.ui.TrayView;
import app.morphe.extension.newx.misc.NewXPostOptionActions;
import app.morphe.extension.newx.misc.NewXPostOptions;
import app.morphe.extension.newx.settings.NewXLogger;
import app.morphe.extension.newx.timeline.NewXTimelineFilter;
import app.morphe.extension.newx.utils.NewXUtils;
import app.morphe.extension.shared.StringRef;
import app.morphe.extension.shared.Utils;

/**
 * Runs the selected translation provider for NewX's "Translate" post-menu option, inline translate
 * button, and automatic post/reply translation across timelines, stacked comment lists,
 * notifications, and focused post details.
 */
public final class PostTranslator {
    public static final String MENU_SETTING = "newx.translation.menu_option";
    public static final String FORCE_BUTTON_SETTING = "newx.translation.force_button";
    public static final String INLINE_SETTING = "newx.translation.inline";
    public static final String AUTO_ALL_SETTING = "newx.translation.auto_all";
    public static final String AUTO_SETTING = "newx.translation.auto";
    public static final String PRETRANSLATE_HOLD_SETTING = "newx.translation.pretranslate_hold";
    public static final String FALLBACK_GOOGLE_SETTING = "newx.translation.fallback_google";
    public static final String BILINGUAL_SETTING = "newx.translation.bilingual";
    public static final String COMMUNITY_NOTES_AUTO_SETTING = "newx.translation.community_notes_auto";
    public static final String BIO_AUTO_SETTING = "newx.translation.bio_auto";
    public static final String NOTIFICATIONS_AUTO_SETTING = "newx.translation.notifications_auto";

    static final long RETRY_TTL_MS = 30_000L;
    static final long RATE_LIMIT_COOLDOWN_MS = 30_000L;
    static final long TRANSIENT_ERROR_COOLDOWN_MS = 10_000L;
    static final long PRETRANSLATE_HOLD_TIMEOUT_MS = 450L;

    private static final String OPTION_NAME = NewXPostOptionActions.TRANSLATE_ACTION;
    private static final String URT_POST_CLASS = "com.x.models.timelines.items.UrtTimelinePost";
    private static final String COMMUNITY_NOTE_AUTO_FLAG =
            "grok_translations_community_note_auto_translation_is_enabled";
    private static final String COMMUNITY_NOTE_TRANSLATION_FLAG =
            "grok_translations_community_note_translation_is_enabled";
    private static final String ANDROID_BIO_AUTO_FLAG =
            "grok_translations_android_bio_auto_translation_is_enabled";
    private static final int MAX_POLL_CHOICES = 4;
    private static final int TIMELINE_QUEUE_CAPACITY = 128;
    private static final int PREFETCH_QUEUE_CAPACITY = 64;
    private static final int PREFETCH_MAX_TRACKED_POSTS = 512;
    private static final int PREFETCH_LOOKAHEAD_POSTS = 30;
    private static final int PREFETCH_LOOKBEHIND_POSTS = 4;
    private static final int PREFETCH_MAX_REMAINING_BATCHES = 3;
    private static final int MAX_ACTIVE_TIMELINES = 4;
    private static final int PREFETCH_PRIORITY_BATCH_SIZE = 5;
    private static final int PREFETCH_BATCH_SIZE = 12;
    private static final int ON_SCREEN_BATCH_SIZE = 12;

    private static final Object DISK_CACHE_INIT_LOCK = new Object();
    private static volatile boolean diskCacheInitialized;
    private static final AtomicBoolean TLS_PREWARM_STARTED = new AtomicBoolean();
    private static volatile long testNowOverrideMs = -1L;
    static volatile AvailableBuilderForTest availableBuilderForTest;
    static volatile ComposeBridgeForTest composeBridgeForTest;
    static volatile PostDetailsBridgeForTest postDetailsBridgeForTest;
    static volatile TranslationProvider googleProviderForTest;
    static volatile TranslationProvider bingProviderForTest;

    private static volatile Handler mainHandler;
    private static volatile Object timelineEpochState;
    private static final AtomicLong TIMELINE_EPOCH = new AtomicLong();
    private static final AtomicLong PREFETCH_GENERATION = new AtomicLong();
    private static final AtomicLong NEXT_GENERATION = new AtomicLong();
    private static final Map<Object, Long> LATEST_GENERATION =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Set<Object> AUTO_TRANSLATION_STARTED =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private static final Set<Object> NOTIFICATION_PRESENTERS =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private static final ReferenceQueue<Object> AVAILABLE_REF_QUEUE = new ReferenceQueue<>();
    private static final ConcurrentHashMap<IdentityWeakRef, AvailableMeta> PIKO_AVAILABLE_META =
            new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Long> PROVIDER_COOLDOWN_UNTIL_MS =
            new ConcurrentHashMap<>();
    private static final LinkedHashMap<String, Object> TIMELINE_STATES =
            new LinkedHashMap<String, Object>(256, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Object> eldest) {
                    return size() > 1024;
                }
            };
    private static final Set<String> TIMELINE_IN_FLIGHT = ConcurrentHashMap.newKeySet();
    private static final Set<String> PREFETCH_IN_FLIGHT = ConcurrentHashMap.newKeySet();
    private static final ConcurrentHashMap<String, CompletableFuture<Void>> ACTIVE_PREFETCH_TEXT_KEYS =
            new ConcurrentHashMap<>();
    private static final List<TimelineSnapshot> ACTIVE_TIMELINES = new ArrayList<>(MAX_ACTIVE_TIMELINES);
    private static final Set<String> TIMELINE_AUTO_RETRIED = ConcurrentHashMap.newKeySet();
    private static final List<OnScreenBatchItem> PENDING_ON_SCREEN = new ArrayList<>();
    private static boolean onScreenFlushScheduled;
    private static final Object PREFETCH_LIST_LOCK = new Object();
    private static WeakReference<Object> LAST_PREFETCHED_LIST = new WeakReference<>(null);

    // Priority executor for user-initiated taps (inline translate button, post details, post-menu sheet).
    private static final ThreadPoolExecutor MANUAL_EXECUTOR = new ThreadPoolExecutor(
            2,
            2,
            30L,
            TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(),
            new TranslationThreadFactory("Piko-Translate-Manual-")
    );

    // Bounded LIFO executor for background timeline scrolling; drops oldest queued items cleanly.
    private static final ThreadPoolExecutor TIMELINE_EXECUTOR = new ThreadPoolExecutor(
            6,
            6,
            30L,
            TimeUnit.SECONDS,
            new BoundedLifoBlockingQueue(TIMELINE_QUEUE_CAPACITY),
            new TranslationThreadFactory("Piko-Translate-Timeline-"),
            (runnable, executor) -> {
                if (runnable instanceof InFlightTask task) task.onDropped();
            }
    );

    // Dedicated single-thread executor for <1ms timeline snapshot indexing and scroll lookahead scans.
    private static final ThreadPoolExecutor PREFETCH_SCAN_EXECUTOR = new ThreadPoolExecutor(
            1,
            1,
            30L,
            TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(),
            new TranslationThreadFactory("Piko-Translate-Scan-", Thread.NORM_PRIORITY - 1)
    );

    // Priority-ordered executor for background timeline batch prefetching (newest generation + lowest rank first).
    private static final ThreadPoolExecutor PREFETCH_EXECUTOR = new ThreadPoolExecutor(
            3,
            3,
            30L,
            TimeUnit.SECONDS,
            new BoundedPrefetchPriorityQueue(PREFETCH_QUEUE_CAPACITY),
            new TranslationThreadFactory("Piko-Translate-Prefetch-", Thread.NORM_PRIORITY - 1),
            (runnable, executor) -> {
                if (runnable instanceof PrefetchPriorityTask task) {
                    task.onDropped();
                } else if (runnable instanceof InFlightTask task) {
                    task.onDropped();
                }
            }
    );

    static {
        MANUAL_EXECUTOR.allowCoreThreadTimeOut(true);
        TIMELINE_EXECUTOR.allowCoreThreadTimeOut(true);
        PREFETCH_SCAN_EXECUTOR.allowCoreThreadTimeOut(true);
        PREFETCH_EXECUTOR.allowCoreThreadTimeOut(true);
        TranslationCache.addClearListener(PostTranslator::clearTimelineStates);
    }

    private PostTranslator() {
    }

    /** Patched to {@code true} at patch time by {@code TranslatorPatch}. */
    public static boolean isPatchEnabled() {
        return false;
    }

    /** Initializes disk cache and pre-warms TLS keep-alive sockets early on app startup. */
    public static void initOnAppCreate(@Nullable Context context) {
        try {
            if (context != null) {
                synchronized (DISK_CACHE_INIT_LOCK) {
                    if (!diskCacheInitialized) {
                        TranslationCache.initDiskCache(context);
                        diskCacheInitialized = true;
                    }
                }
            }
            if (isPatchEnabled() && autoTranslateEnabled() && TLS_PREWARM_STARTED.compareAndSet(false, true)) {
                PREFETCH_SCAN_EXECUTOR.execute(() -> {
                    try {
                        TranslationProvider provider = inlineTextProvider();
                        if (TranslatorConfig.GOOGLE_ID.equals(provider.id())) {
                            TranslationHttp.prewarmConnection(GoogleProvider.prewarmUrl());
                        } else if (TranslatorConfig.BING_ID.equals(provider.id())) {
                            TranslationHttp.prewarmConnection(BingProvider.prewarmUrl());
                        }
                    } catch (Throwable ignored) {
                    }
                });
            }
        } catch (Throwable ignored) {
        }
    }

    private static void ensureDiskCacheInitialized() {
        if (diskCacheInitialized) return;
        synchronized (DISK_CACHE_INIT_LOCK) {
            if (diskCacheInitialized) return;
            try {
                Context context = Utils.getContext();
                if (context != null) {
                    TranslationCache.initDiskCache(context);
                    diskCacheInitialized = true;
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static long nowMs() {
        long override = testNowOverrideMs;
        return override >= 0L ? override : System.currentTimeMillis();
    }

    static void setClockForTest(long nowMs) {
        testNowOverrideMs = nowMs;
    }

    static void resetClockForTest() {
        testNowOverrideMs = -1L;
    }

    private static Handler mainHandler() {
        Handler current = mainHandler;
        if (current == null) {
            current = new Handler(Looper.getMainLooper());
            mainHandler = current;
        }
        return current;
    }

    static void clearTimelineStates() {
        final List<Object> holders;
        synchronized (TIMELINE_STATES) {
            holders = new ArrayList<>(TIMELINE_STATES.values());
            TIMELINE_STATES.clear();
        }
        synchronized (PENDING_ON_SCREEN) {
            PENDING_ON_SCREEN.clear();
            onScreenFlushScheduled = false;
        }
        synchronized (PREFETCH_LIST_LOCK) {
            LAST_PREFETCHED_LIST = new WeakReference<>(null);
        }
        synchronized (ACTIVE_TIMELINES) {
            ACTIVE_TIMELINES.clear();
        }
        for (CompletableFuture<Void> pending : ACTIVE_PREFETCH_TEXT_KEYS.values()) {
            pending.complete(null);
        }
        ACTIVE_PREFETCH_TEXT_KEYS.clear();
        TIMELINE_IN_FLIGHT.clear();
        PREFETCH_IN_FLIGHT.clear();
        TIMELINE_AUTO_RETRIED.clear();
        AUTO_TRANSLATION_STARTED.clear();
        PROVIDER_COOLDOWN_UNTIL_MS.clear();
        long nextEpoch = TIMELINE_EPOCH.incrementAndGet();
        Object epochHolder = timelineEpochState;
        if (epochHolder != null) {
            postWriteComposeState(epochHolder, nextEpoch);
        }
        if (!holders.isEmpty()) {
            postResetComposeStates(holders);
        }
    }

    static void clearProviderCooldownsForTest() {
        PROVIDER_COOLDOWN_UNTIL_MS.clear();
        testNowOverrideMs = -1L;
        googleProviderForTest = null;
        bingProviderForTest = null;
    }

    static boolean isProviderInCooldownForTest(String providerId) {
        return isProviderInCooldownById(providerId);
    }

    private static boolean postToMainLooper(Runnable action) {
        try {
            Looper looper = Looper.getMainLooper();
            return looper != null && mainHandler().post(action);
        } catch (RuntimeException | LinkageError ignored) {
            // Pure-JVM unit tests have no Android Looper; live holders only exist on device.
            return false;
        }
    }

    private static void runOnMainOrTestBridge(Runnable action) {
        if (!postToMainLooper(action) && composeBridgeForTest != null) {
            action.run();
        }
    }

    static void postWriteComposeState(Object holder, @Nullable Object value) {
        if (holder == null) return;
        runOnMainOrTestBridge(() -> {
            try {
                writeComposeStateValue(holder, value);
            } catch (RuntimeException ignored) {
            }
        });
    }

    private static void postWriteComposeStateIfPending(Object holder, @Nullable Object value) {
        if (holder == null) return;
        runOnMainOrTestBridge(() -> {
            try {
                Object current = readComposeStateValue(holder);
                if (current == null || current instanceof FailedEntry) {
                    writeComposeStateValue(holder, value);
                }
            } catch (RuntimeException ignored) {
            }
        });
    }

    private static void subscribeTimelineEpoch() {
        Object holder = timelineEpochState;
        if (holder == null) {
            synchronized (TIMELINE_EPOCH) {
                holder = timelineEpochState;
                if (holder == null) {
                    holder = createComposeStateValue(TIMELINE_EPOCH.get());
                    timelineEpochState = holder;
                }
            }
        }
        readComposeStateValue(holder);
    }

    static void postResetComposeStates(List<Object> holders) {
        if (holders == null || holders.isEmpty()) return;
        runOnMainOrTestBridge(() -> {
            for (Object holder : holders) {
                try {
                    writeComposeStateValue(holder, null);
                } catch (RuntimeException ignored) {
                }
            }
        });
    }

    static Object createComposeStateValue(@Nullable Object initialValue) {
        ComposeBridgeForTest bridge = composeBridgeForTest;
        return bridge != null ? bridge.createState(initialValue) : createComposeState(initialValue);
    }

    static Object readComposeStateValue(Object stateHolder) {
        ComposeBridgeForTest bridge = composeBridgeForTest;
        return bridge != null ? bridge.readState(stateHolder) : readComposeState(stateHolder);
    }

    static void writeComposeStateValue(Object stateHolder, @Nullable Object newValue) {
        ComposeBridgeForTest bridge = composeBridgeForTest;
        if (bridge != null) {
            bridge.writeState(stateHolder, newValue);
        } else {
            writeComposeState(stateHolder, newValue);
        }
    }

    public static List<?> addOption(List<?> groups) {
        return NewXPostOptions.addOption(groups, OPTION_NAME, menuEnabled());
    }

    public static String labelFor(Object action, Object originalLabel) {
        if (isTranslateAction(action)) {
            return strOrFallback("piko_newx_translation_menu_action", "Translate");
        }
        return originalLabel instanceof String ? (String) originalLabel : null;
    }

    public static boolean usesIcon(Object action) {
        return isTranslateAction(action);
    }

    public static boolean handleOptionAction(Object presenter, Object action) {
        if (!isTranslateAction(action)) return false;

        try {
            NewXUtils.PresenterData presenterData = NewXUtils.findPresenterData(presenter, URT_POST_CLASS);
            Context context = presenterData.getContext();
            Object post = presenterData.getValue();
            if (context == null || post == null) {
                toastFallback("piko_newx_translation_error_no_post", "Could not find the selected post");
                return true;
            }

            Activity activity = NewXUtils.findUsableActivity(context);
            if (activity == null) {
                toastFallback("piko_newx_translation_error_no_screen", "Could not find the active screen");
                return true;
            }

            Object canonicalPost = readCanonicalPostOrNull(post);
            String rawText = canonicalPost != null ? readModelTextOrNull(canonicalPost) : null;
            if (rawText == null || rawText.trim().isEmpty()) {
                rawText = readPostTextOrNull(post);
            }
            String text = visibleText(canonicalPost, rawText);
            List<String> pollChoices = canonicalPost == null
                    ? Collections.emptyList()
                    : safeSnapshotPollChoices(readModelPollChoicesOrNull(canonicalPost));
            if ((text == null || text.trim().isEmpty()) && pollChoices.isEmpty()) {
                toastFallback("piko_newx_translation_error_no_text", "This post has no text to translate");
                return true;
            }
            Object idObject = canonicalPost != null ? readModelIdOrNull(canonicalPost) : null;
            if (idObject == null) idObject = readPostIdOrNull(post);
            String postId = NewXUtils.identifierToString(idObject);
            String sourceLanguage = canonicalPost == null
                    ? null
                    : normalizeLanguage(readModelSourceLanguageOrNull(canonicalPost));

            String finalText = text == null ? "" : text;
            NewXUtils.runOnUiThread(() -> showSheet(activity, finalText, pollChoices, postId, sourceLanguage));
            return true;
        } catch (IllegalAccessException | RuntimeException exception) {
            NewXLogger.printException(() -> "Failed to open NewX translation", exception);
            toastFallback("piko_newx_translation_error_generic", "Could not translate this post");
            return true;
        }
    }

    /** Returns true when this request was accepted in place of NewX's original Grok request. */
    public static boolean translate(Object presenter, Object callback) {
        if (!inlineEnabled()) return false;
        // A malformed caller should not silently route the action back to Grok.
        if (presenter == null || callback == null) return true;
        long generation = NEXT_GENERATION.incrementAndGet();
        LATEST_GENERATION.put(presenter, generation);
        try {
            Object postModel = readPostModelBridge(presenter);
            String text = visibleText(postModel, readTextBridge(presenter));
            String sourceLanguage = normalizeLanguage(readSourceLanguageBridge(presenter));
            List<String> pollChoices = safeSnapshotPollChoices(readPollChoicesOrEmptyBridge(presenter));
            if ((text == null || text.trim().isEmpty()) && pollChoices.isEmpty()) {
                throw new IOException("No translatable post text or poll choices");
            }

            final TranslationProvider provider = inlineTextProvider();
            final String postText = text == null ? "" : text;
            final String target = resolveTargetLanguage();
            final String source = effectiveSourceHint(
                    sourceLanguage,
                    postText,
                    pollChoices,
                    target,
                    Collections.emptySet()
            );

            PostTranslationOutput cached = buildCachedPostOutput(
                    provider,
                    postText,
                    pollChoices,
                    source,
                    target
            );
            if (cached != null) {
                clearGeneration(presenter, generation);
                deliverTranslationCompleted(callback, postModel, postText, cached, source, target);
                return true;
            }

            publishLoadingBridge(callback);
            final List<String> choices = pollChoices;
            final Object originalPostModel = postModel;
            MANUAL_EXECUTOR.execute(() -> translateRequest(
                    presenter,
                    callback,
                    generation,
                    provider,
                    originalPostModel,
                    postText,
                    choices,
                    target,
                    source
            ));
        } catch (Exception exception) {
            finishWithError(presenter, callback, generation, exception);
        }
        return true;
    }

    /** Keeps NewX's native eligibility result unless force-show or auto-translate is enabled. */
    public static boolean shouldShowButton(boolean original) {
        return original || forceButtonEnabled() || autoTranslateEnabled();
    }

    /** Keeps NewX's Grok UI enabled when its original flag is set or a forced or inline translation is active. */
    public static boolean shouldEnableFeature(boolean original) {
        return original || forceButtonEnabled() || inlineEnabled();
    }

    /** Keeps NewX's poll translation enabled when its original flag is set or inline translation is active. */
    public static boolean shouldEnablePollTranslation(boolean original) {
        return original || inlineEnabled();
    }

    /** Hides X's remote Grok settings gear on post details while inline/auto translation replaces it. */
    public static boolean useOriginalSettings(boolean original) {
        return original && !inlineEnabled();
    }

    /** Hides X's remote Grok auto-translate settings gear on timeline/comment cards when replaced. */
    public static boolean useTimelineOriginalSettings(boolean original) {
        return original && !inlineEnabled();
    }

    /** Ensures X 12.51's off-composition timeline fast-path still creates grok/c when auto-translate is on. */
    public static boolean shouldCreateTimelineTranslator(boolean original) {
        return original || autoTranslateEnabled() || notificationsAutoTranslateEnabled();
    }

    /** Prevents grok/r from locking into server Grok's pre-translated Available when inline/auto is active. */
    public static boolean shouldUseServerAvailable(boolean original) {
        return original && !inlineEnabled();
    }

    /**
     * Synchronously resolves a cached provider translation for focused post detail initialization
     * ({@code grok/r.<init>}) so already-translated posts open straight into {@code Completed}
     * without a frame of untranslated text.
     */
    @Nullable
    public static Object resolveDetailInitialTranslation(
            @Nullable Object presenter,
            @Nullable Object originalTranslation
    ) {
        ensureDiskCacheInitialized();
        if (!inlineEnabled()) return originalTranslation;
        if (!autoTranslateEnabled() || presenter == null) return null;
        try {
            Object post = readOrNull(() -> readPostModel(presenter));
            if (post == null) return null;
            String source = normalizeLanguage(readModelSourceLanguageOrNull(post));
            String target = resolveTargetLanguage();
            String text = visibleText(post, readModelTextOrNull(post));
            List<String> pollChoices = safeSnapshotPollChoices(readModelPollChoicesOrNull(post));
            return resolveDetailInitialForTest(
                    post,
                    text,
                    source,
                    pollChoices,
                    target,
                    inlineTextProvider(),
                    bilingualEnabled(),
                    TranslatorConfig.shared().excludedLanguages(),
                    originalTranslation
            );
        } catch (RuntimeException exception) {
            NewXLogger.printException(() -> "NewX detail initial translation lookup failed", exception);
            return null;
        }
    }

    @Nullable
    static Object resolveDetailInitialForTest(
            @Nullable Object post,
            @Nullable String text,
            @Nullable String source,
            List<String> pollChoices,
            String target,
            TranslationProvider provider,
            boolean bilingual,
            Set<String> excluded,
            @Nullable Object originalTranslation
    ) {
        if (!inlineEnabled()) return originalTranslation;
        if (!autoTranslateEnabled()) return null;
        List<String> choices = pollChoices == null ? Collections.emptyList() : pollChoices;
        if ((text == null || text.trim().isEmpty()) && choices.isEmpty()) {
            return null;
        }
        String postText = text == null ? "" : text;
        String normalizedSource = normalizeLanguage(source);
        if (!shouldAutoTranslate(normalizedSource, postText, choices, target, excluded)) {
            return null;
        }
        String sourceHint = effectiveSourceHint(normalizedSource, postText, choices, target, excluded);
        return buildCachedTimelineAvailable(
                provider, post, postText, choices, sourceHint, target, bilingual
        );
    }

    /** Forces GraphQL translation flags on when the corresponding surface auto-translate toggle is on. */
    public static boolean overrideSurfaceFeatureFlag(String key, boolean original) {
        if (original || key == null) return original;
        if (COMMUNITY_NOTE_AUTO_FLAG.equals(key) || COMMUNITY_NOTE_TRANSLATION_FLAG.equals(key)) {
            return communityNotesAutoTranslateEnabled();
        }
        if (ANDROID_BIO_AUTO_FLAG.equals(key)) {
            return bioAutoTranslateEnabled();
        }
        return false;
    }

    public static boolean shouldEnableCommunityNoteAutoTranslate(boolean original) {
        return original || communityNotesAutoTranslateEnabled();
    }

    public static boolean shouldEnableBioAutoTranslate(boolean original) {
        return original || bioAutoTranslateEnabled();
    }

    public static boolean shouldEnableNotificationsAutoTranslate(boolean original) {
        return original || notificationsAutoTranslateEnabled();
    }

    /** Marks a grok/c presenter constructed for a notification item so notifications_auto can drive it independently. */
    public static void markNotificationPresenter(Object presenter) {
        if (presenter != null) NOTIFICATION_PRESENTERS.add(presenter);
    }

    /** Master toggle: enables auto-translation across every supported surface in the app. */
    public static boolean autoTranslateAllEnabled() {
        ensureDiskCacheInitialized();
        return SettingsRegistry.getBooleanOrDefault(AUTO_ALL_SETTING, false);
    }

    /** True when the user asked for every non-target-language post to be translated automatically. */
    public static boolean autoTranslateEnabled() {
        ensureDiskCacheInitialized();
        return autoTranslateAllEnabled() || SettingsRegistry.getBooleanOrDefault(AUTO_SETTING, false);
    }

    /** True when background timeline loads should briefly wait for the top posts to pre-translate. */
    public static boolean pretranslateHoldEnabled() {
        return SettingsRegistry.getBooleanOrDefault(PRETRANSLATE_HOLD_SETTING, true);
    }

    static boolean fallbackGoogleEnabled() {
        return SettingsRegistry.getBooleanOrDefault(FALLBACK_GOOGLE_SETTING, true);
    }

    static boolean bilingualEnabled() {
        return SettingsRegistry.getBooleanOrDefault(BILINGUAL_SETTING, false);
    }

    public static boolean communityNotesAutoTranslateEnabled() {
        return autoTranslateAllEnabled()
                || SettingsRegistry.getBooleanOrDefault(COMMUNITY_NOTES_AUTO_SETTING, false);
    }

    public static boolean bioAutoTranslateEnabled() {
        return autoTranslateAllEnabled()
                || SettingsRegistry.getBooleanOrDefault(BIO_AUTO_SETTING, false);
    }

    public static boolean notificationsAutoTranslateEnabled() {
        return autoTranslateAllEnabled()
                || SettingsRegistry.getBooleanOrDefault(NOTIFICATIONS_AUTO_SETTING, false);
    }

    /**
     * Resolves provider-backed automatic translation for X's timeline, stacked comment-list, and
     * notification translation presenter (`grok/c`). When active and the post language differs from
     * the target (or has a distinct foreign script when X reports `und`/`qst`), subscribes the
     * composable to a per-post Compose MutableState and returns a synthesized Available model as
     * soon as the selected provider completes (or synchronously on cache hit).
     */
    public static Object resolveTimelineTranslation(Object timelinePresenter, Object originalTranslation) {
        if (timelinePresenter == null) return originalTranslation;
        ensureDiskCacheInitialized();
        boolean active = autoTranslateEnabled()
                || (notificationsAutoTranslateEnabled() && NOTIFICATION_PRESENTERS.contains(timelinePresenter));
        if (!active) {
            // If this presenter previously subscribed to timeline epochs, stay subscribed so toggling
            // auto-translate back on or off invalidates cleanly.
            Object existingEpoch = timelineEpochState;
            if (existingEpoch != null) {
                try {
                    readComposeStateValue(existingEpoch);
                } catch (RuntimeException ignored) {
                }
            }
            return originalTranslation;
        }
        try {
            subscribeTimelineEpoch();
            Object post = readTimelinePostModel(timelinePresenter);
            if (post == null) return originalTranslation;

            String source = normalizeLanguage(readModelSourceLanguageOrNull(post));
            String target = resolveTargetLanguage();
            String text = visibleText(post, readModelTextOrNull(post));
            List<String> pollChoices = safeSnapshotPollChoices(readModelPollChoicesOrNull(post));
            String postId = NewXUtils.identifierToString(readModelIdOrNull(post));
            return resolveTimelinePost(
                    post,
                    postId,
                    text,
                    source,
                    pollChoices,
                    target,
                    inlineTextProvider(),
                    bilingualEnabled(),
                    TranslatorConfig.shared().excludedLanguages(),
                    originalTranslation
            );
        } catch (RuntimeException exception) {
            NewXLogger.printException(() -> "NewX timeline auto-translation failed", exception);
            return originalTranslation;
        }
    }

    @Nullable
    static Object resolveTimelinePostForTest(
            @Nullable Object post,
            @Nullable String postId,
            @Nullable String postText,
            @Nullable String sourceLanguage,
            List<String> pollChoices,
            String targetLanguage,
            TranslationProvider provider,
            boolean bilingual,
            Set<String> excluded,
            @Nullable Object originalTranslation
    ) {
        return resolveTimelinePost(
                post,
                postId,
                postText,
                normalizeLanguage(sourceLanguage),
                safeSnapshotPollChoices(pollChoices),
                targetLanguage,
                provider,
                bilingual,
                excluded,
                originalTranslation
        );
    }

    @Nullable
    private static Object resolveTimelinePost(
            @Nullable Object post,
            @Nullable String postId,
            @Nullable String text,
            @Nullable String source,
            List<String> pollChoices,
            String target,
            TranslationProvider provider,
            boolean bilingual,
            Set<String> excluded,
            @Nullable Object originalTranslation
    ) {
        if ((text == null || text.trim().isEmpty()) && pollChoices.isEmpty()) {
            return originalTranslation;
        }
        String postText = text == null ? "" : text;
        if (!shouldAutoTranslate(source, postText, pollChoices, target, excluded)) {
            notifyVisiblePostRendered(postId, postText);
            return originalTranslation;
        }
        notifyVisiblePostRendered(postId, postText);
        String sourceHint = effectiveSourceHint(source, postText, pollChoices, target, excluded);
        String stateKey = timelineStateKey(provider, target, bilingual, postId, postText);

        Object stateHolder = getExistingTimelineState(stateKey);
        if (stateHolder != null) {
            Object current = readComposeStateValue(stateHolder);
            if (current instanceof FailedEntry failed) {
                if (nowMs() - failed.failedAtMs < RETRY_TTL_MS) {
                    return originalTranslation;
                }
            } else if (current != null) {
                return current;
            }
        }
        Object cachedAvailable = buildCachedTimelineAvailable(
                provider, post, postText, pollChoices, sourceHint, target, bilingual
        );
        if (cachedAvailable != null) {
            if (stateHolder == null) {
                stateHolder = getOrCreateTimelineState(stateKey, cachedAvailable);
                Object existingValue = readComposeStateValue(stateHolder);
                if (existingValue == null || existingValue instanceof FailedEntry) {
                    postWriteComposeState(stateHolder, cachedAvailable);
                }
            } else {
                postWriteComposeState(stateHolder, cachedAvailable);
            }
            return cachedAvailable;
        }
        if (stateHolder == null) {
            stateHolder = getOrCreateTimelineState(stateKey, null);
        }
        readComposeStateValue(stateHolder);

        Object lateAvailable = buildCachedTimelineAvailable(
                provider, post, postText, pollChoices, sourceHint, target, bilingual
        );
        if (lateAvailable != null) {
            postWriteComposeStateIfPending(stateHolder, lateAvailable);
            return lateAvailable;
        }

        if (pollChoices.isEmpty() && isTextPrefetchActive(provider, postText, target)) {
            return null;
        }

        if (TIMELINE_IN_FLIGHT.add(stateKey)) {
            if (provider.supportsNativeBatch() && pollChoices.isEmpty()) {
                enqueueOnScreenBatchItem(new OnScreenBatchItem(
                        stateKey,
                        stateHolder,
                        provider,
                        post,
                        postText,
                        sourceHint,
                        target,
                        bilingual
                ));
            } else {
                final Object targetHolder = stateHolder;
                submitInFlightTask(
                        TIMELINE_EXECUTOR,
                        TIMELINE_IN_FLIGHT,
                        Collections.singletonList(stateKey),
                        () -> runTimelineTranslation(
                                stateKey, targetHolder, provider, post, postText,
                                pollChoices, sourceHint, target, bilingual
                        )
                );
            }
        }
        return null;
    }

    /**
     * Proactively prefetches translations for upcoming posts and quoted posts in {@code timelineItems}
     * on {@link #PREFETCH_EXECUTOR}, tracking up to {@value #PREFETCH_MAX_TRACKED_POSTS} entries for
     * rolling scroll-ahead pre-translation and briefly holding background feed emissions when
     * {@link #pretranslateHoldEnabled()} is active.
     */
    public static void prefetchTimelineItems(@Nullable Object timelineItems) {
        if (!isPatchEnabled() || timelineItems == null || !(timelineItems instanceof Iterable<?>)) {
            return;
        }
        ensureDiskCacheInitialized();
        if (!autoTranslateEnabled()) return;

        synchronized (PREFETCH_LIST_LOCK) {
            if (LAST_PREFETCHED_LIST.get() == timelineItems) return;
            LAST_PREFETCHED_LIST = new WeakReference<>(timelineItems);
        }

        if (pretranslateHoldEnabled() && !isMainThread()) {
            scanAndPrefetchTimelineInternal(
                    timelineItems,
                    true,
                    PRETRANSLATE_HOLD_TIMEOUT_MS,
                    PREFETCH_EXECUTOR
            );
            return;
        }

        try {
            PREFETCH_SCAN_EXECUTOR.execute(() -> scanAndPrefetchTimelineInternal(
                    timelineItems,
                    false,
                    0L,
                    PREFETCH_EXECUTOR
            ));
        } catch (RuntimeException ignored) {
        }
    }

    static boolean isMainThread() {
        try {
            Looper mainLooper = Looper.getMainLooper();
            return mainLooper != null && Looper.myLooper() == mainLooper;
        } catch (RuntimeException | LinkageError ignored) {
            return false;
        }
    }

    private static void scanAndPrefetchTimelineInternal(
            Object timelineItems,
            boolean awaitPriorityHold,
            long holdTimeoutMs,
            Executor prefetchExecutor
    ) {
        try {
            if (!autoTranslateEnabled()) return;
            TranslationProvider provider = inlineTextProvider();
            String target = resolveTargetLanguage();
            if (target == null || target.isEmpty()) return;
            boolean bilingual = bilingualEnabled();
            Set<String> excluded = TranslatorConfig.shared().excludedLanguages();

            List<NewXTimelineFilter.PrefetchPostEntry> rawEntries = new ArrayList<>();
            NewXTimelineFilter.extractTimelineEntriesForPrefetch(
                    timelineItems,
                    rawEntries,
                    PREFETCH_MAX_TRACKED_POSTS
            );
            if (rawEntries.isEmpty()) return;

            TimelineSnapshot snapshot = buildTimelineSnapshot(
                    rawEntries,
                    PRODUCTION_POST_READER,
                    PRODUCTION_QUOTED_READER
            );
            if (snapshot.entries.isEmpty()) return;
            registerActiveTimelineSnapshot(snapshot);
            snapshot.lastLookaheadAnchor.set(0);

            CompletableFuture<Void> priorityFuture = prefetchWindowFromSnapshot(
                    snapshot,
                    0,
                    provider,
                    target,
                    bilingual,
                    excluded,
                    prefetchExecutor
            );
            if (awaitPriorityHold && priorityFuture != null && holdTimeoutMs > 0L) {
                try {
                    priorityFuture.get(holdTimeoutMs, TimeUnit.MILLISECONDS);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                } catch (TimeoutException | ExecutionException ignored) {
                }
            }
        } catch (RuntimeException ignored) {
        }
    }

    static void prefetchPairedEntriesForTest(
            List<PrefetchPostInput> posts,
            @Nullable List<String> quotedVisibleTexts,
            @Nullable List<String> nestedQuotedVisibleTexts,
            TranslationProvider provider,
            String targetLanguage,
            boolean bilingual,
            Set<String> excluded,
            Executor executor
    ) {
        List<TrackedEntry> entries = new ArrayList<>(posts.size());
        for (int i = 0; i < posts.size(); i++) {
            PrefetchPostInput input = posts.get(i);
            String q = (quotedVisibleTexts != null && i < quotedVisibleTexts.size())
                    ? quotedVisibleTexts.get(i) : null;
            String nq = (nestedQuotedVisibleTexts != null && i < nestedQuotedVisibleTexts.size())
                    ? nestedQuotedVisibleTexts.get(i) : null;
            entries.add(new TrackedEntry(
                    input,
                    input.postId,
                    input.text == null ? "" : input.text,
                    normalizeLanguage(input.sourceLanguage),
                    safeSnapshotPollChoices(input.pollChoices),
                    q,
                    nq
            ));
        }
        TimelineSnapshot snapshot = buildSnapshotFromTrackedEntries(entries);
        registerActiveTimelineSnapshot(snapshot);
        snapshot.lastLookaheadAnchor.set(0);
        prefetchWindowFromSnapshot(snapshot, 0, provider, targetLanguage, bilingual, excluded, executor);
    }

    static void prefetchTimelineWithHoldForTest(
            List<PrefetchPostInput> posts,
            TranslationProvider provider,
            String targetLanguage,
            boolean bilingual,
            Set<String> excluded,
            boolean holdEnabled,
            long holdTimeoutMs,
            boolean simulateMainThread,
            Executor scanExecutor,
            Executor prefetchExecutor
    ) {
        List<TrackedEntry> entries = new ArrayList<>(posts.size());
        for (PrefetchPostInput input : posts) {
            entries.add(new TrackedEntry(
                    input,
                    input.postId,
                    input.text == null ? "" : input.text,
                    normalizeLanguage(input.sourceLanguage),
                    safeSnapshotPollChoices(input.pollChoices),
                    null,
                    null
            ));
        }
        TimelineSnapshot snapshot = buildSnapshotFromTrackedEntries(entries);
        registerActiveTimelineSnapshot(snapshot);
        snapshot.lastLookaheadAnchor.set(0);

        if (holdEnabled && !simulateMainThread) {
            CompletableFuture<Void> priorityFuture = prefetchWindowFromSnapshot(
                    snapshot, 0, provider, targetLanguage, bilingual, excluded, prefetchExecutor
            );
            if (priorityFuture != null && holdTimeoutMs > 0L) {
                try {
                    priorityFuture.get(holdTimeoutMs, TimeUnit.MILLISECONDS);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                } catch (TimeoutException | ExecutionException ignored) {
                }
            }
            return;
        }

        scanExecutor.execute(() -> prefetchWindowFromSnapshot(
                snapshot, 0, provider, targetLanguage, bilingual, excluded, prefetchExecutor
        ));
    }

    private static void registerActiveTimelineSnapshot(TimelineSnapshot snapshot) {
        synchronized (ACTIVE_TIMELINES) {
            ACTIVE_TIMELINES.add(0, snapshot);
            while (ACTIVE_TIMELINES.size() > MAX_ACTIVE_TIMELINES) {
                ACTIVE_TIMELINES.remove(ACTIVE_TIMELINES.size() - 1);
            }
        }
    }

    private static TimelineSnapshot buildTimelineSnapshot(
            List<NewXTimelineFilter.PrefetchPostEntry> rawEntries,
            CanonicalPostReader postReader,
            QuotedPostReader quotedReader
    ) {
        List<TrackedEntry> entries = new ArrayList<>(rawEntries.size());
        for (NewXTimelineFilter.PrefetchPostEntry raw : rawEntries) {
            if (raw == null) continue;
            try {
                Object post = raw.canonicalPost;
                String postText = "";
                String source = null;
                List<String> pollChoices = Collections.emptyList();
                String postId = null;
                if (post != null) {
                    String rawText = postReader.text(post);
                    String visible = postReader.visibleText(post, rawText);
                    postText = visible == null ? "" : visible;
                    source = normalizeLanguage(postReader.sourceLanguage(post));
                    pollChoices = safeSnapshotPollChoices(postReader.pollChoices(post));
                    postId = NewXUtils.identifierToString(postReader.postId(post));
                }
                String quotedVisible = raw.quotedPost != null ? quotedReader.visibleText(raw.quotedPost) : null;
                String nestedVisible = (raw.nestedQuotedPost != null && QuotedPostTranslator.isNestedEnabled())
                        ? quotedReader.visibleText(raw.nestedQuotedPost)
                        : null;
                entries.add(new TrackedEntry(
                        post, postId, postText, source, pollChoices, quotedVisible, nestedVisible
                ));
            } catch (RuntimeException ignored) {
            }
        }
        return buildSnapshotFromTrackedEntries(entries);
    }

    private static TimelineSnapshot buildSnapshotFromTrackedEntries(List<TrackedEntry> entries) {
        Map<String, Integer> idToIndex = new HashMap<>(entries.size() * 2);
        Map<String, Integer> textSigToIndex = new HashMap<>(entries.size() * 2);
        for (int i = 0; i < entries.size(); i++) {
            TrackedEntry entry = entries.get(i);
            if (entry.postId != null && !entry.postId.isEmpty()) {
                idToIndex.putIfAbsent(entry.postId, i);
            }
            if (entry.textSig != null) {
                textSigToIndex.putIfAbsent(entry.textSig, i);
            }
            if (entry.quotedSig != null) {
                textSigToIndex.putIfAbsent(entry.quotedSig, i);
            }
            if (entry.nestedQuotedSig != null) {
                textSigToIndex.putIfAbsent(entry.nestedQuotedSig, i);
            }
        }
        return new TimelineSnapshot(entries, idToIndex, textSigToIndex);
    }

    static void notifyVisiblePostRendered(@Nullable String postId, @Nullable String visibleText) {
        if (!isPatchEnabled() || !autoTranslateEnabled()) return;
        notifyVisiblePostRenderedWithExecutor(
                postId,
                visibleText,
                PREFETCH_SCAN_EXECUTOR,
                PREFETCH_EXECUTOR,
                null,
                null,
                false,
                null
        );
    }

    static void notifyVisiblePostRenderedForTest(
            @Nullable String postId,
            @Nullable String visibleText,
            TranslationProvider provider,
            String targetLanguage,
            boolean bilingual,
            Set<String> excluded,
            Executor scanExecutor,
            Executor prefetchExecutor
    ) {
        notifyVisiblePostRenderedWithExecutor(
                postId,
                visibleText,
                scanExecutor,
                prefetchExecutor,
                provider,
                targetLanguage,
                bilingual,
                excluded
        );
    }

    private static void notifyVisiblePostRenderedWithExecutor(
            @Nullable String postId,
            @Nullable String visibleText,
            Executor scanExecutor,
            Executor prefetchExecutor,
            @Nullable TranslationProvider overrideProvider,
            @Nullable String overrideTarget,
            boolean overrideBilingual,
            @Nullable Set<String> overrideExcluded
    ) {
        TimelineSnapshot matchedSnapshot = null;
        int matchedIndex = -1;
        String textSig = textSignature(visibleText);
        synchronized (ACTIVE_TIMELINES) {
            if (ACTIVE_TIMELINES.isEmpty()) return;
            for (TimelineSnapshot snapshot : ACTIVE_TIMELINES) {
                Integer idx = (postId != null && !postId.isEmpty()) ? snapshot.idToIndex.get(postId) : null;
                if (idx == null && textSig != null) {
                    idx = snapshot.textSigToIndex.get(textSig);
                }
                if (idx != null) {
                    matchedSnapshot = snapshot;
                    matchedIndex = idx;
                    break;
                }
            }
        }
        if (matchedSnapshot == null || matchedIndex < 0) return;

        int lastAnchor = matchedSnapshot.lastLookaheadAnchor.get();
        int lastEnd = matchedSnapshot.lastPrefetchedEnd.get();
        boolean shouldTrigger = lastAnchor < 0
                || Math.abs(matchedIndex - lastAnchor) >= 2
                || (matchedIndex + PREFETCH_LOOKAHEAD_POSTS > lastEnd
                && lastEnd < matchedSnapshot.entries.size() - 1);
        if (!shouldTrigger) return;

        TranslationProvider provider = overrideProvider != null ? overrideProvider : inlineTextProvider();
        if (overrideProvider == null && areAllOrderedProvidersInCooldown(provider)) {
            return;
        }
        if (!matchedSnapshot.lastLookaheadAnchor.compareAndSet(lastAnchor, matchedIndex)) {
            return;
        }

        final TimelineSnapshot targetSnapshot = matchedSnapshot;
        final int anchor = matchedIndex;
        try {
            scanExecutor.execute(() -> {
                try {
                    if (overrideProvider == null && !autoTranslateEnabled()) return;
                    String target = overrideTarget != null ? overrideTarget : resolveTargetLanguage();
                    if (target == null || target.isEmpty()) return;
                    boolean bilingual = overrideProvider != null ? overrideBilingual : bilingualEnabled();
                    Set<String> excluded = overrideExcluded != null
                            ? overrideExcluded
                            : TranslatorConfig.shared().excludedLanguages();
                    prefetchWindowFromSnapshot(
                            targetSnapshot,
                            anchor,
                            provider,
                            target,
                            bilingual,
                            excluded,
                            prefetchExecutor
                    );
                } catch (RuntimeException ignored) {
                }
            });
        } catch (RuntimeException ignored) {
        }
    }

    private static boolean areAllOrderedProvidersInCooldown(TranslationProvider primary) {
        for (TranslationProvider candidate : orderedProvidersForRequest(primary)) {
            if (!isProviderInCooldown(candidate)) {
                return false;
            }
        }
        return true;
    }

    @Nullable
    private static CompletableFuture<Void> prefetchWindowFromSnapshot(
            TimelineSnapshot snapshot,
            int anchorIndex,
            TranslationProvider provider,
            String targetLanguage,
            boolean bilingual,
            Set<String> excluded,
            Executor executor
    ) {
        List<TrackedEntry> entries = snapshot.entries;
        int n = entries.size();
        if (n == 0) return null;

        long startEpoch = TranslationCache.currentEpoch();
        long generation = PREFETCH_GENERATION.incrementAndGet();
        int clampedAnchor = Math.max(0, Math.min(anchorIndex, n - 1));
        int maxTextItems = PREFETCH_PRIORITY_BATCH_SIZE
                + PREFETCH_MAX_REMAINING_BATCHES * PREFETCH_BATCH_SIZE;

        boolean mixedBatch = provider.supportsMixedLanguageBatch();
        boolean quotedEnabled = QuotedPostTranslator.isEnabled();
        boolean nestedEnabled = QuotedPostTranslator.isNestedEnabled();

        List<PrefetchTextItem> textItems = new ArrayList<>();
        List<PrefetchCandidate> earlyPollCandidates = new ArrayList<>();
        List<PrefetchCandidate> latePollCandidates = new ArrayList<>();
        List<String> separateQuotedTexts = new ArrayList<>();
        Set<String> seenStateKeys = new HashSet<>();
        Set<String> seenQuotedKeys = new HashSet<>();

        int firstUncachedIdx = -1;
        int lastReachedIdx = clampedAnchor;

        for (int i = clampedAnchor; i < n; i++) {
            lastReachedIdx = i;
            boolean addedThisEntry = collectSnapshotEntry(
                    entries.get(i),
                    provider,
                    targetLanguage,
                    bilingual,
                    excluded,
                    mixedBatch,
                    quotedEnabled,
                    nestedEnabled,
                    seenStateKeys,
                    seenQuotedKeys,
                    textItems,
                    earlyPollCandidates,
                    latePollCandidates,
                    separateQuotedTexts
            );
            if (addedThisEntry && firstUncachedIdx < 0) {
                firstUncachedIdx = i;
            }
            if (textItems.size() >= maxTextItems) {
                break;
            }
            if (firstUncachedIdx >= 0 && (i - firstUncachedIdx) >= PREFETCH_LOOKAHEAD_POSTS) {
                break;
            }
        }

        final int reached = lastReachedIdx;
        snapshot.lastPrefetchedEnd.updateAndGet(prev -> Math.max(prev, reached));

        int lookbehindStart = Math.max(0, clampedAnchor - PREFETCH_LOOKBEHIND_POSTS);
        for (int i = clampedAnchor - 1; i >= lookbehindStart && textItems.size() < maxTextItems; i--) {
            collectSnapshotEntry(
                    entries.get(i),
                    provider,
                    targetLanguage,
                    bilingual,
                    excluded,
                    mixedBatch,
                    quotedEnabled,
                    nestedEnabled,
                    seenStateKeys,
                    seenQuotedKeys,
                    textItems,
                    earlyPollCandidates,
                    latePollCandidates,
                    separateQuotedTexts
            );
        }

        return dispatchPrefetchBatches(
                textItems,
                earlyPollCandidates,
                latePollCandidates,
                separateQuotedTexts,
                executor,
                provider,
                targetLanguage,
                bilingual,
                startEpoch,
                generation
        );
    }

    private static boolean collectSnapshotEntry(
            TrackedEntry entry,
            TranslationProvider provider,
            String targetLanguage,
            boolean bilingual,
            Set<String> excluded,
            boolean mixedBatch,
            boolean quotedEnabled,
            boolean nestedEnabled,
            Set<String> seenStateKeys,
            Set<String> seenQuotedKeys,
            List<PrefetchTextItem> textItems,
            List<PrefetchCandidate> earlyPollCandidates,
            List<PrefetchCandidate> latePollCandidates,
            List<String> separateQuotedTexts
    ) {
        boolean collected = false;
        String postText = entry.visibleText;
        List<String> pollChoices = entry.pollChoices;
        if ((!postText.trim().isEmpty() || !pollChoices.isEmpty())
                && shouldAutoTranslate(entry.sourceLanguage, postText, pollChoices, targetLanguage, excluded)) {
            String sourceHint = effectiveSourceHint(
                    entry.sourceLanguage, postText, pollChoices, targetLanguage, excluded
            );
            String stateKey = timelineStateKey(provider, targetLanguage, bilingual, entry.postId, postText);
            if (seenStateKeys.add(stateKey)
                    && !TIMELINE_IN_FLIGHT.contains(stateKey)
                    && !PREFETCH_IN_FLIGHT.contains(stateKey)) {
                Object originalPost = entry.postRef != null ? entry.postRef.get() : null;
                PostTranslationOutput cached = buildCachedPostOutput(
                        provider, postText, pollChoices, sourceHint, targetLanguage
                );
                if (cached != null) {
                    publishPrefetchedOutputIfWaiting(stateKey, originalPost, postText, sourceHint, bilingual, cached);
                } else if (pollChoices.isEmpty()) {
                    if (!isTextPrefetchActive(provider, postText, targetLanguage)) {
                        textItems.add(new PrefetchTextItem(
                                stateKey,
                                entry.postRef,
                                null,
                                postText,
                                sourceHint,
                                targetLanguage,
                                bilingual,
                                false
                        ));
                        collected = true;
                    }
                } else {
                    PrefetchCandidate pollCandidate = new PrefetchCandidate(
                            stateKey, originalPost, postText, pollChoices, sourceHint, targetLanguage, bilingual
                    );
                    if (textItems.size() < PREFETCH_PRIORITY_BATCH_SIZE) {
                        earlyPollCandidates.add(pollCandidate);
                    } else {
                        latePollCandidates.add(pollCandidate);
                    }
                    collected = true;
                }
            }
        }

        if (quotedEnabled && collectQuotedPrefetchText(
                entry.quotedVisible,
                provider,
                targetLanguage,
                bilingual,
                excluded,
                mixedBatch,
                seenQuotedKeys,
                textItems,
                separateQuotedTexts
        )) {
            collected = true;
        }
        if (nestedEnabled && collectQuotedPrefetchText(
                entry.nestedQuotedVisible,
                provider,
                targetLanguage,
                bilingual,
                excluded,
                mixedBatch,
                seenQuotedKeys,
                textItems,
                separateQuotedTexts
        )) {
            collected = true;
        }
        return collected;
    }

    private static boolean collectQuotedPrefetchText(
            @Nullable String visible,
            TranslationProvider provider,
            String targetLanguage,
            boolean bilingual,
            Set<String> excluded,
            boolean mixedBatch,
            Set<String> seenQuotedKeys,
            List<PrefetchTextItem> textItems,
            List<String> separateQuotedTexts
    ) {
        if (!QuotedPostTranslator.shouldAutoTranslateQuotedText(visible, targetLanguage, excluded)) {
            return false;
        }
        if (QuotedPostTranslator.isCachedOrInFlight(provider, visible, targetLanguage, bilingual)) {
            return false;
        }
        String qKey = QuotedPostTranslator.quotedPrefetchKey(provider, targetLanguage, bilingual, visible);
        if (!seenQuotedKeys.add(qKey) || PREFETCH_IN_FLIGHT.contains(qKey)) {
            return false;
        }
        if (isTextPrefetchActive(provider, visible, targetLanguage)) {
            return false;
        }
        if (mixedBatch) {
            textItems.add(new PrefetchTextItem(
                    qKey, null, null, visible, null, targetLanguage, bilingual, true
            ));
        } else {
            separateQuotedTexts.add(visible);
        }
        return true;
    }

    @Nullable
    private static CompletableFuture<Void> dispatchPrefetchBatches(
            List<PrefetchTextItem> textItems,
            List<PrefetchCandidate> earlyPollCandidates,
            List<PrefetchCandidate> latePollCandidates,
            List<String> separateQuotedTexts,
            Executor executor,
            TranslationProvider provider,
            String targetLanguage,
            boolean bilingual,
            long startEpoch,
            long generation
    ) {
        CompletableFuture<Void> priorityFuture = null;
        if (!textItems.isEmpty()) {
            int priorityEnd = Math.min(PREFETCH_PRIORITY_BATCH_SIZE, textItems.size());
            List<PrefetchTextItem> priorityBatch = new ArrayList<>(textItems.subList(0, priorityEnd));
            priorityFuture = submitPrefetchTextBatch(
                    executor, provider, targetLanguage, startEpoch, priorityBatch, generation, 0
            );
        }

        for (PrefetchCandidate pollCandidate : earlyPollCandidates) {
            submitPrefetchPollTask(executor, provider, startEpoch, pollCandidate, generation, 1);
        }

        if (textItems.size() > PREFETCH_PRIORITY_BATCH_SIZE) {
            int rankCounter = 1;
            if (provider.supportsMixedLanguageBatch()) {
                for (int start = PREFETCH_PRIORITY_BATCH_SIZE; start < textItems.size(); start += PREFETCH_BATCH_SIZE) {
                    int end = Math.min(start + PREFETCH_BATCH_SIZE, textItems.size());
                    List<PrefetchTextItem> chunk = new ArrayList<>(textItems.subList(start, end));
                    submitPrefetchTextBatch(
                            executor, provider, targetLanguage, startEpoch, chunk, generation, rankCounter++
                    );
                }
            } else {
                Map<String, List<PrefetchTextItem>> groupedBySource = new LinkedHashMap<>();
                for (int i = PREFETCH_PRIORITY_BATCH_SIZE; i < textItems.size(); i++) {
                    PrefetchTextItem candidate = textItems.get(i);
                    groupedBySource
                            .computeIfAbsent(candidate.sourceHint, ignored -> new ArrayList<>())
                            .add(candidate);
                }
                for (List<PrefetchTextItem> group : groupedBySource.values()) {
                    for (int start = 0; start < group.size(); start += PREFETCH_BATCH_SIZE) {
                        int end = Math.min(start + PREFETCH_BATCH_SIZE, group.size());
                        List<PrefetchTextItem> chunk = new ArrayList<>(group.subList(start, end));
                        submitPrefetchTextBatch(
                                executor, provider, targetLanguage, startEpoch, chunk, generation, rankCounter++
                        );
                    }
                }
            }
        }

        for (PrefetchCandidate pollCandidate : latePollCandidates) {
            submitPrefetchPollTask(executor, provider, startEpoch, pollCandidate, generation, 100);
        }

        if (!separateQuotedTexts.isEmpty()) {
            int rankCounter = 50;
            for (int start = 0; start < separateQuotedTexts.size(); start += PREFETCH_BATCH_SIZE) {
                int end = Math.min(start + PREFETCH_BATCH_SIZE, separateQuotedTexts.size());
                List<String> chunk = new ArrayList<>(separateQuotedTexts.subList(start, end));
                submitPrefetchQuotedBatch(
                        executor, provider, targetLanguage, bilingual, startEpoch, chunk, generation, rankCounter++
                );
            }
        }
        return priorityFuture;
    }

    static void prefetchBatchForTest(
            List<PrefetchPostInput> posts,
            List<String> quotedVisibleTexts,
            TranslationProvider provider,
            String targetLanguage,
            boolean bilingual,
            Set<String> excluded,
            Executor executor
    ) {
        List<Object> canonicalObjects = new ArrayList<>(posts.size());
        canonicalObjects.addAll(posts);
        List<Object> quotedObjects = new ArrayList<>(quotedVisibleTexts.size());
        quotedObjects.addAll(quotedVisibleTexts);
        prefetchExtractedPosts(
                canonicalObjects,
                quotedObjects,
                provider,
                targetLanguage,
                bilingual,
                excluded,
                new CanonicalPostReader() {
                    @Override public String text(Object post) { return ((PrefetchPostInput) post).text; }
                    @Override public String visibleText(Object post, String rawText) { return rawText; }
                    @Override public List<String> pollChoices(Object post) { return ((PrefetchPostInput) post).pollChoices; }
                    @Override public String sourceLanguage(Object post) { return ((PrefetchPostInput) post).sourceLanguage; }
                    @Override public Object postId(Object post) { return ((PrefetchPostInput) post).postId; }
                },
                Object::toString,
                executor
        );
    }

    private static void prefetchExtractedPosts(
            List<Object> canonicalPosts,
            @Nullable List<Object> quotedPosts,
            TranslationProvider provider,
            String targetLanguage,
            boolean bilingual,
            Set<String> excluded,
            CanonicalPostReader postReader,
            QuotedPostReader quotedReader,
            Executor executor
    ) {
        long startEpoch = TranslationCache.currentEpoch();
        long generation = PREFETCH_GENERATION.incrementAndGet();
        List<PrefetchTextItem> textItems = new ArrayList<>();
        List<PrefetchCandidate> earlyPollCandidates = new ArrayList<>();
        List<PrefetchCandidate> latePollCandidates = new ArrayList<>();
        List<String> separateQuotedTexts = new ArrayList<>();
        Set<String> seenStateKeys = new HashSet<>();
        Set<String> seenQuotedKeys = new HashSet<>();

        if (canonicalPosts != null && !canonicalPosts.isEmpty()) {
            for (Object post : canonicalPosts) {
                if (post == null) continue;
                try {
                    String rawText = postReader.text(post);
                    String visible = postReader.visibleText(post, rawText);
                    List<String> pollChoices = safeSnapshotPollChoices(postReader.pollChoices(post));
                    String postText = visible == null ? "" : visible;
                    if (postText.trim().isEmpty() && pollChoices.isEmpty()) continue;

                    String source = normalizeLanguage(postReader.sourceLanguage(post));
                    if (!shouldAutoTranslate(source, postText, pollChoices, targetLanguage, excluded)) {
                        continue;
                    }
                    String sourceHint = effectiveSourceHint(source, postText, pollChoices, targetLanguage, excluded);
                    String postId = NewXUtils.identifierToString(postReader.postId(post));
                    String stateKey = timelineStateKey(provider, targetLanguage, bilingual, postId, postText);
                    if (!seenStateKeys.add(stateKey)) continue;
                    if (TIMELINE_IN_FLIGHT.contains(stateKey) || PREFETCH_IN_FLIGHT.contains(stateKey)) {
                        continue;
                    }

                    PostTranslationOutput cached = buildCachedPostOutput(
                            provider, postText, pollChoices, sourceHint, targetLanguage
                    );
                    if (cached != null) {
                        publishPrefetchedOutputIfWaiting(stateKey, post, postText, sourceHint, bilingual, cached);
                        continue;
                    }

                    if (pollChoices.isEmpty()) {
                        textItems.add(new PrefetchTextItem(
                                stateKey, null, post, postText, sourceHint, targetLanguage, bilingual, false
                        ));
                    } else {
                        PrefetchCandidate candidate = new PrefetchCandidate(
                                stateKey, post, postText, pollChoices, sourceHint, targetLanguage, bilingual
                        );
                        if (textItems.size() < PREFETCH_PRIORITY_BATCH_SIZE) {
                            earlyPollCandidates.add(candidate);
                        } else {
                            latePollCandidates.add(candidate);
                        }
                    }
                } catch (RuntimeException ignored) {
                }
            }
        }

        if (quotedPosts != null && !quotedPosts.isEmpty() && QuotedPostTranslator.isEnabled()) {
            boolean mixedBatch = provider.supportsMixedLanguageBatch();
            for (Object quoted : quotedPosts) {
                if (quoted == null) continue;
                try {
                    String visible = quotedReader.visibleText(quoted);
                    collectQuotedPrefetchText(
                            visible,
                            provider,
                            targetLanguage,
                            bilingual,
                            excluded,
                            mixedBatch,
                            seenQuotedKeys,
                            textItems,
                            separateQuotedTexts
                    );
                } catch (RuntimeException ignored) {
                }
            }
        }

        dispatchPrefetchBatches(
                textItems,
                earlyPollCandidates,
                latePollCandidates,
                separateQuotedTexts,
                executor,
                provider,
                targetLanguage,
                bilingual,
                startEpoch,
                generation
        );
    }

    @Nullable
    private static CompletableFuture<Void> submitPrefetchTextBatch(
            Executor executor,
            TranslationProvider provider,
            String targetLanguage,
            long startEpoch,
            List<PrefetchTextItem> candidates,
            long generation,
            int rank
    ) {
        List<PrefetchTextItem> reserved = new ArrayList<>(candidates.size());
        List<String> reservedKeys = new ArrayList<>(candidates.size());
        for (PrefetchTextItem candidate : candidates) {
            if (PREFETCH_IN_FLIGHT.add(candidate.stateKey)) {
                reserved.add(candidate);
                reservedKeys.add(candidate.stateKey);
            }
        }
        if (reserved.isEmpty()) return null;
        CompletableFuture<Void> doneFuture = new CompletableFuture<>();
        submitPrefetchTask(
                executor,
                PREFETCH_IN_FLIGHT,
                reservedKeys,
                generation,
                rank,
                doneFuture,
                () -> runPrefetchTextBatch(
                        reserved,
                        reservedKeys,
                        provider,
                        targetLanguage,
                        startEpoch
                )
        );
        return doneFuture;
    }

    private static void submitPrefetchTask(
            Executor executor,
            Set<String> inFlightSet,
            List<String> keys,
            long generation,
            int rank,
            @Nullable CompletableFuture<Void> doneFuture,
            Runnable work
    ) {
        PrefetchPriorityTask task = new PrefetchPriorityTask(
                inFlightSet, keys, generation, rank, doneFuture, work
        );
        try {
            executor.execute(task);
        } catch (RuntimeException ignored) {
            task.onDropped();
        }
    }

    private static void submitInFlightTask(
            Executor executor,
            Set<String> inFlightSet,
            List<String> keys,
            Runnable work
    ) {
        InFlightTask task = new InFlightTask(inFlightSet, keys, work);
        try {
            executor.execute(task);
        } catch (RuntimeException ignored) {
            task.onDropped();
        }
    }

    private static int internUniqueText(
            String text,
            List<String> uniqueTexts,
            Map<String, Integer> textToIndex
    ) {
        Integer idx = textToIndex.get(text);
        if (idx != null) return idx;
        int newIdx = uniqueTexts.size();
        uniqueTexts.add(text);
        textToIndex.put(text, newIdx);
        return newIdx;
    }

    private static ProviderBatchResult translateMissesWithFallback(
            TranslationProvider primaryProvider,
            List<String> missTexts,
            @Nullable String sourceHint,
            String targetLanguage
    ) throws IOException {
        if (missTexts.size() == 1) {
            ProviderTextResult single = translateTextCachedWithFallback(
                    primaryProvider,
                    missTexts.get(0),
                    sourceHint,
                    targetLanguage
            );
            return new ProviderBatchResult(Collections.singletonList(single.result), single.provider);
        }
        return translateBatchWithFallback(primaryProvider, missTexts, sourceHint, targetLanguage);
    }

    static boolean isTextPrefetchActive(
            @Nullable TranslationProvider provider,
            @Nullable String text,
            @Nullable String targetLanguage
    ) {
        if (provider == null || text == null || text.isEmpty() || targetLanguage == null || targetLanguage.isEmpty()) {
            return false;
        }
        return ACTIVE_PREFETCH_TEXT_KEYS.containsKey(textFlightKey(provider, targetLanguage, text));
    }

    private static String textFlightKey(
            TranslationProvider provider,
            String targetLanguage,
            String text
    ) {
        return provider.id() + "|" + targetLanguage.toLowerCase(Locale.ROOT) + "|" + text;
    }

    @Nullable
    private static String textSignature(@Nullable String text) {
        if (text == null || text.trim().isEmpty()) return null;
        return text.length() + ":" + Integer.toHexString(text.hashCode());
    }

    private static void runPrefetchTextBatch(
            List<PrefetchTextItem> batch,
            List<String> reservedKeys,
            TranslationProvider provider,
            String targetLanguage,
            long startEpoch
    ) {
        CompletableFuture<Void> activeFuture = new CompletableFuture<>();
        List<String> registeredActiveKeys = new ArrayList<>();
        int[] candidateMissIdx = new int[batch.size()];
        for (int i = 0; i < candidateMissIdx.length; i++) {
            candidateMissIdx[i] = -1;
        }
        try {
            String firstHint = batch.get(0).sourceHint;
            boolean uniformHint = true;
            for (int i = 1; i < batch.size(); i++) {
                if (!Objects.equals(firstHint, batch.get(i).sourceHint)) {
                    uniformHint = false;
                    break;
                }
            }
            String batchSourceHint = uniformHint ? firstHint : null;

            List<String> uniqueMissTexts = new ArrayList<>(batch.size());
            Map<String, Integer> missTextToIndex = new LinkedHashMap<>();
            for (int i = 0; i < batch.size(); i++) {
                PrefetchTextItem candidate = batch.get(i);
                if (candidate.isQuoted) {
                    TranslationCache.CachedHit quotedHit = TranslationCache.getWithFallbacks(
                            provider, fallbackProvidersFor(provider), null, targetLanguage, candidate.text
                    );
                    if (quotedHit != null && quotedHit.result != null) {
                        TranslationProvider producing = quotedHit.provider != null ? quotedHit.provider : provider;
                        QuotedPostTranslator.onPrefetchedTranslation(
                                producing, candidate.text, targetLanguage, quotedHit.result
                        );
                        VideoCaptionTranslator.onPrefetchedTranslation(
                                producing, candidate.text, targetLanguage, quotedHit.result
                        );
                        continue;
                    }
                    if (QuotedPostTranslator.isCachedOrInFlight(
                            provider, candidate.text, targetLanguage, candidate.bilingual)) {
                        continue;
                    }
                } else {
                    if (TIMELINE_IN_FLIGHT.contains(candidate.stateKey)) {
                        continue;
                    }
                    PostTranslationOutput cached = buildCachedPostOutput(
                            provider,
                            candidate.text,
                            Collections.emptyList(),
                            candidate.sourceHint,
                            targetLanguage
                    );
                    if (cached != null) {
                        publishPrefetchedOutputIfWaiting(
                                candidate.stateKey,
                                candidate.originalPost(),
                                candidate.text,
                                candidate.sourceHint,
                                candidate.bilingual,
                                cached
                        );
                        continue;
                    }
                }
                candidateMissIdx[i] = internUniqueText(candidate.text, uniqueMissTexts, missTextToIndex);
            }

            if (uniqueMissTexts.isEmpty()) return;

            for (String missText : uniqueMissTexts) {
                String flightKey = textFlightKey(provider, targetLanguage, missText);
                if (ACTIVE_PREFETCH_TEXT_KEYS.putIfAbsent(flightKey, activeFuture) == null) {
                    registeredActiveKeys.add(flightKey);
                }
            }

            ProviderBatchResult batchResult = translateMissesWithFallback(
                    provider,
                    uniqueMissTexts,
                    batchSourceHint,
                    targetLanguage
            );
            TranslationProvider producingProvider = batchResult.provider;
            List<TranslationResult> results = batchResult.results;

            if (results == null || results.size() < uniqueMissTexts.size()) {
                throw new IOException("Prefetch translation batch returned incomplete results");
            }

            for (int i = 0; i < batch.size(); i++) {
                int missIdx = candidateMissIdx[i];
                if (missIdx < 0) continue;
                PrefetchTextItem candidate = batch.get(i);
                TranslationResult itemResult = results.get(missIdx);
                if (itemResult == null) continue;

                TranslationCache.putIfEpoch(
                        startEpoch,
                        producingProvider,
                        candidate.sourceHint,
                        targetLanguage,
                        candidate.text,
                        itemResult
                );
                if (candidate.sourceHint != null) {
                    TranslationCache.putIfEpoch(
                            startEpoch,
                            producingProvider,
                            null,
                            targetLanguage,
                            candidate.text,
                            itemResult
                    );
                }
                String detected = itemResult.sourceLanguage != null
                        ? itemResult.sourceLanguage
                        : candidate.sourceHint;
                if (!candidate.isQuoted) {
                    publishPrefetchedOutputIfWaiting(
                            candidate.stateKey,
                            candidate.originalPost(),
                            candidate.text,
                            detected,
                            candidate.bilingual,
                            new PostTranslationOutput(
                                    itemResult.text,
                                    Collections.emptyList(),
                                    detected,
                                    producingProvider.displayName()
                            )
                    );
                }
                QuotedPostTranslator.onPrefetchedTranslation(
                        producingProvider,
                        candidate.text,
                        targetLanguage,
                        itemResult
                );
                VideoCaptionTranslator.onPrefetchedTranslation(
                        producingProvider,
                        candidate.text,
                        targetLanguage,
                        itemResult
                );
            }
        } catch (Exception ignored) {
            // Prefetch failures record cooldowns inside executeWithCircuitBreaker and notify any
            // waiting Compose holders so cards do not stay pending.
            List<String> waitingKeys = new ArrayList<>();
            List<Object> waitingHolders = new ArrayList<>();
            Set<String> notifiedTexts = new HashSet<>();
            for (int i = 0; i < batch.size(); i++) {
                if (candidateMissIdx[i] < 0) continue;
                PrefetchTextItem candidate = batch.get(i);
                if (!candidate.isQuoted) {
                    Object holder = getExistingTimelineState(candidate.stateKey);
                    if (holder != null) {
                        waitingKeys.add(candidate.stateKey);
                        waitingHolders.add(holder);
                    }
                }
                if (notifiedTexts.add(candidate.text)) {
                    QuotedPostTranslator.onPrefetchedFailure(provider, candidate.text, targetLanguage);
                    VideoCaptionTranslator.onPrefetchedFailure(provider, candidate.text, targetLanguage);
                }
            }
            if (!waitingHolders.isEmpty()) {
                publishTimelineFailuresIfPending(waitingKeys, waitingHolders);
            }
        } finally {
            for (String flightKey : registeredActiveKeys) {
                ACTIVE_PREFETCH_TEXT_KEYS.remove(flightKey, activeFuture);
            }
            activeFuture.complete(null);
            PREFETCH_IN_FLIGHT.removeAll(reservedKeys);
        }
    }

    private static void submitPrefetchPollTask(
            Executor executor,
            TranslationProvider provider,
            long startEpoch,
            PrefetchCandidate candidate,
            long generation,
            int rank
    ) {
        if (!PREFETCH_IN_FLIGHT.add(candidate.stateKey)) return;
        submitPrefetchTask(
                executor,
                PREFETCH_IN_FLIGHT,
                Collections.singletonList(candidate.stateKey),
                generation,
                rank,
                null,
                () -> {
                    try {
                        PostTranslationOutput output = translatePostAndPolls(
                                provider,
                                candidate.text,
                                candidate.pollChoices,
                                candidate.sourceHint,
                                candidate.targetLanguage
                        );
                        String detected = output.detectedSource != null
                                ? output.detectedSource
                                : candidate.sourceHint;
                        publishPrefetchedOutputIfWaiting(
                                candidate.stateKey,
                                candidate.originalPost,
                                candidate.text,
                                detected,
                                candidate.bilingual,
                                output
                        );
                    } catch (Exception ignored) {
                    } finally {
                        PREFETCH_IN_FLIGHT.remove(candidate.stateKey);
                    }
                }
        );
    }

    private static void submitPrefetchQuotedBatch(
            Executor executor,
            TranslationProvider provider,
            String targetLanguage,
            boolean bilingual,
            long startEpoch,
            List<String> visibleTexts,
            long generation,
            int rank
    ) {
        List<String> reservedTexts = new ArrayList<>(visibleTexts.size());
        List<String> reservedKeys = new ArrayList<>(visibleTexts.size());
        for (String visible : visibleTexts) {
            String key = QuotedPostTranslator.quotedPrefetchKey(provider, targetLanguage, bilingual, visible);
            if (PREFETCH_IN_FLIGHT.add(key)) {
                reservedTexts.add(visible);
                reservedKeys.add(key);
            }
        }
        if (reservedTexts.isEmpty()) return;

        submitPrefetchTask(
                executor,
                PREFETCH_IN_FLIGHT,
                reservedKeys,
                generation,
                rank,
                null,
                () -> {
                    CompletableFuture<Void> activeFuture = new CompletableFuture<>();
                    List<String> registeredActiveKeys = new ArrayList<>();
                    List<String> missTexts = new ArrayList<>(reservedTexts.size());
                    try {
                        for (String visible : reservedTexts) {
                            if (!QuotedPostTranslator.isCachedOrInFlight(provider, visible, targetLanguage, bilingual)) {
                                missTexts.add(visible);
                            }
                        }
                        if (missTexts.isEmpty()) return;

                        for (String missText : missTexts) {
                            String flightKey = textFlightKey(provider, targetLanguage, missText);
                            if (ACTIVE_PREFETCH_TEXT_KEYS.putIfAbsent(flightKey, activeFuture) == null) {
                                registeredActiveKeys.add(flightKey);
                            }
                        }

                        ProviderBatchResult batchResult = translateMissesWithFallback(
                                provider,
                                missTexts,
                                null,
                                targetLanguage
                        );
                        TranslationProvider producingProvider = batchResult.provider;
                        List<TranslationResult> results = batchResult.results;
                        if (results == null || results.size() < missTexts.size()) {
                            throw new IOException("Quoted prefetch returned incomplete results");
                        }

                        for (int i = 0; i < missTexts.size(); i++) {
                            String visible = missTexts.get(i);
                            TranslationResult result = results.get(i);
                            if (result == null) continue;
                            TranslationCache.putIfEpoch(
                                    startEpoch,
                                    producingProvider,
                                    null,
                                    targetLanguage,
                                    visible,
                                    result
                            );
                            QuotedPostTranslator.onPrefetchedTranslation(
                                    producingProvider,
                                    visible,
                                    targetLanguage,
                                    result
                            );
                            VideoCaptionTranslator.onPrefetchedTranslation(
                                    producingProvider,
                                    visible,
                                    targetLanguage,
                                    result
                            );
                        }
                    } catch (Exception ignored) {
                        for (String visible : missTexts) {
                            QuotedPostTranslator.onPrefetchedFailure(provider, visible, targetLanguage);
                            VideoCaptionTranslator.onPrefetchedFailure(provider, visible, targetLanguage);
                        }
                    } finally {
                        for (String flightKey : registeredActiveKeys) {
                            ACTIVE_PREFETCH_TEXT_KEYS.remove(flightKey, activeFuture);
                        }
                        activeFuture.complete(null);
                        PREFETCH_IN_FLIGHT.removeAll(reservedKeys);
                    }
                }
        );
    }

    private static void publishPrefetchedOutputIfWaiting(
            String stateKey,
            @Nullable Object originalPost,
            String postText,
            @Nullable String detectedSource,
            boolean bilingual,
            PostTranslationOutput output
    ) {
        Object waitingHolder = getExistingTimelineState(stateKey);
        if (waitingHolder == null) return;
        Object available = buildAvailableFromOutput(originalPost, postText, bilingual, output, detectedSource);
        TIMELINE_AUTO_RETRIED.remove(stateKey);
        postWriteComposeStateIfPending(waitingHolder, available);
    }

    /**
     * Appends the producing provider name ONLY to Piko-synthesized Available translations, leaving
     * native server Grok attribution labels untouched. Also repairs blank, {@code und}, or
     * mis-tagged target-language labels using the provider's detected source language.
     */
    public static String formatTimelineSourceLabel(String localizedLanguage, Object available) {
        AvailableMeta meta = availableMetaFor(available);
        if (meta == null) return localizedLanguage;
        String providerName = meta.providerName;
        String effectiveLabel = localizedLanguage;
        if (meta.detectedSource != null) {
            String targetDisplay = displayLanguage(resolveTargetLanguage());
            boolean labelMissingOrWrong = effectiveLabel == null
                    || effectiveLabel.trim().isEmpty()
                    || "und".equalsIgnoreCase(effectiveLabel.trim())
                    || (!TranslatorConfig.sameTranslationLanguage(meta.detectedSource, resolveTargetLanguage())
                    && targetDisplay.equalsIgnoreCase(effectiveLabel.trim()));
            if (labelMissingOrWrong) {
                effectiveLabel = displayLanguage(meta.detectedSource);
            }
        }
        if (effectiveLabel == null || effectiveLabel.isEmpty()) return providerName;
        String suffix = " · " + providerName;
        if (effectiveLabel.endsWith(suffix)) return effectiveLabel;
        return effectiveLabel + suffix;
    }

    static boolean shouldAutoTranslate(
            String source,
            String text,
            List<String> pollChoices,
            String target,
            Set<String> excluded
    ) {
        if (target == null || target.isEmpty()) return false;
        if (source != null) {
            if (TranslatorConfig.sameTranslationLanguage(source, target)) {
                // X frequently mis-tags short mixed-script or same-script foreign replies (e.g.,
                // "eSIM那步最容易卡吧", "DeepSeek V4.1 Flash 1214 免费可用", or Spanish/French replies)
                // as the target language. Override when foreign text is detected and not excluded.
                String combined = combinePostAndPolls(text, pollChoices);
                return LanguageDetector.shouldAutoTranslateText(combined, target, excluded);
            }
            if (!TranslatorConfig.isLanguageExcluded(source, excluded)) {
                return true;
            }
            // If X mis-tagged a Chinese post as excluded Japanese (or vice versa), override when
            // the declared source contradicts the actual text script.
            String combined = combinePostAndPolls(text, pollChoices);
            return LanguageDetector.conflictsWithTextScript(source, combined)
                    && LanguageDetector.shouldAutoTranslateText(combined, target, excluded);
        }
        String combined = combinePostAndPolls(text, pollChoices);
        return LanguageDetector.shouldAutoTranslateText(combined, target, excluded);
    }

    /**
     * Returns {@code null} (auto-detect) when X's declared source language matches the target
     * language despite foreign text, or contradicts the text's actual script (e.g. X tagging
     * pure-Han Chinese as {@code ja}), so providers are never misled by a bad language code.
     */
    @Nullable
    static String effectiveSourceHint(
            @Nullable String source,
            @Nullable String text,
            @Nullable List<String> pollChoices,
            @Nullable String target,
            Set<String> excluded
    ) {
        if (source == null || target == null || target.isEmpty()) return source;
        String combined = combinePostAndPolls(text, pollChoices);
        if (TranslatorConfig.sameTranslationLanguage(source, target)) {
            if (LanguageDetector.shouldAutoTranslateText(combined, target, excluded)) {
                return null;
            }
        } else if (LanguageDetector.conflictsWithTextScript(source, combined)) {
            return null;
        }
        return source;
    }

    private static String combinePostAndPolls(String text, List<String> pollChoices) {
        if (pollChoices == null || pollChoices.isEmpty()) return text == null ? "" : text;
        StringBuilder sb = new StringBuilder();
        if (text != null && !text.isEmpty()) sb.append(text);
        for (String choice : pollChoices) {
            if (choice != null && !choice.isEmpty()) {
                if (sb.length() > 0) sb.append(' ');
                sb.append(choice);
            }
        }
        return sb.toString();
    }

    static String formatBilingual(String translated, String original, boolean bilingual) {
        if (!bilingual) return translated == null ? "" : translated;
        if (translated == null || translated.trim().isEmpty()) return original == null ? "" : original;
        if (original == null || original.trim().isEmpty()) return translated;
        if (ArticleTranslator.normalizedEquals(translated, original)) return translated;
        return translated + "\n\n" + original;
    }

    static String formatSheetContent(String text, List<String> pollChoices) {
        if (pollChoices == null || pollChoices.isEmpty()) return text == null ? "" : text;
        StringBuilder sb = new StringBuilder();
        if (text != null && !text.isEmpty()) {
            sb.append(text).append("\n\n");
        }
        for (int index = 0; index < pollChoices.size(); index++) {
            if (index > 0) sb.append('\n');
            sb.append("• ").append(pollChoices.get(index));
        }
        return sb.toString();
    }

    private static Object createTrackedAvailableTranslation(
            String translatedText,
            @Nullable Object originalPost,
            List<String> translatedPolls,
            String providerName,
            @Nullable String detectedSource
    ) {
        AvailableBuilderForTest testBuilder = availableBuilderForTest;
        Object available;
        if (testBuilder != null) {
            available = testBuilder.build(translatedText, originalPost, translatedPolls);
        } else {
            Object entityList = PostEntitySpanner.buildEntityList(translatedText, originalPost);
            available = createAvailableTranslation(translatedText, entityList, translatedPolls);
        }
        trackAvailable(available, providerName, detectedSource);
        return available;
    }

    static void trackAvailable(Object available, String providerName) {
        trackAvailable(available, providerName, null);
    }

    static void trackAvailable(Object available, String providerName, @Nullable String detectedSource) {
        if (available == null || providerName == null) return;
        drainAvailableRefs();
        PIKO_AVAILABLE_META.put(
                new IdentityWeakRef(available, AVAILABLE_REF_QUEUE),
                new AvailableMeta(providerName, detectedSource)
        );
    }

    static String providerNameForAvailable(Object available) {
        AvailableMeta meta = availableMetaFor(available);
        return meta == null ? null : meta.providerName;
    }

    @Nullable
    private static AvailableMeta availableMetaFor(Object available) {
        if (available == null) return null;
        drainAvailableRefs();
        return PIKO_AVAILABLE_META.get(new IdentityWeakRef(available, null));
    }

    private static void drainAvailableRefs() {
        Reference<?> ref;
        while ((ref = AVAILABLE_REF_QUEUE.poll()) != null) {
            PIKO_AVAILABLE_META.remove(ref);
        }
    }

    static String timelineStateKey(
            TranslationProvider provider,
            String targetLanguage,
            boolean bilingual,
            String postId,
            String postText
    ) {
        String textSig = postText.length() + ":" + Integer.toHexString(postText.hashCode());
        String identity = (postId != null && !postId.isEmpty()) ? postId + "|" + textSig : textSig;
        return provider.id() + "|" + provider.displayName() + "|" + targetLanguage
                + "|" + (bilingual ? "B" : "S") + "|" + identity;
    }

    @Nullable
    static Object getExistingTimelineState(String stateKey) {
        synchronized (TIMELINE_STATES) {
            return TIMELINE_STATES.get(stateKey);
        }
    }

    static Object getOrCreateTimelineStateForTest(String stateKey, @Nullable Object initialValue) {
        return getOrCreateTimelineState(stateKey, initialValue);
    }

    static boolean isPrefetchInFlightForTest(String stateKey) {
        return PREFETCH_IN_FLIGHT.contains(stateKey);
    }

    static boolean isTimelineInFlightForTest(String stateKey) {
        return TIMELINE_IN_FLIGHT.contains(stateKey);
    }

    static void enqueueOnScreenBatchItemForTest(OnScreenBatchItem item) {
        if (TIMELINE_IN_FLIGHT.add(item.stateKey)) {
            enqueueOnScreenBatchItem(item);
        }
    }

    private static Object getOrCreateTimelineState(String stateKey, @Nullable Object initialValue) {
        synchronized (TIMELINE_STATES) {
            Object existing = TIMELINE_STATES.get(stateKey);
            if (existing != null) return existing;
            Object created = createComposeStateValue(initialValue);
            TIMELINE_STATES.put(stateKey, created);
            return created;
        }
    }

    @Nullable
    static PostTranslationOutput buildCachedPostOutput(
            TranslationProvider provider,
            String text,
            List<String> pollChoices,
            @Nullable String sourceLanguage,
            String targetLanguage
    ) {
        if (provider == null || targetLanguage == null || targetLanguage.isEmpty()) return null;
        List<String> choices = pollChoices == null ? Collections.emptyList() : pollChoices;
        boolean hasText = text != null && !text.trim().isEmpty();
        if (!hasText && choices.isEmpty()) return null;

        TranslationProvider producingProvider = provider;
        List<TranslationProvider> primaryFallbacks = fallbackProvidersFor(provider);
        String translatedText = "";
        String detectedSource = sourceLanguage;
        if (hasText) {
            TranslationCache.CachedHit cachedText = TranslationCache.getWithFallbacks(
                    provider,
                    primaryFallbacks,
                    sourceLanguage,
                    targetLanguage,
                    text
            );
            if (cachedText == null || cachedText.result == null) return null;
            translatedText = cachedText.result.text;
            if (cachedText.provider != null) producingProvider = cachedText.provider;
            if (detectedSource == null) detectedSource = cachedText.result.sourceLanguage;
        }
        List<String> translatedPolls = new ArrayList<>(choices.size());
        if (!choices.isEmpty()) {
            List<TranslationProvider> pollFallbacks = producingProvider == provider
                    ? primaryFallbacks
                    : fallbackProvidersFor(producingProvider);
            for (String choice : choices) {
                TranslationCache.CachedHit cachedPoll = TranslationCache.getWithFallbacks(
                        producingProvider,
                        pollFallbacks,
                        detectedSource,
                        targetLanguage,
                        choice
                );
                if (cachedPoll == null || cachedPoll.result == null) return null;
                translatedPolls.add(cachedPoll.result.text);
                if (!hasText && translatedPolls.size() == 1) {
                    if (cachedPoll.provider != null) producingProvider = cachedPoll.provider;
                    if (detectedSource == null) detectedSource = cachedPoll.result.sourceLanguage;
                }
            }
        }
        return new PostTranslationOutput(
                translatedText,
                translatedPolls,
                detectedSource,
                producingProvider.displayName()
        );
    }

    private static Object buildAvailableFromOutput(
            @Nullable Object originalPost,
            String originalText,
            boolean bilingual,
            PostTranslationOutput output,
            @Nullable String detectedSource
    ) {
        String displayText = formatBilingual(output.translatedText, originalText, bilingual);
        return createTrackedAvailableTranslation(
                displayText,
                originalPost,
                output.translatedPolls,
                output.providerName,
                detectedSource
        );
    }

    @Nullable
    static Object buildCachedTimelineAvailable(
            TranslationProvider provider,
            @Nullable Object originalPost,
            String text,
            List<String> pollChoices,
            @Nullable String sourceLanguage,
            String targetLanguage,
            boolean bilingual
    ) {
        PostTranslationOutput cached = buildCachedPostOutput(
                provider,
                text,
                pollChoices,
                sourceLanguage,
                targetLanguage
        );
        if (cached == null) return null;
        return buildAvailableFromOutput(originalPost, text, bilingual, cached, cached.detectedSource);
    }

    private static void enqueueOnScreenBatchItem(OnScreenBatchItem item) {
        boolean shouldSchedule;
        synchronized (PENDING_ON_SCREEN) {
            PENDING_ON_SCREEN.add(item);
            shouldSchedule = !onScreenFlushScheduled;
            if (shouldSchedule) {
                onScreenFlushScheduled = true;
            }
        }
        if (shouldSchedule && !postToMainLooper(PostTranslator::flushPendingOnScreenBatch)) {
            flushPendingOnScreenBatch();
        }
    }

    static void flushPendingOnScreenBatch() {
        final List<OnScreenBatchItem> drained;
        synchronized (PENDING_ON_SCREEN) {
            onScreenFlushScheduled = false;
            if (PENDING_ON_SCREEN.isEmpty()) return;
            drained = new ArrayList<>(PENDING_ON_SCREEN);
            PENDING_ON_SCREEN.clear();
        }
        Map<OnScreenBatchKey, List<OnScreenBatchItem>> grouped = new LinkedHashMap<>();
        for (OnScreenBatchItem item : drained) {
            String keySourceHint = item.provider.supportsMixedLanguageBatch() ? null : item.sourceHint;
            OnScreenBatchKey key = new OnScreenBatchKey(
                    item.provider.id(),
                    item.provider.displayName(),
                    keySourceHint,
                    item.targetLanguage,
                    item.bilingual
            );
            grouped.computeIfAbsent(key, ignored -> new ArrayList<>()).add(item);
        }
        for (List<OnScreenBatchItem> group : grouped.values()) {
            for (int start = 0; start < group.size(); start += ON_SCREEN_BATCH_SIZE) {
                int end = Math.min(start + ON_SCREEN_BATCH_SIZE, group.size());
                List<OnScreenBatchItem> chunk = new ArrayList<>(group.subList(start, end));
                List<String> chunkKeys = new ArrayList<>(chunk.size());
                for (OnScreenBatchItem item : chunk) {
                    chunkKeys.add(item.stateKey);
                }
                submitInFlightTask(TIMELINE_EXECUTOR, TIMELINE_IN_FLIGHT, chunkKeys,
                        () -> runTimelineBatchTranslation(chunk));
            }
        }
    }

    static void executeTimelineBatchForTest(List<OnScreenBatchItem> batch) {
        runTimelineBatchTranslation(batch);
    }

    static OnScreenBatchItem createOnScreenBatchItemForTest(
            String stateKey,
            Object stateHolder,
            TranslationProvider provider,
            @Nullable Object originalPost,
            String text,
            @Nullable String sourceHint,
            String targetLanguage,
            boolean bilingual
    ) {
        return new OnScreenBatchItem(
                stateKey,
                stateHolder,
                provider,
                originalPost,
                text,
                sourceHint,
                targetLanguage,
                bilingual
        );
    }

    private static void runTimelineBatchTranslation(List<OnScreenBatchItem> batch) {
        if (batch == null || batch.isEmpty()) return;
        OnScreenBatchItem first = batch.get(0);
        TranslationProvider primaryProvider = first.provider;
        String firstHint = first.sourceHint;
        boolean uniformHint = true;
        for (int i = 1; i < batch.size(); i++) {
            if (!Objects.equals(firstHint, batch.get(i).sourceHint)) {
                uniformHint = false;
                break;
            }
        }
        String batchSourceHint = uniformHint ? firstHint : null;
        String targetLanguage = first.targetLanguage;

        TranslationResult[] resolvedResults = new TranslationResult[batch.size()];
        TranslationProvider[] resolvedProviders = new TranslationProvider[batch.size()];
        List<String> uniqueMissTexts = new ArrayList<>(batch.size());
        Map<String, Integer> missTextToIndex = new LinkedHashMap<>();
        int[] itemMissIndex = new int[batch.size()];

        try {
            for (int i = 0; i < batch.size(); i++) {
                OnScreenBatchItem item = batch.get(i);
                TranslationCache.CachedHit hit = TranslationCache.getWithFallbacks(
                        item.provider,
                        fallbackProvidersFor(item.provider),
                        item.sourceHint,
                        targetLanguage,
                        item.text
                );
                if (hit != null && hit.result != null) {
                    itemMissIndex[i] = -1;
                    resolvedResults[i] = hit.result;
                    resolvedProviders[i] = hit.provider != null ? hit.provider : item.provider;
                    continue;
                }
                itemMissIndex[i] = internUniqueText(item.text, uniqueMissTexts, missTextToIndex);
            }

            if (!uniqueMissTexts.isEmpty()) {
                long startEpoch = TranslationCache.currentEpoch();
                ProviderBatchResult batchResult = translateMissesWithFallback(
                        primaryProvider,
                        uniqueMissTexts,
                        batchSourceHint,
                        targetLanguage
                );
                TranslationProvider producingProvider = batchResult.provider;
                List<TranslationResult> fetched = batchResult.results;
                if (fetched == null || fetched.size() < uniqueMissTexts.size()) {
                    throw new IOException("Translation batch returned incomplete results");
                }
                for (int u = 0; u < uniqueMissTexts.size(); u++) {
                    if (fetched.get(u) == null) {
                        throw new IOException("Translation batch returned a null result");
                    }
                }
                for (int i = 0; i < batch.size(); i++) {
                    int missIdx = itemMissIndex[i];
                    if (missIdx < 0) continue;
                    OnScreenBatchItem item = batch.get(i);
                    TranslationResult itemRes = fetched.get(missIdx);
                    TranslationCache.putIfEpoch(
                            startEpoch,
                            producingProvider,
                            item.sourceHint,
                            targetLanguage,
                            item.text,
                            itemRes
                    );
                    if (item.sourceHint != null) {
                        TranslationCache.putIfEpoch(
                                startEpoch,
                                producingProvider,
                                null,
                                targetLanguage,
                                item.text,
                                itemRes
                        );
                    }
                    resolvedResults[i] = itemRes;
                    resolvedProviders[i] = producingProvider;
                }
            }

            List<Object> holders = new ArrayList<>(batch.size());
            List<Object> availables = new ArrayList<>(batch.size());
            for (int i = 0; i < batch.size(); i++) {
                OnScreenBatchItem item = batch.get(i);
                holders.add(item.stateHolder);
                availables.add(buildBatchItemAvailable(item, resolvedResults[i], resolvedProviders[i]));
            }
            publishTimelineBatchCompleted(holders, availables);
        } catch (Exception exception) {
            NewXLogger.printException(() -> "NewX timeline batch translation request failed", exception);
            List<Object> cachedHolders = new ArrayList<>();
            List<Object> cachedAvailables = new ArrayList<>();
            List<String> failedKeys = new ArrayList<>();
            List<Object> failedHolders = new ArrayList<>();
            for (int i = 0; i < batch.size(); i++) {
                OnScreenBatchItem item = batch.get(i);
                if (resolvedResults[i] != null && resolvedProviders[i] != null) {
                    cachedHolders.add(item.stateHolder);
                    cachedAvailables.add(buildBatchItemAvailable(item, resolvedResults[i], resolvedProviders[i]));
                } else {
                    failedKeys.add(item.stateKey);
                    failedHolders.add(item.stateHolder);
                }
            }
            if (!cachedHolders.isEmpty()) {
                publishTimelineBatchCompleted(cachedHolders, cachedAvailables);
            }
            if (!failedHolders.isEmpty()) {
                publishTimelineFailures(failedKeys, failedHolders);
            }
        } finally {
            for (OnScreenBatchItem item : batch) {
                TIMELINE_IN_FLIGHT.remove(item.stateKey);
            }
        }
    }

    private static Object buildBatchItemAvailable(
            OnScreenBatchItem item,
            TranslationResult res,
            TranslationProvider producing
    ) {
        String displayText = formatBilingual(res.text, item.text, item.bilingual);
        String detected = res.sourceLanguage != null ? res.sourceLanguage : item.sourceHint;
        Object available = createTrackedAvailableTranslation(
                displayText,
                item.originalPost,
                Collections.emptyList(),
                producing.displayName(),
                detected
        );
        TIMELINE_AUTO_RETRIED.remove(item.stateKey);
        return available;
    }

    private static void publishTimelineBatchCompleted(List<Object> holders, List<Object> availables) {
        runOnMainOrTestBridge(() -> {
            for (int i = 0; i < holders.size(); i++) {
                try {
                    writeComposeStateValue(holders.get(i), availables.get(i));
                } catch (RuntimeException exception) {
                    NewXLogger.printException(() -> "Failed to publish NewX timeline translation", exception);
                }
            }
        });
    }

    private static void publishTimelineFailures(List<String> stateKeys, List<Object> stateHolders) {
        publishTimelineFailures(stateKeys, stateHolders, false);
    }

    private static void publishTimelineFailuresIfPending(List<String> stateKeys, List<Object> stateHolders) {
        publishTimelineFailures(stateKeys, stateHolders, true);
    }

    private static void publishTimelineFailures(
            List<String> stateKeys,
            List<Object> stateHolders,
            boolean onlyIfPending
    ) {
        FailedEntry failure = new FailedEntry(nowMs());
        runOnMainOrTestBridge(() -> {
            for (Object holder : stateHolders) {
                try {
                    if (!onlyIfPending || readComposeStateValue(holder) == null) {
                        writeComposeStateValue(holder, failure);
                    }
                } catch (RuntimeException ignored) {
                }
            }
        });
        // Schedule automatic recovery pass so visible cards heal after transient rate limits.
        List<Object> retryHolders = new ArrayList<>();
        for (int i = 0; i < stateKeys.size(); i++) {
            if (TIMELINE_AUTO_RETRIED.add(stateKeys.get(i))) {
                retryHolders.add(stateHolders.get(i));
            }
        }
        if (!retryHolders.isEmpty()) {
            try {
                Looper looper = Looper.getMainLooper();
                if (looper != null) {
                    mainHandler().postDelayed(() -> {
                        for (Object holder : retryHolders) {
                            try {
                                Object current = readComposeStateValue(holder);
                                if (current == failure) {
                                    writeComposeStateValue(holder, null);
                                }
                            } catch (RuntimeException ignored) {
                            }
                        }
                    }, RETRY_TTL_MS);
                }
            } catch (RuntimeException | LinkageError ignored) {
            }
        }
    }

    private static void runTimelineTranslation(
            String stateKey,
            Object stateHolder,
            TranslationProvider provider,
            @Nullable Object originalPost,
            String text,
            List<String> pollChoices,
            String sourceLanguage,
            String targetLanguage,
            boolean bilingual
    ) {
        try {
            PostTranslationOutput output = translatePostAndPolls(
                    provider,
                    text,
                    pollChoices,
                    sourceLanguage,
                    targetLanguage
            );
            String detected = output.detectedSource != null ? output.detectedSource : sourceLanguage;
            Object available = buildAvailableFromOutput(originalPost, text, bilingual, output, detected);
            TIMELINE_AUTO_RETRIED.remove(stateKey);
            postWriteComposeState(stateHolder, available);
        } catch (Exception exception) {
            NewXLogger.printException(() -> "NewX timeline translation request failed", exception);
            publishTimelineFailures(
                    Collections.singletonList(stateKey),
                    Collections.singletonList(stateHolder)
            );
        } finally {
            TIMELINE_IN_FLIGHT.remove(stateKey);
        }
    }

    /**
     * Starts a translation for an idle focused post whenever auto-translate is on and the post
     * language differs from the target (or has foreign text when language is und/qst or mis-tagged
     * as the target/excluded language). The request is posted so Compose state is not mutated
     * during composition.
     */
    public static void maybeAutoTranslate(Object presenter, Object state) {
        if (!autoTranslateEnabled() || presenter == null || state == null) return;
        try {
            if (!isIdleAutoState(readAutoTranslateState(state))) return;
            String source = normalizeLanguage(readSourceLanguage(presenter));
            String target = normalizeLanguage(resolveTargetLanguage());
            if (target == null) return;
            Set<String> excluded = TranslatorConfig.shared().excludedLanguages();
            boolean needTextInspection = source == null
                    || TranslatorConfig.sameTranslationLanguage(source, target)
                    || TranslatorConfig.isLanguageExcluded(source, excluded);
            String text = needTextInspection ? visibleText(readPostModel(presenter), readText(presenter)) : "";
            List<String> polls = needTextInspection
                    ? safeSnapshotPollChoices(readPollChoicesOrEmpty(presenter))
                    : Collections.emptyList();
            if (!shouldAutoTranslate(source, text, polls, target, excluded)) return;

            Object handler = readAutoEventHandler(state);
            if (handler == null || !AUTO_TRANSLATION_STARTED.add(handler)) return;
            mainHandler().post(() -> {
                try {
                    Object event = autoTranslationRequestEvent(state);
                    invokeEventHandler(handler, event);
                } catch (Throwable exception) {
                    AUTO_TRANSLATION_STARTED.remove(handler);
                    NewXLogger.printException(() -> "NewX automatic translation could not start", exception);
                }
            });
        } catch (Exception exception) {
            NewXLogger.printException(() -> "NewX automatic translation state was unreadable", exception);
        }
    }

    // Replaced at patch time with typed reads from X's translation state holder.
    private static Object readAutoTranslateState(Object state) {
        throw new IllegalStateException("Unpatched auto-translation bridge");
    }

    private static Object readAutoEventHandler(Object state) {
        throw new IllegalStateException("Unpatched auto-translation bridge");
    }

    private static Object autoTranslationRequestEvent(Object state) {
        throw new IllegalStateException("Unpatched auto-translation bridge");
    }

    private static boolean isIdleAutoState(Object translationState) {
        throw new IllegalStateException("Unpatched auto-translation bridge");
    }

    private static void invokeEventHandler(Object handler, Object event) {
        throw new IllegalStateException("Unpatched auto-translation bridge");
    }

    // Replaced at patch time with X's Compose MutableState (ParcelableSnapshotMutableState) calls.
    static Object createComposeState(Object initialValue) {
        throw new IllegalStateException("Unpatched Compose state bridge");
    }

    static Object readComposeState(Object stateHolder) {
        throw new IllegalStateException("Unpatched Compose state bridge");
    }

    static void writeComposeState(Object stateHolder, Object newValue) {
        throw new IllegalStateException("Unpatched Compose state bridge");
    }

    // Replaced at patch time for timeline/comment-card presenter (grok/c) and Available model (l3).
    private static Object readTimelinePostModel(Object timelinePresenter) {
        throw new IllegalStateException("Unpatched timeline translation bridge");
    }

    private static String readModelText(Object postModel) {
        throw new IllegalStateException("Unpatched timeline translation bridge");
    }

    private static String readModelSourceLanguage(Object postModel) {
        throw new IllegalStateException("Unpatched timeline translation bridge");
    }

    private static List<String> readModelPollChoices(Object postModel) {
        throw new IllegalStateException("Unpatched timeline translation bridge");
    }

    private static Object readModelId(Object postModel) {
        throw new IllegalStateException("Unpatched timeline translation bridge");
    }

    private static Object createAvailableTranslation(
            String translatedText,
            Object entityList,
            List<String> translatedPolls
    ) {
        throw new IllegalStateException("Unpatched timeline translation bridge");
    }

    @FunctionalInterface
    private interface BridgeSupplier<T> {
        T get();
    }

    private static <T> T readOrNull(BridgeSupplier<T> call) {
        try {
            return call.get();
        } catch (ClassCastException ignored) {
            return null;
        }
    }

    private static List<String> readPollListOrEmpty(BridgeSupplier<List<String>> call, String sourceName) {
        try {
            return call.get();
        } catch (ClassCastException | IllegalArgumentException exception) {
            NewXLogger.printException(() -> "Skipping malformed NewX " + sourceName + " poll choices", exception);
            return Collections.emptyList();
        }
    }

    private static String readModelTextOrNull(Object postModel) {
        return readOrNull(() -> readModelText(postModel));
    }

    private static String readModelSourceLanguageOrNull(Object postModel) {
        return readOrNull(() -> readModelSourceLanguage(postModel));
    }

    private static List<String> readModelPollChoicesOrNull(Object postModel) {
        return readPollListOrEmpty(() -> readModelPollChoices(postModel), "model");
    }

    private static List<String> readPollChoicesOrEmpty(Object presenter) {
        return readPollListOrEmpty(() -> readPollChoices(presenter), "presenter");
    }

    private static Object readModelIdOrNull(Object postModel) {
        return readOrNull(() -> readModelId(postModel));
    }

    /** Resolves ordered poll labels from NewX's stable card-binding map through patch-time accessors. */
    public static List<String> pollChoicesFromBindings(Map<?, ?> bindings) {
        if (bindings == null) return Collections.emptyList();

        try {
            String firstLabel = bindings.containsKey("choice1_label")
                    ? readBindingString(bindings.get("choice1_label"))
                    : null;
            if (firstLabel == null || firstLabel.trim().isEmpty()) {
                if (hasPollLabelAfter(bindings, 1)) {
                    throw new IllegalArgumentException("NewX poll choices do not start with choice1_label");
                }
                return Collections.emptyList();
            }

            List<String> choices = new ArrayList<>(MAX_POLL_CHOICES);
            choices.add(firstLabel);
            boolean missingChoice = false;
            for (int index = 2; index <= MAX_POLL_CHOICES; index++) {
                String key = "choice" + index + "_label";
                if (!bindings.containsKey(key)) {
                    missingChoice = true;
                    continue;
                }
                if (missingChoice) {
                    throw new IllegalArgumentException("NewX poll choice labels are not contiguous");
                }
                String label = readBindingString(bindings.get(key));
                if (label == null || label.trim().isEmpty()) {
                    throw new IllegalArgumentException("NewX poll contains an empty choice label");
                }
                choices.add(label);
            }
            if (bindings.containsKey("choice5_label")) {
                throw new IllegalArgumentException("NewX poll has more than four choice labels");
            }
            if (choices.size() < 2) {
                throw new IllegalArgumentException("NewX poll has fewer than two choice labels");
            }
            return Collections.unmodifiableList(choices);
        } catch (IllegalArgumentException | ClassCastException exception) {
            NewXLogger.printException(() -> "Degrading gracefully on malformed NewX poll bindings", exception);
            return Collections.emptyList();
        }
    }

    static boolean isProviderInCooldown(@Nullable TranslationProvider provider) {
        if (provider == null) return false;
        return isProviderInCooldownById(provider.id());
    }

    private static boolean isProviderInCooldownById(@Nullable String providerId) {
        if (providerId == null || providerId.isEmpty()) return false;
        Long until = PROVIDER_COOLDOWN_UNTIL_MS.get(providerId);
        if (until == null) return false;
        if (nowMs() < until) return true;
        PROVIDER_COOLDOWN_UNTIL_MS.remove(providerId, until);
        return false;
    }

    static void recordProviderFailure(@Nullable TranslationProvider provider, @Nullable IOException failure) {
        if (provider == null) return;
        String id = provider.id();
        if (id == null || id.isEmpty()) return;
        long cooldownMs = isRateLimitFailure(failure)
                ? RATE_LIMIT_COOLDOWN_MS
                : TRANSIENT_ERROR_COOLDOWN_MS;
        long newUntil = nowMs() + cooldownMs;
        PROVIDER_COOLDOWN_UNTIL_MS.merge(id, newUntil, Math::max);
    }

    static void recordProviderSuccess(@Nullable TranslationProvider provider) {
        if (provider == null) return;
        String id = provider.id();
        if (id != null && !id.isEmpty()) {
            PROVIDER_COOLDOWN_UNTIL_MS.remove(id);
        }
    }

    private static boolean isRateLimitFailure(@Nullable Throwable failure) {
        Throwable current = failure;
        for (int depth = 0; current != null && depth < 4; depth++) {
            if (current instanceof TranslationHttp.HttpStatusException http && http.statusCode == 429) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    static List<TranslationProvider> orderedProvidersForRequest(TranslationProvider primary) {
        List<TranslationProvider> fallbacks = fallbackProvidersFor(primary);
        if (fallbacks.isEmpty()) {
            return Collections.singletonList(primary);
        }
        List<TranslationProvider> healthyFallbacks = new ArrayList<>(fallbacks.size());
        List<TranslationProvider> cooledFallbacks = new ArrayList<>(fallbacks.size());
        for (TranslationProvider fallback : fallbacks) {
            if (isProviderInCooldown(fallback)) {
                cooledFallbacks.add(fallback);
            } else {
                healthyFallbacks.add(fallback);
            }
        }
        List<TranslationProvider> ordered = new ArrayList<>(1 + fallbacks.size());
        if (isProviderInCooldown(primary) && !healthyFallbacks.isEmpty()) {
            ordered.addAll(healthyFallbacks);
            ordered.addAll(cooledFallbacks);
            ordered.add(primary);
        } else {
            ordered.add(primary);
            ordered.addAll(healthyFallbacks);
            ordered.addAll(cooledFallbacks);
        }
        return ordered;
    }

    @FunctionalInterface
    private interface ProviderOperation<T> {
        T execute(TranslationProvider candidate) throws IOException;
    }

    private static <T> T executeWithCircuitBreaker(
            TranslationProvider primary,
            ProviderOperation<T> operation,
            String failureAction
    ) throws IOException {
        List<TranslationProvider> candidates = orderedProvidersForRequest(primary);
        IOException lastFailure = null;
        for (int index = 0; index < candidates.size(); index++) {
            TranslationProvider candidate = candidates.get(index);
            boolean hasAnotherCandidate = index + 1 < candidates.size();
            if (index > 0 && lastFailure != null) {
                TranslationProvider failed = candidates.get(index - 1);
                NewXLogger.printException(
                        () -> "Translator " + failed.displayName() + failureAction + "; falling back to "
                                + candidate.displayName(),
                        lastFailure
                );
            }
            try {
                T result = TranslationHttp.runWithFastFail(
                        hasAnotherCandidate,
                        () -> operation.execute(candidate)
                );
                recordProviderSuccess(candidate);
                return result;
            } catch (IOException failure) {
                recordProviderFailure(candidate, failure);
                lastFailure = failure;
            }
        }
        throw lastFailure != null ? lastFailure : new IOException("No translation provider available");
    }

    static TranslationResult translateTextCached(
            TranslationProvider provider,
            String text,
            String sourceLanguage,
            String targetLanguage
    ) throws IOException {
        return TranslationCache.getOrLoadText(provider, sourceLanguage, targetLanguage, text);
    }

    static ProviderTextResult translateTextCachedWithFallback(
            TranslationProvider provider,
            String text,
            String sourceLanguage,
            String targetLanguage
    ) throws IOException {
        return executeWithCircuitBreaker(
                provider,
                candidate -> new ProviderTextResult(
                        TranslationCache.getOrLoadText(candidate, sourceLanguage, targetLanguage, text),
                        candidate
                ),
                " failed"
        );
    }

    static ProviderTextResult translateTextDirectWithFallback(
            TranslationProvider provider,
            String text,
            String sourceLanguage,
            String targetLanguage
    ) throws IOException {
        return executeWithCircuitBreaker(
                provider,
                candidate -> new ProviderTextResult(
                        candidate.translateText(text, sourceLanguage, targetLanguage),
                        candidate
                ),
                " batch failed"
        );
    }

    static ProviderBatchResult translateBatchWithFallback(
            TranslationProvider provider,
            List<String> texts,
            String sourceLanguage,
            String targetLanguage
    ) throws IOException {
        return executeWithCircuitBreaker(
                provider,
                candidate -> new ProviderBatchResult(
                        candidate.translateBatch(texts, sourceLanguage, targetLanguage),
                        candidate
                ),
                " batch failed"
        );
    }

    static List<TranslationProvider> fallbackProvidersFor(@Nullable TranslationProvider primary) {
        if (primary == null || !fallbackGoogleEnabled()) return Collections.emptyList();
        List<TranslationProvider> chain = new ArrayList<>(2);
        String id = primary.id();
        if (!TranslatorConfig.GOOGLE_ID.equals(id)) {
            chain.add(googleProvider());
        }
        if (!TranslatorConfig.BING_ID.equals(id)) {
            chain.add(bingProvider());
        }
        return chain;
    }

    static PostTranslationOutput translatePostAndPolls(
            TranslationProvider provider,
            String text,
            List<String> pollChoices,
            String sourceLanguage,
            String targetLanguage
    ) throws IOException {
        boolean hasText = text != null && !text.trim().isEmpty();
        List<String> choices = pollChoices == null ? Collections.emptyList() : pollChoices;
        if (choices.isEmpty()) {
            if (!hasText) {
                return new PostTranslationOutput("", Collections.emptyList(), sourceLanguage, provider.displayName());
            }
            ProviderTextResult result = translateTextCachedWithFallback(
                    provider,
                    text,
                    sourceLanguage,
                    targetLanguage
            );
            return new PostTranslationOutput(
                    result.result.text,
                    Collections.emptyList(),
                    result.result.sourceLanguage,
                    result.provider.displayName()
            );
        }

        List<TranslationProvider> candidates = orderedProvidersForRequest(provider);
        if (!candidates.get(0).supportsNativeBatch()) {
            return translateSequential(
                    candidates.get(0),
                    hasText ? text : null,
                    choices,
                    sourceLanguage,
                    targetLanguage,
                    true
            );
        }

        return executeWithCircuitBreaker(
                provider,
                candidate -> candidate.supportsNativeBatch()
                        ? translatePostAndPollsBatched(
                                candidate, hasText ? text : null, choices, sourceLanguage, targetLanguage
                        )
                        : translateSequential(
                                candidate, hasText ? text : null, choices, sourceLanguage, targetLanguage, false
                        ),
                " failed on post+polls"
        );
    }

    private static PostTranslationOutput translateSequential(
            TranslationProvider provider,
            @Nullable String text,
            List<String> choices,
            @Nullable String sourceLanguage,
            String targetLanguage,
            boolean allowFallback
    ) throws IOException {
        TranslationProvider activeProvider = provider;
        String translatedText = "";
        String detectedSource = null;
        if (text != null) {
            if (allowFallback) {
                ProviderTextResult postResult = translateTextCachedWithFallback(
                        activeProvider, text, sourceLanguage, targetLanguage
                );
                activeProvider = postResult.provider;
                translatedText = postResult.result.text;
                detectedSource = postResult.result.sourceLanguage;
            } else {
                TranslationResult postResult = TranslationCache.getOrLoadText(
                        activeProvider, sourceLanguage, targetLanguage, text
                );
                translatedText = postResult.text;
                detectedSource = postResult.sourceLanguage;
            }
        }
        List<String> translatedPolls = new ArrayList<>(choices.size());
        for (String choice : choices) {
            String sourceHint = sourceLanguage == null ? detectedSource : sourceLanguage;
            TranslationResult pollResult;
            if (allowFallback) {
                ProviderTextResult res = translateTextCachedWithFallback(
                        activeProvider, choice, sourceHint, targetLanguage
                );
                activeProvider = res.provider;
                pollResult = res.result;
            } else {
                pollResult = TranslationCache.getOrLoadText(
                        activeProvider, sourceHint, targetLanguage, choice
                );
            }
            translatedPolls.add(pollResult.text);
            if (detectedSource == null) detectedSource = pollResult.sourceLanguage;
        }
        return new PostTranslationOutput(translatedText, translatedPolls, detectedSource, activeProvider.displayName());
    }

    private static PostTranslationOutput translatePostAndPollsBatched(
            TranslationProvider provider,
            String text,
            List<String> choices,
            String sourceLanguage,
            String targetLanguage
    ) throws IOException {
        long startEpoch = TranslationCache.currentEpoch();
        List<String> allInputs = new ArrayList<>((text != null ? 1 : 0) + choices.size());
        if (text != null) allInputs.add(text);
        allInputs.addAll(choices);

        TranslationResult[] resolved = new TranslationResult[allInputs.size()];
        List<Integer> missIndices = new ArrayList<>();
        List<String> missTexts = new ArrayList<>();
        for (int index = 0; index < allInputs.size(); index++) {
            String item = allInputs.get(index);
            TranslationResult cached = TranslationCache.get(provider, sourceLanguage, targetLanguage, item);
            if (cached != null) {
                resolved[index] = cached;
            } else {
                missIndices.add(index);
                missTexts.add(item);
            }
        }

        if (!missTexts.isEmpty()) {
            List<TranslationResult> fetched = provider.translateBatch(missTexts, sourceLanguage, targetLanguage);
            for (int i = 0; i < missIndices.size(); i++) {
                int targetIdx = missIndices.get(i);
                TranslationResult itemResult = fetched.get(i);
                resolved[targetIdx] = itemResult;
                TranslationCache.putIfEpoch(
                        startEpoch,
                        provider,
                        sourceLanguage,
                        targetLanguage,
                        allInputs.get(targetIdx),
                        itemResult
                );
            }
        }

        int cursor = 0;
        String translatedText = "";
        String detectedSource = null;
        if (text != null) {
            translatedText = resolved[cursor].text;
            detectedSource = resolved[cursor].sourceLanguage;
            cursor++;
        }
        List<String> translatedPolls = new ArrayList<>(choices.size());
        for (int i = 0; i < choices.size(); i++) {
            TranslationResult pollResult = resolved[cursor++];
            translatedPolls.add(pollResult.text);
            if (detectedSource == null) detectedSource = pollResult.sourceLanguage;
        }
        return new PostTranslationOutput(translatedText, translatedPolls, detectedSource, provider.displayName());
    }

    private static void translateRequest(
            Object presenter,
            Object callback,
            long generation,
            TranslationProvider provider,
            @Nullable Object originalPostModel,
            String text,
            List<String> pollChoices,
            String targetLanguage,
            String sourceLanguage
    ) {
        try {
            PostTranslationOutput output = translatePostAndPolls(
                    provider,
                    text,
                    pollChoices,
                    sourceLanguage,
                    targetLanguage
            );
            postIfCurrent(presenter, generation, () ->
                    deliverTranslationCompleted(callback, originalPostModel, text, output, sourceLanguage, targetLanguage));
        } catch (Exception exception) {
            finishWithError(presenter, callback, generation, exception);
        }
    }

    static List<String> safeSnapshotPollChoices(List<String> choices) {
        try {
            return snapshotPollChoices(choices);
        } catch (IllegalArgumentException exception) {
            NewXLogger.printException(() -> "Skipping invalid NewX poll choices", exception);
            return Collections.emptyList();
        }
    }

    private static List<String> snapshotPollChoices(List<String> choices) {
        if (choices == null || choices.isEmpty()) return Collections.emptyList();
        if (choices.size() > MAX_POLL_CHOICES) {
            throw new IllegalArgumentException("NewX poll has more than four choices");
        }
        List<String> snapshot = new ArrayList<>(choices.size());
        for (String choice : choices) {
            if (choice == null || choice.trim().isEmpty()) {
                throw new IllegalArgumentException("NewX poll contains an empty choice");
            }
            snapshot.add(choice);
        }
        return Collections.unmodifiableList(snapshot);
    }

    private static boolean hasPollLabelAfter(Map<?, ?> bindings, int index) {
        for (int choice = index + 1; choice <= MAX_POLL_CHOICES; choice++) {
            if (bindings.containsKey("choice" + choice + "_label")) return true;
        }
        return bindings.containsKey("choice5_label");
    }

    static String normalizeLanguage(String language) {
        return TranslatorConfig.normalizeLanguage(language);
    }

    private static String localizeSourceLanguage(
            String sourceLanguage,
            String targetLanguage,
            String providerName
    ) {
        String language = sourceLanguage == null ? targetLanguage : sourceLanguage;
        Locale source = Locale.forLanguageTag(language);
        Locale display = Locale.getDefault();
        String localized = source.getDisplayLanguage(display);
        if (localized == null || localized.isEmpty()) localized = language;
        if (localized == null || localized.isEmpty()) return providerName;
        return localized + " · " + providerName;
    }

    private static void deliverTranslationCompleted(
            Object callback,
            @Nullable Object postModel,
            String postText,
            PostTranslationOutput output,
            @Nullable String sourceLanguage,
            String targetLanguage
    ) {
        String displayText = formatBilingual(output.translatedText, postText, bilingualEnabled());
        Object entityList = buildEntityListBridge(displayText, postModel);
        String localizedSource = localizeSourceLanguage(
                sourceLanguage == null ? output.detectedSource : sourceLanguage,
                targetLanguage,
                output.providerName
        );
        publishCompletedBridge(callback, displayText, entityList, output.translatedPolls, localizedSource);
    }

    private static void finishWithError(
            Object presenter,
            Object callback,
            long generation,
            Exception exception
    ) {
        NewXLogger.printException(() -> "NewX translation request failed", exception);
        postIfCurrent(presenter, generation, () -> publishErrorBridge(callback));
    }

    private static Object readPostModelBridge(Object presenter) {
        PostDetailsBridgeForTest bridge = postDetailsBridgeForTest;
        return bridge != null ? bridge.readPostModel(presenter) : readPostModel(presenter);
    }

    private static String readTextBridge(Object presenter) {
        PostDetailsBridgeForTest bridge = postDetailsBridgeForTest;
        return bridge != null ? bridge.readText(presenter) : readText(presenter);
    }

    private static String readSourceLanguageBridge(Object presenter) {
        PostDetailsBridgeForTest bridge = postDetailsBridgeForTest;
        return bridge != null ? bridge.readSourceLanguage(presenter) : readSourceLanguage(presenter);
    }

    private static List<String> readPollChoicesOrEmptyBridge(Object presenter) {
        PostDetailsBridgeForTest bridge = postDetailsBridgeForTest;
        return bridge != null ? bridge.readPollChoices(presenter) : readPollChoicesOrEmpty(presenter);
    }

    private static Object buildEntityListBridge(String displayText, @Nullable Object postModel) {
        PostDetailsBridgeForTest bridge = postDetailsBridgeForTest;
        return bridge != null
                ? bridge.buildEntityList(displayText, postModel)
                : PostEntitySpanner.buildEntityList(displayText, postModel);
    }

    private static void publishLoadingBridge(Object callback) {
        PostDetailsBridgeForTest bridge = postDetailsBridgeForTest;
        if (bridge != null) {
            bridge.publishLoading(callback);
        } else {
            publishLoading(callback);
        }
    }

    private static void publishCompletedBridge(
            Object callback,
            String displayText,
            Object entityList,
            List<String> translatedPolls,
            String localizedSource
    ) {
        PostDetailsBridgeForTest bridge = postDetailsBridgeForTest;
        if (bridge != null) {
            bridge.publishCompleted(callback, displayText, entityList, translatedPolls, localizedSource);
        } else {
            publishCompleted(callback, displayText, entityList, translatedPolls, localizedSource);
        }
    }

    private static void publishErrorBridge(Object callback) {
        PostDetailsBridgeForTest bridge = postDetailsBridgeForTest;
        if (bridge != null) {
            bridge.publishError(callback);
        } else {
            publishError(callback);
        }
    }

    private static void postIfCurrent(Object presenter, long generation, Runnable action) {
        boolean posted = mainHandler().post(() -> {
            Long current = LATEST_GENERATION.get(presenter);
            if (current == null || current != generation) return;
            try {
                action.run();
            } catch (RuntimeException exception) {
                NewXLogger.printException(() -> "Failed to publish NewX translation state", exception);
            } finally {
                clearGeneration(presenter, generation);
            }
        });
        if (!posted) clearGeneration(presenter, generation);
    }

    private static void clearGeneration(Object presenter, long generation) {
        Long current = LATEST_GENERATION.get(presenter);
        if (current != null && current == generation) LATEST_GENERATION.remove(presenter);
    }

    /** Uses the selected provider when it can translate arbitrary text, otherwise Google. */
    static TranslationProvider inlineTextProvider() {
        TranslationProvider selected = TranslatorConfig.shared().selected();
        if (TranslatorConfig.GOOGLE_ID.equals(selected.id())) return googleProvider();
        if (TranslatorConfig.BING_ID.equals(selected.id())) return bingProvider();
        if (selected.supportsText()) return selected;
        return googleProvider();
    }

    static TranslationProvider googleProvider() {
        return registeredProvider(googleProviderForTest, TranslatorConfig.GOOGLE_ID, "Google");
    }

    static TranslationProvider bingProvider() {
        return registeredProvider(bingProviderForTest, TranslatorConfig.BING_ID, "Bing");
    }

    private static TranslationProvider registeredProvider(
            @Nullable TranslationProvider testOverride,
            String id,
            String label
    ) {
        if (testOverride != null) return testOverride;
        for (TranslationProvider provider : TranslatorConfig.shared().providers()) {
            if (id.equals(provider.id())) return provider;
        }
        throw new IllegalStateException(label + " translation provider is not registered");
    }

    static String resolveTargetLanguage() {
        String target = normalizeLanguage(TranslatorConfig.shared().resolvedTargetLanguage());
        return target == null ? Locale.getDefault().toLanguageTag() : target;
    }

    static boolean menuEnabled() {
        return SettingsRegistry.getBooleanOrDefault(MENU_SETTING, true);
    }

    private static boolean forceButtonEnabled() {
        return SettingsRegistry.getBooleanOrDefault(FORCE_BUTTON_SETTING, false);
    }

    static boolean inlineEnabled() {
        ensureDiskCacheInitialized();
        // Auto-translation is driven through the same request hook, so it implies the inline
        // translator even when that switch on its own is off.
        return SettingsRegistry.getBooleanOrDefault(INLINE_SETTING, false) || autoTranslateEnabled();
    }

    private static String subtitleFor(String providerName, String sourceLanguage, String targetLanguage) {
        if (sourceLanguage == null) {
            return strOrFallback("piko_newx_translation_sheet_by", "Translated by %1$s", providerName);
        }
        if (TranslatorConfig.sameTranslationLanguage(sourceLanguage, targetLanguage)) {
            return strOrFallback(
                    "piko_newx_translation_sheet_already_in",
                    "Already in %1$s · %2$s",
                    displayLanguage(targetLanguage),
                    providerName
            );
        }
        return displayLanguage(sourceLanguage) + " → " + displayLanguage(targetLanguage) + " · " + providerName;
    }

    private static String displayLanguage(String languageTag) {
        String displayName = Locale.forLanguageTag(languageTag).getDisplayLanguage(Locale.getDefault());
        return displayName == null || displayName.isEmpty() ? languageTag : displayName;
    }

    private static void showSheet(
            Activity activity,
            String text,
            List<String> pollChoices,
            String postId,
            String sourceLanguage
    ) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        TranslationProvider provider = TranslatorConfig.shared().selected();
        String providerName = provider.displayName();
        String target = resolveTargetLanguage();
        String originalDisplay = formatSheetContent(text, pollChoices);

        TrayView sheet = new TrayView(activity);
        sheet.setTitle(strOrFallback("piko_newx_translation_sheet_title", "Translation"));

        // The original text stays visible until the provider answers.
        TextView body = SettingsUi.titleText(activity);
        body.setText(originalDisplay);
        body.setTextIsSelectable(true);
        // Align with the tray header's 24dp inset.
        int inset = PikoTheme.dpToPx(activity, 24f);
        body.setPadding(inset, PikoTheme.dpToPx(activity, 12f), inset, 0);
        // Measure selectable text at its full content height rather than letting it
        // consume the ScrollView's viewport hint and scroll internally.
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.addView(body, new LinearLayout.LayoutParams(-1, -2));
        sheet.setScrollableBodyView(content);

        // Only read and written on the UI thread.
        String[] translatedDisplay = new String[1];
        boolean[] showingOriginal = new boolean[1];

        ButtonView copy = SettingsUi.sheetButton(
                activity,
                strOrFallback("piko_newx_translation_sheet_copy", "Copy translation")
        );
        copy.setEnabled(false);
        copy.setOnClickListener(ignored -> {
            String value = showingOriginal[0] ? originalDisplay : translatedDisplay[0];
            if (value == null) return;
            ClipboardManager clipboard =
                    (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard == null) return;
            clipboard.setPrimaryClip(ClipData.newPlainText(
                    strOrFallback("piko_newx_translation_sheet_title", "Translation"),
                    value
            ));
            Utils.showToastShort(strOrFallback("piko_newx_translation_sheet_copied", "Copied translation"));
        });
        sheet.addButton(copy);

        ButtonView toggle = addHiddenTonalButton(
                activity, sheet, "piko_newx_translation_sheet_show_original", "Show original"
        );
        toggle.setOnClickListener(ignored -> {
            if (translatedDisplay[0] == null) return;
            showingOriginal[0] = !showingOriginal[0];
            if (showingOriginal[0]) {
                body.setText(originalDisplay);
                toggle.setText(strOrFallback("piko_newx_translation_sheet_show_translation", "Show translation"));
            } else {
                body.setText(translatedDisplay[0]);
                toggle.setText(strOrFallback("piko_newx_translation_sheet_show_original", "Show original"));
            }
        });

        ButtonView retry = addHiddenTonalButton(
                activity, sheet, "piko_newx_translation_sheet_retry", "Retry"
        );

        String effectiveSource = effectiveSourceHint(
                sourceLanguage,
                text,
                pollChoices,
                target,
                Collections.emptySet()
        );
        // Skip network request when the post is already in the target language.
        if (effectiveSource != null && TranslatorConfig.sameTranslationLanguage(effectiveSource, target)) {
            translatedDisplay[0] = originalDisplay;
            sheet.setSubtitle(subtitleFor(providerName, effectiveSource, target));
            copy.setEnabled(true);
            sheet.show();
            return;
        }

        Runnable startRequest = () -> {
            retry.setVisibility(View.GONE);
            toggle.setVisibility(View.GONE);
            copy.setEnabled(false);
            showingOriginal[0] = false;
            sheet.setSubtitle(strOrFallback("piko_newx_translation_sheet_translating", "Translating…"));

            MANUAL_EXECUTOR.execute(() -> {
                try {
                    PostTranslationOutput output = translateSheetContent(
                            provider,
                            postId,
                            text,
                            pollChoices,
                            effectiveSource,
                            target
                    );
                    String resolvedSource = output.detectedSource != null ? output.detectedSource : effectiveSource;
                    String formattedText = formatBilingual(output.translatedText, text, bilingualEnabled());
                    String rendered = formatSheetContent(formattedText, output.translatedPolls);
                    NewXUtils.runOnUiThread(() -> {
                        if (!sheet.isShowing()) return;
                        translatedDisplay[0] = rendered;
                        showingOriginal[0] = false;
                        body.setText(rendered);
                        sheet.setSubtitle(subtitleFor(output.providerName, resolvedSource, target));
                        copy.setEnabled(true);
                        toggle.setText(strOrFallback("piko_newx_translation_sheet_show_original", "Show original"));
                        toggle.setVisibility(View.VISIBLE);
                        retry.setVisibility(View.GONE);
                    });
                } catch (Exception exception) {
                    showTranslationFailure(sheet, retry, exception);
                }
            });
        };

        retry.setOnClickListener(ignored -> startRequest.run());
        sheet.show();
        startRequest.run();
    }

    private static PostTranslationOutput translateSheetContent(
            TranslationProvider provider,
            String postId,
            String text,
            List<String> pollChoices,
            String sourceLanguage,
            String target
    ) throws IOException {
        if (provider.supportsText()) {
            return translatePostAndPolls(provider, text, pollChoices, sourceLanguage, target);
        }
        try {
            TranslationResult postResult = TranslationCache.getOrLoadPost(provider, postId, text, target);
            List<String> translatedPolls = new ArrayList<>(pollChoices.size());
            if (!pollChoices.isEmpty()) {
                TranslationProvider google = googleProvider();
                String pollSource = postResult.sourceLanguage != null ? postResult.sourceLanguage : sourceLanguage;
                for (String choice : pollChoices) {
                    translatedPolls.add(TranslationCache.getOrLoadText(google, pollSource, target, choice).text);
                }
            }
            return new PostTranslationOutput(
                    postResult.text,
                    translatedPolls,
                    postResult.sourceLanguage,
                    provider.displayName()
            );
        } catch (IOException primaryFailure) {
            List<TranslationProvider> fallbacks = fallbackProvidersFor(provider);
            if (fallbacks.isEmpty()) throw primaryFailure;
            NewXLogger.printException(
                    () -> "Primary post translator " + provider.displayName() + " failed; falling back",
                    primaryFailure
            );
            return translatePostAndPolls(fallbacks.get(0), text, pollChoices, sourceLanguage, target);
        }
    }

    private static void showTranslationFailure(TrayView sheet, ButtonView retryButton, Exception exception) {
        NewXLogger.printException(() -> "NewX translation request failed", exception);
        NewXUtils.runOnUiThread(() -> {
            if (sheet.isShowing()) {
                sheet.setSubtitle(strOrFallback(
                        "piko_newx_translation_sheet_failed",
                        "Could not translate this post. Check your connection and try again."
                ));
                retryButton.setVisibility(View.VISIBLE);
            }
        });
    }

    private static ButtonView addHiddenTonalButton(
            Activity activity,
            TrayView sheet,
            String key,
            String fallback
    ) {
        ButtonView button = new ButtonView(activity, ButtonView.ButtonStyle.TONAL, strOrFallback(key, fallback));
        button.setPill(true);
        button.setVisibility(View.GONE);
        sheet.addButton(button);
        return button;
    }

    private static void toastFallback(String key, String fallback) {
        Utils.showToastShort(strOrFallback(key, fallback));
    }

    static String strOrFallback(String key, String fallback, Object... args) {
        try {
            String value = args.length == 0 ? StringRef.str(key) : StringRef.str(key, args);
            if (value != null && !value.isEmpty() && !value.equals(key)) return value;
        } catch (RuntimeException ignored) {
        }
        return args.length == 0 ? fallback : String.format(Locale.getDefault(), fallback, args);
    }

    private static boolean isTranslateAction(Object action) {
        return NewXPostOptions.isAction(action, OPTION_NAME);
    }

    private static String readPostTextOrNull(Object post) {
        return readOrNull(() -> readPostText(post));
    }

    private static Object readCanonicalPostOrNull(Object post) {
        return readOrNull(() -> readCanonicalPost(post));
    }

    /** Uses the complete note body when available, otherwise the post's displayed text range. */
    static String visibleText(Object post, String text) {
        if (post == null) return text;
        try {
            String noteText = readNoteText(post);
            boolean hasNoteText = noteText != null && !noteText.trim().isEmpty();
            int start = 0;
            int end = text == null ? 0 : text.codePointCount(0, text.length());
            Object entityList;
            if (hasNoteText) {
                entityList = readNoteEntityList(post);
            } else {
                if (text == null || text.isEmpty()) return text;
                Object range = readDisplayTextRange(post);
                if (range != null) {
                    start = readRangeStart(range);
                    end = readRangeEnd(range);
                }
                entityList = readEntityList(post);
            }

            String visible = selectVisibleText(text, noteText, start, end);
            return replaceUrlEntitiesWithDisplayUrls(visible, entityList);
        } catch (RuntimeException exception) {
            NewXLogger.printException(() -> "Failed to read the visible NewX post text", exception);
            return text;
        }
    }

    /** Replaces t.co short URLs with their display URLs using a post's PostEntityList. */
    static String replaceUrlEntitiesWithDisplayUrls(String visible, @Nullable Object entityList) {
        if (visible == null) return null;
        if (entityList != null) {
            List<?> urls = readUrlEntities(entityList);
            if (urls != null) {
                for (Object entity : urls) {
                    String url = readUrlEntityUrl(entity);
                    String displayUrl = readUrlEntityDisplayUrl(entity);
                    if (url != null && !url.isEmpty() && displayUrl != null && !displayUrl.isEmpty()) {
                        visible = visible.replace(url, displayUrl);
                    }
                }
            }
        }
        return visible.trim();
    }

    /** Reads the effective PostEntityList for a post model (note entity list for note posts). */
    @Nullable
    static Object readOriginalEntityList(@Nullable Object post) {
        if (post == null) return null;
        try {
            String noteText = readNoteText(post);
            if (noteText != null && !noteText.trim().isEmpty()) {
                Object noteEntities = readNoteEntityList(post);
                if (noteEntities != null) return noteEntities;
            }
            return readEntityList(post);
        } catch (RuntimeException exception) {
            return null;
        }
    }

    /** Uses a note's full body; ordinary posts continue to honor X's code-point display range. */
    static String selectVisibleText(String text, String noteText, int start, int end) {
        if (noteText != null && !noteText.trim().isEmpty()) return noteText.trim();
        if (text == null || text.isEmpty()) return text;

        int count = text.codePointCount(0, text.length());
        start = Math.max(0, Math.min(start, count));
        end = Math.max(start, Math.min(end, count));
        if (end > start) {
            return text.substring(text.offsetByCodePoints(0, start), text.offsetByCodePoints(0, end)).trim();
        }
        return text.trim();
    }

    private static Object readPostIdOrNull(Object post) {
        return readOrNull(() -> readPostId(post));
    }

    // Replaced at patch time with a typed read of the timeline post's text getter.
    private static String readPostText(Object post) {
        throw new IllegalStateException("Unpatched translation bridge");
    }

    // Replaced at patch time with a typed read of the timeline post's id getter.
    private static Object readPostId(Object post) {
        throw new IllegalStateException("Unpatched translation bridge");
    }

    // Display-text bridges, replaced at patch time with typed post-model reads.
    private static Object readCanonicalPost(Object timelinePost) {
        throw new IllegalStateException("Unpatched translation bridge");
    }

    private static Object readPostModel(Object presenter) {
        throw new IllegalStateException("Unpatched translation bridge");
    }

    private static String readNoteText(Object post) {
        throw new IllegalStateException("Unpatched translation bridge");
    }

    private static Object readNoteEntityList(Object post) {
        throw new IllegalStateException("Unpatched translation bridge");
    }

    private static Object readDisplayTextRange(Object post) {
        throw new IllegalStateException("Unpatched translation bridge");
    }

    static int readRangeStart(Object range) {
        throw new IllegalStateException("Unpatched translation bridge");
    }

    static int readRangeEnd(Object range) {
        throw new IllegalStateException("Unpatched translation bridge");
    }

    private static Object readEntityList(Object post) {
        throw new IllegalStateException("Unpatched translation bridge");
    }

    static List<?> readUrlEntities(Object entityList) {
        throw new IllegalStateException("Unpatched translation bridge");
    }

    static String readUrlEntityUrl(Object entity) {
        throw new IllegalStateException("Unpatched translation bridge");
    }

    static String readUrlEntityDisplayUrl(Object entity) {
        throw new IllegalStateException("Unpatched translation bridge");
    }

    private static String readText(Object presenter) {
        throw new IllegalStateException("Unpatched translation bridge");
    }

    private static String readSourceLanguage(Object presenter) {
        throw new IllegalStateException("Unpatched translation bridge");
    }

    private static List<String> readPollChoices(Object presenter) {
        throw new IllegalStateException("Unpatched translation bridge");
    }

    private static String readBindingString(Object value) {
        throw new IllegalStateException("Unpatched translation bridge");
    }

    private static void publishLoading(Object callback) {
        throw new IllegalStateException("Unpatched translation bridge");
    }

    private static void publishCompleted(
            Object callback,
            String translatedText,
            Object entityList,
            List<String> translatedPolls,
            String localizedSourceLanguage
    ) {
        throw new IllegalStateException("Unpatched translation bridge");
    }

    private static void publishError(Object callback) {
        throw new IllegalStateException("Unpatched translation bridge");
    }

    static final class ProviderTextResult {
        final TranslationResult result;
        final TranslationProvider provider;

        ProviderTextResult(TranslationResult result, TranslationProvider provider) {
            this.result = result;
            this.provider = provider;
        }
    }

    static final class ProviderBatchResult {
        final List<TranslationResult> results;
        final TranslationProvider provider;

        ProviderBatchResult(List<TranslationResult> results, TranslationProvider provider) {
            this.results = results;
            this.provider = provider;
        }
    }

    static final class PostTranslationOutput {
        final String translatedText;
        final List<String> translatedPolls;
        final String detectedSource;
        final String providerName;

        PostTranslationOutput(
                String translatedText,
                List<String> translatedPolls,
                String detectedSource,
                String providerName
        ) {
            this.translatedText = translatedText;
            this.translatedPolls = translatedPolls;
            this.detectedSource = detectedSource;
            this.providerName = providerName;
        }
    }

    private static final class AvailableMeta {
        final String providerName;
        @Nullable
        final String detectedSource;

        AvailableMeta(String providerName, @Nullable String detectedSource) {
            this.providerName = providerName;
            this.detectedSource = detectedSource;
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

        IdentityWeakRef(Object referent, ReferenceQueue<Object> queue) {
            super(referent, queue);
            this.identityHash = System.identityHashCode(referent);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof IdentityWeakRef ref)) return false;
            Object mine = get();
            return mine != null && mine == ref.get();
        }

        @Override
        public int hashCode() {
            return identityHash;
        }
    }

    private static final class InFlightTask implements Runnable {
        private final Set<String> inFlightSet;
        private final List<String> stateKeys;
        private final Runnable delegate;

        InFlightTask(Set<String> inFlightSet, List<String> stateKeys, Runnable delegate) {
            this.inFlightSet = inFlightSet;
            this.stateKeys = stateKeys;
            this.delegate = delegate;
        }

        void onDropped() {
            inFlightSet.removeAll(stateKeys);
        }

        @Override
        public void run() {
            delegate.run();
        }
    }

    static final class OnScreenBatchItem {
        final String stateKey;
        final Object stateHolder;
        final TranslationProvider provider;
        @Nullable
        final Object originalPost;
        final String text;
        @Nullable
        final String sourceHint;
        final String targetLanguage;
        final boolean bilingual;

        OnScreenBatchItem(
                String stateKey,
                Object stateHolder,
                TranslationProvider provider,
                @Nullable Object originalPost,
                String text,
                @Nullable String sourceHint,
                String targetLanguage,
                boolean bilingual
        ) {
            this.stateKey = stateKey;
            this.stateHolder = stateHolder;
            this.provider = provider;
            this.originalPost = originalPost;
            this.text = text;
            this.sourceHint = sourceHint;
            this.targetLanguage = targetLanguage;
            this.bilingual = bilingual;
        }
    }

    private static final class OnScreenBatchKey {
        final String providerId;
        final String providerDisplayName;
        @Nullable
        final String sourceHint;
        final String targetLanguage;
        final boolean bilingual;

        OnScreenBatchKey(
                String providerId,
                String providerDisplayName,
                @Nullable String sourceHint,
                String targetLanguage,
                boolean bilingual
        ) {
            this.providerId = providerId;
            this.providerDisplayName = providerDisplayName;
            this.sourceHint = sourceHint;
            this.targetLanguage = targetLanguage;
            this.bilingual = bilingual;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof OnScreenBatchKey that)) return false;
            return bilingual == that.bilingual
                    && Objects.equals(providerId, that.providerId)
                    && Objects.equals(providerDisplayName, that.providerDisplayName)
                    && Objects.equals(sourceHint, that.sourceHint)
                    && Objects.equals(targetLanguage, that.targetLanguage);
        }

        @Override
        public int hashCode() {
            return Objects.hash(providerId, providerDisplayName, sourceHint, targetLanguage, bilingual);
        }
    }

    private static final class PrefetchCandidate {
        final String stateKey;
        @Nullable
        final Object originalPost;
        final String text;
        final List<String> pollChoices;
        @Nullable
        final String sourceHint;
        final String targetLanguage;
        final boolean bilingual;

        PrefetchCandidate(
                String stateKey,
                @Nullable Object originalPost,
                String text,
                List<String> pollChoices,
                @Nullable String sourceHint,
                String targetLanguage,
                boolean bilingual
        ) {
            this.stateKey = stateKey;
            this.originalPost = originalPost;
            this.text = text;
            this.pollChoices = pollChoices;
            this.sourceHint = sourceHint;
            this.targetLanguage = targetLanguage;
            this.bilingual = bilingual;
        }
    }

    static final class PrefetchPostInput {
        final String postId;
        final String text;
        final String sourceLanguage;
        final List<String> pollChoices;

        PrefetchPostInput(String postId, String text, @Nullable String sourceLanguage, List<String> pollChoices) {
            this.postId = postId;
            this.text = text;
            this.sourceLanguage = sourceLanguage;
            this.pollChoices = pollChoices == null ? Collections.emptyList() : pollChoices;
        }
    }

    private interface CanonicalPostReader {
        String text(Object post);
        String visibleText(Object post, String rawText);
        List<String> pollChoices(Object post);
        String sourceLanguage(Object post);
        Object postId(Object post);
    }

    private interface QuotedPostReader {
        String visibleText(Object quotedPost);
    }

    private static final CanonicalPostReader PRODUCTION_POST_READER = new CanonicalPostReader() {
        @Override public String text(Object post) { return readModelTextOrNull(post); }
        @Override public String visibleText(Object post, String rawText) { return PostTranslator.visibleText(post, rawText); }
        @Override public List<String> pollChoices(Object post) { return readModelPollChoicesOrNull(post); }
        @Override public String sourceLanguage(Object post) { return readModelSourceLanguageOrNull(post); }
        @Override public Object postId(Object post) { return readModelIdOrNull(post); }
    };

    private static final QuotedPostReader PRODUCTION_QUOTED_READER =
            q -> PostTranslator.visibleText(q, readModelTextOrNull(q));

    @FunctionalInterface
    interface AvailableBuilderForTest {
        Object build(String displayText, @Nullable Object originalPost, List<String> translatedPolls);
    }

    interface ComposeBridgeForTest {
        Object createState(@Nullable Object initialValue);
        Object readState(Object holder);
        void writeState(Object holder, @Nullable Object value);
    }

    interface PostDetailsBridgeForTest {
        Object readPostModel(Object presenter);
        String readText(Object presenter);
        String readSourceLanguage(Object presenter);
        List<String> readPollChoices(Object presenter);
        Object buildEntityList(String displayText, @Nullable Object postModel);
        void publishLoading(Object callback);
        void publishCompleted(
                Object callback,
                String displayText,
                Object entityList,
                List<String> translatedPolls,
                String localizedSource
        );
        void publishError(Object callback);
    }

    private static final class TimelineSnapshot {
        final List<TrackedEntry> entries;
        final Map<String, Integer> idToIndex;
        final Map<String, Integer> textSigToIndex;
        final AtomicInteger lastLookaheadAnchor = new AtomicInteger(-1);
        final AtomicInteger lastPrefetchedEnd = new AtomicInteger(-1);

        TimelineSnapshot(
                List<TrackedEntry> entries,
                Map<String, Integer> idToIndex,
                Map<String, Integer> textSigToIndex
        ) {
            this.entries = entries;
            this.idToIndex = idToIndex;
            this.textSigToIndex = textSigToIndex;
        }
    }

    private static final class TrackedEntry {
        @Nullable final WeakReference<Object> postRef;
        @Nullable final String postId;
        final String visibleText;
        @Nullable final String textSig;
        @Nullable final String sourceLanguage;
        final List<String> pollChoices;
        @Nullable final String quotedVisible;
        @Nullable final String quotedSig;
        @Nullable final String nestedQuotedVisible;
        @Nullable final String nestedQuotedSig;

        TrackedEntry(
                @Nullable Object post,
                @Nullable String postId,
                String visibleText,
                @Nullable String sourceLanguage,
                List<String> pollChoices,
                @Nullable String quotedVisible,
                @Nullable String nestedQuotedVisible
        ) {
            this.postRef = post != null ? new WeakReference<>(post) : null;
            this.postId = postId;
            this.visibleText = visibleText == null ? "" : visibleText;
            this.textSig = textSignature(this.visibleText);
            this.sourceLanguage = sourceLanguage;
            this.pollChoices = pollChoices == null ? Collections.emptyList() : pollChoices;
            this.quotedVisible = quotedVisible;
            this.quotedSig = textSignature(quotedVisible);
            this.nestedQuotedVisible = nestedQuotedVisible;
            this.nestedQuotedSig = textSignature(nestedQuotedVisible);
        }
    }

    private static final class PrefetchTextItem {
        final String stateKey;
        @Nullable final WeakReference<Object> postRef;
        @Nullable final Object directPost;
        final String text;
        @Nullable final String sourceHint;
        final String targetLanguage;
        final boolean bilingual;
        final boolean isQuoted;

        PrefetchTextItem(
                String stateKey,
                @Nullable WeakReference<Object> postRef,
                @Nullable Object directPost,
                String text,
                @Nullable String sourceHint,
                String targetLanguage,
                boolean bilingual,
                boolean isQuoted
        ) {
            this.stateKey = stateKey;
            this.postRef = postRef;
            this.directPost = directPost;
            this.text = text;
            this.sourceHint = sourceHint;
            this.targetLanguage = targetLanguage;
            this.bilingual = bilingual;
            this.isQuoted = isQuoted;
        }

        @Nullable
        Object originalPost() {
            if (directPost != null) return directPost;
            return postRef != null ? postRef.get() : null;
        }
    }

    private static final class PrefetchPriorityTask implements Runnable {
        private static final AtomicLong SEQ = new AtomicLong();

        private final Set<String> inFlightSet;
        private final List<String> stateKeys;
        final long generation;
        final int rank;
        final long sequenceNumber;
        @Nullable final CompletableFuture<Void> doneFuture;
        private final Runnable delegate;

        PrefetchPriorityTask(
                Set<String> inFlightSet,
                List<String> stateKeys,
                long generation,
                int rank,
                @Nullable CompletableFuture<Void> doneFuture,
                Runnable delegate
        ) {
            this.inFlightSet = inFlightSet;
            this.stateKeys = stateKeys;
            this.generation = generation;
            this.rank = rank;
            this.sequenceNumber = SEQ.incrementAndGet();
            this.doneFuture = doneFuture;
            this.delegate = delegate;
        }

        void onDropped() {
            inFlightSet.removeAll(stateKeys);
            if (doneFuture != null) {
                doneFuture.complete(null);
            }
        }

        @Override
        public void run() {
            try {
                delegate.run();
            } finally {
                if (doneFuture != null) {
                    doneFuture.complete(null);
                }
            }
        }
    }

    private static final class BoundedPrefetchPriorityQueue extends AbstractQueue<Runnable>
            implements BlockingQueue<Runnable> {
        private static final Comparator<Runnable> PRIORITY_ORDER = (a, b) -> {
            PrefetchPriorityTask pa = a instanceof PrefetchPriorityTask ? (PrefetchPriorityTask) a : null;
            PrefetchPriorityTask pb = b instanceof PrefetchPriorityTask ? (PrefetchPriorityTask) b : null;
            if (pa != null && pb != null) {
                int genCmp = Long.compare(pb.generation, pa.generation);
                if (genCmp != 0) return genCmp;
                int rankCmp = Integer.compare(pa.rank, pb.rank);
                if (rankCmp != 0) return rankCmp;
                return Long.compare(pa.sequenceNumber, pb.sequenceNumber);
            }
            if (pa != null) return -1;
            if (pb != null) return 1;
            return 0;
        };

        private final ReentrantLock lock = new ReentrantLock();
        private final Condition notEmpty = lock.newCondition();
        private final PriorityQueue<Runnable> pq;
        private final int capacity;

        BoundedPrefetchPriorityQueue(int capacity) {
            this.capacity = capacity;
            this.pq = new PriorityQueue<>(Math.max(16, capacity), PRIORITY_ORDER);
        }

        private Runnable findLowestPriorityLocked() {
            Runnable worst = null;
            for (Runnable item : pq) {
                if (worst == null || PRIORITY_ORDER.compare(item, worst) > 0) {
                    worst = item;
                }
            }
            return worst;
        }

        private static void notifyDropped(@Nullable Runnable dropped) {
            if (dropped instanceof PrefetchPriorityTask task) {
                task.onDropped();
            } else if (dropped instanceof InFlightTask task) {
                task.onDropped();
            }
        }

        @Override
        public boolean offer(Runnable runnable) {
            if (runnable == null) throw new NullPointerException();
            Runnable dropped = null;
            lock.lock();
            try {
                if (pq.size() < capacity) {
                    pq.offer(runnable);
                    notEmpty.signal();
                    return true;
                }
                Runnable worst = findLowestPriorityLocked();
                if (worst != null && PRIORITY_ORDER.compare(runnable, worst) < 0) {
                    pq.remove(worst);
                    dropped = worst;
                    pq.offer(runnable);
                    notEmpty.signal();
                } else {
                    return false;
                }
            } finally {
                lock.unlock();
            }
            notifyDropped(dropped);
            return true;
        }

        @Override
        public void put(Runnable runnable) {
            if (!offer(runnable)) {
                notifyDropped(runnable);
            }
        }

        @Override
        public boolean offer(Runnable runnable, long timeout, TimeUnit unit) {
            return offer(runnable);
        }

        @Override
        public Runnable take() throws InterruptedException {
            lock.lockInterruptibly();
            try {
                while (pq.isEmpty()) {
                    notEmpty.await();
                }
                return pq.poll();
            } finally {
                lock.unlock();
            }
        }

        @Override
        @Nullable
        public Runnable poll() {
            lock.lock();
            try {
                return pq.poll();
            } finally {
                lock.unlock();
            }
        }

        @Override
        @Nullable
        public Runnable poll(long timeout, TimeUnit unit) throws InterruptedException {
            long nanos = unit.toNanos(timeout);
            lock.lockInterruptibly();
            try {
                while (pq.isEmpty()) {
                    if (nanos <= 0L) return null;
                    nanos = notEmpty.awaitNanos(nanos);
                }
                return pq.poll();
            } finally {
                lock.unlock();
            }
        }

        @Override
        @Nullable
        public Runnable peek() {
            lock.lock();
            try {
                return pq.peek();
            } finally {
                lock.unlock();
            }
        }

        @Override
        public int remainingCapacity() {
            lock.lock();
            try {
                return Math.max(0, capacity - pq.size());
            } finally {
                lock.unlock();
            }
        }

        @Override
        public int size() {
            lock.lock();
            try {
                return pq.size();
            } finally {
                lock.unlock();
            }
        }

        @Override
        public boolean contains(@Nullable Object o) {
            if (o == null) return false;
            lock.lock();
            try {
                return pq.contains(o);
            } finally {
                lock.unlock();
            }
        }

        @Override
        public boolean remove(@Nullable Object o) {
            if (o == null) return false;
            lock.lock();
            try {
                return pq.remove(o);
            } finally {
                lock.unlock();
            }
        }

        @Override
        public void clear() {
            List<Runnable> removed;
            lock.lock();
            try {
                removed = new ArrayList<>(pq);
                pq.clear();
            } finally {
                lock.unlock();
            }
            for (Runnable r : removed) {
                notifyDropped(r);
            }
        }

        @Override
        public int drainTo(java.util.Collection<? super Runnable> c) {
            return drainTo(c, Integer.MAX_VALUE);
        }

        @Override
        public int drainTo(java.util.Collection<? super Runnable> c, int maxElements) {
            if (c == null) throw new NullPointerException();
            if (c == this) throw new IllegalArgumentException();
            if (maxElements <= 0) return 0;
            lock.lock();
            try {
                int count = 0;
                while (count < maxElements && !pq.isEmpty()) {
                    c.add(pq.poll());
                    count++;
                }
                return count;
            } finally {
                lock.unlock();
            }
        }

        @Override
        public Iterator<Runnable> iterator() {
            List<Runnable> snapshot;
            lock.lock();
            try {
                snapshot = new ArrayList<>(pq);
            } finally {
                lock.unlock();
            }
            return snapshot.iterator();
        }
    }

    private static final class BoundedLifoBlockingQueue extends LinkedBlockingDeque<Runnable> {
        private static final long serialVersionUID = 1L;

        BoundedLifoBlockingQueue(int capacity) {
            super(capacity);
        }

        @Override
        public boolean offer(Runnable runnable) {
            for (int attempts = 0; attempts < 8; attempts++) {
                if (offerFirst(runnable)) return true;
                Runnable dropped = pollLast();
                if (dropped instanceof InFlightTask task) {
                    task.onDropped();
                }
            }
            return offerFirst(runnable);
        }
    }

    private static final class TranslationThreadFactory implements ThreadFactory {
        private final String prefix;
        private final int priority;
        private final AtomicLong nextId = new AtomicLong();

        TranslationThreadFactory(String prefix) {
            this(prefix, Thread.NORM_PRIORITY);
        }

        TranslationThreadFactory(String prefix, int priority) {
            this.prefix = prefix;
            this.priority = priority;
        }

        @Override
        public Thread newThread(Runnable runnable) {
            Thread thread = new Thread(runnable, prefix + nextId.incrementAndGet());
            thread.setDaemon(true);
            thread.setPriority(priority);
            return thread;
        }
    }
}
