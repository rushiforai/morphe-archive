package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;

import java.util.Set;

/**
 * Turns on Rambler and AI Rewrite in Gboard itself when GboardWu is not there to do it.
 *
 * <p>On our own, a new install starts with everything on. Someone who already had this keyboard
 * keeps what they had and sees the "Rambler is off" card instead, unless they have used Rambler
 * here before. With GboardWu, another pack or a root install, nothing here changes a flag until
 * the user taps "Turn on" on that card, and then only the ones Rambler itself needs.</p>
 *
 * <p>Someone can also add just a few GboardWu patches, without its "Package Rename". Then these
 * patches set the app name and ID, and fill in for the GboardWu patches that were not picked:
 * Rambler without "Advanced Voice Typing" and AI Rewrite without "AI Writing Tools".</p>
 */
final class RamblerBaseFeatures {
    static final String PACK_GBOARDWU = "gboardwu";
    static final String PACK_STANDALONE = "standalone";

    /** Gboard's own switch between Standard and Rambler voice typing. */
    static final String GBOARD_VOICE_CHOICE_KEY = "enable_jetson";
    static final String PREF_KEY_TURNED_ON = "rambler_enh_base_turned_on";
    static final String PREF_KEY_WELCOME_DONE = "rambler_enh_welcome_done";
    static final String PREF_KEY_OFF_CARD_HIDDEN = "rambler_enh_off_card_hidden";

    private static final String GBOARDWU_OFFICIAL_CHOICE_CLASS =
            "dev.jason.gboardpatches.extension.rambler.GboardRamblerOfficialSelectionRuntime";

    /** Written by "App Name & ID" when GboardWu is there without its "Package Rename". */
    static final String META_FILLS_IN = "dev.abotmaker.ramblerenhancements.fills_in_for_gboardwu";
    /** GboardWu leaves one of these for every patch that was picked. */
    static final String META_GBOARDWU_VOICE =
            "dev.jason.gboardpatches.feature.advanced_voice_typing";
    static final String META_GBOARDWU_REWRITE = "dev.jason.gboardpatches.feature.ai_writing_tools";
    private static final int FILLS_IN_VOICE = 1;
    private static final int FILLS_IN_REWRITE = 2;
    private static final int FILLS_IN_UNKNOWN = -1;

    enum StartCard { NONE, RAMBLER_OFF, WELCOME }

    static final String AGENTIC_DICTATION_FLAG = "enable_agentic_dictation";
    private static final String PREF_FILE = "rambler_enhancements_base";
    private static final long RAMBLER_ACTIVATION_TYPE = 2L;
    /** Rotating the phone closes and reopens the keyboard about 150 ms apart. */
    private static final long MIN_DEACTIVATION_DELAY_MS = 250L;
    private static final long GBOARD_SERVER_BACKEND = 1L;
    private static final int REWRITE_HANDLER_NONE = 1;
    private static final int REWRITE_HANDLER_SERVER = 2;

    private static final Set<String> RAMBLER_ON = Set.of(
            AGENTIC_DICTATION_FLAG,
            "enable_rambler_toolbar_at_cursor_position",
            "enable_rambler_al_toolbar",
            "filter_rambler_contributed_input_view_session");
    private static final Set<String> DICTIONARY_ON = Set.of(
            "enable_rambler_voice_correction_list_setting",
            "enable_rambler_voice_correction_list_import_export",
            "show_personal_dict_biasing_settings_toggle");
    private static final Set<String> REWRITE_ON = Set.of(
            "config_proofread",
            "writing_helper",
            "writing_helper_on_selected_text",
            "writing_helper_enable_text_stylization_internal",
            "writing_tools",
            "enable_writing_tools_cooperative_mode",
            "enable_writing_tools_for_minors");
    /** On-device models are only downloaded for phones Google picked. */
    private static final Set<String> REWRITE_OFF = Set.of(
            "writing_tools_enable_hybrid",
            "enable_on_device_proofread");
    private static final Set<String> REWRITE_LANGUAGES = Set.of(
            "writing_helper_supported_language_tags",
            "llm_pc_supported_language_tags");
    /** Gboard's built-in defaults name server settings that Google has removed. */
    private static final Set<String> REWRITE_MODELS = Set.of(
            "writing_helper_model_version",
            "writing_helper_voice_input_model_version",
            "writing_helper_text_stylization_model_version");
    private static final String REWRITE_SERVER_MODEL = "202504090000_writing_tools_config";
    private static final String ACTIVATION_TYPE_FLAG = "ad_activation_type";
    private static final String DEACTIVATION_DELAY_FLAG = "agentic_dictation_deactivation_delay_ms";
    private static final String REWRITE_BACKEND_FLAG = "writing_tools_v2_backend_type";

    private static volatile boolean knownTurnedOn;
    private static volatile int fillsIn = FILLS_IN_UNKNOWN;
    static Boolean gboardWuUsesGboardsChoiceForTesting;

