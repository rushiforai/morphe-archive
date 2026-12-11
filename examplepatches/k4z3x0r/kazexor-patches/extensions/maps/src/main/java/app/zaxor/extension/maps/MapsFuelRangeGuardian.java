/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.text.InputType;
import android.util.TypedValue;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Locale;

/**
 * 100% offline Fuel Tank / EV Battery Range Reserve &amp; Pit-Stop Guardian.
 * Computes remaining range and safe reserve (15% buffer) using vehicle tank/battery capacity,
 * starting percentage, consumption rate from ZaxorMapsPrefs, and live distance driven from
 * MapsTripComputer. Zero network calls, zero extra permissions.
 */
public final class MapsFuelRangeGuardian {
    public static final String PREFS_NAME = "zaxor_maps_fuel_range";
    private static final String KEY_CAPACITY_X10 = "capacity_x10";
    private static final String KEY_LEVEL_PCT = "level_pct";

    public static final double RESERVE_BUFFER_FRACTION = 0.15;
    public static final double AMBER_THRESHOLD_KM = 80.0;
    public static final double RED_THRESHOLD_KM = 30.0;

    public enum Status {
        GREEN, AMBER, RED
    }

    public static final class RangeEstimate {
        public final double remainingEnergyUnits;
        public final double remainingRangeKm;
        public final double safeRangeKm;
        public final Status status;
        public final boolean evMode;

        public RangeEstimate(
                double remainingEnergyUnits,
                double remainingRangeKm,
                double safeRangeKm,
                Status status,
                boolean evMode) {
            this.remainingEnergyUnits = Math.max(0.0, remainingEnergyUnits);
            this.remainingRangeKm = Math.max(0.0, remainingRangeKm);
            this.safeRangeKm = Math.max(0.0, safeRangeKm);
            this.status = status;
            this.evMode = evMode;
        }
    }

    private MapsFuelRangeGuardian() {}

    /**
     * Computes remaining range after subtracting energy consumed during the active trip.
     *
     * @param capacityUnits Tank size in Liters or EV battery pack in kWh (clamped 1..250).
     * @param startLevelPct Fuel / SoC level when trip started (0..100).
     * @param consumptionX10 Consumption rate in tenths per 100km (e.g. 75 = 7.5 L/100km or 160 = 16.0 kWh/100km).
     * @param drivenKm Live distance already driven since startLevelPct was recorded.
     * @param evMode True for EV (kWh), false for ICE/Hybrid (L).
     */
    public static RangeEstimate estimate(
            double capacityUnits,
            int startLevelPct,
            int consumptionX10,
            double drivenKm,
            boolean evMode) {
        double safeCap = (Double.isNaN(capacityUnits) || Double.isInfinite(capacityUnits))
                ? (evMode ? 60.0 : 45.0)
                : Math.max(1.0, Math.min(250.0, capacityUnits));
        int safePct = Math.max(0, Math.min(100, startLevelPct));
        int safeCons = Math.max(10, MapsTripComputer.clampConsumptionX10(consumptionX10));
        double safeDriven = (Double.isNaN(drivenKm) || Double.isInfinite(drivenKm)) ? 0.0 : Math.max(0.0, drivenKm);

        double ratePerKm = (safeCons / 10.0) / 100.0;
        double startUnits = safeCap * (safePct / 100.0);
        double usedUnits = safeDriven * ratePerKm;
        double remainingUnits = Math.max(0.0, startUnits - usedUnits);
        double remainingKm = remainingUnits / ratePerKm;
        double safeKm = Math.max(0.0, remainingKm * (1.0 - RESERVE_BUFFER_FRACTION));

        Status status;
        if (safeKm < RED_THRESHOLD_KM) {
            status = Status.RED;
        } else if (safeKm < AMBER_THRESHOLD_KM) {
            status = Status.AMBER;
        } else {
            status = Status.GREEN;
        }
        return new RangeEstimate(remainingUnits, remainingKm, safeKm, status, evMode);
    }

    public static void saveConfig(Context ctx, double capacityUnits, int levelPct) {
        if (ctx == null) return;
        int capX10 = (int) Math.round(Math.max(1.0, Math.min(250.0, capacityUnits)) * 10.0);
        int pct = Math.max(0, Math.min(100, levelPct));
        prefs(ctx).edit().putInt(KEY_CAPACITY_X10, capX10).putInt(KEY_LEVEL_PCT, pct).apply();
    }

    public static double getSavedCapacity(Context ctx, boolean evMode) {
        if (ctx == null) return evMode ? 60.0 : 45.0;
        int defX10 = evMode ? 600 : 450;
        return prefs(ctx).getInt(KEY_CAPACITY_X10, defX10) / 10.0;
    }

