/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */

package app.linkedin.extension;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

/**
 * A Material icon drawn from its SVG path data, which keeps the settings screen free of image
 * resources. Every path is authored on a 24x24 grid, so the bounds change only has to scale by
 * width/24 and offset by the view's left and top edges.
 */
public final class IconDrawable extends Drawable {
    /** The 24x24 grid the path data below is drawn on. */
    private static final float VIEWPORT = 24f;

    static final String ARROW_BACK = "M20,11H7.83l5.59,-5.59L12,4l-8,8 8,8 1.4"
            + "1,-1.41L7.83,13H20v-2z";
    static final String SEARCH = "M15.5,14h-0.79l-0.28,-0.27C15.41,12.59 1"
            + "6,11.11 16,9.5 16,5.91 13.09,3 9.5,3S3,5"
            + ".91 3,9.5 5.91,16 9.5,16c1.61,0 3.09,-0."
            + "59 4.23,-1.57l0.27,0.28v0.79l5,4.99L20.4"
            + "9,19l-4.99,-5zM9.5,14C7.01,14 5,11.99 5,"
            + "9.5S7.01,5 9.5,5 14,7.01 14,9.5 11.99,14"
            + " 9.5,14z";
    static final String CLOSE = "M19,6.41L17.59,5 12,10.59 6.41,5 5,6.41 "
            + "10.59,12 5,17.59 6.41,19 12,13.41 17.59,"
            + "19 19,17.59 13.41,12z";
    static final String CHEVRON_RIGHT = "M10,6L8.59,7.41 13.17,12l-4.58,4.59L10,1"
            + "8l6,-6z";
    static final String INFO = "M11,7h2v2h-2zM11,11h2v6h-2zM12,2C6.48,2 "
            + "2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-1"
            + "0S17.52,2 12,2zM12,20c-4.41,0 -8,-3.59 -"
            + "8,-8s3.59,-8 8,-8 8,3.59 8,8 -3.59,8 -8,"
            + "8z";
    static final String BLOCK = "M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 1"
            + "0,-4.48 10,-10S17.52,2 12,2zM4,12c0,-4.4"
            + "2 3.58,-8 8,-8 1.85,0 3.55,0.63 4.9,1.69"
            + "L5.69,16.9C4.63,15.55 4,13.85 4,12zM12,2"
            + "0c-1.85,0 -3.55,-0.63 -4.9,-1.69L18.31,7"
            + ".1C19.37,8.45 20,10.15 20,12c0,4.42 -3.5"
            + "8,8 -8,8z";
    static final String FEED = "M3,14h4v-4H3v4zM3,19h4v-4H3v4zM3,9h4V5H3"
            + "v4zM8,14h13v-4H8v4zM8,19h13v-4H8v4zM8,5v"
            + "4h13V5H8z";
    static final String PALETTE = "M12,3c-4.97,0 -9,4.03 -9,9s4.03,9 9,9c0."
            + "83,0 1.5,-0.67 1.5,-1.5 0,-0.39 -0.15,-0"
            + ".74 -0.39,-1.01 -0.23,-0.26 -0.38,-0.61 "
            + "-0.38,-0.99 0,-0.83 0.67,-1.5 1.5,-1.5L1"
            + "6,16c2.76,0 5,-2.24 5,-5 0,-4.42 -4.03,-"
            + "8 -9,-8zM6.5,12c-0.83,0 -1.5,-0.67 -1.5,"
            + "-1.5S5.67,9 6.5,9 8,9.67 8,10.5 7.33,12 "
            + "6.5,12zM9.5,8C8.67,8 8,7.33 8,6.5S8.67,5"
            + " 9.5,5s1.5,0.67 1.5,1.5S10.33,8 9.5,8zM1"
            + "4.5,8c-0.83,0 -1.5,-0.67 -1.5,-1.5S13.67"
            + ",5 14.5,5s1.5,0.67 1.5,1.5S15.33,8 14.5,"
            + "8zM17.5,12c-0.83,0 -1.5,-0.67 -1.5,-1.5S"
            + "16.67,9 17.5,9s1.5,0.67 1.5,1.5 -0.67,1."
            + "5 -1.5,1.5z";
    static final String DOWNLOAD = "M19,9h-4V3H9v6H5l7,7 7,-7zM5,18v2h14v-2H"
            + "5z";
    static final String CHAT = "M20,2H4c-1.1,0 -2,0.9 -2,2v18l4,-4h14c1."
            + "1,0 2,-0.9 2,-2V4c0,-1.1 -0.9,-2 -2,-2zM"
            + "20,16H6l-2,2V4h16v12z";
    static final String SHIELD = "M12,1L3,5v6c0,5.55 3.84,10.74 9,12 5.16,"
            + "-1.26 9,-6.45 9,-12V5l-9,-4z";
    /** A wrench: the keyboard's own page. */
    static final String WRENCH = "M22.7,19l-9.1,-9.1c0.9,-2.3 0.4,-5 -1.5,-6.9 -2,-2 -5,-2.4 -7.4,-1.3L9,"
        + "6 6,9 1.6,4.7C0.4,7.1 0.9,10.1 2.9,12.1c1.9,1.9 4.6,2.4 6.9,1.5l9.1,9.1c0.4,0.4 1,0.4 1.4,0l2.3,"
        + "-2.3c0.5,-0.4 0.5,-1.1 0.1,-1.4z";

