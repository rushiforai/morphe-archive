package dev.jason.gboardpatches.extension.secondtoolbar;

import android.app.Activity;
import android.content.*;
import java.util.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;

/** Settings screen for the persistent Second Toolbar Row feature. */
public final class GboardSecondToolbarSettingsFeature implements GboardPatchesSettingsContract.Feature {
    static final int SLIDER_SYNC_PRIMARY_VALUE = GboardSecondToolbarConfig.MIN_VISIBLE_COUNT - 1;
    private final String entryTitle, entrySummary, headerBadge;

    public GboardSecondToolbarSettingsFeature(Context context) {
        this.entryTitle = GboardSettingsText.get(context, R.string.gboard_patches_second_toolbar_title);
        this.entrySummary = GboardSettingsText.get(context, R.string.gboard_patches_second_toolbar_summary);
        this.headerBadge = GboardSettingsText.get(context, R.string.gboard_patches_header_badge);
    }

    @Override public String getEntryTitle() { return entryTitle; }
    @Override public String getEntrySummary() { return entrySummary; }
    @Override public boolean isAvailable(Context context) {
        return GboardPatchesFeatureAvailability.hasFeature(context, GboardPatchesFeatureAvailability.FEATURE_SECOND_TOOLBAR);
    }

    @Override
    public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        if (host == null || host.getContext() == null) {
            return new GboardPatchesSettingsContract.Screen(entryTitle, headerBadge, entryTitle, entrySummary, Collections.emptyList());
        }
        Context context = host.getContext();
        SharedPreferences prefs = GboardPatchesSettings.preferencesOrNull(context);
        GboardSecondToolbarSettings.ensureDefaults(prefs);
        GboardSecondToolbarSettings.Snapshot s = GboardSecondToolbarSettings.read(prefs);
        String posAbove = text(context, R.string.gboard_patches_second_toolbar_position_above), posBelow = text(context, R.string.gboard_patches_second_toolbar_position_below),
                alignLeft = text(context, R.string.gboard_patches_second_toolbar_alignment_left), alignCenter = text(context, R.string.gboard_patches_second_toolbar_alignment_center),
                alignEven = text(context, R.string.gboard_patches_second_toolbar_alignment_even), resetLabel = text(context, R.string.gboard_patches_second_toolbar_editor_reset),
                syncLabel = text(context, R.string.gboard_patches_second_toolbar_visible_count_sync);
        boolean configEnabled = s.enabled || s.toolbarToggleEnabled;

        List<GboardPatchesSettingsContract.Row> generalRows = Arrays.asList(
                new GboardPatchesSettingsContract.ToggleRow(text(context, R.string.gboard_patches_second_toolbar_enabled_title), "", true, s.enabled,
                        v -> { GboardSecondToolbarSettings.writeEnabled(context, v); GboardPatchesSettingsContract.refresh(host); }),
                new GboardPatchesSettingsContract.ToggleRow(text(context, R.string.gboard_patches_second_toolbar_toggle_ap_title),
                        text(context, R.string.gboard_patches_second_toolbar_toggle_ap_summary), true, s.toolbarToggleEnabled,
                        v -> { GboardSecondToolbarSettings.writeToolbarToggleEnabled(context, v); GboardPatchesSettingsContract.refresh(host); })
                        .setRestartRequired(GboardSecondToolbarConfig.PREF_KEY_TOOLBAR_TOGGLE_ENABLED),
                new GboardPatchesSettingsContract.NavigationRow(text(context, R.string.gboard_patches_second_toolbar_edit_buttons_title),
                        text(context, R.string.gboard_patches_second_toolbar_edit_buttons_summary),
                        String.valueOf(s.selectedTokens.size()), configEnabled, () -> {
                    if (context instanceof Activity activity) {
                        GboardSecondToolbarEditorDialog.show(activity, s.selectedTokens, s.catalog, updated -> {
                            GboardSecondToolbarSettings.writeSelectedTokens(context, updated); GboardPatchesSettingsContract.refresh(host);
                        });
                    }
                }));

