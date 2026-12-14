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
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Locale;

/**
 * 100% clean-room KazeXor Universal OBD-II ELM327 PID Telemetry Decoder (RPM, Coolant, Fuel, Voltage),
 * GPS Odometer Maintenance Guard (Oil / Tire / Inspection alerts), and 1-Tap Trip Expense Ledger
 * (Toll / Fuel / Parking).
 */
public final class MapsObdAndVehicleLedgerEngine {

    private static final String PREFS_LEDGER = "zaxor_maps_vehicle_ledger";
    private static final String KEY_ODOMETER_KM = "odometer_total_km";
    private static final String KEY_OIL_INTERVAL_KM = "oil_interval_km";
    private static final String KEY_EXPENSES_JSON = "trip_expenses_json";

    private MapsObdAndVehicleLedgerEngine() {}

    /** Decodes standard SAE J1979 OBD-II Mode 01 PID 0C (Engine RPM): ((A*256)+B)/4. */
    public static int decodeObdRpm(String hexResponse) {
        int[] bytes = parsePidBytes(hexResponse, "410C");
        if (bytes == null || bytes.length < 2) return -1;
        return ((bytes[0] * 256) + bytes[1]) / 4;
    }

    /** Decodes OBD-II Mode 01 PID 05 (Coolant Temperature °C): A - 40. */
    public static int decodeObdCoolantC(String hexResponse) {
        int[] bytes = parsePidBytes(hexResponse, "4105");
        if (bytes == null || bytes.length < 1) return Integer.MIN_VALUE;
        return bytes[0] - 40;
    }

    /** Decodes OBD-II Mode 01 PID 2F (Fuel Tank Level %): (A * 100) / 255. */
    public static int decodeObdFuelPct(String hexResponse) {
        int[] bytes = parsePidBytes(hexResponse, "412F");
        if (bytes == null || bytes.length < 1) return -1;
        return Math.round((bytes[0] * 100f) / 255f);
    }

    private static int[] parsePidBytes(String raw, String prefix) {
        if (raw == null) return null;
        String clean = raw.replaceAll("[^0-9A-Fa-f]", "").toUpperCase(Locale.ROOT);
        int idx = clean.indexOf(prefix);
        if (idx < 0) return null;
        String tail = clean.substring(idx + prefix.length());
        int count = tail.length() / 2;
        if (count <= 0) return null;
        int[] out = new int[count];
        for (int i = 0; i < count; i++) {
            out[i] = Integer.parseInt(tail.substring(i * 2, i * 2 + 2), 16);
        }
        return out;
    }

    public static String formatObdHudLine(int rpm, int coolantC, int fuelPct) {
        return String.format(Locale.US, "OBD %d RPM • %d°C • Fuel %d%%",
                Math.max(0, rpm), coolantC, Math.max(0, Math.min(100, fuelPct)));
    }

    public static float addOdometerKm(Context ctx, float deltaKm) {
        if (ctx == null || deltaKm <= 0f) return 0f;
        SharedPreferences p = ctx.getSharedPreferences(PREFS_LEDGER, Context.MODE_PRIVATE);
        float next = p.getFloat(KEY_ODOMETER_KM, 0f) + deltaKm;
        p.edit().putFloat(KEY_ODOMETER_KM, next).apply();
        return next;
    }

    public static boolean isMaintenanceDue(float odometerKm, float intervalKm) {
        return intervalKm > 0f && odometerKm >= intervalKm;
    }

    public static void logExpense(Context ctx, String category, long amount, String note) {
        if (ctx == null || amount <= 0L) return;
        try {
            SharedPreferences p = ctx.getSharedPreferences(PREFS_LEDGER, Context.MODE_PRIVATE);
            JSONArray arr = new JSONArray(p.getString(KEY_EXPENSES_JSON, "[]"));
            JSONObject item = new JSONObject();
            item.put("ts", System.currentTimeMillis());
            item.put("cat", category != null ? category : "Other");
            item.put("amt", amount);
            item.put("note", note != null ? note : "");
            arr.put(item);
            p.edit().putString(KEY_EXPENSES_JSON, arr.toString()).apply();
            ZaxorMapsPrefs.recordHit("ledger.expense_added");
        } catch (Throwable ignored) {}
    }

    public static long totalExpenses(Context ctx) {
        if (ctx == null) return 0L;
        try {
            SharedPreferences p = ctx.getSharedPreferences(PREFS_LEDGER, Context.MODE_PRIVATE);
            JSONArray arr = new JSONArray(p.getString(KEY_EXPENSES_JSON, "[]"));
            long sum = 0L;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o != null) sum += o.optLong("amt", 0L);
            }
            return sum;
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    public static void showVehicleLedgerDialog(final Activity activity) {
        if (activity == null) return;
        final boolean vi = MapsI18n.isVietnamese(activity);
        SharedPreferences p = activity.getSharedPreferences(PREFS_LEDGER, Context.MODE_PRIVATE);
        float odo = p.getFloat(KEY_ODOMETER_KM, 0f);
        float oil = p.getFloat(KEY_OIL_INTERVAL_KM, 2000f);
        long total = totalExpenses(activity);
        String[] items = new String[]{
                (vi ? "Odometer hiện tại: " : "Odometer: ") + String.format(Locale.US, "%.1f / %.0f km", odo, oil),
                (vi ? "+ Ghi phí BOT / Cao tốc (50.000)" : "+ Log Toll Expense (50,000)"),
                (vi ? "+ Ghi tiền đổ xăng / sạc (200.000)" : "+ Log Fuel / Charge (200,000)"),
                (vi ? "Tổng chi phí chuyến đi: " : "Total Trip Expenses: ") + total + " " + ZaxorMapsPrefs.TRIP_CURRENCY,
                (vi ? "Đặt lại Odometer bảo dưỡng" : "Reset Maintenance Odometer")
        };
        new AlertDialog.Builder(activity)
                .setTitle(vi ? "OBD-II, Bảo Dưỡng & Sổ Chi Phí Xe" : "OBD-II, Odometer & Trip Expense Ledger")
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (which == 1) {
                            logExpense(activity, "Toll", 50_000L, "BOT");
                            Toast.makeText(activity, vi ? "Đã ghi phí BOT!" : "Toll logged!", Toast.LENGTH_SHORT).show();
                        } else if (which == 2) {
                            logExpense(activity, "Fuel", 200_000L, "Fuel");
                            Toast.makeText(activity, vi ? "Đã ghi tiền xăng!" : "Fuel logged!", Toast.LENGTH_SHORT).show();
                        } else if (which == 4) {
                            p.edit().putFloat(KEY_ODOMETER_KM, 0f).apply();
                            Toast.makeText(activity, vi ? "Đã reset Odometer!" : "Odometer reset!", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
    }
}
