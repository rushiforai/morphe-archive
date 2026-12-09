/*
 * Rambler Bangla - Native Gboard 18.5.4 OVERRIDE flag-store helper.
 *
 * Adapted from johninnld/nl-morphe-patches (GPL-3.0) for Gboard 18.5.4's
 * native FlagFactory (`okf.g(olk.OVERRIDE)` -> `okq.e(String, boolean)`).
 * See ATTRIBUTION.md and THIRD-PARTY-NOTICES.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Applies curated Gboard 18.5.4 hidden/beta boolean flags directly through Gboard's own
 * {@code OVERRIDE} layer ({@code okf.g(olk.OVERRIDE)} -> {@code okq.e(String, boolean)}),
 * notifying Gboard's internal flag listeners live without requiring a restart.
 */
public final class RamblerHiddenFlagOverrideRuntime {
    private static final String TAG = "RamblerBangla";
    private static final String PREF_PREFIX = "pref_rambler_hidden_flag_";
    private static final String PRIORITY_OVERRIDE = "OVERRIDE";

    private static volatile OverrideHandles cachedOverrideHandles;

    private static final class OverrideHandles {
        final ClassLoader loader;
        final String factoryClassName;
        final String priorityClassName;
        final String writerFactoryMethodName;
        final String setBoolMethodName;
        final Object overridePriority;
        final Method writerFactoryMethod;
        volatile Class<?> lastWriterClass;
        volatile Method lastSetBoolMethod;

        OverrideHandles(
                ClassLoader loader,
                String factoryClassName,
                String priorityClassName,
                String writerFactoryMethodName,
                String setBoolMethodName,
                Object overridePriority,
                Method writerFactoryMethod) {
            this.loader = loader;
            this.factoryClassName = factoryClassName;
            this.priorityClassName = priorityClassName;
            this.writerFactoryMethodName = writerFactoryMethodName;
            this.setBoolMethodName = setBoolMethodName;
            this.overridePriority = overridePriority;
            this.writerFactoryMethod = writerFactoryMethod;
        }

        boolean matches(
                ClassLoader loader,
                String factoryClassName,
                String priorityClassName,
                String writerFactoryMethodName,
                String setBoolMethodName) {
            return this.loader == loader
                    && factoryClassName.equals(this.factoryClassName)
                    && priorityClassName.equals(this.priorityClassName)
                    && writerFactoryMethodName.equals(this.writerFactoryMethodName)
                    && setBoolMethodName.equals(this.setBoolMethodName);
        }
    }

    public static final class Entry {
        public final String flagName;
        public final String title;
        public final String summary;
        public final boolean defaultEnabled;

        Entry(String flagName, String title, String summary, boolean defaultEnabled) {
            this.flagName = flagName;
            this.title = title;
            this.summary = summary;
            this.defaultEnabled = defaultEnabled;
        }
    }

    private static final List<Entry> ENTRIES = Collections.unmodifiableList(Arrays.asList(
            new Entry(
                    "enable_system_clipboard_direct_paste_for_quick_paste",
                    "Quick-paste direct clipboard chip",
                    "Pastes copied text with one tap from the suggestion bar quick-paste chip.",
                    true),
            new Entry(
                    "enable_rambler_al_toolbar_overflow_menu",
                    "Rambler toolbar overflow menu",
                    "Adds the secondary overflow menu button to the floating Rambler toolbar.",
                    true),
            new Entry(
                    "rambler_preserve_rewritten_text_on_revert",
                    "Keep rewritten text on revert",
                    "Preserves the rewritten version when reverting from the full Rambler transcript.",
                    true),
            new Entry(
                    "agentic_dictation_enable_auto_parallel_retry",
                    "Rambler automatic retry",
                    "Retries eligible transient recognition failures automatically using cached audio.",
                    RamblerEnhancementsSettings.DEFAULT_AUTO_PARALLEL_RETRY),
            new Entry(
                    "enable_jetson_in_toolbar",
                    "Keep Rambler in native toolbar",
                    "Keeps the native Rambler voice typing entry visible in Gboard's toolbar.",
                    true),
            new Entry(
                    "agentic_dictation_persist_ui_on_keyboard_switch",
                    "Persist Rambler UI across switches",
                    "Keeps the Rambler dictation session UI intact when switching keyboard layouts.",
                    true),
            new Entry(
                    "agentic_dictation_emoji_skintone_replacement",
                    "Rambler emoji skin-tone replacement",
                    "Applies your preferred emoji skin tone when dictating emoji with Rambler.",
                    true),
            new Entry(
                    "enable_email_provider_completion",
                    "Native email provider completion (fixed list)",
                    "Optional: enables Gboard's built-in fixed email provider strip. Off by default so personalized @mention suggestions stay clean.",
                    false)));

