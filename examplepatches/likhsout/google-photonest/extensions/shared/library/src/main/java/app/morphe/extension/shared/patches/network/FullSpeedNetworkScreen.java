package app.morphe.extension.shared.patches.network;

import android.app.Activity;
import android.app.TimePickerDialog;
import android.os.Handler;
import android.os.Looper;
import android.text.format.DateFormat;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import app.morphe.extension.shared.settings.MorpheUiPrimitives;
import app.morphe.extension.shared.settings.MorpheUiPrimitives.Theme;

/**
 * Material 3 configuration dialog for the Full-Speed Background Network Engine and Time-Window Scheduler.
 */
public final class FullSpeedNetworkScreen {

    private static final String[] PRESET_LABELS = {
            "Overnight 23:00–07:00", "Evening 20:00–02:00", "Workday 09:00–17:00", "All Day (Always)"
    };
    private static final int[] PRESET_STARTS = {23 * 60, 20 * 60, 9 * 60, -1};
    private static final int[] PRESET_ENDS = {7 * 60, 2 * 60, 17 * 60, -1};

    private FullSpeedNetworkScreen() {}

    public static void showConfigDialog(Activity activity, Theme theme, Runnable onUpdated) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        float d = activity.getResources().getDisplayMetrics().density;

        boolean[] enabled = {FullSpeedNetworkManager.isEnabled(activity)};
        boolean[] sched = {FullSpeedNetworkManager.isScheduleEnabled(activity)};
        int[] startMin = {FullSpeedNetworkManager.getStartMinutes(activity)};
        int[] endMin = {FullSpeedNetworkManager.getEndMinutes(activity)};
        boolean[] wifiOnly = {FullSpeedNetworkManager.isWifiOnly(activity)};
        boolean[] chargingOnly = {FullSpeedNetworkManager.isChargingOnly(activity)};
        boolean[] keepAwake = {FullSpeedNetworkManager.isKeepAwakeEnabled(activity)};
        boolean[] clearTimed = {false};

        ScrollView scroll = MorpheUiPrimitives.fadedScroll(activity, d, 460);
        LinearLayout layout = MorpheUiPrimitives.pad(MorpheUiPrimitives.col(activity),
                MorpheUiPrimitives.dp(d, 18), MorpheUiPrimitives.dp(d, 4),
                MorpheUiPrimitives.dp(d, 18), MorpheUiPrimitives.dp(d, 16));
        scroll.addView(layout);

        TextView[] statusTvs = MorpheUiPrimitives.addAccentCard(activity, layout, d, theme, "", "");

        Switch swMaster = MorpheUiPrimitives.addSwitchRow(activity, layout, d, theme,
                "Full-Speed Background Network",
                "Hold foreground DataSync priority so uploads & downloads stay fast when unfocused",
                enabled[0], 8, null);
        Switch swSched = MorpheUiPrimitives.addSwitchRow(activity, layout, d, theme,
                "Schedule Speed Window",
                "Only run full-speed boost during specific hours (e.g. overnight)",
                sched[0], 8, null);

