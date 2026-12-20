package dev.jason.gboardpatches.extension.rambler;

import java.util.*;

/** Typed stock-route policy for Rambler in the formal Gboard 18.0.3 release. */
public final class GboardRamblerStockPolicy {
    public static final String SHOW_RAMBLER_DICT_SETTINGS_FLAG = "show_rambler_dict_settings",
            FILTER_RAMBLER_CONTRIBUTED_INPUT_VIEW_SESSION_FLAG = "filter_rambler_contributed_input_view_session",
            ENABLE_RAMBLER_TOOLBAR_AT_CURSOR_POSITION_FLAG = "enable_rambler_toolbar_at_cursor_position",
            ENABLE_RAMBLER_AL_TOOLBAR_FLAG = "enable_rambler_al_toolbar", ENABLE_AGENTIC_DICTATION_FLAG = "enable_agentic_dictation",
            AD_ACTIVATION_TYPE_FLAG = "ad_activation_type",
            AGENTIC_DICTATION_DEACTIVATION_DELAY_MS_FLAG = "agentic_dictation_deactivation_delay_ms";
    public static final long MIN_DEACTIVATION_DELAY_MS = 250L;
    private static final Set<String> BOOLEAN_FLAGS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            SHOW_RAMBLER_DICT_SETTINGS_FLAG, FILTER_RAMBLER_CONTRIBUTED_INPUT_VIEW_SESSION_FLAG,
            ENABLE_RAMBLER_TOOLBAR_AT_CURSOR_POSITION_FLAG, ENABLE_RAMBLER_AL_TOOLBAR_FLAG, ENABLE_AGENTIC_DICTATION_FLAG)));
    private GboardRamblerStockPolicy() {}

    public static Object maybeForceStockRouteValue(String flag, Object orig) {
        if (BOOLEAN_FLAGS.contains(flag)) return orig instanceof Boolean ? Boolean.TRUE : orig;
        if (AD_ACTIVATION_TYPE_FLAG.equals(flag)) return orig instanceof Long ? Long.valueOf(2L) : orig;
        if (AGENTIC_DICTATION_DEACTIVATION_DELAY_MS_FLAG.equals(flag) && orig instanceof Long v && v < MIN_DEACTIVATION_DELAY_MS) {
            return Long.valueOf(MIN_DEACTIVATION_DELAY_MS);
        }
        return orig;
    }

    public static boolean isTargetFlagName(String flag) {
        return BOOLEAN_FLAGS.contains(flag) || AD_ACTIVATION_TYPE_FLAG.equals(flag) || AGENTIC_DICTATION_DEACTIVATION_DELAY_MS_FLAG.equals(flag);
    }
}
