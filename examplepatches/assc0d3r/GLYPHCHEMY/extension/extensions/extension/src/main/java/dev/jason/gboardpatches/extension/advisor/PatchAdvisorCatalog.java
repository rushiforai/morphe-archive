package dev.jason.gboardpatches.extension.advisor;

import static dev.jason.gboardpatches.extension.advisor.PatchAdvisorRule.Kind.CONFLICT;
import static dev.jason.gboardpatches.extension.advisor.PatchAdvisorRule.Kind.ENV_LIMITATION;
import static dev.jason.gboardpatches.extension.advisor.PatchAdvisorRule.Kind.GESTURE_OVERLAP;
import static dev.jason.gboardpatches.extension.advisor.PatchAdvisorRule.Kind.MISSING_COMPANION;
import static dev.jason.gboardpatches.extension.advisor.PatchAdvisorRule.Kind.SYNERGY;
import static dev.jason.gboardpatches.extension.advisor.PatchAdvisorRule.QuickFix.ENABLE_AT_MENTION;
import static dev.jason.gboardpatches.extension.advisor.PatchAdvisorRule.QuickFix.LOWER_FROSTED_GLASS_OPACITY;
import static dev.jason.gboardpatches.extension.advisor.PatchAdvisorRule.QuickFix.NONE;
import static dev.jason.gboardpatches.extension.advisor.PatchAdvisorRule.Severity.HIGH;
import static dev.jason.gboardpatches.extension.advisor.PatchAdvisorRule.Severity.LOW;
import static dev.jason.gboardpatches.extension.advisor.PatchAdvisorRule.Severity.MEDIUM;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.atmention.AtMentionStore;
import dev.jason.gboardpatches.extension.cursortrackpad.GboardCursorTrackpadSettings;
import dev.jason.gboardpatches.extension.frostedglass.GboardFrostedGlassSettings;
import dev.jason.gboardpatches.extension.keyeffects.GboardKeyEffectsSettings;
import dev.jason.gboardpatches.extension.longpressquickactions.GboardLongPressQuickActionsSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.spacebargesture.GboardSpacebarGestureSettings;
import dev.jason.gboardpatches.extension.swiftkey.GboardSwiftKeySettings;

/**
 * The initial advisor rule set. Every condition reads a manifest marker and a live preference;
 * nothing here looks at typed text, clipboard contents, or any other user data.
 */
public final class PatchAdvisorCatalog {
    public static final String TARGET_AT_MENTION = "at_mention";
    public static final String TARGET_FROSTED_GLASS = "frosted_glass";
    public static final String TARGET_SPACEBAR = "spacebar";
    public static final String TARGET_LONG_PRESS = "long_press";
    public static final String TARGET_CUSTOM_SOUNDS = "custom_sounds";

    private static final String AT_MENTION_MARKER = GboardPatchAdvisorSnapshot.FEATURE_AT_MENTION;

