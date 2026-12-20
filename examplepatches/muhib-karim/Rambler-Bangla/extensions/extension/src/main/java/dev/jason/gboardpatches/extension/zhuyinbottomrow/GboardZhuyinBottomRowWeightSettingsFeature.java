package dev.jason.gboardpatches.extension.zhuyinbottomrow;

import android.content.*;
import android.util.Log;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;
import java.util.*;
import static dev.jason.gboardpatches.extension.zhuyinbottomrow.GboardZhuyinBottomRowWeightSettings.*;

public final class GboardZhuyinBottomRowWeightSettingsFeature implements GboardPatchesSettingsContract.Feature {
    private static final String TAG = "GboardPatches", PREVIEW_IMAGE_ENABLED = "settings-previews/zhuyinbottomrow/enabled.png";
    private static final int[] SLOT_TITLE_RES = {
            R.string.gboard_patches_zhuyin_bottom_row_weight_switch_to_symbol_title,
            R.string.gboard_patches_zhuyin_bottom_row_weight_a02_title,
            R.string.gboard_patches_zhuyin_bottom_row_weight_switch_to_next_language_title,
            R.string.gboard_patches_zhuyin_bottom_row_weight_space_title,
            R.string.gboard_patches_zhuyin_bottom_row_weight_a06_title,
            R.string.gboard_patches_zhuyin_bottom_row_weight_a08_title,
            R.string.gboard_patches_zhuyin_bottom_row_weight_ime_action_title
    };
    private final Context stringContext;
    public GboardZhuyinBottomRowWeightSettingsFeature(Context context) { this.stringContext = context; }
    private String t(int resId) { return GboardSettingsText.get(stringContext, resId); }

    @Override public String getEntryTitle() { return t(R.string.gboard_patches_zhuyin_bottom_row_title); }
    @Override public String getEntrySummary() { return t(R.string.gboard_patches_zhuyin_bottom_row_summary); }
    @Override public boolean isAvailable(Context ctx) {
        return GboardPatchesFeatureAvailability.hasFeature(ctx, GboardPatchesFeatureAvailability.FEATURE_ZHUYIN_BOTTOM_ROW_WEIGHT);
    }

    @Override public GboardPatchesSettingsContract.Screen buildScreen(GboardPatchesSettingsContract.FeatureHost host) {
        try {
            if (host == null || host.getContext() == null) return buildErrorScreen();
            Context ctx = host.getContext(); SharedPreferences prefs = preferences(ctx); ensureDefaults(prefs);
            boolean enabled = readEnabled(prefs);
            int[] cur = {readWeightSwitchToSymbol(prefs), readWeightA02(prefs), readWeightSwitchToNextLanguage(prefs),
                    readWeightSpace(prefs), readWeightA06(prefs), readWeightA08(prefs), readWeightImeAction(prefs)};
            List<GboardPatchesSettingsContract.Row> behaviorRows = Collections.singletonList(
                    new GboardPatchesSettingsContract.ToggleRow(
                            t(R.string.gboard_patches_zhuyin_bottom_row_enabled_title),
                            t(R.string.gboard_patches_zhuyin_bottom_row_enabled_summary), true, enabled,
                            value -> writeEnabled(ctx, value),
                            new GboardPatchesSettingsContract.PreviewSpec(getEntryTitle(), "",
                                    new GboardPatchesSettingsContract.PreviewImage(PREVIEW_IMAGE_ENABLED, ""))));
            List<GboardPatchesSettingsContract.Row> weightRows = new ArrayList<>(SLOT_TITLE_RES.length);
            String sumTpl = t(R.string.gboard_patches_zhuyin_bottom_row_weight_summary),
                    valTpl = t(R.string.gboard_patches_zhuyin_bottom_row_weight_value),
                    defTpl = t(R.string.gboard_patches_zhuyin_bottom_row_weight_value_default);
            for (int i = 0; i < SLOT_TITLE_RES.length; i++) {
                String title = t(SLOT_TITLE_RES[i]), key = WEIGHT_KEYS[i]; int w = cur[i], def = DEFAULT_WEIGHTS[i];
                weightRows.add(new GboardPatchesSettingsContract.SelectorRow(
                        title, String.format(Locale.US, sumTpl, def), String.format(Locale.US, w == def ? defTpl : valTpl, w),
                        enabled, () -> showWeightDialog(host, title, w, key)));
            }
            List<GboardPatchesSettingsContract.Row> advancedRows = Arrays.asList(
                    presetRow(host, enabled, true, R.string.gboard_patches_zhuyin_bottom_row_apply_recommended_title,
                            R.string.gboard_patches_zhuyin_bottom_row_apply_recommended_summary,
                            R.string.gboard_patches_zhuyin_bottom_row_apply_recommended_confirm_title,
                            R.string.gboard_patches_zhuyin_bottom_row_apply_recommended_confirm_message),
                    presetRow(host, enabled, false, R.string.gboard_patches_zhuyin_bottom_row_reset_title,
                            R.string.gboard_patches_zhuyin_bottom_row_reset_summary,
                            R.string.gboard_patches_zhuyin_bottom_row_reset_confirm_title,
                            R.string.gboard_patches_zhuyin_bottom_row_reset_confirm_message));
            return new GboardPatchesSettingsContract.Screen(
                    getEntryTitle(), t(R.string.gboard_patches_header_badge), getEntryTitle(),
                    t(R.string.gboard_patches_zhuyin_bottom_row_header_summary), Collections.emptyList(),
                    Arrays.asList(
                            new GboardPatchesSettingsContract.Section(t(R.string.gboard_patches_zhuyin_bottom_row_section_behavior), behaviorRows),
                            new GboardPatchesSettingsContract.Section(t(R.string.gboard_patches_zhuyin_bottom_row_section_weights), weightRows),
                            new GboardPatchesSettingsContract.Section(t(R.string.gboard_patches_zhuyin_bottom_row_section_advanced),
                                    null, GboardPatchesSettingsContract.SectionStyle.ADVANCED, advancedRows)),
                    GboardPatchesSettingsContract.RefreshPolicy.none(), GboardPatchesSettingsContract.PanelStyle.FLAT);
        } catch (Throwable throwable) { Log.w(TAG, "Failed to render Zhuyin bottom row weight settings screen", throwable); return buildErrorScreen(); }
    }