    /**
     * Curated Native Gboard Voice Toolbar flags controlled from the dedicated
     * {@code Voice Orb & Toolbar} section so they never duplicate inside
     * {@link #entries()} / {@link #voiceEntries()}.
     */
    private static final List<Entry> VOICE_TOOLBAR_ENTRIES = Collections.unmodifiableList(Arrays.asList(
            new Entry(
                    "config_global_direct_to_dictation",
                    "Enable Native Voice Toolbar config",
                    "Enables Gboard's native Direct-to-Dictation Voice Toolbar configuration.",
                    RamblerEnhancementsSettings.DEFAULT_NATIVE_VOICE_TOOLBAR),
            new Entry(
                    "show_direct_to_dictation_access_point",
                    "Show Native Voice Toolbar access point",
                    "Shows Gboard's built-in Voice Toolbar entry inside the quick menu.",
                    RamblerEnhancementsSettings.DEFAULT_NATIVE_VOICE_TOOLBAR),
            new Entry(
                    "auto_collapse_keyboard_on_first_mic_tap",
                    "Auto-collapse keyboard on first mic tap",
                    "Collapses the keyboard into the Voice Toolbar on the first tap of the mic.",
                    RamblerEnhancementsSettings.DEFAULT_AUTO_COLLAPSE_ON_MIC),
            new Entry(
                    "enable_global_direct_to_voice_toolbar",
                    "Open directly into Voice Toolbar",
                    "Opens Gboard directly into the collapsed Voice Toolbar when focusing a text field.",
                    RamblerEnhancementsSettings.DEFAULT_DIRECT_TO_VOICE_TOOLBAR)));

    private static final AtomicBoolean BOOTSTRAPPED = new AtomicBoolean(false);
    private static final AtomicBoolean V3801_POST_UNLOCK_CHECKED = new AtomicBoolean(false);

    private RamblerHiddenFlagOverrideRuntime() {
    }

    public static List<Entry> entries() {
        return ENTRIES;
    }

    /**
     * Curated catalog of Native Gboard Voice Toolbar flags managed by
     * {@link RamblerEnhancementsSettings} under {@code SECTION_VOICE_ORB}.
     */
    public static List<Entry> voiceToolbarEntries() {
        return VOICE_TOOLBAR_ENTRIES;
    }

    /**
     * Voice-UI hidden flags displayed under "Rambler UI & live flags" in Dictation & reliability.
     * Excludes keyboard/clipboard flags (in Patches) and {@code agentic_dictation_enable_auto_parallel_retry}
     * (deduplicated into the single "Auto parallel retry" toggle in Session & reliability).
     */
    public static List<Entry> voiceEntries() {
        java.util.ArrayList<Entry> filtered = new java.util.ArrayList<Entry>(ENTRIES.size());
        for (Entry entry : ENTRIES) {
            if ("enable_system_clipboard_direct_paste_for_quick_paste".equals(entry.flagName)
                    || "enable_email_provider_completion".equals(entry.flagName)
                    || "agentic_dictation_enable_auto_parallel_retry".equals(entry.flagName)) {
                continue;
            }
            filtered.add(entry);
        }
        return Collections.unmodifiableList(filtered);
    }

