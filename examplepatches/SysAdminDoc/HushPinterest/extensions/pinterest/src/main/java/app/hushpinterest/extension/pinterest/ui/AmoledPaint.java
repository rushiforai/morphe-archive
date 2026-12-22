/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.view.View;

import java.util.Arrays;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * How {@link AmoledBlack} turns a view's fill black and gives it back: a plain color, a shape, a
 * layer list, a fade, a tint or a card's tint. Each fill or tint painted here is kept with what it
 * had before, so off, Pause or light mode give that back. Also the small reads every part of
 * AMOLED black shares: Pinterest's ids by name, dark mode, and whether a view is on show.
 */
final class AmoledPaint {
    private AmoledPaint() {}

    /** The fill or tint each painted view had before, so off, Pause or light mode gives it back. */
    private static final Map<GradientDrawable, ColorStateList> shapes = new WeakHashMap<>();
    private static final Map<GradientDrawable, int[]> fades = new WeakHashMap<>();
    private static final Map<ColorDrawable, Integer> colors = new WeakHashMap<>();
    private static final Map<View, ColorStateList> tints = new WeakHashMap<>();
    /** The tint each card had before it turned black, null when it had none. */
    private static final Map<View, ColorStateList> cards = new WeakHashMap<>();

    static int id(View view, String name) {
        return view.getResources().getIdentifier(name, "id", view.getContext().getPackageName());
    }

