// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.extension.baconreader;

import android.app.AlertDialog;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;

/** The dialog of color circles that "Account colors" and "Clearer quotes" pick a color with. */
public final class ColorPicker {
    private static final int SWATCH_DP = 36;
    private static final int SWATCH_CELL_DP = 56;
    private static final int COLUMNS = 4;

    /** Called with the index of the circle tapped. */
    public interface OnPick {
        void picked(int index);
    }

    private ColorPicker() {
    }

    /**
     * Shows circles of {@code colors}, described as {@code names}, in rows of four under {@code title}, the one at
     * {@code selected} outlined (-1 for none). A tap on one calls {@code onPick} and closes the dialog. With a
     * {@code negative} text, a button under them runs {@code onNegative}.
     */
    public static void show(Context context, String title, int[] colors, String[] names, int selected,
                            String negative, Runnable onNegative, OnPick onPick) {
        float density = context.getResources().getDisplayMetrics().density;
        GridLayout grid = new GridLayout(context);
        grid.setColumnCount(COLUMNS);
        int padding = dp(16, density);
        grid.setPadding(padding, padding, padding, 0);
        AlertDialog[] dialog = new AlertDialog[1];
        for (int i = 0; i < colors.length; i++) {
            int index = i;
            ImageView swatch = new ImageView(context);
            swatch.setScaleType(ImageView.ScaleType.CENTER);
            swatch.setImageDrawable(circle(swatch, colors[i], SWATCH_DP, i == selected));
            swatch.setContentDescription(names[i]);
            swatch.setOnClickListener(view -> {
                onPick.picked(index);
                if (dialog[0] != null) dialog[0].dismiss();
            });
            grid.addView(swatch, new ViewGroup.LayoutParams(dp(SWATCH_CELL_DP, density), dp(SWATCH_CELL_DP, density)));
        }
        // The swatches in the middle of the dialog, which is wider than them.
        FrameLayout frame = new FrameLayout(context);
        frame.addView(grid, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL));
        AlertDialog.Builder builder = new AlertDialog.Builder(context).setTitle(title).setView(frame);
        if (negative != null) builder.setNegativeButton(negative, (d, which) -> onNegative.run());
        dialog[0] = builder.show();
    }

    /**
     * A filled circle of the color, outlined when {@code selected}; an outlined one in the theme's secondary color
     * without a color.
     */
    public static GradientDrawable circle(View view, Integer color, int sizeDp, boolean selected) {
        float density = view.getResources().getDisplayMetrics().density;
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        int size = dp(sizeDp, density);
        circle.setSize(size, size);
        if (color == null) {
            circle.setColor(Color.TRANSPARENT);
            circle.setStroke(dp(2, density), secondaryColor(view));
        } else {
            circle.setColor(color);
            if (selected) circle.setStroke(dp(3, density), secondaryColor(view));
        }
        return circle;
    }

    private static int dp(int value, float density) {
        return Math.round(value * density);
    }

    /** The color of the app's secondary icons and text in the current theme. */
    private static int secondaryColor(View view) {
        TypedArray array = view.getContext().obtainStyledAttributes(new int[]{android.R.attr.textColorSecondary});
        try {
            return array.getColor(0, 0xFF888888);
        } finally {
            array.recycle();
        }
    }
}
