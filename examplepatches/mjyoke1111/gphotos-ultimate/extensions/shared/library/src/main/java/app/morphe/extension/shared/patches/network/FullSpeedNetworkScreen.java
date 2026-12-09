package app.morphe.extension.shared.patches.network;

import android.app.Activity;
import android.app.TimePickerDialog;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.format.DateFormat;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import app.morphe.extension.shared.patches.PhenotypeFlagManager;
import app.morphe.extension.shared.patches.PhenotypeFlagManager.Theme;

/**
 * Material 3 configuration dialog for the Full-Speed Background Network Engine and Time-Window Scheduler.
 */
public final class FullSpeedNetworkScreen {

    private FullSpeedNetworkScreen() {
    }

    public static void showConfigDialog(Activity activity, Theme theme, Runnable onUpdated) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        float density = activity.getResources().getDisplayMetrics().density;

        final boolean[] enabled = { FullSpeedNetworkManager.isEnabled(activity) };
        final boolean[] scheduleEnabled = { FullSpeedNetworkManager.isScheduleEnabled(activity) };
        final int[] startMinutes = { FullSpeedNetworkManager.getStartMinutes(activity) };
        final int[] endMinutes = { FullSpeedNetworkManager.getEndMinutes(activity) };
        final boolean[] wifiOnly = { FullSpeedNetworkManager.isWifiOnly(activity) };
        final boolean[] chargingOnly = { FullSpeedNetworkManager.isChargingOnly(activity) };
        final boolean[] keepAwake = { FullSpeedNetworkManager.isKeepAwakeEnabled(activity) };
        final boolean[] clearTimedOnApply = { false };

