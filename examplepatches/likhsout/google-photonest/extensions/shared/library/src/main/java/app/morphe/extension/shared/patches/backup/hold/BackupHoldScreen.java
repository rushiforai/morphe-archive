package app.morphe.extension.shared.patches.backup.hold;

import android.app.Activity;
import android.content.Context;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.settings.MorpheUiPrimitives;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme;

/** Material 3 dialog for Backup delay &amp; guards. Every change applies at once and can be undone here. */
public final class BackupHoldScreen {

    private static final String NOTE = "Applies to automatic backup only. Backing up a single item by hand is not held. "
            + "Google Photos uploads held items the next time it checks for backup work, so the wait can be longer than the delay you pick. "
            + "While items are held, Photos may say backup is complete.";

    private BackupHoldScreen() {}

    public static void show(Activity activity, Theme theme, Runnable onUpdated) {
        float d = activity.getResources().getDisplayMetrics().density;
        ScrollView scroll = MorpheUiPrimitives.fadedScroll(activity, d, 420);
        LinearLayout layout = MorpheUiPrimitives.pad(MorpheUiPrimitives.col(activity),
                MorpheUiPrimitives.dp(d, 18), MorpheUiPrimitives.dp(d, 4),
                MorpheUiPrimitives.dp(d, 18), MorpheUiPrimitives.dp(d, 12));
        scroll.addView(layout);

        TextView status = MorpheUiPrimitives.bodyTv(activity, "", 12.5f, theme.textPrimary);
        layout.addView(status, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                0, 0, 0, MorpheUiPrimitives.dp(d, 12)));

        layout.addView(MorpheUiPrimitives.mediumTv(activity, "Hold new photos and videos for", 14.5f, theme.textPrimary));
        layout.addView(MorpheUiPrimitives.tv(activity, "Gives you time to delete unwanted shots before they upload", 12f, theme.textSecondary));
        LinearLayout chips = MorpheUiPrimitives.row(activity);
        layout.addView(chips, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                0, MorpheUiPrimitives.dp(d, 8), 0, MorpheUiPrimitives.dp(d, 8)));

        final Switch[] switches = new Switch[2];
        final Runnable[] refresh = new Runnable[1];
        refresh[0] = () -> {
            chips.removeAllViews();
            int current = BackupHold.delayMinutes(activity);
            for (int choice : BackupHoldPlanner.DELAY_CHOICES) {
                final int minutes = choice;
                TextView chip = MorpheUiPrimitives.createChipPill(activity, d, theme, BackupHoldPlanner.chipLabel(minutes),
                        minutes == current, () -> {
                            BackupHold.setDelayMinutes(activity, minutes);
                            refresh[0].run();
                        });
                // Five chips share the row, so the stock 14 dp side padding leaves too little room for the label.
                chip.setPadding(MorpheUiPrimitives.dp(d, 4), chip.getPaddingTop(), MorpheUiPrimitives.dp(d, 4), chip.getPaddingBottom());
                chips.addView(chip, MorpheUiPrimitives.margins(
                        MorpheUiPrimitives.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f), 0, 0,
                        minutes == BackupHoldPlanner.DELAY_CHOICES[BackupHoldPlanner.DELAY_CHOICES.length - 1] ? 0 : MorpheUiPrimitives.dp(d, 6), 0));
            }
            if (switches[0] != null && switches[0].isChecked() != BackupHold.isWifiOnly(activity)) switches[0].setChecked(BackupHold.isWifiOnly(activity));
            if (switches[1] != null && switches[1].isChecked() != BackupHold.isChargingOnly(activity)) switches[1].setChecked(BackupHold.isChargingOnly(activity));
            updateStatus(activity, status);
            if (onUpdated != null) onUpdated.run();
        };

        switches[0] = MorpheUiPrimitives.addSwitchRow(activity, layout, d, theme, "Wi-Fi only",
                "Automatic backup waits while the phone is not on Wi-Fi", BackupHold.isWifiOnly(activity), 8,
                checked -> { if (checked != BackupHold.isWifiOnly(activity)) { BackupHold.setWifiOnly(activity, checked); refresh[0].run(); } });
        switches[1] = MorpheUiPrimitives.addSwitchRow(activity, layout, d, theme, "Charging only",
                "Automatic backup waits while the phone is not charging", BackupHold.isChargingOnly(activity), 8,
                checked -> { if (checked != BackupHold.isChargingOnly(activity)) { BackupHold.setChargingOnly(activity, checked); refresh[0].run(); } });

        layout.addView(MorpheUiPrimitives.bodyTv(activity, NOTE, 11.5f, theme.textSecondary), MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                0, MorpheUiPrimitives.dp(d, 10), 0, 0));

        refresh[0].run();
        MorpheUiPrimitives.createM3ActionDialog(activity, "Backup delay & guards", scroll, "Turn all off", () -> {
            BackupHold.clearAll(activity);
            Toast.makeText(activity, "Backup delay & guards off (stock backup restored)", Toast.LENGTH_SHORT).show();
            if (onUpdated != null) onUpdated.run();
        }, false).show();
    }

    /** Status text needs the network, the battery and one read-only schema check, so it is built off the UI thread. */
    private static void updateStatus(Activity activity, TextView status) {
        final Context app = activity.getApplicationContext();
        final String summary = BackupHold.summary(app);
        status.setText(summary);
        if (!BackupHold.isActive(app)) return;
        Utils.runOnBackgroundThread(() -> {
            String blocked = BackupHold.blockedReason(app);
            boolean delayMissing = BackupHold.delayMinutes(app) > 0 && !BackupHold.isDelaySupported(app);
            final String text = summary
                    + "\nRight now: " + (blocked.isEmpty() ? "no guard is blocking automatic backup" : "automatic backup is " + blocked)
                    + (delayMissing ? "\nThe delay cannot be applied on this Google Photos version yet; the two switches still work." : "");
            Utils.runOnMainThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                // A newer change may already have replaced the summary.
                if (summary.equals(BackupHold.summary(app))) status.setText(text);
            });
        });
    }
}
