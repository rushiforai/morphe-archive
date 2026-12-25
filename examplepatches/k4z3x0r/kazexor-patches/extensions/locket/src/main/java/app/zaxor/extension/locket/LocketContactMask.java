/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

/** Receives only a profile row's display argument. Never stores or logs the original value. */
public final class LocketContactMask {
    private LocketContactMask() { }

    public static String display(String value) {
        if (value == null || !LocketSettings.isActive(LocketPatchFeature.CONTACT_MASK)) return value;
        for (int i = 0; i < value.length(); ) {
            int character = value.codePointAt(i);
            if (!Character.isWhitespace(character) && !Character.isSpaceChar(character)
                    && Character.getType(character) != Character.FORMAT) return "••••";
            i += Character.charCount(character);
        }
        return value;
    }
}
