/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.navigation;

import app.zaxor.extension.zalo.navigation.LiquidGlassNav.GlassConfig;

/** Portable glass-only values. No account, device, file, URL, or other preference fields. */
public final class GlassPresetCode {
    private GlassPresetCode() { }
    private static final int[] MAX = {GlassConfig.MAX_BLUR_DP, GlassConfig.MAX_REFRACT_DP,
        GlassConfig.MAX_TINT, GlassConfig.MAX_TINT, GlassConfig.MAX_DISPERSION, 15};

    public static String encode(GlassConfig c) {
        int flags = (c.drop ? 1 : 0) | (c.drag ? 2 : 0) | (c.press ? 4 : 0) | (c.hideTabLabels ? 8 : 0);
        return "ZG1-" + c.blurDp + "-" + c.refractDp + "-" + c.tintLight + "-" + c.tintDark + "-" + c.dispersion + "-" + flags;
    }

    public static boolean readInto(String input, GlassConfig draft) {
        if (input == null || draft == null || input.length() > 48) return false;
        String[] fields = input.trim().split("-", -1);
        if (fields.length != 7 || !"ZG1".equals(fields[0])) return false;
        int[] values = new int[MAX.length];
        for (int i = 0; i < MAX.length; i++) {
            if (!fields[i + 1].matches("[0-9]{1,3}")) return false;
            values[i] = Integer.parseInt(fields[i + 1]);
            if (values[i] > MAX[i]) return false;
        }
        draft.blurDp = values[0];
        draft.refractDp = values[1];
        draft.tintLight = values[2];
        draft.tintDark = values[3];
        draft.dispersion = values[4];
        draft.drop = (values[5] & 1) != 0;
        draft.drag = (values[5] & 2) != 0;
        draft.press = (values[5] & 4) != 0;
        draft.hideTabLabels = (values[5] & 8) != 0;
        return true;
    }
}
