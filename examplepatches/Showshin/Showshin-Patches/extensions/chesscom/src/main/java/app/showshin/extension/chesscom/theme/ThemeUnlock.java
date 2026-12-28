/*
 * Adapted from hyzor-morphe-patches (GPL-3.0)
 * https://github.com/hyzor/hyzor-morphe-patches
 */

package app.showshin.extension.chesscom.theme;

import app.showshin.extension.chesscom.Features;

/** Whether a theme item's lock flag should be ignored (board themes, piece sets, sound sets). */
public final class ThemeUnlock {
    private ThemeUnlock() {}

    public static boolean unlocked(boolean original) {
        return original || (Features.themeUnlockPatched() && Features.isEnabled(Features.THEME_UNLOCK));
    }
}
