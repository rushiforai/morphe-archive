package dev.hyzor.extension.chesscom.theme;

import dev.hyzor.extension.chesscom.Features;

/** Whether a theme item's lock flag should be ignored. */
public final class ThemeUnlock {
    private ThemeUnlock() {}

    public static boolean unlocked(boolean original) {
        return original || (Features.themeUnlockPatched() && Features.isEnabled(Features.THEME_UNLOCK));
    }
}
