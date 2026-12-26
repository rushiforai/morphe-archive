package com.akshaykadam.pixelboard.extension.rambler;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.preference.PreferenceManager;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Keeps Agentic capability exposure aligned with Gboard's official selector.
 *
 * @author Akshay Kadam (@Akshayykadam) - PixelBoard Project
 */
public final class GboardRambler1803OfficialSelectionRuntime {
    private static final ThreadLocal<Integer> VOICE_SETTINGS_SCOPE_DEPTH =
            new ThreadLocal<Integer>();
    private static final ThreadLocal<Integer> DEFAULT_SELECTION_SUPPRESSION_DEPTH =
            new ThreadLocal<Integer>();

    private static volatile Boolean officialRamblerSelected;
    private static volatile String activeLanguageTag;

    private GboardRambler1803OfficialSelectionRuntime() {
    }

    public static void rememberActiveLanguageTag(Object tagOrString) {
        if (tagOrString == null) {
            return;
        }
        String raw = tagOrString instanceof String
                ? (String) tagOrString
                : GboardRamblerVoiceScriptRuntime.readTagString(tagOrString);
        if (raw != null && !raw.isEmpty()) {
            activeLanguageTag = raw;
        }
    }

    public static String activeLanguageTag() {
        return activeLanguageTag;
    }

    /** Returns true for Bengali tags including regional, transliteration, and phonetic aliases. */
    public static boolean isBengaliTag(String rawTag) {
        if (rawTag == null || rawTag.isEmpty()) {
            return false;
        }
        String lower = rawTag.trim().replace('_', '-').toLowerCase(java.util.Locale.ROOT);
        return lower.equals("bn") || lower.startsWith("bn-");
    }

    /**
     * Pure voice-engine router:
     * <ul>
     *   <li>If Rambler is disabled in Voice Settings, always Standard ({@code false}).</li>
     *   <li>If active language is Bengali and Bangla native toggle is ON, Standard ({@code false}).</li>
     *   <li>If active language is Bengali and Bangla native toggle is OFF, Rambler ({@code true}).</li>
     *   <li>English and all other languages always route to Rambler ({@code true}).</li>
     * </ul>
     */
    public static boolean resolveVoiceRoute(
            boolean officialRamblerEnabled,
            boolean bnNativeStandardEnabled,
            String languageTag) {
        if (!officialRamblerEnabled) {
            return false;
        }
        if (isBengaliTag(languageTag) && bnNativeStandardEnabled) {
            return false;
        }
        return true;
    }

    private static final String[] ENTRY_MANAGER_CANDIDATES = new String[]{
            "piq", // Gboard 18.8.3 InputMethodEntryManager
    };
    private static volatile Class<?> cachedEntryManagerClass;
    private static volatile Method cachedEntryManagerGetInstance;
    private static volatile Method cachedEntryManagerCurrentEntry;
    private static volatile Field cachedEntryLanguageTagField;
    private static volatile boolean entryManagerResolutionFailed;