        LinearLayout timeRow = MorpheUiPrimitives.row(activity);
        TextView btnStart = MorpheUiPrimitives.pillButton(activity, d, theme,
                "Start: " + FullSpeedSchedule.formatTime(startMin[0]), theme.surfaceContainer, theme.primary, theme.primary, 12f, null);
        TextView btnEnd = MorpheUiPrimitives.pillButton(activity, d, theme,
                "End: " + FullSpeedSchedule.formatTime(endMin[0]), theme.surfaceContainer, theme.primary, theme.primary, 12f, null);
        timeRow.addView(btnStart, MorpheUiPrimitives.margins(MorpheUiPrimitives.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f), 0, 0, MorpheUiPrimitives.dp(d, 6), 0));
        timeRow.addView(btnEnd, MorpheUiPrimitives.margins(MorpheUiPrimitives.lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f), MorpheUiPrimitives.dp(d, 6), 0, 0, 0));
        layout.addView(timeRow, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                0, MorpheUiPrimitives.dp(d, 6), 0, MorpheUiPrimitives.dp(d, 6)));

        HorizontalScrollView presetScroll = new HorizontalScrollView(activity);
        presetScroll.setHorizontalScrollBarEnabled(false);
        presetScroll.setHorizontalFadingEdgeEnabled(true);
        presetScroll.setFadingEdgeLength(MorpheUiPrimitives.dp(d, 24));
        LinearLayout presetRow = MorpheUiPrimitives.row(activity);
        presetScroll.addView(presetRow);
        layout.addView(presetScroll, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                0, MorpheUiPrimitives.dp(d, 4), 0, MorpheUiPrimitives.dp(d, 10)));

        final int[] boostMinutes = {60, 180};
        final String[] boostLabels = {"Boost 1h", "Boost 3h"};
        final TextView[] boostChips = new TextView[boostMinutes.length];

        Runnable refreshUi = () -> {
            btnStart.setText("Start: " + FullSpeedSchedule.formatTime(startMin[0]));
            btnEnd.setText("End: " + FullSpeedSchedule.formatTime(endMin[0]));
            timeRow.setAlpha(sched[0] ? 1.0f : 0.45f);
            btnStart.setEnabled(sched[0]);
            btnEnd.setEnabled(sched[0]);

            long now = System.currentTimeMillis();
            int remMins = FullSpeedSchedule.remainingMinutes(now, FullSpeedNetworkManager.getTimedBoostUntilMs(activity));
            boolean timedActive = enabled[0] && !sched[0] && !clearTimed[0] && remMins > 0;
            boolean liveActive = FullSpeedNetworkManager.isServiceRunning();

            // Only the boost that is actually running looks selected; the other stays a plain chip.
            int activeBoostMinutes = timedActive ? FullSpeedNetworkManager.getTimedBoostDurationMinutes(activity) : 0;
            for (int i = 0; i < boostChips.length; i++) {
                if (boostChips[i] == null) continue;
                boolean selected = activeBoostMinutes == boostMinutes[i];
                boostChips[i].setText(selected ? "\u2713 " + boostLabels[i] : boostLabels[i]);
                styleChip(boostChips[i], d, theme, selected);
            }

            if (liveActive) {
                statusTvs[0].setText(FullSpeedNetworkManager.isThermalPaused() ? "Status: Thermal Pause"
                        : timedActive ? "Status: Timed Boost (" + FullSpeedSchedule.formatDuration(remMins * 60_000L) + " left)"
                        : "Status: Full-Speed Active");
            } else if (enabled[0]) {
                String mode = timedActive ? "Boost " + FullSpeedSchedule.formatDuration(remMins * 60_000L) + " left"
                        : sched[0] ? FullSpeedSchedule.formatWindow(startMin[0], endMin[0]) : "Always";
                statusTvs[0].setText("Status: Enabled (" + mode + ")");
            } else {
                statusTvs[0].setText("Status: Off (Stock throttling)");
            }

            String dozeText = FullSpeedNetworkManager.isIgnoringBatteryOptimizations(activity)
                    ? "Battery: Unrestricted" : "Battery: Optimized (tap below to exempt)";
            StringBuilder timing = new StringBuilder();
            long startMs = FullSpeedNetworkManager.getSessionStartMs();
            if (liveActive && startMs > 0L) timing.append("Active: ").append(FullSpeedSchedule.formatDuration(Math.max(0L, now - startMs)));
            if (timedActive) timing.append(timing.length() > 0 ? " • " : "").append("Remaining: ").append(FullSpeedSchedule.formatDuration(remMins * 60_000L));

            StringBuilder sub = new StringBuilder(FullSpeedNetworkManager.getStandbyReason(activity));
            if (timing.length() > 0) sub.append('\n').append(timing);
            sub.append("\nSession: ↑ ").append(FullSpeedSchedule.formatBytes(FullSpeedNetworkManager.getSessionTxBytes()))
                    .append(" / ↓ ").append(FullSpeedSchedule.formatBytes(FullSpeedNetworkManager.getSessionRxBytes()))
                    .append("\nPeak: ↑ ").append(FullSpeedSchedule.formatBytesPerSec(FullSpeedNetworkManager.getPeakTxBps()))
                    .append(" / ↓ ").append(FullSpeedSchedule.formatBytesPerSec(FullSpeedNetworkManager.getPeakRxBps()))
                    .append(" • ").append(dozeText);
            statusTvs[1].setText(sub.toString());
        };

        for (int i = 0; i < boostMinutes.length; i++) {
            final int mins = boostMinutes[i];
            final String lbl = i == 0 ? "1h" : "3h";
            boostChips[i] = addChip(activity, presetRow, d, theme, boostLabels[i], false,
                    () -> triggerQuickBoost(activity, mins, lbl, enabled, sched, clearTimed, swMaster, swSched, refreshUi, onUpdated));
        }
        for (int i = 0; i < PRESET_LABELS.length; i++) {
            final int s = PRESET_STARTS[i], e = PRESET_ENDS[i];
            addChip(activity, presetRow, d, theme, PRESET_LABELS[i], false, () -> {
                sched[0] = s >= 0;
                swSched.setChecked(sched[0]);
                if (s >= 0) { startMin[0] = s; endMin[0] = e; }
                clearTimed[0] = true;
                refreshUi.run();
            });
        }

        boolean is24h = DateFormat.is24HourFormat(activity);
        btnStart.setOnClickListener(v -> new TimePickerDialog(activity, (view, h, m) -> {
            startMin[0] = h * 60 + m; refreshUi.run();
        }, startMin[0] / 60, startMin[0] % 60, is24h).show());
        btnEnd.setOnClickListener(v -> new TimePickerDialog(activity, (view, h, m) -> {
            endMin[0] = h * 60 + m; refreshUi.run();
        }, endMin[0] / 60, endMin[0] % 60, is24h).show());

        MorpheUiPrimitives.addSwitchRow(activity, layout, d, theme, "Wi-Fi Only Guard",
                "Restrict full-speed background boost to Wi-Fi / Ethernet (saves mobile data)",
                wifiOnly[0], 8, c -> wifiOnly[0] = c);
        MorpheUiPrimitives.addSwitchRow(activity, layout, d, theme, "Charging Only Guard",
                "Only engage high-performance locks while plugged into power",
                chargingOnly[0], 8, c -> chargingOnly[0] = c);
        MorpheUiPrimitives.addSwitchRow(activity, layout, d, theme, "High-Perf Wi-Fi & CPU WakeLock",
                "Disable Wi-Fi power-save sleep & CPU idle during active transfers (thermal-protected)",
                keepAwake[0], 8, c -> keepAwake[0] = c);

        swMaster.setOnCheckedChangeListener((b, c) -> { enabled[0] = c; refreshUi.run(); });
        swSched.setOnCheckedChangeListener((b, c) -> { sched[0] = c; refreshUi.run(); });

        String batLabel = FullSpeedNetworkManager.isIgnoringBatteryOptimizations(activity)
                ? "Battery Optimization: Unrestricted ✓" : "Open Battery Optimization Settings (Recommended)";
        TextView btnBattery = MorpheUiPrimitives.pillButton(activity, d, theme, batLabel,
                theme.surfaceContainer, theme.primary, theme.primary, 12f,
                () -> FullSpeedNetworkManager.openBatteryOptimizationSettings(activity));
        layout.addView(btnBattery, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                0, MorpheUiPrimitives.dp(d, 10), 0, MorpheUiPrimitives.dp(d, 4)));

        refreshUi.run();

        MorpheUiPrimitives.createM3ActionDialog(activity, "Full-Speed Background Network", scroll, "Apply", () -> {
            if (!enabled[0] || sched[0] || clearTimed[0]) FullSpeedNetworkManager.clearTimedBoost(activity);
            FullSpeedNetworkManager.applyConfig(activity, enabled[0], sched[0], startMin[0], endMin[0], wifiOnly[0], chargingOnly[0], keepAwake[0]);
            Toast.makeText(activity, enabled[0]
                    ? "Full-Speed Network saved: " + FullSpeedNetworkManager.getScheduleSummary(activity)
                    : "Full-Speed Network: OFF (stock throttling restored)", Toast.LENGTH_SHORT).show();
            if (onUpdated != null) {
                onUpdated.run();
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    if (!activity.isFinishing() && !activity.isDestroyed()) onUpdated.run();
                }, 650L);
            }
        }, false).show();
    }

    private static void styleChip(TextView chip, float d, Theme theme, boolean accent) {
        chip.setTextColor(accent ? theme.onPrimaryContainer : theme.textPrimary);
        chip.setBackground(MorpheUiPrimitives.ripplePillDrawable(accent ? theme.primaryContainer : theme.surfaceContainer,
                theme.isDark ? 0x26FFFFFF : 0x18000000, accent ? theme.primary : theme.cardBorder, (int) Math.max(1, d), 10f * d));
    }

    private static TextView addChip(Activity activity, LinearLayout row, float d, Theme theme, String label, boolean accent, Runnable onClick) {
        TextView chip = MorpheUiPrimitives.pillButton(activity, d, theme, label,
                accent ? theme.primaryContainer : theme.surfaceContainer,
                accent ? theme.onPrimaryContainer : theme.textPrimary,
                accent ? theme.primary : theme.cardBorder, 10f, onClick);
        chip.setTextSize(11.5f);
        MorpheUiPrimitives.pad(chip, MorpheUiPrimitives.dp(d, 10), MorpheUiPrimitives.dp(d, 6));
        row.addView(chip, MorpheUiPrimitives.margins(
                MorpheUiPrimitives.lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT),
                0, 0, MorpheUiPrimitives.dp(d, 6), 0));
        return chip;
    }

    private static void triggerQuickBoost(Activity activity, int minutes, String label,
                                          boolean[] enabled, boolean[] sched, boolean[] clearTimed,
                                          Switch swMaster, Switch swSched, Runnable refreshUi, Runnable onUpdated) {
        enabled[0] = true; sched[0] = false; clearTimed[0] = false;
        swMaster.setChecked(true); swSched.setChecked(false);
        FullSpeedNetworkManager.startTimedBoost(activity, minutes);
        refreshUi.run();
        Toast.makeText(activity, "Timed boost started: " + label, Toast.LENGTH_SHORT).show();
        if (onUpdated != null) onUpdated.run();
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (!activity.isFinishing() && !activity.isDestroyed()) {
                refreshUi.run();
                if (onUpdated != null) onUpdated.run();
            }
        }, 650L);
    }
}