        String alignLabel = GboardSecondToolbarConfig.ALIGNMENT_CENTER.equals(s.alignment) ? alignCenter
                : GboardSecondToolbarConfig.ALIGNMENT_EVEN.equals(s.alignment) ? alignEven : alignLeft;
        List<GboardPatchesSettingsContract.Row> layoutRows = Arrays.asList(
                choiceRow(host, text(context, R.string.gboard_patches_second_toolbar_position_title), text(context, R.string.gboard_patches_second_toolbar_position_summary),
                        s.positionAbove ? posAbove : posBelow, configEnabled, new String[]{posAbove, posBelow},
                        new String[]{GboardSecondToolbarConfig.POSITION_ABOVE, GboardSecondToolbarConfig.POSITION_BELOW}, s.position,
                        v -> GboardSecondToolbarSettings.writePosition(context, v)),
                choiceRow(host, text(context, R.string.gboard_patches_second_toolbar_alignment_title), text(context, R.string.gboard_patches_second_toolbar_alignment_summary),
                        alignLabel, configEnabled, new String[]{alignLeft, alignCenter, alignEven},
                        new String[]{GboardSecondToolbarConfig.ALIGNMENT_LEFT, GboardSecondToolbarConfig.ALIGNMENT_CENTER, GboardSecondToolbarConfig.ALIGNMENT_EVEN}, s.alignment,
                        v -> GboardSecondToolbarSettings.writeAlignment(context, v)),
                new GboardPatchesSettingsContract.SliderRow(text(context, R.string.gboard_patches_second_toolbar_visible_count_title),
                        text(context, R.string.gboard_patches_second_toolbar_visible_count_summary), SLIDER_SYNC_PRIMARY_VALUE,
                        GboardSecondToolbarConfig.MAX_VISIBLE_COUNT, 1, toVisibleCountSliderValue(s.visibleCount), configEnabled,
                        v -> v <= SLIDER_SYNC_PRIMARY_VALUE ? syncLabel : (v == GboardSecondToolbarConfig.DEFAULT_VISIBLE_COUNT
                                ? GboardSettingsText.format(context, R.string.gboard_patches_second_toolbar_visible_count_default, v) : String.valueOf(v)),
                        v -> GboardSecondToolbarSettings.writeVisibleCount(context, fromVisibleCountSliderValue(v)))
                        .setDefaultValue(GboardSecondToolbarConfig.DEFAULT_VISIBLE_COUNT, resetLabel)
                        .setRangeLabels(syncLabel, String.valueOf(GboardSecondToolbarConfig.MAX_VISIBLE_COUNT)),
                scaleSliderRow(context, R.string.gboard_patches_second_toolbar_icon_size_title, R.string.gboard_patches_second_toolbar_icon_size_summary,
                        GboardSecondToolbarConfig.MIN_ICON_SCALE_PERCENT, GboardSecondToolbarConfig.MAX_ICON_SCALE_PERCENT,
                        GboardSecondToolbarConfig.ICON_SCALE_STEP_PERCENT, GboardSecondToolbarConfig.DEFAULT_ICON_SCALE_PERCENT,
                        s.iconScalePercent, configEnabled, resetLabel, v -> GboardSecondToolbarSettings.writeIconScalePercent(context, v)),
                scaleSliderRow(context, R.string.gboard_patches_second_toolbar_row_height_title, R.string.gboard_patches_second_toolbar_row_height_summary,
                        GboardSecondToolbarConfig.MIN_ROW_HEIGHT_PERCENT, GboardSecondToolbarConfig.MAX_ROW_HEIGHT_PERCENT,
                        GboardSecondToolbarConfig.ROW_HEIGHT_STEP_PERCENT, GboardSecondToolbarConfig.DEFAULT_ROW_HEIGHT_PERCENT,
                        s.rowHeightPercent, configEnabled, resetLabel, v -> GboardSecondToolbarSettings.writeRowHeightPercent(context, v)));

        return new GboardPatchesSettingsContract.Screen(entryTitle, headerBadge, entryTitle, entrySummary, Collections.emptyList(), Arrays.asList(
                new GboardPatchesSettingsContract.Section(text(context, R.string.gboard_patches_second_toolbar_section), generalRows),
                new GboardPatchesSettingsContract.Section(text(context, R.string.gboard_patches_second_toolbar_layout_section), layoutRows)));
    }

    private static GboardPatchesSettingsContract.SelectorRow choiceRow(GboardPatchesSettingsContract.FeatureHost host, String title, String summary,
            String curLabel, boolean en, String[] labels, String[] values, String curVal, GboardPatchesSettingsContract.StringValueConsumer onSelect) {
        return new GboardPatchesSettingsContract.SelectorRow(title, summary, curLabel, en,
                () -> GboardPatchesSettingsContract.showChoiceDialog(host, title, labels, values, curVal, null, null,
                        selected -> { onSelect.accept(selected); GboardPatchesSettingsContract.refresh(host); }));
    }

    private static GboardPatchesSettingsContract.Row scaleSliderRow(Context ctx, int titleId, int summaryId, int min, int max, int step, int def,
            int cur, boolean en, String resetLabel, GboardPatchesSettingsContract.IntValueConsumer onChange) {
        return new GboardPatchesSettingsContract.SliderRow(text(ctx, titleId), text(ctx, summaryId), min, max, step, cur, en,
                p -> GboardSettingsText.format(ctx, p == def ? R.string.gboard_patches_second_toolbar_scale_auto : R.string.gboard_patches_second_toolbar_scale_percent, p),
                onChange).setDefaultValue(def, resetLabel)
                .setRangeLabels(GboardSettingsText.format(ctx, R.string.gboard_patches_second_toolbar_scale_percent, min),
                        GboardSettingsText.format(ctx, R.string.gboard_patches_second_toolbar_scale_percent, max));
    }

    static int toVisibleCountSliderValue(int stored) {
        int safe = GboardSecondToolbarConfig.sanitizeVisibleCount(stored);
        return safe == GboardSecondToolbarConfig.VISIBLE_COUNT_MATCH_PRIMARY ? SLIDER_SYNC_PRIMARY_VALUE : safe;
    }

    static int fromVisibleCountSliderValue(int sliderValue) {
        return sliderValue <= SLIDER_SYNC_PRIMARY_VALUE ? GboardSecondToolbarConfig.VISIBLE_COUNT_MATCH_PRIMARY
                : GboardSecondToolbarConfig.sanitizeVisibleCount(sliderValue);
    }

    private static String text(Context context, int id) { return GboardSettingsText.get(context, id); }
}
