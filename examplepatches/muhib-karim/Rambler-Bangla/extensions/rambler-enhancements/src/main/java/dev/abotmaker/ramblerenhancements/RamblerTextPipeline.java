package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.UserManager;
import android.text.InputType;
import android.util.Log;
import android.view.inputmethod.EditorInfo;

import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerBanglaNormalizer;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFixSettings;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerSpokenCommands;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Post-dictation productivity pipeline for Gboard Rambler: Hands-Free Voice Send/Search suffixes,
 * Bangla script normalization, Spoken Edit Commands, Auto-Punctuation, Snippets, Auto-Learned
 * Fixes, Find &amp; Replace, Strip Trailing Period, and Local Dictation History.
 */
public final class RamblerTextPipeline {
    private static final String TAG = "RamblerEnhancements";
    public static final String PREF_KEY_SNIPPETS_JSON = "pref_rambler_snippets_v1";
    public static final String PREF_KEY_REPLACE_RULES_JSON = "pref_rambler_replace_rules_v1";
    public static final String PREF_KEY_HISTORY_JSON = "pref_rambler_history_v1";
    public static final int MAX_HISTORY_ENTRIES = 50;
    public static final int MAX_HISTORY_ENTRY_CHARS = 1000;
    public static final int MAX_REPLACE_RULE_REPLACE_LEN = 2048;
    public static final int MAX_SNIPPET_EXPANSION_LEN = 4096;
    private static final long IME_ACTION_POST_DELAY_MS = 35L;
    private static final long IDLE_BANGLA_PRELOAD_DELAY_MS = 1500L;
    private static final int MAX_PATTERN_CACHE_SIZE = 128;

    private static final List<String> DEFAULT_BANGLA_SEND_TRIGGERS =
            Collections.unmodifiableList(Arrays.asList("সেন্ড করো", "পাঠিয়ে দাও"));
    private static final List<String> DEFAULT_BANGLA_SEARCH_TRIGGERS =
            Collections.unmodifiableList(Arrays.asList("সার্চ করো", "খুঁজে দাও"));

    private static final Pattern DOTTED_ABBREVIATION = Pattern.compile(
            "(?i)(?:^|[\\s(\\[\"'])(?:(?:[a-z]\\.){2,}|(?:mr|mrs|ms|dr|prof|jr|sr|st|vs|etc|fig|no)\\.)$");

    private static final Object RULES_CACHE_LOCK = new Object();
    private static String cachedSendTriggersRaw;
    private static List<Pattern> cachedSendTriggerPatterns = Collections.emptyList();
    private static String cachedSearchTriggersRaw;
    private static List<Pattern> cachedSearchTriggerPatterns = Collections.emptyList();

