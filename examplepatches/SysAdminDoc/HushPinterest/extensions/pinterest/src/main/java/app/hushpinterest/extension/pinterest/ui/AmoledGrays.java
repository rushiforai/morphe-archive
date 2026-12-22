/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import android.content.res.ColorStateList;
import android.graphics.Color;

/**
 * Pinterest's dark button grays told apart from its colors, and the levels curve that takes those
 * grays to black and keeps white white, for the buttons, chips and filters {@link AmoledBlack}
 * paints through a tint or a fill of its own.
 */
final class AmoledGrays {
    private AmoledGrays() {}

    /**
     * The lightest gray the profile's filter buttons turn black from. Their gray is #222226 at night
     * (14.44.0); each channel is stretched so this level lands on black and white stays white.
     */
    static final int DARKEST_KEPT = 64;
    /** The lightest a channel of a button gray gets over black for Black buttons to take it. */
    static final int DARK_GRAY_MOST = 0x80;
    /** How far apart a button gray's channels may be, so red, blue and the rest keep their look. */
    static final int GRAY_SPREAD = 0x20;

    /**
     * Whether [color] is one of Pinterest's button grays as it shows over black: next to no color
     * in it, and no lighter than {@link #DARK_GRAY_MOST}. None at all stays out.
     */
    static boolean darkGray(int color) {
        int alpha = Color.alpha(color);
        if (alpha == 0) return false;
        int red = Color.red(color) * alpha / 255, green = Color.green(color) * alpha / 255, blue = Color.blue(color) * alpha / 255;
        int most = Math.max(red, Math.max(green, blue)), least = Math.min(red, Math.min(green, blue));
        return most <= DARK_GRAY_MOST && most - least <= GRAY_SPREAD;
    }

    /**
     * [color] as it shows over black, each channel stretched so DARKEST_KEPT and below land on
     * black and white stays white, drawn solid. Pinterest's button gray at night is a light gray at
     * 30% (#4D72727E in 14.44.0), which the curve alone would only lighten. No color stays none.
     */
    static int leveled(int color) {
        int alpha = Color.alpha(color);
        if (alpha == 0) return color;
        return Color.rgb(level(Color.red(color), alpha), level(Color.green(color), alpha), level(Color.blue(color), alpha));
    }

    private static int level(int channel, int alpha) {
        float overBlack = channel * alpha / 255f;
        return Math.max(0, Math.min(255, Math.round((overBlack - DARKEST_KEPT) * 255f / (255 - DARKEST_KEPT))));
    }

    /**
     * Pinterest's tint with each color through the levels curve, state by state: a picked button's
     * white still white. Its gray at rest goes pure black when it's one of the dark button grays,
     * which the curve alone only darkens when it's opaque (14.45.0's #494943 to #0C0C04), and a
     * pressed or picked color keeps the curve. Off, Pause or light mode give back [original].
     */
    static final class LeveledTint extends ColorStateList {
        final ColorStateList original;

        LeveledTint(ColorStateList original) {
            super(new int[][] {new int[0]}, new int[] {atRest(original.getDefaultColor())});
            this.original = original;
        }

        private static int atRest(int color) {
            return darkGray(color) ? Color.BLACK : leveled(color);
        }

        @Override public int getColorForState(int[] stateSet, int defaultColor) {
            int color = original.getColorForState(stateSet, defaultColor);
            return color == original.getDefaultColor() ? atRest(color) : leveled(color);
        }

        @Override public int getDefaultColor() {
            return atRest(original.getDefaultColor());
        }

        @Override public boolean isStateful() {
            return original.isStateful();
        }

        @Override public boolean isOpaque() {
            return original.isOpaque();
        }

        @Override public int getChangingConfigurations() {
            return original.getChangingConfigurations();
        }

        @Override public ColorStateList withAlpha(int alpha) {
            return new LeveledTint(original.withAlpha(alpha));
        }
    }

    /**
     * A search guide's fill: Pinterest's gray at rest pure black, the way the cards built from the
     * same secondary gray go, which the levels curve alone only darkens (#494943 to #0C0C04). Any
     * other state's color goes through the curve. Off, Pause or light mode give back [original].
     */
    static final class BlackFill extends ColorStateList {
        final ColorStateList original;

        BlackFill(ColorStateList original) {
            super(new int[][] {new int[0]}, new int[] {Color.BLACK});
            this.original = original;
        }

        @Override public int getColorForState(int[] stateSet, int defaultColor) {
            int color = original.getColorForState(stateSet, defaultColor);
            return color == original.getDefaultColor() ? Color.BLACK : leveled(color);
        }

        @Override public int getDefaultColor() {
            return Color.BLACK;
        }

        @Override public boolean isStateful() {
            return original.isStateful();
        }

        @Override public boolean isOpaque() {
            return true;
        }

        @Override public int getChangingConfigurations() {
            return original.getChangingConfigurations();
        }

        @Override public ColorStateList withAlpha(int alpha) {
            return new BlackFill(original.withAlpha(alpha));
        }
    }
}
