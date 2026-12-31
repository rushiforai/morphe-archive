package app.morphe.extension.maps.patches;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;

/**
 * The "BYD battery on arrival" row in Maps Settings, on BYD cars only: what the car reports, and the one adjustment for a
 * car or a driver that uses more or less than the standard.
 */
final class BydBatterySettings {
    private static final String TAG = "MorpheBydBattery";
    private static final String KEY = "morphe_byd_battery", TITLE = "BYD battery on arrival";
    private static final int STEP = 5, LEAST = -20, MOST = 30;
    private static WeakReference<AlertDialog> active = new WeakReference<>(null);

    private BydBatterySettings() {
    }

    static void attach(Object fragment, String schema) {
        MapsSettingsRows.add(fragment, schema, KEY, TITLE, activity -> BydBatteryPatch.available() ? summary() : null,
                BydBatterySettings::open);
    }

    private static String summary() {
        return "Energy use: " + level();
    }

    private static String level() {
        int percent = BydBatteryPatch.energyUse();
        return percent == 0 ? "Standard" : (percent > 0 ? "+" : "\u2212") + Math.abs(percent) + "%";
    }

    private static void open(Activity activity, Context mapsContext, MapsSettingsRows.Row row) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        try {
            AlertDialog prior = active.get();
            if (prior != null && prior.isShowing()) return;
            Context context = MapsSettingsRows.dialogContext(activity, mapsContext);
            int padding = Math.round(20 * context.getResources().getDisplayMetrics().density);
            LinearLayout body = new LinearLayout(context);
            body.setOrientation(LinearLayout.VERTICAL);
            body.setPadding(padding, padding / 2, padding, 0);
            body.addView(text(context, BydBatteryPatch.status(), 14));
            TextView heading = text(context, "Energy use", 16);
            heading.setPadding(0, padding, 0, 0);
            body.addView(heading);
            TextView value = text(context, level(), 20);
            value.setGravity(Gravity.CENTER);
            Button less = button(context, "\u2212", "Less energy"), more = button(context, "+", "More energy");
            View.OnClickListener change = view -> {
                int percent = BydBatteryPatch.energyUse() + (view == more ? STEP : -STEP);
                if (percent < LEAST || percent > MOST) return;
                BydBatteryPatch.setEnergyUse(percent);
                value.setText(level());
                less.setEnabled(percent > LEAST);
                more.setEnabled(percent < MOST);
                row.summary(summary());
            };
            less.setEnabled(BydBatteryPatch.energyUse() > LEAST);
            more.setEnabled(BydBatteryPatch.energyUse() < MOST);
            less.setOnClickListener(change);
            more.setOnClickListener(change);
            LinearLayout line = new LinearLayout(context);
            line.setGravity(Gravity.CENTER_VERTICAL);
            line.addView(less);
            line.addView(value, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
            line.addView(more);
            body.addView(line);
            body.addView(text(context, "If you arrive with less battery than Maps showed, press +. If you arrive with more, "
                    + "press \u2212. It applies from the next route.", 14));
            AlertDialog dialog = new AlertDialog.Builder(context)
                    .setTitle(TITLE)
                    .setView(body)
                    .setPositiveButton("Close", null)
                    .create();
            dialog.setOnDismissListener(ignored -> {
                if (active.get() == dialog) active = new WeakReference<>(null);
            });
            active = new WeakReference<>(dialog);
            dialog.show();
        } catch (Throwable error) {
            Log.w(TAG, "dialog_unavailable", error);
        }
    }

    private static TextView text(Context context, String content, int size) {
        TextView view = new TextView(context);
        view.setText(content);
        view.setTextSize(size);
        return view;
    }

    private static Button button(Context context, String label, String description) {
        Button button = new Button(context);
        button.setText(label);
        button.setTextSize(24);
        button.setContentDescription(description);
        return button;
    }
}
