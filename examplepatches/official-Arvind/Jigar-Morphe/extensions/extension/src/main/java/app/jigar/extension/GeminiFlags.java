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

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Unlocks Gemini web, region-gated, media-generation, and mode-picker capabilities on Android.
 *
 * Gemini checks every feature through its central capability table (196 enum entries) and a local
 * device gate for media generation. Each enum entry is matched by its stable proto name so the
 * patch keeps working across obfuscated AGSA builds.
 */
public final class GeminiFlags {
    public static final String GROUP_WEB = "gemini_web_tools";
    public static final String GROUP_REGION = "gemini_region_unlock";
    public static final String GROUP_MEDIA = "gemini_media_gen";
    public static final String GROUP_MODE_PICKER = "gemini_mode_picker";
    public static final String GROUP_CLEAN = "gemini_ui_clean";
    public static final String GROUP_THINKING = "gemini_thinking_levels";

    /** Return value meaning "do not override; let Gemini's own server value run". */
    public static final int PASS_THROUGH = -1;
    /** Gemini's internal capability state constants (mapped from enum ordinal 0 -> 4, 1 -> 2). */
    public static final int STATE_ENABLED = 4;
    public static final int STATE_DISABLED = 2;

    private static final Map<String, String> ENABLE_GROUP = new HashMap<String, String>();
    private static final Map<String, String> DISABLE_GROUP = new HashMap<String, String>();
    private static final Map<String, Boolean> SWITCHES = new ConcurrentHashMap<String, Boolean>();
    private static final Set<String> LOGGED = Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());
    private static final Set<String> OFF_BY_DEFAULT = new HashSet<String>();

    private static void enableGroup(String group, String... names) {
        for (String name : names) {
            ENABLE_GROUP.put(name, group);
        }
    }

    private static void disableGroup(String group, String... names) {
        for (String name : names) {
            DISABLE_GROUP.put(name, group);
        }
    }

    static {
        enableGroup(GROUP_WEB,
                "USE_CANVAS_CREATE",
                "CAN_SEE_CANVAS_CREATE",
                "DEEP_RESEARCH_AS_A_TOOL",
                "DEEP_RESEARCH_SOURCES_INPUT_COMPANION",
                "DEEP_RESEARCH_DEPTH_INPUT_COMPANION",
                "DEEP_RESEARCH_FILES_INPUT_COMPANION",
                "CAN_SEE_DEEP_RESEARCH_SOURCE_USER_FILES",
                "CAN_SEE_DEEP_RESEARCH_LIVE_TILE_ON_STUDENTS_PAGE",
                "CAN_SEE_DEEP_ZOOM_TILE_ON_STUDENTS_PAGE",
                "STORYBOOK",
                "STRUCTURED_THINKING_AS_A_TOOL",
                "LEARNING_MODE_AS_A_TOOL",
                "LEARNING_MODE_INPUT_COMPANION",
                "LEARNING_FILES_INPUT_COMPANION",
                "STUDY_NOTEBOOK_COMPANION",
                "PRACTICE_TEST_COMPANION",
                "CAN_SEE_STUDENT_DESTINATION_PAGE",
                "CAN_SEE_STUDENT_FLASHCARD_TILE",
                "CAN_SEE_STUDENT_GUIDED_LEARNING_TILE",
                "CAN_SEE_STUDENT_ONBOARDING_TILE",
                "CAN_SEE_STUDENT_QUIZ_TILE",
                "CAN_USE_SCHEDULED_ACTIONS",
                "CAN_USE_PROJECTS",
                "CAN_USE_SUPERPROJECTS",
                "CAN_USE_COLLECTIONS",
                "CAN_SHARE_COLLECTIONS",
                "CAN_USE_QUEUED_MESSAGES",
                "CAN_USE_CHAT_SUMMARY",
                "TEMP_CHAT_SUPPORTED",
                "CAN_USE_KEEP",
                "ENABLE_CODE_GENERATED_IMAGE_ACTIONS",
                "AGENT_MODE_AS_A_TOOL",
                "CAN_ACCESS_REMY",
                "CAN_ACCESS_AND_USE_REMY",
                "CAN_ACCESS_JANUS_COWORK",
                "CAN_ACCESS_JANUS_VIBE_MODE",
                "CAN_USE_JANUS_COMPUTER_USE",
                "CAN_USE_MY_COMPUTER",
                "CAN_USE_DOSSIER",
                "IMMERSIVE_VIEW_AGENT_INPUT_COMPANION",
                "MULTI_SELECT_PLACE_ATTACHMENT",
                "MULTI_SELECT_SHOPPING_ATTACHMENT",
                "CAN_USE_REMEMBER_THIS_ENTRYPOINTS",
                "SEE_APPS_SETTINGS_MENU_OPTION",
                "FILE_UPLOAD",
                "BASIC_FILE_UPLOAD",
                "IMAGE_UPLOAD",
                "VIDEO_UPLOAD",
                "MAP_ATTACHMENT_UPLOAD",
                "ACCESS_DRIVE",
                "WORKSPACE_EXTENSIONS",
                "FIRST_PARTY_EXTENSIONS",
                "THIRD_PARTY_EXTENSIONS",
                "ACTION_EXTENSIONS",
                "GOOGLE_SEARCH_AS_A_TOOL",
                "DEVICE_ASSISTANCE_AS_A_TOOL",
                "ENABLE_ON_DEVICE_TEMPLATE_SUGGESTIONS",
                "CAN_USE_TIER2_QUOTA",
                "CAN_USE_OVERAGE_CREDITS"
        );

        enableGroup(GROUP_REGION,
                "CAN_USE_PERSONAL_CONTEXT",
                "CAN_ENABLE_PERSONAL_CONTEXT",
                "CAN_ENABLE_PERSONAL_CONTEXT_FIRST_PARTY",
                "PERSONALIZATION_AS_A_TOOL",
                "CAN_USE_MEMORY_PAGE",
                "SAVED_INFO",
                "CAN_SEE_MEMORY_IMPORT",
                "CAN_SEE_LLM_HISTORY_IMPORT",
                "CAN_SEE_NOTEBOOKLM_IMPORT",
                "CAN_USE_GEMINI_NOTEBOOKS",
                "CAN_USE_GEMINI_NOTEBOOKS_AFTER_OPT_IN",
                "USE_GEMS",
                "CAN_EDIT_GEMS",
                "CAN_USE_SKILLS",
                "CAN_SEE_MIGRATED_GEMS_AS_SKILLS",
                "LIVE_MODE",
                "LIVE_MODE_SCREEN_SHARE",
                "LIVE_MODE_VIDEO_INPUT",
                "CAN_SEE_S2ST",
                "CAN_SEE_FLOATY_MEDIA_TRANSLATION",
                "CAN_ACCESS_LIVE_AGENT",
                "CAN_SEE_LIKENESS",
                "CAN_USE_LIKENESS",
                "CAN_SHARE_LIKENESS",
                "CAN_SEE_YOUR_DAY_ENTRYPOINT",
                "ENABLE_YOUR_DAY_USER_PREFERENCE",
                "ENABLE_YOUR_DAY_ELIGIBILITY",
                "CAN_SEE_ACTIVITY_CENTER",
                "CAN_SEE_ACTIVITY_CENTER_ANDROID",
                "CAN_SEE_USAGE_LIMITS",
                "CAN_SEE_IMAGES_TAB",
                "CAN_SEE_WATERMARK_SETTINGS",
                "AURA_SETTINGS_INPUT_COMPANION",
                "BESPOKE_AS_A_TOOL",
                "CAN_CHANGE_SAFE_MODE"
        );

        disableGroup(GROUP_REGION,
                "RESTRICT_IMAGE_UPLOAD",
                "RESTRICT_VIDEO_UPLOAD",
                "RESTRICT_NON_IMAGE_UPLOAD",
                "IS_PERSONAL_CONTEXT_PHOTOS_LOCATION_RESTRICTED",
                "IS_PERSONAL_CONTEXT_PAST_CHAT_DEFAULT_DISABLED",
                "IS_SUBJECT_TO_ADDITIONAL_CONSENT_FOR_GEMINI_PERSONAL_CONTEXT",
                "IS_USER_IN_PCONTEXT_HOLDBACK_GROUP",
                "IS_GEMS_RETIRED_FOR_USER",
                "SHOULD_SEE_AGE_MISMATCH_BANNER",
                "SHOULD_SEE_AGE_MISMATCH_DIALOG"
        );

        enableGroup(GROUP_MEDIA,
                "IMAGE_GENERATION_AS_TOOL",
                "IMAGE_GENERATION_GALLERY_INPUT_COMPANION",
                "IMAGE_GENERATION_SELFIE_INPUT_COMPANION",
                "IMAGE_GENERATION_STYLES_INPUT_COMPANION",
                "IMAGE_GENERATION_CYPRESS_MODE_INPUT_COMPANION",
                "IMAGE_GENERATION_SETTINGS_INPUT_COMPANION",
                "CAN_SEE_IMAGE_GENERATION_TEMPLATE_GALLERY",
                "ENABLE_IMAGE_GEN_LUMA_VEIL_LOADER",
                "ENABLE_REMY_MEDIA_GEN_TOOL_CHIPS",
                "VIDEO_GENERATION_AS_TOOL",
                "VIDEO_GENERATION_TEMPLATES_INPUT_COMPANION",
                "VIDEO_GENERATION_CYPRESS_MODE_INPUT_COMPANION",
                "CAN_ACCESS_VIDEO_TRIMMER",
                "MUSIC_GENERATION_AS_TOOL",
                "MUSIC_GENERATION_TRACKS_INPUT_COMPANION",
                "MUSIC_GENERATION_SETTINGS_INPUT_COMPANION",
                "PODCAST_AS_TOOL",
                "AUDIO_OVERVIEW",
                "IMMERSIVE_STUDIO_EDIT_AS_TOOL",
                "CAN_USE_SKETCHY_EDIT"
        );

        enableGroup(GROUP_MODE_PICKER,
                "CAN_SEE_PICKER_BEHAVIOR_V1",
                "SHOW_MODE_PICKER_IN_INPUT_FOR_MOBILE",
                "SHOW_MODE_PICKER_IN_HEADER_FOR_MOBILE",
                "CAN_SEE_MODE_SELECTION_BEHAVIOR_V1"
        );

        disableGroup(GROUP_CLEAN,
                "G1_ADVANCED_UPSELL",
                "UPGRADE_TO_TIER2_SUBSCRIPTION",
                "SEE_GAA_DISCLOSURE_CARD",
                "CAN_SEE_PICKER_BEHAVIOR_V1_BANNER",
                "CAN_SEE_MODE_SELECTION_BEHAVIOR_V1_BANNER",
                "ENABLE_SUPERPROJECTS_EEA_DISCLAIMER",
                "VIDEO_GENERATION_UPSELL",
                "SEE_WORKSPACE_BUSINESS_UPSELL",
                "SEE_WORKSPACE_BUSINESS_UPGRADE",
                "SEE_WORKSPACE_BUSINESS_NATIVE_UPGRADE",
                "CAN_SEE_GEMS_DEPRECATION_BANNER_CONSUMER",
                "CAN_SEE_GEMS_DEPRECATION_BANNER_EDUCATION",
                "CAN_SEE_GEMS_DEPRECATION_BANNER_ENTERPRISE",
                "CAN_SEE_GEMS_DEPRECATION_BANNER_U18",
                "CAN_SEE_STUDENT_PROMO_TILE",
                "CAN_SEE_STUDENT_ZEROSTATE_BANNER",
                "CAN_SEE_SAFETY_NOTIFICATION_BANNER"
        );
    }

    private GeminiFlags() {
    }

    public static void switchSet(String key, boolean on) {
        SWITCHES.put(key, Boolean.valueOf(on));
    }

    public static boolean isGroupEnabled(String group) {
        Boolean cached = SWITCHES.get(group);
        if (cached != null) return cached.booleanValue();
        try {
            boolean def = !OFF_BY_DEFAULT.contains(group);
            return JigarSwitches.imo(group, def);
        } catch (Throwable error) {
            JigarLog.note("gemini flags: switch read failed for " + group + ": " + error);
            return !OFF_BY_DEFAULT.contains(group);
        }
    }

    public static int overrideState(Enum<?> cap) {
        if (cap == null) return PASS_THROUGH;
        return overrideStateByName(cap.name());
    }

    public static int overrideStateByName(String name) {
        if (name == null) return PASS_THROUGH;
        try {
            String disableGrp = DISABLE_GROUP.get(name);
            if (disableGrp != null && isGroupEnabled(disableGrp)) {
                logOnce(name, "DISABLED");
                return STATE_DISABLED;
            }
            String enableGrp = ENABLE_GROUP.get(name);
            if (enableGrp != null && isGroupEnabled(enableGrp)) {
                logOnce(name, "ENABLED");
                return STATE_ENABLED;
            }
        } catch (Throwable error) {
            JigarLog.note("gemini flags: overrideState failed for " + name + ": " + error);
        }
        return PASS_THROUGH;
    }

    public static boolean overrideOrContains(Enum<?> cap, Set<?> set) {
        Boolean over = overrideBool(cap);
        if (over != null) return over.booleanValue();
        return set != null && set.contains(cap);
    }

    public static Boolean overrideBool(Enum<?> cap) {
        int state = overrideState(cap);
        if (state == STATE_ENABLED) return Boolean.TRUE;
        if (state == STATE_DISABLED) return Boolean.FALSE;
        return null;
    }

    public static boolean hideDisclaimers() {
        return isGroupEnabled(GROUP_CLEAN);
    }

    public static boolean thinkingLevelsEnabled() {
        return isGroupEnabled(GROUP_THINKING);
    }

    public static int unlockedCount() {
        return ENABLE_GROUP.size();
    }

    public static int strippedRestrictionCount() {
        return DISABLE_GROUP.size();
    }

    private static void logOnce(String name, String value) {
        if (LOGGED.add(name)) {
            JigarLog.debug("gemini cap " + name + " = " + value);
        }
    }
}
