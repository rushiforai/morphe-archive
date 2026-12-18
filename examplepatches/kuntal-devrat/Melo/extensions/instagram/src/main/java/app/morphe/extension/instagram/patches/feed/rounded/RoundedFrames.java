/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 * Ported & fixed for Melo from crimera/piko#2432 by vippium.
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.patches.feed.rounded;

import android.graphics.Outline;
import android.view.View;
import android.view.ViewOutlineProvider;

import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

public final class RoundedFrames {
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

        Rounded(float radius) {
            this.radius = radius;
        }

        @Override
        public void getOutline(View view, Outline outline) {
            int w = view.getWidth();
            int h = view.getHeight();
            if (w <= 0 || h <= 0) return;
            outline.setRoundRect(0, 0, w, h, radius);
        }
    }

    private final Map<View, Kept> kept = new WeakHashMap<>();
    private Rounded cachedProvider;
    private float cachedRadius = -1f;

    private ViewOutlineProvider providerFor(float radius) {
        if (cachedProvider == null || cachedRadius != radius) {
            cachedRadius = radius;
            cachedProvider = new Rounded(radius);
        }
        return cachedProvider;
    }

    public boolean round(View view, float radius) {
        Kept before = kept.get(view);
        if (before == null) {
            before = new Kept(view);
            kept.put(view, before);
        } else if (before.radius == radius) {
            return false;
        }
        before.radius = radius;
        view.setOutlineProvider(providerFor(radius));
        view.setClipToOutline(true);
        return true;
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
