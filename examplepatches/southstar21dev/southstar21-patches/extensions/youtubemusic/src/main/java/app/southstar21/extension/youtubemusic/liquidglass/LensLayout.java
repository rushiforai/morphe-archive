/*
 * Portions of this file are adapted from Kyant0/AndroidLiquidGlass
 * (https://github.com/Kyant0/AndroidLiquidGlass), Copyright 2025 Kyant, licensed under the
 * Apache License, Version 2.0 (see LICENSES/AndroidLiquidGlass-Apache-2.0.txt): the drop's
 * movement (LiquidBottomTabs.kt). Changed for this project: ported from Kotlin and Compose to
 * Java and Android Views, and adjusted as noted in the comments below.
 */
package app.southstar21.extension.youtubemusic.liquidglass;

import android.annotation.SuppressLint;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.RectF;
import android.view.View;
import android.view.ViewGroup;

/**
 * Keeps a {@link LiquidGlassLens} in step with the tab bar: the selected tab, the tabs' ink, the
 * pill and the bar's shrink while scrolling.
 */
@SuppressLint("NewApi")
final class LensLayout {
    private final LiquidGlassLens owner;
    private final float density;

    private float appliedMinimize = -1f;
    private boolean styleApplied;
    /** Since when no tab has been marked selected (uptime ms), 0 while one is. */
    private long noneSince;
    /** Whether this spell with none marked was already looked at. */
    private boolean noneHandled;
    /** How long no tab may be marked before it's taken as YouTube Music's own state. */
    private static final long NONE_GRACE_MS = 300;
    private android.graphics.Bitmap inkBitmap;

    LensLayout(LiquidGlassLens owner) {
        this.owner = owner;
        this.density = owner.density;
    }

