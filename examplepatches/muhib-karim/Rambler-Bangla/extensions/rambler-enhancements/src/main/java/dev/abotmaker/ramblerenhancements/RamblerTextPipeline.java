package dev.abotmaker.ramblerenhancements;

import static dev.abotmaker.ramblerenhancements.RamblerEnhancementsSettings.*;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.*;
import android.text.InputType;
import android.util.Log;
import android.view.inputmethod.EditorInfo;
import com.akshaykadam.pixelboard.extension.rambler.*;
import java.io.File;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.*;

/** Post-dictation productivity pipeline for Gboard Rambler. */
public final class RamblerTextPipeline {
    private static final String TAG = "RamblerEnhancements";
    public static final String PREF_KEY_SNIPPETS_JSON = "pref_rambler_snippets_v1";
    public static final String PREF_KEY_REPLACE_RULES_JSON = "pref_rambler_replace_rules_v1";
    public static final String PREF_KEY_HISTORY_JSON = "pref_rambler_history_v1";
    public static final int MAX_HISTORY_ENTRIES = 50, MAX_HISTORY_ENTRY_CHARS = 1000,
            MAX_REPLACE_RULE_REPLACE_LEN = 2048, MAX_SNIPPET_EXPANSION_LEN = 4096;
    private static final long IME_ACTION_POST_DELAY_MS = 35L, IDLE_BANGLA_PRELOAD_DELAY_MS = 1500L;
    private static final int MAX_PATTERN_CACHE_SIZE = 128;
    private static final List<String> DEFAULT_BANGLA_SEND_TRIGGERS = Collections.unmodifiableList(Arrays.asList("সেন্ড করো", "পাঠিয়ে দাও"));
    private static final List<String> DEFAULT_BANGLA_SEARCH_TRIGGERS = Collections.unmodifiableList(Arrays.asList("সার্চ করো", "খুঁজে দাও"));
    private static final Pattern DOTTED_ABBREVIATION = Pattern.compile(
            "(?i)(?:^|[\\s(\\[\"'])(?:(?:[a-z]\\.){2,}|(?:mr|mrs|ms|dr|prof|jr|sr|st|vs|etc|fig|no)\\.)$");
    private static final String[] SENSITIVE_FIELD_SUBSTRINGS = {
            "one-time", "verification code", "passcode", "password", "passwd",
            "ওটিপি", "পাসওয়ার্ড", "পিন", "ভেরিফিকেশন"
    };
    private static final Pattern SENSITIVE_FIELD_WORD_PATTERN = Pattern.compile("\\b(?:otp|pin|cvv|cvc|2fa|mfa)\\b");
    private static final Object RULES_CACHE_LOCK = new Object(), PATTERN_CACHE_LOCK = new Object();
    private static String cachedSendTriggersRaw, cachedSearchTriggersRaw;
    private static List<Pattern> cachedSendTriggerPatterns = Collections.emptyList(), cachedSearchTriggerPatterns = Collections.emptyList();
    private static final LinkedHashMap<String, Pattern> PATTERN_CACHE = new LinkedHashMap<>(64, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Pattern> eldest) { return size() > MAX_PATTERN_CACHE_SIZE; }
    };

    public static final class SnippetRule {
        public final String id, trigger, expansion;
        public final boolean enabled;
        public SnippetRule(String id, String trigger, String expansion, boolean enabled) {
            this.id = isBlank(id) ? "snip_" + System.currentTimeMillis() : id.trim();
            this.trigger = trimOrEmpty(trigger); this.expansion = expansion == null ? "" : expansion; this.enabled = enabled;
        }
    }

    public static final class ReplaceRule {
        public final String id, find, replace;
        public final boolean regex, caseSensitive, wholeWord, enabled;
        public final List<String> packages;
        public ReplaceRule(String id, String find, String replace, boolean regex, boolean caseSensitive, Collection<String> packages, boolean enabled) {
            this(id, find, replace, regex, caseSensitive, false, packages, enabled);
        }
        public ReplaceRule(String id, String find, String replace, boolean regex, boolean caseSensitive, boolean wholeWord, Collection<String> packages, boolean enabled) {
            this.id = isBlank(id) ? "rep_" + System.currentTimeMillis() : id.trim();
            this.find = find == null ? "" : find; this.replace = replace == null ? "" : replace;
            this.regex = regex; this.caseSensitive = caseSensitive; this.wholeWord = wholeWord; this.enabled = enabled;
            LinkedHashSet<String> cleaned = new LinkedHashSet<>();
            if (packages != null) for (String p : packages) if (!isBlank(p)) cleaned.add(p.trim());
            this.packages = Collections.unmodifiableList(new ArrayList<>(cleaned));
        }
        public boolean appliesToPackage(String pkg) { return packages.isEmpty() || (!isBlank(pkg) && packages.contains(pkg.trim())); }
    }

    public static final class StageStep {
        public final String stage, input, output, note;
        public final boolean changed;
        public final long durationUs;
        public StageStep(String stage, String input, String output, String note, boolean changed, long durationUs) {
            this.stage = stage == null ? "" : stage; this.input = input == null ? "" : input;
            this.output = output == null ? "" : output; this.note = note == null ? "" : note;
            this.changed = changed; this.durationUs = Math.max(0L, durationUs);
        }
    }

    public static final class PipelineTrace {
        public final String raw, finalText, effectivePromptPreview;
        public final long totalLatencyUs;
        public final int matchedAction;
        public final List<StageStep> steps;
        public PipelineTrace(String raw, String finalText, String effectivePromptPreview, long totalLatencyUs, int matchedAction, List<StageStep> steps) {
            this.raw = raw == null ? "" : raw; this.finalText = finalText == null ? "" : finalText;
            this.effectivePromptPreview = effectivePromptPreview == null ? "" : effectivePromptPreview;
            this.totalLatencyUs = Math.max(0L, totalLatencyUs); this.matchedAction = matchedAction;
            this.steps = steps == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<>(steps));
        }
    }

    public static final class HistoryEntry {
        public final String id, packageName, text;
        public final long timestampMs;
        public HistoryEntry(String id, long timestampMs, String packageName, String text) {
            this.id = isBlank(id) ? "hist_" + timestampMs : id.trim();
            this.timestampMs = timestampMs; this.packageName = trimOrEmpty(packageName); this.text = text == null ? "" : text;
        }
    }

    public static final class ProcessedCommit {
        public final String text;
        public final int imeActionToTrigger;
        public ProcessedCommit(String text, int imeActionToTrigger) { this.text = text == null ? "" : text; this.imeActionToTrigger = imeActionToTrigger; }
    }

    interface ActionDispatcher { void dispatch(Object pcn, int imeAction); }

    private static final String MANUAL_INCOGNITO_CLASS = "dev.jason.gboardpatches.extension.manualincognito.GboardManualIncognitoRuntime";
    private static volatile boolean manualIncognitoProbed;
    private static volatile Method manualIncognitoMethod;
    private static volatile EditorInfo activeEditorInfo;
    private static volatile Class<?> cachedExtCtxCls, cachedImeEntryOwnerCls, cachedDefCls, cachedLocaleExtCls, cachedEntryMethodsCls, cachedPcnCls;
    private static volatile Field cachedExtCtxField, cachedImeEntryField, cachedDefCField;
    private static volatile Method cachedLocaleWMethod, cachedEntryGMethod, cachedEntryPMethod, cachedEntryQMethod,
            cachedPcnEditorInfoMethod, cachedPcnPerformActionMethod;
    private static volatile ActionDispatcher actionDispatcherOverrideForTesting;
    private static final Runnable IDLE_BANGLA_PRELOAD_RUNNABLE = () -> { if (shouldPreloadBanglaForCurrentKeyboard(null)) preloadBanglaEnginesAsync(); };
    private static final AtomicBoolean USER_DICT_SYNC_STARTED = new AtomicBoolean(false), PENDING_DICT_FLUSH_RUNNING = new AtomicBoolean(false);

    private RamblerTextPipeline() {}
    public static void clearActiveEditorInfo() { activeEditorInfo = null; RamblerVoiceCommandRuntime.onEditorFieldChanged(null); }
    static EditorInfo getActiveEditorInfo() { return activeEditorInfo; }

    /** Returns {@code true} if manual incognito mode is active or the active editor is sensitive/incognito. */
    public static boolean isActiveEditorSensitiveOrIncognito() {
        if (isManualIncognitoActive()) return true;
        EditorInfo info = activeEditorInfo;
        return info != null && isSensitiveOrIncognitoField(info);
    }

    static boolean isManualIncognitoActive() {
        if (!manualIncognitoProbed) {
            manualIncognitoMethod = RamblerReflect.findMethod(RamblerReflect.classOrNull(MANUAL_INCOGNITO_CLASS, null), "applyIncognitoPredicate", boolean.class);
            manualIncognitoProbed = true;
        }
        try { return manualIncognitoMethod != null && Boolean.TRUE.equals(manualIncognitoMethod.invoke(null, Boolean.FALSE)); }
        catch (Throwable ignored) { return false; }
    }

    static void clearForTesting() {
        activeEditorInfo = null; RamblerVoiceCommandRuntime.resetForTesting();
        cachedExtCtxCls = cachedImeEntryOwnerCls = cachedDefCls = cachedLocaleExtCls = cachedEntryMethodsCls = cachedPcnCls = null;
        cachedExtCtxField = cachedImeEntryField = cachedDefCField = null;
        cachedLocaleWMethod = cachedEntryGMethod = cachedEntryPMethod = cachedEntryQMethod = cachedPcnEditorInfoMethod = cachedPcnPerformActionMethod = null;
        actionDispatcherOverrideForTesting = null;
        RamblerRulesStore.clearCaches();
        synchronized (RULES_CACHE_LOCK) { cachedSendTriggersRaw = cachedSearchTriggersRaw = null; cachedSendTriggerPatterns = cachedSearchTriggerPatterns = Collections.emptyList(); }
        synchronized (PATTERN_CACHE_LOCK) { PATTERN_CACHE.clear(); }
    }

    static void setActionDispatcherForTesting(ActionDispatcher d) { actionDispatcherOverrideForTesting = d; }

    public static void onExtensionActivate(Object ext, EditorInfo info) {
        try {
            activeEditorInfo = info;
            Context ctx = extractContext(ext);
            if (ctx == null) ctx = RamblerFlagRuntime.resolveContext();
            RamblerFlagRuntime.onActivePackageChanged(ctx, info == null ? null : info.packageName);
            syncActiveGboardKeyboard(ext);
            runOnceBackground(ctx, USER_DICT_SYNC_STARTED, "rambler-user-dict-sync", t -> {
                try { RamblerMuseStatsBridge.readWords(t); } catch (Throwable ignored) {}
                cleanupLegacyNeuralCache(t);
            }, false);
            RamblerLearnedFixesTracker.onFieldChanged(ctx, info);
            RamblerVoiceCommandRuntime.onEditorFieldChanged(info);
        } catch (Throwable err) { warn("onExtensionActivate hook failed", err); }
    }

    static boolean isUserUnlockedSafely(Context ctx) {
        if (ctx == null) return false;
        if (Build.VERSION.SDK_INT < 24) return true;
        try { UserManager um = (UserManager) ctx.getSystemService(Context.USER_SERVICE); return um == null || um.isUserUnlocked(); }
        catch (Throwable ignored) { return false; }
    }

    private static void runOnceBackground(Context ctx, AtomicBoolean guard, String name, java.util.function.Consumer<Context> job, boolean resetAfter) {
        if (ctx == null || !isUserUnlockedSafely(ctx) || !guard.compareAndSet(false, true)) return;
        Context app = ctx.getApplicationContext(), target = app != null ? app : ctx;
        try {
            startDaemon(name, () -> {
                try { job.accept(target); } catch (Throwable ignored) {}
                finally { if (resetAfter) guard.set(false); }
            });
        } catch (Throwable ignored) { guard.set(false); }
    }

    private static void cleanupLegacyNeuralCache(Context ctx) {
        try { File d = ctx.getFilesDir(); if (d != null) cleanupLegacyNeuralCacheDir(new File(d, "rambler-neural")); } catch (Throwable ignored) {}
        try {
            if (Build.VERSION.SDK_INT >= 24) {
                File d = ctx.createDeviceProtectedStorageContext().getFilesDir();
                if (d != null) cleanupLegacyNeuralCacheDir(new File(d, "rambler-neural"));
            }
        } catch (Throwable ignored) {}
    }

    static void cleanupLegacyNeuralCacheDir(File dir) {
        if (dir == null || !dir.exists()) return;
        try {
            if (dir.isDirectory()) { File[] kids = dir.listFiles(); if (kids != null) for (File k : kids) cleanupLegacyNeuralCacheDir(k); }
            dir.delete();
        } catch (Throwable ignored) {}
    }

    public static void onVoiceStart(Object ext) { syncActiveGboardKeyboard(ext); }

    public static boolean shouldPreloadBanglaForCurrentKeyboard(Context ctx) {
        if ((!RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC && !RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT)
                || GboardRamblerScriptFix.areAllBanglaEnginesLoaded()) return false;
        try { return (ctx == null || GboardRamblerScriptFixSettings.isEnabled(ctx)) && GboardRamblerScriptFix.currentLayout3() != 3; }
        catch (Throwable ignored) { return false; }
    }

    public static void scheduleIdleBanglaPreload(Context ctx) {
        if (!shouldPreloadBanglaForCurrentKeyboard(ctx)) { cancelPendingBanglaPreload(); return; }
        try {
            if (Looper.getMainLooper() == null) { preloadBanglaEnginesAsync(); return; }
            mainHandler().removeCallbacks(IDLE_BANGLA_PRELOAD_RUNNABLE);
            mainHandler().postDelayed(IDLE_BANGLA_PRELOAD_RUNNABLE, IDLE_BANGLA_PRELOAD_DELAY_MS);
        } catch (Throwable ignored) {}
    }

    public static void cancelPendingBanglaPreload() {
        try { if (Looper.getMainLooper() != null) mainHandler().removeCallbacks(IDLE_BANGLA_PRELOAD_RUNNABLE); } catch (Throwable ignored) {}
    }

    public static void preloadBanglaEnginesAsync() {
        if (RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC || RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT) {
            try { GboardRamblerScriptFix.preloadAllEnginesQuietAsync(); } catch (Throwable ignored) {}
        }
    }

    static void syncActiveGboardKeyboard(Object ext) {
        if (!RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC && !RamblerDynamicConfig.FEATURE_BANGLA_LITE_SCRIPT) return;
        try {
            String locale = extractActiveGboardLocale(ext), layout = extractActiveGboardLayoutDescriptor(ext);
            if (locale != null || layout != null) GboardRamblerScriptFix.setActiveGboardKeyboard(locale, layout);
            try { RamblerEnhancementsSettings.applyEffectiveVoiceBackend(RamblerFlagRuntime.resolveContext(), false); } catch (Throwable ignored) {}
            if (GboardRamblerScriptFix.currentLayout3() == 3) cancelPendingBanglaPreload(); else preloadBanglaEnginesAsync();
        } catch (Throwable ignored) {}
    }

    private static String extractActiveGboardLocale(Object ext) {
        if (ext == null) return null;
        try {
            Class<?> cls = ext.getClass();
            if (cachedLocaleExtCls != cls) { cachedLocaleWMethod = findZeroArg(cls, "w"); cachedLocaleExtCls = cls; }
            Object v = cachedLocaleWMethod == null ? null : cachedLocaleWMethod.invoke(ext);
            String s = v == null ? null : trimOrEmpty(v.toString());
            return isBlank(s) ? null : s;
        } catch (Throwable ignored) { return null; }
    }

    private static Method findZeroArg(Class<?> cls, String name) {
        Method m = RamblerReflect.findMethod(cls, name);
        if (m == null) try { m = cls.getMethod(name); m.setAccessible(true); } catch (Throwable ignored) {}
        return m;
    }

    private static String extractActiveGboardLayoutDescriptor(Object ext) {
        if (ext == null) return null;
        try {
            Object entry = findActiveInputMethodEntry(ext);
            if (entry == null) return null;
            Class<?> ec = entry.getClass();
            if (cachedEntryMethodsCls != ec) {
                cachedEntryGMethod = findZeroArg(ec, "g");
                Method pm = findZeroArg(ec, "p"), qm = findZeroArg(ec, "q");
                cachedEntryPMethod = (pm != null && pm.getReturnType() == String.class) ? pm : null;
                cachedEntryQMethod = (qm != null && qm.getReturnType() == String.class) ? qm : null;
                cachedEntryMethodsCls = ec;
            }
            StringBuilder sb = new StringBuilder();
            if (cachedEntryGMethod != null) {
                try {
                    Object def = cachedEntryGMethod.invoke(entry);
                    if (def != null) {
                        Class<?> dc = def.getClass();
                        if (cachedDefCls != dc) { Field f = RamblerReflect.findField(dc, "c"); if (f == null) try { f = dc.getField("c"); f.setAccessible(true); } catch (Throwable ignored) {} cachedDefCField = f; cachedDefCls = dc; }
                        if (cachedDefCField != null && cachedDefCField.get(def) instanceof String s && !isBlank(s)) sb.append(s.trim());
                    }
                } catch (Throwable ignored) {}
            }
            for (Method m : new Method[]{cachedEntryPMethod, cachedEntryQMethod}) {
                if (m != null) try { if (m.invoke(entry) instanceof String s && !isBlank(s)) { if (sb.length() > 0) sb.append('|'); sb.append(s.trim()); } } catch (Throwable ignored) {}
            }
            return sb.length() == 0 ? null : sb.toString();
        } catch (Throwable ignored) { return null; }
    }

    private static Object findActiveInputMethodEntry(Object ext) {
        Class<?> owner = ext.getClass();
        if (cachedImeEntryOwnerCls == owner) {
            try { return cachedImeEntryField == null ? null : cachedImeEntryField.get(ext); } catch (Throwable ignored) { return null; }
        }
        Field k = RamblerReflect.findField(owner, "K");
        try {
            Object kv = k != null ? k.get(ext) : null;
            if (kv != null && findZeroArg(kv.getClass(), "g") != null && findZeroArg(kv.getClass(), "p") != null) { cachedImeEntryField = k; cachedImeEntryOwnerCls = owner; return kv; }
        } catch (Throwable ignored) {}
        for (Class<?> c = owner; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                Class<?> ft = f.getType();
                if (Modifier.isStatic(f.getModifiers()) || ft.isPrimitive() || ft == String.class) continue;
                try {
                    f.setAccessible(true); Object v = f.get(ext);
                    Method gm = v == null ? null : findZeroArg(v.getClass(), "g");
                    if (gm != null && gm.getReturnType().getName().endsWith(".ImeDef")) { cachedImeEntryField = f; cachedImeEntryOwnerCls = owner; return v; }
                } catch (Throwable ignored) {}
            }
        }
        return null;
    }

    public static String processCommitText(Object pcn, String rawText) { return processCommitTextInternal(pcn, null, rawText); }
    static String processCommitTextWithEditorInfo(EditorInfo explicit, String rawText) { return processCommitTextInternal(null, explicit, rawText); }

    private static String processCommitTextInternal(Object pcn, EditorInfo explicitInfo, String rawText) {
        boolean prodOn = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS, banglaOn = RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC;
        if (rawText == null || (!prodOn && !banglaOn)) return rawText;
        try {
            Context ctx = RamblerFlagRuntime.resolveContext();
            EditorInfo ed = explicitInfo != null ? explicitInfo : resolveEditorInfo(pcn);
            boolean headless = pcn == null && explicitInfo == null && ctx == null && ed == null && GboardRamblerScriptFix.jvmLayoutKind != 0;
            if (headless ? isManualIncognitoActive() : isSensitiveOrIncognitoField(ed)) return rawText;
            String text = rawText; int preAction = 0; boolean preChecked = false;
            if (prodOn && ctx != null && !text.isEmpty()) {
                preChecked = true;
                ProcessedCommit pd = detectAndStripDirectActionSuffix(ctx, text, ed);
                if (pd.imeActionToTrigger != 0) { text = pd.text; preAction = pd.imeActionToTrigger; }
            }
            String beforeBn = text;
            boolean banglaOnSetting = ctx == null ? GboardRamblerScriptFixSettings.isEnabled() : GboardRamblerScriptFixSettings.isEnabled(ctx);
            if (banglaOn && banglaOnSetting && !text.isEmpty()) {
                try { String conv = GboardRamblerScriptFix.processVoice(ctx, text); if (conv != null) text = conv; }
                catch (Throwable err) { warn("Rambler Bangla processVoice failed; preserving text", err); }
            }
            boolean changedByBn = !text.equals(beforeBn);
            if (prodOn && ctx != null && readVoiceControlCommandsEnabled(ctx)) {
                RamblerVoiceCommandRuntime.CommandResult cmd = RamblerVoiceCommandRuntime.tryExecuteStandaloneCommand(
                        ctx, RamblerVoiceOrbRuntime.getActiveInputMethodService(), pcn, ed, rawText, text);
                if (cmd != null && cmd.handled) return "";
            }
            if (!prodOn || ctx == null) {
                if (banglaOn && banglaOnSetting && !text.isEmpty()) {
                    if (ctx == null || GboardRamblerScriptFixSettings.isSpokenEditCommandsEnabled(ctx)) {
                        text = GboardRamblerSpokenCommands.apply(text, ctx == null || GboardRamblerScriptFixSettings.isSpokenEditBanglaAliasesEnabled(ctx), allowSpokenLineBreaks(ed));
                    }
                    if (!text.isEmpty() && preAction == 0 && !isSearchBarField(ed) && GboardRamblerScriptFix.currentLayout3() != 3) text = applyAutoPunctuationSafely(ctx, text);
                }
                return text;
            }
            String pkg = ed != null ? ed.packageName : RamblerFlagRuntime.getActivePackageName();
            ProcessedCommit res = transformTextInternal(ctx, text, ed, pkg, preAction, banglaOn && banglaOnSetting, true, preChecked && !changedByBn, null);
            if (!isBlank(res.text)) RamblerVoiceCommandRuntime.recordDictationCommit(ed, res.text);
            RamblerDictationStats.onDictationCommitted(ctx, res.text);
            if (RamblerBanglaAiSettings.readStyleLearningEnabled(ctx) && !isNumericOrPhoneField(ed) && !isBlank(res.text)) RamblerWritingStyleStore.observeTextAsync(ctx, ed, res.text);
            RamblerLearnedFixesTracker.onDictationCommitted(ctx, pcn, ed, text, res.text);
            if (RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS && RamblerAtMentionStore.isEnabled(ctx)) RamblerAtMentionStore.recordTokensFromText(ctx, res.text);
            if (readHistoryEnabled(ctx) && !isBlank(res.text)) recordHistory(ctx, pkg, res.text.trim(), System.currentTimeMillis());
            runOnceBackground(ctx, PENDING_DICT_FLUSH_RUNNING, "rambler-dict-flush", RamblerBackupManager::flushPendingDictionaryWords, true);

            if (res.imeActionToTrigger != 0 && pcn != null) dispatchImeAction(pcn, res.imeActionToTrigger);
            else if (pcn != null && res.imeActionToTrigger == 0 && res.text != null) {
                InputMethodService ims = RamblerVoiceOrbRuntime.getActiveInputMethodService();
                if (ims == null) ims = RamblerAtMentionStripRuntime.getActiveService();
                boolean translated = ims != null && RamblerVoiceTranslateSettings.snapshot(ctx).enabled
                        && RamblerVoiceTranslateRuntime.schedulePostCommitTranslate(ctx, ims, ed, res.text);
                if (!translated && readByokCleanupEnabled(ctx) && res.text.length() >= 6 && ims != null) {
                    RamblerByokCleanupEngine.schedulePostCommitRefine(ctx, ims, ed, res.text, GboardRamblerScriptFix.currentLayout3(), buildByokCleanupConfig(ctx));
                }
            }
            return res.text;
        } catch (Throwable err) { warn("processCommitText failed; preserving stock text", err); return rawText; }
    }

    public static boolean isSensitiveOrIncognitoField(EditorInfo info) {
        if (isManualIncognitoActive() || info == null || (info.imeOptions & EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0) return true;
        if (!isBlank(info.packageName) && !"com.android.settings".equalsIgnoreCase(info.packageName.trim())
                && RamblerBanglaNotificationListenerService.isSensitivePackage(info.packageName)) return true;
        if (!isBlank(info.privateImeOptions)) {
            String low = info.privateImeOptions.toLowerCase(Locale.ROOT);
            if (low.contains("otp") || low.contains("pin") || low.contains("password")) return true;
        }
        if (hasSensitiveFieldKeyword(info.hintText) || hasSensitiveFieldKeyword(info.label) || hasSensitiveFieldKeyword(info.fieldName)) {
            return true;
        }
        int cls = info.inputType & InputType.TYPE_MASK_CLASS, var = info.inputType & InputType.TYPE_MASK_VARIATION;
        if (cls == InputType.TYPE_CLASS_TEXT) return var == InputType.TYPE_TEXT_VARIATION_PASSWORD || var == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD || var == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD;
        return cls == InputType.TYPE_CLASS_NUMBER && var == InputType.TYPE_NUMBER_VARIATION_PASSWORD;
    }

    private static boolean hasSensitiveFieldKeyword(CharSequence cs) {
        if (cs == null || cs.length() == 0) return false;
        String low = cs.toString().toLowerCase(Locale.ROOT).replace("\u09DF", "\u09AF\u09BC");
        for (String kw : SENSITIVE_FIELD_SUBSTRINGS) if (low.contains(kw)) return true;
        return SENSITIVE_FIELD_WORD_PATTERN.matcher(low).find();
    }

    private static boolean isNumericOrPhoneField(EditorInfo info) {
        int cls = info == null ? 0 : (info.inputType & InputType.TYPE_MASK_CLASS);
        return cls == InputType.TYPE_CLASS_NUMBER || cls == InputType.TYPE_CLASS_PHONE;
    }

    private static String applyAutoPunctuationSafely(Context ctx, String text) {
        try {
            if (!(ctx == null ? GboardRamblerScriptFixSettings.isAutoPunctuationEnabled() : GboardRamblerScriptFixSettings.isAutoPunctuationEnabled(ctx))) return text;
            String mode = ctx == null ? GboardRamblerScriptFixSettings.getAutoPunctuationMode() : GboardRamblerScriptFixSettings.getAutoPunctuationMode(ctx);
            String p = GboardRamblerBanglaNormalizer.applyAutoPunctuation(text, mode, true);
            return p != null ? p : text;
        } catch (Throwable err) { warn("Rambler Bangla applyAutoPunctuation failed; preserving text", err); return text; }
    }

    public static ProcessedCommit transformText(Context ctx, String rawText, EditorInfo ed, String pkg) {
        return transformTextInternal(ctx, rawText, ed, pkg, 0, false, false, false, null);
    }

    private static Set<String> buildManualReplaceKeys(List<ReplaceRule> rules, String pkg) {
        if (rules == null || rules.isEmpty()) return Collections.emptySet();
        Set<String> keys = new LinkedHashSet<>();
        for (ReplaceRule r : rules) if (r != null && r.enabled && !r.find.isEmpty() && r.appliesToPackage(pkg)) { String pk = RamblerLearnedFixes.phraseKey(r.find); if (!pk.isEmpty()) keys.add(pk); }
        return keys;
    }

    private static ProcessedCommit transformTextInternal(Context ctx, String rawText, EditorInfo ed, String pkg,
            int preMatchedAction, boolean runAutoPunct, boolean privacyChecked, boolean directChecked, List<StageStep> steps) {
        if (rawText == null || ctx == null) return new ProcessedCommit(rawText == null ? "" : rawText, preMatchedAction);
        if (!privacyChecked && isSensitiveOrIncognitoField(ed)) return new ProcessedCommit(rawText, 0);
        String text = rawText; int matched = preMatchedAction;
        if (matched == 0 && !directChecked && !text.isEmpty()) {
            ProcessedCommit d = detectAndStripDirectActionSuffix(ctx, text, ed);
            if (d.imeActionToTrigger != 0) { text = d.text; matched = d.imeActionToTrigger; }
        }
        if (!text.isEmpty() && GboardRamblerScriptFixSettings.isSpokenEditCommandsEnabled(ctx)) {
            text = GboardRamblerSpokenCommands.apply(text, GboardRamblerScriptFixSettings.isSpokenEditBanglaAliasesEnabled(ctx), allowSpokenLineBreaks(ed));
        }
        if (runAutoPunct && !text.isEmpty() && matched == 0 && !isSearchBarField(ed) && GboardRamblerScriptFix.currentLayout3() != 3) {
            text = applyAutoPunctuationSafely(ctx, text);
        }
        return finishProductivityStages(ctx, text, ed, pkg, matched, steps);
    }

    private static ProcessedCommit finishProductivityStages(Context ctx, String curr, EditorInfo ed, String pkg, int matchedAction, List<StageStep> steps) {
        boolean trace = steps != null;
        if (!curr.isEmpty()) {
            long t0 = trace ? System.nanoTime() : 0L; String b = curr;
            List<SnippetRule> snips = readSnippets(ctx);
            curr = applySnippets(curr, snips);
            if (trace) addStep(steps, "Voice Snippets", b, curr, snips.isEmpty() ? "No snippets configured" : (curr.equals(b) ? "No match" : "Expanded snippet"), t0);
        }
        List<ReplaceRule> rules = curr.isEmpty() ? Collections.emptyList() : readReplaceRules(ctx);
        if (!curr.isEmpty() && readAutoLearnFixesEnabled(ctx)) {
            long t0 = trace ? System.nanoTime() : 0L; String b = curr;
            List<RamblerLearnedFixes.FixRecord> learned = RamblerLearnedFixes.readActiveFixes(ctx);
            if (!learned.isEmpty()) curr = RamblerLearnedFixes.apply(learned, curr, buildManualReplaceKeys(rules, pkg));
            if (trace) addStep(steps, "Auto-Learned Fixes", b, curr, curr.equals(b) ? "No active fix matched" : "Applied learned fix", t0);
        }
        if (!curr.isEmpty()) {
            long t0 = trace ? System.nanoTime() : 0L; String b = curr;
            curr = applyReplaceRules(curr, pkg, rules);
            if (trace) addStep(steps, "Find & Replace", b, curr, rules.isEmpty() ? "No rules configured" : (curr.equals(b) ? "No match" : "Applied replace rule"), t0);
        }
        if (!curr.isEmpty()) {
            long t0 = trace ? System.nanoTime() : 0L; String b = curr;
            boolean strip = shouldStripTrailingPeriod(ctx, ed, pkg);
            if (strip) curr = stripTrailingPeriod(curr);
            if (trace) addStep(steps, "Strip Trailing Period", b, curr, !strip ? "Off for this field" : (curr.equals(b) ? "No trailing period" : "Stripped trailing period/dari"), t0);
        }
        if (matchedAction == 0 && !curr.trim().isEmpty() && readAutoSearchOnCommitEnabled(ctx) && isAutoSearchAppSelected(ctx, pkg)) {
            int sa = supportedSearchBarAction(ed);
            if (sa != 0) { matchedAction = sa; if (trace) steps.add(new StageStep("Auto-Search on Commit", curr, curr, "Would dispatch IME_ACTION_SEARCH", true, 0L)); }
        }
        return new ProcessedCommit(curr, matchedAction);
    }

    private static void addStep(List<StageStep> steps, String name, String before, String after, String note, long startNs) {
        steps.add(new StageStep(name, before, after, note, !after.equals(before), (System.nanoTime() - startNs) / 1000L));
    }

    private static ProcessedCommit detectAndStripDirectActionSuffix(Context ctx, String text, EditorInfo ed) {
        if (ctx == null || text == null || text.isEmpty()) return new ProcessedCommit(text == null ? "" : text, 0);
        int action = supportedDirectAction(ed);
        if (action == EditorInfo.IME_ACTION_SEND && readVoiceSendEnabled(ctx)) {
            String s = stripMatchingSuffixCompiled(text, getCachedMergedTriggerPatterns(readVoiceSendTriggers(ctx), true, DEFAULT_BANGLA_SEND_TRIGGERS));
            if (s != null) return new ProcessedCommit(s, EditorInfo.IME_ACTION_SEND);
        } else if (action == EditorInfo.IME_ACTION_SEARCH && readVoiceSearchEnabled(ctx)) {
            String s = stripMatchingSuffixCompiled(text, getCachedMergedTriggerPatterns(readVoiceSearchTriggers(ctx), false, DEFAULT_BANGLA_SEARCH_TRIGGERS));
            if (s != null) return new ProcessedCommit(s, EditorInfo.IME_ACTION_SEARCH);
        }
        return new ProcessedCommit(text, 0);
    }

    private static List<Pattern> getCachedMergedTriggerPatterns(String raw, boolean isSend, List<String> defaults) {
        String key = raw == null ? "" : raw;
        synchronized (RULES_CACHE_LOCK) {
            if (isSend && key.equals(cachedSendTriggersRaw)) return cachedSendTriggerPatterns;
            if (!isSend && key.equals(cachedSearchTriggersRaw)) return cachedSearchTriggerPatterns;
        }
        LinkedHashSet<String> merged = new LinkedHashSet<>(parseTriggerPhrases(key));
        if (defaults != null) merged.addAll(defaults);
        List<String> sorted = new ArrayList<>(merged);
        sorted.sort((a, b) -> Integer.compare(b.length(), a.length()));
        List<Pattern> compiled = new ArrayList<>(sorted.size());
        for (String t : sorted) { Pattern p = buildSuffixTriggerPattern(t); if (p != null) compiled.add(p); }
        List<Pattern> immutable = Collections.unmodifiableList(compiled);
        synchronized (RULES_CACHE_LOCK) {
            if (isSend) { cachedSendTriggersRaw = key; cachedSendTriggerPatterns = immutable; }
            else { cachedSearchTriggersRaw = key; cachedSearchTriggerPatterns = immutable; }
        }
        return immutable;
    }

    public static PipelineTrace traceTransform(Context ctx, String input, int forcedLayout3, boolean banglaDigits, String mockPkg, boolean mockSearch) {
        long totalStartNs = System.nanoTime();
        String raw = input == null ? "" : input, pkg = isBlank(mockPkg) ? null : mockPkg.trim(), curr = raw;
        List<StageStep> steps = new ArrayList<>();
        boolean prodOn = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS, banglaOn = RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC;
        EditorInfo ed = new EditorInfo();
        ed.packageName = pkg; ed.inputType = mockSearch ? InputType.TYPE_CLASS_TEXT : (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        ed.imeOptions = mockSearch ? EditorInfo.IME_ACTION_SEARCH : EditorInfo.IME_ACTION_SEND;
        String promptPreview = buildEffectivePromptPreview(ctx, forcedLayout3, banglaDigits, pkg);
        int matchedAction = 0;

        if (prodOn && ctx != null && !curr.isEmpty()) {
            long t0 = System.nanoTime(); String b = curr;
            ProcessedCommit d = detectAndStripDirectActionSuffix(ctx, curr, ed);
            if (d.imeActionToTrigger != 0) { curr = d.text; matchedAction = d.imeActionToTrigger; }
            steps.add(new StageStep("Voice Send / Search", b, curr,
                    matchedAction == EditorInfo.IME_ACTION_SEND ? "Matched SEND trigger" : (matchedAction == EditorInfo.IME_ACTION_SEARCH ? "Matched SEARCH trigger" : "No suffix trigger"),
                    matchedAction != 0 || !curr.equals(b), (System.nanoTime() - t0) / 1000L));
        }
        boolean bnOn = ctx == null ? GboardRamblerScriptFixSettings.isEnabled() : GboardRamblerScriptFixSettings.isEnabled(ctx);
        int effLayout = (forcedLayout3 >= 1 && forcedLayout3 <= 3) ? forcedLayout3 : GboardRamblerScriptFix.currentLayout3();
        if (banglaOn && bnOn && !curr.isEmpty()) {
            boolean itnOn = ctx == null ? GboardRamblerScriptFixSettings.isBanglaItnEnabled() : GboardRamblerScriptFixSettings.isBanglaItnEnabled(ctx);
            PipelineTrace vt = GboardRamblerScriptFix.traceVoice(curr, forcedLayout3, banglaDigits, itnOn, false, GboardRamblerScriptFixSettings.AUTO_PUNCT_MODE_OFF);
            for (StageStep s : vt.steps) if (!"Auto-Punctuation".equals(s.stage)) steps.add(s);
            curr = vt.finalText;
        }
        if (prodOn && ctx != null && matchedAction == 0 && !curr.isEmpty()) {
            long t0 = System.nanoTime(); String b = curr;
            ProcessedCommit pd = detectAndStripDirectActionSuffix(ctx, curr, ed);
            if (pd.imeActionToTrigger != 0) {
                curr = pd.text; matchedAction = pd.imeActionToTrigger;
                addStep(steps, "Voice Send / Search (Bangla)", b, curr, matchedAction == EditorInfo.IME_ACTION_SEND ? "Matched Bengali SEND trigger" : "Matched Bengali SEARCH trigger", t0);
            }
        }
        if ((prodOn || (banglaOn && bnOn)) && !curr.isEmpty()) {
            long t0 = System.nanoTime(); String b = curr;
            boolean spokenOn = ctx == null || GboardRamblerScriptFixSettings.isSpokenEditCommandsEnabled(ctx), allowBreaks = allowSpokenLineBreaks(ed);
            if (spokenOn) curr = GboardRamblerSpokenCommands.apply(curr, ctx == null || GboardRamblerScriptFixSettings.isSpokenEditBanglaAliasesEnabled(ctx), allowBreaks);
            addStep(steps, "Spoken Edit Commands", b, curr, !spokenOn ? "Disabled" : (!curr.equals(b) ? "Applied spoken command" : (allowBreaks ? "No command matched" : "No command matched (line breaks off)")), t0);
        }
        if (banglaOn && bnOn && !curr.isEmpty() && effLayout != 3) {
            long t0 = System.nanoTime(); String b = curr;
            boolean apOn = ctx == null ? GboardRamblerScriptFixSettings.isAutoPunctuationEnabled() : GboardRamblerScriptFixSettings.isAutoPunctuationEnabled(ctx);
            String mode = GboardRamblerScriptFixSettings.normalizeAutoPunctuationMode(ctx == null ? GboardRamblerScriptFixSettings.getAutoPunctuationMode() : GboardRamblerScriptFixSettings.getAutoPunctuationMode(ctx));
            if (apOn && !mockSearch && matchedAction == 0 && !GboardRamblerScriptFixSettings.AUTO_PUNCT_MODE_OFF.equals(mode)) {
                String p = GboardRamblerBanglaNormalizer.applyAutoPunctuation(curr, mode, true); if (p != null) curr = p;
            }
            addStep(steps, "Auto-Punctuation", b, curr, (!apOn || GboardRamblerScriptFixSettings.AUTO_PUNCT_MODE_OFF.equals(mode)) ? "Off"
                    : mockSearch ? "Skipped (search bar)" : matchedAction != 0 ? "Skipped (voice action)" : "Mode: " + mode + (curr.equals(b) ? " (unchanged)" : " (applied)"), t0);
        }
        if (prodOn && ctx != null) { ProcessedCommit fin = finishProductivityStages(ctx, curr, ed, pkg, matchedAction, steps); curr = fin.text; matchedAction = fin.imeActionToTrigger; }
        return new PipelineTrace(raw, curr, promptPreview, (System.nanoTime() - totalStartNs) / 1000L, matchedAction, steps);
    }

    private static String buildEffectivePromptPreview(Context ctx, int forcedLayout3, boolean banglaDigits, String pkg) {
        try {
            int layout = (forcedLayout3 >= 1 && forcedLayout3 <= 3) ? forcedLayout3 : GboardRamblerScriptFix.currentLayout3();
            String bnInstr = null;
            if (RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC && (ctx == null ? GboardRamblerScriptFixSettings.isEnabled() : GboardRamblerScriptFixSettings.isEnabled(ctx))) {
                if (layout == 1) bnInstr = banglaDigits ? (RamblerCustomInstructionRules.GEMINI_PURE_BANGLA_INSTRUCTION + RamblerCustomInstructionRules.GEMINI_PURE_BANGLA_DIGITS_RULE) : RamblerCustomInstructionRules.GEMINI_PURE_BANGLA_INSTRUCTION;
                else if (layout == 2) bnInstr = RamblerCustomInstructionRules.GEMINI_MIXED_BANGLA_INSTRUCTION;
            }
            String resolved = null;
            if (ctx != null) {
                String def = ""; try { def = RamblerMuseStatsBridge.readCustomInstruction(ctx); } catch (Throwable ignored) {}
                resolved = RamblerCustomInstructionRules.resolveEffectiveInstruction(pkg, def, RamblerCustomInstructionRules.readRules(ctx), RamblerCustomInstructionRules.readDisabledApps(ctx));
            }
            if (bnInstr != null && !isBlank(resolved)) return bnInstr + "\n" + resolved;
            return bnInstr != null ? bnInstr : (resolved == null ? "" : resolved);
        } catch (Throwable ignored) { return ""; }
    }

    public static boolean shouldStripTrailingPeriod(Context ctx, String pkg) { return shouldStripTrailingPeriod(ctx, null, pkg); }

    public static boolean shouldStripTrailingPeriod(Context ctx, EditorInfo ed, String pkg) {
        if (ctx == null) return false;
        if (!isBlank(pkg)) {
            RamblerCustomInstructionRules.BehaviorOverrides ov = RamblerCustomInstructionRules.resolveBehaviorOverrides(ctx, pkg);
            if (ov.stripTrailingPeriod != RamblerCustomInstructionRules.OVERRIDE_INHERIT) return ov.stripTrailingPeriod == RamblerCustomInstructionRules.OVERRIDE_ON;
        }
        return readStripTrailingPeriod(ctx) || (readSearchStripTrailingPeriod(ctx) && isSearchBarField(ed));
    }

    public static int supportedSearchBarAction(EditorInfo ed) {
        if (ed == null || (ed.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0) return 0;
        int act = ed.imeOptions & EditorInfo.IME_MASK_ACTION;
        return act == EditorInfo.IME_ACTION_SEARCH ? EditorInfo.IME_ACTION_SEARCH : ((act == EditorInfo.IME_ACTION_GO && isBrowserUriSearchBar(ed)) ? EditorInfo.IME_ACTION_GO : 0);
    }

    public static boolean isSearchBarField(EditorInfo ed) {
        int act = ed == null ? 0 : (ed.imeOptions & EditorInfo.IME_MASK_ACTION);
        return act == EditorInfo.IME_ACTION_SEARCH || (act == EditorInfo.IME_ACTION_GO && isBrowserUriSearchBar(ed));
    }

    public static boolean isSingleLineField(EditorInfo ed) {
        return ed != null && (ed.inputType & InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_TEXT
                && (ed.inputType & InputType.TYPE_TEXT_FLAG_MULTI_LINE) == 0 && (ed.inputType & InputType.TYPE_TEXT_FLAG_IME_MULTI_LINE) == 0;
    }

    private static boolean allowSpokenLineBreaks(EditorInfo ed) { return !isSearchBarField(ed) && !isSingleLineField(ed); }
    private static boolean isBrowserUriSearchBar(EditorInfo ed) { return isSingleLineField(ed) && (ed.inputType & InputType.TYPE_MASK_VARIATION) == InputType.TYPE_TEXT_VARIATION_URI; }

    public static int supportedDirectAction(EditorInfo ed) {
        if (ed == null || (ed.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0) return 0;
        int act = ed.imeOptions & EditorInfo.IME_MASK_ACTION;
        return (act == EditorInfo.IME_ACTION_SEND || act == EditorInfo.IME_ACTION_SEARCH) ? act : 0;
    }

    private static boolean isAsciiWs(char c) { return c == ' ' || c == '\t' || c == '\n' || c == '\r' || c == '\f' || c == 0x0B; }
    private static boolean isTrailingTriggerSep(char c) { return isAsciiWs(c) || c == ',' || c == ';' || c == ':' || c == '-' || c == '\u2014' || c == '\uFF0C'; }

    public static List<String> parseTriggerPhrases(String raw) {
        if (raw == null || raw.isEmpty()) return Collections.emptyList();
        int len = raw.length(), i = 0; LinkedHashSet<String> seen = new LinkedHashSet<>(); StringBuilder sb = new StringBuilder();
        while (i < len) {
            while (i < len && (raw.charAt(i) == ',' || raw.charAt(i) == '\r' || raw.charAt(i) == '\n' || raw.charAt(i) == ';')) i++;
            int s = i;
            while (i < len && raw.charAt(i) != ',' && raw.charAt(i) != '\r' && raw.charAt(i) != '\n' && raw.charAt(i) != ';') i++;
            int e = i;
            while (s < e && raw.charAt(s) <= ' ') s++;
            while (e > s && raw.charAt(e - 1) <= ' ') e--;
            if (s < e) {
                sb.setLength(0); boolean inWs = false;
                for (int p = s; p < e; p++) { char c = raw.charAt(p); if (isAsciiWs(c)) { if (!inWs) { sb.append(' '); inWs = true; } } else { sb.append(c); inWs = false; } }
                if (sb.length() > 0) seen.add(sb.toString());
            }
        }
        if (seen.isEmpty()) return Collections.emptyList();
        List<String> list = new ArrayList<>(seen);
        list.sort((a, b) -> Integer.compare(b.length(), a.length()));
        return list;
    }

    private static Pattern compileCached(String regex, int flags) {
        String key = flags + ":" + regex;
        synchronized (PATTERN_CACHE_LOCK) { Pattern p = PATTERN_CACHE.get(key); if (p != null) return p; }
        Pattern compiled = Pattern.compile(regex, flags);
        synchronized (PATTERN_CACHE_LOCK) { PATTERN_CACHE.put(key, compiled); }
        return compiled;
    }

    private static Pattern buildSuffixTriggerPattern(String trigger) {
        String t = trimOrEmpty(trigger);
        if (t.isEmpty()) return null;
        StringBuilder rx = new StringBuilder("(?i)(?:^|(?<=[\\s,;:.!?\\-\\u2014\\u3002\\uFF0C\\uFF01\\uFF1F\\u0964]))");
        for (int n = t.length(), i = 0, w = 0; i < n; ) {
            while (i < n && isAsciiWs(t.charAt(i))) i++;
            if (i >= n) break;
            int start = i;
            while (i < n && !isAsciiWs(t.charAt(i))) i++;
            if (w++ > 0) rx.append("[\\s\\-]+");
            rx.append(Pattern.quote(t.substring(start, i)));
        }
        return compileCached(rx.append("[\\s.!?,;\\u2026\\u3002\\uFF01\\uFF1F\\u0964]*$").toString(), 0);
    }

    private static String stripByPattern(String text, Pattern p) {
        Matcher m = p == null ? null : p.matcher(text);
        if (m == null || !m.find()) return null;
        int end = m.start();
        while (end > 0 && isTrailingTriggerSep(text.charAt(end - 1))) end--;
        return text.substring(0, end);
    }

    private static String stripMatchingSuffixCompiled(String text, List<Pattern> patterns) {
        if (isBlank(text) || patterns == null) return null;
        for (Pattern p : patterns) { String s = stripByPattern(text, p); if (s != null) return s; }
        return null;
    }

    public static String stripMatchingSuffix(String text, List<String> triggers) {
        if (isBlank(text) || triggers == null) return null;
        for (String t : triggers) { String s = stripByPattern(text, buildSuffixTriggerPattern(t)); if (s != null) return s; }
        return null;
    }

    public static String applySnippets(String text, List<SnippetRule> rules) {
        if (text == null || text.isEmpty() || rules == null || rules.isEmpty()) return text;
        List<SnippetRule> active = new ArrayList<>();
        for (SnippetRule r : rules) if (r != null && r.enabled && !r.trigger.isEmpty() && r.expansion.length() <= MAX_SNIPPET_EXPANSION_LEN) active.add(r);
        if (active.isEmpty()) return text;
        active.sort((a, b) -> Integer.compare(b.trigger.length(), a.trigger.length()));
        int maxOut = Math.max(4096, text.length() * 4);
        String curr = text;
        for (SnippetRule r : active) {
            String trig = r.trigger; StringBuilder rx = new StringBuilder("(?iu)");
            char fc = trig.charAt(0), lc = trig.charAt(trig.length() - 1);
            if (Character.isLetterOrDigit(fc) || RamblerLearnedFixes.isCombiningMark(fc)) rx.append("(?<![\\p{L}\\p{M}\\p{N}_])");
            int tLen = trig.length(), pos = 0;
            if (tLen > 0 && isAsciiWs(fc)) { while (pos < tLen && isAsciiWs(trig.charAt(pos))) pos++; if (pos < tLen) rx.append("\\s+"); }
            for (boolean firstW = true; pos < tLen; firstW = false) {
                int ws = pos; while (pos < tLen && !isAsciiWs(trig.charAt(pos))) pos++;
                if (!firstW) rx.append("\\s+");
                rx.append(Pattern.quote(trig.substring(ws, pos)));
                while (pos < tLen && isAsciiWs(trig.charAt(pos))) pos++;
            }
            if (Character.isLetterOrDigit(lc) || RamblerLearnedFixes.isCombiningMark(lc)) rx.append("(?![\\p{L}\\p{M}\\p{N}_])");
            try { curr = replaceLiteralBounded(compileCached(rx.toString(), 0), curr, r.expansion, maxOut); } catch (Throwable ignored) {}
        }
        return curr;
    }

    private static String replaceLiteralBounded(Pattern p, String input, String repl, int maxOut) {
        Matcher m = p.matcher(input);
        if (!m.find()) return input;
        StringBuilder sb = new StringBuilder(Math.min(maxOut, input.length() + 32));
        int last = 0;
        do {
            if (sb.length() + (m.start() - last) + repl.length() > maxOut) return input;
            sb.append(input, last, m.start()).append(repl); last = m.end();
        } while (m.find());
        return sb.length() + (input.length() - last) > maxOut ? input : sb.append(input, last, input.length()).toString();
    }

    public static String validateReplaceRulePattern(String find, String replace, boolean regex) { return RamblerRegexSafety.validateReplaceRulePattern(find, replace, regex); }
    static boolean hasUnsafeRegexQuantifier(String pattern) { return RamblerRegexSafety.hasUnsafeRegexQuantifier(pattern); }

    public static String applyReplaceRules(String text, String packageName, List<ReplaceRule> rules) {
        if (text == null || text.isEmpty() || rules == null || rules.isEmpty()) return text;
        int maxOut = Math.max(4096, text.length() * 4);
        String curr = text;
        for (ReplaceRule r : rules) {
            if (r == null || !r.enabled || r.find.isEmpty() || r.replace.length() > MAX_REPLACE_RULE_REPLACE_LEN || !r.appliesToPackage(packageName)) continue;
            try {
                int flags = r.caseSensitive ? 0 : (Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
                if (r.regex) {
                    if (r.find.length() > RamblerRegexSafety.MAX_REGEX_PATTERN_LEN || curr.length() > RamblerRegexSafety.MAX_REGEX_INPUT_LEN
                            || RamblerRegexSafety.hasUnsafeRegexQuantifier(r.find)) continue;
                    Matcher m = compileCached(r.find, flags).matcher(new RamblerRegexSafety.BoundedCharSequence(curr, new int[]{RamblerRegexSafety.MAX_REGEX_CHAR_ACCESSES}));
                    if (m.find()) {
                        StringBuilder sb = new StringBuilder(Math.min(maxOut, curr.length() + 32));
                        int last = 0; boolean ok = true;
                        do {
                            if (sb.length() + (m.start() - last) > maxOut) { ok = false; break; }
                            sb.append(curr, last, m.start());
                            if (!RamblerRegexSafety.appendBoundedReplacement(sb, m, curr, r.replace, maxOut)) { ok = false; break; }
                            last = m.end();
                        } while (m.find());
                        if (ok && sb.length() + (curr.length() - last) <= maxOut) curr = sb.append(curr, last, curr.length()).toString();
                    }
                } else {
                    String rx = r.wholeWord ? ("(?<![\\p{L}\\p{N}\\p{M}_])" + Pattern.quote(r.find) + "(?![\\p{L}\\p{N}\\p{M}_])") : Pattern.quote(r.find);
                    curr = replaceLiteralBounded(compileCached(rx, flags), curr, r.replace, maxOut);
                }
            } catch (Throwable ignored) {}
        }
        return curr;
    }

    public static String stripTrailingPeriod(String text) {
        if (text == null || text.isEmpty()) return text;
        int end = text.length();
        while (end > 0 && Character.isWhitespace(text.charAt(end - 1))) end--;
        if (end <= 1) return text;
        char last = text.charAt(end - 1), prev = text.charAt(end - 2);
        if (!isTrailingPeriodChar(last) || isTrailingPeriodChar(prev) || (last == '\u0964' && prev == '\u0965')) return text;
        String core = text.substring(0, end);
        return (last == '.' && DOTTED_ABBREVIATION.matcher(core).find()) ? text : core.substring(0, end - 1) + text.substring(end);
    }

    private static boolean isTrailingPeriodChar(char ch) {
        return ch == '.' || ch == '\u3002' || ch == '\uFF0E' || ch == '\uFF61' || ch == '\u0964' || ch == '\u06D4';
    }

    public static List<SnippetRule> readSnippets(Context ctx) { return RamblerRulesStore.readSnippets(ctx); }
    public static boolean writeSnippets(Context ctx, List<SnippetRule> rules) { return RamblerRulesStore.writeSnippets(ctx, rules); }
    public static boolean upsertSnippet(Context ctx, SnippetRule rule) { return RamblerRulesStore.upsertSnippet(ctx, rule); }
    public static boolean deleteSnippet(Context ctx, String id) { return RamblerRulesStore.deleteSnippet(ctx, id); }
    static List<SnippetRule> parseSnippetsJson(String raw) { return RamblerRulesStore.parseSnippetsJson(raw); }
    static String serializeSnippetsJson(List<SnippetRule> rules) { return RamblerRulesStore.serializeSnippetsJson(rules); }
    public static List<ReplaceRule> readReplaceRules(Context ctx) { return RamblerRulesStore.readReplaceRules(ctx); }
    public static boolean writeReplaceRules(Context ctx, List<ReplaceRule> rules) { return RamblerRulesStore.writeReplaceRules(ctx, rules); }
    public static boolean upsertReplaceRule(Context ctx, ReplaceRule rule) { return RamblerRulesStore.upsertReplaceRule(ctx, rule); }
    public static boolean deleteReplaceRule(Context ctx, String id) { return RamblerRulesStore.deleteReplaceRule(ctx, id); }
    static List<ReplaceRule> parseReplaceRulesJson(String raw) { return RamblerRulesStore.parseReplaceRulesJson(raw); }
    static String serializeReplaceRulesJson(List<ReplaceRule> rules) { return RamblerRulesStore.serializeReplaceRulesJson(rules); }
    public static List<HistoryEntry> readHistory(Context ctx) { return RamblerDictationHistoryStore.readHistory(ctx); }
    public static boolean recordHistory(Context ctx, String pkg, String text, long ts) { return RamblerDictationHistoryStore.recordHistory(ctx, pkg, text, ts); }
    public static boolean deleteHistoryEntry(Context ctx, String id) { return RamblerDictationHistoryStore.deleteHistoryEntry(ctx, id); }
    public static boolean clearHistory(Context ctx) { return RamblerDictationHistoryStore.clearHistory(ctx); }
    static List<HistoryEntry> parseHistoryJson(String raw) { return RamblerDictationHistoryStore.parseHistoryJson(raw); }
    static String serializeHistoryJson(List<HistoryEntry> entries) { return RamblerDictationHistoryStore.serializeHistoryJson(entries); }

    static boolean dispatchVoiceCommandImeAction(Object pcn, int imeAction) {
        if (pcn == null || imeAction == 0) return false;
        ActionDispatcher ov = actionDispatcherOverrideForTesting;
        if (ov != null) { ov.dispatch(pcn, imeAction); return true; }
        ensurePcnMethods(pcn.getClass());
        if (cachedPcnPerformActionMethod == null) return false;
        dispatchImeAction(pcn, imeAction);
        return true;
    }

    private static void dispatchImeAction(Object pcn, int imeAction) {
        ActionDispatcher ov = actionDispatcherOverrideForTesting;
        if (ov != null) { ov.dispatch(pcn, imeAction); return; }
        Runnable task = () -> invokePerformEditorAction(pcn, imeAction);
        try { mainHandler().postDelayed(task, IME_ACTION_POST_DELAY_MS); } catch (Throwable ignored) { task.run(); }
    }

    static boolean invokePerformEditorAction(Object pcn, int imeAction) {
        if (pcn == null || imeAction == 0) return false;
        try {
            ensurePcnMethods(pcn.getClass());
            if (cachedPcnPerformActionMethod == null) return false;
            cachedPcnPerformActionMethod.invoke(pcn, Integer.valueOf(imeAction));
            try { Log.i(TAG, "Hands-free voice action triggered: imeAction=" + imeAction); } catch (Throwable ignored) {}
            return true;
        } catch (Throwable err) { warn("Failed to invoke performEditorAction(" + imeAction + ")", err); return false; }
    }

    private static EditorInfo resolveEditorInfo(Object pcn) {
        if (pcn == null) return activeEditorInfo;
        try {
            ensurePcnMethods(pcn.getClass());
            return (cachedPcnEditorInfoMethod != null && cachedPcnEditorInfoMethod.invoke(pcn) instanceof EditorInfo ed) ? (activeEditorInfo = ed) : (cachedPcnEditorInfoMethod == null ? activeEditorInfo : null);
        } catch (Throwable ignored) { return null; }
    }

    private static void ensurePcnMethods(Class<?> pcnCls) {
        if (cachedPcnCls == pcnCls && (cachedPcnEditorInfoMethod != null || cachedPcnPerformActionMethod != null)) return;
        Method ei = !isBlank(RamblerDynamicConfig.PCN_GET_EDITOR_INFO_METHOD) ? findZeroArg(pcnCls, RamblerDynamicConfig.PCN_GET_EDITOR_INFO_METHOD) : null;
        if (ei != null && ei.getReturnType() != EditorInfo.class) ei = null;
        if (ei == null) for (Method m : pcnCls.getMethods()) if (!Modifier.isStatic(m.getModifiers()) && m.getParameterTypes().length == 0 && m.getReturnType() == EditorInfo.class) { m.setAccessible(true); ei = m; break; }
        Method act = null; String paName = RamblerDynamicConfig.PCN_PERFORM_ACTION_METHOD;
        if (!isBlank(paName)) {
            Method m = RamblerReflect.findMethod(pcnCls, paName, int.class);
            if (m == null) try { m = pcnCls.getMethod(paName, int.class); m.setAccessible(true); } catch (Throwable ignored) {}
            if (m != null && m.getReturnType() == void.class) act = m;
        }
        cachedPcnEditorInfoMethod = ei; cachedPcnPerformActionMethod = act; cachedPcnCls = pcnCls;
    }

    private static Context extractContext(Object ext) {
        if (ext == null) return null;
        try {
            Class<?> cls = ext.getClass();
            if (cachedExtCtxCls != cls) {
                Field f = RamblerReflect.findField(cls, RamblerDynamicConfig.AGENTIC_CONTEXT_FIELD);
                if (f != null && (Modifier.isStatic(f.getModifiers()) || !Context.class.isAssignableFrom(f.getType()))) f = null;
                for (Class<?> c = cls; c != null && c != Object.class && f == null; c = c.getSuperclass()) {
                    for (Field cand : c.getDeclaredFields()) if (!Modifier.isStatic(cand.getModifiers()) && Context.class.isAssignableFrom(cand.getType())) { cand.setAccessible(true); f = cand; break; }
                }
                cachedExtCtxField = f; cachedExtCtxCls = cls;
            }
            return cachedExtCtxField != null && cachedExtCtxField.get(ext) instanceof Context ctx ? ctx : null;
        } catch (Throwable ignored) { return null; }
    }

    public static String formatDurationLabel(int s) { return s <= 0 ? "Gboard default" : (s % 60 == 0 ? ((s / 60) + (s / 60 == 1 ? " minute" : " minutes")) : (s + " seconds")); }
    public static String formatDurationBadge(int s) { return s <= 0 ? "Default" : (s % 60 == 0 ? ((s / 60) + " min") : (s + "s")); }
}
