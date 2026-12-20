package dev.jason.gboardpatches.extension.roundedkeyboard;

import android.content.*;
import android.util.Log;
import java.util.*;
import dev.jason.gboardpatches.extension.R;
import dev.jason.gboardpatches.extension.settings.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract.*;

public final class GboardRoundedKeyboardSettingsFeature implements Feature {
    private static final String TAG = "GboardPatches";
    private final Context ctx;
    public GboardRoundedKeyboardSettingsFeature(Context context) { this.ctx = context; }

    @Override public String getEntryTitle() { return t(R.string.gboard_patches_rounded_keyboard_title); }
    @Override public String getEntrySummary() { return t(R.string.gboard_patches_rounded_keyboard_summary); }
    @Override public boolean isAvailable(Context c) {
        return GboardPatchesFeatureAvailability.hasFeature(c, GboardPatchesFeatureAvailability.FEATURE_ROUNDED_KEYBOARD_PANEL);
    }

    @Override public Screen buildScreen(FeatureHost host) {
        try {
            if (host == null || host.getContext() == null) return errorScreen();
            SharedPreferences p = GboardPatchesSettings.preferences(host.getContext());
            GboardRoundedKeyboardSettings.ensureDefaults(p);
            GboardRoundedKeyboardConfig snap = GboardRoundedKeyboardSettings.readSnapshot(p);
            return buildScreenForState(snap, v -> completeWrite(host, GboardRoundedKeyboardSettings.writeEnabled(p, v)),
                    () -> showModeDialog(host, p, snap.getMode()), () -> showRadiusDialog(host, p, true, snap.getTopRadiusDp()),
                    () -> showRadiusDialog(host, p, false, snap.getBottomRadiusDp()),
                    () -> completeWrite(host, GboardRoundedKeyboardSettings.restoreDefaultRadii(p)));
        } catch (Throwable failure) { Log.w(TAG, "Failed to render rounded keyboard settings", failure); return errorScreen(); }
    }

    Screen buildScreenForState(GboardRoundedKeyboardConfig snap, ToggleAction toggleAction,
            Runnable modeAction, Runnable topAction, Runnable bottomAction, Runnable resetAction) {
        boolean en = snap.isEnabled(); GboardRoundedKeyboardConfig.Mode mode = snap.getMode();
        List<Row> rows = Arrays.asList(
                new ToggleRow(t(R.string.gboard_patches_rounded_keyboard_enabled_title), t(R.string.gboard_patches_rounded_keyboard_enabled_summary),
                        true, en, toggleAction).setRestartRequired(GboardRoundedKeyboardSettings.PREF_KEY_ENABLED),
                new SelectorRow(t(R.string.gboard_patches_rounded_keyboard_mode_title), t(R.string.gboard_patches_rounded_keyboard_mode_summary),
                        modeLabels()[mode.ordinal()], en, modeAction).setRestartRequired(GboardRoundedKeyboardSettings.PREF_KEY_MODE),
                new SelectorRow(t(R.string.gboard_patches_rounded_keyboard_top_radius_title), t(R.string.gboard_patches_rounded_keyboard_top_radius_summary),
                        radiusLabel(snap.getTopRadiusDp()), en && mode != GboardRoundedKeyboardConfig.Mode.BOTTOM, topAction)
                        .setRestartRequired(GboardRoundedKeyboardSettings.PREF_KEY_TOP_RADIUS_DP),
                new SelectorRow(t(R.string.gboard_patches_rounded_keyboard_bottom_radius_title), t(R.string.gboard_patches_rounded_keyboard_bottom_radius_summary),
                        radiusLabel(snap.getBottomRadiusDp()), en && mode != GboardRoundedKeyboardConfig.Mode.TOP, bottomAction)
                        .setRestartRequired(GboardRoundedKeyboardSettings.PREF_KEY_BOTTOM_RADIUS_DP));
        Row reset = new DangerRow(t(R.string.gboard_patches_rounded_keyboard_reset_title), t(R.string.gboard_patches_rounded_keyboard_reset_summary),
                true, resetAction, t(R.string.gboard_patches_rounded_keyboard_reset_confirm_title),
                t(R.string.gboard_patches_rounded_keyboard_reset_confirm_message));
        return new Screen(getEntryTitle(), t(R.string.gboard_patches_header_badge), getEntryTitle(), "", Collections.emptyList(), Arrays.asList(
                new Section(t(R.string.gboard_patches_rounded_keyboard_section), rows),
                new Section(t(R.string.gboard_patches_rounded_keyboard_advanced_section), null, SectionStyle.ADVANCED, Collections.singletonList(reset))),
                RefreshPolicy.none(), PanelStyle.FLAT);
    }