    /**
     * Called by the controller every pre-draw to follow the bar around. {@code backdropChanged}:
     * what's behind may have moved, so the drop's refraction must be redrawn even at rest.
     */
    void sync(boolean backdropChanged) {
        applyStyle(owner.style().southstar21);
        if (owner.getVisibility() != owner.bar.getVisibility()) owner.setVisibility(owner.bar.getVisibility());
        // Centered on the bar, however the parent lays the taller view out.
        float ty = owner.bar.getTranslationY() + owner.bar.getTop() - owner.extraTop / 2f - owner.getTop();
        if (owner.getTranslationY() != ty) owner.setTranslationY(ty);
        if (owner.getAlpha() != owner.bar.getAlpha()) owner.setAlpha(owner.bar.getAlpha());

        View selected = selectedTab();
        // Back from Search YouTube Music marks no tab selected, though it shows a tab's page
        // again (Home's, whichever tab Search was opened from) with that tab's filled icon. Once
        // none has been marked for longer than a switch between tabs takes, the lens goes to the
        // tab whose icon is filled, told by how much of it is painted.
        if (selected != null) {
            noneSince = 0;
            noneHandled = false;
        } else if (owner.lastSelected != null && !noneHandled) {
            long now = android.os.SystemClock.uptimeMillis();
            if (noneSince == 0) {
                noneSince = now;
                // Nothing else may draw meanwhile: a frame to look again.
                owner.postInvalidateDelayed(NONE_GRACE_MS + 20);
            } else if (now - noneSince >= NONE_GRACE_MS) {
                noneHandled = true;
                View filled = filledTab();
                if (filled != null) selected = filled;
            }
        }
        // While YouTube Music switches tabs there can be a frame with none selected. Keep the lens
        // where it is instead of hiding it and then snapping it onto the new tab.
        if (selected == null && owner.lastSelected != null && owner.tabs.views().contains(owner.lastSelected)
                && owner.lastSelected.getVisibility() != View.GONE) {
            selected = owner.lastSelected;
        }
        // On a cold start YouTube Music opens Home without marking any tab selected, so the lens
        // had nowhere to sit and flew in from nowhere on the first press. Start it on the first
        // tab (Home) until YouTube Music selects one.
        if (selected == null && owner.lastSelected == null) selected = firstLaidOutTab();
        if (selected != owner.lastSelected && owner.lastSelected != null) owner.expand();
        applyMinimize(selected);
        if (owner.southstar21) owner.glass.setGlow(owner.glow.value, owner.x.value + owner.getLeft() - owner.bar.getLeft());
        if (selected != owner.lastSelected) {
            if (owner.lastSelected == null || selected == null) {
                if (selected != null) owner.x.snap(owner.centerOf(selected));
            } else if (!owner.dragging) {
                float c = owner.centerOf(selected);
                owner.x.target = c;
                owner.returnAt = 0;
                if (owner.southstar21) {
                    // The drop swells, travels and deflates on
                    // arrival. Not again if a tap already brought it there.
                    if (!owner.tracking && Math.abs(owner.x.value - c) > settleDistance()) {
                        owner.press.target = 1f;
                        setDropScale(owner.style().dropScale);
                        owner.settleOnArrival = true;
                    }
                } else if (!owner.tracking) {
                    // Short pop while sliding to a tab chosen some other way (e.g. swipe paging).
                    owner.press.kick(2.5f);
                }
            }
            owner.lastSelected = selected;
            if (selected != null) noteInksSoon(selected);
            owner.startAnimating();
        } else if (selected != null && !owner.tracking && owner.returnAt == 0 && !(owner.southstar21 && owner.pendingClick != null)) {
            // (In the southstar21 style a released drop waits on the tab it went to, for the
            // click it's about to send or for YouTube Music to select it, before following again.)
            // Follow the tab when the bar moves under it (layout, shrinking while scrolling).
            // A settled lens stays locked to the tab; one still gliding is only retargeted, so
            // it never jumps mid-animation.
            float c = owner.centerOf(selected);
            boolean settled = Math.abs(owner.x.value - owner.x.target) < 2 * density;
            if (settled) {
                if (Math.abs(owner.x.value - c) > 0.5f) owner.x.snap(c);
            } else if (Math.abs(owner.x.target - c) > 0.5f) {
                owner.x.target = c;
                owner.startAnimating();
            }
        }
        // Only when something changed: an unconditional invalidate here kept the app drawing
        // every frame.
        if (backdropChanged || owner.tracking || owner.isAnimating()) owner.invalidate();
    }

    /**
     * Scales the whole bar down around its bottom center while content scrolls, like iOS
     * Instagram: the pill and all its tabs shrink together and stay tappable. (Off here.)
     */
    private void applyMinimize(View selected) {
        float m = Math.max(0f, Math.min(1f, owner.minimize.value));
        float swell = 1f;
        float leanPx = 0f;
        if (owner.southstar21) {
            // While the drop is pressed the bar shrinks back by 20dp across, so the drop stands
            // out from it, and leans up to 4dp with a drag.
            float width = Math.max(1f, owner.glass.getFullPill().width());
            swell = 1f - 20f * density / width * Math.max(0f, Math.min(1f, owner.press.value));
            float f = Math.max(-1f, Math.min(1f, owner.lean.value / width));
            float a = Math.abs(f);
            leanPx = 4f * density * Math.signum(f) * (1f - (1f - a) * (1f - a));
            owner.glass.setLiquid(0f);
        } else {
            // iOS: while a finger is down the bar zooms in a little (10dp across) and its glass
            // turns more liquid (see LiquidGlassDrawable.setLiquid).
            float width = Math.max(1f, owner.glass.getFullPill().width());
            float h = Math.max(0f, owner.hold.value);
            swell = 1f + 10f * density / width * h;
            owner.glass.setLiquid(Math.min(1.2f, h));
            leanPx = Math.round(owner.rubber.value * 2f) / 2f;
            // The capsule rides along with the bar: shift it by exactly as much as the bar
            // moves, so it neither lags behind the bar nor has to jump to catch up.
            if (leanPx != owner.appliedLean) owner.x.value += leanPx - owner.appliedLean;
        }
        boolean transformed = swell != 1f || leanPx != 0f || owner.appliedSwell != 1f || owner.appliedLean != 0f;
        if (m == appliedMinimize && swell == owner.appliedSwell && leanPx == owner.appliedLean && selected == owner.lastSelected) {
            return;
        }
        appliedMinimize = m;
        owner.appliedSwell = swell;
        owner.appliedLean = leanPx;

        owner.glass.setMinimize(m);
        owner.glass.setPaneTransform(swell, leanPx);
        owner.bar.invalidateOutline();

        RectF full = owner.glass.getFullPill();
        float scale = owner.glass.currentScale();
        // The swell is around the shrunk pill's center, half its height above the shared pivot.
        float swellDy = full.height() * scale / 2f * (swell - 1f);
        for (View child : owner.tabs.transformed()) {
            // Shared pivot so the tabs keep their spacing relative to the shrinking pill.
            child.setPivotX(full.centerX() - child.getLeft());
            child.setPivotY(full.bottom - child.getTop());
            child.setScaleX(scale * swell);
            child.setScaleY(scale * swell);
            // Only touch the tabs' translation while the southstar21 style moves them.
            if (transformed) {
                child.setTranslationX(leanPx);
                child.setTranslationY(swellDy);
            }
        }
    }

