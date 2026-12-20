package dev.jason.gboardpatches.extension.roundedkeyboard;

import dev.jason.gboardpatches.extension.flagsettings.GboardFlagRuntimeContext;

public final class GboardRoundedKeyboardRuntime {
    private static final String MAIN_PANEL_SELECTOR = ".keyboard-base-area.keyboard-outline";
    private static final String BOTTOM_OUTLINE_SELECTOR = ".keyboard-body-area.keyboard-outline-bottom.clip-to-outline-for-old-android";
    private GboardRoundedKeyboardRuntime() {}

    public static boolean applyThemeAdmission(boolean stockResult) {
        if (stockResult) return true;
        try { GboardRoundedKeyboardConfig c = readConfigOrNull(); return c != null && c.isEnabled(); }
        catch (Throwable ignored) { return stockResult; }
    }

    public static float[] resolveEffectiveRadiiDp(String selector) {
        try {
            boolean bottomOnly = BOTTOM_OUTLINE_SELECTOR.equals(selector);
            if (!bottomOnly && !MAIN_PANEL_SELECTOR.equals(selector)) return null;
            GboardRoundedKeyboardConfig c = readConfigOrNull(); if (c == null || !c.isEnabled()) return null;
            float top = bottomOnly || c.getMode() == GboardRoundedKeyboardConfig.Mode.BOTTOM ? 0f : c.getTopRadiusDp();
            float bottom = c.getMode() == GboardRoundedKeyboardConfig.Mode.TOP ? 0f : c.getBottomRadiusDp();
            return new float[] {top, top, bottom, bottom};
        } catch (Throwable ignored) { return null; }
    }

    private static GboardRoundedKeyboardConfig readConfigOrNull() {
        return GboardRoundedKeyboardSettings.readSnapshotOrNull(GboardFlagRuntimeContext.preferencesOrNull());
    }
}
