package app.saketh.extension.controls;

import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import app.saketh.extension.navigation.BottomBarStyle;
import java.util.Arrays;

/** Style controls for the Bottom bar style patch. */
final class BottomBarControls {
    private static final String[] MODES = {BottomBarStyle.ALWAYS, BottomBarStyle.SELECTED, BottomBarStyle.NEVER};
    private static final String[] NAMES = {"Always", "Selected tab only", "Never (icons only)"};

    private final ControlsUi ui;
    private final Runnable changed;
    private SeekBar slider;
    private TextView heightValue;
    private boolean refreshing;

    private BottomBarControls(ControlsUi ui, Runnable changed) {
        this.ui = ui;
        this.changed = changed;
    }

    static void add(LinearLayout parent, ControlsUi ui, Runnable changed) {
        new BottomBarControls(ui, changed).build(parent);
    }

    static String summary() {
        String labels = BottomBarStyle.NEVER.equals(BottomBarStyle.labels()) ? "Icons only"
                : BottomBarStyle.SELECTED.equals(BottomBarStyle.labels()) ? "Selected label" : "Labels";
        int height = BottomBarStyle.savedHeight();
        return (BottomBarStyle.floating() ? "Floating · " : "") + labels + " · "
                + (height == 0 ? "Automatic height" : height + " dp");
    }

    private void build(LinearLayout parent) {
        LinearLayout card = ui.card(parent);
        boolean floating = BottomBarStyle.floating();
        Switch enabled = ui.switchRow(card, "Floating bar", "Raise the phone bar above the bottom edge.", floating, true);
        LinearLayout motion = ui.column();
        card.addView(motion);
        ui.divider(motion);
        ui.switchRow(motion, "Shrink while scrolling", "Hide labels and shrink the bar as you scroll down.",
                BottomBarStyle.shrinkWhileScrolling(), true).setOnCheckedChangeListener((button, checked) -> {
            PatchSettings.preferences().edit().putBoolean(BottomBarStyle.SHRINK, checked).apply();
            changed.run();
        });
        motion.setVisibility(floating ? View.VISIBLE : View.GONE);
        enabled.setOnCheckedChangeListener((button, checked) -> {
            PatchSettings.preferences().edit().putBoolean(BottomBarStyle.FLOATING, checked).apply();
            motion.setVisibility(checked ? View.VISIBLE : View.GONE);
            refresh();
            changed.run();
        });
        ui.divider(card);
        TextView labels = ui.valueRow(card, "Labels", "Text under the bottom bar icons.", value -> chooseLabels(value));
        labels.setText(name(BottomBarStyle.labels()));
        ui.divider(card);

        LinearLayout height = ui.column();
        height.setPadding(ui.dp(16), ui.dp(14), ui.dp(16), ui.dp(12));
        LinearLayout header = new LinearLayout(ui.context);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(ui.text("Bar height", 16, ui.text, true), new LinearLayout.LayoutParams(0, -2, 1));
        heightValue = ui.text("", 14, ui.accent, true);
        header.addView(heightValue);
        height.addView(header);
        TextView detail = ui.text("Automatic follows WebNovel and gets shorter without labels.", 13, ui.muted, false);
        detail.setPadding(0, ui.dp(3), 0, ui.dp(4));
        height.addView(detail);

        slider = new SeekBar(ui.context);
        slider.setMax(BottomBarStyle.MAX - BottomBarStyle.MIN_ICONS_ONLY);
        slider.setProgressTintList(ColorStateList.valueOf(ui.accent));
        slider.setThumbTintList(ColorStateList.valueOf(ui.accent));
        slider.setProgressBackgroundTintList(ColorStateList.valueOf(ui.border));
        slider.setContentDescription("Bottom bar height");
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                if (refreshing || !fromUser) return;
                // Labels need room: the slider stops at the smallest height the label choice allows.
                int dp = Math.max(BottomBarStyle.minimumHeight(), BottomBarStyle.MIN_ICONS_ONLY + progress);
                PatchSettings.preferences().edit().putInt(BottomBarStyle.HEIGHT, dp).apply();
                refresh();
            }
            @Override public void onStartTrackingTouch(SeekBar bar) {}
            @Override public void onStopTrackingTouch(SeekBar bar) { changed.run(); }
        });
        LinearLayout.LayoutParams sliderParams = new LinearLayout.LayoutParams(-1, ui.dp(48));
        height.addView(slider, sliderParams);

        Button automatic = ui.button("Use automatic height", false);
        automatic.setOnClickListener(view -> {
            PatchSettings.preferences().edit().remove(BottomBarStyle.HEIGHT).apply();
            refresh();
            changed.run();
        });
        LinearLayout.LayoutParams automaticParams = new LinearLayout.LayoutParams(-2, -2);
        automaticParams.gravity = Gravity.END;
        height.addView(automatic, automaticParams);
        card.addView(height);
        refresh();
    }

    private void chooseLabels(TextView value) {
        int current = Arrays.asList(MODES).indexOf(BottomBarStyle.labels());
        new AlertDialog.Builder(ui.context).setTitle("Labels")
                .setSingleChoiceItems(NAMES, current, (dialog, which) -> {
                    PatchSettings.preferences().edit().putString(BottomBarStyle.LABELS, MODES[which]).apply();
                    value.setText(NAMES[which]);
                    refresh();
                    changed.run();
                    dialog.dismiss();
                }).setNegativeButton(android.R.string.cancel, null).show();
    }

    private void refresh() {
        int saved = BottomBarStyle.savedHeight();
        int shown = saved == 0 ? BottomBarStyle.heightDp(64) : BottomBarStyle.heightDp(saved);
        heightValue.setText(saved == 0 ? "Automatic · " + shown + " dp" : shown + " dp");
        refreshing = true;
        slider.setProgress(shown - BottomBarStyle.MIN_ICONS_ONLY);
        refreshing = false;
    }

    private static String name(String mode) {
        return NAMES[Math.max(0, Arrays.asList(MODES).indexOf(mode))];
    }
}