    /** Switches the springs between the iOS style and the southstar21 style. */
    private void applyStyle(boolean on) {
        if (styleApplied && on == owner.southstar21) return;
        styleApplied = true;
        owner.southstar21 = on;
        // The drop moves on a stiff, critically damped spring; the iOS one overshoots a little.
        owner.x.tune(on ? 1000f : 420f, on ? 1f : 0.68f);
        owner.press.tune(on ? 1000f : 560f, on ? 1f : 0.62f);
        owner.minimize.tune(on ? 420f : 260f, 0.86f);
        owner.dropScaleX.snap(1f);
        owner.dropScaleY.snap(1f);
        owner.squash.snap(0f);
        owner.lean.snap(0f);
        owner.glow.snap(0f);
        owner.settleOnArrival = false;
        owner.pendingClick = null;
        owner.returnAt = 0;
        owner.overTab = null;
        if (!on) owner.press.target = owner.tracking ? 1f : 0f;
        owner.glass.setGlow(0f, 0f);
        owner.glass.setSouthstar21(on);
        owner.startAnimating();
    }

    void setDropScale(float scale) {
        owner.dropScaleX.target = scale;
        owner.dropScaleY.target = scale;
    }

    /** Distance between the first and last tab centers. */
    float tabRange() {
        float min = Float.MAX_VALUE, max = -Float.MAX_VALUE;
        for (View child : owner.tabs.views()) {
            if (child.getVisibility() != View.VISIBLE) continue;
            float c = LiquidGlassLens.barCenterOf(child);
            min = Math.min(min, c);
            max = Math.max(max, c);
        }
        return max > min ? max - min : Math.max(1f, owner.pill.width());
    }

    int visibleTabCount() {
        int n = 0;
        for (View child : owner.tabs.views()) {
            if (child.getVisibility() == View.VISIBLE) n++;
        }
        return n;
    }

    /** How close counts as arrived: within 2.5% of the bar's range. */
    float settleDistance() {
        return Math.max(density, 0.025f * tabRange());
    }

    /**
     * The selected tab. Right after a tap YouTube Music can briefly mark both the old and the new
     * tab selected, so prefer the one that wasn't selected before.
     */
    private View selectedTab() {
        View previous = null;
        for (View child : owner.tabs.views()) {
            if (child.getVisibility() == View.GONE || !(child.isSelected() || child.isActivated())) continue;
            if (child != owner.lastSelected) return child;
            previous = child;
        }
        return previous;
    }

