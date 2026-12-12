/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/maps/src/main/java/app/zaxor/extension/maps/MapsWaveVController.java
// Java / Android API 26+ / Wave V Runtime Engine: Night Driving OLED HUD Dimmer, Thermal Nav Frame Governor,
// Battery-Saver GPS Accuracy Pill, Offline Route & Stop Notes Vault, and WCAG AA High-Contrast Turn Cards

package app.zaxor.extension.maps;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.BatteryManager;
import android.os.Build;
import android.os.PowerManager;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.regex.Pattern;

import app.zaxor.aurora.AuroraComponents;

@SuppressWarnings("unused")
public final class MapsWaveVController {

    public static final String NIGHT_HUD_TAG = "zaxor_maps_wavev_night_hud_dimmer";
    public static final String GPS_NOTICE_TAG = "zaxor_maps_wavev_gps_saver_pill";
    public static final String KEY_TRIP_NOTES_JSON = "trip_notes_vault_json";

    // WCAG AAA High-Contrast Turn Card palette (#FFFFFF on #F0003322 -> ~14.7:1 contrast)
    public static final int TURN_HC_TEXT_ARGB = 0xFFFFFFFF;
    public static final int TURN_HC_BG_ARGB = 0xF0003322;
    public static final int MAX_TRIP_NOTES = 100;

    private static final Pattern TURN_CUE_PATTERN = Pattern.compile(
            ".*(?:\\bturn\\s+(?:left|right)|\\bkeep\\s+(?:left|right)|\\bexit\\b|\\broundabout\\b|"
                    + "\\bhead\\s+(?:north|south|east|west)|\\bin\\s+\\d+\\s*(?:m|km|ft|mi)\\b|"
                    + "rẽ\\s+(?:trái|phải)|vòng\\s+xuyến|đi\\s+thẳng|lối\\s+ra|quay\\s+đầu).*",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
    );

    private static final WeakHashMap<Window, Float> OWNED_REFRESH_ORIG = new WeakHashMap<>();
    private static final WeakHashMap<TextView, SavedTurnStyle> OWNED_TURN_VIEWS = new WeakHashMap<>();
    private static volatile WeakReference<AlertDialog> activeNotesDialog = new WeakReference<>(null);

    private static final class Api29 {
        static int getCurrentThermalStatus(PowerManager pm) {
            return pm.getCurrentThermalStatus();
        }
    }

    private static final class Api30 {
        static Display getDisplay(Activity activity) {
            return activity.getDisplay();
        }
    }

    private MapsWaveVController() {
    }

    // ---- 1. Night Driving OLED HUD Comfort Dimmer ----

    public static int resolveNightHudAlpha(boolean enabled, boolean masterPaused, int hourOfDay, int pct) {
        if (!enabled || masterPaused) return 0;
        boolean nightHour = hourOfDay >= 19 || hourOfDay < 6;
        int effectivePct = Math.max(0, Math.min(70, pct > 0 ? pct : (nightHour ? 34 : 18)));
        return Math.max(0, Math.min(185, (int) Math.round(effectivePct * 2.55)));
    }

