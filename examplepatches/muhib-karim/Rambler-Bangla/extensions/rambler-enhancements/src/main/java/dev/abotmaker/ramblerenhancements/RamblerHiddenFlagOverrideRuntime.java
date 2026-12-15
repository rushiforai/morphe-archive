/*
 * Rambler Bangla - Native Gboard 18.5.4 OVERRIDE flag-store helper.
 * Adapted from johninnld/nl-morphe-patches (GPL-3.0). See ATTRIBUTION.md & THIRD-PARTY-NOTICES.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Applies curated Gboard hidden/beta boolean flags directly through Gboard's own {@code OVERRIDE}
 * layer ({@code okf.g(olk.OVERRIDE)} -> {@code okq.e(String, boolean)}) live without restart.
 */
public final class RamblerHiddenFlagOverrideRuntime {
    private static final String TAG = "RamblerBangla";
    private static final String PREF_PREFIX = "pref_rambler_hidden_flag_";
    private static final String PRIORITY_OVERRIDE = "OVERRIDE";

    private static volatile OverrideHandles cachedOverrideHandles;

    private static final class OverrideHandles {
        final ClassLoader loader;
        final String key;
        final Object overridePriority;
        final Method writerFactoryMethod;
        volatile Class<?> lastWriterClass;
        volatile Method lastSetBoolMethod;

        OverrideHandles(ClassLoader l, String k, Object p, Method m) {
            loader = l; key = k; overridePriority = p; writerFactoryMethod = m;
        }
    }

    public static final class Entry {
        public final String flagName, title, summary;
        public final boolean defaultEnabled;

        Entry(String flagName, String title, String summary, boolean defaultEnabled) {
            this.flagName = flagName;
            this.title = title;
            this.summary = summary;
            this.defaultEnabled = defaultEnabled;
        }
    }

    private static Entry e(String flag, String title, String summary, boolean def) {
        return new Entry(flag, title, summary, def);
    }

    private static final List<Entry> ENTRIES = Collections.unmodifiableList(Arrays.asList(
            e("enable_system_clipboard_direct_paste_for_quick_paste", "Quick-paste direct clipboard chip",
                    "Pastes copied text with one tap from the suggestion bar quick-paste chip.", true),
            e("enable_rambler_al_toolbar_overflow_menu", "Rambler toolbar overflow menu",
                    "Adds the secondary overflow menu button to the floating Rambler toolbar.", true),
            e("rambler_preserve_rewritten_text_on_revert", "Keep rewritten text on revert",
                    "Preserves the rewritten version when reverting from the full Rambler transcript.", true),
            e("agentic_dictation_enable_auto_parallel_retry", "Rambler automatic retry",
                    "Retries eligible transient recognition failures automatically using cached audio.",
                    RamblerEnhancementsSettings.DEFAULT_AUTO_PARALLEL_RETRY),
            e("enable_jetson_in_toolbar", "Keep Rambler in native toolbar",
                    "Keeps the native Rambler voice typing entry visible in Gboard's toolbar.", true),
            e("agentic_dictation_persist_ui_on_keyboard_switch", "Persist Rambler UI across switches",
                    "Keeps the Rambler dictation session UI intact when switching keyboard layouts.", true),
            e("agentic_dictation_emoji_skintone_replacement", "Rambler emoji skin-tone replacement",
                    "Applies your preferred emoji skin tone when dictating emoji with Rambler.", true),
            e("enable_email_provider_completion", "Native email provider completion (fixed list)",
                    "Optional: enables Gboard's built-in fixed email provider strip. Off by default so personalized @mention suggestions stay clean.",
                    false)));

    private static final List<Entry> VOICE_ENTRIES = buildVoiceEntries();

