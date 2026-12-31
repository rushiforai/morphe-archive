package dev.jason.gboardpatches.extension.spacebargesture;

import android.app.Activity;
import android.content.Context;
import android.util.Log;

import java.util.Arrays;
import java.util.Collections;

import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.GboardPatchesFeatureAvailability;
import dev.jason.gboardpatches.extension.settings.GboardPatchesIcons;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardSettingsText;

/**
 * Dedicated top-level "Language" settings screen for Samsung Spacebar Gestures & language switch
 * key visibility, exposing the master spacebar language swipe toggle, three mutually exclusive
 * swipe-order sub-toggles (Samsung One UI default, Gboard recent-first, Free direction), spacebar
 * chevrons, and globe key visibility.
 */
public final class GboardLanguageSettingsFeature
        implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardPatches";
    private static final String EMPTY_PREVIEW_MESSAGE = "";

    private final String title;
    private final String summary;
    private final String badge;
    private final String sectionTitle;
    private final String spacebarSwipeTitle;
    private final String spacebarSwipeSummary;
    private final String swipeModeSamsungTitle;
    private final String swipeModeSamsungSummary;
    private final String swipeModeSamsungCaption;
    private final String swipeModeGboardTitle;
    private final String swipeModeGboardSummary;
    private final String swipeModeGboardCaption;
    private final String swipeModeFreeTitle;
    private final String swipeModeFreeSummary;
    private final String swipeModeFreeCaption;
    private final String swipeModeKeepSamsungNotice;
    private final String swipeModeFallbackSamsungNotice;
    private final String spacebarChevronsTitle;
    private final String spacebarChevronsSummary;
    private final String hideGlobeKeyTitle;
    private final String hideGlobeKeySummary;
    private final String longPressSectionTitle;
    private final String longPressModeTitle;
    private final String longPressModeSummary;
    private final String searchAppTitle;
    private final String searchAppSummary;
    private final String searchAppAuto;
    private final String hideSearchAppTitle;
    private final String hideSearchAppSummary;
    private final String restoreSearchAppsTitle;
    private final String restoreSearchAppsSummary;
    private final String restoreSearchAppsDone;
    private final String perAppSectionTitle;
    private final String perAppWarningBadge;
    private final String perAppWarningBanner;
    private final String perAppTitle;
    private final String perAppSummary;
    private final String perAppResetTitle;
    private final String perAppResetSummaryEmpty;
    private final String perAppResetDone;

    public GboardLanguageSettingsFeature(Context context) {
        title = text(context, R.string.gboard_patches_language_settings_title);
        summary = text(context, R.string.gboard_patches_language_settings_summary);
        badge = text(context, R.string.gboard_patches_header_badge);
        sectionTitle = text(context, R.string.gboard_patches_language_settings_section);
        spacebarSwipeTitle = text(context, R.string.gboard_patches_spacebar_language_swipe_title);
        spacebarSwipeSummary =
                text(context, R.string.gboard_patches_spacebar_language_swipe_summary);
        swipeModeSamsungTitle =
                text(context, R.string.gboard_patches_spacebar_swipe_mode_samsung_title);
        swipeModeSamsungSummary =
                text(context, R.string.gboard_patches_spacebar_swipe_mode_samsung_summary);
        swipeModeSamsungCaption =
                text(context, R.string.gboard_patches_spacebar_swipe_mode_samsung_preview_caption);
        swipeModeGboardTitle =
                text(context, R.string.gboard_patches_spacebar_swipe_mode_gboard_title);
        swipeModeGboardSummary =
                text(context, R.string.gboard_patches_spacebar_swipe_mode_gboard_summary);
        swipeModeGboardCaption =
                text(context, R.string.gboard_patches_spacebar_swipe_mode_gboard_preview_caption);
        swipeModeFreeTitle =
                text(context, R.string.gboard_patches_spacebar_swipe_mode_free_title);
        swipeModeFreeSummary =
                text(context, R.string.gboard_patches_spacebar_swipe_mode_free_summary);
        swipeModeFreeCaption =
                text(context, R.string.gboard_patches_spacebar_swipe_mode_free_preview_caption);
        swipeModeKeepSamsungNotice =
                text(context, R.string.gboard_patches_spacebar_swipe_mode_keep_samsung_notice);
        swipeModeFallbackSamsungNotice =
                text(context, R.string.gboard_patches_spacebar_swipe_mode_fallback_samsung_notice);
        spacebarChevronsTitle =
                text(context, R.string.gboard_patches_spacebar_language_chevrons_title);
        spacebarChevronsSummary =
                text(context, R.string.gboard_patches_spacebar_language_chevrons_summary);
        hideGlobeKeyTitle = text(context, R.string.gboard_patches_hide_language_switch_key_title);
        hideGlobeKeySummary =
                text(context, R.string.gboard_patches_hide_language_switch_key_summary);
        longPressSectionTitle =
                text(context, R.string.gboard_patches_spacebar_long_press_section);
        longPressModeTitle =
                text(context, R.string.gboard_patches_spacebar_long_press_mode_title);
        longPressModeSummary =
                text(context, R.string.gboard_patches_spacebar_long_press_mode_summary);
        searchAppTitle =
                text(context, R.string.gboard_patches_spacebar_search_app_title);
        searchAppSummary =
                text(context, R.string.gboard_patches_spacebar_search_app_summary);
        searchAppAuto =
                text(context, R.string.gboard_patches_spacebar_search_app_auto);
        hideSearchAppTitle =
                text(context, R.string.gboard_patches_spacebar_hide_search_app_title);
        hideSearchAppSummary =
                text(context, R.string.gboard_patches_spacebar_hide_search_app_summary);
        restoreSearchAppsTitle =
                text(context, R.string.gboard_patches_spacebar_restore_search_apps_title);
        restoreSearchAppsSummary =
                text(context, R.string.gboard_patches_spacebar_restore_search_apps_summary);
        restoreSearchAppsDone =
                text(context, R.string.gboard_patches_spacebar_restore_search_apps_done);
        perAppSectionTitle = text(context, R.string.gboard_patches_per_app_language_section);
        perAppWarningBadge = text(context, R.string.gboard_patches_per_app_language_warning_badge);
        perAppWarningBanner =
                text(context, R.string.gboard_patches_per_app_language_warning_banner);
        perAppTitle = text(context, R.string.gboard_patches_per_app_language_title);
        perAppSummary = text(context, R.string.gboard_patches_per_app_language_summary);
        perAppResetTitle = text(context, R.string.gboard_patches_per_app_language_reset_title);
        perAppResetSummaryEmpty =
                text(context, R.string.gboard_patches_per_app_language_reset_summary_empty);
        perAppResetDone = text(context, R.string.gboard_patches_per_app_language_reset_done);
    }

    @Override
    public String getEntryTitle() {
        return title;
    }

    @Override
    public String getEntrySummary() {
        return summary;
    }

    @Override
    public int getEntryIcon() {
        return GboardPatchesIcons.TRANSLATE;
    }

    @Override
    public String getEntryTone() {
        return "blue";
    }

    @Override
    public boolean isAvailable(Context context) {
        return GboardPatchesFeatureAvailability.hasFeature(
                context, GboardPatchesFeatureAvailability.FEATURE_SAMSUNG_SPACEBAR_GESTURES);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(
            GboardPatchesSettingsContract.FeatureHost host) {
        try {
            if (host == null || host.getContext() == null) {
                return errorScreen();
            }
            Context context = host.getContext();
            boolean spacebarSwipeEnabled =
                    GboardSpacebarGestureSettings.readSpacebarLanguageSwipeEnabled(context);
            String swipeMode =
                    GboardSpacebarGestureSettings.readSpacebarLanguageSwipeMode(context);
            boolean spacebarChevronsEnabled =
                    GboardSpacebarGestureSettings.readSpacebarLanguageChevronsEnabled(context);
            boolean hideGlobeKeyEnabled =
                    GboardSpacebarGestureSettings.readHideLanguageSwitchKeyEnabled(context);
            String longPressMode =
                    GboardSpacebarGestureSettings.readSpacebarLongPressMode(context);
            String selectedSearchApp =
                    GboardSpacebarGestureSettings.readSpacebarSearchApp(context);
            java.util.Set<String> hiddenApps =
                    GboardSpacebarGestureSettings.readHiddenSearchApps(context);
            java.util.List<GboardSpacebarWebSearch.SearchAppOption> visibleApps =
                    GboardSpacebarWebSearch.visibleSearchApps(context, hiddenApps);
            boolean perAppEnabled =
                    GboardSpacebarGestureSettings.readPerAppLanguageMemoryEnabled(context);
            int perAppCount = GboardPerAppLanguageStore.count(context);
            return buildScreenForState(
                    host,
                    context,
                    spacebarSwipeEnabled,
                    value -> {
                        GboardSpacebarGestureSettings.writeSpacebarLanguageSwipeEnabled(
                                context, value);
                        GboardPatchesSettingsContract.refresh(host);
                    },
                    swipeMode,
                    (targetMode, enabled) -> {
                        if (enabled) {
                            GboardSpacebarGestureSettings.writeSpacebarLanguageSwipeMode(
                                    context, targetMode);
                        } else {
                            GboardSpacebarGestureSettings.writeSpacebarLanguageSwipeMode(
                                    context, GboardSpacebarGestureSettings.SWIPE_MODE_SAMSUNG);
                            String notice = GboardSpacebarGestureSettings.SWIPE_MODE_SAMSUNG
                                    .equals(targetMode)
                                    ? swipeModeKeepSamsungNotice
                                    : swipeModeFallbackSamsungNotice;
                            GboardPatchesSettingsContract.showMessage(host, notice);
                        }
                        GboardPatchesSettingsContract.refresh(host);
                    },
                    spacebarChevronsEnabled,
                    value -> GboardSpacebarGestureSettings.writeSpacebarLanguageChevronsEnabled(
                            context, value),
                    hideGlobeKeyEnabled,
                    value -> GboardSpacebarGestureSettings.writeHideLanguageSwitchKeyEnabled(
                            context, value),
                    longPressMode,
                    selectedSearchApp,
                    visibleApps,
                    hiddenApps,
                    perAppEnabled,
                    perAppCount);
        } catch (Throwable failure) {
            Log.w(TAG, "Failed to render language settings", failure);
            return errorScreen();
        }
    }

    interface ModeToggleHandler {
        void onModeToggled(String mode, boolean enabled);
    }

    GboardPatchesSettingsContract.Screen buildScreenForState(
            boolean spacebarSwipeEnabled,
            GboardPatchesSettingsContract.ToggleAction spacebarSwipeAction,
            String swipeMode,
            ModeToggleHandler modeToggleHandler,
            boolean spacebarChevronsEnabled,
            GboardPatchesSettingsContract.ToggleAction spacebarChevronsAction,
            boolean hideGlobeKeyEnabled,
            GboardPatchesSettingsContract.ToggleAction hideGlobeKeyAction) {
        return buildScreenForState(
                null,
                null,
                spacebarSwipeEnabled,
                spacebarSwipeAction,
                swipeMode,
                modeToggleHandler,
                spacebarChevronsEnabled,
                spacebarChevronsAction,
                hideGlobeKeyEnabled,
                hideGlobeKeyAction,
                GboardSpacebarGestureSettings.DEFAULT_SPACEBAR_LONG_PRESS_MODE,
                GboardSpacebarGestureSettings.DEFAULT_SPACEBAR_SEARCH_APP,
                Collections.emptyList(),
                Collections.emptySet(),
                GboardSpacebarGestureSettings.DEFAULT_PER_APP_LANGUAGE_MEMORY_ENABLED,
                0);
    }

    private GboardPatchesSettingsContract.Screen buildScreenForState(
            GboardPatchesSettingsContract.FeatureHost host,
            Context context,
            boolean spacebarSwipeEnabled,
            GboardPatchesSettingsContract.ToggleAction spacebarSwipeAction,
            String swipeMode,
            ModeToggleHandler modeToggleHandler,
            boolean spacebarChevronsEnabled,
            GboardPatchesSettingsContract.ToggleAction spacebarChevronsAction,
            boolean hideGlobeKeyEnabled,
            GboardPatchesSettingsContract.ToggleAction hideGlobeKeyAction,
            String longPressMode,
            String selectedSearchApp,
            java.util.List<GboardSpacebarWebSearch.SearchAppOption> visibleApps,
            java.util.Set<String> hiddenApps,
            boolean perAppEnabled,
            int perAppCount) {
        String normalizedMode = GboardSpacebarGestureSettings.normalizeSwipeMode(swipeMode);
        boolean samsungSelected =
                GboardSpacebarGestureSettings.SWIPE_MODE_SAMSUNG.equals(normalizedMode);
        boolean gboardSelected =
                GboardSpacebarGestureSettings.SWIPE_MODE_GBOARD.equals(normalizedMode);
        boolean freeSelected =
                GboardSpacebarGestureSettings.SWIPE_MODE_FREE.equals(normalizedMode);

        GboardPatchesSettingsContract.Section swipeSection =
                new GboardPatchesSettingsContract.Section(
                        sectionTitle,
                        Arrays.asList(
                                new GboardPatchesSettingsContract.ToggleRow(
                                        spacebarSwipeTitle,
                                        spacebarSwipeSummary,
                                        true,
                                        spacebarSwipeEnabled,
                                        spacebarSwipeAction),
                                new GboardPatchesSettingsContract.ToggleRow(
                                        swipeModeSamsungTitle,
                                        swipeModeSamsungSummary,
                                        spacebarSwipeEnabled,
                                        samsungSelected,
                                        value -> modeToggleHandler.onModeToggled(
                                                GboardSpacebarGestureSettings.SWIPE_MODE_SAMSUNG,
                                                value),
                                        buildPreview(
                                                swipeModeSamsungTitle,
                                                "settings-previews/spacebargesture/samsung_one_ui_order.png",
                                                swipeModeSamsungCaption)),
                                new GboardPatchesSettingsContract.ToggleRow(
                                        swipeModeGboardTitle,
                                        swipeModeGboardSummary,
                                        spacebarSwipeEnabled,
                                        gboardSelected,
                                        value -> modeToggleHandler.onModeToggled(
                                                GboardSpacebarGestureSettings.SWIPE_MODE_GBOARD,
                                                value),
                                        buildPreview(
                                                swipeModeGboardTitle,
                                                "settings-previews/spacebargesture/gboard_recent_order.png",
                                                swipeModeGboardCaption)),
                                new GboardPatchesSettingsContract.ToggleRow(
                                        swipeModeFreeTitle,
                                        swipeModeFreeSummary,
                                        spacebarSwipeEnabled,
                                        freeSelected,
                                        value -> modeToggleHandler.onModeToggled(
                                                GboardSpacebarGestureSettings.SWIPE_MODE_FREE,
                                                value),
                                        buildPreview(
                                                swipeModeFreeTitle,
                                                "settings-previews/spacebargesture/free_direction_order.png",
                                                swipeModeFreeCaption)),
                                new GboardPatchesSettingsContract.ToggleRow(
                                        spacebarChevronsTitle,
                                        spacebarChevronsSummary,
                                        true,
                                        spacebarChevronsEnabled,
                                        spacebarChevronsAction),
                                new GboardPatchesSettingsContract.ToggleRow(
                                        hideGlobeKeyTitle,
                                        hideGlobeKeySummary,
                                        true,
                                        hideGlobeKeyEnabled,
                                        hideGlobeKeyAction)));

        boolean searchModeActive = GboardSpacebarGestureSettings.LONG_PRESS_MODE_WEB_SEARCH_OR_CURSOR
                .equals(GboardSpacebarGestureSettings.normalizeLongPressMode(longPressMode));
        java.util.List<GboardPatchesSettingsContract.Row> longPressRows = new java.util.ArrayList<>();
        longPressRows.add(new GboardPatchesSettingsContract.ToggleRow(
                longPressModeTitle,
                longPressModeSummary,
                true,
                searchModeActive,
                value -> {
                    if (context != null) {
                        GboardSpacebarGestureSettings.writeSpacebarSelectedTextSearchEnabled(
                                context, value);
                    }
                    if (host != null) {
                        GboardPatchesSettingsContract.refresh(host);
                    }
                }));
        longPressRows.add(new GboardPatchesSettingsContract.SelectorRow(
                searchAppTitle,
                searchAppSummary,
                searchAppLabel(selectedSearchApp, visibleApps),
                searchModeActive,
                () -> showSearchAppDialog(host, context, selectedSearchApp, visibleApps)));
        if (searchModeActive && visibleApps != null && !visibleApps.isEmpty()) {
            longPressRows.add(new GboardPatchesSettingsContract.ActionRow(
                    hideSearchAppTitle,
                    hideSearchAppSummary,
                    true,
                    false,
                    () -> showHideSearchAppDialog(host, context, visibleApps))
                    .setRestartExempt(true));
        }
        if (searchModeActive && hiddenApps != null && !hiddenApps.isEmpty()) {
            longPressRows.add(new GboardPatchesSettingsContract.ActionRow(
                    restoreSearchAppsTitle,
                    restoreSearchAppsSummary,
                    true,
                    false,
                    () -> {
                        if (context != null) {
                            GboardSpacebarGestureSettings.restoreAllHiddenSearchApps(context);
                        }
                        if (host != null) {
                            GboardPatchesSettingsContract.refresh(host);
                            GboardPatchesSettingsContract.showMessage(host,
                                    restoreSearchAppsDone);
                        }
                    }).setRestartExempt(true));
        }

        GboardPatchesSettingsContract.Section longPressSection =
                new GboardPatchesSettingsContract.Section(longPressSectionTitle, longPressRows);

        GboardPatchesSettingsContract.Section perAppSection =
                new GboardPatchesSettingsContract.Section(
                        perAppSectionTitle,
                        Arrays.asList(
                                new GboardPatchesSettingsContract.CustomViewRow(
                                        this::buildExperimentalWarningBanner)
                                        .setRestartExempt(true),
                                new GboardPatchesSettingsContract.ToggleRow(
                                        perAppTitle,
                                        perAppSummary,
                                        true,
                                        perAppEnabled,
                                        value -> onPerAppLanguageToggled(host, context, value))
                                        .setRestartRequired(
                                                GboardSpacebarGestureSettings
                                                        .PREF_KEY_PER_APP_LANGUAGE_MEMORY_ENABLED),
                                new GboardPatchesSettingsContract.ActionRow(
                                        perAppResetTitle,
                                        perAppResetSummary(context, perAppCount),
                                        perAppCount > 0,
                                        false,
                                        () -> {
                                            if (context != null) {
                                                GboardPerAppLanguageStore.clear(context);
                                            }
                                            if (host != null) {
                                                GboardPatchesSettingsContract.refresh(host);
                                                GboardPatchesSettingsContract.showMessage(
                                                        host, perAppResetDone);
                                            }
                                        }).setRestartExempt(true)));

        return new GboardPatchesSettingsContract.Screen(
                title,
                badge,
                title,
                summary,
                Collections.emptyList(),
                Arrays.asList(swipeSection, longPressSection, perAppSection));
    }

    private android.view.View buildExperimentalWarningBanner(
            GboardPatchesSettingsContract.FeatureHost host) {
        Context ctx = host.getContext();
        boolean nightMode = (ctx.getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        float density = ctx.getResources().getDisplayMetrics().density;
        int padH = Math.round(16f * density);
        int padV = Math.round(14f * density);

        android.widget.LinearLayout card = new android.widget.LinearLayout(ctx);
        card.setOrientation(android.widget.LinearLayout.VERTICAL);
        card.setPadding(padH, padV, padH, padV);

        android.graphics.drawable.GradientDrawable bg =
                new android.graphics.drawable.GradientDrawable();
        bg.setColor(nightMode ? 0x38F59E0B : 0x24D97706);
        bg.setCornerRadius(Math.round(20f * density));
        bg.setStroke(Math.max(1, Math.round(1.5f * density)),
                nightMode ? 0xCCF59E0B : 0xCCD97706);
        card.setBackground(bg);

        android.widget.TextView badgeView = new android.widget.TextView(ctx);
        badgeView.setText(perAppWarningBadge);
        badgeView.setTextColor(nightMode ? 0xFFFBBF24 : 0xFFB45309);
        badgeView.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 13.5f);
        badgeView.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        badgeView.setLetterSpacing(0.04f);
        android.widget.LinearLayout.LayoutParams badgeLp =
                new android.widget.LinearLayout.LayoutParams(
                        android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                        android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
        badgeLp.bottomMargin = Math.round(6f * density);
        card.addView(badgeView, badgeLp);

        android.widget.TextView bodyView = new android.widget.TextView(ctx);
        bodyView.setText(perAppWarningBanner);
        bodyView.setTextColor(nightMode ? 0xFFFEF3C7 : 0xFF78350F);
        bodyView.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, 13.5f);
        bodyView.setLineSpacing(Math.round(2.5f * density), 1.0f);
        card.addView(bodyView, new android.widget.LinearLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT));
        return card;
    }

    private String perAppResetSummary(Context context, int count) {
        if (count <= 0 || context == null) {
            return perAppResetSummaryEmpty;
        }
        return GboardSettingsText.format(
                context, R.string.gboard_patches_per_app_language_reset_summary_count, count);
    }

    /**
     * Enabling goes through an explanatory confirmation dialog; the preference is written only
     * after "Enable". Disabling is immediate. Remembered languages are kept on disable so the
     * user does not lose them by toggling; they can be cleared explicitly with the reset row.
     */
    private void onPerAppLanguageToggled(
            GboardPatchesSettingsContract.FeatureHost host, Context context, boolean enabled) {
        if (context == null) {
            return;
        }
        if (!enabled) {
            GboardSpacebarGestureSettings.writePerAppLanguageMemoryEnabled(context, false);
            if (host != null) {
                GboardPatchesSettingsContract.refresh(host);
            }
            return;
        }
        Runnable confirm = () -> {
            GboardSpacebarGestureSettings.writePerAppLanguageMemoryEnabled(context, true);
            if (host != null) {
                GboardPatchesSettingsContract.refresh(host);
            }
        };
        Runnable cancel = () -> {
            if (host != null) {
                GboardPatchesSettingsContract.refresh(host);
            }
        };
        if (host instanceof Activity activity
                && GboardPerAppLanguageInfoDialog.show(activity, confirm, cancel)) {
            return;
        }
        confirm.run();
    }

    private String searchAppLabel(String selectedPackage,
            java.util.List<GboardSpacebarWebSearch.SearchAppOption> visibleApps) {
        if (selectedPackage == null
                || GboardSpacebarGestureSettings.SEARCH_APP_AUTO.equals(selectedPackage)) {
            return searchAppAuto;
        }
        if (visibleApps != null) {
            for (GboardSpacebarWebSearch.SearchAppOption option : visibleApps) {
                if (selectedPackage.equals(option.packageName)) {
                    return option.label;
                }
            }
        }
        return selectedPackage;
    }

    private void showSearchAppDialog(GboardPatchesSettingsContract.FeatureHost host,
            Context context, String currentApp,
            java.util.List<GboardSpacebarWebSearch.SearchAppOption> visibleApps) {
        if (host == null || context == null) {
            return;
        }
        java.util.List<String> labels = new java.util.ArrayList<>();
        java.util.List<String> values = new java.util.ArrayList<>();
        labels.add(searchAppAuto);
        values.add(GboardSpacebarGestureSettings.SEARCH_APP_AUTO);
        if (visibleApps != null) {
            for (GboardSpacebarWebSearch.SearchAppOption option : visibleApps) {
                labels.add(option.label);
                values.add(option.packageName);
            }
        }
        if (currentApp != null
                && !GboardSpacebarGestureSettings.SEARCH_APP_AUTO.equals(currentApp)
                && !values.contains(currentApp)) {
            labels.add(currentApp);
            values.add(currentApp);
        }
        GboardPatchesSettingsContract.showChoiceDialog(
                host,
                searchAppTitle,
                labels.toArray(new String[0]),
                values.toArray(new String[0]),
                currentApp,
                "",
                () -> { },
                value -> {
                    GboardSpacebarGestureSettings.writeSpacebarSearchApp(context, value);
                    GboardPatchesSettingsContract.refresh(host);
                });
    }

    private void showHideSearchAppDialog(GboardPatchesSettingsContract.FeatureHost host,
            Context context,
            java.util.List<GboardSpacebarWebSearch.SearchAppOption> visibleApps) {
        if (host == null || context == null || visibleApps == null || visibleApps.isEmpty()) {
            return;
        }
        String[] labels = new String[visibleApps.size()];
        String[] values = new String[visibleApps.size()];
        for (int i = 0; i < visibleApps.size(); i++) {
            labels[i] = visibleApps.get(i).label;
            values[i] = visibleApps.get(i).packageName;
        }
        GboardPatchesSettingsContract.showChoiceDialog(
                host,
                hideSearchAppTitle,
                labels,
                values,
                "",
                "",
                () -> { },
                value -> {
                    GboardSpacebarGestureSettings.hideSearchApp(context, value);
                    GboardPatchesSettingsContract.refresh(host);
                });
    }

    private GboardPatchesSettingsContract.PreviewSpec buildPreview(
            String previewTitle, String assetPath, String caption) {
        return new GboardPatchesSettingsContract.PreviewSpec(
                previewTitle,
                EMPTY_PREVIEW_MESSAGE,
                GboardPatchesSettingsContract.PreviewLayout.STACKED,
                new GboardPatchesSettingsContract.PreviewImage(assetPath, caption));
    }

    private GboardPatchesSettingsContract.Screen errorScreen() {
        return new GboardPatchesSettingsContract.Screen(
                title,
                badge,
                title,
                summary,
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(
                        title,
                        summary,
                        GboardPatchesSettingsContract.StatusTone.WARNING)),
                Collections.emptyList());
    }

    private static String text(Context context, int resourceId) {
        return GboardSettingsText.get(context, resourceId);
    }
}
