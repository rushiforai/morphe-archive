/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.goodreads;

import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.view.View;
import android.view.ViewGroup;

import app.fakh.extension.shared.Features;

/** The Material 3 look for the reading progress dialog, which the app draws with the platform's old dialog theme. */
@SuppressWarnings("unused")
public final class Dialogs {
    private Dialogs() {
    }

    /**
     * Gives the dialog one rounded surface, and lets the list inside show it.
     *
     * @param content the dialog's content view, before it is attached
     */
    public static void round(View content) {
        if (!Features.on(Theme.EXPRESSIVE)) {
            return;
        }
        Context context = content.getContext();
        int color = context.getResources().getIdentifier("colorBackgroundAlt", "color", context.getPackageName());
        if (color == 0) {
            return;
        }
        float density = context.getResources().getDisplayMetrics().density;
        content.post(() -> {
            GradientDrawable surface = new GradientDrawable();
            surface.setColor(context.getColor(color));
            surface.setCornerRadius(28 * density);
            content.getRootView().setBackground(new InsetDrawable(surface, Math.round(16 * density)));
        });
        // The list arrives later, with a page-colored background of its own.
        content.getViewTreeObserver().addOnGlobalLayoutListener(() -> clear(content));
    }

    /** Removes the flat color behind every container below [view]. */
    private static void clear(View view) {
        if (!(view instanceof ViewGroup)) {
            return;
        }
        if (view.getBackground() instanceof ColorDrawable) {
            view.setBackground(null);
        }
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            clear(group.getChildAt(i));
        }
    }
}
