package app.lowmist.extension.telegramx.reactions;

import androidx.annotation.Nullable;

import app.lowmist.extension.telegramx.settings.Settings;

@SuppressWarnings("unused")
public final class HideReactionEffectsPatch {

    private HideReactionEffectsPatch() {
    }

    /**
     * Injection point. Called for each animation that is shown above the app.
     *
     * @param movement How it moves, or null if it stays where it is. A reaction that flies to its message moves, and
     *                 the app only shows it in the message when that ends. The effect around it does not move.
     */
    public static boolean isHidden(@Nullable Object movement) {
        return movement == null && Settings.HIDE_REACTION_EFFECTS.get();
    }
}
