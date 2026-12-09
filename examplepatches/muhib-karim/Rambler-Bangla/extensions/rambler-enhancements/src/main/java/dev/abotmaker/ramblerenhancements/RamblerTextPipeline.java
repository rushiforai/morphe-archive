package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.Log;
import android.view.inputmethod.EditorInfo;

import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaNormalizer;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerPunctuation;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFixSettings;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerSpokenCommands;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * Post-dictation productivity pipeline for Gboard Rambler:
 * <ol>
 *   <li>Hands-Free Voice Send &amp; Search Suffixes (opt-in, strictly gated on the active field's
 *       {@link EditorInfo#imeOptions} action).</li>
 *   <li>Deterministic Voice Snippets (spoken trigger &rarr; exact literal expansion).</li>
 *   <li>Post-Dictation Find &amp; Replace (plain text or regex, optional case-sensitive and
 *       per-app scope) + global/per-app Strip Trailing Period.</li>
 *   <li>Local Dictation History (on-device 50-entry ring buffer).</li>
 * </ol>
 *
 * <p>Also tracks foreground {@link EditorInfo} on {@code AgenticDictationExtension.onActivateInternal}
 * so per-app behavior overrides (Append-only, App context, Strip trailing period) update live
 * before each dictation starts.</p>
 */
public final class RamblerTextPipeline {
    private static final String TAG = "RamblerEnhancements";
    public static final String PREF_KEY_SNIPPETS_JSON = "pref_rambler_snippets_v1";
    public static final String PREF_KEY_REPLACE_RULES_JSON = "pref_rambler_replace_rules_v1";
    public static final String PREF_KEY_HISTORY_JSON = "pref_rambler_history_v1";
    public static final int MAX_HISTORY_ENTRIES = 50;
    public static final int MAX_HISTORY_ENTRY_CHARS = 1000;
    private static final long IME_ACTION_POST_DELAY_MS = 35L;
    private static final int MAX_PATTERN_CACHE_SIZE = 128;

    private static final List<String> DEFAULT_BANGLA_SEND_TRIGGERS =
            Collections.unmodifiableList(Arrays.asList("সেন্ড করো", "পাঠিয়ে দাও"));
    private static final List<String> DEFAULT_BANGLA_SEARCH_TRIGGERS =
            Collections.unmodifiableList(Arrays.asList("সার্চ করো", "খুঁজে দাও"));

    // Preserves abbreviations like "e.g.", "i.e.", "U.S.", "a.m.", "Mr.", "Dr.", "vs.", "etc."
    private static final Pattern DOTTED_ABBREVIATION =
            Pattern.compile("(?i)(?:^|[\\s(\\[\"'])(?:(?:[a-z]\\.){2,}|(?:mr|mrs|ms|dr|prof|jr|sr|st|vs|etc|fig|no)\\.)$");
    private static final Pattern WHITESPACE_SPLIT = Pattern.compile("\\s+");
    private static final Pattern TRIGGER_DELIM_SPLIT = Pattern.compile("[,\\r\\n;]+");
    private static final Pattern LEADING_TRIGGER_SEP =
            Pattern.compile("[\\s,;:\\-\\u2014\\uFF0C]+$");
    private static final Object RULES_CACHE_LOCK = new Object();
    private static String cachedSendTriggersRaw;
    private static List<Pattern> cachedSendTriggerPatterns = Collections.emptyList();
    private static String cachedSearchTriggersRaw;
    private static List<Pattern> cachedSearchTriggerPatterns = Collections.emptyList();

    private static final Object PATTERN_CACHE_LOCK = new Object();
    private static final LinkedHashMap<String, Pattern> PATTERN_CACHE =
            new LinkedHashMap<String, Pattern>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Pattern> eldest) {
                    return size() > MAX_PATTERN_CACHE_SIZE;
                }
            };

    public static final class SnippetRule {
        public final String id;
        public final String trigger;
        public final String expansion;
        public final boolean enabled;

        public SnippetRule(String id, String trigger, String expansion, boolean enabled) {
            this.id = (id == null || id.trim().isEmpty())
                    ? "snip_" + System.currentTimeMillis()
                    : id.trim();
            this.trigger = trigger == null ? "" : trigger.trim();
            this.expansion = expansion == null ? "" : expansion;
            this.enabled = enabled;
        }
    }

    public static final class ReplaceRule {
        public final String id;
        public final String find;
        public final String replace;
        public final boolean regex;
        public final boolean caseSensitive;
        public final boolean wholeWord;
        public final List<String> packages;
        public final boolean enabled;

        public ReplaceRule(
                String id,
                String find,
                String replace,
                boolean regex,
                boolean caseSensitive,
                Collection<String> packages,
                boolean enabled) {
            this(id, find, replace, regex, caseSensitive, false, packages, enabled);
        }

        public ReplaceRule(
                String id,
                String find,
                String replace,
                boolean regex,
                boolean caseSensitive,
                boolean wholeWord,
                Collection<String> packages,
                boolean enabled) {
            this.id = (id == null || id.trim().isEmpty())
                    ? "rep_" + System.currentTimeMillis()
                    : id.trim();
            this.find = find == null ? "" : find;
            this.replace = replace == null ? "" : replace;
            this.regex = regex;
            this.caseSensitive = caseSensitive;
            this.wholeWord = wholeWord;
            LinkedHashSet<String> cleaned = new LinkedHashSet<String>();
            if (packages != null) {
                for (String pkg : packages) {
                    if (pkg != null && !pkg.trim().isEmpty()) {
                        cleaned.add(pkg.trim());
                    }
                }
            }
            this.packages = Collections.unmodifiableList(new ArrayList<String>(cleaned));
            this.enabled = enabled;
        }

        public boolean appliesToPackage(String packageName) {
            if (packages.isEmpty()) {
                return true;
            }
            if (packageName == null || packageName.trim().isEmpty()) {
                return false;
            }
            return packages.contains(packageName.trim());
        }
    }

    public static final class StageStep {
        public final String stage;
        public final String input;
        public final String output;
        public final String note;
        public final boolean changed;
        public final long durationUs;

        public StageStep(
                String stage,
                String input,
                String output,
                String note,
                boolean changed,
                long durationUs) {
            this.stage = stage == null ? "" : stage;
            this.input = input == null ? "" : input;
            this.output = output == null ? "" : output;
            this.note = note == null ? "" : note;
            this.changed = changed;
            this.durationUs = Math.max(0L, durationUs);
        }
    }

    public static final class PipelineTrace {
        public final String raw;
        public final String finalText;
        public final String effectivePromptPreview;
        public final long totalLatencyUs;
        public final int matchedAction;
        public final List<StageStep> steps;

        public PipelineTrace(
                String raw,
                String finalText,
                String effectivePromptPreview,
                long totalLatencyUs,
                int matchedAction,
                List<StageStep> steps) {
            this.raw = raw == null ? "" : raw;
            this.finalText = finalText == null ? "" : finalText;
            this.effectivePromptPreview = effectivePromptPreview == null ? "" : effectivePromptPreview;
            this.totalLatencyUs = Math.max(0L, totalLatencyUs);
            this.matchedAction = matchedAction;
            this.steps = steps == null
                    ? Collections.<StageStep>emptyList()
                    : Collections.unmodifiableList(new ArrayList<StageStep>(steps));
        }
    }

    public static final class HistoryEntry {
        public final String id;
        public final long timestampMs;
        public final String packageName;
        public final String text;

        public HistoryEntry(String id, long timestampMs, String packageName, String text) {
            this.id = (id == null || id.trim().isEmpty())
                    ? "hist_" + timestampMs
                    : id.trim();
            this.timestampMs = timestampMs;
            this.packageName = packageName == null ? "" : packageName.trim();
            this.text = text == null ? "" : text;
        }
    }

    public static final class ProcessedCommit {
        public final String text;
        public final int imeActionToTrigger; // 0 = none, IME_ACTION_SEND (4), IME_ACTION_SEARCH (3)

        public ProcessedCommit(String text, int imeActionToTrigger) {
            this.text = text == null ? "" : text;
            this.imeActionToTrigger = imeActionToTrigger;
        }
    }

    interface ActionDispatcher {
        void dispatch(Object pcn, int imeAction);
    }

    private static final String MANUAL_INCOGNITO_RUNTIME_CLASS =
            "dev.jason.gboardpatches.extension.manualincognito.GboardManualIncognitoRuntime";
    private static volatile Method cachedManualIncognitoPredicate;
    private static volatile boolean manualIncognitoChecked;
    private static volatile EditorInfo activeEditorInfo;
    private static volatile Class<?> cachedExtClass;
    private static volatile Field cachedExtContextField;
    private static volatile Class<?> cachedImeEntryOwnerClass;
    private static volatile Field cachedImeEntryField;
    private static volatile boolean imeEntryFieldChecked;
    private static volatile Class<?> cachedLocaleExtClass;
    private static volatile Method cachedLocaleExtMethod;
    private static volatile boolean localeExtMethodChecked;
    private static volatile Class<?> cachedEntryClass;
    private static volatile Method cachedEntryGMethod;
    private static volatile Method cachedEntryPMethod;
    private static volatile Method cachedEntryQMethod;
    private static volatile Class<?> cachedImeDefClass;
    private static volatile Field cachedImeDefCField;
    private static volatile Handler cachedDispatchMainHandler;
    private static volatile Class<?> cachedPcnClass;
    private static volatile Method cachedPcnEditorInfoMethod;
    private static volatile Method cachedPcnPerformActionMethod;
    private static volatile ActionDispatcher actionDispatcherOverrideForTesting;
    private static final long IDLE_BANGLA_PRELOAD_DELAY_MS = 1500L;
    private static final Object IDLE_PRELOAD_LOCK = new Object();
    private static Handler idlePreloadHandler;
    private static final Runnable IDLE_BANGLA_PRELOAD_RUNNABLE = new Runnable() {
        @Override
        public void run() {
            if (!shouldPreloadBanglaForCurrentKeyboard(null)) {
                return;
            }
            preloadBanglaEnginesAsync();
        }
    };

    private RamblerTextPipeline() {
    }

    /** Clears cached foreground {@link EditorInfo} when the keyboard hides to prevent stale reuse. */
    public static void clearActiveEditorInfo() {
        activeEditorInfo = null;
        RamblerVoiceCommandRuntime.onEditorFieldChanged(null);
    }

    /**
     * Queries optional {@code GboardManualIncognitoRuntime.applyIncognitoPredicate(false)} via a
     * one-time cached reflective lookup; returns {@code false} only when the optional class is absent.
     */
    static boolean isManualIncognitoActive() {
        Method method = cachedManualIncognitoPredicate;
        if (method == null && !manualIncognitoChecked) {
            try {
                Class<?> cls = Class.forName(MANUAL_INCOGNITO_RUNTIME_CLASS);
                method = cls.getMethod("applyIncognitoPredicate", boolean.class);
                cachedManualIncognitoPredicate = method;
            } catch (ClassNotFoundException | NoSuchMethodException missing) {
                // Optional extension module absent in minimal builds.
            } catch (Throwable ignored) {
                return false;
            }
            manualIncognitoChecked = true;
        }
        if (method == null) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(method.invoke(null, Boolean.FALSE));
        } catch (Throwable ignored) {
            return false;
        }
    }

    static void clearForTesting() {
        activeEditorInfo = null;
        RamblerVoiceCommandRuntime.resetForTesting();
        cachedExtClass = null;
        cachedExtContextField = null;
        cachedImeEntryOwnerClass = null;
        cachedImeEntryField = null;
        imeEntryFieldChecked = false;
        cachedLocaleExtClass = null;
        cachedLocaleExtMethod = null;
        localeExtMethodChecked = false;
        cachedEntryClass = null;
        cachedEntryGMethod = null;
        cachedEntryPMethod = null;
        cachedEntryQMethod = null;
        cachedImeDefClass = null;
        cachedImeDefCField = null;
        cachedDispatchMainHandler = null;
        cachedPcnClass = null;
        cachedPcnEditorInfoMethod = null;
        cachedPcnPerformActionMethod = null;
        actionDispatcherOverrideForTesting = null;
        RamblerRulesStore.clearCaches();
        synchronized (RULES_CACHE_LOCK) {
            cachedSendTriggersRaw = null;
            cachedSendTriggerPatterns = Collections.emptyList();
            cachedSearchTriggersRaw = null;
            cachedSearchTriggerPatterns = Collections.emptyList();
        }
        synchronized (PATTERN_CACHE_LOCK) {
            PATTERN_CACHE.clear();
        }
    }

    static void setActionDispatcherForTesting(ActionDispatcher dispatcher) {
        actionDispatcherOverrideForTesting = dispatcher;
    }

    /**
     * Hook called at entry of {@code AgenticDictationExtension.onActivateInternal(EditorInfo)}
     * (via {@code invoke-static/range {p0 .. p1}}). Tracks the active {@link EditorInfo} and
     * refreshes per-app behavior flag overrides before dictation begins.
     */
    public static void onExtensionActivate(Object agenticExtension, EditorInfo editorInfo) {
        try {
            activeEditorInfo = editorInfo;
            Context ctx = extractContext(agenticExtension);
            if (ctx == null) {
                ctx = RamblerFlagRuntime.resolveContext();
            }
            String pkg = editorInfo == null ? null : editorInfo.packageName;
            RamblerFlagRuntime.onActivePackageChanged(ctx, pkg);
            syncActiveGboardKeyboard(agenticExtension);
            syncUserDictionaryWordsOnceAsync(ctx);
            // Settle any in-flight auto-learn span and scope voice command undo stack to this field.
            RamblerLearnedFixesTracker.onFieldChanged(ctx, editorInfo);
            RamblerVoiceCommandRuntime.onEditorFieldChanged(editorInfo);
        } catch (Throwable throwable) {
            logWarningSafely("onExtensionActivate hook failed", throwable);
        }
    }

    private static final AtomicBoolean USER_DICT_SYNC_STARTED = new AtomicBoolean(false);
    private static final AtomicBoolean PENDING_DICT_FLUSH_RUNNING = new AtomicBoolean(false);

    /** Fail-closed Direct-Boot user-unlocked check (SecurityException / errors return {@code false}). */
    static boolean isUserUnlockedSafely(Context ctx) {
        if (ctx == null) {
            return false;
        }
        if (android.os.Build.VERSION.SDK_INT < 24) {
            return true;
        }
        try {
            android.os.UserManager um =
                    (android.os.UserManager) ctx.getSystemService(Context.USER_SERVICE);
            return um == null || um.isUserUnlocked();
        } catch (SecurityException se) {
            return false;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void syncUserDictionaryWordsOnceAsync(Context ctx) {
        if (ctx == null || !isUserUnlockedSafely(ctx)) {
            return;
        }
        if (!USER_DICT_SYNC_STARTED.compareAndSet(false, true)) {
            return;
        }
        try {
            Context appCtx = ctx.getApplicationContext();
            if (appCtx == null) {
                appCtx = ctx;
            }
            final Context targetCtx = appCtx;
            Thread t = new Thread(() -> {
                try {
                    RamblerMuseStatsBridge.readWords(targetCtx);
                } catch (Throwable ignored) {
                }
                cleanupLegacyNeuralCache(targetCtx);
            }, "rambler-user-dict-sync");
            t.setDaemon(true);
            t.setPriority(Thread.NORM_PRIORITY);
            t.start();
        } catch (Throwable ignored) {
            USER_DICT_SYNC_STARTED.set(false);
        }
    }

    private static void flushPendingDictionaryWordsAsync(Context ctx) {
        if (ctx == null || !isUserUnlockedSafely(ctx)) {
            return;
        }
        if (!PENDING_DICT_FLUSH_RUNNING.compareAndSet(false, true)) {
            return;
        }
        try {
            Context appCtx = ctx.getApplicationContext();
            final Context targetCtx = appCtx != null ? appCtx : ctx;
            Thread t = new Thread(() -> {
                try {
                    RamblerBackupManager.flushPendingDictionaryWords(targetCtx);
                } catch (Throwable ignored) {
                } finally {
                    PENDING_DICT_FLUSH_RUNNING.set(false);
                }
            }, "rambler-dict-flush");
            t.setDaemon(true);
            t.setPriority(Thread.NORM_PRIORITY);
            t.start();
        } catch (Throwable ignored) {
            PENDING_DICT_FLUSH_RUNNING.set(false);
        }
    }

    /**
     * One-shot upgrade cleanup for users updating from v37.0.0: deletes any leftover cached
     * {@code rambler-neural/} directory (GGUF model / extracted native library) in both CE and
     * DE app storage so users immediately reclaim disk space cleanly.
     */
    private static void cleanupLegacyNeuralCache(Context ctx) {
        if (ctx == null) {
            return;
        }
        try {
            java.io.File filesDir = ctx.getFilesDir();
            if (filesDir != null) {
                cleanupLegacyNeuralCacheDir(new java.io.File(filesDir, "rambler-neural"));
            }
        } catch (Throwable ignored) {
        }
        try {
            if (android.os.Build.VERSION.SDK_INT >= 24) {
                Context deCtx = ctx.createDeviceProtectedStorageContext();
                java.io.File deFilesDir = deCtx == null ? null : deCtx.getFilesDir();
                if (deFilesDir != null) {
                    cleanupLegacyNeuralCacheDir(new java.io.File(deFilesDir, "rambler-neural"));
                }
            }
        } catch (Throwable ignored) {
        }
    }

    static void cleanupLegacyNeuralCacheDir(java.io.File dir) {
        if (dir == null || !dir.exists()) {
            return;
        }
        try {
            if (dir.isDirectory()) {
                java.io.File[] children = dir.listFiles();
                if (children != null) {
                    for (java.io.File child : children) {
                        cleanupLegacyNeuralCacheDir(child);
                    }
                }
            }
            //noinspection ResultOfMethodCallIgnored
            dir.delete();
        } catch (Throwable ignored) {
        }
    }

    /**
     * Hook called on voice dictation start ({@code AgenticDictationExtension.f(Lyvx;)V}) so
     * keyboard layout changes mid-field are always captured for both Rambler+ and Rambler Lite.
     */
    public static void onVoiceStart(Object agenticExtension) {
        syncActiveGboardKeyboard(agenticExtension);
    }

    /**
     * Returns true when offline Bangla engines should be warmed for the current keyboard layout.
     * Strictly returns {@code false} on English / Latin layouts so opening or typing on the
     * English keyboard incurs zero Bangla CPU or GC overhead.
     */
    public static boolean shouldPreloadBanglaForCurrentKeyboard(Context context) {
        if (!RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC
                && !RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT) {
            return false;
        }
        if (GboardRamblerScriptFix.areAllBanglaEnginesLoaded()) {
            return false;
        }
        try {
            if (context != null && !GboardRamblerScriptFixSettings.isEnabled(context)) {
                return false;
            }
            return GboardRamblerScriptFix.currentLayout3() != 3;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Schedules a single debounced, post-animation Bangla engine warm-up on Bangla/Mixed
     * keyboards only. No-op on English keyboards or once engines are already loaded.
     */
    public static void scheduleIdleBanglaPreload(Context context) {
        if (!shouldPreloadBanglaForCurrentKeyboard(context)) {
            cancelPendingBanglaPreload();
            return;
        }
        try {
            Looper mainLooper = Looper.getMainLooper();
            if (mainLooper == null) {
                preloadBanglaEnginesAsync();
                return;
            }
            synchronized (IDLE_PRELOAD_LOCK) {
                if (idlePreloadHandler == null) {
                    idlePreloadHandler = new Handler(mainLooper);
                }
                idlePreloadHandler.removeCallbacks(IDLE_BANGLA_PRELOAD_RUNNABLE);
                idlePreloadHandler.postDelayed(
                        IDLE_BANGLA_PRELOAD_RUNNABLE, IDLE_BANGLA_PRELOAD_DELAY_MS);
            }
        } catch (Throwable ignored) {
        }
    }

    /** Cancels any pending deferred Bangla warm-up (e.g. keyboard closed or switched to English). */
    public static void cancelPendingBanglaPreload() {
        try {
            synchronized (IDLE_PRELOAD_LOCK) {
                if (idlePreloadHandler != null) {
                    idlePreloadHandler.removeCallbacks(IDLE_BANGLA_PRELOAD_RUNNABLE);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Warms offline Bangla accuracy engines sequentially on a single lowest-priority background
     * daemon thread (zero UI/RenderThread contention).
     */
    public static void preloadBanglaEnginesAsync() {
        if (!RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC
                && !RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT) {
            return;
        }
        try {
            GboardRamblerScriptFix.preloadAllEnginesQuietAsync();
        } catch (Throwable ignored) {
        }
    }

    /**
     * Refreshes the active Gboard keyboard locale + layout descriptor ({@code বাংলা},
     * {@code abc -> বাংলা}, or {@code English (US)}) and warms the Bangla engines asynchronously
     * ONLY when a Bangla or Mixed layout is active (never on English/Latin keyboards).
     */
    static void syncActiveGboardKeyboard(Object agenticExtension) {
        if (!RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC
                && !RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT) {
            return;
        }
        try {
            String localeTag = extractActiveGboardLocale(agenticExtension);
            String layoutDescriptor = extractActiveGboardLayoutDescriptor(agenticExtension);
            if (localeTag != null || layoutDescriptor != null) {
                GboardRamblerScriptFix.setActiveGboardKeyboard(localeTag, layoutDescriptor);
            }
            if (GboardRamblerScriptFix.currentLayout3() == 3) {
                cancelPendingBanglaPreload();
            } else {
                preloadBanglaEnginesAsync();
            }
        } catch (Throwable ignored) {
        }
    }

    private static String extractActiveGboardLocale(Object agenticExtension) {
        if (agenticExtension == null) {
            return null;
        }
        try {
            Class<?> cls = agenticExtension.getClass();
            Method method = cachedLocaleExtMethod;
            if (cls != cachedLocaleExtClass || !localeExtMethodChecked) {
                try {
                    method = cls.getMethod("w");
                } catch (Throwable ignored) {
                    method = null;
                }
                cachedLocaleExtMethod = method;
                cachedLocaleExtClass = cls;
                localeExtMethodChecked = true;
            }
            if (method == null) {
                return null;
            }
            Object tagObj = method.invoke(agenticExtension);
            if (tagObj != null) {
                String tag = tagObj.toString();
                if (tag != null && !tag.trim().isEmpty()) {
                    return tag.trim();
                }
            }
        } catch (Throwable ignored) {
            // Fall back to InputMethodSubtype detection.
        }
        return null;
    }

    /**
     * Reads Gboard's active {@code InputMethodEntry} ({@code Lpev;} on {@code Lohq;->K}) to extract
     * both the {@code ImeDef.stringId} (e.g. {@code ime_bengali_bangladesh} vs
     * {@code ime_bengali_india_transliteration} vs {@code ime_bengali_latin}) and layout variant
     * ({@code Lpev;->p()} / {@code q()}), so {@code বাংলা} and {@code abc -> বাংলা} are cleanly
     * distinguished even when their base language tag is Bengali.
     */
    private static String extractActiveGboardLayoutDescriptor(Object agenticExtension) {
        if (agenticExtension == null) {
            return null;
        }
        try {
            Object entry = findActiveInputMethodEntry(agenticExtension);
            if (entry == null) {
                return null;
            }
            Class<?> entryCls = entry.getClass();
            if (entryCls != cachedEntryClass) {
                Method g = null;
                Method p = null;
                Method q = null;
                try {
                    g = entryCls.getMethod("g");
                } catch (Throwable ignored) {
                }
                try {
                    Method pm = entryCls.getMethod("p");
                    if (pm.getParameterTypes().length == 0 && pm.getReturnType() == String.class) {
                        p = pm;
                    }
                } catch (Throwable ignored) {
                }
                try {
                    Method qm = entryCls.getMethod("q");
                    if (qm.getParameterTypes().length == 0 && qm.getReturnType() == String.class) {
                        q = qm;
                    }
                } catch (Throwable ignored) {
                }
                cachedEntryGMethod = g;
                cachedEntryPMethod = p;
                cachedEntryQMethod = q;
                cachedEntryClass = entryCls;
            }
            StringBuilder sb = new StringBuilder();
            // 1. ImeDef.c (stringId) via Lpev.g()
            Method gMethod = cachedEntryGMethod;
            if (gMethod != null) {
                try {
                    Object imeDef = gMethod.invoke(entry);
                    if (imeDef != null) {
                        Class<?> defCls = imeDef.getClass();
                        Field cField = cachedImeDefCField;
                        if (defCls != cachedImeDefClass) {
                            try {
                                cField = defCls.getField("c");
                            } catch (Throwable ignored) {
                                cField = null;
                            }
                            cachedImeDefCField = cField;
                            cachedImeDefClass = defCls;
                        }
                        if (cField != null) {
                            Object stringId = cField.get(imeDef);
                            if (stringId instanceof String s && !s.trim().isEmpty()) {
                                sb.append(s.trim());
                            }
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
            // 2. Variant string via Lpev.p() and Lpev.q()
            Method pMethod = cachedEntryPMethod;
            if (pMethod != null) {
                try {
                    Object val = pMethod.invoke(entry);
                    if (val instanceof String s && !s.trim().isEmpty()) {
                        if (sb.length() > 0) {
                            sb.append('|');
                        }
                        sb.append(s.trim());
                    }
                } catch (Throwable ignored) {
                }
            }
            Method qMethod = cachedEntryQMethod;
            if (qMethod != null) {
                try {
                    Object val = qMethod.invoke(entry);
                    if (val instanceof String s && !s.trim().isEmpty()) {
                        if (sb.length() > 0) {
                            sb.append('|');
                        }
                        sb.append(s.trim());
                    }
                } catch (Throwable ignored) {
                }
            }
            return sb.length() == 0 ? null : sb.toString();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object findActiveInputMethodEntry(Object agenticExtension) {
        Class<?> ownerCls = agenticExtension.getClass();
        if (ownerCls == cachedImeEntryOwnerClass && imeEntryFieldChecked) {
            Field cachedField = cachedImeEntryField;
            if (cachedField == null) {
                return null;
            }
            try {
                return cachedField.get(agenticExtension);
            } catch (Throwable ignored) {
                return null;
            }
        }
        Field foundField = null;
        Object foundVal = null;
        Class<?> cls = ownerCls;
        while (cls != null && cls != Object.class && foundField == null) {
            try {
                Field kField = cls.getDeclaredField("K");
                kField.setAccessible(true);
                Object val = kField.get(agenticExtension);
                if (val != null && hasMethod(val.getClass(), "g") && hasMethod(val.getClass(), "p")) {
                    foundField = kField;
                    foundVal = val;
                    break;
                }
            } catch (Throwable ignored) {
            }
            for (Field field : cls.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                Class<?> ft = field.getType();
                if (ft.isPrimitive() || ft == String.class) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    Object val = field.get(agenticExtension);
                    if (val != null && hasImeDefGetter(val.getClass())) {
                        foundField = field;
                        foundVal = val;
                        break;
                    }
                } catch (Throwable ignored) {
                }
            }
            cls = cls.getSuperclass();
        }
        cachedImeEntryField = foundField;
        cachedImeEntryOwnerClass = ownerCls;
        imeEntryFieldChecked = true;
        return foundVal;
    }

    private static boolean hasMethod(Class<?> cls, String name) {
        try {
            cls.getMethod(name);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean hasImeDefGetter(Class<?> cls) {
        try {
            Method g = cls.getMethod("g");
            return g.getReturnType().getName().endsWith(".ImeDef");
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Hook called inside {@code AgenticDictationExtension}'s dictation commit method right after
     * {@code pcn.beginBatchEdit()} and before BOTH direct-append and diff-edit branches.
     * Always returns a non-null {@link String} (or the original string if unchanged/disabled).
     */
    public static String processCommitText(Object pcn, String rawText) {
        return processCommitTextInternal(pcn, null, rawText);
    }

    /**
     * Package-private entry point for Tier 4 Direct ASR that supplies the validated live
     * {@link EditorInfo} directly without mutating global {@code activeEditorInfo}.
     */
    static String processCommitTextWithEditorInfo(EditorInfo explicitEditorInfo, String rawText) {
        return processCommitTextInternal(null, explicitEditorInfo, rawText);
    }

    private static String processCommitTextInternal(
            Object pcn, EditorInfo explicitEditorInfo, String rawText) {
        boolean productivityOn = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
        boolean banglaOn = RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC;
        if (rawText == null || (!productivityOn && !banglaOn)) {
            return rawText;
        }
        try {
            Context ctx = RamblerFlagRuntime.resolveContext();
            EditorInfo editorInfo = explicitEditorInfo != null ? explicitEditorInfo : resolveEditorInfo(pcn);
            // Pure-JVM unit tests invoke processCommitText(null, text) with jvmLayoutKind != 0
            // and no Android Context/pcn; on Android/Robolectric, null EditorInfo always fails closed.
            boolean headlessJvmLayoutTest = (pcn == null && explicitEditorInfo == null && ctx == null
                    && editorInfo == null && GboardRamblerScriptFix.jvmLayoutKind != 0);
            boolean sensitiveField = headlessJvmLayoutTest
                    ? isManualIncognitoActive()
                    : isSensitiveOrIncognitoField(editorInfo);
            // Fail-closed privacy guard: never mutate, log, learn, or dispatch actions in
            // password / PIN / incognito / unknown fields.
            if (sensitiveField) {
                return rawText;
            }

            String text = rawText;
            int preMatchedAction = 0;

            // 1. Detect & strip Voice Send / Search suffix triggers BEFORE Bangla script conversion
            //    so English triggers (e.g. "আমি এখন বাসায় যাচ্ছি, hit send.") are matched cleanly
            //    instead of being transliterated into "হিট সেন্ড।".
            boolean preCheckedDirectAction = false;
            if (productivityOn && ctx != null && !text.isEmpty()) {
                preCheckedDirectAction = true;
                ProcessedCommit preDirect = detectAndStripDirectActionSuffix(ctx, text, editorInfo);
                if (preDirect.imeActionToTrigger != 0) {
                    text = preDirect.text;
                    preMatchedAction = preDirect.imeActionToTrigger;
                }
            }

            // 2. Rambler Bangla phonetic & multilingual voice script normalization runs next
            //    so downstream Spoken Commands, Snippets, Find & Replace, history, and stats see
            //    normalized Bengali Unicode.
            String textBeforeBangla = text;
            boolean banglaEnabled = ctx == null
                    ? GboardRamblerScriptFixSettings.isEnabled()
                    : GboardRamblerScriptFixSettings.isEnabled(ctx);
            if (banglaOn && banglaEnabled && !text.isEmpty()) {
                try {
                    String converted = GboardRamblerScriptFix.processVoice(ctx, text);
                    if (converted != null) {
                        text = converted;
                    }
                } catch (Throwable banglaErr) {
                    logWarningSafely("Rambler Bangla processVoice failed; preserving text", banglaErr);
                }
            }
            boolean textChangedByBangla = !text.equals(textBeforeBangla);

            // 2.5. True InputConnection-backed standalone voice commands (EN & Bangla).
            //      Runs right after Bangla script conversion so both rawText and Bangla-normalized
            //      text are available for exact whole-utterance matching.
            if (productivityOn
                    && ctx != null
                    && RamblerEnhancementsSettings.readVoiceControlCommandsEnabled(ctx)) {
                RamblerVoiceCommandRuntime.CommandResult cmd =
                        RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                                ctx,
                                RamblerVoiceOrbRuntime.getActiveInputMethodService(),
                                pcn,
                                editorInfo,
                                rawText,
                                text);
                if (cmd != null && cmd.handled) {
                    return "";
                }
            }

            if (!productivityOn || ctx == null) {
                if (banglaOn && banglaEnabled && !text.isEmpty()) {
                    boolean spokenOn = ctx == null || readSpokenEditCommandsEnabled(ctx);
                    if (spokenOn) {
                        boolean bnAliases = ctx == null || readSpokenEditBanglaAliasesEnabled(ctx);
                        text = GboardRamblerSpokenCommands.apply(
                                text, bnAliases, allowSpokenLineBreaks(editorInfo));
                    }
                    if (!text.isEmpty()
                            && preMatchedAction == 0
                            && !isSearchBarField(editorInfo)
                            && GboardRamblerScriptFix.currentLayout3() != 3) {
                        text = applyAutoPunctuationSafely(ctx, text);
                    }
                }
                return text;
            }
            String packageName = editorInfo != null
                    ? editorInfo.packageName
                    : RamblerFlagRuntime.getActivePackageName();

            ProcessedCommit result = transformTextInternal(
                    ctx,
                    text,
                    editorInfo,
                    packageName,
                    preMatchedAction,
                    banglaOn && banglaEnabled,
                    true,
                    preCheckedDirectAction && !textChangedByBangla);

            if (result.text != null && !result.text.trim().isEmpty()) {
                RamblerVoiceCommandRuntime.recordDictationCommit(editorInfo, result.text);
            }

            RamblerDictationStats.onDictationCommitted(ctx, result.text);

            // Auto "learn from my fixes" (opt-in; default OFF). Records the dictated span so a
            // later manual correction can be classified.
            RamblerLearnedFixesTracker.onDictationCommitted(
                    ctx, pcn, editorInfo, text, result.text);

            // Also learn any @handles / @domains dictated via Rambler voice typing.
            if (RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS
                    && RamblerAtMentionStore.isEnabled(ctx)) {
                RamblerAtMentionStore.recordTokensFromText(ctx, result.text);
            }

            if (RamblerEnhancementsSettings.readHistoryEnabled(ctx)) {
                String trimmed = result.text.trim();
                if (!trimmed.isEmpty()) {
                    recordHistory(ctx, packageName, trimmed, System.currentTimeMillis());
                }
            }

            flushPendingDictionaryWordsAsync(ctx);

            if (result.imeActionToTrigger != 0 && pcn != null) {
                dispatchImeAction(pcn, result.imeActionToTrigger);
            } else if (pcn != null
                    && result.imeActionToTrigger == 0
                    && RamblerEnhancementsSettings.readByokCleanupEnabled(ctx)
                    && result.text != null
                    && result.text.length() >= 6) {
                android.inputmethodservice.InputMethodService liveIms =
                        RamblerVoiceOrbRuntime.getActiveInputMethodService();
                if (liveIms != null) {
                    RamblerByokCleanupEngine.schedulePostCommitRefine(
                            ctx,
                            liveIms,
                            editorInfo,
                            result.text,
                            GboardRamblerScriptFix.currentLayout3(),
                            RamblerEnhancementsSettings.buildByokCleanupConfig(ctx));
                }
            }
            return result.text;
        } catch (Throwable throwable) {
            logWarningSafely("processCommitText failed; preserving stock text", throwable);
            return rawText;
        }
    }

    /** Fail-closed guard: never run Bangla script conversion or logging in password, incognito, or unknown fields. */
    public static boolean isSensitiveOrIncognitoField(EditorInfo editorInfo) {
        if (isManualIncognitoActive()) {
            return true;
        }
        if (editorInfo == null) {
            return true;
        }
        if ((editorInfo.imeOptions & EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0) {
            return true;
        }
        String privateOpts = editorInfo.privateImeOptions;
        if (privateOpts != null && !privateOpts.isEmpty()) {
            String lowerOpts = privateOpts.toLowerCase(Locale.ROOT);
            if (lowerOpts.contains("otp")
                    || lowerOpts.contains("pin")
                    || lowerOpts.contains("password")) {
                return true;
            }
        }
        int inputType = editorInfo.inputType;
        int cls = inputType & InputType.TYPE_MASK_CLASS;
        int var = inputType & InputType.TYPE_MASK_VARIATION;
        if (cls == InputType.TYPE_CLASS_TEXT) {
            return var == InputType.TYPE_TEXT_VARIATION_PASSWORD
                    || var == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                    || var == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD;
        }
        if (cls == InputType.TYPE_CLASS_NUMBER) {
            return var == InputType.TYPE_NUMBER_VARIATION_PASSWORD;
        }
        return false;
    }

    private static String applyAutoPunctuationSafely(Context ctx, String text) {
        try {
            boolean autoPunctOn = ctx == null
                    ? GboardRamblerScriptFixSettings.isAutoPunctuationEnabled()
                    : readAutoPunctEnabled(ctx);
            if (!autoPunctOn) {
                return text;
            }
            String punctMode = ctx == null
                    ? GboardRamblerScriptFixSettings.getAutoPunctuationMode()
                    : readAutoPunctMode(ctx);
            String punctuated = GboardRamblerBanglaNormalizer.applyAutoPunctuation(
                    text, punctMode, true);
            return punctuated != null ? punctuated : text;
        } catch (Throwable banglaErr) {
            logWarningSafely("Rambler Bangla applyAutoPunctuation failed; preserving text", banglaErr);
            return text;
        }
    }

    public static ProcessedCommit transformText(
            Context context, String rawText, EditorInfo editorInfo, String packageName) {
        return transformTextInternal(context, rawText, editorInfo, packageName, 0, false, false, false);
    }

    private static ProcessedCommit transformTextInternal(
            Context context,
            String rawText,
            EditorInfo editorInfo,
            String packageName,
            int preMatchedAction,
            boolean runAutoPunct,
            boolean privacyAlreadyChecked,
            boolean directActionAlreadyChecked) {
        if (rawText == null || context == null) {
            return new ProcessedCommit(rawText == null ? "" : rawText, preMatchedAction);
        }
        if (!privacyAlreadyChecked && isSensitiveOrIncognitoField(editorInfo)) {
            return new ProcessedCommit(rawText, 0);
        }
        String text = rawText;
        int matchedAction = preMatchedAction;

        // 1. Hands-free Voice Send / Search suffix detection (if not already stripped pre-voice,
        //    also catches Romanized Bengali triggers converted to "পাঠিয়ে দাও" / "খুঁজে দাও" by voice).
        if (matchedAction == 0 && !directActionAlreadyChecked && !text.isEmpty()) {
            ProcessedCommit direct = detectAndStripDirectActionSuffix(context, text, editorInfo);
            if (direct.imeActionToTrigger != 0) {
                text = direct.text;
                matchedAction = direct.imeActionToTrigger;
            }
        }

        // 1.5. Precision-guarded Spoken Formatting & Inline Edit Commands (opt-in / pref-gated).
        if (!text.isEmpty() && readSpokenEditCommandsEnabled(context)) {
            text = GboardRamblerSpokenCommands.apply(
                    text,
                    readSpokenEditBanglaAliasesEnabled(context),
                    allowSpokenLineBreaks(editorInfo));
        }

        // 1.75. On-device Bangla Auto-Punctuation runs AFTER post-voice Voice Send/Search suffix
        //       stripping and Spoken Edit Commands (skipped on search bars, after Voice Send/Search
        //       strip, and in English layout).
        if (runAutoPunct
                && !text.isEmpty()
                && matchedAction == 0
                && !isSearchBarField(editorInfo)
                && GboardRamblerScriptFix.currentLayout3() != 3) {
            text = applyAutoPunctuationSafely(context, text);
        }

        // 2. Deterministic Voice Snippets (longest trigger first, literal replacement).
        if (!text.isEmpty()) {
            text = applySnippets(text, readSnippets(context));
        }

        List<ReplaceRule> replaceRules = text.isEmpty()
                ? Collections.<ReplaceRule>emptyList()
                : readReplaceRules(context);

        // 2.5. Auto-learned fixes (opt-in; sensitive-field gated; manual Find & Replace rules win).
        if (!text.isEmpty()
                && RamblerEnhancementsSettings.readAutoLearnFixesEnabled(context)) {
            List<RamblerLearnedFixes.FixRecord> learned = RamblerLearnedFixes.readActiveFixes(context);
            if (!learned.isEmpty()) {
                java.util.Set<String> manualKeys = Collections.emptySet();
                if (!replaceRules.isEmpty()) {
                    manualKeys = new LinkedHashSet<String>();
                    for (ReplaceRule r : replaceRules) {
                        if (r != null && r.enabled && !r.find.isEmpty() && r.appliesToPackage(packageName)) {
                            String pk = RamblerLearnedFixes.phraseKey(r.find);
                            if (!pk.isEmpty()) {
                                manualKeys.add(pk);
                            }
                        }
                    }
                }
                text = RamblerLearnedFixes.apply(learned, text, manualKeys);
            }
        }

        // 3. Post-dictation Find & Replace (plain, whole-word, or regex, global or per-app).
        if (!text.isEmpty()) {
            text = applyReplaceRules(text, packageName, replaceRules);
        }

        // 4. Optional Strip Trailing Period (per-app override > global toggle > search-bar auto-strip).
        if (!text.isEmpty() && shouldStripTrailingPeriod(context, editorInfo, packageName)) {
            text = stripTrailingPeriod(text);
        }

        // 5. Optional Auto-Search on commit strictly inside user-selected apps (Search bars &
        //    browser URI Go bars only; never fires on empty text or if a suffix already matched).
        if (matchedAction == 0
                && !text.trim().isEmpty()
                && RamblerEnhancementsSettings.readAutoSearchOnCommitEnabled(context)
                && RamblerEnhancementsSettings.isAutoSearchAppSelected(context, packageName)) {
            int searchBarAction = supportedSearchBarAction(editorInfo);
            if (searchBarAction != 0) {
                matchedAction = searchBarAction;
            }
        }

        return new ProcessedCommit(text, matchedAction);
    }

    private static ProcessedCommit detectAndStripDirectActionSuffix(
            Context context, String text, EditorInfo editorInfo) {
        if (context == null || text == null || text.isEmpty()) {
            return new ProcessedCommit(text == null ? "" : text, 0);
        }
        int supportedAction = supportedDirectAction(editorInfo);
        if (supportedAction == EditorInfo.IME_ACTION_SEND
                && RamblerEnhancementsSettings.readVoiceSendEnabled(context)) {
            List<Pattern> patterns = getCachedMergedTriggerPatterns(
                    RamblerEnhancementsSettings.readVoiceSendTriggers(context),
                    true,
                    DEFAULT_BANGLA_SEND_TRIGGERS);
            String stripped = stripMatchingSuffixCompiled(text, patterns);
            if (stripped != null) {
                return new ProcessedCommit(stripped, EditorInfo.IME_ACTION_SEND);
            }
        } else if (supportedAction == EditorInfo.IME_ACTION_SEARCH
                && RamblerEnhancementsSettings.readVoiceSearchEnabled(context)) {
            List<Pattern> patterns = getCachedMergedTriggerPatterns(
                    RamblerEnhancementsSettings.readVoiceSearchTriggers(context),
                    false,
                    DEFAULT_BANGLA_SEARCH_TRIGGERS);
            String stripped = stripMatchingSuffixCompiled(text, patterns);
            if (stripped != null) {
                return new ProcessedCommit(stripped, EditorInfo.IME_ACTION_SEARCH);
            }
        }
        return new ProcessedCommit(text, 0);
    }

    private static List<Pattern> getCachedMergedTriggerPatterns(
            String raw, boolean isSend, List<String> builtinDefaults) {
        String key = raw == null ? "" : raw;
        synchronized (RULES_CACHE_LOCK) {
            if (isSend && key.equals(cachedSendTriggersRaw)) {
                return cachedSendTriggerPatterns;
            }
            if (!isSend && key.equals(cachedSearchTriggersRaw)) {
                return cachedSearchTriggerPatterns;
            }
        }
        List<String> merged = mergeTriggersWithDefaults(parseTriggerPhrases(key), builtinDefaults);
        List<Pattern> compiled = new ArrayList<Pattern>(merged.size());
        for (String trigger : merged) {
            Pattern p = buildSuffixTriggerPattern(trigger);
            if (p != null) {
                compiled.add(p);
            }
        }
        List<Pattern> immutable = Collections.unmodifiableList(compiled);
        synchronized (RULES_CACHE_LOCK) {
            if (isSend) {
                cachedSendTriggersRaw = key;
                cachedSendTriggerPatterns = immutable;
            } else {
                cachedSearchTriggersRaw = key;
                cachedSearchTriggerPatterns = immutable;
            }
        }
        return immutable;
    }

    private static List<String> mergeTriggersWithDefaults(
            List<String> configured, List<String> builtinDefaults) {
        LinkedHashSet<String> merged = new LinkedHashSet<String>();
        if (configured != null) {
            merged.addAll(configured);
        }
        if (builtinDefaults != null) {
            merged.addAll(builtinDefaults);
        }
        List<String> sorted = new ArrayList<String>(merged);
        Collections.sort(sorted, (a, b) -> Integer.compare(b.length(), a.length()));
        return sorted;
    }

    private static boolean readSpokenEditCommandsEnabled(Context ctx) {
        return GboardRamblerScriptFixSettings.isSpokenEditCommandsEnabled(ctx);
    }

    private static boolean readSpokenEditBanglaAliasesEnabled(Context ctx) {
        return GboardRamblerScriptFixSettings.isSpokenEditBanglaAliasesEnabled(ctx);
    }

    private static boolean readBanglaItnEnabled(Context ctx) {
        return GboardRamblerScriptFixSettings.isBanglaItnEnabled(ctx);
    }

    private static boolean readAutoPunctEnabled(Context ctx) {
        return GboardRamblerScriptFixSettings.isAutoPunctuationEnabled(ctx);
    }

    private static String readAutoPunctMode(Context ctx) {
        return GboardRamblerScriptFixSettings.getAutoPunctuationMode(ctx);
    }

    /**
     * Pure, 100% side-effect-free full pipeline trace for the Dictation Playground and diagnostics UI.
     * Never writes history, stats, learned fixes, @mentions, or conversion counters, and never
     * dispatches an IME action.
     */
    public static PipelineTrace traceTransform(
            Context ctx,
            String input,
            int forcedLayout3,
            boolean banglaDigits,
            String mockPkg,
            boolean mockSearchField) {
        long totalStartNs = System.nanoTime();
        String raw = input == null ? "" : input;
        String pkg = (mockPkg == null || mockPkg.trim().isEmpty()) ? null : mockPkg.trim();
        List<StageStep> steps = new ArrayList<StageStep>();

        boolean productivityOn = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
        boolean banglaOn = RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC;

        EditorInfo mockEditor = new EditorInfo();
        mockEditor.packageName = pkg;
        mockEditor.inputType = mockSearchField
                ? InputType.TYPE_CLASS_TEXT
                : (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        mockEditor.imeOptions = mockSearchField
                ? EditorInfo.IME_ACTION_SEARCH
                : EditorInfo.IME_ACTION_SEND;

        String effectivePromptPreview = buildEffectivePromptPreview(ctx, forcedLayout3, banglaDigits, pkg);
        String curr = raw;
        int matchedAction = 0;

        // 1. Pre-voice Voice Send / Search suffix detection
        if (productivityOn && ctx != null && !curr.isEmpty()) {
            long t0 = System.nanoTime();
            String before = curr;
            ProcessedCommit preDirect = detectAndStripDirectActionSuffix(ctx, curr, mockEditor);
            if (preDirect.imeActionToTrigger != 0) {
                curr = preDirect.text;
                matchedAction = preDirect.imeActionToTrigger;
            }
            steps.add(new StageStep(
                    "Voice Send / Search",
                    before,
                    curr,
                    matchedAction == EditorInfo.IME_ACTION_SEND ? "Matched SEND trigger"
                            : (matchedAction == EditorInfo.IME_ACTION_SEARCH ? "Matched SEARCH trigger" : "No suffix trigger"),
                    matchedAction != 0 || !curr.equals(before),
                    (System.nanoTime() - t0) / 1000L));
        }

        // 2. Bangla voice pipeline trace (100% side-effect-free; Auto-Punctuation runs after
        //    post-voice Voice Send/Search and Spoken Edit Commands below).
        boolean banglaEnabled = ctx == null
                ? GboardRamblerScriptFixSettings.isEnabled()
                : GboardRamblerScriptFixSettings.isEnabled(ctx);
        int effectiveLayout = (forcedLayout3 >= 1 && forcedLayout3 <= 3)
                ? forcedLayout3
                : GboardRamblerScriptFix.currentLayout3();
        if (banglaOn && banglaEnabled && !curr.isEmpty()) {
            boolean itnEnabled = ctx == null
                    ? GboardRamblerScriptFixSettings.isBanglaItnEnabled()
                    : readBanglaItnEnabled(ctx);
            PipelineTrace voiceTrace = GboardRamblerScriptFix.traceVoice(
                    curr,
                    forcedLayout3,
                    banglaDigits,
                    itnEnabled,
                    false,
                    GboardRamblerScriptFixSettings.AUTO_PUNCT_MODE_OFF);
            for (StageStep step : voiceTrace.steps) {
                if (!"Auto-Punctuation".equals(step.stage)) {
                    steps.add(step);
                }
            }
            curr = voiceTrace.finalText;
        }

        // 2.5. Post-voice Bengali suffix fallback (e.g. Romanized "pathiye dao" -> "পাঠিয়ে দাও")
        if (productivityOn && ctx != null && matchedAction == 0 && !curr.isEmpty()) {
            long t0 = System.nanoTime();
            String before = curr;
            ProcessedCommit postDirect = detectAndStripDirectActionSuffix(ctx, curr, mockEditor);
            if (postDirect.imeActionToTrigger != 0) {
                curr = postDirect.text;
                matchedAction = postDirect.imeActionToTrigger;
                steps.add(new StageStep(
                        "Voice Send / Search (Bangla)",
                        before,
                        curr,
                        matchedAction == EditorInfo.IME_ACTION_SEND ? "Matched Bengali SEND trigger" : "Matched Bengali SEARCH trigger",
                        true,
                        (System.nanoTime() - t0) / 1000L));
            }
        }

        // 3. Spoken Edit Commands (aligned with processCommitText & single-line/search-bar guard)
        if ((productivityOn || (banglaOn && banglaEnabled)) && !curr.isEmpty()) {
            long t0 = System.nanoTime();
            String before = curr;
            boolean spokenOn = ctx == null || readSpokenEditCommandsEnabled(ctx);
            boolean bnAliases = ctx == null || readSpokenEditBanglaAliasesEnabled(ctx);
            boolean allowBreaks = allowSpokenLineBreaks(mockEditor);
            if (spokenOn) {
                curr = GboardRamblerSpokenCommands.apply(curr, bnAliases, allowBreaks);
            }
            String spokenNote = !spokenOn
                    ? "Disabled"
                    : (!curr.equals(before)
                            ? "Applied spoken command"
                            : (allowBreaks ? "No command matched" : "No command matched (line breaks off)"));
            steps.add(new StageStep(
                    "Spoken Edit Commands",
                    before,
                    curr,
                    spokenNote,
                    !curr.equals(before),
                    (System.nanoTime() - t0) / 1000L));
        }

        // 3.5. On-device Bangla Auto-Punctuation (after post-voice Voice Send/Search & Spoken Edit Commands)
        if (banglaOn && banglaEnabled && !curr.isEmpty() && effectiveLayout != 3) {
            long tPunct = System.nanoTime();
            String beforePunct = curr;
            boolean autoPunctSetting = ctx == null
                    ? GboardRamblerScriptFixSettings.isAutoPunctuationEnabled()
                    : readAutoPunctEnabled(ctx);
            String rawPunctMode = ctx == null
                    ? GboardRamblerScriptFixSettings.getAutoPunctuationMode()
                    : readAutoPunctMode(ctx);
            String normMode = GboardRamblerScriptFixSettings.normalizeAutoPunctuationMode(rawPunctMode);
            boolean punctActive = autoPunctSetting
                    && !mockSearchField
                    && matchedAction == 0
                    && !GboardRamblerScriptFixSettings.AUTO_PUNCT_MODE_OFF.equals(normMode);
            if (punctActive) {
                String punctuated = GboardRamblerBanglaNormalizer.applyAutoPunctuation(
                        curr, normMode, true);
                if (punctuated != null) {
                    curr = punctuated;
                }
            }
            String punctNote;
            if (!autoPunctSetting || GboardRamblerScriptFixSettings.AUTO_PUNCT_MODE_OFF.equals(normMode)) {
                punctNote = "Off";
            } else if (mockSearchField) {
                punctNote = "Skipped (search bar)";
            } else if (matchedAction != 0) {
                punctNote = "Skipped (voice action)";
            } else if (curr.equals(beforePunct)) {
                punctNote = "Mode: " + normMode + " (unchanged)";
            } else {
                punctNote = "Mode: " + normMode + " (applied)";
            }
            steps.add(new StageStep(
                    "Auto-Punctuation",
                    beforePunct,
                    curr,
                    punctNote,
                    !curr.equals(beforePunct),
                    (System.nanoTime() - tPunct) / 1000L));
        }

        if (productivityOn && ctx != null) {
            // 4. Snippets
            if (!curr.isEmpty()) {
                long t0 = System.nanoTime();
                String before = curr;
                List<SnippetRule> snippets = readSnippets(ctx);
                curr = applySnippets(curr, snippets);
                steps.add(new StageStep(
                        "Voice Snippets",
                        before,
                        curr,
                        snippets.isEmpty() ? "No snippets configured" : (curr.equals(before) ? "No match" : "Expanded snippet"),
                        !curr.equals(before),
                        (System.nanoTime() - t0) / 1000L));
            }

            List<ReplaceRule> replaceRules = curr.isEmpty()
                    ? Collections.<ReplaceRule>emptyList()
                    : readReplaceRules(ctx);

            // 5. Auto-Learned Fixes
            if (!curr.isEmpty() && RamblerEnhancementsSettings.readAutoLearnFixesEnabled(ctx)) {
                long t0 = System.nanoTime();
                String before = curr;
                List<RamblerLearnedFixes.FixRecord> learned = RamblerLearnedFixes.readActiveFixes(ctx);
                if (!learned.isEmpty()) {
                    java.util.Set<String> manualKeys = Collections.emptySet();
                    if (!replaceRules.isEmpty()) {
                        manualKeys = new LinkedHashSet<String>();
                        for (ReplaceRule r : replaceRules) {
                            if (r != null && r.enabled && !r.find.isEmpty() && r.appliesToPackage(pkg)) {
                                String pk = RamblerLearnedFixes.phraseKey(r.find);
                                if (!pk.isEmpty()) {
                                    manualKeys.add(pk);
                                }
                            }
                        }
                    }
                    curr = RamblerLearnedFixes.apply(learned, curr, manualKeys);
                }
                steps.add(new StageStep(
                        "Auto-Learned Fixes",
                        before,
                        curr,
                        curr.equals(before) ? "No active fix matched" : "Applied learned fix",
                        !curr.equals(before),
                        (System.nanoTime() - t0) / 1000L));
            }

            // 6. Find & Replace
            if (!curr.isEmpty()) {
                long t0 = System.nanoTime();
                String before = curr;
                curr = applyReplaceRules(curr, pkg, replaceRules);
                steps.add(new StageStep(
                        "Find & Replace",
                        before,
                        curr,
                        replaceRules.isEmpty() ? "No rules configured" : (curr.equals(before) ? "No match" : "Applied replace rule"),
                        !curr.equals(before),
                        (System.nanoTime() - t0) / 1000L));
            }

            // 7. Strip Trailing Period
            if (!curr.isEmpty()) {
                long t0 = System.nanoTime();
                String before = curr;
                boolean strip = shouldStripTrailingPeriod(ctx, mockEditor, pkg);
                if (strip) {
                    curr = stripTrailingPeriod(curr);
                }
                steps.add(new StageStep(
                        "Strip Trailing Period",
                        before,
                        curr,
                        !strip ? "Off for this field" : (curr.equals(before) ? "No trailing period" : "Stripped trailing period/dari"),
                        !curr.equals(before),
                        (System.nanoTime() - t0) / 1000L));
            }

            // 8. Auto-Search on Commit check
            if (matchedAction == 0
                    && !curr.trim().isEmpty()
                    && RamblerEnhancementsSettings.readAutoSearchOnCommitEnabled(ctx)
                    && RamblerEnhancementsSettings.isAutoSearchAppSelected(ctx, pkg)) {
                int searchBarAction = supportedSearchBarAction(mockEditor);
                if (searchBarAction != 0) {
                    matchedAction = searchBarAction;
                    steps.add(new StageStep(
                            "Auto-Search on Commit",
                            curr,
                            curr,
                            "Would dispatch IME_ACTION_SEARCH",
                            true,
                            0L));
                }
            }
        }

        long totalUs = (System.nanoTime() - totalStartNs) / 1000L;
        return new PipelineTrace(raw, curr, effectivePromptPreview, totalUs, matchedAction, steps);
    }

    private static String buildEffectivePromptPreview(
            Context ctx, int forcedLayout3, boolean banglaDigits, String packageName) {
        try {
            int layout = (forcedLayout3 >= 1 && forcedLayout3 <= 3)
                    ? forcedLayout3
                    : GboardRamblerScriptFix.currentLayout3();
            String banglaInstr = null;
            boolean banglaEnabled = RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC && (ctx == null
                    ? GboardRamblerScriptFixSettings.isEnabled()
                    : GboardRamblerScriptFixSettings.isEnabled(ctx));
            if (banglaEnabled) {
                if (layout == 1) {
                    banglaInstr = banglaDigits
                            ? (RamblerCustomInstructionRules.GEMINI_PURE_BANGLA_INSTRUCTION
                                    + RamblerCustomInstructionRules.GEMINI_PURE_BANGLA_DIGITS_RULE)
                            : RamblerCustomInstructionRules.GEMINI_PURE_BANGLA_INSTRUCTION;
                } else if (layout == 2) {
                    banglaInstr = RamblerCustomInstructionRules.GEMINI_MIXED_BANGLA_INSTRUCTION;
                }
            }
            String resolved = null;
            if (ctx != null) {
                List<RamblerCustomInstructionRules.Rule> rules = RamblerCustomInstructionRules.readRules(ctx);
                java.util.Set<String> disabled = RamblerCustomInstructionRules.readDisabledApps(ctx);
                String defaultInstr = "";
                try {
                    defaultInstr = RamblerMuseStatsBridge.readCustomInstruction(ctx);
                } catch (Throwable ignored) {
                }
                resolved = RamblerCustomInstructionRules.resolveEffectiveInstruction(
                        packageName, defaultInstr, rules, disabled);
            }
            if (banglaInstr != null && resolved != null && !resolved.isEmpty()) {
                return banglaInstr + "\n" + resolved;
            }
            if (banglaInstr != null) {
                return banglaInstr;
            }
            return resolved == null ? "" : resolved;
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static boolean shouldStripTrailingPeriod(Context context, String packageName) {
        return shouldStripTrailingPeriod(context, null, packageName);
    }

    public static boolean shouldStripTrailingPeriod(
            Context context, EditorInfo editorInfo, String packageName) {
        if (context == null) {
            return false;
        }
        if (packageName != null && !packageName.trim().isEmpty()) {
            RamblerCustomInstructionRules.BehaviorOverrides overrides =
                    RamblerCustomInstructionRules.resolveBehaviorOverrides(context, packageName);
            if (overrides.stripTrailingPeriod == RamblerCustomInstructionRules.OVERRIDE_ON) {
                return true;
            }
            if (overrides.stripTrailingPeriod == RamblerCustomInstructionRules.OVERRIDE_OFF) {
                return false;
            }
        }
        if (RamblerEnhancementsSettings.readStripTrailingPeriod(context)) {
            return true;
        }
        return RamblerEnhancementsSettings.readSearchStripTrailingPeriod(context)
                && isSearchBarField(editorInfo);
    }

    /**
     * Returns {@link EditorInfo#IME_ACTION_SEARCH} for Search bars, or
     * {@link EditorInfo#IME_ACTION_GO} for single-line browser address/search Omniboxes
     * ({@link InputType#TYPE_CLASS_TEXT} + {@link InputType#TYPE_TEXT_VARIATION_URI}) when the
     * field allows enter actions (no {@link EditorInfo#IME_FLAG_NO_ENTER_ACTION}).
     * Returns {@code 0} for ordinary form inputs, password/email/numeric fields, and multi-line boxes.
     */
    public static int supportedSearchBarAction(EditorInfo editorInfo) {
        if (editorInfo == null) {
            return 0;
        }
        int opts = editorInfo.imeOptions;
        if ((opts & EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0) {
            return 0;
        }
        int action = opts & EditorInfo.IME_MASK_ACTION;
        if (action == EditorInfo.IME_ACTION_SEARCH) {
            return EditorInfo.IME_ACTION_SEARCH;
        }
        if (action == EditorInfo.IME_ACTION_GO && isBrowserUriSearchBar(editorInfo)) {
            return EditorInfo.IME_ACTION_GO;
        }
        return 0;
    }

    /**
     * Returns {@code true} when {@code editorInfo} represents a Search bar
     * ({@link EditorInfo#IME_ACTION_SEARCH}) or a single-line browser URI/Omnibox bar
     * ({@link EditorInfo#IME_ACTION_GO} + {@link InputType#TYPE_TEXT_VARIATION_URI}).
     */
    public static boolean isSearchBarField(EditorInfo editorInfo) {
        if (editorInfo == null) {
            return false;
        }
        int action = editorInfo.imeOptions & EditorInfo.IME_MASK_ACTION;
        if (action == EditorInfo.IME_ACTION_SEARCH) {
            return true;
        }
        return action == EditorInfo.IME_ACTION_GO && isBrowserUriSearchBar(editorInfo);
    }

    /**
     * Returns {@code true} when {@code editorInfo} is explicitly a single-line text field
     * ({@link InputType#TYPE_CLASS_TEXT} without {@link InputType#TYPE_TEXT_FLAG_MULTI_LINE}
     * or {@link InputType#TYPE_TEXT_FLAG_IME_MULTI_LINE}). Returns {@code false} when
     * {@code editorInfo} is {@code null}.
     */
    public static boolean isSingleLineField(EditorInfo editorInfo) {
        if (editorInfo == null) {
            return false;
        }
        int inputType = editorInfo.inputType;
        if ((inputType & InputType.TYPE_MASK_CLASS) != InputType.TYPE_CLASS_TEXT) {
            return false;
        }
        return (inputType & InputType.TYPE_TEXT_FLAG_MULTI_LINE) == 0
                && (inputType & InputType.TYPE_TEXT_FLAG_IME_MULTI_LINE) == 0;
    }

    private static boolean allowSpokenLineBreaks(EditorInfo editorInfo) {
        return !isSearchBarField(editorInfo) && !isSingleLineField(editorInfo);
    }

    private static boolean isBrowserUriSearchBar(EditorInfo editorInfo) {
        int inputType = editorInfo.inputType;
        if ((inputType & InputType.TYPE_MASK_CLASS) != InputType.TYPE_CLASS_TEXT) {
            return false;
        }
        if ((inputType & InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0
                || (inputType & InputType.TYPE_TEXT_FLAG_IME_MULTI_LINE) != 0) {
            return false;
        }
        int variation = inputType & InputType.TYPE_MASK_VARIATION;
        return variation == InputType.TYPE_TEXT_VARIATION_URI;
    }

    /**
     * Returns {@link EditorInfo#IME_ACTION_SEND} or {@link EditorInfo#IME_ACTION_SEARCH} only when
     * the field explicitly supports that action and does NOT disable enter actions via
     * {@link EditorInfo#IME_FLAG_NO_ENTER_ACTION}. Returns {@code 0} otherwise.
     */
    public static int supportedDirectAction(EditorInfo editorInfo) {
        if (editorInfo == null) {
            return 0;
        }
        int opts = editorInfo.imeOptions;
        if ((opts & EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0) {
            return 0;
        }
        int action = opts & EditorInfo.IME_MASK_ACTION;
        if (action == EditorInfo.IME_ACTION_SEND || action == EditorInfo.IME_ACTION_SEARCH) {
            return action;
        }
        return 0;
    }

    public static List<String> parseTriggerPhrases(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return Collections.emptyList();
        }
        LinkedHashSet<String> seen = new LinkedHashSet<String>();
        String[] parts = TRIGGER_DELIM_SPLIT.split(raw);
        for (String part : parts) {
            String normalized = WHITESPACE_SPLIT.matcher(part.trim()).replaceAll(" ");
            if (!normalized.isEmpty()) {
                seen.add(normalized);
            }
        }
        List<String> list = new ArrayList<String>(seen);
        Collections.sort(list, (a, b) -> Integer.compare(b.length(), a.length()));
        return list;
    }

    private static Pattern compileCached(String regex, int flags) {
        String key = flags + ":" + regex;
        synchronized (PATTERN_CACHE_LOCK) {
            Pattern cached = PATTERN_CACHE.get(key);
            if (cached != null) {
                return cached;
            }
        }
        Pattern compiled = Pattern.compile(regex, flags);
        synchronized (PATTERN_CACHE_LOCK) {
            PATTERN_CACHE.put(key, compiled);
        }
        return compiled;
    }

    private static Pattern buildSuffixTriggerPattern(String trigger) {
        if (trigger == null) {
            return null;
        }
        String trimmed = trigger.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        // Allow flexible internal whitespace inside multi-word triggers.
        String[] words = WHITESPACE_SPLIT.split(trimmed);
        StringBuilder regex = new StringBuilder("(?i)(?:^|(?<=[\\s,;:.!?\\-\\u2014\\u3002\\uFF0C\\uFF01\\uFF1F\\u0964]))");
        for (int i = 0; i < words.length; i++) {
            if (i > 0) {
                regex.append("[\\s\\-]+");
            }
            regex.append(Pattern.quote(words[i]));
        }
        regex.append("[\\s.!?,;\\u2026\\u3002\\uFF01\\uFF1F\\u0964]*$");
        return compileCached(regex.toString(), 0);
    }

    private static String stripMatchingSuffixCompiled(String text, List<Pattern> patterns) {
        if (text == null || text.trim().isEmpty() || patterns == null || patterns.isEmpty()) {
            return null;
        }
        for (Pattern pattern : patterns) {
            if (pattern == null) {
                continue;
            }
            Matcher matcher = pattern.matcher(text);
            if (!matcher.find()) {
                continue;
            }
            int cut = matcher.start();
            String prefix = text.substring(0, cut);
            return LEADING_TRIGGER_SEP.matcher(prefix).replaceFirst("");
        }
        return null;
    }

    /**
     * If {@code text} ends with any trigger phrase (case-insensitive, with optional trailing
     * punctuation like "." or "!" and a word boundary before the trigger), returns the cleaned
     * text with the trigger and its preceding separator removed. Returns {@code null} if no
     * trigger matched.
     */
    public static String stripMatchingSuffix(String text, List<String> triggers) {
        if (text == null || text.trim().isEmpty() || triggers == null || triggers.isEmpty()) {
            return null;
        }
        for (String trigger : triggers) {
            Pattern pattern = buildSuffixTriggerPattern(trigger);
            if (pattern == null) {
                continue;
            }
            Matcher matcher = pattern.matcher(text);
            if (!matcher.find()) {
                continue;
            }
            int cut = matcher.start();
            String prefix = text.substring(0, cut);
            // Strip trailing separators immediately before the spoken trigger (", hit send",
            // " - hit send", "; hit send", whitespace), while keeping sentence punctuation
            // like "Are you free? Hit send" -> "Are you free?".
            return LEADING_TRIGGER_SEP.matcher(prefix).replaceFirst("");
        }
        return null;
    }

    public static String applySnippets(String text, List<SnippetRule> rules) {
        if (text == null || text.isEmpty() || rules == null || rules.isEmpty()) {
            return text;
        }
        List<SnippetRule> active = new ArrayList<SnippetRule>();
        for (SnippetRule rule : rules) {
            if (rule != null && rule.enabled && !rule.trigger.isEmpty()
                    && rule.expansion.length() <= MAX_SNIPPET_EXPANSION_LEN) {
                active.add(rule);
            }
        }
        if (active.isEmpty()) {
            return text;
        }
        Collections.sort(active, (a, b) -> Integer.compare(b.trigger.length(), a.trigger.length()));
        final int maxOutputLen = Math.max(4096, text.length() * 4);
        String current = text;
        for (SnippetRule rule : active) {
            String trigger = rule.trigger;
            StringBuilder regex = new StringBuilder("(?iu)");
            char firstChar = trigger.charAt(0);
            if (Character.isLetterOrDigit(firstChar)
                    || RamblerLearnedFixes.isCombiningMark(firstChar)) {
                regex.append("(?<![\\p{L}\\p{M}\\p{N}_])");
            }
            String[] words = WHITESPACE_SPLIT.split(trigger);
            for (int i = 0; i < words.length; i++) {
                if (i > 0) {
                    regex.append("\\s+");
                }
                regex.append(Pattern.quote(words[i]));
            }
            char lastChar = trigger.charAt(trigger.length() - 1);
            if (Character.isLetterOrDigit(lastChar)
                    || RamblerLearnedFixes.isCombiningMark(lastChar)) {
                regex.append("(?![\\p{L}\\p{M}\\p{N}_])");
            }
            try {
                Pattern pattern = compileCached(regex.toString(), 0);
                current = replaceLiteralBounded(pattern, current, rule.expansion, maxOutputLen);
            } catch (Throwable ignored) {
                // Skip invalid snippet pattern safely.
            }
        }
        return current;
    }

    private static String replaceLiteralBounded(
            Pattern pattern, String input, String literalReplacement, int maxOutputLen) {
        Matcher matcher = pattern.matcher(input);
        if (!matcher.find()) {
            return input;
        }
        StringBuilder sb = new StringBuilder(Math.min(maxOutputLen, input.length() + 32));
        int last = 0;
        do {
            int segLen = matcher.start() - last;
            if (sb.length() + segLen + literalReplacement.length() > maxOutputLen) {
                return input;
            }
            sb.append(input, last, matcher.start()).append(literalReplacement);
            last = matcher.end();
        } while (matcher.find());
        int tailLen = input.length() - last;
        if (sb.length() + tailLen > maxOutputLen) {
            return input;
        }
        sb.append(input, last, input.length());
        return sb.toString();
    }

    public static final int MAX_REPLACE_RULE_REPLACE_LEN = 2048;
    public static final int MAX_SNIPPET_EXPANSION_LEN = 4096;

    /**
     * Validates a Find &amp; Replace pattern and replacement template before saving.
     *
     * @return {@code null} if valid, or a human-readable error message explaining why it is invalid
     */
    public static String validateReplaceRulePattern(String find, String replace, boolean regex) {
        return RamblerRegexSafety.validateReplaceRulePattern(find, replace, regex);
    }

    static boolean hasUnsafeRegexQuantifier(String pattern) {
        return RamblerRegexSafety.hasUnsafeRegexQuantifier(pattern);
    }

    public static String applyReplaceRules(
            String text, String packageName, List<ReplaceRule> rules) {
        if (text == null || text.isEmpty() || rules == null || rules.isEmpty()) {
            return text;
        }
        final int maxOutputLen = Math.max(4096, text.length() * 4);
        String current = text;
        for (ReplaceRule rule : rules) {
            if (rule == null || !rule.enabled || rule.find.isEmpty()
                    || rule.replace.length() > MAX_REPLACE_RULE_REPLACE_LEN) {
                continue;
            }
            if (!rule.appliesToPackage(packageName)) {
                continue;
            }
            try {
                int flags = rule.caseSensitive ? 0 : (Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
                if (rule.regex) {
                    if (rule.find.length() > RamblerRegexSafety.MAX_REGEX_PATTERN_LEN
                            || current.length() > RamblerRegexSafety.MAX_REGEX_INPUT_LEN
                            || RamblerRegexSafety.hasUnsafeRegexQuantifier(rule.find)) {
                        continue;
                    }
                    Pattern p = compileCached(rule.find, flags);
                    RamblerRegexSafety.BoundedCharSequence bounded = new RamblerRegexSafety.BoundedCharSequence(
                            current, new int[] {RamblerRegexSafety.MAX_REGEX_CHAR_ACCESSES});
                    Matcher m = p.matcher(bounded);
                    if (m.find()) {
                        StringBuilder sb = new StringBuilder(Math.min(maxOutputLen, current.length() + 32));
                        int lastAppendPos = 0;
                        boolean exceeded = false;
                        do {
                            int matchStart = m.start();
                            int prefixLen = matchStart - lastAppendPos;
                            if (sb.length() + prefixLen > maxOutputLen) {
                                exceeded = true;
                                break;
                            }
                            sb.append(current, lastAppendPos, matchStart);
                            if (!RamblerRegexSafety.appendBoundedReplacement(
                                    sb, m, current, rule.replace, maxOutputLen)) {
                                exceeded = true;
                                break;
                            }
                            lastAppendPos = m.end();
                        } while (m.find());
                        if (!exceeded) {
                            int tailLen = current.length() - lastAppendPos;
                            if (sb.length() + tailLen <= maxOutputLen) {
                                sb.append(current, lastAppendPos, current.length());
                                current = sb.toString();
                            }
                        }
                    }
                } else {
                    String patternStr = rule.wholeWord
                            ? ("(?<![\\p{L}\\p{N}\\p{M}_])" + Pattern.quote(rule.find) + "(?![\\p{L}\\p{N}\\p{M}_])")
                            : Pattern.quote(rule.find);
                    Pattern p = compileCached(patternStr, flags);
                    current = replaceLiteralBounded(p, current, rule.replace, maxOutputLen);
                }
            } catch (Throwable ignored) {
                // Invalid regex, ReDoS step-limit abort, or bad backreference must never crash Gboard.
            }
        }
        return current;
    }

    /**
     * Strips a single trailing sentence-ending period ({@code .}, Bengali/Devanagari danda
     * {@code ।}, CJK {@code 。} / {@code ．} / {@code ｡}, or Urdu full stop {@code ۔}) while
     * preserving ellipses ({@code "..."} / {@code "…"} / {@code "……"}), repeated or standalone
     * period marks ({@code ".."}, {@code "。。"}, {@code "।।"}, {@code "."}, {@code "।"}),
     * ASCII dotted abbreviations ({@code "e.g."}, {@code "U.S."}, {@code "Dr."}, {@code "etc."}),
     * and any trailing whitespace outside the sentence.
     */
    public static String stripTrailingPeriod(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        int end = text.length();
        while (end > 0 && Character.isWhitespace(text.charAt(end - 1))) {
            end--;
        }
        if (end <= 0) {
            return text;
        }
        char last = text.charAt(end - 1);
        if (!isTrailingPeriodChar(last)) {
            return text;
        }
        // Preserve ellipses ("..", "...", "。。", "।।", double danda "॥") and standalone marks
        if (end == 1) {
            return text;
        }
        char prev = text.charAt(end - 2);
        if (isTrailingPeriodChar(prev) || (last == '\u0964' && prev == '\u0965')) {
            return text;
        }
        String core = text.substring(0, end);
        if (last == '.' && DOTTED_ABBREVIATION.matcher(core).find()) {
            return text;
        }
        return core.substring(0, end - 1) + text.substring(end);
    }

    private static boolean isTrailingPeriodChar(char ch) {
        return ch == '.'
                || ch == '\u3002' // Ideographic full stop (Chinese / Japanese: 。)
                || ch == '\uFF0E' // Fullwidth full stop (．)
                || ch == '\uFF61' // Halfwidth ideographic full stop (｡)
                || ch == '\u0964' // Bengali / Devanagari danda (।)
                || ch == '\u06D4'; // Arabic / Urdu full stop (۔)
    }

    // ---- Snippets persistence (CE-only; never written to DE storage) ----

    public static List<SnippetRule> readSnippets(Context context) {
        return RamblerRulesStore.readSnippets(context);
    }

    public static boolean writeSnippets(Context context, List<SnippetRule> rules) {
        return RamblerRulesStore.writeSnippets(context, rules);
    }

    public static boolean upsertSnippet(Context context, SnippetRule rule) {
        return RamblerRulesStore.upsertSnippet(context, rule);
    }

    public static boolean deleteSnippet(Context context, String id) {
        return RamblerRulesStore.deleteSnippet(context, id);
    }

    static List<SnippetRule> parseSnippetsJson(String raw) {
        return RamblerRulesStore.parseSnippetsJson(raw);
    }

    static String serializeSnippetsJson(List<SnippetRule> rules) {
        return RamblerRulesStore.serializeSnippetsJson(rules);
    }

    // ---- Find & Replace persistence (CE-only; delegated to RamblerRulesStore) ----

    public static List<ReplaceRule> readReplaceRules(Context context) {
        return RamblerRulesStore.readReplaceRules(context);
    }

    public static boolean writeReplaceRules(Context context, List<ReplaceRule> rules) {
        return RamblerRulesStore.writeReplaceRules(context, rules);
    }

    public static boolean upsertReplaceRule(Context context, ReplaceRule rule) {
        return RamblerRulesStore.upsertReplaceRule(context, rule);
    }

    public static boolean deleteReplaceRule(Context context, String id) {
        return RamblerRulesStore.deleteReplaceRule(context, id);
    }

    static List<ReplaceRule> parseReplaceRulesJson(String raw) {
        return RamblerRulesStore.parseReplaceRulesJson(raw);
    }

    static String serializeReplaceRulesJson(List<ReplaceRule> rules) {
        return RamblerRulesStore.serializeReplaceRulesJson(rules);
    }

    // ---- Local Dictation History persistence (CE-only; delegated to RamblerDictationHistoryStore) ----

    public static List<HistoryEntry> readHistory(Context context) {
        return RamblerDictationHistoryStore.readHistory(context);
    }

    public static boolean recordHistory(
            Context context, String packageName, String text, long timestampMs) {
        return RamblerDictationHistoryStore.recordHistory(context, packageName, text, timestampMs);
    }

    public static boolean deleteHistoryEntry(Context context, String entryId) {
        return RamblerDictationHistoryStore.deleteHistoryEntry(context, entryId);
    }

    public static boolean clearHistory(Context context) {
        return RamblerDictationHistoryStore.clearHistory(context);
    }

    static List<HistoryEntry> parseHistoryJson(String raw) {
        return RamblerDictationHistoryStore.parseHistoryJson(raw);
    }

    static String serializeHistoryJson(List<HistoryEntry> entries) {
        return RamblerDictationHistoryStore.serializeHistoryJson(entries);
    }

    // ---- Reflection helpers for EditorInfo & performEditorAction ----

    static boolean dispatchVoiceCommandImeAction(Object pcn, int imeAction) {
        if (pcn == null || imeAction == 0) {
            return false;
        }
        ActionDispatcher override = actionDispatcherOverrideForTesting;
        if (override != null) {
            override.dispatch(pcn, imeAction);
            return true;
        }
        ensurePcnMethods(pcn.getClass());
        if (cachedPcnPerformActionMethod == null) {
            return false;
        }
        dispatchImeAction(pcn, imeAction);
        return true;
    }

    private static void dispatchImeAction(Object pcn, int imeAction) {
        ActionDispatcher override = actionDispatcherOverrideForTesting;
        if (override != null) {
            override.dispatch(pcn, imeAction);
            return;
        }
        Runnable task = () -> invokePerformEditorAction(pcn, imeAction);
        try {
            Looper mainLooper = Looper.getMainLooper();
            Handler handler = cachedDispatchMainHandler;
            if (handler == null || handler.getLooper() != mainLooper) {
                handler = new Handler(mainLooper);
                cachedDispatchMainHandler = handler;
            }
            handler.postDelayed(task, IME_ACTION_POST_DELAY_MS);
        } catch (Throwable ignored) {
            task.run();
        }
    }

    static boolean invokePerformEditorAction(Object pcn, int imeAction) {
        if (pcn == null || imeAction == 0) {
            return false;
        }
        try {
            ensurePcnMethods(pcn.getClass());
            Method perform = cachedPcnPerformActionMethod;
            if (perform == null) {
                return false;
            }
            perform.invoke(pcn, Integer.valueOf(imeAction));
            logInfoSafely("Hands-free voice action triggered: imeAction=" + imeAction);
            return true;
        } catch (Throwable err) {
            logWarningSafely("Failed to invoke performEditorAction(" + imeAction + ")", err);
            return false;
        }
    }

    private static EditorInfo resolveEditorInfo(Object pcn) {
        if (pcn != null) {
            try {
                ensurePcnMethods(pcn.getClass());
                Method getter = cachedPcnEditorInfoMethod;
                if (getter != null) {
                    Object res = getter.invoke(pcn);
                    if (res instanceof EditorInfo) {
                        EditorInfo resolved = (EditorInfo) res;
                        activeEditorInfo = resolved;
                        return resolved;
                    }
                    // Real Gboard PCN has an EditorInfo getter that returned null — fail closed.
                    return null;
                }
                // Test / synthetic PCN object without an EditorInfo getter: use activeEditorInfo
                // (which is cleared on keyboard hide via clearActiveEditorInfo()).
                return activeEditorInfo;
            } catch (Throwable ignored) {
                // Fail closed rather than falling back to a potentially stale activeEditorInfo.
                return null;
            }
        }
        return activeEditorInfo;
    }

    private static void ensurePcnMethods(Class<?> pcnClass) {
        if (cachedPcnClass == pcnClass
                && (cachedPcnEditorInfoMethod != null || cachedPcnPerformActionMethod != null)) {
            return;
        }
        Method editorGetter = null;
        String preferredGetter = RamblerDynamicConfig.PCN_GET_EDITOR_INFO_METHOD;
        if (preferredGetter != null && !preferredGetter.isEmpty()) {
            try {
                Method m = pcnClass.getMethod(preferredGetter);
                if (m.getReturnType() == EditorInfo.class) {
                    m.setAccessible(true);
                    editorGetter = m;
                }
            } catch (Throwable ignored) {
                // Scan below.
            }
        }
        if (editorGetter == null) {
            for (Method m : pcnClass.getMethods()) {
                if (!Modifier.isStatic(m.getModifiers())
                        && m.getParameterTypes().length == 0
                        && m.getReturnType() == EditorInfo.class) {
                    m.setAccessible(true);
                    editorGetter = m;
                    break;
                }
            }
        }

        Method performMethod = null;
        String preferredPerform = RamblerDynamicConfig.PCN_PERFORM_ACTION_METHOD;
        if (preferredPerform != null && !preferredPerform.isEmpty()) {
            try {
                Method m = pcnClass.getMethod(preferredPerform, int.class);
                if (m.getReturnType() == void.class) {
                    m.setAccessible(true);
                    performMethod = m;
                }
            } catch (Throwable ignored) {
                // Not found under preferred name.
            }
        }
        cachedPcnEditorInfoMethod = editorGetter;
        cachedPcnPerformActionMethod = performMethod;
        cachedPcnClass = pcnClass;
    }

    private static Context extractContext(Object ext) {
        if (ext == null) {
            return null;
        }
        try {
            Class<?> cls = ext.getClass();
            Field field = cachedExtContextField;
            if (cachedExtClass != cls || field == null) {
                field = findContextField(cls, RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD);
                cachedExtContextField = field;
                cachedExtClass = cls;
            }
            if (field != null) {
                Object val = field.get(ext);
                if (val instanceof Context) {
                    return (Context) val;
                }
            }
        } catch (Throwable ignored) {
            // Fall back to Application context.
        }
        return null;
    }

    private static Field findContextField(Class<?> owner, String preferredName) {
        if (preferredName != null && !preferredName.isEmpty()) {
            Class<?> cursor = owner;
            while (cursor != null && cursor != Object.class) {
                try {
                    Field f = cursor.getDeclaredField(preferredName);
                    if (!Modifier.isStatic(f.getModifiers())
                            && Context.class.isAssignableFrom(f.getType())) {
                        f.setAccessible(true);
                        return f;
                    }
                } catch (NoSuchFieldException ignored) {
                    // Check superclass.
                }
                cursor = cursor.getSuperclass();
            }
        }
        Class<?> cursor = owner;
        while (cursor != null && cursor != Object.class) {
            for (Field f : cursor.getDeclaredFields()) {
                if (!Modifier.isStatic(f.getModifiers())
                        && Context.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    return f;
                }
            }
            cursor = cursor.getSuperclass();
        }
        return null;
    }

    public static String formatDurationLabel(int seconds) {
        if (seconds <= 0) {
            return "Gboard default";
        }
        if (seconds % 60 == 0) {
            int mins = seconds / 60;
            return mins + (mins == 1 ? " minute" : " minutes");
        }
        return seconds + " seconds";
    }

    public static String formatDurationBadge(int seconds) {
        if (seconds <= 0) {
            return "Default";
        }
        if (seconds % 60 == 0) {
            return (seconds / 60) + " min";
        }
        return seconds + "s";
    }

    private static void logInfoSafely(String message) {
        try {
            Log.i(TAG, message);
        } catch (Throwable ignored) {
            // Never propagate logging errors.
        }
    }

    static void logWarningSafely(String message, Throwable throwable) {
        try {
            Log.w(TAG, message, throwable);
        } catch (Throwable ignored) {
            // Never propagate logging errors.
        }
    }
}
