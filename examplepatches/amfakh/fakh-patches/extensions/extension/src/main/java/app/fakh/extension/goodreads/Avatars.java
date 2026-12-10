/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.goodreads;

import android.view.View;

import app.fakh.extension.shared.Features;

import java.lang.reflect.Field;

/** Swaps the placeholder of a profile picture for the one drawn in the accent color. */
@SuppressWarnings("unused")
public final class Avatars {
    private static final String PROFILE_VIEW = "com.goodreads.kindle.ui.widgets.CircularProfileProgressView";
    private static Field field;
    private static int placeholder;

    private Avatars() {
    }

    /**
     * Points a profile picture widget at the accent placeholder, before it loads its image.
     *
     * @param view the circular widget about to load an image
     */
    public static void themePlaceholder(View view) {
        try {
            if (!Features.on(Theme.MATERIAL_YOU) || !PROFILE_VIEW.equals(view.getClass().getName())) {
                return;
            }
            if (field == null) {
                field = view.getClass().getSuperclass().getDeclaredField("defaultImgResId");
                field.setAccessible(true);
            }
            if (placeholder == 0) {
                placeholder = view.getResources().getIdentifier(
                        "whats_new_imprint_placeholder", "drawable", view.getContext().getPackageName());
            }
            if (placeholder != 0) {
                field.setInt(view, placeholder);
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // The stock placeholder stays.
        }
    }
}