    private static void applyNightHudDimmer(Activity activity) {
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup vg = (ViewGroup) decor;
        View existing = vg.findViewWithTag(NIGHT_HUD_TAG);

        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        int alpha = resolveNightHudAlpha(
                ZaxorMapsPrefs.NIGHT_DASHBOARD_DIMMER,
                ZaxorMapsPrefs.MASTER_PAUSED,
                hour,
                ZaxorMapsPrefs.NIGHT_DIMMER_PCT
        );
        if (alpha <= 0) {
            if (existing != null) vg.removeView(existing);
            return;
        }
        if (existing == null) {
            existing = new View(activity);
            existing.setTag(NIGHT_HUD_TAG);
            existing.setClickable(false);
            existing.setFocusable(false);
            existing.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            existing.setElevation(9200f);
            vg.addView(existing, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        // Subtle warm OLED-safe cabin dim tint (zero blue glare)
        int argb = (alpha << 24) | (18 << 16) | (8 << 8);
        existing.setBackgroundColor(argb);
        ZaxorMapsPrefs.recordHit("maps_night_dashboard_dimmer");
    }

    // ---- 2. Thermal-Aware Navigation Frame Pacing Governor ----

    /**
     * Returns 60f when thermal pacing should cap refresh rate, or 0f when stock/uncapped.
     */
    public static float resolvePacedRefreshHz(boolean enabled, boolean masterPaused, int thermalStatus, float currentMaxHz) {
        if (!enabled || masterPaused) return 0f;
        if (thermalStatus >= PowerManager.THERMAL_STATUS_MODERATE) {
            return currentMaxHz > 60f ? 60f : 60f;
        }
        return 0f;
    }

    static boolean isThermalCapActive(Context ctx) {
        if (ctx == null || !ZaxorMapsPrefs.NAV_THERMAL_GOVERNOR || ZaxorMapsPrefs.MASTER_PAUSED) {
            return false;
        }
        return resolvePacedRefreshHz(true, false, readThermalStatus(ctx), 120f) > 0f;
    }

    private static void applyNavThermalGovernor(Activity activity) {
        Window w = activity.getWindow();
        if (w == null) return;
        int thermalStatus = readThermalStatus(activity);
        float pacedHz = resolvePacedRefreshHz(
                ZaxorMapsPrefs.NAV_THERMAL_GOVERNOR,
                ZaxorMapsPrefs.MASTER_PAUSED,
                thermalStatus,
                120f
        );
        try {
            WindowManager.LayoutParams lp = w.getAttributes();
            if (lp == null) return;
            if (pacedHz > 0f) {
                synchronized (OWNED_REFRESH_ORIG) {
                    if (!OWNED_REFRESH_ORIG.containsKey(w)) {
                        OWNED_REFRESH_ORIG.put(w, lp.preferredRefreshRate);
                    }
                }
                if (Math.abs(lp.preferredRefreshRate - pacedHz) > 0.5f) {
                    lp.preferredRefreshRate = pacedHz;
                    lp.preferredDisplayModeId = 0;
                    w.setAttributes(lp);
                    ZaxorMapsPrefs.recordHit("maps_nav_thermal_governor");
                }
            } else {
                Float orig;
                synchronized (OWNED_REFRESH_ORIG) {
                    orig = OWNED_REFRESH_ORIG.remove(w);
                }
                if (orig != null && Math.abs(lp.preferredRefreshRate - orig) > 0.5f) {
                    lp.preferredRefreshRate = orig;
                    w.setAttributes(lp);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static int readThermalStatus(Context ctx) {
        if (ctx == null || Build.VERSION.SDK_INT < 29) return 0;
        try {
            PowerManager pm = (PowerManager) ctx.getSystemService(Context.POWER_SERVICE);
            return pm != null ? Api29.getCurrentThermalStatus(pm) : 0;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    @SuppressWarnings("deprecation")
    private static Display getDisplayCompat(Activity activity) {
        if (activity == null) return null;
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                Display d = Api30.getDisplay(activity);
                if (d != null) return d;
            } catch (Throwable ignored) {
            }
        }
        WindowManager wm = activity.getWindowManager();
        return wm != null ? wm.getDefaultDisplay() : null;
    }

    // ---- 3. Battery-Saver GPS Accuracy Diagnostic Pill ----

    public static String evaluateGpsAccuracyNotice(boolean enabled, boolean masterPaused, boolean powerSaveMode, int batteryPct) {
        if (!enabled || masterPaused) return "";
        if (powerSaveMode) {
            return "GPS · Power Saver";
        }
        if (batteryPct >= 0 && batteryPct <= 15) {
            return "GPS · Low Battery (" + batteryPct + "%)";
        }
        return "";
    }

    private static void applyBatterySaverGpsNotice(Activity activity) {
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup vg = (ViewGroup) decor;
        View existing = vg.findViewWithTag(GPS_NOTICE_TAG);

        boolean powerSave = false;
        try {
            PowerManager pm = (PowerManager) activity.getSystemService(Context.POWER_SERVICE);
            powerSave = pm != null && pm.isPowerSaveMode();
        } catch (Throwable ignored) {
        }
        int batPct = readBatteryPct(activity);
        String msg = evaluateGpsAccuracyNotice(
                ZaxorMapsPrefs.BATTERY_SAVER_GPS_NOTICE,
                ZaxorMapsPrefs.MASTER_PAUSED,
                powerSave,
                batPct
        );
        if (msg.isEmpty()) {
            if (existing != null) vg.removeView(existing);
            return;
        }
        String localized = powerSave
                ? MapsI18n.t(activity, "Tiết kiệm pin: GPS có thể trễ", "Battery Saver: GPS throttled")
                : MapsI18n.t(activity, "Pin yếu (" + batPct + "%): chú ý GPS", "Low Battery (" + batPct + "%): check GPS");
        if (existing instanceof TextView) {
            ((TextView) existing).setText(localized);
            return;
        }
        DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        TextView pill = new TextView(activity);
        pill.setTag(GPS_NOTICE_TAG);
        pill.setText(localized);
        pill.setTextColor(0xFFFFFFFF);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setGravity(Gravity.CENTER);
        pill.setMinHeight(Math.round(48f * dm.density));
        pill.setClickable(true);
        pill.setFocusable(true);
        pill.setContentDescription(localized);
        AuroraComponents.setButtonRole(pill);
        int hp = Math.round(12f * dm.density);
        int vp = Math.round(6f * dm.density);
        pill.setPadding(hp, vp, hp, vp);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xE67C2D12);
        bg.setCornerRadius(16f * dm.density);
        bg.setStroke(Math.max(1, Math.round(dm.density)), 0xFFF59E0B);
        pill.setBackground(bg);
        pill.setElevation(8f * dm.density);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        lp.topMargin = Math.round(48f * dm.density);
        pill.setOnClickListener(v -> Toast.makeText(activity,
                MapsI18n.t(activity,
                        "Chế độ Tiết kiệm pin Android có thể giảm tần suất định vị GPS nền.",
                        "Android Battery Saver may throttle background GNSS location updates."),
                Toast.LENGTH_LONG).show());
        vg.addView(pill, lp);
        ZaxorMapsPrefs.recordHit("maps_battery_saver_gps_notice");
    }

    private static int readBatteryPct(Context ctx) {
        try {
            Intent bat = ctx.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (bat != null) {
                int level = bat.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
                int scale = bat.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
                if (level >= 0 && scale > 0) {
                    return Math.round((level * 100f) / scale);
                }
            }
        } catch (Throwable ignored) {
        }
        return -1;
    }

    // ---- 4. Local Offline Route & Stop Notes Vault ----

    public static final class TripStopNote {
        public final long id;
        public final String routeTitle;
        public final String stopDetails;
        public final long createdAtMs;

        public TripStopNote(long id, String routeTitle, String stopDetails, long createdAtMs) {
            this.id = id;
            this.routeTitle = routeTitle;
            this.stopDetails = stopDetails;
            this.createdAtMs = createdAtMs;
        }
    }

    public static String sanitizeNoteText(String raw, int maxLen) {
        if (raw == null) return "";
        StringBuilder sb = new StringBuilder(Math.min(raw.length(), maxLen));
        for (int i = 0; i < raw.length() && sb.length() < maxLen; i++) {
            char c = raw.charAt(i);
            if (c < 0x20 && c != '\n' && c != '\t') continue;
            if ((c >= 0x202A && c <= 0x202E) || (c >= 0x2066 && c <= 0x2069)) continue;
            sb.append(c);
        }
        return sb.toString().trim();
    }

    public static List<TripStopNote> parseNotesJson(String json) {
        if (json == null || json.trim().isEmpty()) return Collections.emptyList();
        List<TripStopNote> out = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(json);
            int limit = Math.min(arr.length(), MAX_TRIP_NOTES);
            for (int i = 0; i < limit; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String title = sanitizeNoteText(o.optString("t", ""), 80);
                String body = sanitizeNoteText(o.optString("b", ""), 320);
                if (title.isEmpty()) continue;
                out.add(new TripStopNote(o.optLong("id", i + 1L), title, body, o.optLong("ts", 0L)));
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    public static String serializeNotesJson(List<TripStopNote> notes) {
        JSONArray arr = new JSONArray();
        if (notes != null) {
            int count = 0;
            for (TripStopNote n : notes) {
                if (n == null || count >= MAX_TRIP_NOTES) break;
                try {
                    JSONObject o = new JSONObject();
                    o.put("id", n.id);
                    o.put("t", sanitizeNoteText(n.routeTitle, 80));
                    o.put("b", sanitizeNoteText(n.stopDetails, 320));
                    o.put("ts", n.createdAtMs);
                    arr.put(o);
                    count++;
                } catch (Throwable ignored) {
                }
            }
        }
        return arr.toString();
    }

    public static List<TripStopNote> addNoteToList(List<TripStopNote> current, String routeTitle, String stopDetails, long nowMs, boolean enabled, boolean masterPaused) {
        if (!enabled || masterPaused) return current != null ? current : Collections.emptyList();
        String cleanTitle = sanitizeNoteText(routeTitle, 80);
        String cleanBody = sanitizeNoteText(stopDetails, 320);
        if (cleanTitle.isEmpty()) return current != null ? current : Collections.emptyList();
        List<TripStopNote> next = new ArrayList<>(current != null ? current : Collections.emptyList());
        long nextId = nowMs > 0L ? nowMs : System.currentTimeMillis();
        next.add(0, new TripStopNote(nextId, cleanTitle, cleanBody, nextId));
        while (next.size() > MAX_TRIP_NOTES) {
            next.remove(next.size() - 1);
        }
        ZaxorMapsPrefs.recordHit("maps_offline_trip_notes");
        return next;
    }

    public static List<TripStopNote> loadTripNotes(Context ctx) {
        if (ctx == null || !ZaxorMapsPrefs.OFFLINE_TRIP_NOTES || ZaxorMapsPrefs.MASTER_PAUSED) {
            return Collections.emptyList();
        }
        SharedPreferences sp = ZaxorMapsPrefs.prefs(ctx);
        return parseNotesJson(sp.getString(KEY_TRIP_NOTES_JSON, "[]"));
    }

    public static boolean saveTripNote(Context ctx, String routeTitle, String stopDetails) {
        if (ctx == null || !ZaxorMapsPrefs.OFFLINE_TRIP_NOTES || ZaxorMapsPrefs.MASTER_PAUSED) return false;
        List<TripStopNote> cur = loadTripNotes(ctx);
        List<TripStopNote> updated = addNoteToList(cur, routeTitle, stopDetails, System.currentTimeMillis(), true, false);
        if (updated.size() == cur.size() && !cur.isEmpty()) {
            // Check if title was empty
            if (sanitizeNoteText(routeTitle, 80).isEmpty()) return false;
        }
        ZaxorMapsPrefs.prefs(ctx).edit().putString(KEY_TRIP_NOTES_JSON, serializeNotesJson(updated)).apply();
        return true;
    }

    public static void showTripNotesDialog(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!ZaxorMapsPrefs.OFFLINE_TRIP_NOTES || ZaxorMapsPrefs.MASTER_PAUSED) {
            Toast.makeText(activity,
                    MapsI18n.t(activity, "Sổ ghi chú tuyến đường đang tắt.", "Offline Trip Notes vault is turned OFF."),
                    Toast.LENGTH_SHORT).show();
            return;
        }
        dismissDialog();
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(16f * activity.getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);

        EditText titleInput = new EditText(activity);
        titleInput.setHint(MapsI18n.t(activity, "Tên tuyến / điểm dừng (vd: Trạm xăng Cao tốc)", "Route / Stop title (e.g. Highway Rest Stop)"));
        root.addView(titleInput);

        EditText bodyInput = new EditText(activity);
        bodyInput.setHint(MapsI18n.t(activity, "Ghi chú cổng, mã gửi xe, trạm sạc EV...", "Gate code, parking bay, EV charger notes..."));
        root.addView(bodyInput);

        List<TripStopNote> notes = loadTripNotes(activity);
        TextView listView = new TextView(activity);
        StringBuilder sb = new StringBuilder();
        if (notes.isEmpty()) {
            sb.append(MapsI18n.t(activity, "Chưa có ghi chú tuyến đường nào.", "No offline trip notes yet."));
        } else {
            for (int i = 0; i < Math.min(15, notes.size()); i++) {
                TripStopNote n = notes.get(i);
                sb.append("• ").append(n.routeTitle);
                if (!n.stopDetails.isEmpty()) sb.append(" — ").append(n.stopDetails);
                sb.append('\n');
            }
        }
        listView.setText(sb.toString().trim());
        listView.setPadding(0, pad / 2, 0, 0);
        ScrollView sv = new ScrollView(activity);
        sv.addView(listView);
        root.addView(sv);

        AlertDialog dlg = new AlertDialog.Builder(activity)
                .setTitle(MapsI18n.t(activity, "Sổ ghi chú tuyến & điểm dừng (Offline)", "Offline Route & Stop Notes Vault"))
                .setView(root)
                .setPositiveButton(MapsI18n.t(activity, "Lưu", "Save"), (d, which) -> {
                    if (saveTripNote(activity, titleInput.getText().toString(), bodyInput.getText().toString())) {
                        Toast.makeText(activity, MapsI18n.t(activity, "Đã lưu ghi chú offline.", "Saved offline trip note."), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(MapsI18n.t(activity, "Đóng", "Close"), null)
                .create();
        MapsWindowSecurity.secureDialog(activity, dlg);
        activeNotesDialog = new WeakReference<>(dlg);
        dlg.show();
    }

    public static void dismissDialog() {
        AlertDialog d = activeNotesDialog.get();
        activeNotesDialog = new WeakReference<>(null);
        if (d != null) {
            try {
                if (d.isShowing()) d.dismiss();
            } catch (Throwable ignored) {
            }
        }
    }

    // ---- 5. High-Contrast Turn-by-Turn Accessibility Boost (WCAG AA/AAA) ----

    private static final class SavedTurnStyle {
        final ColorStateList textColors;
        final Drawable background;
        final Typeface typeface;

        SavedTurnStyle(TextView tv) {
            this.textColors = tv.getTextColors();
            this.background = tv.getBackground();
            this.typeface = tv.getTypeface();
        }
    }

    public static boolean isTurnManeuverText(CharSequence text) {
        if (text == null) return false;
        String s = text.toString().trim();
        if (s.length() < 3 || s.length() > 120) return false;
        return TURN_CUE_PATTERN.matcher(s).matches();
    }

    public static double computeContrastRatio(int fgArgb, int bgArgb) {
        double l1 = relativeLuminance(fgArgb);
        double l2 = relativeLuminance(bgArgb);
        return (Math.max(l1, l2) + 0.05) / (Math.min(l1, l2) + 0.05);
    }

    private static double relativeLuminance(int argb) {
        double r = linearize(((argb >>> 16) & 0xFF) / 255.0);
        double g = linearize(((argb >>> 8) & 0xFF) / 255.0);
        double b = linearize((argb & 0xFF) / 255.0);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private static double linearize(double c) {
        return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    public static int resolveHighContrastTurnTextColor(boolean enabled, boolean masterPaused) {
        return (enabled && !masterPaused) ? TURN_HC_TEXT_ARGB : 0;
    }

    private static void applyHighContrastTurnCards(Activity activity) {
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        if (!ZaxorMapsPrefs.HIGH_CONTRAST_TURN_CARDS || ZaxorMapsPrefs.MASTER_PAUSED) {
            restoreOwnedTurnViews();
            return;
        }
        float density = activity.getResources().getDisplayMetrics().density;
        decor.post(() -> {
            if (!ZaxorMapsPrefs.HIGH_CONTRAST_TURN_CARDS || ZaxorMapsPrefs.MASTER_PAUSED) {
                restoreOwnedTurnViews();
                return;
            }
            walkTurnCards((ViewGroup) decor, density, 0);
        });
    }

    private static void walkTurnCards(ViewGroup root, float density, int depth) {
        if (root == null || depth > 14) return;
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child instanceof TextView) {
                TextView tv = (TextView) child;
                Object tag = tv.getTag();
                if (GPS_NOTICE_TAG.equals(tag)) continue;
                if (isTurnManeuverText(tv.getText())) {
                    synchronized (OWNED_TURN_VIEWS) {
                        if (!OWNED_TURN_VIEWS.containsKey(tv)) {
                            OWNED_TURN_VIEWS.put(tv, new SavedTurnStyle(tv));
                        }
                    }
                    tv.setTextColor(TURN_HC_TEXT_ARGB);
                    tv.setTypeface(Typeface.DEFAULT_BOLD);
                    GradientDrawable bg = new GradientDrawable();
                    bg.setColor(TURN_HC_BG_ARGB);
                    bg.setCornerRadius(10f * density);
                    tv.setBackground(bg);
                    ZaxorMapsPrefs.recordHit("maps_high_contrast_turn_cards");
                }
            } else if (child instanceof ViewGroup) {
                walkTurnCards((ViewGroup) child, density, depth + 1);
            }
        }
    }

    private static void restoreOwnedTurnViews() {
        synchronized (OWNED_TURN_VIEWS) {
            Iterator<Map.Entry<TextView, SavedTurnStyle>> it = OWNED_TURN_VIEWS.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<TextView, SavedTurnStyle> e = it.next();
                TextView tv = e.getKey();
                SavedTurnStyle orig = e.getValue();
                if (tv != null && orig != null) {
                    try {
                        if (orig.textColors != null) tv.setTextColor(orig.textColors);
                        tv.setBackground(orig.background);
                        tv.setTypeface(orig.typeface);
                    } catch (Throwable ignored) {
                    }
                }
                it.remove();
            }
        }
    }

    // ---- Activity Lifecycle Wiring ----

    public static void onActivityResume(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!MapsWindowSecurity.isMainMapsActivity(activity)) return;
        applyNightHudDimmer(activity);
        applyNavThermalGovernor(activity);
        applyBatterySaverGpsNotice(activity);
        applyHighContrastTurnCards(activity);
    }

    public static void onActivityDestroyed(Activity activity) {
        if (activity == null) return;
        Window w = activity.getWindow();
        if (w != null) {
            synchronized (OWNED_REFRESH_ORIG) {
                OWNED_REFRESH_ORIG.remove(w);
            }
        }
        if (!ZaxorMapsPrefs.HIGH_CONTRAST_TURN_CARDS || ZaxorMapsPrefs.MASTER_PAUSED) {
            restoreOwnedTurnViews();
        }
    }
}
