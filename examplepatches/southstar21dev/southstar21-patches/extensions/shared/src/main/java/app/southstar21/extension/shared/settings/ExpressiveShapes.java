/*
 * The corner points of the cookie and clover shapes are those of androidx's MaterialShapes
 * (https://github.com/androidx/androidx, androidx.compose.material3.MaterialShapes),
 * Copyright 2024 The Android Open Source Project, licensed under the Apache License, Version 2.0
 * (see LICENSES/AndroidX-Apache-2.0.txt). Changed for this project: traced to outlines around the
 * center in plain Java, which morph into each other point by point.
 */
package app.southstar21.extension.shared.settings;

import android.graphics.Path;

/**
 * Material 3 Expressive's shapes, for a selected tab or behind an icon, each as its distance from the center at
 * {@link #POINTS} even angles. Every shape has the same points, so one turns into another by
 * moving each point straight to its new distance.
 */
public final class ExpressiveShapes {
    private ExpressiveShapes() {
    }

    public static final int POINTS = 180;

    public static final int CIRCLE = 0, COOKIE_4 = 1, COOKIE_9 = 2, COOKIE_12 = 3, SUNNY = 4, CLOVER = 5, COOKIE_7 = 6;

    private static final float[][] SHAPES = new float[7][];

    /** The shape's distances from its center, the furthest it reaches along x or y being 1. */
    public static float[] shape(int shape) {
        float[] made = SHAPES[shape];
        if (made == null) SHAPES[shape] = made = make(shape);
        return made;
    }

    private static float[] make(int shape) {
        switch (shape) {
            case COOKIE_4:
                return trace(round(turned(new double[][]{{1.237, 1.236, 0.258}, {0.5, 0.918, 0.233}}, 4)));
            case COOKIE_7:
                return trace(round(star(7, 0.75, 0.5, -90)));
            case COOKIE_9:
                return trace(round(star(9, 0.8, 0.5, -90)));
            case COOKIE_12:
                return trace(round(star(12, 0.8, 0.5, -90)));
            case SUNNY:
                return trace(round(star(8, 0.8, 0.15, 0)));
            case CLOVER:
                return trace(round(mirrored(new double[][]{{0.5, 0.074, 0}, {0.725, -0.099, 0.476}}, 4)));
            default: {
                float[] circle = new float[POINTS];
                java.util.Arrays.fill(circle, 1f);
                return circle;
            }
        }
    }

    /**
     * Sets {@code path} to the shape {@code t} of the way from one to the other, turned by
     * {@code degrees}. It stays in the square {@code radius} px around its center at any turn: a
     * shape with corners would reach past it halfway round.
     */
    public static void path(Path path, int from, int to, float t, float cx, float cy, float radius, float degrees) {
        float[] a = shape(from), b = shape(to);
        path.rewind();
        double turn = Math.toRadians(degrees);
        float fit = radius / reach(a, b, t, turn);
        for (int i = 0; i < POINTS; i++) {
            double angle = 2 * Math.PI * i / POINTS - Math.PI / 2 + turn;
            float r = fit * (a[i] + (b[i] - a[i]) * t);
            float x = cx + r * (float) Math.cos(angle), y = cy + r * (float) Math.sin(angle);
            if (i == 0) path.moveTo(x, y);
            else path.lineTo(x, y);
        }
        path.close();
    }

    /** How far the turned shape goes along x or y, whichever is more. */
    public static float reach(float[] a, float[] b, float t, double turn) {
        double reach = 0;
        for (int i = 0; i < POINTS; i++) {
            double angle = 2 * Math.PI * i / POINTS - Math.PI / 2 + turn;
            double r = a[i] + (b[i] - a[i]) * t;
            reach = Math.max(reach, r * Math.max(Math.abs(Math.cos(angle)), Math.abs(Math.sin(angle))));
        }
        return (float) reach;
    }

    // region Outlines: corners as {x, y, rounding radius} around the center

    private static double[][] star(int points, double inner, double rounding, double startDegrees) {
        double[][] corners = new double[2 * points][];
        for (int i = 0; i < corners.length; i++) {
            double r = i % 2 == 0 ? 1 : inner;
            double a = Math.toRadians(startDegrees) + Math.PI * i / points;
            corners[i] = new double[]{r * Math.cos(a), r * Math.sin(a), rounding};
        }
        return corners;
    }

    /** {@code corners} (in a unit box) repeated {@code times} around its center. */
    private static double[][] turned(double[][] corners, int times) {
        double[][] out = new double[corners.length * times][];
        for (int k = 0; k < times; k++) {
            double a = 2 * Math.PI * k / times;
            for (int i = 0; i < corners.length; i++) {
                double x = corners[i][0] - 0.5, y = corners[i][1] - 0.5;
                out[k * corners.length + i] = new double[]{x * Math.cos(a) - y * Math.sin(a),
                        x * Math.sin(a) + y * Math.cos(a), corners[i][2]};
            }
        }
        return out;
    }