        ScrollView scroll = new ScrollView(activity);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, (int) (460 * density)));
        scroll.setVerticalFadingEdgeEnabled(true);
        scroll.setFadingEdgeLength((int) (18 * density));

        LinearLayout layout = new LinearLayout(activity);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padH = (int) (18 * density);
        layout.setPadding(padH, (int) (4 * density), padH, (int) (16 * density));
        scroll.addView(layout);

        // Live telemetry & status card
        LinearLayout statusCard = new LinearLayout(activity);
        statusCard.setOrientation(LinearLayout.VERTICAL);
        int scPad = (int) (14 * density);
        statusCard.setPadding(scPad, scPad, scPad, scPad);
        GradientDrawable scBg = new GradientDrawable();
        scBg.setCornerRadius(14 * density);
        scBg.setColor(theme.isDark ? 0x224CDAC6 : 0x16006A60);
        scBg.setStroke((int) (1 * density), theme.primary);
        statusCard.setBackground(scBg);
        LinearLayout.LayoutParams scLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        scLp.setMargins(0, 0, 0, (int) (12 * density));
        statusCard.setLayoutParams(scLp);

        TextView tvStatusTitle = new TextView(activity);
        tvStatusTitle.setTextSize(14f);
        tvStatusTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tvStatusTitle.setTextColor(theme.primary);
        statusCard.addView(tvStatusTitle);

        TextView tvStatusSub = new TextView(activity);
        tvStatusSub.setTextSize(12f);
        tvStatusSub.setTextColor(theme.textSecondary);
        tvStatusSub.setLineSpacing(0, 1.2f);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subLp.setMargins(0, (int) (4 * density), 0, 0);
        tvStatusSub.setLayoutParams(subLp);
        statusCard.addView(tvStatusSub);

        layout.addView(statusCard);

        // Master switch
        Switch swMaster = addSwitchRow(activity, layout, density, theme,
                "Full-Speed Background Network",
                "Hold foreground DataSync priority so uploads & downloads stay fast when unfocused",
                enabled[0]);

        // Schedule toggle
        Switch swSchedule = addSwitchRow(activity, layout, density, theme,
                "Schedule Speed Window",
                "Only run full-speed boost during specific hours (e.g. overnight)",
                scheduleEnabled[0]);

        // Time pickers container
        LinearLayout timeRow = new LinearLayout(activity);
        timeRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams trLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        trLp.setMargins(0, (int) (6 * density), 0, (int) (6 * density));
        timeRow.setLayoutParams(trLp);

        TextView btnStart = createTimeButton(activity, density, theme, "Start: " + FullSpeedSchedule.formatTime(startMinutes[0]));
        TextView btnEnd = createTimeButton(activity, density, theme, "End: " + FullSpeedSchedule.formatTime(endMinutes[0]));
        LinearLayout.LayoutParams halfLeft = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        halfLeft.setMargins(0, 0, (int) (6 * density), 0);
        btnStart.setLayoutParams(halfLeft);
        LinearLayout.LayoutParams halfRight = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        halfRight.setMargins((int) (6 * density), 0, 0, 0);
        btnEnd.setLayoutParams(halfRight);
        timeRow.addView(btnStart);
        timeRow.addView(btnEnd);
        layout.addView(timeRow);

        // Quick boost & schedule preset chips
        HorizontalScrollView presetScroll = new HorizontalScrollView(activity);
        presetScroll.setHorizontalScrollBarEnabled(false);
        presetScroll.setHorizontalFadingEdgeEnabled(true);
        presetScroll.setFadingEdgeLength((int) (24 * density));
        LinearLayout presetRow = new LinearLayout(activity);
        presetRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams psLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        psLp.setMargins(0, (int) (4 * density), 0, (int) (10 * density));
        presetScroll.setLayoutParams(psLp);
        presetScroll.addView(presetRow);
        layout.addView(presetScroll);

        Runnable refreshUi = () -> {
            btnStart.setText("Start: " + FullSpeedSchedule.formatTime(startMinutes[0]));
            btnEnd.setText("End: " + FullSpeedSchedule.formatTime(endMinutes[0]));
            float alpha = scheduleEnabled[0] ? 1.0f : 0.45f;
            timeRow.setAlpha(alpha);
            btnStart.setEnabled(scheduleEnabled[0]);
            btnEnd.setEnabled(scheduleEnabled[0]);

            long now = System.currentTimeMillis();
            long timedUntilMs = FullSpeedNetworkManager.getTimedBoostUntilMs(activity);
            int remMins = FullSpeedSchedule.remainingMinutes(now, timedUntilMs);
            boolean timedActive = enabled[0] && !scheduleEnabled[0] && !clearTimedOnApply[0] && remMins > 0;
            boolean liveActive = FullSpeedNetworkManager.isServiceRunning();

            if (liveActive) {
                if (FullSpeedNetworkManager.isThermalPaused()) {
                    tvStatusTitle.setText("Status: Thermal Pause");
                } else if (timedActive) {
                    tvStatusTitle.setText("Status: Timed Boost ("
                            + FullSpeedSchedule.formatDuration(remMins * 60_000L) + " left)");
                } else {
                    tvStatusTitle.setText("Status: Full-Speed Active");
                }
            } else if (enabled[0]) {
                String mode = timedActive
                        ? "Boost " + FullSpeedSchedule.formatDuration(remMins * 60_000L) + " left"
                        : (scheduleEnabled[0]
                                ? FullSpeedSchedule.formatWindow(startMinutes[0], endMinutes[0])
                                : "Always");
                tvStatusTitle.setText("Status: Enabled (" + mode + ")");
            } else {
                tvStatusTitle.setText("Status: Off (Stock throttling)");
            }

            String dozeText = FullSpeedNetworkManager.isIgnoringBatteryOptimizations(activity)
                    ? "Battery: Unrestricted"
                    : "Battery: Optimized (tap below to exempt)";
            String trafficText = "Session: ↑ " + FullSpeedSchedule.formatBytes(FullSpeedNetworkManager.getSessionTxBytes())
                    + " / ↓ " + FullSpeedSchedule.formatBytes(FullSpeedNetworkManager.getSessionRxBytes());
            String peakText = "Peak: ↑ " + FullSpeedSchedule.formatBytesPerSec(FullSpeedNetworkManager.getPeakTxBps())
                    + " / ↓ " + FullSpeedSchedule.formatBytesPerSec(FullSpeedNetworkManager.getPeakRxBps());

            StringBuilder timingSb = new StringBuilder();
            long sessionStartMs = FullSpeedNetworkManager.getSessionStartMs();
            if (liveActive && sessionStartMs > 0L) {
                timingSb.append("Active: ")
                        .append(FullSpeedSchedule.formatDuration(Math.max(0L, now - sessionStartMs)));
            }
            if (timedActive) {
                if (timingSb.length() > 0) timingSb.append(" • ");
                timingSb.append("Remaining: ")
                        .append(FullSpeedSchedule.formatDuration(remMins * 60_000L));
            }

            StringBuilder subSb = new StringBuilder();
            subSb.append(FullSpeedNetworkManager.getStandbyReason(activity));
            if (timingSb.length() > 0) {
                subSb.append('\n').append(timingSb);
            }
            subSb.append('\n').append(trafficText);
            subSb.append('\n').append(peakText).append(" • ").append(dozeText);
            tvStatusSub.setText(subSb.toString());
        };

        addQuickBoostChip(activity, presetRow, density, theme, "Boost 1h", () ->
                triggerQuickBoost(activity, 60, "1h", enabled, scheduleEnabled, clearTimedOnApply,
                        swMaster, swSchedule, refreshUi, onUpdated));
        addQuickBoostChip(activity, presetRow, density, theme, "Boost 3h", () ->
                triggerQuickBoost(activity, 180, "3h", enabled, scheduleEnabled, clearTimedOnApply,
                        swMaster, swSchedule, refreshUi, onUpdated));
        addPresetChip(activity, presetRow, density, theme, "Overnight 23:00–07:00", () -> {
            scheduleEnabled[0] = true;
            swSchedule.setChecked(true);
            startMinutes[0] = 23 * 60;
            endMinutes[0] = 7 * 60;
            clearTimedOnApply[0] = true;
            refreshUi.run();
        });
        addPresetChip(activity, presetRow, density, theme, "Evening 20:00–02:00", () -> {
            scheduleEnabled[0] = true;
            swSchedule.setChecked(true);
            startMinutes[0] = 20 * 60;
            endMinutes[0] = 2 * 60;
            clearTimedOnApply[0] = true;
            refreshUi.run();
        });
        addPresetChip(activity, presetRow, density, theme, "Workday 09:00–17:00", () -> {
            scheduleEnabled[0] = true;
            swSchedule.setChecked(true);
            startMinutes[0] = 9 * 60;
            endMinutes[0] = 17 * 60;
            clearTimedOnApply[0] = true;
            refreshUi.run();
        });
        addPresetChip(activity, presetRow, density, theme, "All Day (Always)", () -> {
            scheduleEnabled[0] = false;
            swSchedule.setChecked(false);
            clearTimedOnApply[0] = true;
            refreshUi.run();
        });

        boolean is24h = DateFormat.is24HourFormat(activity);
        btnStart.setOnClickListener(v -> new TimePickerDialog(activity, (view, hourOfDay, minute) -> {
            startMinutes[0] = hourOfDay * 60 + minute;
            refreshUi.run();
        }, startMinutes[0] / 60, startMinutes[0] % 60, is24h).show());

        btnEnd.setOnClickListener(v -> new TimePickerDialog(activity, (view, hourOfDay, minute) -> {
            endMinutes[0] = hourOfDay * 60 + minute;
            refreshUi.run();
        }, endMinutes[0] / 60, endMinutes[0] % 60, is24h).show());

        // Guards
        Switch swWifi = addSwitchRow(activity, layout, density, theme,
                "Wi-Fi Only Guard",
                "Restrict full-speed background boost to Wi-Fi / Ethernet (saves mobile data)",
                wifiOnly[0]);

        Switch swCharging = addSwitchRow(activity, layout, density, theme,
                "Charging Only Guard",
                "Only engage high-performance locks while plugged into power",
                chargingOnly[0]);

        Switch swWake = addSwitchRow(activity, layout, density, theme,
                "High-Perf Wi-Fi & CPU WakeLock",
                "Disable Wi-Fi power-save sleep & CPU idle during active transfers (thermal-protected)",
                keepAwake[0]);

        swMaster.setOnCheckedChangeListener((b, c) -> { enabled[0] = c; refreshUi.run(); });
        swSchedule.setOnCheckedChangeListener((b, c) -> { scheduleEnabled[0] = c; refreshUi.run(); });
        swWifi.setOnCheckedChangeListener((b, c) -> wifiOnly[0] = c);
        swCharging.setOnCheckedChangeListener((b, c) -> chargingOnly[0] = c);
        swWake.setOnCheckedChangeListener((b, c) -> keepAwake[0] = c);

        // Battery optimization shortcut button
        TextView btnBattery = createTimeButton(activity, density, theme,
                FullSpeedNetworkManager.isIgnoringBatteryOptimizations(activity)
                        ? "Battery Optimization: Unrestricted ✓"
                        : "Open Battery Optimization Settings (Recommended)");
        LinearLayout.LayoutParams batLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        batLp.setMargins(0, (int) (10 * density), 0, (int) (4 * density));
        btnBattery.setLayoutParams(batLp);
        btnBattery.setOnClickListener(v -> FullSpeedNetworkManager.openBatteryOptimizationSettings(activity));
        layout.addView(btnBattery);

        refreshUi.run();

        PhenotypeFlagManager.createM3ActionDialog(
                activity,
                "Full-Speed Background Network",
                scroll,
                "Apply",
                () -> {
                    if (!enabled[0] || scheduleEnabled[0] || clearTimedOnApply[0]) {
                        FullSpeedNetworkManager.clearTimedBoost(activity);
                    }
                    FullSpeedNetworkManager.applyConfig(
                            activity,
                            enabled[0],
                            scheduleEnabled[0],
                            startMinutes[0],
                            endMinutes[0],
                            wifiOnly[0],
                            chargingOnly[0],
                            keepAwake[0]
                    );
                    Toast.makeText(activity,
                            enabled[0]
                                    ? "Full-Speed Network saved: " + FullSpeedNetworkManager.getScheduleSummary(activity)
                                    : "Full-Speed Network: OFF (stock throttling restored)",
                            Toast.LENGTH_SHORT).show();
                    if (onUpdated != null) {
                        onUpdated.run();
                        new Handler(Looper.getMainLooper()).postDelayed(() -> {
                            if (!activity.isFinishing() && !activity.isDestroyed()) {
                                onUpdated.run();
                            }
                        }, 650L);
                    }
                }
        ).show();
    }

    private static Switch addSwitchRow(Activity activity, LinearLayout parent, float density, Theme theme,
                                       String title, String subtitle, boolean checked) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, (int) (8 * density), 0, (int) (8 * density));

        LinearLayout textCol = new LinearLayout(activity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView tvTitle = new TextView(activity);
        tvTitle.setText(title);
        tvTitle.setTextSize(14.5f);
        tvTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        tvTitle.setTextColor(theme.textPrimary);
        textCol.addView(tvTitle);

        TextView tvSub = new TextView(activity);
        tvSub.setText(subtitle);
        tvSub.setTextSize(12f);
        tvSub.setTextColor(theme.textSecondary);
        tvSub.setLineSpacing(0, 1.15f);
        textCol.addView(tvSub);

        Switch sw = new Switch(activity);
        sw.setChecked(checked);
        LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        swLp.setMargins((int) (10 * density), 0, 0, 0);
        sw.setLayoutParams(swLp);

        row.addView(textCol);
        row.addView(sw);
        row.setOnClickListener(v -> sw.setChecked(!sw.isChecked()));
        parent.addView(row);
        return sw;
    }

    private static TextView createTimeButton(Activity activity, float density, Theme theme, String label) {
        TextView btn = new TextView(activity);
        btn.setText(label);
        btn.setTextSize(13f);
        btn.setGravity(Gravity.CENTER);
        btn.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        btn.setTextColor(theme.primary);
        int pH = (int) (12 * density);
        int pV = (int) (10 * density);
        btn.setPadding(pH, pV, pH, pV);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(12 * density);
        bg.setColor(theme.surfaceContainer);
        bg.setStroke((int) (1 * density), theme.primary);
        btn.setBackground(bg);
        btn.setClickable(true);
        btn.setFocusable(true);
        return btn;
    }

    private static void addQuickBoostChip(Activity activity, LinearLayout row, float density, Theme theme,
                                          String label, Runnable onClick) {
        TextView chip = new TextView(activity);
        chip.setText(label);
        chip.setTextSize(11.5f);
        chip.setSingleLine(true);
        chip.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        chip.setTextColor(theme.onPrimaryContainer);
        int pH = (int) (10 * density);
        int pV = (int) (6 * density);
        chip.setPadding(pH, pV, pH, pV);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(10 * density);
        bg.setColor(theme.primaryContainer);
        bg.setStroke((int) (1 * density), theme.primary);
        chip.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, (int) (6 * density), 0);
        chip.setLayoutParams(lp);
        chip.setClickable(true);
        chip.setFocusable(true);
        chip.setOnClickListener(v -> onClick.run());
        row.addView(chip);
    }

    private static void triggerQuickBoost(Activity activity, int minutes, String label,
                                          boolean[] enabled, boolean[] scheduleEnabled, boolean[] clearTimedOnApply,
                                          Switch swMaster, Switch swSchedule, Runnable refreshUi, Runnable onUpdated) {
        enabled[0] = true;
        scheduleEnabled[0] = false;
        swMaster.setChecked(true);
        swSchedule.setChecked(false);
        clearTimedOnApply[0] = false;
        FullSpeedNetworkManager.startTimedBoost(activity, minutes);
        refreshUi.run();
        Toast.makeText(activity, "Timed boost started: " + label, Toast.LENGTH_SHORT).show();
        if (onUpdated != null) {
            onUpdated.run();
        }
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (!activity.isFinishing() && !activity.isDestroyed()) {
                refreshUi.run();
                if (onUpdated != null) {
                    onUpdated.run();
                }
            }
        }, 650L);
    }

    private static void addPresetChip(Activity activity, LinearLayout row, float density, Theme theme,
                                      String label, Runnable onClick) {
        TextView chip = new TextView(activity);
        chip.setText(label);
        chip.setTextSize(11.5f);
        chip.setSingleLine(true);
        chip.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        chip.setTextColor(theme.textPrimary);
        int pH = (int) (10 * density);
        int pV = (int) (6 * density);
        chip.setPadding(pH, pV, pH, pV);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(10 * density);
        bg.setColor(theme.surfaceContainer);
        bg.setStroke((int) (1 * density), theme.cardBorder);
        chip.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, (int) (6 * density), 0);
        chip.setLayoutParams(lp);
        chip.setClickable(true);
        chip.setOnClickListener(v -> onClick.run());
        row.addView(chip);
    }
}
