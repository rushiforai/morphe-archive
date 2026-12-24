package dev.jason.gboardpatches.extension.keypresshaptics;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.util.Arrays;
import java.util.Collections;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

public final class GboardKeypressHapticsSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private static final String STOCK_VIBRATION_KEY = "vibration_duration";
    private static final int DEFAULT_STRENGTH = 40;
    private static final int MIN_STRENGTH = 0;
    private static final int MAX_STRENGTH = 100;
    private static final int STEP_STRENGTH = 5;

    private final String title;
    private final String summary;
    private final String entrySummary;
    private final String badge;
    private final String section;
    private final String strengthTitle;
    private final String strengthSummary;
    private final String strengthMutedSummary;
    private final String profilesSection;
    private final String profileTitle;
    private final String profileStock;
    private final String profileSamsungTouch;
    private final String profileCustomDuration;
    private final String durationTitle;
    private final String durationSummary;
    private final String deleteAccentTitle;
    private final String deleteAccentSummary;
    private final String cursorSwipeTitle;
    private final String cursorSwipeSummary;
    private final String testTitle;
    private final String testSummary;
    private final String errorTitle;
    private final String errorSummary;

    public GboardKeypressHapticsSettingsFeature(Context context) {
        title = text(context, R.string.gboard_patches_keypress_haptics_title);
        summary = text(context, R.string.gboard_patches_keypress_haptics_summary);
        entrySummary = text(context, R.string.gboard_patches_keypress_haptics_entry_summary);
        badge = text(context, R.string.gboard_patches_header_badge);
        section = text(context, R.string.gboard_patches_flag_patch_section_feature);
        strengthTitle = text(context, R.string.gboard_patches_keypress_haptics_strength_title);
        strengthSummary = text(context, R.string.gboard_patches_keypress_haptics_strength_summary);
        strengthMutedSummary = text(context, R.string.gboard_patches_keypress_haptics_strength_muted);
        profilesSection = text(context, R.string.gboard_patches_keypress_haptics_profiles_section);
        profileTitle = text(context, R.string.gboard_patches_keypress_haptics_profile_title);
        profileStock = text(context, R.string.gboard_patches_keypress_haptics_profile_stock);
        profileSamsungTouch = text(context, R.string.gboard_patches_keypress_haptics_profile_samsung_touch);
        profileCustomDuration = text(context, R.string.gboard_patches_keypress_haptics_profile_custom_duration);
        durationTitle = text(context, R.string.gboard_patches_keypress_haptics_duration_title);
        durationSummary = text(context, R.string.gboard_patches_keypress_haptics_duration_summary);
        deleteAccentTitle = text(context, R.string.gboard_patches_keypress_haptics_delete_accent_title);
        deleteAccentSummary = text(context, R.string.gboard_patches_keypress_haptics_delete_accent_summary);
        cursorSwipeTitle = text(context, R.string.gboard_patches_keypress_haptics_cursor_swipe_title);
        cursorSwipeSummary = text(context, R.string.gboard_patches_keypress_haptics_cursor_swipe_summary);
        testTitle = text(context, R.string.gboard_patches_keypress_haptics_test_title);
        testSummary = text(context, R.string.gboard_patches_keypress_haptics_test_summary);
        errorTitle = text(context, R.string.gboard_patches_flag_patch_error_title);
        errorSummary = text(context, R.string.gboard_patches_flag_patch_error_summary);
    }

    @Override public String getEntryTitle() { return title; }
    @Override public String getEntrySummary() { return entrySummary; }
    @Override public int getEntryIcon() { return GboardPatchesIcons.BOLT; }
    @Override public String getEntryTone() { return "teal"; }

    @Override public boolean isAvailable(Context context) {
        return GboardPatchesFeatureAvailability.hasFeature(context,
                GboardPatchesFeatureAvailability.FEATURE_KEYPRESS_HAPTICS);
    }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        try {
            Context context = host == null ? null : host.getContext();
            if (context == null) return unavailableScreen();
            Boolean setting = GboardPatchesSettings.readKeypressHapticsEnabled(context);
            Boolean supported = GboardKeypressHapticsSupport.read(context);
            String support = text(context, supported == null
                    ? R.string.gboard_patches_keypress_haptics_support_unknown
                    : supported ? R.string.gboard_patches_keypress_haptics_supported
                                : R.string.gboard_patches_keypress_haptics_unsupported);
            boolean enabled = Boolean.TRUE.equals(setting);
            int strength = readStockVibrationStrength(context);

            int activeProfile = GboardSamsungHapticsEngine.getProfile(context);
            boolean stockMode = (activeProfile == GboardSamsungHapticsEngine.PROFILE_STOCK);
            boolean customDurationMode = (activeProfile == GboardSamsungHapticsEngine.PROFILE_CUSTOM_DURATION);
            int customDurationMs = GboardSamsungHapticsEngine.getCustomDurationMs(context);
            boolean deleteAccent = GboardSamsungHapticsEngine.isDeleteAccentEnabled(context);
            boolean deleteHoldHaptic = dev.jason.gboardpatches.extension.keyeffects
                    .GboardKeyEffectsSettings.isDeleteHoldHapticEnabled(context);
            boolean cursorSwipeHaptic = GboardSamsungHapticsEngine.isCursorSwipeHapticEnabled(context);

            String[] profileValues = new String[] {
                    Integer.toString(GboardSamsungHapticsEngine.PROFILE_STOCK),
                    Integer.toString(GboardSamsungHapticsEngine.PROFILE_SAMSUNG_TOUCH),
                    Integer.toString(GboardSamsungHapticsEngine.PROFILE_CUSTOM_DURATION)
            };
            String[] profileLabels = new String[] {
                    profileStock,
                    profileSamsungTouch,
                    profileCustomDuration
            };
            String activeLabel;
            if (activeProfile == GboardSamsungHapticsEngine.PROFILE_SAMSUNG_TOUCH) {
                activeLabel = profileSamsungTouch;
            } else if (activeProfile == GboardSamsungHapticsEngine.PROFILE_CUSTOM_DURATION) {
                activeLabel = profileCustomDuration;
            } else {
                activeLabel = profileStock;
            }
            String activeValue = Integer.toString(activeProfile);

            GboardPatchesSettingsContract.Row toggleRow =
                    new GboardPatchesSettingsContract.ToggleRow(
                            title,
                            stockMode ? support : activeLabel,
                            setting != null,
                            enabled || !stockMode,
                            value -> {
                                if (!GboardPatchesSettings.writeKeypressHapticsEnabled(context, value)) {
                                    GboardPatchesSettingsContract.refresh(host);
                                }
                            }).setRestartRequired(GboardKeypressHapticsSettings.PREF_KEY_ENABLED);

            GboardPatchesSettingsContract.SliderRow strengthRow =
                    new GboardPatchesSettingsContract.SliderRow(
                            strengthTitle,
                            stockMode ? strengthSummary : strengthMutedSummary,
                            MIN_STRENGTH,
                            MAX_STRENGTH,
                            STEP_STRENGTH,
                            strength,
                            enabled && stockMode,
                            value -> value + "%",
                            value -> {
                                writeStockVibrationStrength(context, value);
                                GboardPatchesSettingsContract.refresh(host);
                            });

            GboardPatchesSettingsContract.ActionRow profileRow =
                    new GboardPatchesSettingsContract.ActionRow(
                            profileTitle,
                            activeLabel,
                            true,
                            () -> host.submit(h -> h.showChoiceDialog(
                                    profileTitle,
                                    profileLabels,
                                    profileValues,
                                    activeValue,
                                    null,
                                    null,
                                    chosen -> {
                                        int nextProfile = GboardSamsungHapticsEngine.PROFILE_STOCK;
                                        try {
                                            nextProfile = Integer.parseInt(chosen);
                                        } catch (Throwable ignored) {
                                        }
                                        GboardSamsungHapticsEngine.writeProfile(context, nextProfile);
                                        if (nextProfile != GboardSamsungHapticsEngine.PROFILE_STOCK) {
                                            GboardSamsungHapticsEngine.playPreview(context, nextProfile);
                                        }
                                        h.refresh();
                                    })));

            GboardPatchesSettingsContract.SliderRow durationRow =
                    new GboardPatchesSettingsContract.SliderRow(
                            durationTitle,
                            durationSummary,
                            GboardSamsungHapticsEngine.MIN_CUSTOM_DURATION_MS,
                            GboardSamsungHapticsEngine.MAX_CUSTOM_DURATION_MS,
                            1,
                            customDurationMs,
                            customDurationMode,
                            value -> value + " ms",
                            value -> {
                                GboardSamsungHapticsEngine.writeCustomDurationMs(context, value);
                                GboardSamsungHapticsEngine.playPreview(
                                        context, GboardSamsungHapticsEngine.PROFILE_CUSTOM_DURATION);
                                GboardPatchesSettingsContract.refresh(host);
                            });

            GboardPatchesSettingsContract.ToggleRow deleteAccentRow =
                    new GboardPatchesSettingsContract.ToggleRow(
                            deleteAccentTitle,
                            deleteAccentSummary,
                            !stockMode,
                            deleteAccent,
                            value -> {
                                GboardSamsungHapticsEngine.writeDeleteAccentEnabled(context, value);
                                if (value && !stockMode) {
                                    GboardSamsungHapticsEngine.playDeleteAccentPreview(context);
                                }
                                GboardPatchesSettingsContract.refresh(host);
                            });

            GboardPatchesSettingsContract.ToggleRow deleteHoldHapticRow =
                    new GboardPatchesSettingsContract.ToggleRow(
                            text(context, R.string.gboard_patches_custom_sounds_delete_hold_haptic_title),
                            text(context, R.string.gboard_patches_custom_sounds_delete_hold_haptic_summary),
                            true,
                            deleteHoldHaptic,
                            value -> {
                                dev.jason.gboardpatches.extension.keyeffects.GboardKeyEffectsSettings
                                        .writeDeleteHoldHapticEnabled(context, value);
                                GboardPatchesSettingsContract.refresh(host);
                            });

            GboardPatchesSettingsContract.ToggleRow cursorSwipeHapticRow =
                    new GboardPatchesSettingsContract.ToggleRow(
                            cursorSwipeTitle,
                            cursorSwipeSummary,
                            true,
                            cursorSwipeHaptic,
                            value -> {
                                GboardSamsungHapticsEngine.writeCursorSwipeHapticEnabled(context, value);
                                if (value) {
                                    GboardSamsungHapticsEngine.playCursorTick(context);
                                }
                                GboardPatchesSettingsContract.refresh(host);
                            });

            GboardPatchesSettingsContract.ActionRow testRow =
                    new GboardPatchesSettingsContract.ActionRow(
                            testTitle,
                            testSummary,
                            !stockMode,
                            false,
                            () -> GboardSamsungHapticsEngine.playPreview(context, activeProfile));

            return new GboardPatchesSettingsContract.Screen(title, badge, title, summary,
                    Collections.emptyList(),
                    Arrays.asList(
                            new GboardPatchesSettingsContract.Section(
                                    section,
                                    Arrays.asList(toggleRow, strengthRow)),
                            new GboardPatchesSettingsContract.Section(
                                    profilesSection,
                                    Arrays.asList(
                                            profileRow,
                                            durationRow,
                                            deleteAccentRow,
                                            deleteHoldHapticRow,
                                            cursorSwipeHapticRow,
                                            testRow))),
                    GboardPatchesSettingsContract.RefreshPolicy.none(),
                    GboardPatchesSettingsContract.PanelStyle.FLAT);
        } catch (Throwable unavailable) {
            try { Log.w("GboardPatches", "Failed to render keypress haptics settings", unavailable); }
            catch (Throwable ignored) { /* The unavailable screen remains the fallback. */ }
            return unavailableScreen();
        }
    }

    private static SharedPreferences openStockPreferences(Context context) {
        if (context == null) {
            return null;
        }
        String pkg = context.getPackageName();
        if (pkg == null || pkg.isEmpty()) {
            return null;
        }
        return GboardPatchesSettings.openPreferences(context, pkg + "_preferences");
    }

    static int readStockVibrationStrength(Context context) {
        try {
            SharedPreferences stock = openStockPreferences(context);
            if (stock == null || !stock.contains(STOCK_VIBRATION_KEY)) {
                return DEFAULT_STRENGTH;
            }
            Object raw = stock.getAll().get(STOCK_VIBRATION_KEY);
            int parsed = DEFAULT_STRENGTH;
            if (raw instanceof Integer i) {
                parsed = i;
            } else if (raw instanceof Long l) {
                parsed = l.intValue();
            } else if (raw instanceof Float f) {
                parsed = Math.round(f);
            } else if (raw instanceof String s) {
                parsed = Math.round(Float.parseFloat(s.trim()));
            }
            return clamp(parsed);
        } catch (Throwable ignored) {
            return DEFAULT_STRENGTH;
        }
    }

    static boolean writeStockVibrationStrength(Context context, int value) {
        int clamped = clamp(value);
        try {
            SharedPreferences stock = openStockPreferences(context);
            if (stock == null) {
                return false;
            }
            Object raw = stock.getAll().get(STOCK_VIBRATION_KEY);
            SharedPreferences.Editor editor = stock.edit();
            if (raw instanceof Integer) {
                editor.putInt(STOCK_VIBRATION_KEY, clamped);
            } else if (raw instanceof Long) {
                editor.putLong(STOCK_VIBRATION_KEY, clamped);
            } else if (raw instanceof Float) {
                editor.putFloat(STOCK_VIBRATION_KEY, clamped);
            } else {
                editor.putString(STOCK_VIBRATION_KEY, Integer.toString(clamped));
            }
            return editor.commit();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static int clamp(int value) {
        return Math.max(MIN_STRENGTH, Math.min(MAX_STRENGTH, value));
    }

    private GboardPatchesSettingsContract.Screen unavailableScreen() {
        return new GboardPatchesSettingsContract.Screen(title, badge, title, summary,
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(
                        errorTitle, errorSummary, GboardPatchesSettingsContract.StatusTone.WARNING)),
                Collections.emptyList());
    }

    private static String text(Context context, int id) {
        return GboardSettingsText.get(context, id);
    }
}