    public static boolean isEnabled(Context context, String flagName, boolean defaultValue) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        if (prefs == null) {
            return defaultValue;
        }
        try {
            return prefs.getBoolean(PREF_PREFIX + flagName, defaultValue);
        } catch (Throwable ignored) {
            return defaultValue;
        }
    }

    public static boolean setEnabled(Context context, String flagName, boolean enabled) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        boolean saved = false;
        if (prefs != null) {
            try {
                saved = prefs.edit().putBoolean(PREF_PREFIX + flagName, enabled).commit();
            } catch (Throwable ignored) {
                saved = false;
            }
        }
        boolean applied = applyOverride(flagName, enabled);
        RamblerFlagRuntime.invalidateToggleCache();
        return saved || applied;
    }

    /** Applies the curated Native Gboard Voice Toolbar flags into Gboard's native OVERRIDE layer. */
    public static void applyVoiceToolbarOverrides(Context context) {
        if (context == null) {
            return;
        }
        boolean nativeToolbar = RamblerEnhancementsSettings.readNativeVoiceToolbarEnabled(context);
        boolean autoCollapse = nativeToolbar && RamblerEnhancementsSettings.readAutoCollapseOnMic(context);
        boolean directToToolbar = nativeToolbar && RamblerEnhancementsSettings.readDirectToVoiceToolbar(context);
        for (Entry entry : VOICE_TOOLBAR_ENTRIES) {
            boolean enabled;
            if ("auto_collapse_keyboard_on_first_mic_tap".equals(entry.flagName)) {
                enabled = autoCollapse;
            } else if ("enable_global_direct_to_voice_toolbar".equals(entry.flagName)) {
                enabled = directToToolbar;
            } else {
                enabled = nativeToolbar;
            }
            applyOverride(entry.flagName, enabled);
        }
        RamblerFlagRuntime.invalidateToggleCache();
    }

    /** Called once when Gboard initializes context; idempotent and fail-safe. */
    public static void applyAtStartupIfNeeded(Context context) {
        boolean applyHidden = RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS
                || RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS;
        boolean applyVoiceToolbar = RamblerDynamicConfig.FEATURE_VOICE_ORB
                || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
        if ((!applyHidden && !applyVoiceToolbar) || context == null) {
            return;
        }
        if (!BOOTSTRAPPED.compareAndSet(false, true)) {
            return;
        }
        if (RamblerEnhancementsSettings.isCredentialStorageUnlocked(context)) {
            RamblerEnhancementsSettings.migrateV3801DefaultsIfNeeded(context);
            RamblerEnhancementsSettings.migrateV3901DefaultsIfNeeded(context);
            RamblerEnhancementsSettings.migrateV4010DefaultsIfNeeded(context);
            V3801_POST_UNLOCK_CHECKED.set(true);
        }
        if (applyHidden) {
            for (Entry entry : ENTRIES) {
                boolean enabled;
                if ("agentic_dictation_enable_auto_parallel_retry".equals(entry.flagName)) {
                    enabled = RamblerEnhancementsSettings.readAutoParallelRetryEnabled(context);
                } else if (RamblerFlagRuntime.RAMBLER_PRESERVE_REWRITTEN_FLAG.equals(entry.flagName)) {
                    enabled = RamblerEnhancementsSettings.readPreserveTranscriptOnUndoEnabled(context);
                } else {
                    enabled = isEnabled(context, entry.flagName, entry.defaultEnabled);
                }
                applyOverride(entry.flagName, enabled);
            }
        }
        if (applyVoiceToolbar) {
            applyVoiceToolbarOverrides(context);
        }
    }

    /**
     * Completes one-time v38.0.1 / v39.0.1 / v40.1.0 upgrade migrations after the user unlocks
     * from Direct Boot (when {@link #applyAtStartupIfNeeded(Context)} originally ran while CE
     * storage was locked). O(1) atomic boolean fast-path once verified unlocked.
     */
    public static void ensurePostUnlockMigrationIfNeeded(Context context) {
        if (context == null || V3801_POST_UNLOCK_CHECKED.get()) {
            return;
        }
        if (!RamblerEnhancementsSettings.isCredentialStorageUnlocked(context)) {
            return;
        }
        if (!V3801_POST_UNLOCK_CHECKED.compareAndSet(false, true)) {
            return;
        }
        boolean migrated3801 = RamblerEnhancementsSettings.migrateV3801DefaultsIfNeeded(context);
        boolean migrated3901 = RamblerEnhancementsSettings.migrateV3901DefaultsIfNeeded(context);
        boolean migrated4010 = RamblerEnhancementsSettings.migrateV4010DefaultsIfNeeded(context);
        if (migrated3801 || migrated3901 || migrated4010) {
            applyVoiceToolbarOverrides(context);
            RamblerFlagRuntime.refreshLiveFlags();
        }
    }

    static void resetForTesting() {
        BOOTSTRAPPED.set(false);
        V3801_POST_UNLOCK_CHECKED.set(false);
        cachedOverrideHandles = null;
    }

    /** Writes a boolean flag directly into Gboard's dynamically resolved native OVERRIDE layer. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static boolean applyOverride(String flagName, boolean value) {
        if (flagName == null || flagName.isEmpty()) {
            return false;
        }
        String factoryClassName = RamblerDynamicConfig.HIDDEN_FLAG_FACTORY_CLASS;
        String priorityClassName = RamblerDynamicConfig.HIDDEN_FLAG_PRIORITY_CLASS;
        String writerFactoryMethodName = RamblerDynamicConfig.HIDDEN_FLAG_WRITER_FACTORY_METHOD;
        String setBoolMethodName = RamblerDynamicConfig.HIDDEN_FLAG_SET_BOOL_METHOD;
        if (factoryClassName == null || factoryClassName.isEmpty()
                || priorityClassName == null || priorityClassName.isEmpty()
                || writerFactoryMethodName == null || writerFactoryMethodName.isEmpty()
                || setBoolMethodName == null || setBoolMethodName.isEmpty()) {
            return false;
        }
        try {
            ClassLoader loader = RamblerHiddenFlagOverrideRuntime.class.getClassLoader();
            OverrideHandles handles = cachedOverrideHandles;
            if (handles == null || !handles.matches(
                    loader,
                    factoryClassName,
                    priorityClassName,
                    writerFactoryMethodName,
                    setBoolMethodName)) {
                Class<?> flagFactory = Class.forName(factoryClassName, false, loader);
                Class<?> priorityEnum = Class.forName(priorityClassName, false, loader);
                Object overridePriority = Enum.valueOf((Class<Enum>) priorityEnum, PRIORITY_OVERRIDE);
                Method writerFactory =
                        flagFactory.getDeclaredMethod(writerFactoryMethodName, priorityEnum);
                writerFactory.setAccessible(true);
                handles = new OverrideHandles(
                        loader,
                        factoryClassName,
                        priorityClassName,
                        writerFactoryMethodName,
                        setBoolMethodName,
                        overridePriority,
                        writerFactory);
                cachedOverrideHandles = handles;
            }
            Object writer = handles.writerFactoryMethod.invoke(null, handles.overridePriority);
            if (writer == null) {
                return false;
            }
            Class<?> writerClass = writer.getClass();
            Method setBoolean = handles.lastWriterClass == writerClass
                    ? handles.lastSetBoolMethod
                    : null;
            if (setBoolean == null) {
                setBoolean = writerClass.getMethod(setBoolMethodName, String.class, boolean.class);
                setBoolean.setAccessible(true);
                handles.lastSetBoolMethod = setBoolean;
                handles.lastWriterClass = writerClass;
            }
            setBoolean.invoke(writer, flagName, value);
            return true;
        } catch (Throwable failure) {
            try {
                Log.w(TAG, "Hidden flag override failed for " + flagName, failure);
            } catch (Throwable ignored) {
                // Never disrupt Gboard.
            }
            return false;
        }
    }
}