    /** A funnel: the Feed filters page. */
    static final String FUNNEL = "M4.25,5.61C6.27,8.2 10,13 10,13v6c0,0.55 0.45,1 1,1h2c0.55,0 1,-0.45 1,-1v-6c0,0 3.72,-4.8 5.74,-7.39C20.25,4.95 19.78,4 18.95,4H5.04C4.21,4 3.74,4.95 4.25,5.61z";

    /** A phone with a bar along the bottom: the Navigation & panels page. */
    static final String PHONE_NAV = "M17,1.01L7,1C5.9,1 5,1.9 5,3v18c0,1.1 0.9,2 2,2h10c1.1,0 2,-0.9 2,-2V3C19,1.9 18.1,1.01 17,1.01zM17,15.5H7V5h10V15.5zM7,17h10v2H7V17z";

    static final String MORE = "M6,10c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2,-0."
            + "9 2,-2 -0.9,-2 -2,-2zM18,10c-1.1,0 -2,0."
            + "9 -2,2s0.9,2 2,2 2,-0.9 2,-2 -0.9,-2 -2,"
            + "-2zM12,10c-1.1,0 -2,0.9 -2,2s0.9,2 2,2 2"
            + ",-0.9 2,-2 -0.9,-2 -2,-2z";
    static final String PEOPLE = "M16,11c1.66,0 2.99,-1.34 2.99,-3S17.66,5"
            + " 16,5c-1.66,0 -3,1.34 -3,3s1.34,3 3,3zM8"
            + ",11c1.66,0 2.99,-1.34 2.99,-3S9.66,5 8,5"
            + "C6.34,5 5,6.34 5,8s1.34,3 3,3zM8,13c-2.3"
            + "3,0 -7,1.17 -7,3.5V19h14v-2.5c0,-2.33 -4"
            + ".67,-3.5 -7,-3.5zM16,13c-0.29,0 -0.62,0."
            + "02 -0.97,0.05 1.16,0.84 1.97,1.97 1.97,3"
            + ".45V19h6v-2.5c0,-2.33 -4.67,-3.5 -7,-3.5"
            + "z";
    static final String HEART = "M12,21.35l-1.45,-1.32C5.4,15.36 2,12.28 "
            + "2,8.5 2,5.42 4.42,3 7.5,3c1.74,0 3.41,0."
            + "81 4.5,2.09C13.09,3.81 14.76,3 16.5,3 19"
            + ".58,3 22,5.42 22,8.5c0,3.78 -3.4,6.86 -8"
            + ".55,11.54L12,21.35z";
    static final String HISTORY = "M13,3c-4.97,0 -9,4.03 -9,9L1,12l3.89,3.8"
            + "9 0.07,0.14L9,12L6,12c0,-3.87 3.13,-7 7,"
            + "-7s7,3.13 7,7 -3.13,7 -7,7c-1.93,0 -3.68"
            + ",-0.79 -4.94,-2.06l-1.42,1.42C8.27,19.99"
            + " 10.51,21 13,21c4.97,0 9,-4.03 9,-9s-4.0"
            + "3,-9 -9,-9zM12,8v5l4.28,2.54 0.72,-1.21 "
            + "-3.5,-2.08L13.5,8L12,8z";
    static final String BUG = "M20,8h-2.81c-0.45,-0.78 -1.07,-1.45 -1.8"
            + "2,-1.96L17,4.41 15.59,3l-2.17,2.17C12.96"
            + ",5.06 12.49,5 12,5c-0.49,0 -0.96,0.06 -1"
            + ".41,0.17L8.41,3 7,4.41l1.62,1.63C7.88,6."
            + "55 7.26,7.22 6.81,8L4,8v2h2.09c-0.05,0.3"
            + "3 -0.09,0.66 -0.09,1v1L4,12v2h2v1c0,0.34"
            + " 0.04,0.67 0.09,1L4,16v2h2.81c1.04,1.79 "
            + "2.97,3 5.19,3s4.15,-1.21 5.19,-3L20,18v-"
            + "2h-2.09c0.05,-0.33 0.09,-0.66 0.09,-1v-1"
            + "h2v-2h-2v-1c0,-0.34 -0.04,-0.67 -0.09,-1"
            + "L20,10L20,8zM14,16h-4v-2h4v2zM14,12h-4v-"
            + "2h4v2z";
    static final String CHECKLIST = "M14,10H2v2h12v-2zM14,6H2v2h12V6zM2,16h8v"
            + "-2H2v2zM21.5,11.5L23,13l-6.99,7 -4.51,-4"
            + ".5L13,14l3.01,3 5.49,-5.5z";
    static final String CODE = "M9.4,16.6L4.8,12l4.6,-4.6L8,6l-6,6 6,6 1"
            + ".4,-1.4zM14.6,16.6l4.6,-4.6 -4.6,-4.6L16"
            + ",6l6,6 -6,6 -1.4,-1.4z";

