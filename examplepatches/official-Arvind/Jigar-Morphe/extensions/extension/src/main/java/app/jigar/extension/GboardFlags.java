/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */

package app.jigar.extension;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The values Gboard asks Google for, answered on the phone.
 *
 * Gboard ships every feature behind a Phenotype flag: a name and the value compiled into the app, which Google
 * replaces from its servers for the build it signed. A patched copy never gets that replacement, so the features
 * stay at their compiled default. This class is called from the flag value getter with the flag object, reads the
 * flag's own name, and answers with Jigar's value for the flags listed below. Anything not listed, and any switch
 * that is off, gets null and the original code runs untouched.
 */
public final class GboardFlags {
    private GboardFlags() {
    }

    private static final Map<String, Object> VALUES = new HashMap<String, Object>();
    private static final Map<String, Set<String>> GROUPS = new HashMap<String, Set<String>>();
    private static final Set<String> OFF_BY_DEFAULT = new HashSet<String>();

    private static void group(String key, String... names) {
        Set<String> set = new HashSet<String>();
        for (String name : names) set.add(name);
        GROUPS.put(key, set);
        for (String name : names) if (!VALUES.containsKey(name)) VALUES.put(name, Boolean.TRUE);
    }

    private static void value(String name, Object value) {
        VALUES.put(name, value);
    }

    /** The flags a Pixel gets from Google, by the name Gboard uses for each. */
    static {
        // Pixel features: grammar, Scan Text, Writing Tools, Rambler.
        group("gboard_features",
                "enable_grammar_checker", "enable_ocr", "config_ocr", "enable_camera_permission_overlay",
                "writing_tools", "enable_writing_tools_v2", "enable_writing_tools_v2_on_toolbar",
                "enable_writing_tools_voice_commands", "enable_writing_tools_replace_button",
                "writing_tools_replace_button", "writing_tools_suggest_style", "writing_tools_context_opt_in",
                "writing_tools_enable_stable_entrance", "writing_tools_enable_streaming_ui",
                "writing_tools_enable_hybrid", "writing_tools_v2_show_predefined_prompts",
                "writing_tools_v2_enable_suggested_instructions",
                "writing_tools_v2_display_instruction_suggestions_in_zero_state",
                "writing_tools_v2_allow_empty_user_instruction",
                "writing_helper", "writing_helper_on_selected_text", "config_proofread",
                "enable_writing_tools_cooperative_mode", "enable_writing_tools_for_minors",
                "enable_writing_tools_my_style", "enable_writing_tools_my_style_plus",
                "enable_writing_tools_v2_tutorial_prompts", "proofread_supported_apps",
                "writing_helper_supported_language_tags", "llm_pc_supported_language_tags",
                "enable_nga", "enable_advanced_features_in_consolidated_sd_stack",
                "enable_dictation_feature_split_install", "handle_fallback_inside_sd_stack",
                "enable_soda_longform_experiment", "enable_rambler_al_toolbar",
                "enable_rambler_toolbar_at_cursor_position", "enable_agentic_dictation",
                "agentic_dictation_enable_custom_instruction", "enable_jetson_in_toolbar", "ad_activation_type",
                "show_rambler_dict_settings", "filter_rambler_contributed_input_view_session",
                "writing_helper_enable_text_stylization_internal", "enable_nga_lab_modeless_smartedit", "enable_undo", "undo_enable_chunk_fusion",
                "enable_spellchecker_chips_ui", "enable_spell_checker_extension",
                // Writing Tools on any keyboard: the access point in the strip and the spell-check chip, every app.
                "writing_helper_chip_in_spellchecker", "writing_helper_enable_partial_selection_on_long_input");
        // Rambler's own gate (agentic dictation) asks for activation type 2; Gboard ships 1.
        value("ad_activation_type", Long.valueOf(2L));
        // 1 = Gboard's own server, the backend that works without a Pixel's on-device model.
        value("writing_tools_v2_backend_type", Long.valueOf(1L));
        value("proofread_supported_apps", "*");
        value("writing_helper_supported_language_tags", "*");
        value("llm_pc_supported_language_tags", "*");
        value("writing_helper_model_version", "202408051448_prod_sd_config");
        value("writing_helper_text_stylization_model_version", "202504090000_writing_tools_config");
        value("writing_helper_voice_input_model_version", "202406101250_prod_sd_config");

        // Pixel look: rounded keys, the Google Sans type face, bigger emoji.
        group("gboard_look", "belka_rounded_keyboard", "belka_ui", "belka_background", "more_pill_keys",
                "enable_rounded_key_by_default", "google_sans_flex", "platform_google_sans_flex",
                "gm3_expressive", "enable_emoji_frequent_recent_switch_option",
                "higher_ranked_emoji_candidates_at_end", "retain_emoji_shortcut_candidates_on_selection");


        // Clipboard: keep more clips, for longer.
        group("gboard_clipboard", "enable_extended_clipboard_history");

        // Optional QoL switches (off by default so stock behavior is untouched unless toggled on).
        value("enable_proactive_suggestions", Boolean.FALSE);
        value("show_proactive_suggestions", Boolean.FALSE);
        value("enable_inline_suggestions_tooltip", Boolean.FALSE);
        GROUPS.put("gboard_hide_proactive", new HashSet<String>(java.util.Arrays.asList(
                "enable_proactive_suggestions", "show_proactive_suggestions", "enable_inline_suggestions_tooltip")));
        OFF_BY_DEFAULT.add("gboard_hide_proactive");

        group("gboard_clipboard_search", "enable_clipboard_search");
        OFF_BY_DEFAULT.add("gboard_clipboard_search");

        group("gboard_dev_options", "enable_developer_options", "enable_debug_settings");
        OFF_BY_DEFAULT.add("gboard_dev_options");
    }

