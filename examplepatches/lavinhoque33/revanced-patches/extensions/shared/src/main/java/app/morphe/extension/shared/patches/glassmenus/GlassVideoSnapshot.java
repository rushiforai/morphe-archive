/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-30.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.shared.patches.glassmenus;

import android.graphics.Canvas;

import androidx.annotation.Nullable;

import java.util.function.Consumer;

/** Draws only the incoming picture. A lens can fade the finished pictures instead of refracting every blend. */
public interface GlassVideoSnapshot extends Consumer<Canvas> {
    Object picture();

    @Nullable Object previousPicture();

    float previousAlpha();

    int left();

    int top();
}
