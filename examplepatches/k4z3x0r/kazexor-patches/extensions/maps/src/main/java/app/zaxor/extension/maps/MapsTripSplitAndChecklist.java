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
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

/**
 * 100% offline Toll &amp; Split-Fare Estimator + Pre-Drive Safety Checklist for Zaxor Maps.
 * Zero network calls, zero extra permissions, zero root dependencies.
 */
public final class MapsTripSplitAndChecklist {
    public static final String PREFS_NAME = "zaxor_maps_trip_split";
    private static final String KEY_CHECKLIST_MASK = "checklist_mask";
    private static final String KEY_LAST_TOLL = "last_toll";
    private static final String KEY_LAST_PARKING = "last_parking";
    private static final String KEY_LAST_RIDERS = "last_riders";

    public static final int CHECKLIST_ITEM_COUNT = 6;
    private static final int ALL_CHECKED_MASK = (1 << CHECKLIST_ITEM_COUNT) - 1;

    private static final String[] LABELS_VI = {
            "Kiểm tra lốp, phanh & đèn chiếu sáng",
            "Đổ đủ xăng / sạc pin (>= 30%)",
            "Giấy tờ xe, GPLX & bảo hiểm",
            "Giá đỡ điện thoại chắc chắn",
            "Pin dự phòng / dây sạc trên xe",
            "Đã tải sẵn bản đồ khu vực Offline"
    };

    private static final String[] LABELS_EN = {
            "Check tires, brakes & headlights",
            "Fuel / EV battery level (>= 30%)",
            "Driver license, registration & insurance",
            "Phone mount secured",
            "Power bank / car charger ready",
            "Offline area map downloaded"
    };

    private MapsTripSplitAndChecklist() {}

    public static final class SplitBreakdown {
        public final double distanceKm;
        public final double energyCost;
        public final double tollFee;
        public final double parkingFee;
        public final double totalCost;
        public final int riders;
        public final double perPersonCost;
        public final String currency;

        public SplitBreakdown(
                double distanceKm,
                double energyCost,
                double tollFee,
                double parkingFee,
                int riders,
                String currency) {
            this.distanceKm = Math.max(0.0, distanceKm);
            this.energyCost = Math.max(0.0, energyCost);
            this.tollFee = Math.max(0.0, tollFee);
            this.parkingFee = Math.max(0.0, parkingFee);
            this.totalCost = this.energyCost + this.tollFee + this.parkingFee;
            this.riders = Math.max(1, Math.min(20, riders));
            this.perPersonCost = this.totalCost / this.riders;
            this.currency = MapsTripComputer.normalizeCurrency(currency);
        }
    }

    /** Computes exact fuel/EV + toll + parking + per-rider split cost. */
    public static SplitBreakdown computeSplit(
            double distanceKm,
            int consumptionX10,
            int unitPrice,
            double tollFee,
            double parkingFee,
            int riders,
            String currency) {
        double safeDist = (Double.isNaN(distanceKm) || Double.isInfinite(distanceKm)) ? 0.0 : Math.max(0.0, distanceKm);
        int safeCons = MapsTripComputer.clampConsumptionX10(consumptionX10);
        int safePrice = MapsTripComputer.clampUnitPrice(unitPrice);
        double safeToll = (Double.isNaN(tollFee) || Double.isInfinite(tollFee)) ? 0.0 : Math.max(0.0, tollFee);
        double safePark = (Double.isNaN(parkingFee) || Double.isInfinite(parkingFee)) ? 0.0 : Math.max(0.0, parkingFee);
        double energy = (safeDist / 100.0) * (safeCons / 10.0) * safePrice;
        return new SplitBreakdown(safeDist, energy, safeToll, safePark, riders, currency);
    }

    public static String formatAmount(double amount, String currency) {
        String c = MapsTripComputer.normalizeCurrency(currency);
        if ("VND".equals(c)) {
            return String.format(Locale.US, "%,d đ", Math.round(amount));
        }
        if ("EUR".equals(c)) {
            return String.format(Locale.US, "€%.2f", amount);
        }
        return String.format(Locale.US, "$%.2f", amount);
    }