    // Shared Jigar Morphe screen (every app). Material icons, 24x24 grid.

    /** The Jigar Morphe mark: a puzzle piece (Material "extension"). */
    public static final String EXTENSION = "M20.5,11H19V7c0,-1.1 -0.9,-2 -2,-2h-4V3.5C13,2.12 11.88,1 10.5,1S8,2.12 8,3.5V5H4"
            + "c-1.1,0 -1.99,0.9 -1.99,2v3.8H3.5c1.49,0 2.7,1.21 2.7,2.7s-1.21,2.7 -2.7,2.7H2V20c0,1.1 0.9,2 2,2h3.8v-1.5"
            + "c0,-1.49 1.21,-2.7 2.7,-2.7 1.49,0 2.7,1.21 2.7,2.7V22H17c1.1,0 2,-0.9 2,-2v-4h1.5c1.38,0 2.5,-1.12 2.5,-2.5"
            + "S21.88,11 20.5,11z";
    static final String STAR = "M12,17.27L18.18,21l-1.64,-7.03L22,9.24l-7.19,-0.61L12,2 9.19,8.63 2,9.24l5.46,4.73L5.82,21z";
    static final String PHONE = "M6.62,10.79c1.44,2.83 3.76,5.14 6.59,6.59l2.2,-2.2c0.27,-0.27 0.67,-0.36 1.02,-0.24 "
            + "1.12,0.37 2.33,0.57 3.57,0.57 0.55,0 1,0.45 1,1V20c0,0.55 -0.45,1 -1,1 -9.39,0 -17,-7.61 -17,-17 0,-0.55 "
            + "0.45,-1 1,-1h3.5c0.55,0 1,0.45 1,1 0,1.25 0.2,2.45 0.57,3.57 0.11,0.35 0.03,0.74 -0.25,1.02l-2.2,2.2z";
    static final String KEY = "M12.65,10C11.83,7.67 9.61,6 7,6c-3.31,0 -6,2.69 -6,6s2.69,6 6,6c2.61,0 4.83,-1.67 "
            + "5.65,-4H17v4h4v-4h2v-4H12.65zM7,14c-1.1,0 -2,-0.9 -2,-2s0.9,-2 2,-2 2,0.9 2,2 -0.9,2 -2,2z";
    static final String COPY = "M16,1H4c-1.1,0 -2,0.9 -2,2v14h2V3h12V1zM19,5H8c-1.1,0 -2,0.9 -2,2v14c0,1.1 0.9,2 2,2h11"
            + "c1.1,0 2,-0.9 2,-2V7c0,-1.1 -0.9,-2 -2,-2zM19,21H8V7h11v14z";
    static final String CLOUD = "M19.35,10.04C18.67,6.59 15.64,4 12,4 9.11,4 6.6,5.64 5.35,8.04 2.34,8.36 0,10.91 0,14"
            + "c0,3.31 2.69,6 6,6h13c2.76,0 5,-2.24 5,-5 0,-2.64 -2.05,-4.78 -4.65,-4.96zM14,13v4h-4v-4H7l5,-5 5,5h-3z";
    static final String GEAR = "M19.14,12.94c0.04,-0.3 0.06,-0.61 0.06,-0.94c0,-0.32 -0.02,-0.64 -0.07,-0.94l2.03,-1.58"
            + "c0.18,-0.14 0.23,-0.41 0.12,-0.61l-1.92,-3.32c-0.12,-0.22 -0.37,-0.29 -0.59,-0.22l-2.39,0.96c-0.5,-0.38 "
            + "-1.03,-0.7 -1.62,-0.94L14.4,2.81c-0.04,-0.24 -0.24,-0.41 -0.48,-0.41h-3.84c-0.24,0 -0.43,0.17 -0.47,0.41"
            + "L9.25,5.35C8.66,5.59 8.12,5.92 7.63,6.29L5.24,5.33c-0.22,-0.08 -0.47,0 -0.59,0.22L2.74,8.87C2.62,9.08 "
            + "2.66,9.34 2.86,9.48l2.03,1.58C4.84,11.36 4.8,11.69 4.8,12s0.02,0.64 0.07,0.94l-2.03,1.58c-0.18,0.14 "
            + "-0.23,0.41 -0.12,0.61l1.92,3.32c0.12,0.22 0.37,0.29 0.59,0.22l2.39,-0.96c0.5,0.38 1.03,0.7 1.62,0.94"
            + "l0.36,2.54c0.05,0.24 0.24,0.41 0.48,0.41h3.84c0.24,0 0.44,-0.17 0.47,-0.41l0.36,-2.54c0.59,-0.24 "
            + "1.13,-0.56 1.62,-0.94l2.39,0.96c0.22,0.08 0.47,0 0.59,-0.22l1.92,-3.32c0.12,-0.22 0.07,-0.47 -0.12,-0.61"
            + "L19.14,12.94zM12,15.6c-1.98,0 -3.6,-1.62 -3.6,-3.6s1.62,-3.6 3.6,-3.6s3.6,1.62 3.6,3.6S13.98,15.6 12,15.6z";