    private static final List<Entry> VOICE_TOOLBAR_ENTRIES = Collections.unmodifiableList(Arrays.asList(
            e("config_global_direct_to_dictation", "Enable Native Voice Toolbar config",
                    "Enables Gboard's native Direct-to-Dictation Voice Toolbar configuration.",
                    RamblerEnhancementsSettings.DEFAULT_NATIVE_VOICE_TOOLBAR),
            e("show_direct_to_dictation_access_point", "Show Native Voice Toolbar access point",
                    "Shows Gboard's built-in Voice Toolbar entry inside the quick menu.",
                    RamblerEnhancementsSettings.DEFAULT_NATIVE_VOICE_TOOLBAR),
            e("auto_collapse_keyboard_on_first_mic_tap", "Auto-collapse keyboard on first mic tap",
                    "Collapses the keyboard into the Voice Toolbar on the first tap of the mic.",
                    RamblerEnhancementsSettings.DEFAULT_AUTO_COLLAPSE_ON_MIC),
            e("enable_global_direct_to_voice_toolbar", "Open directly into Voice Toolbar",
                    "Opens Gboard directly into the collapsed Voice Toolbar when focusing a text field.",
                    RamblerEnhancementsSettings.DEFAULT_DIRECT_TO_VOICE_TOOLBAR)));

    private static final AtomicBoolean BOOTSTRAPPED = new AtomicBoolean(false);
    private static final AtomicBoolean V3801_POST_UNLOCK_CHECKED = new AtomicBoolean(false);

    private RamblerHiddenFlagOverrideRuntime() {}

    private static List<Entry> buildVoiceEntries() {
        List<Entry> filtered = new ArrayList<>(ENTRIES.size());
        for (Entry entry : ENTRIES) {
            if (!"enable_system_clipboard_direct_paste_for_quick_paste".equals(entry.flagName)
                    && !"enable_email_provider_completion".equals(entry.flagName)
                    && !"agentic_dictation_enable_auto_parallel_retry".equals(entry.flagName)) {
                filtered.add(entry);
            }
        }
        return Collections.unmodifiableList(filtered);
    }

    public static List<Entry> entries() { return ENTRIES; }
    public static List<Entry> voiceToolbarEntries() { return VOICE_TOOLBAR_ENTRIES; }
    public static List<Entry> voiceEntries() { return VOICE_ENTRIES; }

