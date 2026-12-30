/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 * Ported & fixed for Melo from crimera/piko#2432 by vippium.
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.patches.feed.rounded;

import android.graphics.Outline;
import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;

import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.crimera.sharedPreference.SharedPref;
import app.morphe.extension.instagram.settings.StringSetting;

public final class RoundedFrames {
    public static final int MIN_RADIUS_DP = 0;
    public static final int MAX_RADIUS_DP = 48;
    public static final float DEFAULT_RADIUS_DP = 16f;

    public static float radiusDp(StringSetting setting) {
        try {
            String raw = SharedPref.getStringPref(setting);
            if (raw == null || raw.trim().isEmpty()) return DEFAULT_RADIUS_DP;
            float value = Float.parseFloat(raw.trim());
            if (Float.isNaN(value) || Float.isInfinite(value)) return DEFAULT_RADIUS_DP;
            return Math.max(MIN_RADIUS_DP, Math.min(MAX_RADIUS_DP, value));
        } catch (Throwable ignored) {
            return DEFAULT_RADIUS_DP;
        }
    }
    private static final class Kept {
        final ViewOutlineProvider provider;
        final boolean clipped;
        float radius;

        Kept(View view) {
            provider = view.getOutlineProvider();
            clipped = view.getClipToOutline();
        }
    }

    private static final class Rounded extends ViewOutlineProvider {
        final float radius;
        final boolean aroundChildren;
        final Rect given = new Rect();

        Rounded(float radius, boolean aroundChildren) {
            this.radius = radius;
            this.aroundChildren = aroundChildren;
        }

        Rect wanted(View view) {
            return aroundChildren ? shown(view) : new Rect(0, 0, view.getWidth(), view.getHeight());
        }

        @Override
        public void getOutline(View view, Outline outline) {
            int w = view.getWidth();
            int h = view.getHeight();
            if (w <= 0 || h <= 0) return;
            given.set(wanted(view));
            outline.setRoundRect(given, radius);
        }
    }

    static Rect shown(View view) {
        Rect whole = new Rect(0, 0, view.getWidth(), view.getHeight());
        if (!(view instanceof ViewGroup)) return whole;
        ViewGroup group = (ViewGroup) view;
        Rect covered = new Rect();
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getVisibility() == View.VISIBLE) covered.union(drawn(child));
        }
        return covered.isEmpty() || !covered.intersect(whole) ? whole : covered;
    }

    static Rect drawn(View child) {
        float scaleX = child.getScaleX();
        float scaleY = child.getScaleY();
        float left = child.getLeft() + child.getTranslationX() + child.getPivotX() * (1f - scaleX);
        float top = child.getTop() + child.getTranslationY() + child.getPivotY() * (1f - scaleY);
        float right = left + child.getWidth() * scaleX;
        float bottom = top + child.getHeight() * scaleY;
        return new Rect(
                (int) Math.floor(Math.min(left, right)),
                (int) Math.floor(Math.min(top, bottom)),
                (int) Math.ceil(Math.max(left, right)),
                (int) Math.ceil(Math.max(top, bottom)));
    }

    private final Map<View, Kept> kept = new WeakHashMap<>();
    private final boolean aroundChildren;
    private Rounded cachedProvider;
    private float cachedRadius = -1f;

    RoundedFrames() {
        this(false);
    }

    RoundedFrames(boolean aroundChildren) {
        this.aroundChildren = aroundChildren;
    }

    private ViewOutlineProvider providerFor(float radius) {
        if (aroundChildren) {
            return new Rounded(radius, true);
        }
        if (cachedProvider == null || cachedRadius != radius) {
            cachedRadius = radius;
            cachedProvider = new Rounded(radius, false);
        }
        return cachedProvider;
    }

    public boolean round(View view, float radius) {
        Kept before = kept.get(view);
        if (before == null) {
            before = new Kept(view);
            kept.put(view, before);
        } else if (before.radius == radius) {
            if (aroundChildren) follow(view);
            return false;
        }
        before.radius = radius;
        view.setOutlineProvider(providerFor(radius));
        view.setClipToOutline(true);
        return true;
    }

    private static void follow(View view) {
        ViewOutlineProvider provider = view.getOutlineProvider();
        if (provider instanceof Rounded) {
            Rounded rounded = (Rounded) provider;
            if (!rounded.given.equals(rounded.wanted(view))) view.invalidateOutline();
        }
    }

    void followChildren() {
        if (!aroundChildren) return;
        for (View view : new ArrayList<>(kept.keySet())) {
            if (view != null && view.isAttachedToWindow()) follow(view);
        }
    }

    public void updateAll(float radiusDp) {
        for (View view : new ArrayList<>(kept.keySet())) {
            if (view == null) continue;
            round(view, radiusDp * view.getResources().getDisplayMetrics().density);
        }
    }

    public void putBack() {
        for (Map.Entry<View, Kept> entry : new ArrayList<>(kept.entrySet())) {
            View view = entry.getKey();
            if (view == null) continue;
            view.setOutlineProvider(entry.getValue().provider);
            view.setClipToOutline(entry.getValue().clipped);
        }
        kept.clear();
    }

    public boolean isEmpty() {
        return kept.isEmpty();
    }
}
