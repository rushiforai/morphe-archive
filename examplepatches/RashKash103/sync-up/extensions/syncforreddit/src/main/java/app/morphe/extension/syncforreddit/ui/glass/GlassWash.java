package app.morphe.extension.syncforreddit.ui.glass;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.preference.Preference;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.ui.theme.PanePreview;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;
import app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen;

/**
 * How strong the wash is: a scale from nothing to vivid, with its presets beneath it. The
 * wash follows the slider as it is dragged, so the page behind the dialog shows each step.
 */
final class GlassWash {
    private static final String KEY = GlassConfig.PREFIX + "_wash_amount";

    private GlassWash() {}

    /** Called as the glass look's page loads its rows. */
    static void settle(pa.d screen) {
        try {
            Preference row = screen.y(KEY);
            if (row == null) return;
            row.D0(says(GlassConfig.washAmount()));
            row.A0(tapped -> {
                Activity activity = activityOf(tapped.k());
                if (activity != null) choose(activity, tapped);
                return true;
            });
        } catch (Throwable ex) {
            Logger.printInfo(() -> "glass: could not settle the wash row: " + ex);
        }
    }

    /** @return The amount as the row says it, with the preset it is, where it is one. */
    private static String says(int amount) {
        for (int at = 0; at < GlassConfig.WASH_PRESETS.length; at++) {
            if (GlassConfig.WASH_PRESETS[at] == amount) {
                return GlassConfig.WASH_NAMES[at] + " (" + amount + "%)";
            }
        }
        return amount + "%";
    }

    private static void choose(Activity activity, Preference row) {
        float density = activity.getResources().getDisplayMetrics().density;
        int text = new TextView(activity).getCurrentTextColor();
        int was = GlassConfig.washAmount();

        LinearLayout column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        int side = Math.round(24 * density);
        column.setPadding(side, Math.round(8 * density), side, 0);

        TextView value = new TextView(activity);
        value.setTextColor(text);
        value.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        value.setGravity(Gravity.CENTER);
        value.setText(says(was));
        column.addView(value);

        SeekBar slider = new SeekBar(activity);
        slider.setMax(100);
        slider.setProgress(was);
        LinearLayout.LayoutParams sliderAt = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        sliderAt.topMargin = Math.round(12 * density);
        column.addView(slider, sliderAt);

        LinearLayout presets = new LinearLayout(activity);
        presets.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams presetsAt = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        presetsAt.topMargin = Math.round(16 * density);
        presetsAt.bottomMargin = Math.round(8 * density);
        column.addView(presets, presetsAt);

        for (int at = 0; at < GlassConfig.WASH_PRESETS.length; at++) {
            int amount = GlassConfig.WASH_PRESETS[at];
            TextView preset = new TextView(activity);
            preset.setText(GlassConfig.WASH_NAMES[at]);
            preset.setTextColor(text);
            preset.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            preset.setGravity(Gravity.CENTER);
            int pad = Math.round(8 * density);
            preset.setPadding(0, pad, 0, pad);
            GradientDrawable chip = new GradientDrawable();
            chip.setCornerRadius(999 * density);
            chip.setColor((text & 0x00FFFFFF) | 0x14000000);
            preset.setBackground(chip);
            preset.setOnClickListener(tapped -> slider.setProgress(amount));
            LinearLayout.LayoutParams presetAt = new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            presetAt.leftMargin = Math.round(3 * density);
            presetAt.rightMargin = Math.round(3 * density);
            presets.addView(preset, presetAt);
        }

        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int amount, boolean fromUser) {
                value.setText(says(amount));
                row.D0(says(amount));
                SyncUpSettings.store().edit().putInt(KEY, amount).apply();
                GlassConfig.read();
                PanePreview.redrawGlass();
            }

            @Override public void onStartTrackingTouch(SeekBar bar) {}
            @Override public void onStopTrackingTouch(SeekBar bar) {}
        });

        OnScreen.show(new AlertDialog.Builder(activity)
                .setTitle("Wash strength")
                .setView(column)
                .setPositiveButton("Done", null)
                .setNegativeButton("Cancel", (dialog, which) -> {
                    SyncUpSettings.store().edit().putInt(KEY, was).apply();
                    row.D0(says(was));
                    GlassConfig.read();
                    PanePreview.redrawGlass();
                }));
    }

    private static Activity activityOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }
}