    private void showModeDialog(FeatureHost host, SharedPreferences p, GboardRoundedKeyboardConfig.Mode cur) {
        GboardPatchesSettingsContract.showChoiceDialog(host, t(R.string.gboard_patches_rounded_keyboard_mode_dialog_title),
                modeLabels(), new String[] {"all", "top", "bottom"}, cur.storedValue(), "__unused__", () -> {}, val -> {
                    GboardRoundedKeyboardConfig.Mode req = GboardRoundedKeyboardConfig.Mode.fromStoredValue(val);
                    if (req != null) completeWrite(host, GboardRoundedKeyboardSettings.writeMode(p, req));
                });
    }

    private void showRadiusDialog(FeatureHost host, SharedPreferences p, boolean top, int curDp) {
        GboardPatchesSettingsContract.showTextInputDialog(host, t(top ? R.string.gboard_patches_rounded_keyboard_top_radius_dialog_title
                : R.string.gboard_patches_rounded_keyboard_bottom_radius_dialog_title), t(R.string.gboard_patches_rounded_keyboard_radius_dialog_hint),
                Integer.toString(curDp), val -> { int dp = parseRadiusDp(val); completeWrite(host, top
                        ? GboardRoundedKeyboardSettings.writeTopRadiusDp(p, dp) : GboardRoundedKeyboardSettings.writeBottomRadiusDp(p, dp)); });
    }

    int parseRadiusDp(String value) {
        int parsed;
        try { parsed = Integer.parseInt(value == null ? "" : value.trim()); }
        catch (NumberFormatException f) { throw new IllegalArgumentException(t(R.string.gboard_patches_rounded_keyboard_radius_dialog_error)); }
        if (parsed < GboardRoundedKeyboardConfig.MIN_RADIUS_DP || parsed > GboardRoundedKeyboardConfig.MAX_RADIUS_DP) {
            throw new IllegalArgumentException(t(R.string.gboard_patches_rounded_keyboard_radius_dialog_error));
        }
        return parsed;
    }

    private String[] modeLabels() {
        return new String[] {t(R.string.gboard_patches_rounded_keyboard_mode_all),
                t(R.string.gboard_patches_rounded_keyboard_mode_top), t(R.string.gboard_patches_rounded_keyboard_mode_bottom)};
    }

    private String radiusLabel(int dp) { return ctx == null ? dp + " dp" : GboardSettingsText.format(ctx, R.string.gboard_patches_rounded_keyboard_radius_value, dp); }
    private static void completeWrite(FeatureHost host, boolean ok) { if (!ok) Log.w(TAG, "Failed to persist rounded keyboard settings"); else GboardPatchesSettingsContract.refresh(host); }

    private Screen errorScreen() {
        return new Screen(getEntryTitle(), t(R.string.gboard_patches_header_badge), getEntryTitle(), "",
                Collections.singletonList(new StatusBlock(t(R.string.gboard_patches_rounded_keyboard_error_title),
                        t(R.string.gboard_patches_rounded_keyboard_error_summary), StatusTone.WARNING)), Collections.emptyList());
    }

    private String t(int id) { return GboardSettingsText.get(ctx, id); }
}
