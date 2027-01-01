/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.ui;

import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.text.Layout;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** The outline of one part of a row, with bounds relative to the row's corner. */
final class SkeletonShape {
    enum Type {LINE, BLOCK, BUTTON}

    private static final int MAX_LINES = 12;

    final Type type;
    final RectF bounds;
    final float radius;

    SkeletonShape(Type type, float left, float top, float right, float bottom, float radius) {
        this.type = type;
        bounds = new RectF(left, top, right, bottom);
        this.radius = radius;
    }

    void addTo(Path path, float x, float y) {
        path.addRoundRect(bounds.left + x, bounds.top + y, bounds.right + x, bounds.bottom + y,
                radius, radius, Path.Direction.CW);
    }

    SkeletonShape moved(float y) {
        return new SkeletonShape(type, bounds.left, bounds.top + y, bounds.right, bounds.bottom + y, radius);
    }

    SkeletonShape nearest(List<SkeletonShape> shapes) {
        SkeletonShape nearest = null;
        float distance = Float.MAX_VALUE;
        for (SkeletonShape shape : shapes) {
            float x = shape.bounds.centerX() - bounds.centerX();
            float y = shape.bounds.centerY() - bounds.centerY();
            if (x * x + y * y < distance) {
                distance = x * x + y * y;
                nearest = shape;
            }
        }
        return nearest;
    }

    static float bottom(List<SkeletonShape> shapes) {
        float bottom = 0;
        for (SkeletonShape shape : shapes) bottom = Math.max(bottom, shape.bounds.bottom);
        return bottom;
    }

    /** The texts, pictures and buttons of a laid out row. */
    static List<SkeletonShape> partsOf(View row) {
        List<SkeletonShape> parts = new ArrayList<>();
        collect(row, row, parts);
        return parts;
    }

    private static void collect(View row, View view, List<SkeletonShape> parts) {
        if (view.getVisibility() != View.VISIBLE || view.getWidth() == 0 || view.getHeight() == 0) return;
        float dp = view.getResources().getDisplayMetrics().density;
        if (view instanceof ViewGroup && ((ViewGroup) view).getChildCount() > 0) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) collect(row, group.getChildAt(i), parts);
            return;
        }
        Rect rect = new Rect(0, 0, view.getWidth(), view.getHeight());
        if (view != row) ((ViewGroup) row).offsetDescendantRectToMyCoords(view, rect);
        boolean large = Math.min(rect.width(), rect.height()) >= 48 * dp;
        if (view instanceof TextView) {
            TextView text = (TextView) view;
            if (text.length() == 0) return;
            if (text.getBackground() == null && text.getLayout() != null) {
                addLines(text, rect, dp, parts);
                return;
            }
        } else if (rect.height() < 4 * dp || !(view instanceof ImageView) && !large && rect.width() > 4 * rect.height()) {
            // Dividers, and views that draw a line of text themselves.
            if (rect.height() >= 10 * dp) {
                float inset = rect.height() * .2f;
                parts.add(new SkeletonShape(Type.LINE, rect.left, rect.top + inset, rect.right, rect.bottom - inset, 4 * dp));
            }
            return;
        }
        float radius = large ? 12 * dp : Math.min(12 * dp, rect.height() / 2f);
        parts.add(new SkeletonShape(large ? Type.BLOCK : Type.BUTTON, rect.left, rect.top, rect.right, rect.bottom, radius));
    }

    private static void addLines(TextView text, Rect rect, float dp, List<SkeletonShape> parts) {
        Layout layout = text.getLayout();
        float x = rect.left + text.getTotalPaddingLeft();
        float y = rect.top + text.getTotalPaddingTop();
        for (int i = 0; i < Math.min(MAX_LINES, layout.getLineCount()); i++) {
            float baseline = y + layout.getLineBaseline(i);
            if (baseline > rect.bottom || layout.getLineWidth(i) < 1) continue;
            float size = Math.min(text.getTextSize(), layout.getLineBottom(i) - layout.getLineTop(i));
            parts.add(new SkeletonShape(Type.LINE, x + layout.getLineLeft(i), baseline - size * .75f,
                    x + layout.getLineRight(i), baseline + size * .1f, 4 * dp));
        }
    }
}
