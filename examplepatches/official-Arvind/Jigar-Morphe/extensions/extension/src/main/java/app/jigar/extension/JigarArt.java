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

package app.jigar.extension;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;

import app.linkedin.extension.IconDrawable;

/**
 * The Jigar Morphe mark: Material's puzzle piece ("extension"), the same glyph Splitwise's Account row and the
 * Truecaller menu row use. Drawn from path data because an extension ships no resources.
 */
final class JigarArt {
    static final int ACCENT = 0xFF2DBCB1;

    private JigarArt() {
    }

    /** The app icon: accent tile with the white puzzle piece, for the long-press shortcut. */
    static Drawable tile(Context context) {
        int size = Math.max(48, (int) (108 * context.getResources().getDisplayMetrics().density));
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint background = new Paint(Paint.ANTI_ALIAS_FLAG);
        background.setColor(ACCENT);
        canvas.drawRect(0, 0, size, size, background);

        // Adaptive icons crop to the inner 72 of 108: keep the glyph well inside it.
        Drawable puzzle = new IconDrawable(IconDrawable.EXTENSION, 0xFFFFFFFF);
        int inset = Math.round(size * 0.30f);
        puzzle.setBounds(inset, inset, size - inset, size - inset);
        puzzle.draw(canvas);

        Drawable drawable = new BitmapDrawable(context.getResources(), bitmap);
        drawable.setBounds(0, 0, size, size);
        return drawable;
    }
}