    /**
     * Reads the live active input method language tag from Gboard's
     * {@code InputMethodEntryManager} ({@code Lpiq;.F(ctx).b().a.n}), falling back
     * to the tag cached by {@code LatinIme} hooks.
     */
    public static String resolveLiveLanguageTag(Context context) {
        Context ctx = context != null ? context : resolveContext();
        if (ctx != null && !entryManagerResolutionFailed) {
            try {
                Class<?> mgrClass = cachedEntryManagerClass;
                Method getInst = cachedEntryManagerGetInstance;
                Method getCurrent = cachedEntryManagerCurrentEntry;
                if (mgrClass == null || getInst == null || getCurrent == null) {
                    ClassLoader loader = ctx.getClassLoader();
                    for (String candidate : ENTRY_MANAGER_CANDIDATES) {
                        try {
                            Class<?> cls = Class.forName(candidate, false, loader);
                            Method inst = cls.getDeclaredMethod("F", Context.class);
                            Method cur = cls.getDeclaredMethod("b");
                            inst.setAccessible(true);
                            cur.setAccessible(true);
                            mgrClass = cls;
                            getInst = inst;
                            getCurrent = cur;
                            break;
                        } catch (Throwable ignored) {
                        }
                    }
                    if (mgrClass == null) {
                        entryManagerResolutionFailed = true;
                    } else {
                        cachedEntryManagerClass = mgrClass;
                        cachedEntryManagerGetInstance = getInst;
                        cachedEntryManagerCurrentEntry = getCurrent;
                    }
                }
                if (getInst != null && getCurrent != null) {
                    Object mgr = getInst.invoke(null, ctx);
                    Object entry = mgr != null ? getCurrent.invoke(mgr) : null;
                    if (entry != null) {
                        Field tagField = cachedEntryLanguageTagField;
                        if (tagField == null || tagField.getDeclaringClass() != entry.getClass()) {
                            tagField = entry.getClass().getDeclaredField("a");
                            tagField.setAccessible(true);
                            cachedEntryLanguageTagField = tagField;
                        }
                        Object tagObj = tagField.get(entry);
                        if (tagObj != null) {
                            String raw = GboardRamblerVoiceScriptRuntime.readTagString(tagObj);
                            if (raw != null && !raw.isEmpty()) {
                                activeLanguageTag = raw;
                                return raw;
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return activeLanguageTag;
    }

    public static boolean shouldEnableAgenticDictation() {
        if (isDefaultSelectionSuppressed()) {
            return false;
        }
        if (isVoiceSettingsScopeActive()) {
            return true;
        }
        Boolean selected = officialRamblerSelected;
        if (selected == null) {
            selected = readOfficialSelection();
        }
        boolean ramblerEnabled = selected == null || selected.booleanValue();
        if (!ramblerEnabled) {
            return false;
        }
        Context ctx = resolveContext();
        String tag = resolveLiveLanguageTag(ctx);
        if (isBengaliTag(tag)) {
            boolean bnStandard = GboardRamblerSettings.isBnNativeStandardVoiceEnabled(ctx);
            return resolveVoiceRoute(true, bnStandard, tag);
        }
        return true;
    }

    public static boolean shouldEnableAgenticDictationForContext(
            Context context,
            boolean stockSelected) {
        if (isDefaultSelectionSuppressed()) {
            return false;
        }
        if (isVoiceSettingsScopeActive()) {
            return true;
        }
        updateOfficialSelection(stockSelected);
        boolean ramblerEnabled = stockSelected;
        if (!ramblerEnabled) {
            Boolean cached = officialRamblerSelected;
            ramblerEnabled = cached == null || cached.booleanValue();
        }
        Context ctx = context != null ? context : resolveContext();
        String tag = resolveLiveLanguageTag(ctx);
        if (isBengaliTag(tag)) {
            boolean bnStandard = GboardRamblerSettings.isBnNativeStandardVoiceEnabled(ctx);
            return resolveVoiceRoute(ramblerEnabled, bnStandard, tag);
        }
        return ramblerEnabled;
    }

    public static void enterVoiceSettingsScope() {
        VOICE_SETTINGS_SCOPE_DEPTH.set(Integer.valueOf(depth(VOICE_SETTINGS_SCOPE_DEPTH) + 1));
    }

    public static void exitVoiceSettingsScope() {
        decrement(VOICE_SETTINGS_SCOPE_DEPTH);
    }

    public static void updateOfficialSelection(boolean selected) {
        if (!selected && !hasExplicitlyDisabledPreference()) {
            return;
        }
        officialRamblerSelected = Boolean.valueOf(selected);
    }

    public static void enterDefaultSelectionSuppression() {
        DEFAULT_SELECTION_SUPPRESSION_DEPTH.set(Integer.valueOf(
                depth(DEFAULT_SELECTION_SUPPRESSION_DEPTH) + 1));
    }

    public static void exitDefaultSelectionSuppression() {
        decrement(DEFAULT_SELECTION_SUPPRESSION_DEPTH);
    }

    private static boolean isVoiceSettingsScopeActive() {
        return depth(VOICE_SETTINGS_SCOPE_DEPTH) > 0;
    }

    private static boolean isDefaultSelectionSuppressed() {
        return depth(DEFAULT_SELECTION_SUPPRESSION_DEPTH) > 0;
    }

    private static int depth(ThreadLocal<Integer> scope) {
        Integer value = scope.get();
        return value == null ? 0 : value.intValue();
    }

    private static void decrement(ThreadLocal<Integer> scope) {
        int next = depth(scope) - 1;
        if (next <= 0) {
            scope.remove();
        } else {
            scope.set(Integer.valueOf(next));
        }
    }

    private static Boolean readOfficialSelection() {
        try {
            Context context = resolveContext();
            if (context == null) {
                return null;
            }
            SharedPreferences prefs = resolveStockPreferences(context);
            if (prefs != null) {
                if (prefs.contains("enable_jetson")) {
                    boolean val = prefs.getBoolean("enable_jetson", true);
                    officialRamblerSelected = Boolean.valueOf(val);
                    return officialRamblerSelected;
                } else {
                    try {
                        prefs.edit().putBoolean("enable_jetson", true).apply();
                    } catch (Throwable ignored) {
                    }
                    officialRamblerSelected = Boolean.TRUE;
                    return Boolean.TRUE;
                }
            }

            ClassLoader loader = context.getClassLoader();

            // 0. In 18.5.3+: check nca.a(Context) only if it confirms true
            try {
                Class<?> support = Class.forName("nca", false, loader);
                Method selection = support.getDeclaredMethod("a", Context.class);
                selection.setAccessible(true);
                Object value = selection.invoke(null, context);
                if (Boolean.TRUE.equals(value)) {
                    officialRamblerSelected = Boolean.TRUE;
                    return Boolean.TRUE;
                }
            } catch (Throwable ignored) {
            }

            // 1. In 18.4.1+: check mvq.a(Context) only if it confirms true
            try {
                Class<?> support = Class.forName("mvq", false, loader);
                Method selection = support.getDeclaredMethod("a", Context.class);
                selection.setAccessible(true);
                Object value = selection.invoke(null, context);
                if (Boolean.TRUE.equals(value)) {
                    officialRamblerSelected = Boolean.TRUE;
                    return Boolean.TRUE;
                }
            } catch (Throwable ignored) {
            }

            // 2. In 18.3.1+: check aaeo.a(Context) only if it confirms true
            try {
                Class<?> support = Class.forName("aaeo", false, loader);
                Method selection = support.getDeclaredMethod("a", Context.class);
                selection.setAccessible(true);
                Object value = selection.invoke(null, context);
                if (Boolean.TRUE.equals(value)) {
                    officialRamblerSelected = Boolean.TRUE;
                    return Boolean.TRUE;
                }
            } catch (Throwable ignored) {
            }

            // 3. In 18.0.3: check mqk.a(Context) only if it confirms true
            try {
                Class<?> support = Class.forName("mqk", false, loader);
                Method selection = support.getDeclaredMethod("a", Context.class);
                selection.setAccessible(true);
                Object value = selection.invoke(null, context);
                if (Boolean.TRUE.equals(value)) {
                    officialRamblerSelected = Boolean.TRUE;
                    return Boolean.TRUE;
                }
            } catch (Throwable ignored) {
            }

            officialRamblerSelected = Boolean.TRUE;
            return Boolean.TRUE;
        } catch (Throwable ignored) {
            // Application or the exact formal selector may not be ready yet.
        }
        return null;
    }

    private static boolean hasExplicitlyDisabledPreference() {
        Context context = resolveContext();
        if (context == null) {
            return true;
        }
        try {
            SharedPreferences prefs = resolveStockPreferences(context);
            if (prefs != null && prefs.contains("enable_jetson")) {
                return !prefs.getBoolean("enable_jetson", true);
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static SharedPreferences resolveStockPreferences(Context context) {
        if (context == null) {
            return null;
        }
        Context target = context;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N
                && !context.isDeviceProtectedStorage()) {
            try {
                Context deContext = context.createDeviceProtectedStorageContext();
                if (deContext != null) {
                    target = deContext;
                }
            } catch (Throwable ignored) {
            }
        }
        try {
            return PreferenceManager.getDefaultSharedPreferences(target);
        } catch (Throwable ignored) {
            try {
                return PreferenceManager.getDefaultSharedPreferences(context);
            } catch (Throwable ignored2) {
                return null;
            }
        }
    }

    static Context applicationContext() {
        return resolveContext();
    }

    private static Context resolveContext() {
        Context context = reflectedContext("android.app.ActivityThread", "currentApplication");
        if (context == null) {
            context = reflectedContext("android.app.AppGlobals", "getInitialApplication");
        }
        if (context == null) {
            context = com.akshaykadam.pixelboard.extension.keyboard.VixaImeDelegateBridge.activeContext();
        }
        return context;
    }

    private static Context reflectedContext(String className, String methodName) {
        try {
            Class<?> owner = Class.forName(className);
            Method method = owner.getMethod(methodName);
            Object value = method.invoke(null);
            if (value instanceof Context) {
                Context ctx = (Context) value;
                Context app = ctx.getApplicationContext();
                return app != null ? app : ctx;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    static void resetForTests() {
        VOICE_SETTINGS_SCOPE_DEPTH.remove();
        DEFAULT_SELECTION_SUPPRESSION_DEPTH.remove();
        officialRamblerSelected = null;
        activeLanguageTag = null;
        cachedEntryManagerClass = null;
        cachedEntryManagerGetInstance = null;
        cachedEntryManagerCurrentEntry = null;
        cachedEntryLanguageTagField = null;
        entryManagerResolutionFailed = false;
    }
}
