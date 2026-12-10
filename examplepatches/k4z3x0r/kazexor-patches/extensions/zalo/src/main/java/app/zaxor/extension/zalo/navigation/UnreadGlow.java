/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.navigation;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.Build;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

import app.zaxor.extension.zalo.settings.ZaxorPrefs;

/**
 * Draws a subtle pulsing radial glow halo behind unread tab badges inside the Liquid Glass
 * navigation dock, reusing a single origin-centered shader and caching badge views to keep
 * rendering allocation-free and battery-friendly.
 */
public final class UnreadGlow {
    private static final float PULSE_PERIOD_MS = 2200f;
    private static final long BADGE_RESCAN_INTERVAL_MS = 500L;
    private static final Paint GLOW_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final WeakHashMap<ViewGroup, BadgeCache> BADGE_CACHE = new WeakHashMap<>();

    private static RadialGradient cachedShader;
    private static float cachedRadius = -1f;
    private static boolean cachedDark;

    private static final class BadgeCache {
        long lastScanMs;
        int childCount;
        final List<WeakReference<View>> tabs = new ArrayList<>();
        final List<WeakReference<View>> badges = new ArrayList<>();
    }

    private UnreadGlow() { }

    public static boolean isEnabled(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.LIQUID_GLASS_UNREAD_GLOW, false);
    }

    /** Pure pulse intensity helper [0.35..1.0] for unit tests and frame rendering. */
    public static float pulseFactor(long uptimeMs, boolean animatorsEnabled) {
        if (!animatorsEnabled) return 0.72f;
        double phase = (uptimeMs % (long) PULSE_PERIOD_MS) / (double) PULSE_PERIOD_MS * Math.PI * 2.0;
        return 0.675f + 0.325f * (float) Math.cos(phase);
    }

    /** Draws a soft glow behind any tab child currently showing a visible numeric badge or dot. */
    static boolean drawOnTabBar(Canvas canvas, ViewGroup tabBar, boolean dark) {
        if (canvas == null || tabBar == null || !tabBar.isShown() || !isEnabled(tabBar.getContext())) {
            return false;
        }
        LinearLayout row = null;
        for (int i = 0; i < tabBar.getChildCount(); i++) {
            if (tabBar.getChildAt(i) instanceof LinearLayout) {
                row = (LinearLayout) tabBar.getChildAt(i);
                break;
            }
        }
        if (row == null || row.getChildCount() == 0) return false;

        long now = SystemClock.uptimeMillis();
        BadgeCache cache = resolveBadges(tabBar, row, now);
        if (cache.tabs.isEmpty()) return false;

        boolean animators = Build.VERSION.SDK_INT < 26 || ValueAnimator.areAnimatorsEnabled();
        float pulse = pulseFactor(now, animators);
        float density = tabBar.getResources().getDisplayMetrics().density;
        float radius = 22f * density;
        ensureShader(radius, dark);
        int alpha = Math.round((dark ? 78 : 52) * pulse);
        GLOW_PAINT.setAlpha(alpha);

        boolean drewAny = false;
        for (int i = 0; i < cache.tabs.size(); i++) {
            View tab = cache.tabs.get(i).get();
            View badge = cache.badges.get(i).get();
            if (tab == null || badge == null || !isBadgeActive(badge)) continue;
            float cx = tabBar.getLeft() + row.getLeft() + tab.getLeft() + tab.getWidth() * 0.5f;
            float cy = tabBar.getTop() + row.getTop() + tab.getTop() + tab.getHeight() * 0.5f;
            canvas.save();
            canvas.translate(cx, cy);
            canvas.drawCircle(0f, 0f, radius, GLOW_PAINT);
            canvas.restore();
            drewAny = true;
        }
        return drewAny && animators && tabBar.isShown();
    }

    private static void ensureShader(float radius, boolean dark) {
        if (cachedShader == null || Math.abs(cachedRadius - radius) > 0.25f || cachedDark != dark) {
            int baseRgb = dark ? 0x3B9EFF : 0x0068FF;
            cachedShader = new RadialGradient(
                0f, 0f, Math.max(1f, radius),
                0xFF000000 | baseRgb, Color.TRANSPARENT, Shader.TileMode.CLAMP);
            cachedRadius = radius;
            cachedDark = dark;
            GLOW_PAINT.setShader(cachedShader);
        }
    }

    private static BadgeCache resolveBadges(ViewGroup tabBar, LinearLayout row, long now) {
        BadgeCache cache = BADGE_CACHE.get(tabBar);
        int count = row.getChildCount();
        if (cache != null && cache.childCount == count && (now - cache.lastScanMs) < BADGE_RESCAN_INTERVAL_MS) {
            return cache;
        }
        if (cache == null) {
            cache = new BadgeCache();
            BADGE_CACHE.put(tabBar, cache);
        }
        cache.lastScanMs = now;
        cache.childCount = count;
        cache.tabs.clear();
        cache.badges.clear();
        for (int i = 0; i < count; i++) {
            View tab = row.getChildAt(i);
            View badge = findBadgeView(tab);
            if (badge != null) {
                cache.tabs.add(new WeakReference<>(tab));
                cache.badges.add(new WeakReference<>(badge));
            }
        }
        return cache;
    }

    private static boolean isBadgeActive(View badge) {
        if (badge == null || badge.getVisibility() != View.VISIBLE) return false;
        if (badge instanceof TextView) {
            CharSequence t = ((TextView) badge).getText();
            return t != null && t.length() > 0 && !"0".contentEquals(t);
        }
        return true;
    }

    private static View findBadgeView(View v) {
        if (v == null) return null;
        int id = v.getId();
        if (id != View.NO_ID) {
            try {
                String name = v.getResources().getResourceEntryName(id);
                if (name != null && (name.contains("numnotification") || name.contains("badge"))) {
                    return v;
                }
            } catch (RuntimeException ignored) { }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View hit = findBadgeView(vg.getChildAt(i));
                if (hit != null) return hit;
            }
        }
        return null;
    }
}
