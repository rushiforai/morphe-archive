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

            GboardPatchesSettingsContract.Row toggleRow =
                    new GboardPatchesSettingsContract.ToggleRow(
                            title, support, setting != null, enabled,
                            value -> {
                                if (!GboardPatchesSettings.writeKeypressHapticsEnabled(context, value)) {
                                    GboardPatchesSettingsContract.refresh(host);
                                }
                            }).setRestartRequired(GboardKeypressHapticsSettings.PREF_KEY_ENABLED);

            GboardPatchesSettingsContract.SliderRow strengthRow =
                    new GboardPatchesSettingsContract.SliderRow(
                            strengthTitle,
                            strengthSummary,
                            MIN_STRENGTH,
                            MAX_STRENGTH,
                            STEP_STRENGTH,
                            strength,
                            enabled,
                            value -> value + "%",
                            value -> {
                                writeStockVibrationStrength(context, value);
                                GboardPatchesSettingsContract.refresh(host);
                            });

            return new GboardPatchesSettingsContract.Screen(title, badge, title, summary,
                    Collections.emptyList(),
                    Collections.singletonList(new GboardPatchesSettingsContract.Section(
                            section,
                            Arrays.asList(toggleRow, strengthRow))),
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