    public static int getSavedLevelPct(Context ctx) {
        if (ctx == null) return 75;
        return Math.max(0, Math.min(100, prefs(ctx).getInt(KEY_LEVEL_PCT, 75)));
    }

    public static String formatSummary(boolean vi, RangeEstimate est, boolean imperial) {
        if (est == null) return "";
        double mult = imperial ? 0.621371 : 1.0;
        String dUnit = imperial ? "mi" : "km";
        String eUnit = est.evMode ? "kWh" : "L";
        String statusText;
        if (est.status == Status.RED) {
            statusText = vi ? "ĐỎ — Cần tìm trạm xăng / trạm sạc NGAY!" : "RED — Refuel / Recharge IMMEDIATELY!";
        } else if (est.status == Status.AMBER) {
            statusText = vi ? "VÀNG — Nên ghé trạm tiếp nhiên liệu sớm" : "AMBER — Plan a pit-stop soon";
        } else {
            statusText = vi ? "XANH — Nhiên liệu an toàn" : "GREEN — Healthy reserve";
        }
        if (vi) {
            return String.format(
                    Locale.US,
                    "• Trạng thái: %s\n"
                            + "• Còn lại ước tính: %.1f %s\n"
                            + "• Tầm chạy tối đa: %.0f %s\n"
                            + "• Tầm chạy an toàn (-15%% dự phòng): %.0f %s",
                    statusText,
                    est.remainingEnergyUnits, eUnit,
                    est.remainingRangeKm * mult, dUnit,
                    est.safeRangeKm * mult, dUnit);
        }
        return String.format(
                Locale.US,
                "• Status: %s\n"
                        + "• Est. Remaining: %.1f %s\n"
                        + "• Max Range: %.0f %s\n"
                        + "• Safe Reserve Range (-15%%): %.0f %s",
                statusText,
                est.remainingEnergyUnits, eUnit,
                est.remainingRangeKm * mult, dUnit,
                est.safeRangeKm * mult, dUnit);
    }

    private static SharedPreferences prefs(Context ctx) {
        Context app = ctx.getApplicationContext();
        return (app != null ? app : ctx).getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static void showDialog(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        final boolean vi = "vi".equalsIgnoreCase(MapsI18n.t(activity, "vi", "en"));
        final boolean ev = ZaxorMapsPrefs.TRIP_EV_MODE;
        final double drivenKm = MapsTripComputer.distanceKm();

        ScrollView sv = new ScrollView(activity);
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(16 * activity.getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);

        TextView capLabel = new TextView(activity);
        capLabel.setText(ev
                ? (vi ? "Dung lượng pin EV (kWh)" : "EV Battery Capacity (kWh)")
                : (vi ? "Dung tích bình xăng (Lít)" : "Fuel Tank Capacity (Liters)"));
        root.addView(capLabel);
        final EditText etCap = new EditText(activity);
        etCap.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etCap.setText(String.format(Locale.US, "%.1f", getSavedCapacity(activity, ev)));
        root.addView(etCap);

        TextView pctLabel = new TextView(activity);
        pctLabel.setText(vi ? "Mức xăng / Pin lúc xuất phát (%)" : "Starting Fuel / Battery Level (%)");
        root.addView(pctLabel);
        final EditText etPct = new EditText(activity);
        etPct.setInputType(InputType.TYPE_CLASS_NUMBER);
        etPct.setText(String.valueOf(getSavedLevelPct(activity)));
        root.addView(etPct);

        final TextView out = new TextView(activity);
        out.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        out.setPadding(0, pad / 2, 0, pad / 2);
        root.addView(out);

        Runnable update = () -> {
            double cap = parsePositive(etCap.getText().toString(), ev ? 60.0 : 45.0);
            int pct = (int) Math.round(parsePositive(etPct.getText().toString(), 75.0));
            saveConfig(activity, cap, pct);
            RangeEstimate est = estimate(cap, pct, ZaxorMapsPrefs.TRIP_CONSUMPTION_X10, drivenKm, ev);
            out.setText(formatSummary(vi, est, ZaxorMapsPrefs.HUD_IMPERIAL));
        };
        update.run();

        sv.addView(root);
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Dự báo tầm chạy & Cảnh báo trạm dừng" : "Fuel / EV Range & Pit-Stop Guardian")
                .setView(sv)
                .setNeutralButton(vi ? "Cập nhật" : "Recalculate", (d, w) -> {
                    update.run();
                    showDialog(activity);
                })
                .setPositiveButton(vi ? "Lưu & Đóng" : "Save & Close", (d, w) -> update.run())
                .show();
    }

    private static double parsePositive(String raw, double fallback) {
        if (raw == null || raw.trim().isEmpty()) return fallback;
        try {
            double v = Double.parseDouble(raw.trim().replace(',', '.'));
            return (Double.isNaN(v) || Double.isInfinite(v) || v < 0.0) ? fallback : v;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