    public static boolean isEnabled(Context context, String flagName, boolean defaultValue) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) return defaultValue;
        try { return prefs.getBoolean(PREF_PREFIX + flagName, defaultValue); }
        catch (Throwable ignored) { return defaultValue; }
    }

    public static boolean setEnabled(Context context, String flagName, boolean enabled) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        boolean saved = false;
        if (prefs != null) {
            try { saved = prefs.edit().putBoolean(PREF_PREFIX + flagName, enabled).commit(); }
            catch (Throwable ignored) {}
        }
        boolean applied = applyOverride(flagName, enabled);
        RamblerFlagRuntime.invalidateToggleCache();
        return saved || applied;
    }

    /** Applies curated Native Gboard Voice Toolbar flags into Gboard's native OVERRIDE layer. */
    public static void applyVoiceToolbarOverrides(Context context) {
        if (context == null) return;
        boolean nativeToolbar = RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(context);
        boolean autoCollapse = nativeToolbar && RamblerEnhancementsSettings.readAutoCollapseOnMic(context);
        boolean directToToolbar = nativeToolbar && RamblerEnhancementsSettings.readDirectToVoiceToolbar(context);
        for (Entry entry : VOICE_TOOLBAR_ENTRIES) {
            applyOverride(entry.flagName, switch (entry.flagName) {
                case "auto_collapse_keyboard_on_first_mic_tap" -> autoCollapse;
                case "enable_global_direct_to_voice_toolbar" -> directToToolbar;
                default -> nativeToolbar;
            });
        }
        RamblerFlagRuntime.invalidateToggleCache();
    }

    /** Called once when Gboard initializes context; idempotent and fail-safe. */
    public static void applyAtStartupIfNeeded(Context context) {
        boolean applyHidden = RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS
                || RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS;
        boolean applyVoiceToolbar = RamblerDynamicConfig.FEATURE_VOICE_ORB
                || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
        if ((!applyHidden && !applyVoiceToolbar) || context == null
                || !BOOTSTRAPPED.compareAndSet(false, true)) {
            return;
        }
        if (RamblerEnhancementsSettings.isCredentialStorageUnlocked(context)) {
            runVersionMigrations(context);
            V3801_POST_UNLOCK_CHECKED.set(true);
        }
        if (applyHidden) {
            for (Entry entry : ENTRIES) {
                applyOverride(entry.flagName, switch (entry.flagName) {
                    case "agentic_dictation_enable_auto_parallel_retry" ->
                            RamblerEnhancementsSettings.readAutoParallelRetryEnabled(context);
                    case RamblerFlagRuntime.RAMBLER_PRESERVE_REWRITTEN_FLAG ->
                            RamblerEnhancementsSettings.readPreserveTranscriptOnUndoEnabled(context);
                    default -> isEnabled(context, entry.flagName, entry.defaultEnabled);
                });
            }
        }
        if (applyVoiceToolbar) applyVoiceToolbarOverrides(context);
    }

    /** Completes one-time upgrade migrations after Direct Boot unlock. */
    public static void ensurePostUnlockMigrationIfNeeded(Context context) {
        if (context == null || V3801_POST_UNLOCK_CHECKED.get()
                || !RamblerEnhancementsSettings.isCredentialStorageUnlocked(context)
                || !V3801_POST_UNLOCK_CHECKED.compareAndSet(false, true)) {
            return;
        }
        if (runVersionMigrations(context)) {
            applyVoiceToolbarOverrides(context);
            RamblerFlagRuntime.refreshLiveFlags();
        }
    }

    private static boolean runVersionMigrations(Context context) {
        return RamblerEnhancementsSettings.migrateV3801DefaultsIfNeeded(context)
                | RamblerEnhancementsSettings.migrateV3901DefaultsIfNeeded(context)
                | RamblerEnhancementsSettings.migrateV4010DefaultsIfNeeded(context);
    }

    static void resetForTesting() {
        BOOTSTRAPPED.set(false);
        V3801_POST_UNLOCK_CHECKED.set(false);
        cachedOverrideHandles = null;
    }

    /** Writes a boolean flag directly into Gboard's dynamically resolved native OVERRIDE layer. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static boolean applyOverride(String flagName, boolean value) {
        String factory = RamblerDynamicConfig.HIDDEN_FLAG_FACTORY_CLASS;
        String priority = RamblerDynamicConfig.HIDDEN_FLAG_PRIORITY_CLASS;
        String writerFactory = RamblerDynamicConfig.HIDDEN_FLAG_WRITER_FACTORY_METHOD;
        String setBool = RamblerDynamicConfig.HIDDEN_FLAG_SET_BOOL_METHOD;
        if (isEmpty(flagName) || isEmpty(factory) || isEmpty(priority)
                || isEmpty(writerFactory) || isEmpty(setBool)) {
            return false;
        }
        try {
            ClassLoader loader = RamblerHiddenFlagOverrideRuntime.class.getClassLoader();
            String key = factory + "|" + priority + "|" + writerFactory + "|" + setBool;
            OverrideHandles handles = cachedOverrideHandles;
            if (handles == null || handles.loader != loader || !key.equals(handles.key)) {
                Class<?> flagFactory = Class.forName(factory, false, loader);
                Class<?> priorityEnum = Class.forName(priority, false, loader);
                Method wfMethod = flagFactory.getDeclaredMethod(writerFactory, priorityEnum);
                wfMethod.setAccessible(true);
                handles = cachedOverrideHandles = new OverrideHandles(
                        loader, key, Enum.valueOf((Class<Enum>) priorityEnum, PRIORITY_OVERRIDE), wfMethod);
            }
            Object writer = handles.writerFactoryMethod.invoke(null, handles.overridePriority);
            if (writer == null) return false;
            Class<?> writerClass = writer.getClass();
            Method setBoolean = handles.lastWriterClass == writerClass ? handles.lastSetBoolMethod : null;
            if (setBoolean == null) {
                setBoolean = writerClass.getMethod(setBool, String.class, boolean.class);
                setBoolean.setAccessible(true);
                handles.lastSetBoolMethod = setBoolean;
                handles.lastWriterClass = writerClass;
            }
            setBoolean.invoke(writer, flagName, value);
            return true;
        } catch (Throwable failure) {
            try { Log.w(TAG, "Hidden flag override failed for " + flagName, failure); }
            catch (Throwable ignored) {}
            return false;
        }
    }

    private static boolean isEmpty(String s) { return s == null || s.isEmpty(); }
}
