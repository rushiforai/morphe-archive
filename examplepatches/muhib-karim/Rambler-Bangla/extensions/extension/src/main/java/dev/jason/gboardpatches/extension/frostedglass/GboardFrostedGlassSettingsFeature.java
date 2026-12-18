package dev.jason.gboardpatches.extension.frostedglass;

import android.os.Build;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.util.Collections;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.frostedglass.GboardFrostedGlassSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/** Settings entry for the Android 12+ live Window blur PoC. */
public final class GboardFrostedGlassSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardPatches";
    private static final String FAQ_NOT_WORKING_URL =
            "https://github.com/jasonwu1994/Gboard-patches/issues/68";
    private static final String FAQ_FLICKERING_URL =
            "https://github.com/jasonwu1994/Gboard-patches/issues/58";
    private final String entryTitle;
    private final String entrySummary;
    private final String headerBadge;
    private final String errorTitle;
    private final String errorSummary;
    private final String sectionTitle;
    private final String enabledTitle;
    private final String enabledSummary;
    private final String transparencyHelpTitle;
    private final String transparencyHelpSummary;
    private final String radiusTitle;
    private final String radiusSummary;
    private final String radiusHint;
    private final String transparencyTitle;
    private final String transparencySummary;
    private final String transparencyTheme;
    private final String transparencyCustom;
    private final String opacityTitle;
    private final String opacitySummary;
    private final String opacityHint;
    private final String keyTransparencyTitle;
    private final String keyTransparencySummary;
    private final String keyOpacityTitle;
    private final String keyOpacitySummary;
    private final String dayOverrideTitle;
    private final String dayOverrideSummary;
    private final String dayTransparencyTitle;
    private final String dayTransparencySummary;
    private final String dayOpacityTitle;
    private final String dayOpacitySummary;
    private final String dayKeyTransparencyTitle;
    private final String dayKeyTransparencySummary;
    private final String dayKeyOpacityTitle;
    private final String dayKeyOpacitySummary;
    private final String seamlessTitle;
    private final String seamlessSummary;
    private final String faqSection;
    private final String faqNotWorkingTitle;
    private final String faqFlickeringTitle;

    public GboardFrostedGlassSettingsFeature(Context context) {
        entryTitle = text(context, R.string.gboard_patches_frosted_glass_title);
        entrySummary = text(context, R.string.gboard_patches_frosted_glass_summary);
        headerBadge = text(context, R.string.gboard_patches_header_badge);
        errorTitle = text(context, R.string.gboard_patches_frosted_glass_error_title);
        errorSummary = text(context, R.string.gboard_patches_frosted_glass_error_summary);
        sectionTitle = text(context, R.string.gboard_patches_frosted_glass_section);
        enabledTitle = text(context, R.string.gboard_patches_frosted_glass_enabled_title);
        enabledSummary = text(context, R.string.gboard_patches_frosted_glass_enabled_summary);
        transparencyHelpTitle = text(context, R.string.gboard_patches_frosted_glass_transparency_help_title);
        transparencyHelpSummary = text(context, R.string.gboard_patches_frosted_glass_transparency_help_summary);
        radiusTitle = text(context, R.string.gboard_patches_frosted_glass_radius_title);
        radiusSummary = text(context, R.string.gboard_patches_frosted_glass_radius_summary);
        radiusHint = text(context, R.string.gboard_patches_frosted_glass_radius_hint);
        transparencyTitle = text(context, R.string.gboard_patches_frosted_glass_transparency_title);
        transparencySummary = text(context, R.string.gboard_patches_frosted_glass_transparency_summary);
        transparencyTheme = text(context, R.string.gboard_patches_frosted_glass_transparency_theme);
        transparencyCustom = text(context, R.string.gboard_patches_frosted_glass_transparency_custom);
        opacityTitle = text(context, R.string.gboard_patches_frosted_glass_opacity_title);
        opacitySummary = text(context, R.string.gboard_patches_frosted_glass_opacity_summary);
        opacityHint = text(context, R.string.gboard_patches_frosted_glass_opacity_hint);
        keyTransparencyTitle = text(context, R.string.gboard_patches_frosted_glass_key_transparency_title);
        keyTransparencySummary = text(context, R.string.gboard_patches_frosted_glass_key_transparency_summary);
        keyOpacityTitle = text(context, R.string.gboard_patches_frosted_glass_key_opacity_title);
        keyOpacitySummary = text(context, R.string.gboard_patches_frosted_glass_key_opacity_summary);
        dayOverrideTitle = text(context, R.string.gboard_patches_frosted_glass_day_override_title);
        dayOverrideSummary = text(context, R.string.gboard_patches_frosted_glass_day_override_summary);
        dayTransparencyTitle = text(context, R.string.gboard_patches_frosted_glass_day_transparency_title);
        dayTransparencySummary = text(context, R.string.gboard_patches_frosted_glass_day_transparency_summary);
        dayOpacityTitle = text(context, R.string.gboard_patches_frosted_glass_day_opacity_title);
        dayOpacitySummary = text(context, R.string.gboard_patches_frosted_glass_day_opacity_summary);
        dayKeyTransparencyTitle = text(context, R.string.gboard_patches_frosted_glass_day_key_transparency_title);
        dayKeyTransparencySummary = text(context, R.string.gboard_patches_frosted_glass_day_key_transparency_summary);
        dayKeyOpacityTitle = text(context, R.string.gboard_patches_frosted_glass_day_key_opacity_title);
        dayKeyOpacitySummary = text(context, R.string.gboard_patches_frosted_glass_day_key_opacity_summary);
        seamlessTitle = text(context, R.string.gboard_patches_frosted_glass_seamless_nav_bar_title);
        seamlessSummary = text(context, R.string.gboard_patches_frosted_glass_seamless_nav_bar_summary);
        faqSection = text(context, R.string.gboard_patches_frosted_glass_faq_section);
        faqNotWorkingTitle = text(context, R.string.gboard_patches_frosted_glass_faq_not_working_title);
        faqFlickeringTitle = text(context, R.string.gboard_patches_frosted_glass_faq_flickering_title);
    }

    private static String text(Context context, int resourceId) {
        return GboardSettingsText.get(context, resourceId);
    }

    @Override
    public String getEntryTitle() {
        return entryTitle;
    }

    @Override
    public String getEntrySummary() {
        return entrySummary;
    }

    @Override
    public boolean isAvailable(Context context) {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && GboardPatchesFeatureAvailability.hasFeature(
                context, GboardPatchesFeatureAvailability.FEATURE_FROSTED_GLASS);
    }

    @Override
    public Boolean isEntryActive(Context context) {
        SharedPreferences prefs = GboardPatchesSettings.preferencesOrNull(context);
        return prefs == null ? null : GboardFrostedGlassSettings.readEnabled(prefs);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        try {
            if (host == null || host.getContext() == null) {
                return errorScreen();
            }
            Context context = host.getContext();
            SharedPreferences preferences = GboardPatchesSettings.preferences(context);
            GboardFrostedGlassSettings.ensureDefaults(preferences);
            boolean enabled = GboardFrostedGlassSettings.readEnabled(preferences);
            int strength = GboardFrostedGlassSettings.readBlurStrength(preferences);
            String transparencyMode = GboardFrostedGlassSettings.readTransparencyMode(preferences);
            int opacity = GboardFrostedGlassSettings.readCustomOpacity(preferences);
            java.util.List<GboardPatchesSettingsContract.Row> rows =
                    new java.util.ArrayList<>();
            rows.add(new GboardPatchesSettingsContract.ToggleRow(
                    enabledTitle, enabledSummary, true, enabled, value -> {
                        if (!GboardFrostedGlassSettings.writeEnabled(context, value)) {
                            Log.w(TAG, "Failed to persist frosted glass state");
                        }
                        GboardPatchesSettingsContract.refresh(host);
                    }).setRestartRequired(GboardFrostedGlassSettings.PREF_KEY_ENABLED));
            rows.add(new GboardPatchesSettingsContract.InfoRow(
                    transparencyHelpTitle, transparencyHelpSummary, true));
            rows.add(new GboardPatchesSettingsContract.SelectorRow(
                    radiusTitle, radiusSummary, Integer.toString(strength), enabled,
                    () -> GboardPatchesSettingsContract.showPositiveIntegerDialog(host,
                            radiusTitle, radiusHint, strength, value -> {
                                if (!GboardFrostedGlassSettings.writeBlurStrength(context, value)) {
                                    Log.w(TAG, "Failed to persist frosted glass radius");
                                }
                                GboardPatchesSettingsContract.refresh(host);
                            })).setRestartRequired(GboardFrostedGlassSettings.PREF_KEY_BLUR_RADIUS_PX));
            addTransparencyRows(rows, host, context, enabled, false, transparencyMode, opacity);
            addTransparencyRows(rows, host, context, enabled, true,
                    GboardFrostedGlassSettings.readKeyTransparencyMode(preferences),
                    GboardFrostedGlassSettings.readKeyCustomOpacity(preferences));
            boolean dayOverrideEnabled = GboardFrostedGlassSettings.readDayOverrideEnabled(preferences);
            rows.add(new GboardPatchesSettingsContract.ToggleRow(
                    dayOverrideTitle, dayOverrideSummary, enabled, dayOverrideEnabled, value -> {
                        if (!GboardFrostedGlassSettings.writeDayOverrideEnabled(context, value)) {
                            Log.w(TAG, "Failed to persist frosted glass day override state");
                        }
                        GboardPatchesSettingsContract.refresh(host);
                    }));
            if (dayOverrideEnabled) {
                addDayTransparencyRows(rows, host, context, enabled, false,
                        GboardFrostedGlassSettings.readDayTransparencyMode(preferences),
                        GboardFrostedGlassSettings.readDayCustomOpacity(preferences));
                addDayTransparencyRows(rows, host, context, enabled, true,
                        GboardFrostedGlassSettings.readDayKeyTransparencyMode(preferences),
                        GboardFrostedGlassSettings.readDayKeyCustomOpacity(preferences));
            }
            rows.add(new GboardPatchesSettingsContract.ToggleRow(
                    seamlessTitle, seamlessSummary, enabled,
                    GboardFrostedGlassSettings.readSeamlessNavBarEnabled(preferences), value -> {
                        if (!GboardFrostedGlassSettings.writeSeamlessNavBarEnabled(context, value)) {
                            Log.w(TAG, "Failed to persist seamless navigation bar state");
                        }
                        GboardPatchesSettingsContract.refresh(host);
                    }).setRestartRequired(GboardFrostedGlassSettings.PREF_KEY_SEAMLESS_NAV_BAR_ENABLED));
            return new GboardPatchesSettingsContract.Screen(
                    entryTitle,
                    headerBadge,
                    entryTitle,
                    "",
                    Collections.emptyList(),
                    java.util.Arrays.asList(
                            new GboardPatchesSettingsContract.Section(sectionTitle, rows),
                            faqSection(host)),
                    GboardPatchesSettingsContract.RefreshPolicy.none(),
                    GboardPatchesSettingsContract.PanelStyle.FLAT);
        } catch (Throwable throwable) {
            Log.w(TAG, "Failed to render frosted glass settings", throwable);
            return errorScreen();
        }
    }

    /** Stays enabled while the glass is off: these answer why it has no effect. */
    private GboardPatchesSettingsContract.Section faqSection(
            GboardPatchesSettingsContract.FeatureHost host) {
        return new GboardPatchesSettingsContract.Section(faqSection, java.util.Arrays.asList(
                faqRow(host, faqNotWorkingTitle, FAQ_NOT_WORKING_URL),
                faqRow(host, faqFlickeringTitle, FAQ_FLICKERING_URL)));
    }

    private static GboardPatchesSettingsContract.Row faqRow(
            GboardPatchesSettingsContract.FeatureHost host, String title, String url) {
        return new GboardPatchesSettingsContract.ActionRow(title, "", true,
                () -> openFaq(host, url));
    }

    private static void openFaq(GboardPatchesSettingsContract.FeatureHost host, String url) {
        try {
            GboardPatchesSettingsContract.openExternalUrl(host, url);
        } catch (Throwable failure) {
            Log.w(TAG, "Unable to open the frosted glass FAQ", failure);
        }
    }

    private void addTransparencyRows(java.util.List<GboardPatchesSettingsContract.Row> rows,
            GboardPatchesSettingsContract.FeatureHost host, Context context, boolean enabled,
            boolean keys, String mode, int opacity) {
        addOpacitySelectorRows(rows, host, context, enabled, mode, opacity,
                keys ? keyTransparencyTitle : transparencyTitle,
                keys ? keyTransparencySummary : transparencySummary,
                keys ? keyOpacityTitle : opacityTitle,
                keys ? keyOpacitySummary : opacitySummary,
                value -> {
                    if (keys) GboardFrostedGlassSettings.writeKeyTransparencyMode(context, value);
                    else GboardFrostedGlassSettings.writeTransparencyMode(context, value);
                },
                parsed -> {
                    if (keys) GboardFrostedGlassSettings.writeKeyCustomOpacity(context, parsed);
                    else GboardFrostedGlassSettings.writeCustomOpacity(context, parsed);
                });
    }

    private void addDayTransparencyRows(java.util.List<GboardPatchesSettingsContract.Row> rows,
            GboardPatchesSettingsContract.FeatureHost host, Context context, boolean enabled,
            boolean keys, String mode, int opacity) {
        addOpacitySelectorRows(rows, host, context, enabled, mode, opacity,
                keys ? dayKeyTransparencyTitle : dayTransparencyTitle,
                keys ? dayKeyTransparencySummary : dayTransparencySummary,
                keys ? dayKeyOpacityTitle : dayOpacityTitle,
                keys ? dayKeyOpacitySummary : dayOpacitySummary,
                value -> {
                    if (keys) GboardFrostedGlassSettings.writeDayKeyTransparencyMode(context, value);
                    else GboardFrostedGlassSettings.writeDayTransparencyMode(context, value);
                },
                parsed -> {
                    if (keys) GboardFrostedGlassSettings.writeDayKeyCustomOpacity(context, parsed);
                    else GboardFrostedGlassSettings.writeDayCustomOpacity(context, parsed);
                });
    }

    private void addOpacitySelectorRows(java.util.List<GboardPatchesSettingsContract.Row> rows,
            GboardPatchesSettingsContract.FeatureHost host, Context context, boolean enabled,
            String mode, int opacity, String title, String summary,
            String customTitle, String customSummary,
            GboardPatchesSettingsContract.StringValueConsumer writeMode,
            GboardPatchesSettingsContract.IntValueConsumer writeOpacity) {
        rows.add(new GboardPatchesSettingsContract.SelectorRow(
                title, summary,
                GboardFrostedGlassSettings.TRANSPARENCY_MODE_CUSTOM.equals(mode)
                        ? transparencyCustom : transparencyTheme,
                enabled, () -> GboardPatchesSettingsContract.showChoiceDialog(host, title,
                        new String[]{transparencyTheme, transparencyCustom},
                        new String[]{GboardFrostedGlassSettings.TRANSPARENCY_MODE_THEME,
                                GboardFrostedGlassSettings.TRANSPARENCY_MODE_CUSTOM},
                        mode, "", () -> { }, value -> {
                            writeMode.accept(value);
                            GboardPatchesSettingsContract.refresh(host);
                        })));
        if (GboardFrostedGlassSettings.TRANSPARENCY_MODE_CUSTOM.equals(mode)) {
            rows.add(new GboardPatchesSettingsContract.SelectorRow(
                    customTitle, customSummary, opacity + "%", enabled,
                    () -> GboardPatchesSettingsContract.showTextInputDialog(host, customTitle,
                            opacityHint, Integer.toString(opacity), value -> {
                                try {
                                    int parsed = Integer.parseInt(value.trim());
                                    writeOpacity.accept(parsed);
                                    GboardPatchesSettingsContract.refresh(host);
                                } catch (NumberFormatException invalid) {
                                    GboardPatchesSettingsContract.showMessage(host, opacityHint);
                                }
                            })));
        }
    }

    private GboardPatchesSettingsContract.Screen errorScreen() {
        return new GboardPatchesSettingsContract.Screen(
                entryTitle,
                headerBadge,
                entryTitle,
                "",
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(
                        errorTitle,
                        errorSummary,
                        GboardPatchesSettingsContract.StatusTone.WARNING)),
                Collections.emptyList());
    }
}