    private static final Object PATTERN_CACHE_LOCK = new Object();
    private static final LinkedHashMap<String, Pattern> PATTERN_CACHE =
            new LinkedHashMap<>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Pattern> eldest) {
                    return size() > MAX_PATTERN_CACHE_SIZE;
                }
            };

    public static final class SnippetRule {
        public final String id, trigger, expansion;
        public final boolean enabled;

        public SnippetRule(String id, String trigger, String expansion, boolean enabled) {
            this.id = (id == null || id.trim().isEmpty()) ? "snip_" + System.currentTimeMillis() : id.trim();
            this.trigger = trigger == null ? "" : trigger.trim();
            this.expansion = expansion == null ? "" : expansion;
            this.enabled = enabled;
        }
    }

    public static final class ReplaceRule {
        public final String id, find, replace;
        public final boolean regex, caseSensitive, wholeWord, enabled;
        public final List<String> packages;

        public ReplaceRule(String id, String find, String replace, boolean regex,
                boolean caseSensitive, Collection<String> packages, boolean enabled) {
            this(id, find, replace, regex, caseSensitive, false, packages, enabled);
        }

        public ReplaceRule(String id, String find, String replace, boolean regex,
                boolean caseSensitive, boolean wholeWord, Collection<String> packages, boolean enabled) {
            this.id = (id == null || id.trim().isEmpty()) ? "rep_" + System.currentTimeMillis() : id.trim();
            this.find = find == null ? "" : find;
            this.replace = replace == null ? "" : replace;
            this.regex = regex;
            this.caseSensitive = caseSensitive;
            this.wholeWord = wholeWord;
            LinkedHashSet<String> cleaned = new LinkedHashSet<>();
            if (packages != null) {
                for (String pkg : packages) {
                    if (pkg != null && !pkg.trim().isEmpty()) cleaned.add(pkg.trim());
                }
            }
            this.packages = Collections.unmodifiableList(new ArrayList<>(cleaned));
            this.enabled = enabled;
        }

        public boolean appliesToPackage(String packageName) {
            if (packages.isEmpty()) return true;
            return packageName != null && !packageName.trim().isEmpty() && packages.contains(packageName.trim());
        }
    }

    public static final class StageStep {
        public final String stage, input, output, note;
        public final boolean changed;
        public final long durationUs;

        public StageStep(String stage, String input, String output, String note, boolean changed, long durationUs) {
            this.stage = stage == null ? "" : stage;
            this.input = input == null ? "" : input;
            this.output = output == null ? "" : output;
            this.note = note == null ? "" : note;
            this.changed = changed;
            this.durationUs = Math.max(0L, durationUs);
        }
    }

    public static final class PipelineTrace {
        public final String raw, finalText, effectivePromptPreview;
        public final long totalLatencyUs;
        public final int matchedAction;
        public final List<StageStep> steps;

        public PipelineTrace(String raw, String finalText, String effectivePromptPreview,
                long totalLatencyUs, int matchedAction, List<StageStep> steps) {
            this.raw = raw == null ? "" : raw;
            this.finalText = finalText == null ? "" : finalText;
            this.effectivePromptPreview = effectivePromptPreview == null ? "" : effectivePromptPreview;
            this.totalLatencyUs = Math.max(0L, totalLatencyUs);
            this.matchedAction = matchedAction;
            this.steps = steps == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<>(steps));
        }
    }

    public static final class HistoryEntry {
        public final String id, packageName, text;
        public final long timestampMs;

        public HistoryEntry(String id, long timestampMs, String packageName, String text) {
            this.id = (id == null || id.trim().isEmpty()) ? "hist_" + timestampMs : id.trim();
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

    // Atomic volatile reflection holders (preserve safe publication across threads)
    private static final class CachedField {
        final Class<?> ownerClass;
        final Field field;
        CachedField(Class<?> ownerClass, Field field) { this.ownerClass = ownerClass; this.field = field; }
    }

    private static final class CachedMethod {
        final Class<?> ownerClass;
        final Method method;
        CachedMethod(Class<?> ownerClass, Method method) { this.ownerClass = ownerClass; this.method = method; }
    }

    private static final class EntryMethodsCache {
        final Class<?> entryClass;
        final Method gMethod, pMethod, qMethod;
        EntryMethodsCache(Class<?> entryClass, Method gMethod, Method pMethod, Method qMethod) {
            this.entryClass = entryClass; this.gMethod = gMethod; this.pMethod = pMethod; this.qMethod = qMethod;
        }
    }

    private static final class PcnMethodsCache {
        final Class<?> pcnClass;
        final Method editorInfoMethod, performActionMethod;
        PcnMethodsCache(Class<?> pcnClass, Method editorInfoMethod, Method performActionMethod) {
            this.pcnClass = pcnClass; this.editorInfoMethod = editorInfoMethod; this.performActionMethod = performActionMethod;
        }
    }

    private static final String MANUAL_INCOGNITO_RUNTIME_CLASS =
            "dev.jason.gboardpatches.extension.manualincognito.GboardManualIncognitoRuntime";
    private static volatile CachedMethod manualIncognitoCache;
    private static volatile EditorInfo activeEditorInfo;
    private static volatile CachedField extContextFieldCache;
    private static volatile CachedField imeEntryFieldCache;
    private static volatile CachedMethod localeExtMethodCache;
    private static volatile EntryMethodsCache entryMethodsCache;
    private static volatile CachedField imeDefCFieldCache;
    private static volatile Handler cachedDispatchMainHandler;
    private static volatile PcnMethodsCache pcnMethodsCache;
    private static volatile ActionDispatcher actionDispatcherOverrideForTesting;

    private static final Object IDLE_PRELOAD_LOCK = new Object();
    private static Handler idlePreloadHandler;
    private static final Runnable IDLE_BANGLA_PRELOAD_RUNNABLE = () -> {
        if (shouldPreloadBanglaForCurrentKeyboard(null)) preloadBanglaEnginesAsync();
    };
    private static final AtomicBoolean USER_DICT_SYNC_STARTED = new AtomicBoolean(false);
    private static final AtomicBoolean PENDING_DICT_FLUSH_RUNNING = new AtomicBoolean(false);

    private RamblerTextPipeline() {}

    public static void clearActiveEditorInfo() {
        activeEditorInfo = null;
        RamblerVoiceCommandRuntime.onEditorFieldChanged(null);
    }

    static boolean isManualIncognitoActive() {
        CachedMethod cached = manualIncognitoCache;
        if (cached == null) {
            Method resolved = null;
            try {
                resolved = Class.forName(MANUAL_INCOGNITO_RUNTIME_CLASS)
                        .getMethod("applyIncognitoPredicate", boolean.class);
            } catch (ClassNotFoundException | NoSuchMethodException missing) {
                // Optional extension module absent in minimal builds.
            } catch (Throwable ignored) {
                return false;
            }
            cached = new CachedMethod(null, resolved);
            manualIncognitoCache = cached;
        }
        if (cached.method == null) return false;
        try {
            return Boolean.TRUE.equals(cached.method.invoke(null, Boolean.FALSE));
        } catch (Throwable ignored) {
            return false;
        }
    }

    static void clearForTesting() {
        activeEditorInfo = null;
        RamblerVoiceCommandRuntime.resetForTesting();
        extContextFieldCache = null;
        imeEntryFieldCache = null;
        localeExtMethodCache = null;
        entryMethodsCache = null;
        imeDefCFieldCache = null;
        cachedDispatchMainHandler = null;
        pcnMethodsCache = null;
        actionDispatcherOverrideForTesting = null;
        RamblerRulesStore.clearCaches();
        synchronized (RULES_CACHE_LOCK) {
            cachedSendTriggersRaw = null;
            cachedSendTriggerPatterns = Collections.emptyList();
            cachedSearchTriggersRaw = null;
            cachedSearchTriggerPatterns = Collections.emptyList();
        }
        synchronized (PATTERN_CACHE_LOCK) { PATTERN_CACHE.clear(); }
    }

    static void setActionDispatcherForTesting(ActionDispatcher dispatcher) {
        actionDispatcherOverrideForTesting = dispatcher;
    }

    public static void onExtensionActivate(Object agenticExtension, EditorInfo editorInfo) {
        try {
            activeEditorInfo = editorInfo;
            Context ctx = extractContext(agenticExtension);
            if (ctx == null) ctx = RamblerFlagRuntime.resolveContext();
            RamblerFlagRuntime.onActivePackageChanged(ctx, editorInfo == null ? null : editorInfo.packageName);
            syncActiveGboardKeyboard(agenticExtension);
            syncUserDictionaryWordsOnceAsync(ctx);
            RamblerLearnedFixesTracker.onFieldChanged(ctx, editorInfo);
            RamblerVoiceCommandRuntime.onEditorFieldChanged(editorInfo);
        } catch (Throwable throwable) {
            logWarningSafely("onExtensionActivate hook failed", throwable);
        }
    }

    static boolean isUserUnlockedSafely(Context ctx) {
        if (ctx == null) return false;
        if (Build.VERSION.SDK_INT < 24) return true;
        try {
            UserManager um = (UserManager) ctx.getSystemService(Context.USER_SERVICE);
            return um == null || um.isUserUnlocked();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean startDaemon(String name, Runnable task) {
        try {
            Thread t = new Thread(task, name);
            t.setDaemon(true);
            t.setPriority(Thread.NORM_PRIORITY);
            t.start();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void syncUserDictionaryWordsOnceAsync(Context ctx) {
        if (ctx == null || !isUserUnlockedSafely(ctx) || !USER_DICT_SYNC_STARTED.compareAndSet(false, true)) return;
        Context appCtx = ctx.getApplicationContext();
        final Context targetCtx = appCtx != null ? appCtx : ctx;
        if (!startDaemon("rambler-user-dict-sync", () -> {
            try { RamblerMuseStatsBridge.readWords(targetCtx); } catch (Throwable ignored) {}
            cleanupLegacyNeuralCache(targetCtx);
        })) {
            USER_DICT_SYNC_STARTED.set(false);
        }
    }

    private static void flushPendingDictionaryWordsAsync(Context ctx) {
        if (ctx == null || !isUserUnlockedSafely(ctx) || !PENDING_DICT_FLUSH_RUNNING.compareAndSet(false, true)) return;
        Context appCtx = ctx.getApplicationContext();
        final Context targetCtx = appCtx != null ? appCtx : ctx;
        if (!startDaemon("rambler-dict-flush", () -> {
            try { RamblerBackupManager.flushPendingDictionaryWords(targetCtx); }
            catch (Throwable ignored) {}
            finally { PENDING_DICT_FLUSH_RUNNING.set(false); }
        })) {
            PENDING_DICT_FLUSH_RUNNING.set(false);
        }
    }

    private static void cleanupLegacyNeuralCache(Context ctx) {
        if (ctx == null) return;
        try {
            File filesDir = ctx.getFilesDir();
            if (filesDir != null) cleanupLegacyNeuralCacheDir(new File(filesDir, "rambler-neural"));
        } catch (Throwable ignored) {}
        try {
            if (Build.VERSION.SDK_INT >= 24) {
                Context deCtx = ctx.createDeviceProtectedStorageContext();
                File deFilesDir = deCtx == null ? null : deCtx.getFilesDir();
                if (deFilesDir != null) cleanupLegacyNeuralCacheDir(new File(deFilesDir, "rambler-neural"));
            }
        } catch (Throwable ignored) {}
    }

    static void cleanupLegacyNeuralCacheDir(File dir) {
        if (dir == null || !dir.exists()) return;
        try {
            if (dir.isDirectory()) {
                File[] children = dir.listFiles();
                if (children != null) for (File child : children) cleanupLegacyNeuralCacheDir(child);
            }
            //noinspection ResultOfMethodCallIgnored
            dir.delete();
        } catch (Throwable ignored) {}
    }

    public static void onVoiceStart(Object agenticExtension) {
        syncActiveGboardKeyboard(agenticExtension);
    }

    public static boolean shouldPreloadBanglaForCurrentKeyboard(Context context) {
        if ((!RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC && !RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT)
                || GboardRamblerScriptFix.areAllBanglaEnginesLoaded()) return false;
        try {
            if (context != null && !GboardRamblerScriptFixSettings.isEnabled(context)) return false;
            return GboardRamblerScriptFix.currentLayout3() != 3;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void scheduleIdleBanglaPreload(Context context) {
        if (!shouldPreloadBanglaForCurrentKeyboard(context)) { cancelPendingBanglaPreload(); return; }
        try {
            Looper mainLooper = Looper.getMainLooper();
            if (mainLooper == null) { preloadBanglaEnginesAsync(); return; }
            synchronized (IDLE_PRELOAD_LOCK) {
                if (idlePreloadHandler == null) idlePreloadHandler = new Handler(mainLooper);
                idlePreloadHandler.removeCallbacks(IDLE_BANGLA_PRELOAD_RUNNABLE);
                idlePreloadHandler.postDelayed(IDLE_BANGLA_PRELOAD_RUNNABLE, IDLE_BANGLA_PRELOAD_DELAY_MS);
            }
        } catch (Throwable ignored) {}
    }

    public static void cancelPendingBanglaPreload() {
        try {
            synchronized (IDLE_PRELOAD_LOCK) {
                if (idlePreloadHandler != null) idlePreloadHandler.removeCallbacks(IDLE_BANGLA_PRELOAD_RUNNABLE);
            }
        } catch (Throwable ignored) {}
    }

    public static void preloadBanglaEnginesAsync() {
        if (!RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC && !RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT) return;
        try { GboardRamblerScriptFix.preloadAllEnginesQuietAsync(); } catch (Throwable ignored) {}
    }

    static void syncActiveGboardKeyboard(Object agenticExtension) {
        if (!RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC && !RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT) return;
        try {
            String localeTag = extractActiveGboardLocale(agenticExtension);
            String layoutDescriptor = extractActiveGboardLayoutDescriptor(agenticExtension);
            if (localeTag != null || layoutDescriptor != null) {
                GboardRamblerScriptFix.setActiveGboardKeyboard(localeTag, layoutDescriptor);
            }
            if (GboardRamblerScriptFix.currentLayout3() == 3) cancelPendingBanglaPreload();
            else preloadBanglaEnginesAsync();
        } catch (Throwable ignored) {}
    }

    private static String extractActiveGboardLocale(Object agenticExtension) {
        if (agenticExtension == null) return null;
        try {
            Class<?> cls = agenticExtension.getClass();
            CachedMethod cached = localeExtMethodCache;
            Method method;
            if (cached != null && cached.ownerClass == cls) {
                method = cached.method;
            } else {
                try { method = cls.getMethod("w"); } catch (Throwable ignored) { method = null; }
                localeExtMethodCache = new CachedMethod(cls, method);
            }
            if (method == null) return null;
            Object tagObj = method.invoke(agenticExtension);
            String tag = tagObj == null ? null : tagObj.toString();
            return (tag != null && !tag.trim().isEmpty()) ? tag.trim() : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Method resolveZeroArgStringMethod(Class<?> cls, String name) {
        try {
            Method m = cls.getMethod(name);
            return (m.getParameterTypes().length == 0 && m.getReturnType() == String.class) ? m : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void appendInvokedString(StringBuilder sb, Method m, Object target) {
        if (m == null) return;
        try {
            Object val = m.invoke(target);
            if (val instanceof String s && !s.trim().isEmpty()) {
                if (sb.length() > 0) sb.append('|');
                sb.append(s.trim());
            }
        } catch (Throwable ignored) {}
    }

    private static String extractActiveGboardLayoutDescriptor(Object agenticExtension) {
        if (agenticExtension == null) return null;
        try {
            Object entry = findActiveInputMethodEntry(agenticExtension);
            if (entry == null) return null;
            Class<?> entryCls = entry.getClass();
            EntryMethodsCache entryCache = entryMethodsCache;
            if (entryCache == null || entryCache.entryClass != entryCls) {
                Method g = null;
                try { g = entryCls.getMethod("g"); } catch (Throwable ignored) {}
                entryCache = new EntryMethodsCache(entryCls, g,
                        resolveZeroArgStringMethod(entryCls, "p"),
                        resolveZeroArgStringMethod(entryCls, "q"));
                entryMethodsCache = entryCache;
            }
            StringBuilder sb = new StringBuilder();
            if (entryCache.gMethod != null) {
                try {
                    Object imeDef = entryCache.gMethod.invoke(entry);
                    if (imeDef != null) {
                        Class<?> defCls = imeDef.getClass();
                        CachedField cachedDef = imeDefCFieldCache;
                        Field cField;
                        if (cachedDef != null && cachedDef.ownerClass == defCls) {
                            cField = cachedDef.field;
                        } else {
                            try { cField = defCls.getField("c"); } catch (Throwable ignored) { cField = null; }
                            imeDefCFieldCache = new CachedField(defCls, cField);
                        }
                        if (cField != null && cField.get(imeDef) instanceof String s && !s.trim().isEmpty()) {
                            sb.append(s.trim());
                        }
                    }
                } catch (Throwable ignored) {}
            }
            appendInvokedString(sb, entryCache.pMethod, entry);
            appendInvokedString(sb, entryCache.qMethod, entry);
            return sb.length() == 0 ? null : sb.toString();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object findActiveInputMethodEntry(Object agenticExtension) {
        Class<?> ownerCls = agenticExtension.getClass();
        CachedField cached = imeEntryFieldCache;
        if (cached != null && cached.ownerClass == ownerCls) {
            if (cached.field == null) return null;
            try { return cached.field.get(agenticExtension); } catch (Throwable ignored) { return null; }
        }
        Field foundField = null;
        Object foundVal = null;
        for (Class<?> cls = ownerCls; cls != null && cls != Object.class && foundField == null; cls = cls.getSuperclass()) {
            try {
                Field kField = cls.getDeclaredField("K");
                kField.setAccessible(true);
                Object val = kField.get(agenticExtension);
                if (val != null && hasMethod(val.getClass(), "g") && hasMethod(val.getClass(), "p")) {
                    foundField = kField;
                    foundVal = val;
                    break;
                }
            } catch (Throwable ignored) {}
            for (Field field : cls.getDeclaredFields()) {
                Class<?> ft = field.getType();
                if (Modifier.isStatic(field.getModifiers()) || ft.isPrimitive() || ft == String.class) continue;
                try {
                    field.setAccessible(true);
                    Object val = field.get(agenticExtension);
                    if (val != null && hasImeDefGetter(val.getClass())) {
                        foundField = field;
                        foundVal = val;
                        break;
                    }
                } catch (Throwable ignored) {}
            }
        }
        if (foundField != null) {
            imeEntryFieldCache = new CachedField(ownerCls, foundField);
        }
        return foundVal;
    }

    private static boolean hasMethod(Class<?> cls, String name) {
        try { cls.getMethod(name); return true; } catch (Throwable ignored) { return false; }
    }

    private static boolean hasImeDefGetter(Class<?> cls) {
        try { return cls.getMethod("g").getReturnType().getName().endsWith(".ImeDef"); }
        catch (Throwable ignored) { return false; }
    }

    public static String processCommitText(Object pcn, String rawText) {
        return processCommitTextInternal(pcn, null, rawText);
    }

    static String processCommitTextWithEditorInfo(EditorInfo explicitEditorInfo, String rawText) {
        return processCommitTextInternal(null, explicitEditorInfo, rawText);
    }

    private static String processCommitTextInternal(Object pcn, EditorInfo explicitEditorInfo, String rawText) {
        boolean productivityOn = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
        boolean banglaOn = RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC;
        if (rawText == null || (!productivityOn && !banglaOn)) return rawText;
        try {
            Context ctx = RamblerFlagRuntime.resolveContext();
            EditorInfo editorInfo = explicitEditorInfo != null ? explicitEditorInfo : resolveEditorInfo(pcn);
            boolean headlessJvmLayoutTest = (pcn == null && explicitEditorInfo == null && ctx == null
                    && editorInfo == null && GboardRamblerScriptFix.jvmLayoutKind != 0);
            if (headlessJvmLayoutTest ? isManualIncognitoActive() : isSensitiveOrIncognitoField(editorInfo)) {
                return rawText;
            }

            String text = rawText;
            int preMatchedAction = 0;
            boolean preCheckedDirectAction = false;
            if (productivityOn && ctx != null && !text.isEmpty()) {
                preCheckedDirectAction = true;
                ProcessedCommit preDirect = detectAndStripDirectActionSuffix(ctx, text, editorInfo);
                if (preDirect.imeActionToTrigger != 0) {
                    text = preDirect.text;
                    preMatchedAction = preDirect.imeActionToTrigger;
                }
            }

            String textBeforeBangla = text;
            boolean banglaEnabled = ctx == null
                    ? GboardRamblerScriptFixSettings.isEnabled()
                    : GboardRamblerScriptFixSettings.isEnabled(ctx);
            if (banglaOn && banglaEnabled && !text.isEmpty()) {
                try {
                    String converted = GboardRamblerScriptFix.processVoice(ctx, text);
                    if (converted != null) text = converted;
                } catch (Throwable banglaErr) {
                    logWarningSafely("Rambler Bangla processVoice failed; preserving text", banglaErr);
                }
            }
            boolean textChangedByBangla = !text.equals(textBeforeBangla);

            if (productivityOn && ctx != null && RamblerEnhancementsSettings.readVoiceControlCommandsEnabled(ctx)) {
                RamblerVoiceCommandRuntime.CommandResult cmd = RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                        ctx, RamblerVoiceOrbRuntime.getActiveInputMethodService(), pcn, editorInfo, rawText, text);
                if (cmd != null && cmd.handled) return "";
            }

            if (!productivityOn || ctx == null) {
                if (banglaOn && banglaEnabled && !text.isEmpty()) {
                    if (ctx == null || GboardRamblerScriptFixSettings.isSpokenEditCommandsEnabled(ctx)) {
                        boolean bnAliases = ctx == null || GboardRamblerScriptFixSettings.isSpokenEditBanglaAliasesEnabled(ctx);
                        text = GboardRamblerSpokenCommands.apply(text, bnAliases, allowSpokenLineBreaks(editorInfo));
                    }
                    if (!text.isEmpty() && preMatchedAction == 0
                            && !isSearchBarField(editorInfo) && GboardRamblerScriptFix.currentLayout3() != 3) {
                        text = applyAutoPunctuationSafely(ctx, text);
                    }
                }
                return text;
            }

            String packageName = editorInfo != null ? editorInfo.packageName : RamblerFlagRuntime.getActivePackageName();
            ProcessedCommit result = transformTextInternal(ctx, text, editorInfo, packageName,
                    preMatchedAction, banglaOn && banglaEnabled, true, preCheckedDirectAction && !textChangedByBangla);

            if (result.text != null && !result.text.trim().isEmpty()) {
                RamblerVoiceCommandRuntime.recordDictationCommit(editorInfo, result.text);
            }
            RamblerDictationStats.onDictationCommitted(ctx, result.text);
            if (RamblerBanglaAiSettings.readStyleLearningEnabled(ctx)
                    && !isNumericOrPhoneField(editorInfo)
                    && result.text != null && !result.text.trim().isEmpty()) {
                RamblerWritingStyleStore.observeTextAsync(ctx, editorInfo, result.text);
            }
            RamblerLearnedFixesTracker.onDictationCommitted(ctx, pcn, editorInfo, text, result.text);
            if (RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS && RamblerAtMentionStore.isEnabled(ctx)) {
                RamblerAtMentionStore.recordTokensFromText(ctx, result.text);
            }
            if (RamblerEnhancementsSettings.readHistoryEnabled(ctx)) {
                String trimmed = result.text.trim();
                if (!trimmed.isEmpty()) recordHistory(ctx, packageName, trimmed, System.currentTimeMillis());
            }
            flushPendingDictionaryWordsAsync(ctx);

            if (result.imeActionToTrigger != 0 && pcn != null) {
                dispatchImeAction(pcn, result.imeActionToTrigger);
            } else if (pcn != null && result.imeActionToTrigger == 0 && result.text != null) {
                InputMethodService liveIms = RamblerVoiceOrbRuntime.getActiveInputMethodService();
                boolean translated = liveIms != null
                        && RamblerVoiceTranslateSettings.snapshot(ctx).enabled
                        && RamblerVoiceTranslateRuntime.schedulePostCommitTranslate(
                                ctx, liveIms, editorInfo, result.text);
                if (!translated
                        && RamblerEnhancementsSettings.readByokCleanupEnabled(ctx)
                        && result.text.length() >= 6
                        && liveIms != null) {
                    RamblerByokCleanupEngine.schedulePostCommitRefine(ctx, liveIms, editorInfo, result.text,
                            GboardRamblerScriptFix.currentLayout3(), RamblerEnhancementsSettings.buildByokCleanupConfig(ctx));
                }
            }
            return result.text;
        } catch (Throwable throwable) {
            logWarningSafely("processCommitText failed; preserving stock text", throwable);
            return rawText;
        }
    }

    public static boolean isSensitiveOrIncognitoField(EditorInfo editorInfo) {
        if (isManualIncognitoActive() || editorInfo == null) return true;
        if ((editorInfo.imeOptions & EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0) return true;
        String privateOpts = editorInfo.privateImeOptions;
        if (privateOpts != null && !privateOpts.isEmpty()) {
            String lower = privateOpts.toLowerCase(Locale.ROOT);
            if (lower.contains("otp") || lower.contains("pin") || lower.contains("password")) return true;
        }
        int cls = editorInfo.inputType & InputType.TYPE_MASK_CLASS;
        int var = editorInfo.inputType & InputType.TYPE_MASK_VARIATION;
        if (cls == InputType.TYPE_CLASS_TEXT) {
            return var == InputType.TYPE_TEXT_VARIATION_PASSWORD
                    || var == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                    || var == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD;
        }
        return cls == InputType.TYPE_CLASS_NUMBER && var == InputType.TYPE_NUMBER_VARIATION_PASSWORD;
    }

    private static boolean isNumericOrPhoneField(EditorInfo editorInfo) {
        if (editorInfo == null) return false;
        int cls = editorInfo.inputType & InputType.TYPE_MASK_CLASS;
        return cls == InputType.TYPE_CLASS_NUMBER || cls == InputType.TYPE_CLASS_PHONE;
    }

    private static String applyAutoPunctuationSafely(Context ctx, String text) {
        try {
            boolean autoPunctOn = ctx == null
                    ? GboardRamblerScriptFixSettings.isAutoPunctuationEnabled()
                    : GboardRamblerScriptFixSettings.isAutoPunctuationEnabled(ctx);
            if (!autoPunctOn) return text;
            String punctMode = ctx == null
                    ? GboardRamblerScriptFixSettings.getAutoPunctuationMode()
                    : GboardRamblerScriptFixSettings.getAutoPunctuationMode(ctx);
            String punctuated = GboardRamblerBanglaNormalizer.applyAutoPunctuation(text, punctMode, true);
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

    private static Set<String> buildManualReplaceKeys(List<ReplaceRule> replaceRules, String packageName) {
        if (replaceRules == null || replaceRules.isEmpty()) return Collections.emptySet();
        Set<String> manualKeys = new LinkedHashSet<>();
        for (ReplaceRule r : replaceRules) {
            if (r != null && r.enabled && !r.find.isEmpty() && r.appliesToPackage(packageName)) {
                String pk = RamblerLearnedFixes.phraseKey(r.find);
                if (!pk.isEmpty()) manualKeys.add(pk);
            }
        }
        return manualKeys;
    }

    private static ProcessedCommit transformTextInternal(
            Context context, String rawText, EditorInfo editorInfo, String packageName,
            int preMatchedAction, boolean runAutoPunct, boolean privacyAlreadyChecked,
            boolean directActionAlreadyChecked) {
        if (rawText == null || context == null) return new ProcessedCommit(rawText == null ? "" : rawText, preMatchedAction);
        if (!privacyAlreadyChecked && isSensitiveOrIncognitoField(editorInfo)) return new ProcessedCommit(rawText, 0);

        String text = rawText;
        int matchedAction = preMatchedAction;
        if (matchedAction == 0 && !directActionAlreadyChecked && !text.isEmpty()) {
            ProcessedCommit direct = detectAndStripDirectActionSuffix(context, text, editorInfo);
            if (direct.imeActionToTrigger != 0) { text = direct.text; matchedAction = direct.imeActionToTrigger; }
        }
        if (!text.isEmpty() && GboardRamblerScriptFixSettings.isSpokenEditCommandsEnabled(context)) {
            text = GboardRamblerSpokenCommands.apply(
                    text, GboardRamblerScriptFixSettings.isSpokenEditBanglaAliasesEnabled(context), allowSpokenLineBreaks(editorInfo));
        }
        if (runAutoPunct && !text.isEmpty() && matchedAction == 0
                && !isSearchBarField(editorInfo) && GboardRamblerScriptFix.currentLayout3() != 3) {
            text = applyAutoPunctuationSafely(context, text);
        }
        if (!text.isEmpty()) text = applySnippets(text, readSnippets(context));

        List<ReplaceRule> replaceRules = text.isEmpty() ? Collections.emptyList() : readReplaceRules(context);
        if (!text.isEmpty() && RamblerEnhancementsSettings.readAutoLearnFixesEnabled(context)) {
            List<RamblerLearnedFixes.FixRecord> learned = RamblerLearnedFixes.readActiveFixes(context);
            if (!learned.isEmpty()) {
                text = RamblerLearnedFixes.apply(learned, text, buildManualReplaceKeys(replaceRules, packageName));
            }
        }
        if (!text.isEmpty()) text = applyReplaceRules(text, packageName, replaceRules);
        if (!text.isEmpty() && shouldStripTrailingPeriod(context, editorInfo, packageName)) {
            text = stripTrailingPeriod(text);
        }
        if (matchedAction == 0 && !text.trim().isEmpty()
                && RamblerEnhancementsSettings.readAutoSearchOnCommitEnabled(context)
                && RamblerEnhancementsSettings.isAutoSearchAppSelected(context, packageName)) {
            int searchBarAction = supportedSearchBarAction(editorInfo);
            if (searchBarAction != 0) matchedAction = searchBarAction;
        }
        return new ProcessedCommit(text, matchedAction);
    }

    private static ProcessedCommit detectAndStripDirectActionSuffix(Context context, String text, EditorInfo editorInfo) {
        if (context == null || text == null || text.isEmpty()) return new ProcessedCommit(text == null ? "" : text, 0);
        int supportedAction = supportedDirectAction(editorInfo);
        if (supportedAction == EditorInfo.IME_ACTION_SEND && RamblerEnhancementsSettings.readVoiceSendEnabled(context)) {
            String stripped = stripMatchingSuffixCompiled(text, getCachedMergedTriggerPatterns(
                    RamblerEnhancementsSettings.readVoiceSendTriggers(context), true, DEFAULT_BANGLA_SEND_TRIGGERS));
            if (stripped != null) return new ProcessedCommit(stripped, EditorInfo.IME_ACTION_SEND);
        } else if (supportedAction == EditorInfo.IME_ACTION_SEARCH && RamblerEnhancementsSettings.readVoiceSearchEnabled(context)) {
            String stripped = stripMatchingSuffixCompiled(text, getCachedMergedTriggerPatterns(
                    RamblerEnhancementsSettings.readVoiceSearchTriggers(context), false, DEFAULT_BANGLA_SEARCH_TRIGGERS));
            if (stripped != null) return new ProcessedCommit(stripped, EditorInfo.IME_ACTION_SEARCH);
        }
        return new ProcessedCommit(text, 0);
    }

    private static List<Pattern> getCachedMergedTriggerPatterns(String raw, boolean isSend, List<String> builtinDefaults) {
        String key = raw == null ? "" : raw;
        synchronized (RULES_CACHE_LOCK) {
            if (isSend && key.equals(cachedSendTriggersRaw)) return cachedSendTriggerPatterns;
            if (!isSend && key.equals(cachedSearchTriggersRaw)) return cachedSearchTriggerPatterns;
        }
        LinkedHashSet<String> merged = new LinkedHashSet<>(parseTriggerPhrases(key));
        if (builtinDefaults != null) merged.addAll(builtinDefaults);
        List<String> sorted = new ArrayList<>(merged);
        Collections.sort(sorted, (a, b) -> Integer.compare(b.length(), a.length()));
        List<Pattern> compiled = new ArrayList<>(sorted.size());
        for (String trigger : sorted) {
            Pattern p = buildSuffixTriggerPattern(trigger);
            if (p != null) compiled.add(p);
        }
        List<Pattern> immutable = Collections.unmodifiableList(compiled);
        synchronized (RULES_CACHE_LOCK) {
            if (isSend) { cachedSendTriggersRaw = key; cachedSendTriggerPatterns = immutable; }
            else { cachedSearchTriggersRaw = key; cachedSearchTriggerPatterns = immutable; }
        }
        return immutable;
    }

    public static PipelineTrace traceTransform(
            Context ctx, String input, int forcedLayout3, boolean banglaDigits, String mockPkg, boolean mockSearchField) {
        long totalStartNs = System.nanoTime();
        String raw = input == null ? "" : input;
        String pkg = (mockPkg == null || mockPkg.trim().isEmpty()) ? null : mockPkg.trim();
        List<StageStep> steps = new ArrayList<>();
        boolean productivityOn = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
        boolean banglaOn = RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC;

        EditorInfo mockEditor = new EditorInfo();
        mockEditor.packageName = pkg;
        mockEditor.inputType = mockSearchField
                ? InputType.TYPE_CLASS_TEXT : (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        mockEditor.imeOptions = mockSearchField ? EditorInfo.IME_ACTION_SEARCH : EditorInfo.IME_ACTION_SEND;

        String effectivePromptPreview = buildEffectivePromptPreview(ctx, forcedLayout3, banglaDigits, pkg);
        String curr = raw;
        int matchedAction = 0;

        if (productivityOn && ctx != null && !curr.isEmpty()) {
            long t0 = System.nanoTime();
            String before = curr;
            ProcessedCommit preDirect = detectAndStripDirectActionSuffix(ctx, curr, mockEditor);
            if (preDirect.imeActionToTrigger != 0) { curr = preDirect.text; matchedAction = preDirect.imeActionToTrigger; }
            steps.add(new StageStep("Voice Send / Search", before, curr,
                    matchedAction == EditorInfo.IME_ACTION_SEND ? "Matched SEND trigger"
                            : (matchedAction == EditorInfo.IME_ACTION_SEARCH ? "Matched SEARCH trigger" : "No suffix trigger"),
                    matchedAction != 0 || !curr.equals(before), (System.nanoTime() - t0) / 1000L));
        }

        boolean banglaEnabled = ctx == null ? GboardRamblerScriptFixSettings.isEnabled() : GboardRamblerScriptFixSettings.isEnabled(ctx);
        int effectiveLayout = (forcedLayout3 >= 1 && forcedLayout3 <= 3) ? forcedLayout3 : GboardRamblerScriptFix.currentLayout3();
        if (banglaOn && banglaEnabled && !curr.isEmpty()) {
            boolean itnEnabled = ctx == null ? GboardRamblerScriptFixSettings.isBanglaItnEnabled()
                    : GboardRamblerScriptFixSettings.isBanglaItnEnabled(ctx);
            PipelineTrace voiceTrace = GboardRamblerScriptFix.traceVoice(
                    curr, forcedLayout3, banglaDigits, itnEnabled, false, GboardRamblerScriptFixSettings.AUTO_PUNCT_MODE_OFF);
            for (StageStep step : voiceTrace.steps) if (!"Auto-Punctuation".equals(step.stage)) steps.add(step);
            curr = voiceTrace.finalText;
        }

        if (productivityOn && ctx != null && matchedAction == 0 && !curr.isEmpty()) {
            long t0 = System.nanoTime();
            String before = curr;
            ProcessedCommit postDirect = detectAndStripDirectActionSuffix(ctx, curr, mockEditor);
            if (postDirect.imeActionToTrigger != 0) {
                curr = postDirect.text;
                matchedAction = postDirect.imeActionToTrigger;
                steps.add(new StageStep("Voice Send / Search (Bangla)", before, curr,
                        matchedAction == EditorInfo.IME_ACTION_SEND ? "Matched Bengali SEND trigger" : "Matched Bengali SEARCH trigger",
                        true, (System.nanoTime() - t0) / 1000L));
            }
        }

        if ((productivityOn || (banglaOn && banglaEnabled)) && !curr.isEmpty()) {
            long t0 = System.nanoTime();
            String before = curr;
            boolean spokenOn = ctx == null || GboardRamblerScriptFixSettings.isSpokenEditCommandsEnabled(ctx);
            boolean bnAliases = ctx == null || GboardRamblerScriptFixSettings.isSpokenEditBanglaAliasesEnabled(ctx);
            boolean allowBreaks = allowSpokenLineBreaks(mockEditor);
            if (spokenOn) curr = GboardRamblerSpokenCommands.apply(curr, bnAliases, allowBreaks);
            String note = !spokenOn ? "Disabled" : (!curr.equals(before) ? "Applied spoken command"
                    : (allowBreaks ? "No command matched" : "No command matched (line breaks off)"));
            steps.add(new StageStep("Spoken Edit Commands", before, curr, note, !curr.equals(before), (System.nanoTime() - t0) / 1000L));
        }

        if (banglaOn && banglaEnabled && !curr.isEmpty() && effectiveLayout != 3) {
            long t0 = System.nanoTime();
            String before = curr;
            boolean autoPunctSetting = ctx == null ? GboardRamblerScriptFixSettings.isAutoPunctuationEnabled()
                    : GboardRamblerScriptFixSettings.isAutoPunctuationEnabled(ctx);
            String normMode = GboardRamblerScriptFixSettings.normalizeAutoPunctuationMode(
                    ctx == null ? GboardRamblerScriptFixSettings.getAutoPunctuationMode()
                            : GboardRamblerScriptFixSettings.getAutoPunctuationMode(ctx));
            if (autoPunctSetting && !mockSearchField && matchedAction == 0
                    && !GboardRamblerScriptFixSettings.AUTO_PUNCT_MODE_OFF.equals(normMode)) {
                String punctuated = GboardRamblerBanglaNormalizer.applyAutoPunctuation(curr, normMode, true);
                if (punctuated != null) curr = punctuated;
            }
            String note = (!autoPunctSetting || GboardRamblerScriptFixSettings.AUTO_PUNCT_MODE_OFF.equals(normMode)) ? "Off"
                    : mockSearchField ? "Skipped (search bar)"
                    : matchedAction != 0 ? "Skipped (voice action)"
                    : "Mode: " + normMode + (curr.equals(before) ? " (unchanged)" : " (applied)");
            steps.add(new StageStep("Auto-Punctuation", before, curr, note, !curr.equals(before), (System.nanoTime() - t0) / 1000L));
        }

        if (productivityOn && ctx != null) {
            if (!curr.isEmpty()) {
                long t0 = System.nanoTime();
                String before = curr;
                List<SnippetRule> snippets = readSnippets(ctx);
                curr = applySnippets(curr, snippets);
                steps.add(new StageStep("Voice Snippets", before, curr,
                        snippets.isEmpty() ? "No snippets configured" : (curr.equals(before) ? "No match" : "Expanded snippet"),
                        !curr.equals(before), (System.nanoTime() - t0) / 1000L));
            }
            List<ReplaceRule> replaceRules = curr.isEmpty() ? Collections.emptyList() : readReplaceRules(ctx);
            if (!curr.isEmpty() && RamblerEnhancementsSettings.readAutoLearnFixesEnabled(ctx)) {
                long t0 = System.nanoTime();
                String before = curr;
                List<RamblerLearnedFixes.FixRecord> learned = RamblerLearnedFixes.readActiveFixes(ctx);
                if (!learned.isEmpty()) curr = RamblerLearnedFixes.apply(learned, curr, buildManualReplaceKeys(replaceRules, pkg));
                steps.add(new StageStep("Auto-Learned Fixes", before, curr,
                        curr.equals(before) ? "No active fix matched" : "Applied learned fix",
                        !curr.equals(before), (System.nanoTime() - t0) / 1000L));
            }
            if (!curr.isEmpty()) {
                long t0 = System.nanoTime();
                String before = curr;
                curr = applyReplaceRules(curr, pkg, replaceRules);
                steps.add(new StageStep("Find & Replace", before, curr,
                        replaceRules.isEmpty() ? "No rules configured" : (curr.equals(before) ? "No match" : "Applied replace rule"),
                        !curr.equals(before), (System.nanoTime() - t0) / 1000L));
            }
            if (!curr.isEmpty()) {
                long t0 = System.nanoTime();
                String before = curr;
                boolean strip = shouldStripTrailingPeriod(ctx, mockEditor, pkg);
                if (strip) curr = stripTrailingPeriod(curr);
                steps.add(new StageStep("Strip Trailing Period", before, curr,
                        !strip ? "Off for this field" : (curr.equals(before) ? "No trailing period" : "Stripped trailing period/dari"),
                        !curr.equals(before), (System.nanoTime() - t0) / 1000L));
            }
            if (matchedAction == 0 && !curr.trim().isEmpty()
                    && RamblerEnhancementsSettings.readAutoSearchOnCommitEnabled(ctx)
                    && RamblerEnhancementsSettings.isAutoSearchAppSelected(ctx, pkg)) {
                int searchBarAction = supportedSearchBarAction(mockEditor);
                if (searchBarAction != 0) {
                    matchedAction = searchBarAction;
                    steps.add(new StageStep("Auto-Search on Commit", curr, curr, "Would dispatch IME_ACTION_SEARCH", true, 0L));
                }
            }
        }
        return new PipelineTrace(raw, curr, effectivePromptPreview, (System.nanoTime() - totalStartNs) / 1000L, matchedAction, steps);
    }

    private static String buildEffectivePromptPreview(Context ctx, int forcedLayout3, boolean banglaDigits, String packageName) {
        try {
            int layout = (forcedLayout3 >= 1 && forcedLayout3 <= 3) ? forcedLayout3 : GboardRamblerScriptFix.currentLayout3();
            String banglaInstr = null;
            boolean banglaEnabled = RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC && (ctx == null
                    ? GboardRamblerScriptFixSettings.isEnabled() : GboardRamblerScriptFixSettings.isEnabled(ctx));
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
                String defaultInstr = "";
                try { defaultInstr = RamblerMuseStatsBridge.readCustomInstruction(ctx); } catch (Throwable ignored) {}
                resolved = RamblerCustomInstructionRules.resolveEffectiveInstruction(
                        packageName, defaultInstr, RamblerCustomInstructionRules.readRules(ctx),
                        RamblerCustomInstructionRules.readDisabledApps(ctx));
            }
            if (banglaInstr != null && resolved != null && !resolved.isEmpty()) return banglaInstr + "\n" + resolved;
            return banglaInstr != null ? banglaInstr : (resolved == null ? "" : resolved);
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static boolean shouldStripTrailingPeriod(Context context, String packageName) {
        return shouldStripTrailingPeriod(context, null, packageName);
    }

    public static boolean shouldStripTrailingPeriod(Context context, EditorInfo editorInfo, String packageName) {
        if (context == null) return false;
        if (packageName != null && !packageName.trim().isEmpty()) {
            RamblerCustomInstructionRules.BehaviorOverrides overrides =
                    RamblerCustomInstructionRules.resolveBehaviorOverrides(context, packageName);
            if (overrides.stripTrailingPeriod == RamblerCustomInstructionRules.OVERRIDE_ON) return true;
            if (overrides.stripTrailingPeriod == RamblerCustomInstructionRules.OVERRIDE_OFF) return false;
        }
        if (RamblerEnhancementsSettings.readStripTrailingPeriod(context)) return true;
        return RamblerEnhancementsSettings.readSearchStripTrailingPeriod(context) && isSearchBarField(editorInfo);
    }

    public static int supportedSearchBarAction(EditorInfo editorInfo) {
        if (editorInfo == null || (editorInfo.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0) return 0;
        int action = editorInfo.imeOptions & EditorInfo.IME_MASK_ACTION;
        if (action == EditorInfo.IME_ACTION_SEARCH) return EditorInfo.IME_ACTION_SEARCH;
        return (action == EditorInfo.IME_ACTION_GO && isBrowserUriSearchBar(editorInfo)) ? EditorInfo.IME_ACTION_GO : 0;
    }

    public static boolean isSearchBarField(EditorInfo editorInfo) {
        if (editorInfo == null) return false;
        int action = editorInfo.imeOptions & EditorInfo.IME_MASK_ACTION;
        return action == EditorInfo.IME_ACTION_SEARCH || (action == EditorInfo.IME_ACTION_GO && isBrowserUriSearchBar(editorInfo));
    }

    public static boolean isSingleLineField(EditorInfo editorInfo) {
        if (editorInfo == null) return false;
        int t = editorInfo.inputType;
        return (t & InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_TEXT
                && (t & InputType.TYPE_TEXT_FLAG_MULTI_LINE) == 0
                && (t & InputType.TYPE_TEXT_FLAG_IME_MULTI_LINE) == 0;
    }

    private static boolean allowSpokenLineBreaks(EditorInfo editorInfo) {
        return !isSearchBarField(editorInfo) && !isSingleLineField(editorInfo);
    }

    private static boolean isBrowserUriSearchBar(EditorInfo editorInfo) {
        return isSingleLineField(editorInfo)
                && (editorInfo.inputType & InputType.TYPE_MASK_VARIATION) == InputType.TYPE_TEXT_VARIATION_URI;
    }

    public static int supportedDirectAction(EditorInfo editorInfo) {
        if (editorInfo == null || (editorInfo.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0) return 0;
        int action = editorInfo.imeOptions & EditorInfo.IME_MASK_ACTION;
        return (action == EditorInfo.IME_ACTION_SEND || action == EditorInfo.IME_ACTION_SEARCH) ? action : 0;
    }

    private static boolean isAsciiWhitespace(char c) {
        return c == ' ' || c == '\t' || c == '\n' || c == '\r' || c == '\f' || c == 0x0B;
    }

    private static boolean isTrailingTriggerSep(char c) {
        return isAsciiWhitespace(c)
                || c == ',' || c == ';' || c == ':' || c == '-' || c == '\u2014' || c == '\uFF0C';
    }

    public static List<String> parseTriggerPhrases(String raw) {
        if (raw == null || raw.isEmpty()) return Collections.emptyList();
        int len = raw.length();
        LinkedHashSet<String> seen = new LinkedHashSet<>();
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < len) {
            while (i < len) {
                char c = raw.charAt(i);
                if (c != ',' && c != '\r' && c != '\n' && c != ';') break;
                i++;
            }
            if (i >= len) break;
            int segStart = i;
            while (i < len) {
                char c = raw.charAt(i);
                if (c == ',' || c == '\r' || c == '\n' || c == ';') break;
                i++;
            }
            int s = segStart, e = i;
            while (s < e && raw.charAt(s) <= ' ') s++;
            while (e > s && raw.charAt(e - 1) <= ' ') e--;
            if (s < e) {
                sb.setLength(0);
                boolean inWs = false;
                for (int p = s; p < e; p++) {
                    char c = raw.charAt(p);
                    if (isAsciiWhitespace(c)) {
                        if (!inWs) { sb.append(' '); inWs = true; }
                    } else {
                        sb.append(c);
                        inWs = false;
                    }
                }
                if (sb.length() > 0) seen.add(sb.toString());
            }
        }
        if (seen.isEmpty()) return Collections.emptyList();
        List<String> list = new ArrayList<>(seen);
        Collections.sort(list, (a, b) -> Integer.compare(b.length(), a.length()));
        return list;
    }

    private static Pattern compileCached(String regex, int flags) {
        String key = flags + ":" + regex;
        synchronized (PATTERN_CACHE_LOCK) {
            Pattern cached = PATTERN_CACHE.get(key);
            if (cached != null) return cached;
        }
        Pattern compiled = Pattern.compile(regex, flags);
        synchronized (PATTERN_CACHE_LOCK) { PATTERN_CACHE.put(key, compiled); }
        return compiled;
    }

    private static Pattern buildSuffixTriggerPattern(String trigger) {
        if (trigger == null) return null;
        String trimmed = trigger.trim();
        if (trimmed.isEmpty()) return null;
        StringBuilder regex = new StringBuilder("(?i)(?:^|(?<=[\\s,;:.!?\\-\\u2014\\u3002\\uFF0C\\uFF01\\uFF1F\\u0964]))");
        int n = trimmed.length(), i = 0;
        boolean first = true;
        while (i < n) {
            while (i < n && isAsciiWhitespace(trimmed.charAt(i))) i++;
            if (i >= n) break;
            int start = i;
            while (i < n && !isAsciiWhitespace(trimmed.charAt(i))) i++;
            if (!first) regex.append("[\\s\\-]+");
            first = false;
            regex.append(Pattern.quote(trimmed.substring(start, i)));
        }
        regex.append("[\\s.!?,;\\u2026\\u3002\\uFF01\\uFF1F\\u0964]*$");
        return compileCached(regex.toString(), 0);
    }

    private static String stripByPattern(String text, Pattern pattern) {
        if (pattern == null) return null;
        Matcher matcher = pattern.matcher(text);
        if (!matcher.find()) return null;
        int end = matcher.start();
        while (end > 0 && isTrailingTriggerSep(text.charAt(end - 1))) end--;
        return text.substring(0, end);
    }

    private static String stripMatchingSuffixCompiled(String text, List<Pattern> patterns) {
        if (text == null || text.trim().isEmpty() || patterns == null || patterns.isEmpty()) return null;
        for (Pattern pattern : patterns) {
            String stripped = stripByPattern(text, pattern);
            if (stripped != null) return stripped;
        }
        return null;
    }

    public static String stripMatchingSuffix(String text, List<String> triggers) {
        if (text == null || text.trim().isEmpty() || triggers == null || triggers.isEmpty()) return null;
        for (String trigger : triggers) {
            String stripped = stripByPattern(text, buildSuffixTriggerPattern(trigger));
            if (stripped != null) return stripped;
        }
        return null;
    }

    public static String applySnippets(String text, List<SnippetRule> rules) {
        if (text == null || text.isEmpty() || rules == null || rules.isEmpty()) return text;
        List<SnippetRule> active = new ArrayList<>();
        for (SnippetRule rule : rules) {
            if (rule != null && rule.enabled && !rule.trigger.isEmpty()
                    && rule.expansion.length() <= MAX_SNIPPET_EXPANSION_LEN) active.add(rule);
        }
        if (active.isEmpty()) return text;
        Collections.sort(active, (a, b) -> Integer.compare(b.trigger.length(), a.trigger.length()));
        final int maxOutputLen = Math.max(4096, text.length() * 4);
        String current = text;
        for (SnippetRule rule : active) {
            String trigger = rule.trigger;
            StringBuilder regex = new StringBuilder("(?iu)");
            char firstChar = trigger.charAt(0);
            if (Character.isLetterOrDigit(firstChar) || RamblerLearnedFixes.isCombiningMark(firstChar)) {
                regex.append("(?<![\\p{L}\\p{M}\\p{N}_])");
            }
            int tLen = trigger.length(), pos = 0;
            if (tLen > 0 && isAsciiWhitespace(trigger.charAt(0))) {
                while (pos < tLen && isAsciiWhitespace(trigger.charAt(pos))) pos++;
                if (pos < tLen) {
                    regex.append("\\s+");
                }
            }
            boolean firstWord = true;
            while (pos < tLen) {
                int wStart = pos;
                while (pos < tLen && !isAsciiWhitespace(trigger.charAt(pos))) pos++;
                if (!firstWord) regex.append("\\s+");
                firstWord = false;
                regex.append(Pattern.quote(trigger.substring(wStart, pos)));
                while (pos < tLen && isAsciiWhitespace(trigger.charAt(pos))) pos++;
            }
            char lastChar = trigger.charAt(trigger.length() - 1);
            if (Character.isLetterOrDigit(lastChar) || RamblerLearnedFixes.isCombiningMark(lastChar)) {
                regex.append("(?![\\p{L}\\p{M}\\p{N}_])");
            }
            try {
                current = replaceLiteralBounded(compileCached(regex.toString(), 0), current, rule.expansion, maxOutputLen);
            } catch (Throwable ignored) {}
        }
        return current;
    }

    private static String replaceLiteralBounded(
            Pattern pattern, String input, String literalReplacement, int maxOutputLen) {
        Matcher matcher = pattern.matcher(input);
        if (!matcher.find()) return input;
        StringBuilder sb = new StringBuilder(Math.min(maxOutputLen, input.length() + 32));
        int last = 0;
        do {
            if (sb.length() + (matcher.start() - last) + literalReplacement.length() > maxOutputLen) return input;
            sb.append(input, last, matcher.start()).append(literalReplacement);
            last = matcher.end();
        } while (matcher.find());
        if (sb.length() + (input.length() - last) > maxOutputLen) return input;
        return sb.append(input, last, input.length()).toString();
    }

    public static String validateReplaceRulePattern(String find, String replace, boolean regex) {
        return RamblerRegexSafety.validateReplaceRulePattern(find, replace, regex);
    }

    static boolean hasUnsafeRegexQuantifier(String pattern) {
        return RamblerRegexSafety.hasUnsafeRegexQuantifier(pattern);
    }

    public static String applyReplaceRules(String text, String packageName, List<ReplaceRule> rules) {
        if (text == null || text.isEmpty() || rules == null || rules.isEmpty()) return text;
        final int maxOutputLen = Math.max(4096, text.length() * 4);
        String current = text;
        for (ReplaceRule rule : rules) {
            if (rule == null || !rule.enabled || rule.find.isEmpty()
                    || rule.replace.length() > MAX_REPLACE_RULE_REPLACE_LEN
                    || !rule.appliesToPackage(packageName)) continue;
            try {
                int flags = rule.caseSensitive ? 0 : (Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
                if (rule.regex) {
                    if (rule.find.length() > RamblerRegexSafety.MAX_REGEX_PATTERN_LEN
                            || current.length() > RamblerRegexSafety.MAX_REGEX_INPUT_LEN
                            || RamblerRegexSafety.hasUnsafeRegexQuantifier(rule.find)) continue;
                    Pattern p = compileCached(rule.find, flags);
                    Matcher m = p.matcher(new RamblerRegexSafety.BoundedCharSequence(
                            current, new int[] {RamblerRegexSafety.MAX_REGEX_CHAR_ACCESSES}));
                    if (m.find()) {
                        StringBuilder sb = new StringBuilder(Math.min(maxOutputLen, current.length() + 32));
                        int lastAppendPos = 0;
                        boolean exceeded = false;
                        do {
                            int matchStart = m.start();
                            if (sb.length() + (matchStart - lastAppendPos) > maxOutputLen) { exceeded = true; break; }
                            sb.append(current, lastAppendPos, matchStart);
                            if (!RamblerRegexSafety.appendBoundedReplacement(sb, m, current, rule.replace, maxOutputLen)) {
                                exceeded = true;
                                break;
                            }
                            lastAppendPos = m.end();
                        } while (m.find());
                        if (!exceeded && sb.length() + (current.length() - lastAppendPos) <= maxOutputLen) {
                            current = sb.append(current, lastAppendPos, current.length()).toString();
                        }
                    }
                } else {
                    String patternStr = rule.wholeWord
                            ? ("(?<![\\p{L}\\p{N}\\p{M}_])" + Pattern.quote(rule.find) + "(?![\\p{L}\\p{N}\\p{M}_])")
                            : Pattern.quote(rule.find);
                    current = replaceLiteralBounded(compileCached(patternStr, flags), current, rule.replace, maxOutputLen);
                }
            } catch (Throwable ignored) {}
        }
        return current;
    }

    public static String stripTrailingPeriod(String text) {
        if (text == null || text.isEmpty()) return text;
        int end = text.length();
        while (end > 0 && Character.isWhitespace(text.charAt(end - 1))) end--;
        if (end <= 1) return text;
        char last = text.charAt(end - 1);
        if (!isTrailingPeriodChar(last)) return text;
        char prev = text.charAt(end - 2);
        if (isTrailingPeriodChar(prev) || (last == '\u0964' && prev == '\u0965')) return text;
        String core = text.substring(0, end);
        if (last == '.' && DOTTED_ABBREVIATION.matcher(core).find()) return text;
        return core.substring(0, end - 1) + text.substring(end);
    }

    private static boolean isTrailingPeriodChar(char ch) {
        return ch == '.' || ch == '\u3002' || ch == '\uFF0E' || ch == '\uFF61' || ch == '\u0964' || ch == '\u06D4';
    }

    // ---- Snippets, Find & Replace, and History persistence delegates ----

    public static List<SnippetRule> readSnippets(Context context) { return RamblerRulesStore.readSnippets(context); }
    public static boolean writeSnippets(Context context, List<SnippetRule> rules) { return RamblerRulesStore.writeSnippets(context, rules); }
    public static boolean upsertSnippet(Context context, SnippetRule rule) { return RamblerRulesStore.upsertSnippet(context, rule); }
    public static boolean deleteSnippet(Context context, String id) { return RamblerRulesStore.deleteSnippet(context, id); }
    static List<SnippetRule> parseSnippetsJson(String raw) { return RamblerRulesStore.parseSnippetsJson(raw); }
    static String serializeSnippetsJson(List<SnippetRule> rules) { return RamblerRulesStore.serializeSnippetsJson(rules); }

    public static List<ReplaceRule> readReplaceRules(Context context) { return RamblerRulesStore.readReplaceRules(context); }
    public static boolean writeReplaceRules(Context context, List<ReplaceRule> rules) { return RamblerRulesStore.writeReplaceRules(context, rules); }
    public static boolean upsertReplaceRule(Context context, ReplaceRule rule) { return RamblerRulesStore.upsertReplaceRule(context, rule); }
    public static boolean deleteReplaceRule(Context context, String id) { return RamblerRulesStore.deleteReplaceRule(context, id); }
    static List<ReplaceRule> parseReplaceRulesJson(String raw) { return RamblerRulesStore.parseReplaceRulesJson(raw); }
    static String serializeReplaceRulesJson(List<ReplaceRule> rules) { return RamblerRulesStore.serializeReplaceRulesJson(rules); }

    public static List<HistoryEntry> readHistory(Context context) { return RamblerDictationHistoryStore.readHistory(context); }
    public static boolean recordHistory(Context context, String packageName, String text, long timestampMs) {
        return RamblerDictationHistoryStore.recordHistory(context, packageName, text, timestampMs);
    }
    public static boolean deleteHistoryEntry(Context context, String entryId) { return RamblerDictationHistoryStore.deleteHistoryEntry(context, entryId); }
    public static boolean clearHistory(Context context) { return RamblerDictationHistoryStore.clearHistory(context); }
    static List<HistoryEntry> parseHistoryJson(String raw) { return RamblerDictationHistoryStore.parseHistoryJson(raw); }
    static String serializeHistoryJson(List<HistoryEntry> entries) { return RamblerDictationHistoryStore.serializeHistoryJson(entries); }

    // ---- Reflection helpers for EditorInfo & performEditorAction ----

    static boolean dispatchVoiceCommandImeAction(Object pcn, int imeAction) {
        if (pcn == null || imeAction == 0) return false;
        ActionDispatcher override = actionDispatcherOverrideForTesting;
        if (override != null) { override.dispatch(pcn, imeAction); return true; }
        if (ensurePcnMethods(pcn.getClass()).performActionMethod == null) return false;
        dispatchImeAction(pcn, imeAction);
        return true;
    }

    private static void dispatchImeAction(Object pcn, int imeAction) {
        ActionDispatcher override = actionDispatcherOverrideForTesting;
        if (override != null) { override.dispatch(pcn, imeAction); return; }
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
        if (pcn == null || imeAction == 0) return false;
        try {
            Method perform = ensurePcnMethods(pcn.getClass()).performActionMethod;
            if (perform == null) return false;
            perform.invoke(pcn, Integer.valueOf(imeAction));
            logInfoSafely("Hands-free voice action triggered: imeAction=" + imeAction);
            return true;
        } catch (Throwable err) {
            logWarningSafely("Failed to invoke performEditorAction(" + imeAction + ")", err);
            return false;
        }
    }

    private static EditorInfo resolveEditorInfo(Object pcn) {
        if (pcn == null) return activeEditorInfo;
        try {
            Method getter = ensurePcnMethods(pcn.getClass()).editorInfoMethod;
            if (getter == null) return activeEditorInfo;
            Object res = getter.invoke(pcn);
            if (res instanceof EditorInfo resolved) { activeEditorInfo = resolved; return resolved; }
            return null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static PcnMethodsCache ensurePcnMethods(Class<?> pcnClass) {
        PcnMethodsCache cached = pcnMethodsCache;
        if (cached != null && cached.pcnClass == pcnClass
                && (cached.editorInfoMethod != null || cached.performActionMethod != null)) return cached;

        Method editorGetter = null;
        String preferredGetter = RamblerDynamicConfig.PCN_GET_EDITOR_INFO_METHOD;
        if (preferredGetter != null && !preferredGetter.isEmpty()) {
            try {
                Method m = pcnClass.getMethod(preferredGetter);
                if (m.getReturnType() == EditorInfo.class) { m.setAccessible(true); editorGetter = m; }
            } catch (Throwable ignored) {}
        }
        if (editorGetter == null) {
            for (Method m : pcnClass.getMethods()) {
                if (!Modifier.isStatic(m.getModifiers()) && m.getParameterTypes().length == 0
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
                if (m.getReturnType() == void.class) { m.setAccessible(true); performMethod = m; }
            } catch (Throwable ignored) {}
        }
        PcnMethodsCache next = new PcnMethodsCache(pcnClass, editorGetter, performMethod);
        pcnMethodsCache = next;
        return next;
    }

    private static Context extractContext(Object ext) {
        if (ext == null) return null;
        try {
            Class<?> cls = ext.getClass();
            CachedField cached = extContextFieldCache;
            Field field;
            if (cached != null && cached.ownerClass == cls) {
                field = cached.field;
            } else {
                field = findContextField(cls, RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD);
                extContextFieldCache = new CachedField(cls, field);
            }
            if (field != null && field.get(ext) instanceof Context ctx) return ctx;
        } catch (Throwable ignored) {}
        return null;
    }

    private static Field findContextField(Class<?> owner, String preferredName) {
        if (preferredName != null && !preferredName.isEmpty()) {
            for (Class<?> c = owner; c != null && c != Object.class; c = c.getSuperclass()) {
                try {
                    Field f = c.getDeclaredField(preferredName);
                    if (!Modifier.isStatic(f.getModifiers()) && Context.class.isAssignableFrom(f.getType())) {
                        f.setAccessible(true);
                        return f;
                    }
                } catch (NoSuchFieldException ignored) {}
            }
        }
        for (Class<?> c = owner; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (!Modifier.isStatic(f.getModifiers()) && Context.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    return f;
                }
            }
        }
        return null;
    }

    public static String formatDurationLabel(int seconds) {
        if (seconds <= 0) return "Gboard default";
        if (seconds % 60 == 0) { int mins = seconds / 60; return mins + (mins == 1 ? " minute" : " minutes"); }
        return seconds + " seconds";
    }

    public static String formatDurationBadge(int seconds) {
        if (seconds <= 0) return "Default";
        return seconds % 60 == 0 ? ((seconds / 60) + " min") : (seconds + "s");
    }

    private static void logInfoSafely(String message) {
        try { Log.i(TAG, message); } catch (Throwable ignored) {}
    }

    static void logWarningSafely(String message, Throwable throwable) {
        try { Log.w(TAG, message, throwable); } catch (Throwable ignored) {}
    }
}