    public static String formatReceipt(boolean vi, SplitBreakdown b, boolean evMode) {
        if (b == null) return "";
        String fuelLabel = evMode ? (vi ? "Tiền điện EV" : "EV Energy") : (vi ? "Tiền xăng/dầu" : "Fuel");
        if (vi) {
            return String.format(
                    Locale.US,
                    "=== BẢNG CHIA CHI PHÍ CHUYẾN ĐI (Zaxor Maps) ===\n"
                            + "• Quãng đường: %.1f km\n"
                            + "• %s: %s\n"
                            + "• Phí cầu đường / BOT: %s\n"
                            + "• Phí gửi xe: %s\n"
                            + "• Tổng cộng: %s\n"
                            + "• Chia đều %d người: %s / người",
                    b.distanceKm,
                    fuelLabel,
                    formatAmount(b.energyCost, b.currency),
                    formatAmount(b.tollFee, b.currency),
                    formatAmount(b.parkingFee, b.currency),
                    formatAmount(b.totalCost, b.currency),
                    b.riders,
                    formatAmount(b.perPersonCost, b.currency));
        }
        return String.format(
                Locale.US,
                "=== TRIP COST & SPLIT RECEIPT (Zaxor Maps) ===\n"
                        + "• Distance: %.1f km\n"
                        + "• %s: %s\n"
                        + "• Tolls: %s\n"
                        + "• Parking: %s\n"
                        + "• Total: %s\n"
                        + "• Split (%d riders): %s / person",
                b.distanceKm,
                fuelLabel,
                formatAmount(b.energyCost, b.currency),
                formatAmount(b.tollFee, b.currency),
                formatAmount(b.parkingFee, b.currency),
                formatAmount(b.totalCost, b.currency),
                b.riders,
                formatAmount(b.perPersonCost, b.currency));
    }

    public static int getChecklistMask(Context ctx) {
        if (ctx == null) return 0;
        return prefs(ctx).getInt(KEY_CHECKLIST_MASK, 0) & ALL_CHECKED_MASK;
    }

    public static int countChecked(Context ctx) {
        return Integer.bitCount(getChecklistMask(ctx));
    }

    public static void setChecklistItem(Context ctx, int index, boolean checked) {
        if (ctx == null || index < 0 || index >= CHECKLIST_ITEM_COUNT) return;
        int mask = getChecklistMask(ctx);
        int bit = 1 << index;
        mask = checked ? (mask | bit) : (mask & ~bit);
        prefs(ctx).edit().putInt(KEY_CHECKLIST_MASK, mask).apply();
    }

    public static void resetChecklist(Context ctx) {
        if (ctx == null) return;
        prefs(ctx).edit().putInt(KEY_CHECKLIST_MASK, 0).apply();
    }

