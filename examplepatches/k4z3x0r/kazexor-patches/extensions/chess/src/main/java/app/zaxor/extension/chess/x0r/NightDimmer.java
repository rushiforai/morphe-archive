package app.zaxor.extension.chess.x0r;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import java.util.Calendar;
import java.util.WeakHashMap;

import app.zaxor.extension.chess.Features;
import app.zaxor.extension.chess.Utils;

/**
 * Non-interactive OLED Night Dimmer & Warm Amber Blue-Light Filter overlay with optional schedule.
 * Touch events pass straight through (non-clickable, non-focusable, 0 input latency).
 */
public final class NightDimmer {
    public static final String PREF_DIM_PERCENT = "x0r_night_dim_percent";
    public static final String PREF_WARM_FILTER = "x0r_night_warm_filter";
    public static final String PREF_SCHEDULED = "x0r_night_scheduled";
    public static final String PREF_START_HOUR = "x0r_night_start_hour";
    public static final String PREF_END_HOUR = "x0r_night_end_hour";

    private static final WeakHashMap<Activity, View> OVERLAYS = new WeakHashMap<>();

    private NightDimmer() {}

    public static boolean enabled() {
        return Features.nightDimmerPatched() && Features.isEnabled(Features.NIGHT_DIMMER);
    }

    public static int dimPercent() {
        SharedPreferences p = Features.preferences();
        return clamp(p == null ? 35 : p.getInt(PREF_DIM_PERCENT, 35), 10, 75);
    }

    public static void setDimPercent(int pct) {
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putInt(PREF_DIM_PERCENT, clamp(pct, 10, 75)).apply();
        Features.setEnabled(Features.NIGHT_DIMMER, true);
        apply(Utils.topActivity());
    }

    public static boolean warmFilter() {
        SharedPreferences p = Features.preferences();
        return p == null || p.getBoolean(PREF_WARM_FILTER, true);
    }

    public static void setWarmFilter(boolean warm) {
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putBoolean(PREF_WARM_FILTER, warm).apply();
        if (warm) Features.setEnabled(Features.NIGHT_DIMMER, true);
        apply(Utils.topActivity());
    }

    public static boolean scheduled() {
        SharedPreferences p = Features.preferences();
        return p != null && p.getBoolean(PREF_SCHEDULED, false);
    }

    public static void setScheduled(boolean sched) {
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putBoolean(PREF_SCHEDULED, sched).apply();
        if (sched) Features.setEnabled(Features.NIGHT_DIMMER, true);
        apply(Utils.topActivity());
    }

    public static int startHour() {
        SharedPreferences p = Features.preferences();
        return clamp(p == null ? 21 : p.getInt(PREF_START_HOUR, 21), 0, 23);
    }

    public static void setStartHour(int hour) {
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putInt(PREF_START_HOUR, clamp(hour, 0, 23)).apply();
        apply(Utils.topActivity());
    }

    public static int endHour() {
        SharedPreferences p = Features.preferences();
        return clamp(p == null ? 6 : p.getInt(PREF_END_HOUR, 6), 0, 23);
    }

    public static void setEndHour(int hour) {
        SharedPreferences p = Features.preferences();
        if (p != null) p.edit().putInt(PREF_END_HOUR, clamp(hour, 0, 23)).apply();
        apply(Utils.topActivity());
    }

    public static boolean isWithinSchedule(int hourNow, int start, int end) {
        if (start == end) return true;
        if (start < end) return hourNow >= start && hourNow < end;
        return hourNow >= start || hourNow < end;
    }

    public static boolean isActiveNow() {
        if (!enabled()) return false;
        if (!scheduled()) return true;
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        return isWithinSchedule(hour, startHour(), endHour());
    }

    public static int overlayColor(int pct, boolean warm) {
        int alpha = Math.round(clamp(pct, 10, 75) * 2.55f);
        return warm ? Color.argb(alpha, 38, 18, 0) : Color.argb(alpha, 0, 0, 0);
    }

    public static void apply(Activity activity) {
        if (activity == null || !Features.nightDimmerPatched()) return;
        View decor = activity.getWindow() == null ? null : activity.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;

        if (!isActiveNow()) {
            detach(activity);
            return;
        }
        View overlay = OVERLAYS.get(activity);
        if (overlay == null) {
            overlay = new View(activity);
            overlay.setClickable(false);
            overlay.setFocusable(false);
            overlay.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            overlay.setElevation(10000f);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            );
            root.addView(overlay, lp);
            OVERLAYS.put(activity, overlay);
        } else if (overlay.getParent() != root) {
            if (overlay.getParent() instanceof ViewGroup) {
                ((ViewGroup) overlay.getParent()).removeView(overlay);
            }
            root.addView(overlay);
        }
        overlay.setBackgroundColor(overlayColor(dimPercent(), warmFilter()));
        overlay.setVisibility(View.VISIBLE);
        overlay.bringToFront();
    }

    public static void detach(Activity activity) {
        if (activity == null) return;
        View overlay = OVERLAYS.remove(activity);
        if (overlay != null && overlay.getParent() instanceof ViewGroup) {
            ((ViewGroup) overlay.getParent()).removeView(overlay);
        }
    }

    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }
}
