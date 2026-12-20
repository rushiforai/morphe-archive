/*
 * Rambler Bangla - Native Gboard 18.5.4 OVERRIDE flag-store helper.
 * Adapted from johninnld/nl-morphe-patches (GPL-3.0). See ATTRIBUTION.md & THIRD-PARTY-NOTICES.md.
 */
package dev.abotmaker.ramblerenhancements;

import static dev.abotmaker.ramblerenhancements.RamblerEnhancementsSettings.*;

import android.content.Context;
import android.util.Log;

import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

/** Applies curated Gboard boolean flags directly through Gboard's native {@code OVERRIDE} layer live. */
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
            loader = l;
            key = k;
            overridePriority = p;
            writerFactoryMethod = m;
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

    private static Entry e(String flag, String title, String summary, boolean def) { return new Entry(flag, title, summary, def); }

    private static final List<Entry> ENTRIES = Collections.unmodifiableList(Arrays.asList(
            e("enable_system_clipboard_direct_paste_for_quick_paste", "Quick-paste direct clipboard chip",
                    "Pastes copied text with one tap from the suggestion bar quick-paste chip.", true),
            e("enable_rambler_al_toolbar_overflow_menu", "Rambler toolbar overflow menu",
                    "Adds the secondary overflow menu button to the floating Rambler toolbar.", true),
            e("rambler_preserve_rewritten_text_on_revert", "Keep rewritten text on revert",
                    "Preserves the rewritten version when reverting from the full Rambler transcript.", true),
            e("agentic_dictation_enable_auto_parallel_retry", "Rambler automatic retry",
                    "Retries eligible transient recognition failures automatically using cached audio.", DEFAULT_AUTO_PARALLEL_RETRY),
            e("enable_jetson_in_toolbar", "Keep Rambler in native toolbar",
                    "Keeps the native Rambler voice typing entry visible in Gboard's toolbar.", true),
            e("agentic_dictation_persist_ui_on_keyboard_switch", "Persist Rambler UI across switches",
                    "Keeps the Rambler dictation session UI intact when switching keyboard layouts.", true),
            e("agentic_dictation_emoji_skintone_replacement", "Rambler emoji skin-tone replacement",
                    "Applies your preferred emoji skin tone when dictating emoji with Rambler.", true),
            e("enable_email_provider_completion", "Native email provider completion (fixed list)",
                    "Optional: enables Gboard's built-in fixed email provider strip. Off by default so personalized @mention suggestions stay clean.", false)));

    private static final List<Entry> VOICE_ENTRIES = buildVoiceEntries();

    private static final List<Entry> VOICE_TOOLBAR_ENTRIES = Collections.unmodifiableList(Arrays.asList(
            e("config_global_direct_to_dictation", "Enable Native Voice Toolbar config",
                    "Enables Gboard's native Direct-to-Dictation Voice Toolbar configuration.", DEFAULT_NATIVE_VOICE_TOOLBAR),
            e("show_direct_to_dictation_access_point", "Show Native Voice Toolbar access point",
                    "Shows Gboard's built-in Voice Toolbar entry inside the quick menu.", DEFAULT_NATIVE_VOICE_TOOLBAR),
            e("auto_collapse_keyboard_on_first_mic_tap", "Auto-collapse keyboard on first mic tap",
                    "Collapses the keyboard into the Voice Toolbar on the first tap of the mic.", DEFAULT_AUTO_COLLAPSE_ON_MIC),
            e("enable_global_direct_to_voice_toolbar", "Open directly into Voice Toolbar",
                    "Opens Gboard directly into the collapsed Voice Toolbar when focusing a text field.", DEFAULT_DIRECT_TO_VOICE_TOOLBAR)));

    private static final AtomicBoolean BOOTSTRAPPED = new AtomicBoolean(false);
    private static final AtomicBoolean V3801_POST_UNLOCK_CHECKED = new AtomicBoolean(false);

    private RamblerHiddenFlagOverrideRuntime() {}

    private static List<Entry> buildVoiceEntries() {
        List<Entry> filtered = new ArrayList<>(ENTRIES.size());
        for (Entry e : ENTRIES) {
            if (!"enable_system_clipboard_direct_paste_for_quick_paste".equals(e.flagName)
                    && !"enable_email_provider_completion".equals(e.flagName)
                    && !"agentic_dictation_enable_auto_parallel_retry".equals(e.flagName)) filtered.add(e);
        }
        return Collections.unmodifiableList(filtered);
    }

    public static List<Entry> entries() { return ENTRIES; }
    public static List<Entry> voiceToolbarEntries() { return VOICE_TOOLBAR_ENTRIES; }
    public static List<Entry> voiceEntries() { return VOICE_ENTRIES; }

    public static boolean isEnabled(Context ctx, String flagName, boolean def) { return getBool(ctx, PREF_PREFIX + flagName, def); }

    public static boolean setEnabled(Context ctx, String flagName, boolean enabled) {
        boolean saved = putBool(ctx, PREF_PREFIX + flagName, enabled);
        boolean applied = applyOverride(flagName, enabled);
        RamblerFlagRuntime.invalidateToggleCache();
        return saved || applied;
    }

    public static void applyVoiceToolbarOverrides(Context ctx) {
        if (ctx == null) return;
        boolean nativeToolbar = readNativeVoiceToolbarEnabled(ctx);
        boolean autoCollapse = nativeToolbar && readAutoCollapseOnMic(ctx);
        boolean directToToolbar = nativeToolbar && readDirectToVoiceToolbar(ctx);
        for (Entry e : VOICE_TOOLBAR_ENTRIES) {
            applyOverride(e.flagName, switch (e.flagName) {
                case "auto_collapse_keyboard_on_first_mic_tap" -> autoCollapse;
                case "enable_global_direct_to_voice_toolbar" -> directToToolbar;
                default -> nativeToolbar;
            });
        }
        RamblerFlagRuntime.invalidateToggleCache();
    }

    public static void applyAtStartupIfNeeded(Context ctx) {
        boolean applyHidden = RamblerDynamicConfig.FEATURE_HIDDEN_FLAGS || RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS;
        boolean applyVoice = RamblerDynamicConfig.FEATURE_VOICE_ORB || RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
        if ((!applyHidden && !applyVoice) || ctx == null || !BOOTSTRAPPED.compareAndSet(false, true)) return;
        if (isCredentialStorageUnlocked(ctx)) {
            runVersionMigrations(ctx);
            V3801_POST_UNLOCK_CHECKED.set(true);
        }
        if (applyHidden) {
            for (Entry e : ENTRIES) {
                applyOverride(e.flagName, switch (e.flagName) {
                    case "agentic_dictation_enable_auto_parallel_retry" -> readAutoParallelRetryEnabled(ctx);
                    case RamblerFlagRuntime.RAMBLER_PRESERVE_REWRITTEN_FLAG -> readPreserveTranscriptOnUndoEnabled(ctx);
                    default -> isEnabled(ctx, e.flagName, e.defaultEnabled);
                });
            }
        }
        if (applyVoice) applyVoiceToolbarOverrides(ctx);
    }

    public static void ensurePostUnlockMigrationIfNeeded(Context ctx) {
        if (ctx == null || V3801_POST_UNLOCK_CHECKED.get() || !isCredentialStorageUnlocked(ctx)
                || !V3801_POST_UNLOCK_CHECKED.compareAndSet(false, true)) return;
        if (runVersionMigrations(ctx)) {
            applyVoiceToolbarOverrides(ctx);
            RamblerFlagRuntime.refreshLiveFlags();
        }
    }

    private static boolean runVersionMigrations(Context ctx) {
        return migrateV3801DefaultsIfNeeded(ctx) | migrateV3901DefaultsIfNeeded(ctx) | migrateV4010DefaultsIfNeeded(ctx);
    }

    static void resetForTesting() {
        BOOTSTRAPPED.set(false);
        V3801_POST_UNLOCK_CHECKED.set(false);
        cachedOverrideHandles = null;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static boolean applyOverride(String flagName, boolean value) {
        String factory = RamblerDynamicConfig.HIDDEN_FLAG_FACTORY_CLASS, priority = RamblerDynamicConfig.HIDDEN_FLAG_PRIORITY_CLASS;
        String writerFactory = RamblerDynamicConfig.HIDDEN_FLAG_WRITER_FACTORY_METHOD, setBool = RamblerDynamicConfig.HIDDEN_FLAG_SET_BOOL_METHOD;
        if (isBlank(flagName) || isBlank(factory) || isBlank(priority) || isBlank(writerFactory) || isBlank(setBool)) return false;
        try {
            ClassLoader loader = RamblerHiddenFlagOverrideRuntime.class.getClassLoader();
            String key = factory + "|" + priority + "|" + writerFactory + "|" + setBool;
            OverrideHandles h = cachedOverrideHandles;
            if (h == null || h.loader != loader || !key.equals(h.key)) {
                Class<?> flagFactory = RamblerReflect.classOrNull(factory, loader), prioEnum = RamblerReflect.classOrNull(priority, loader);
                Method wf = flagFactory == null || prioEnum == null ? null : RamblerReflect.findMethod(flagFactory, writerFactory, prioEnum);
                if (wf == null) return false;
                cachedOverrideHandles = h = new OverrideHandles(loader, key, Enum.valueOf((Class<Enum>) prioEnum, PRIORITY_OVERRIDE), wf);
            }
            Object writer = h.writerFactoryMethod.invoke(null, h.overridePriority);
            if (writer == null) return false;
            Class<?> wc = writer.getClass();
            Method setM = h.lastWriterClass == wc ? h.lastSetBoolMethod : null;
            if (setM == null) {
                setM = RamblerReflect.findMethod(wc, setBool, String.class, boolean.class);
                if (setM == null) setM = wc.getMethod(setBool, String.class, boolean.class);
                setM.setAccessible(true);
                h.lastSetBoolMethod = setM;
                h.lastWriterClass = wc;
            }
            setM.invoke(writer, flagName, value);
            return true;
        } catch (Throwable err) {
            try { Log.w(TAG, "Hidden flag override failed for " + flagName, err); } catch (Throwable ignored) {}
            return false;
        }
    }
}