    /** Set by the settings screen when a switch changes, so a flip takes effect without a restart. */
    private static final Set<String> LOGGED = java.util.Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());
    private static final Map<String, Boolean> SWITCHES = new ConcurrentHashMap<String, Boolean>();
    private static final Map<Class<?>, Method> NAME_METHODS = new ConcurrentHashMap<Class<?>, Method>();

    public static void switchSet(String key, boolean on) {
        SWITCHES.put(key, Boolean.valueOf(on));
    }

    public static Boolean switchValue(String key) {
        return SWITCHES.get(key);
    }

    /** Called from the flag value getter: Jigar's value when one of the switches applies, null to keep Gboard's. */
    public static Object override(Object flag) {
        try {
            if (flag == null) return null;
            String name = nameOf(flag.getClass(), flag);
            if (name == null) return null;
            if (!VALUES.containsKey(name)) return null;
            for (Map.Entry<String, Set<String>> group : GROUPS.entrySet()) {
                if (!group.getValue().contains(name)) continue;
                Boolean on = SWITCHES.get(group.getKey());
                if (on == null) on = JigarSwitches.imo(group.getKey(), !OFF_BY_DEFAULT.contains(group.getKey()));
                if (!on.booleanValue()) return null;
            }
            Object value = VALUES.get(name);
            // One line per flag, the first time Gboard reads it, so a diagnostic report shows which features asked.
            if (LOGGED.add(name)) JigarLog.debug("gboard flag " + name + " = " + value);
            return value;
        } catch (Throwable error) {
            JigarLog.error(null, "Gboard flag override failed", error);
            return null;
        }
    }

    /** The flag object holds its own name; the getter for it is public and keeps its name under R8. */
    private static String nameOf(Class<?> type, Object flag) throws Exception {
        Method getter = NAME_METHODS.get(type);
        if (getter == null) {
            getter = type.getMethod("h");
            NAME_METHODS.put(type, getter);
        }
        Object name = getter.invoke(flag);
        return name instanceof String ? (String) name : null;
    }
}