    private GboardPatchesSettingsContract.DangerRow presetRow(GboardPatchesSettingsContract.FeatureHost host,
            boolean enabled, boolean rec, int title, int summary, int cTitle, int cMsg) {
        return new GboardPatchesSettingsContract.DangerRow(t(title), t(summary), enabled,
                () -> applyPreset(host, rec), t(cTitle), t(cMsg));
    }

    private void showWeightDialog(GboardPatchesSettingsContract.FeatureHost host, String rowTitle, int currentWeight, String prefKey) {
        if (host == null || host.getContext() == null) return;
        GboardPatchesSettingsContract.showTextInputDialog(host,
                String.format(Locale.US, t(R.string.gboard_patches_zhuyin_bottom_row_dialog_title), rowTitle),
                t(R.string.gboard_patches_zhuyin_bottom_row_dialog_hint), Integer.toString(currentWeight), value -> {
                    int parsed = parseWeightValue(value);
                    if (!writeWeight(preferences(host.getContext()), prefKey, parsed)) {
                        throw new IllegalStateException("Failed to save Zhuyin bottom row weight");
                    }
                    safeRefresh(host);
                });
    }

    private int parseWeightValue(String value) {
        String error = t(R.string.gboard_patches_zhuyin_bottom_row_dialog_error);
        if (value == null) throw new IllegalArgumentException(error);
        try { int parsed = Integer.parseInt(value.trim()); if (parsed >= MIN_WEIGHT && parsed <= MAX_WEIGHT) return parsed; }
        catch (NumberFormatException ignored) {}
        throw new IllegalArgumentException(error);
    }

    private GboardPatchesSettingsContract.Screen buildErrorScreen() {
        return new GboardPatchesSettingsContract.Screen(
                getEntryTitle(), t(R.string.gboard_patches_header_badge), getEntryTitle(),
                t(R.string.gboard_patches_zhuyin_bottom_row_header_summary),
                Collections.singletonList(new GboardPatchesSettingsContract.StatusBlock(
                        t(R.string.gboard_patches_zhuyin_bottom_row_error_title),
                        t(R.string.gboard_patches_zhuyin_bottom_row_error_summary), GboardPatchesSettingsContract.StatusTone.WARNING)),
                Collections.emptyList());
    }

    private static void applyPreset(GboardPatchesSettingsContract.FeatureHost host, boolean recommended) {
        if (host == null || host.getContext() == null) return;
        try { if (recommended) writeRecommendedWeights(host.getContext()); else writeDefaultWeights(host.getContext()); }
        catch (Throwable throwable) { Log.w(TAG, "Failed to update Zhuyin bottom row weights", throwable); }
        safeRefresh(host);
    }

    private static void safeRefresh(GboardPatchesSettingsContract.FeatureHost host) {
        if (host == null) return;
        try { GboardPatchesSettingsContract.refresh(host); }
        catch (Throwable throwable) { Log.w(TAG, "Failed to refresh Zhuyin bottom row weight settings", throwable); }
    }
}
