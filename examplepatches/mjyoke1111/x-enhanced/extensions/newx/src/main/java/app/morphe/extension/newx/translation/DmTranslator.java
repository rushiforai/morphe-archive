package app.morphe.extension.newx.translation;

import android.os.Handler;
import android.os.Looper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.newx.settings.NewXLogger;

/**
 * Automatically translates Direct Message chat bubbles using the configured NewX translator.
 * Subscribes the DM text composable to a per-message Compose MutableState so translations appear
 * reactively without blocking composition, and clears text entities whenever the message text is
 * replaced so Compose's AnnotatedString builder never sees out-of-bounds entity ranges.
 */
public final class DmTranslator {
    public static final String DM_AUTO_SETTING = "newx.translation.dm_auto";

    static final long RETRY_TTL_MS = 30_000L;
    private static final int MAX_STATES = 256;
    private static final int QUEUE_CAPACITY = 64;

    private static volatile Handler mainHandler;
    private static volatile Object dmEpochState;
    private static final AtomicLong DM_EPOCH = new AtomicLong();
    private static volatile boolean hasTrackedTranslations;
    private static final Object DM_SKIPPED = new Object();

    private static final LinkedHashMap<String, Object> DM_STATES =
            new LinkedHashMap<String, Object>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Object> eldest) {
                    return size() > MAX_STATES;
                }
            };

    // Tracks translated -> original text so Compose restart scopes that capture the rewritten text
    // parameter never re-translate an already translated (or bilingual) message and can cleanly
    // restore or re-translate the original text when settings change.
    private static final LinkedHashMap<String, String> TRANSLATED_TO_ORIGINAL =
            new LinkedHashMap<String, String>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                    return size() > MAX_STATES;
                }
            };

    private static final Set<String> IN_FLIGHT = ConcurrentHashMap.newKeySet();

    private static final ThreadPoolExecutor EXECUTOR = new ThreadPoolExecutor(
            2,
            2,
            30L,
            TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(QUEUE_CAPACITY),
            new DmThreadFactory(),
            new ThreadPoolExecutor.AbortPolicy()
    );

    static {
        EXECUTOR.allowCoreThreadTimeOut(true);
        TranslationCache.addClearListener(DmTranslator::clearStates);
    }

    private DmTranslator() {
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
        synchronized (DM_STATES) {
            holders = new ArrayList<>(DM_STATES.values());
            DM_STATES.clear();
        }
        IN_FLIGHT.clear();
        long nextEpoch = DM_EPOCH.incrementAndGet();
        Object epochHolder = dmEpochState;
        if (epochHolder != null) {
            PostTranslator.postWriteComposeState(epochHolder, nextEpoch);
        }
        if (!holders.isEmpty()) {
            PostTranslator.postResetComposeStates(holders);
        }
    }

    static void clearTrackingForTest() {
        synchronized (TRANSLATED_TO_ORIGINAL) {
            TRANSLATED_TO_ORIGINAL.clear();
            hasTrackedTranslations = false;
        }
    }

    public static boolean dmAutoTranslateEnabled() {
        return PostTranslator.autoTranslateAllEnabled()
                || SettingsRegistry.getBooleanOrDefault(DM_AUTO_SETTING, false);
    }

    /**
     * Hooked inside X's DM chat text composable right after startRestartGroup. Returns the
     * original {@code text} reference untouched whenever DM auto-translation is disabled, the
     * message is blank or not in a distinct foreign script, or translation is still loading/failed.
     */
    public static String translateDmText(String text) {
        if (text == null || text.trim().isEmpty()) return text;
        try {
            String original = unwrapOriginalText(text);
            if (!dmAutoTranslateEnabled()) {
                Object existingEpoch = dmEpochState;
                if (existingEpoch != null) {
                    try {
                        PostTranslator.readComposeState(existingEpoch);
                    } catch (RuntimeException ignored) {
                    }
                }
                return original;
            }

            subscribeDmEpoch();

            String target = PostTranslator.resolveTargetLanguage();
            Set<String> excluded = TranslatorConfig.shared().excludedLanguages();
            if (!shouldAutoTranslateDm(original, target, excluded)) {
                return original;
            }

            TranslationProvider provider = PostTranslator.inlineTextProvider();
            boolean bilingual = PostTranslator.bilingualEnabled();
            String stateKey = dmStateKey(provider, target, bilingual, original);
            Object stateHolder = getOrCreateState(stateKey);
            Object current = PostTranslator.readComposeState(stateHolder);
            if (current == DM_SKIPPED) {
                return original;
            }
            if (current instanceof FailedEntry failed) {
                if (System.currentTimeMillis() - failed.failedAtMs < RETRY_TTL_MS) {
                    return original;
                }
            } else if (current instanceof String translated) {
                rememberTranslation(translated, original);
                return translated;
            }

            TranslationResult cached = TranslationCache.get(provider, null, target, original);
            if (cached != null) {
                String formatted = formatDmResult(original, cached, target, excluded, bilingual);
                if (formatted == null) return original;
                rememberTranslation(formatted, original);
                return formatted;
            }

            if (IN_FLIGHT.add(stateKey)) {
                try {
                    EXECUTOR.execute(() -> runDmTranslation(
                            stateKey,
                            stateHolder,
                            provider,
                            original,
                            target,
                            excluded,
                            bilingual
                    ));
                } catch (RejectedExecutionException exception) {
                    IN_FLIGHT.remove(stateKey);
                }
            }
            return original;
        } catch (RuntimeException exception) {
            NewXLogger.printException(() -> "NewX DM auto-translation failed", exception);
            return text;
        }
    }

    /**
     * Preserves DM text entities untouched when the message text did not change, and returns an
     * empty list whenever the text was replaced by a translation so Compose's AnnotatedString
     * builder cannot throw IndexOutOfBoundsException on stale offsets.
     */
    public static List<?> resolveDmEntities(
            String originalText,
            String translatedText,
            List<?> originalEntities
    ) {
        if (translatedText == originalText) {
            return originalEntities;
        }
        return Collections.emptyList();
    }

    static boolean shouldAutoTranslateDm(String text, String targetLanguage, Set<String> excludedLanguages) {
        if (text == null || text.trim().isEmpty() || targetLanguage == null || targetLanguage.isEmpty()) {
            return false;
        }
        return LanguageDetector.shouldAutoTranslateText(text, targetLanguage, excludedLanguages);
    }

    static String dmStateKey(
            TranslationProvider provider,
            String targetLanguage,
            boolean bilingual,
            String text
    ) {
        return provider.id() + "|" + provider.displayName() + "|" + targetLanguage
                + "|" + (bilingual ? "B" : "S") + "|" + text.length() + ":" + text;
    }

    static String formatDmResult(
            String original,
            TranslationResult result,
            String targetLanguage,
            Set<String> excludedLanguages,
            boolean bilingual
    ) {
        if (result == null || result.text == null || result.text.trim().isEmpty()) return null;
        String detected = result.sourceLanguage;
        if (detected != null
                && (TranslatorConfig.sameTranslationLanguage(detected, targetLanguage)
                || TranslatorConfig.isLanguageExcluded(detected, excludedLanguages))) {
            return null;
        }
        if (detected == null && ArticleTranslator.normalizedEquals(original, result.text)) {
            return null;
        }
        String display = PostTranslator.formatBilingual(result.text, original, bilingual);
        if (display.trim().isEmpty() || display.equals(original)) {
            return null;
        }
        return display;
    }

    private static String unwrapOriginalText(String text) {
        if (!hasTrackedTranslations) return text;
        synchronized (TRANSLATED_TO_ORIGINAL) {
            String original = TRANSLATED_TO_ORIGINAL.get(text);
            return original != null ? original : text;
        }
    }

    private static void rememberTranslation(String translated, String original) {
        if (translated == null || original == null || translated.equals(original)) return;
        synchronized (TRANSLATED_TO_ORIGINAL) {
            TRANSLATED_TO_ORIGINAL.put(translated, original);
            hasTrackedTranslations = true;
        }
    }

    private static Object getOrCreateState(String stateKey) {
        synchronized (DM_STATES) {
            Object existing = DM_STATES.get(stateKey);
            if (existing != null) return existing;
            Object created = PostTranslator.createComposeState(null);
            DM_STATES.put(stateKey, created);
            return created;
        }
    }

    private static void subscribeDmEpoch() {
        Object holder = dmEpochState;
        if (holder == null) {
            synchronized (DM_EPOCH) {
                holder = dmEpochState;
                if (holder == null) {
                    holder = PostTranslator.createComposeState(DM_EPOCH.get());
                    dmEpochState = holder;
                }
            }
        }
        PostTranslator.readComposeState(holder);
    }

    private static void runDmTranslation(
            String stateKey,
            Object stateHolder,
            TranslationProvider provider,
            String original,
            String targetLanguage,
            Set<String> excludedLanguages,
            boolean bilingual
    ) {
        try {
            String platformDetected = LanguageDetector.detectWithPlatformClassifier(original);
            if (platformDetected != null
                    && !TranslatorConfig.hasDistinctForeignScript(original, targetLanguage, excludedLanguages)
                    && (TranslatorConfig.sameTranslationLanguage(platformDetected, targetLanguage)
                    || TranslatorConfig.isLanguageExcluded(platformDetected, excludedLanguages))) {
                publishState(stateHolder, DM_SKIPPED);
                return;
            }
            PostTranslator.ProviderTextResult output = PostTranslator.translateTextCachedWithFallback(
                    provider,
                    original,
                    null,
                    targetLanguage
            );
            String formatted = formatDmResult(
                    original,
                    output.result,
                    targetLanguage,
                    excludedLanguages,
                    bilingual
            );
            if (formatted == null) {
                publishState(stateHolder, DM_SKIPPED);
                return;
            }
            rememberTranslation(formatted, original);
            publishState(stateHolder, formatted);
        } catch (Exception exception) {
            NewXLogger.printException(() -> "NewX DM translation request failed", exception);
            publishState(stateHolder, new FailedEntry(System.currentTimeMillis()));
        } finally {
            IN_FLIGHT.remove(stateKey);
        }
    }

    private static void publishState(Object stateHolder, Object value) {
        try {
            mainHandler().post(() -> {
                try {
                    PostTranslator.writeComposeState(stateHolder, value);
                } catch (RuntimeException exception) {
                    NewXLogger.printException(() -> "Failed to publish NewX DM translation", exception);
                }
            });
        } catch (RuntimeException | LinkageError ignored) {
            // Pure-JVM unit tests have no Android Looper; live Compose holders only exist on device.
        }
    }

    private static final class FailedEntry {
        final long failedAtMs;

        FailedEntry(long failedAtMs) {
            this.failedAtMs = failedAtMs;
        }
    }

    private static final class DmThreadFactory implements ThreadFactory {
        private final AtomicInteger nextId = new AtomicInteger(1);

        @Override
        public Thread newThread(Runnable runnable) {
            Thread thread = new Thread(runnable, "Piko-Translate-DM-" + nextId.getAndIncrement());
            thread.setDaemon(true);
            return thread;
        }
    }
}