    /** As {@link #turned}, every other repeat mirrored about the first corner's axis. */
    private static double[][] mirrored(double[][] corners, int times) {
        java.util.List<double[]> out = new java.util.ArrayList<>();
        int n = corners.length;
        double section = Math.PI / times;
        double first = Math.atan2(corners[0][1] - 0.5, corners[0][0] - 0.5);
        for (int k = 0; k < times * 2; k++) {
            boolean even = k % 2 == 0;
            for (int j = 0; j < n; j++) {
                int i = even ? j : n - 1 - j;
                if (i == 0 && !even) continue;
                double x = corners[i][0] - 0.5, y = corners[i][1] - 0.5;
                double own = Math.atan2(y, x), r = Math.hypot(x, y);
                double a = section * k + (even ? own : section - own + 2 * first);
                out.add(new double[]{r * Math.cos(a), r * Math.sin(a), corners[i][2]});
            }
        }
        return out.toArray(new double[0][]);
    }

    /** The outline of the polygon with its corners rounded; two that don't fit an edge share it. */
    private static double[][] round(double[][] corners) {
        int n = corners.length;
        double[] cut = new double[n], half = new double[n], fit = new double[n];
        for (int i = 0; i < n; i++) {
            double[] c = corners[i], a = corners[(i + n - 1) % n], b = corners[(i + 1) % n];
            double l1 = Math.hypot(a[0] - c[0], a[1] - c[1]), l2 = Math.hypot(b[0] - c[0], b[1] - c[1]);
            double cos = ((a[0] - c[0]) * (b[0] - c[0]) + (a[1] - c[1]) * (b[1] - c[1])) / (l1 * l2);
            half[i] = Math.acos(Math.max(-1, Math.min(1, cos))) / 2;
            cut[i] = half[i] < Math.PI / 2 - 1e-4 ? c[2] / Math.tan(half[i]) : 0;
            fit[i] = 1;
        }
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            double edge = Math.hypot(corners[j][0] - corners[i][0], corners[j][1] - corners[i][1]);
            double wanted = cut[i] + cut[j];
            if (wanted <= edge) continue;
            fit[i] = Math.min(fit[i], edge / wanted);
            fit[j] = Math.min(fit[j], edge / wanted);
        }
        int steps = 12;
        java.util.List<double[]> out = new java.util.ArrayList<>();
        for (int i = 0; i < n; i++) {
            double[] c = corners[i], a = corners[(i + n - 1) % n], b = corners[(i + 1) % n];
            double take = cut[i] * fit[i];
            if (take < 1e-6) {
                out.add(new double[]{c[0], c[1]});
                continue;
            }
            double l1 = Math.hypot(a[0] - c[0], a[1] - c[1]), l2 = Math.hypot(b[0] - c[0], b[1] - c[1]);
            double ux = (a[0] - c[0]) / l1, uy = (a[1] - c[1]) / l1;
            double vx = (b[0] - c[0]) / l2, vy = (b[1] - c[1]) / l2;
            double radius = take * Math.tan(half[i]);
            double mid = Math.hypot(ux + vx, uy + vy), away = radius / Math.sin(half[i]);
            double cx = c[0] + (ux + vx) / mid * away, cy = c[1] + (uy + vy) / mid * away;
            double start = Math.atan2(c[1] + uy * take - cy, c[0] + ux * take - cx);
            double end = Math.atan2(c[1] + vy * take - cy, c[0] + vx * take - cx);
            double sweep = Math.IEEEremainder(end - start, 2 * Math.PI);
            for (int k = 0; k <= steps; k++) {
                double t = start + sweep * k / steps;
                out.add(new double[]{cx + radius * Math.cos(t), cy + radius * Math.sin(t)});
            }
        }
        return out.toArray(new double[0][]);
    }

    /** How far the outline is from the center at each of the even angles, clockwise from the top. */
    private static float[] trace(double[][] outline) {
        double reach = 0;
        for (double[] p : outline) reach = Math.max(reach, Math.max(Math.abs(p[0]), Math.abs(p[1])));
        float[] out = new float[POINTS];
        for (int k = 0; k < POINTS; k++) {
            double a = 2 * Math.PI * k / POINTS - Math.PI / 2, dx = Math.cos(a), dy = Math.sin(a);
            double best = 0;
            for (int i = 0; i < outline.length; i++) {
                double[] p = outline[i], q = outline[(i + 1) % outline.length];
                double ex = q[0] - p[0], ey = q[1] - p[1];
                double cross = dx * ey - dy * ex;
                if (Math.abs(cross) < 1e-12) continue;
                double along = (p[0] * ey - p[1] * ex) / cross;
                double u = (p[0] * dy - p[1] * dx) / cross;
                if (along > best && u >= -1e-6 && u <= 1 + 1e-6) best = along;
            }
            out[k] = (float) (best / reach);
        }
        return out;
    }

    // endregion
}