    private RamblerBaseFeatures() {
    }

    static void clearForTesting() {
        knownTurnedOn = false;
        fillsIn = FILLS_IN_UNKNOWN;
        gboardWuUsesGboardsChoiceForTesting = null;
    }

    static boolean hasGboardWu() {
        return PACK_GBOARDWU.equals(RamblerDynamicConfig.BASE_PACK);
    }

    static boolean isStandalone() {
        return PACK_STANDALONE.equals(RamblerDynamicConfig.BASE_PACK);
    }

    /** Whether Rambler is ours to turn on: GboardWu is not there, or its voice patch is not. */
    static boolean leadsVoice(Context context) {
        return isStandalone() || hasGboardWu() && (fillsIn(context) & FILLS_IN_VOICE) != 0;
    }

    /** The same for AI Rewrite. */
    static boolean leadsRewrite(Context context) {
        return isStandalone() || hasGboardWu() && (fillsIn(context) & FILLS_IN_REWRITE) != 0;
    }

    private static int fillsIn(Context context) {
        int known = fillsIn;
        if (known != FILLS_IN_UNKNOWN) {
            return known;
        }
        if (context == null) {
            return 0;
        }
        try {
            Bundle marks = context.getPackageManager().getApplicationInfo(
                    context.getPackageName(), PackageManager.GET_META_DATA).metaData;
            known = 0;
            if (marks != null && marks.containsKey(META_FILLS_IN)) {
                known |= marks.containsKey(META_GBOARDWU_VOICE) ? 0 : FILLS_IN_VOICE;
                known |= marks.containsKey(META_GBOARDWU_REWRITE) ? 0 : FILLS_IN_REWRITE;
            }
            fillsIn = known;
            return known;
        } catch (Throwable unavailable) {
            return 0;
        }
    }

    static boolean isBaseFlag(Context context, String flagName) {
        if (RAMBLER_ON.contains(flagName)
                || ACTIVATION_TYPE_FLAG.equals(flagName)
                || DEACTIVATION_DELAY_FLAG.equals(flagName)) {
            return true;
        }
        // The rest is another pack's business, for example which AI service GboardWu was told to use.
        return RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY
                        && DICTIONARY_ON.contains(flagName) && leadsVoice(context)
                || RamblerDynamicConfig.FEATURE_WRITING_TOOLS
                        && isRewriteFlag(flagName) && leadsRewrite(context);
    }

    private static boolean isRewriteFlag(String flagName) {
        return REWRITE_ON.contains(flagName)
                || REWRITE_OFF.contains(flagName)
                || REWRITE_LANGUAGES.contains(flagName)
                || REWRITE_MODELS.contains(flagName)
                || REWRITE_BACKEND_FLAG.equals(flagName);
    }

    /** The value of a base flag while Rambler and AI Rewrite are turned on. */
    static Object unlockedValue(String flagName, Object value) {
        if (value instanceof Boolean) {
            return Boolean.valueOf(!REWRITE_OFF.contains(flagName));
        }
        if (value instanceof Long number) {
            return switch (flagName) {
                case ACTIVATION_TYPE_FLAG -> RAMBLER_ACTIVATION_TYPE;
                case REWRITE_BACKEND_FLAG -> GBOARD_SERVER_BACKEND;
                case DEACTIVATION_DELAY_FLAG -> Math.max(number, MIN_DEACTIVATION_DELAY_MS);
                default -> number;
            };
        }
        if (value instanceof String) {
            if (REWRITE_LANGUAGES.contains(flagName)) {
                return "*";
            }
            if (REWRITE_MODELS.contains(flagName)) {
                return REWRITE_SERVER_MODEL;
            }
        }
        return value;
    }

    static int rewriteHandler(int handler) {
        return handler == REWRITE_HANDLER_NONE ? REWRITE_HANDLER_SERVER : handler;
    }

    static boolean shouldUnlock(Context context, String flagName) {
        return isRewriteFlag(flagName) ? shouldUnlockRewrite(context) : shouldUnlockVoice(context);
    }

    static boolean shouldUnlockVoice(Context context) {
        if (!isTurnedOn(context)) {
            return false;
        }
        // GboardWu needs these flags off while its own voice typing is the selected one.
        return !hasGboardWu() || leadsVoice(context) || readVoiceChoice(context);
    }

    static boolean shouldUnlockRewrite(Context context) {
        return leadsRewrite(context) && isTurnedOn(context);
    }

    private static boolean isTurnedOn(Context context) {
        if (knownTurnedOn) {
            return true;
        }
        SharedPreferences preferences = preferencesOrNull(context);
        if (preferences == null) {
            return false;
        }
        boolean on = preferences.getBoolean(PREF_KEY_TURNED_ON, false);
        if (!on && startsTurnedOn(leadsVoice(context) || leadsRewrite(context),
                isFreshInstall(context), hasUsedRambler(context))) {
            // Remembered, because the first update makes a new install look like an old one.
            preferences.edit().putBoolean(PREF_KEY_TURNED_ON, true).apply();
            on = true;
        }
        knownTurnedOn = on;
        return on;
    }