    /**
     * Once YouTube Music has had time to swap the icons, notes how much of each tab's icon is
     * painted: filled on the tab shown, outlined on the others.
     */
    private void noteInksSoon(View shown) {
        owner.postDelayed(() -> {
            try {
                if (owner.lastSelected != shown || !owner.isAttachedToWindow()) return;
                for (View tab : owner.tabs.views()) {
                    float ink = ink(tab);
                    if (ink < 0f) continue;
                    float[] known = owner.inks.get(tab);
                    if (known == null) {
                        known = new float[]{Float.NaN, Float.NaN};
                        owner.inks.put(tab, known);
                    }
                    known[tab == shown ? 0 : 1] = ink;
                }
            } catch (Throwable ignored) {
                // Only a hint for later: without it the lens stays where it is.
            }
        }, 500);
    }

    /** The one tab whose icon is its filled one now, or null if that can't be told. */
    private View filledTab() {
        View found = null;
        for (View tab : owner.tabs.views()) {
            if (tab.getVisibility() == View.GONE) continue;
            float[] known = owner.inks.get(tab);
            if (known == null || Float.isNaN(known[0]) || Float.isNaN(known[1])
                    || Math.abs(known[0] - known[1]) < 0.02f) continue;
            float ink = ink(tab);
            if (ink < 0f) continue;
            if (Math.abs(ink - known[0]) < Math.abs(ink - known[1])) {
                if (found != null) return null;
                found = tab;
            }
        }
        return found;
    }

    /** How much of a tab's icon is painted (0 to 1), from a small copy of it; -1 without one. */
    private float ink(View tab) {
        android.widget.ImageView icon = iconOf(tab);
        android.graphics.drawable.Drawable drawable = icon == null ? null : icon.getDrawable();
        android.graphics.drawable.Drawable.ConstantState state = drawable == null ? null : drawable.getConstantState();
        if (state == null) return -1f;
        // A copy: the icon itself keeps its bounds.
        android.graphics.drawable.Drawable copy = state.newDrawable(icon.getResources());
        final int size = 32;
        if (inkBitmap == null) inkBitmap = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ALPHA_8);
        inkBitmap.eraseColor(Color.TRANSPARENT);
        copy.setBounds(0, 0, size, size);
        copy.draw(new Canvas(inkBitmap));
        java.nio.ByteBuffer pixels = java.nio.ByteBuffer.allocate(inkBitmap.getByteCount());
        inkBitmap.copyPixelsToBuffer(pixels);
        long sum = 0;
        for (byte b : pixels.array()) sum += b & 0xFF;
        return sum / (255f * size * size);
    }

    private static android.widget.ImageView iconOf(View view) {
        if (view instanceof android.widget.ImageView && ((android.widget.ImageView) view).getDrawable() != null) {
            return (android.widget.ImageView) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                android.widget.ImageView found = iconOf(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    /** The first visible tab once it's laid out, or null. */
    private View firstLaidOutTab() {
        for (View child : owner.tabs.views()) {
            if (child.getVisibility() == View.VISIBLE) return child.getWidth() > 0 ? child : null;
        }
        return null;
    }

    void updatePill() {
        RectF p = owner.glass.getPill();
        float dx = owner.bar.getLeft() - owner.getLeft();
        float dy = owner.bar.getTop() + owner.bar.getTranslationY() - owner.getTop() - owner.getTranslationY();
        owner.pill.set(p.left + dx, p.top + dy, p.right + dx, p.bottom + dy);
    }

    float currentRestWidth() {
        View ref = owner.lastSelected != null ? owner.lastSelected : (owner.tabs.views().isEmpty() ? null : owner.tabs.views().get(0));
        float tab = ref != null ? ref.getWidth() * ref.getScaleX() : owner.pill.height();
        // iOS Instagram's selected capsule is about 10dp wider than its tab.
        return Math.min(tab + owner.style().selectionWidthDp * density, owner.pill.width());
    }
}
