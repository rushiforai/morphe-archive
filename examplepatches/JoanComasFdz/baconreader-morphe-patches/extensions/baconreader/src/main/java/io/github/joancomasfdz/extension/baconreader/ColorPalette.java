// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.extension.baconreader;

import static app.morphe.extension.shared.StringRef.str;

/**
 * The colors a patch lets you pick, as "Account colors" shows them. Each has a key, the value a setting saves, and
 * a name, which describes it to TalkBack and the tests: the string {@code revanced_baconreader_account_color_<key>}.
 */
public final class ColorPalette {
    public static final String[] KEYS = {
            "red", "pink", "purple", "indigo", "blue", "cyan",
            "teal", "green", "lime", "yellow", "orange", "brown",
    };
    public static final int[] COLORS = {
            0xFFF44336, 0xFFE91E63, 0xFF9C27B0, 0xFF3F51B5, 0xFF2196F3, 0xFF00BCD4,
            0xFF009688, 0xFF4CAF50, 0xFFCDDC39, 0xFFFFEB3B, 0xFFFF9800, 0xFF795548,
    };

    private ColorPalette() {
    }

    /** The name of the color at {@code index}. */
    public static String name(int index) {
        return str("revanced_baconreader_account_color_" + KEYS[index]);
    }
}