    /** Kept outside the locked storage, so Rambler is also there before the first unlock. */
    private static SharedPreferences preferencesOrNull(Context context) {
        if (context == null) {
            return null;
        }
        try {
            return context.createDeviceProtectedStorageContext()
                    .getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
        } catch (Throwable unavailable) {
            return null;
        }
    }

    static boolean startsTurnedOn(boolean leads, boolean freshInstall, boolean hasUsedRambler) {
        return leads && (freshInstall || hasUsedRambler);
    }

    private static boolean isFreshInstall(Context context) {
        try {
            PackageInfo info = context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0);
            return info.firstInstallTime == info.lastUpdateTime;
        } catch (Throwable unavailable) {
            return false;
        }
    }

    private static boolean hasUsedRambler(Context context) {
        try {
            return readVoiceChoice(context)
                    || RamblerDictationStats.readSnapshot(context).totalSessions > 0;
        } catch (Throwable unavailable) {
            return false;
        }
    }

    static boolean readVoiceChoice(Context context) {
        Boolean choice = RamblerEnhancementsSettings.readGboardBooleanOrNull(
                context, GBOARD_VOICE_CHOICE_KEY);
        return Boolean.TRUE.equals(choice);
    }

    /** Whether talking to the keyboard uses Rambler right now. Null when that can't be told. */
    static Boolean isRamblerOn(Context context) {
        Boolean choice = RamblerEnhancementsSettings.readGboardBooleanOrNull(
                context, GBOARD_VOICE_CHOICE_KEY);
        boolean leads = leadsVoice(context);
        if (!leads && hasGboardWu() && !usesGboardsOwnChoice()) {
            return null;
        }
        if (Boolean.FALSE.equals(choice)) {
            return false;
        }
        if (leads) {
            // Gboard selects Rambler by itself the first time the keyboard opens.
            return isTurnedOn(context);
        }
        Boolean available = RamblerFlagRuntime.readBooleanFlag(AGENTIC_DICTATION_FLAG);
        // GboardWu stops Gboard from selecting Rambler by itself.
        return available == null ? null : available && (choice != null || !hasGboardWu());
    }

    /** GboardWu for Gboard 18.5 and older has its own voice typing menu instead. */
    private static boolean usesGboardsOwnChoice() {
        if (gboardWuUsesGboardsChoiceForTesting != null) {
            return gboardWuUsesGboardsChoiceForTesting;
        }
        try {
            Class.forName(GBOARDWU_OFFICIAL_CHOICE_CLASS, false,
                    RamblerBaseFeatures.class.getClassLoader());
            return true;
        } catch (Throwable missing) {
            return false;
        }
    }

    /** The card on top of the settings: one next step for someone who has not dictated yet. */
    static StartCard startCard(Context context) {
        SharedPreferences preferences = preferencesOrNull(context);
        if (preferences == null) {
            return StartCard.NONE;
        }
        return startCard(
                isRamblerOn(context),
                RamblerDictationStats.readSnapshot(context).totalSessions > 0,
                isFreshInstall(context),
                preferences.getBoolean(PREF_KEY_OFF_CARD_HIDDEN, false),
                preferences.getBoolean(PREF_KEY_WELCOME_DONE, false));
    }

    static StartCard startCard(
            Boolean ramblerOn,
            boolean hasDictated,
            boolean freshInstall,
            boolean offCardHidden,
            boolean welcomeDone) {
        if (ramblerOn == null || hasDictated) {
            return StartCard.NONE;
        }
        if (!ramblerOn) {
            return offCardHidden ? StartCard.NONE : StartCard.RAMBLER_OFF;
        }
        return freshInstall && !welcomeDone ? StartCard.WELCOME : StartCard.NONE;
    }

    static void hideStartCard(Context context, StartCard card) {
        SharedPreferences preferences = preferencesOrNull(context);
        if (preferences != null && card != StartCard.NONE) {
            preferences.edit()
                    .putBoolean(card == StartCard.WELCOME
                            ? PREF_KEY_WELCOME_DONE
                            : PREF_KEY_OFF_CARD_HIDDEN, true)
                    .apply();
        }
    }

    /** Selects Rambler in Gboard. The keyboard has to restart before it is really used. */
    static boolean turnOn(Context context) {
        SharedPreferences preferences = preferencesOrNull(context);
        if (preferences == null
                || !preferences.edit().putBoolean(PREF_KEY_TURNED_ON, true).commit()) {
            return false;
        }
        knownTurnedOn = true;
        return RamblerEnhancementsSettings.writeGboardVoiceChoice(context, true);
    }
}