    private final Path source = new Path();
    /** {@link #source} scaled to the current bounds; drawing uses this one. */
    private final Path fitted = new Path();
    private final Matrix scale = new Matrix();
    private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
    /** Set while the bounds change rewrites {@link #scaled}, so the two are never confused. */
    private boolean haveBounds;

    /** The size an ImageView or row view lays this icon out at; -1 (no size) until {@link #sized} is called. */
    private int size = -1;

    public IconDrawable sized(int pixels) {
        size = pixels;
        return this;
    }

    @Override
    public int getIntrinsicWidth() {
        return size;
    }

    @Override
    public int getIntrinsicHeight() {
        return size;
    }

    public IconDrawable(String pathData, int color) {
        PathData.parse(pathData, new PathBuilder(source));
        ink.setColor(color);
        ink.setStyle(Paint.Style.FILL);
    }

    @Override
    protected void onBoundsChange(Rect bounds) {
        scale.setScale(bounds.width() / VIEWPORT, bounds.height() / VIEWPORT);
        scale.postTranslate(bounds.left, bounds.top);
        source.transform(scale, fitted);
        haveBounds = true;
    }

    @Override
    public void draw(Canvas canvas) {
        if (!haveBounds) return;
        canvas.drawPath(fitted, ink);
    }

    @Override
    public void setAlpha(int alpha) {
        ink.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        ink.setColorFilter(colorFilter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }

    /** Replays parsed path commands into an Android Path. */
    private static final class PathBuilder implements PathData.Sink {
        private final Path target;

        PathBuilder(Path target) {
            this.target = target;
        }

        @Override
        public void moveTo(float x, float y) {
            target.moveTo(x, y);
        }

        @Override
        public void lineTo(float x, float y) {
            target.lineTo(x, y);
        }

        @Override
        public void cubicTo(float x1, float y1, float x2, float y2, float x, float y) {
            target.cubicTo(x1, y1, x2, y2, x, y);
        }

        @Override
        public void close() {
            target.close();
        }
    }
}