    private static final List<PatchAdvisorRule> RULES = Collections.unmodifiableList(
            Arrays.asList(
                    new PatchAdvisorRule(
                            "missing.swiftkey_at_mention",
                            MISSING_COMPANION,
                            MEDIUM,
                            R.string.gboard_patches_advisor_rule_missing_at_mention_title,
                            R.string.gboard_patches_advisor_rule_missing_at_mention_detail,
                            TARGET_AT_MENTION,
                            AT_MENTION_MARKER,
                            ENABLE_AT_MENTION,
                            markers(
                                    GboardPatchesFeatureAvailability.FEATURE_SHIFT_FORWARD_DELETE,
                                    AT_MENTION_MARKER),
                            snapshot -> snapshot.hasMarker(
                                    GboardPatchesFeatureAvailability.FEATURE_SHIFT_FORWARD_DELETE)
                                    && snapshot.getBoolean(
                                            GboardSwiftKeySettings.PREF_KEY_ENABLED, false)
                                    && (!snapshot.hasMarker(AT_MENTION_MARKER)
                                            || !snapshot.getBoolean(
                                                    AtMentionStore.PREF_KEY_ENABLED, true))),
                    new PatchAdvisorRule(
                            "conflict.frosted_glass_amoled",
                            CONFLICT,
                            HIGH,
                            R.string.gboard_patches_advisor_rule_glass_amoled_title,
                            R.string.gboard_patches_advisor_rule_glass_amoled_detail,
                            TARGET_FROSTED_GLASS,
                            GboardPatchesFeatureAvailability.FEATURE_FROSTED_GLASS,
                            LOWER_FROSTED_GLASS_OPACITY,
                            markers(
                                    GboardPatchesFeatureAvailability.FEATURE_FROSTED_GLASS,
                                    GboardPatchesFeatureAvailability.FEATURE_AMOLED_DARK),
                            snapshot -> snapshot.hasMarker(
                                    GboardPatchesFeatureAvailability.FEATURE_FROSTED_GLASS)
                                    && snapshot.hasMarker(
                                            GboardPatchesFeatureAvailability.FEATURE_AMOLED_DARK)
                                    && snapshot.getBoolean(
                                            GboardFrostedGlassSettings.PREF_KEY_ENABLED, false)
                                    && GboardFrostedGlassSettings.TRANSPARENCY_MODE_CUSTOM.equals(
                                            snapshot.getString(
                                                    GboardFrostedGlassSettings
                                                            .PREF_KEY_TRANSPARENCY_MODE,
                                                    GboardFrostedGlassSettings
                                                            .TRANSPARENCY_MODE_THEME))
                                    && snapshot.getInt(
                                            GboardFrostedGlassSettings.PREF_KEY_CUSTOM_OPACITY,
                                            GboardFrostedGlassSettings.DEFAULT_CUSTOM_OPACITY) >= 90),
                    new PatchAdvisorRule(
                            "env.frosted_glass_blur_unavailable",
                            ENV_LIMITATION,
                            HIGH,
                            R.string.gboard_patches_advisor_rule_glass_blur_title,
                            R.string.gboard_patches_advisor_rule_glass_blur_detail,
                            TARGET_FROSTED_GLASS,
                            GboardPatchesFeatureAvailability.FEATURE_FROSTED_GLASS,
                            NONE,
                            markers(GboardPatchesFeatureAvailability.FEATURE_FROSTED_GLASS),
                            snapshot -> snapshot.hasMarker(
                                    GboardPatchesFeatureAvailability.FEATURE_FROSTED_GLASS)
                                    && snapshot.getBoolean(
                                            GboardFrostedGlassSettings.PREF_KEY_ENABLED, false)
                                    && (snapshot.getSdkInt() < 31
                                            || !snapshot.isCrossWindowBlurEnabled())),
                    new PatchAdvisorRule(
                            "overlap.spacebar_cursor_vs_language",
                            GESTURE_OVERLAP,
                            MEDIUM,
                            R.string.gboard_patches_advisor_rule_spacebar_overlap_title,
                            R.string.gboard_patches_advisor_rule_spacebar_overlap_detail,
                            TARGET_SPACEBAR,
                            GboardPatchesFeatureAvailability.FEATURE_CURSOR_TRACKPAD,
                            NONE,
                            markers(
                                    GboardPatchesFeatureAvailability.FEATURE_CURSOR_TRACKPAD,
                                    GboardPatchesFeatureAvailability
                                            .FEATURE_SAMSUNG_SPACEBAR_GESTURES),
                            snapshot -> snapshot.hasMarker(
                                    GboardPatchesFeatureAvailability.FEATURE_CURSOR_TRACKPAD)
                                    && snapshot.hasMarker(
                                            GboardPatchesFeatureAvailability
                                                    .FEATURE_SAMSUNG_SPACEBAR_GESTURES)
                                    && snapshot.getBoolean(
                                            GboardCursorTrackpadSettings.PREF_KEY_ENABLED, false)
                                    && snapshot.getBoolean(
                                            GboardSpacebarGestureSettings
                                                    .PREF_KEY_SPACEBAR_LANGUAGE_SWIPE_ENABLED,
                                            true)),
                    new PatchAdvisorRule(
                            "overlap.longpress_vs_custom_symbols",
                            GESTURE_OVERLAP,
                            LOW,
                            R.string.gboard_patches_advisor_rule_symbols_overlap_title,
                            R.string.gboard_patches_advisor_rule_symbols_overlap_detail,
                            TARGET_LONG_PRESS,
                            GboardPatchesFeatureAvailability.FEATURE_CUSTOM_SYMBOLS,
                            NONE,
                            markers(
                                    GboardPatchesFeatureAvailability
                                            .FEATURE_LONG_PRESS_QUICK_ACTIONS,
                                    GboardPatchesFeatureAvailability.FEATURE_CUSTOM_SYMBOLS),
                            snapshot -> snapshot.hasMarker(
                                    GboardPatchesFeatureAvailability
                                            .FEATURE_LONG_PRESS_QUICK_ACTIONS)
                                    && snapshot.hasMarker(
                                            GboardPatchesFeatureAvailability.FEATURE_CUSTOM_SYMBOLS)
                                    && snapshot.getBoolean(
                                            GboardLongPressQuickActionsSettings.PREF_KEY_ENABLED,
                                            true)),
                    new PatchAdvisorRule(
                            "synergy.key_effects_custom_sounds",
                            SYNERGY,
                            LOW,
                            R.string.gboard_patches_advisor_rule_key_sounds_title,
                            R.string.gboard_patches_advisor_rule_key_sounds_detail,
                            TARGET_CUSTOM_SOUNDS,
                            GboardPatchesFeatureAvailability.FEATURE_CUSTOM_KEY_SOUNDS,
                            NONE,
                            markers(
                                    GboardPatchesFeatureAvailability.FEATURE_KEY_PRESS_EFFECTS,
                                    GboardPatchesFeatureAvailability.FEATURE_CUSTOM_KEY_SOUNDS),
                            snapshot -> snapshot.hasMarker(
                                    GboardPatchesFeatureAvailability.FEATURE_KEY_PRESS_EFFECTS)
                                    && snapshot.hasMarker(
                                            GboardPatchesFeatureAvailability
                                                    .FEATURE_CUSTOM_KEY_SOUNDS)
                                    && snapshot.getBoolean(
                                            GboardKeyEffectsSettings.PREF_EFFECTS_MASTER_ENABLED,
                                            false)
                                    && !snapshot.getBoolean(
                                            GboardKeyEffectsSettings.PREF_CUSTOM_SOUND_ENABLED,
                                            false))));

    private PatchAdvisorCatalog() {
    }

    public static List<PatchAdvisorRule> rules() {
        return RULES;
    }

    private static Set<String> markers(String... markers) {
        return new LinkedHashSet<String>(Arrays.asList(markers));
    }
}