    static boolean night(View view) {
        return (view.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    /** A pin's page keeps the bar in the window and hides it. */
    static boolean visible(View view) {
        for (View current = view; current != null;) {
            if (current.getVisibility() != View.VISIBLE) return false;
            current = current.getParent() instanceof View ? (View) current.getParent() : null;
        }
        return true;
    }

    /** Whether the view's background shows through a tint, its own or one painted here, which is then what changes. */
    static boolean tinted(View view) {
        return view.getBackgroundTintList() != null || tints.containsKey(view);
    }

    /**
     * A view that holds a sheet's gray, whether as its own fill or as a layer of one. A ripple is a
     * layer list too. [washes] also takes a layer's see-through gray, as [paint] does for a shape.
     * A tint draws over every layer's own color (14.43.0's Gestalt buttons, #21), so it's the tint
     * that changes then.
     */
    static void paintFill(View fill, boolean black, boolean washes) {
        if (fill.getBackgroundTintList() != null || tints.containsKey(fill)) {
            tint(fill, black, washes);
            return;
        }
        Drawable background = fill.getBackground();
        if (background instanceof LayerDrawable) paint((LayerDrawable) background, black, washes);
        else if (background instanceof GradientDrawable) {
            GradientDrawable shape = (GradientDrawable) background;
            if (!washes && (shape.getColors() != null || fades.containsKey(shape))) paintFade(shape, black);
            else paint(shape, black, washes);
        }
        else if (background instanceof ColorDrawable) paint((ColorDrawable) background, black, washes);
    }

    /**
     * A part that keeps a color of its own: nothing painted on it is given back over that color
     * once the switch goes off.
     */
    static void forget(View part) {
        tints.remove(part);
        Drawable fill = part.getBackground();
        if (fill instanceof GradientDrawable) shapes.remove(fill);
        else if (fill instanceof ColorDrawable) colors.remove(fill);
    }

    /** A sheet's fade into its buttons, a gradient from the sheet's gray to clear: the same fade, from black. */
    private static void paintFade(GradientDrawable fade, boolean black) {
        if (!black) {
            int[] original = fades.remove(fade);
            if (original != null) fade.setColors(original);
            return;
        }
        int[] stops = fade.getColors();
        if (stops == null || fades.containsKey(fade)) return;
        int[] dark = new int[stops.length];
        for (int index = 0; index < stops.length; index++) dark[index] = stops[index] & 0xFF000000;
        if (Arrays.equals(dark, stops)) return;
        fade.mutate();
        fades.put(fade, stops);
        fade.setColors(dark);
    }

    /**
     * A sheet's rounded card is a solid shape layered over a clear one. Layers loaded from one
     * resource share their shapes until the whole drawable is mutated, and Pinterest's other
     * sheets load the same one.
     */
    private static void paint(LayerDrawable layers, boolean black, boolean washes) {
        if (black) layers.mutate();
        for (int index = 0; index < layers.getNumberOfLayers(); index++) {
            Drawable layer = layers.getDrawable(index);
            if (layer instanceof GradientDrawable) paint((GradientDrawable) layer, black, washes);
        }
    }

    /** A tint Pinterest set since the card turned black is the one off gives back. */
    static void paintCard(View card, boolean black) {
        if (!black) {
            if (cards.containsKey(card)) card.setBackgroundTintList(cards.remove(card));
            return;
        }
        ColorStateList tint = card.getBackgroundTintList();
        if (card.getBackground() == null || tint != null && isBlack(tint)) return;
        cards.put(card, tint);
        card.setBackgroundTintList(ColorStateList.valueOf(Color.BLACK));
    }

    static void paint(View view, boolean black) {
        if (view == null) return;
        // A tint colors the whole background over its own fill, so the tint is what changes.
        if (view.getBackgroundTintList() != null || tints.containsKey(view)) {
            tint(view, black);
            return;
        }
        Drawable background = view.getBackground();
        if (background instanceof GradientDrawable) paint((GradientDrawable) background, black);
        else if (background instanceof ColorDrawable) paint((ColorDrawable) background, black);
    }

    private static void paint(GradientDrawable shape, boolean black) {
        paint(shape, black, false);
    }

    /** [washes] also takes a fill that is partly see-through, never one that is fully clear. */
    static void paint(GradientDrawable shape, boolean black, boolean washes) {
        if (!black) {
            ColorStateList original = shapes.remove(shape);
            if (original != null) shape.setColor(original);
            return;
        }
        ColorStateList fill = shape.getColor();
        if (fill == null || shape.getColors() != null || isBlack(fill)) return;
        int alpha = Color.alpha(fill.getDefaultColor());
        if (washes ? alpha == 0 : alpha != 0xFF) return;
        // Drawables loaded from one resource share their state until one is mutated, and the bar's
        // shape comes from a resource other views could load too.
        shape.mutate();
        shapes.put(shape, fill);
        shape.setColor(Color.BLACK);
    }

    private static void tint(View view, boolean black) {
        tint(view, black, false);
    }

    /** [washes] also takes a tint that is partly see-through, never one that is fully clear. */
    private static void tint(View view, boolean black, boolean washes) {
        if (!black) {
            ColorStateList original = tints.remove(view);
            if (original != null) view.setBackgroundTintList(original);
            return;
        }
        ColorStateList tint = view.getBackgroundTintList();
        if (tint == null || isBlack(tint)) return;
        int alpha = Color.alpha(tint.getDefaultColor());
        if (washes ? alpha == 0 : alpha != 0xFF) return;
        tints.put(view, tint);
        view.setBackgroundTintList(ColorStateList.valueOf(Color.BLACK));
    }

    private static void paint(ColorDrawable fill, boolean black) {
        paint(fill, black, false);
    }

    /** [washes] also takes a fill that is partly see-through, never one that is fully clear. */
    private static void paint(ColorDrawable fill, boolean black, boolean washes) {
        if (!black) {
            Integer original = colors.remove(fill);
            // Pinterest gives the strip each page's own color, and a color it set since isn't ours to undo.
            if (original != null && fill.getColor() == Color.BLACK) fill.setColor(original);
            return;
        }
        int color = fill.getColor();
        int alpha = Color.alpha(color);
        if ((washes ? alpha == 0 : alpha != 0xFF) || color == Color.BLACK) return;
        fill.mutate();
        colors.put(fill, color);
        fill.setColor(Color.BLACK);
    }

    static boolean opaque(int color) {
        return Color.alpha(color) == 0xFF;
    }

    static boolean isBlack(ColorStateList fill) {
        return !fill.isStateful() && fill.getDefaultColor() == Color.BLACK;
    }
}