    private static SharedPreferences prefs(Context ctx) {
        Context app = ctx.getApplicationContext();
        return (app != null ? app : ctx).getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static void showDialog(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        final boolean vi = "vi".equalsIgnoreCase(MapsI18n.t(activity, "vi", "en"));
        final SharedPreferences sp = prefs(activity);

        ScrollView sv = new ScrollView(activity);
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(activity, 16);
        root.setPadding(pad, pad, pad, pad);

        TextView splitHeader = new TextView(activity);
        splitHeader.setText(vi ? "1. Tính phí cầu đường & chia tiền xe" : "1. Toll & Split-Fare Calculator");
        splitHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        splitHeader.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(splitHeader);

        double liveKm = MapsTripComputer.distanceKm();
        final EditText etDist = addLabeledInput(
                activity, root,
                vi ? "Quãng đường (km)" : "Distance (km)",
                String.format(Locale.US, "%.1f", liveKm > 0.1 ? liveKm : 25.0),
                InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        final EditText etToll = addLabeledInput(
                activity, root,
                vi ? "Phí cầu đường / BOT (" + ZaxorMapsPrefs.TRIP_CURRENCY + ")" : "Toll fees (" + ZaxorMapsPrefs.TRIP_CURRENCY + ")",
                String.valueOf(sp.getInt(KEY_LAST_TOLL, 0)),
                InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        final EditText etPark = addLabeledInput(
                activity, root,
                vi ? "Phí gửi xe (" + ZaxorMapsPrefs.TRIP_CURRENCY + ")" : "Parking fee (" + ZaxorMapsPrefs.TRIP_CURRENCY + ")",
                String.valueOf(sp.getInt(KEY_LAST_PARKING, 0)),
                InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        final EditText etRiders = addLabeledInput(
                activity, root,
                vi ? "Số người chia (1–20)" : "Riders to split (1–20)",
                String.valueOf(sp.getInt(KEY_LAST_RIDERS, 2)),
                InputType.TYPE_CLASS_NUMBER);

        final TextView resultBox = new TextView(activity);
        resultBox.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        resultBox.setPadding(dp(activity, 10), dp(activity, 10), dp(activity, 10), dp(activity, 10));
        root.addView(resultBox);

        final Runnable recalc = () -> {
            double km = parseNonNegDouble(etDist.getText().toString(), 0.0);
            double toll = parseNonNegDouble(etToll.getText().toString(), 0.0);
            double park = parseNonNegDouble(etPark.getText().toString(), 0.0);
            int riders = (int) Math.max(1, Math.min(20, Math.round(parseNonNegDouble(etRiders.getText().toString(), 1.0))));
            sp.edit()
                    .putInt(KEY_LAST_TOLL, (int) Math.round(toll))
                    .putInt(KEY_LAST_PARKING, (int) Math.round(park))
                    .putInt(KEY_LAST_RIDERS, riders)
                    .apply();
            SplitBreakdown b = computeSplit(
                    km,
                    ZaxorMapsPrefs.TRIP_CONSUMPTION_X10,
                    ZaxorMapsPrefs.TRIP_UNIT_PRICE,
                    toll,
                    park,
                    riders,
                    ZaxorMapsPrefs.TRIP_CURRENCY);
            resultBox.setText(formatReceipt(vi, b, ZaxorMapsPrefs.TRIP_EV_MODE));
        };
        recalc.run();

        LinearLayout btnRow = new LinearLayout(activity);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.END);
        Button calcBtn = new Button(activity);
        calcBtn.setText(vi ? "Tính lại" : "Recalculate");
        calcBtn.setOnClickListener(v -> recalc.run());
        btnRow.addView(calcBtn);

        Button copyBtn = new Button(activity);
        copyBtn.setText(vi ? "Sao chép" : "Copy Receipt");
        copyBtn.setOnClickListener(v -> {
            recalc.run();
            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("Zaxor Maps Trip Split", resultBox.getText()));
                Toast.makeText(activity, vi ? "Đã chép bảng chia chi phí!" : "Receipt copied!", Toast.LENGTH_SHORT).show();
            }
        });
        btnRow.addView(copyBtn);
        root.addView(btnRow);

        TextView checkHeader = new TextView(activity);
        checkHeader.setText(vi ? "\n2. Danh sách kiểm tra trước khi xuất phát" : "\n2. Pre-Drive Safety Checklist");
        checkHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        checkHeader.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(checkHeader);

        final CheckBox[] boxes = new CheckBox[CHECKLIST_ITEM_COUNT];
        int mask = getChecklistMask(activity);
        String[] labels = vi ? LABELS_VI : LABELS_EN;
        for (int i = 0; i < CHECKLIST_ITEM_COUNT; i++) {
            final int idx = i;
            CheckBox cb = new CheckBox(activity);
            cb.setText(labels[i]);
            cb.setChecked((mask & (1 << i)) != 0);
            cb.setOnCheckedChangeListener((btn, checked) -> setChecklistItem(activity, idx, checked));
            boxes[i] = cb;
            root.addView(cb);
        }

        sv.addView(root);
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Chia chi phí & Kiểm tra xe" : "Trip Split & Pre-Drive Checklist")
                .setView(sv)
                .setNeutralButton(vi ? "Đặt lại Checklist" : "Reset Checklist", (d, w) -> {
                    resetChecklist(activity);
                    for (CheckBox cb : boxes) {
                        if (cb != null) cb.setChecked(false);
                    }
                    Toast.makeText(activity, vi ? "Đã đặt lại danh sách!" : "Checklist reset!", Toast.LENGTH_SHORT).show();
                })
                .setPositiveButton(vi ? "Đóng" : "Close", null)
                .show();
    }

    private static EditText addLabeledInput(
            Context ctx, LinearLayout parent, String label, String initial, int inputType) {
        TextView tv = new TextView(ctx);
        tv.setText(label);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        parent.addView(tv);
        EditText et = new EditText(ctx);
        et.setInputType(inputType);
        et.setText(initial);
        et.setSingleLine(true);
        parent.addView(et);
        return et;
    }

    private static double parseNonNegDouble(String raw, double fallback) {
        if (raw == null || raw.trim().isEmpty()) return fallback;
        try {
            double v = Double.parseDouble(raw.trim().replace(',', '.'));
            return (Double.isNaN(v) || Double.isInfinite(v) || v < 0.0) ? fallback : v;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static int dp(Context ctx, int d) {
        return Math.round(d * ctx.getResources().getDisplayMetrics().density);
    }
}
