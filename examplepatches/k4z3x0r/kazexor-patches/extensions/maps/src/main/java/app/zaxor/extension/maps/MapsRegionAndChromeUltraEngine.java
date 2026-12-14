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
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.telephony.TelephonyManager;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import java.util.Locale;
import java.util.WeakHashMap;

/**
 * 100% clean-room KazeXor Timeline Region / SIM Country Unlocker (non-root TelephonyManager bridge),
 * Ultra-Clean Full-Bleed Map Canvas (hide bottom navigation bar, category chips, Live View AR),
 * and Smart Auto-Recenter controller.
 */
public final class MapsRegionAndChromeUltraEngine {

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final WeakHashMap<Activity, ViewTreeObserver.OnGlobalLayoutListener> LISTENERS =
            new WeakHashMap<Activity, ViewTreeObserver.OnGlobalLayoutListener>();
    private static final WeakHashMap<Activity, Runnable> RECENTER_TASKS =
            new WeakHashMap<Activity, Runnable>();

    private MapsRegionAndChromeUltraEngine() {}

    public static String normalizeSimCountry(String raw) {
        if (raw == null) return "";
        String clean = raw.trim().toLowerCase(Locale.ROOT);
        if (clean.length() == 2 && Character.isLetter(clean.charAt(0)) && Character.isLetter(clean.charAt(1))) {
            return clean;
        }
        return "";
    }

    public static String resolveOperatorForCountry(String iso2) {
        String c = normalizeSimCountry(iso2);
        if ("us".equals(c)) return "310410";
        if ("sg".equals(c)) return "52501";
        if ("jp".equals(c)) return "44010";
        if ("gb".equals(c)) return "23415";
        if ("de".equals(c)) return "26201";
        if ("vn".equals(c)) return "45204";
        return c.isEmpty() ? "" : "310410";
    }

    /** Native DEX bridge for {@link TelephonyManager#getSimCountryIso()}. */
    public static String interceptSimCountryIso(TelephonyManager tm) {
        if (tm == null) return "";
        if (!ZaxorMapsPrefs.isMasterPaused() && ZaxorMapsPrefs.timelineRegionUnlockerPatched()
                && !ZaxorMapsPrefs.SPOOF_SIM_COUNTRY.isEmpty()) {
            ZaxorMapsPrefs.recordHit("region.sim_country_spoof");
            return normalizeSimCountry(ZaxorMapsPrefs.SPOOF_SIM_COUNTRY);
        }
        try {
            String v = tm.getSimCountryIso();
            return v != null ? v : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    /** Native DEX bridge for {@link TelephonyManager#getNetworkCountryIso()}. */
    public static String interceptNetworkCountryIso(TelephonyManager tm) {
        if (tm == null) return "";
        if (!ZaxorMapsPrefs.isMasterPaused() && ZaxorMapsPrefs.timelineRegionUnlockerPatched()
                && !ZaxorMapsPrefs.SPOOF_SIM_COUNTRY.isEmpty()) {
            ZaxorMapsPrefs.recordHit("region.net_country_spoof");
            return normalizeSimCountry(ZaxorMapsPrefs.SPOOF_SIM_COUNTRY);
        }
        try {
            String v = tm.getNetworkCountryIso();
            return v != null ? v : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    /** Native DEX bridge for {@link TelephonyManager#getSimOperator()}. */
    public static String interceptSimOperator(TelephonyManager tm) {
        if (tm == null) return "";
        if (!ZaxorMapsPrefs.isMasterPaused() && ZaxorMapsPrefs.timelineRegionUnlockerPatched()
                && !ZaxorMapsPrefs.SPOOF_SIM_COUNTRY.isEmpty()) {
            return resolveOperatorForCountry(ZaxorMapsPrefs.SPOOF_SIM_COUNTRY);
        }
        try {
            String v = tm.getSimOperator();
            return v != null ? v : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static boolean isBottomNavBarLabel(String raw) {
        if (raw == null || raw.isEmpty()) return false;
        String lower = raw.trim().toLowerCase(Locale.ROOT);
        return lower.equals("explore") || lower.equals("you") || lower.equals("contribute")
                || lower.equals("khám phá") || lower.equals("bạn") || lower.equals("đóng góp");
    }

    public static boolean isCategoryChipLabel(String raw) {
        if (raw == null || raw.isEmpty()) return false;
        String lower = raw.trim().toLowerCase(Locale.ROOT);
        return lower.equals("restaurants") || lower.equals("coffee") || lower.equals("hotels")
                || lower.equals("gas") || lower.equals("groceries")
                || lower.equals("nhà hàng") || lower.equals("cà phê") || lower.equals("khách sạn")
                || lower.equals("trạm xăng") || lower.equals("cửa hàng tạp hóa");
    }

    public static boolean isLiveViewArLabel(String raw) {
        if (raw == null || raw.isEmpty()) return false;
        String lower = raw.trim().toLowerCase(Locale.ROOT);
        return lower.contains("live view") || lower.contains("chế độ xem trực tiếp")
                || lower.contains("lens in maps") || lower.contains("ống kính trong maps");
    }

    public static boolean isRecenterButtonLabel(String raw) {
        if (raw == null || raw.isEmpty()) return false;
        String lower = raw.trim().toLowerCase(Locale.ROOT);
        return lower.equals("re-center") || lower.equals("recenter") || lower.equals("định tâm lại")
                || lower.contains("re-center map") || lower.contains("về vị trí của tôi");
    }

    public static void onActivityResume(Activity activity) {
        if (activity == null) return;
        if (ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.ultraCleanCanvasPatched()) {
            removeObserver(activity);
            return;
        }
        boolean active = ZaxorMapsPrefs.HIDE_BOTTOM_NAV_BAR
                || ZaxorMapsPrefs.HIDE_CATEGORY_CHIPS
                || ZaxorMapsPrefs.HIDE_LIVE_VIEW_AR
                || ZaxorMapsPrefs.AUTO_RECENTER_SEC > 0;
        if (!active) {
            removeObserver(activity);
            return;
        }
        installObserver(activity);
        runChromePass(activity);
    }

    public static void onActivityPause(Activity activity) {
        if (activity == null) return;
        removeObserver(activity);
        Runnable r = RECENTER_TASKS.remove(activity);
        if (r != null) MAIN.removeCallbacks(r);
    }

    private static void installObserver(final Activity activity) {
        try {
            if (LISTENERS.containsKey(activity)) return;
            View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
            if (decor == null) return;
            ViewTreeObserver.OnGlobalLayoutListener l = new ViewTreeObserver.OnGlobalLayoutListener() {
                private long lastMs = 0L;

                @Override
                public void onGlobalLayout() {
                    long now = SystemClock.uptimeMillis();
                    if (now - lastMs < 450L) return;
                    lastMs = now;
                    runChromePass(activity);
                }
            };
            decor.getViewTreeObserver().addOnGlobalLayoutListener(l);
            LISTENERS.put(activity, l);
        } catch (Throwable ignored) {}
    }

    private static void removeObserver(Activity activity) {
        try {
            ViewTreeObserver.OnGlobalLayoutListener l = LISTENERS.remove(activity);
            if (l == null || activity.getWindow() == null) return;
            View decor = activity.getWindow().getDecorView();
            if (decor != null && decor.getViewTreeObserver().isAlive()) {
                decor.getViewTreeObserver().removeOnGlobalLayoutListener(l);
            }
        } catch (Throwable ignored) {}
    }

    private static void runChromePass(final Activity activity) {
        if (activity == null || ZaxorMapsPrefs.isMasterPaused()) return;
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (decor == null) return;
        scanTree(activity, decor, 0);
    }

    private static void scanTree(final Activity activity, View v, int depth) {
        if (v == null || depth > 16 || v.getVisibility() == View.GONE) return;
        Object tag = v.getTag();
        if (tag instanceof String && ((String) tag).startsWith("zaxor_")) return;

        String label = "";
        if (v instanceof android.widget.TextView && ((android.widget.TextView) v).getText() != null) {
            label = ((android.widget.TextView) v).getText().toString().trim().toLowerCase(Locale.ROOT);
        }
        String desc = v.getContentDescription() != null
                ? v.getContentDescription().toString().trim().toLowerCase(Locale.ROOT) : "";
        String key = !label.isEmpty() ? label : desc;

        if (ZaxorMapsPrefs.HIDE_LIVE_VIEW_AR && (isLiveViewArLabel(label) || isLiveViewArLabel(desc))) {
            v.setVisibility(View.GONE);
            ZaxorMapsPrefs.recordHit("canvas.live_view_hidden");
            return;
        }
        if (ZaxorMapsPrefs.HIDE_CATEGORY_CHIPS && isCategoryChipLabel(key)) {
            if (v.getParent() instanceof ViewGroup) {
                ((ViewGroup) v.getParent()).setVisibility(View.GONE);
                ZaxorMapsPrefs.recordHit("canvas.category_chips_hidden");
                return;
            }
        }
        if (ZaxorMapsPrefs.HIDE_BOTTOM_NAV_BAR && isBottomNavBarLabel(key)) {
            View p = v.getParent() instanceof View ? (View) v.getParent() : null;
            View gp = (p != null && p.getParent() instanceof View) ? (View) p.getParent() : null;
            if (gp != null && gp.getVisibility() != View.GONE) {
                gp.setVisibility(View.GONE);
                ZaxorMapsPrefs.recordHit("canvas.bottom_bar_hidden");
                return;
            }
        }
        if (ZaxorMapsPrefs.AUTO_RECENTER_SEC > 0 && v.isClickable()
                && (isRecenterButtonLabel(label) || isRecenterButtonLabel(desc))) {
            scheduleAutoRecenter(activity, v, ZaxorMapsPrefs.AUTO_RECENTER_SEC * 1000L);
        }

        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                scanTree(activity, vg.getChildAt(i), depth + 1);
            }
        }
    }

    private static void scheduleAutoRecenter(final Activity activity, final View recenterBtn, long delayMs) {
        if (RECENTER_TASKS.containsKey(activity)) return;
        Runnable task = new Runnable() {
            @Override
            public void run() {
                RECENTER_TASKS.remove(activity);
                if (!activity.isFinishing() && !activity.isDestroyed()
                        && recenterBtn.isAttachedToWindow() && recenterBtn.getVisibility() == View.VISIBLE) {
                    recenterBtn.performClick();
                    ZaxorMapsPrefs.recordHit("canvas.auto_recentered");
                }
            }
        };
        RECENTER_TASKS.put(activity, task);
        MAIN.postDelayed(task, Math.max(3000L, Math.min(30_000L, delayMs)));
    }
}
