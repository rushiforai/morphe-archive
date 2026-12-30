package app.southstar21.extension.youtubemusic.player;

import android.view.View;
import android.view.ViewGroup;

import java.util.Map;
import java.util.WeakHashMap;

import app.southstar21.extension.youtubemusic.liquidglass.LiquidGlassNavBarPatch;
import app.southstar21.extension.youtubemusic.settings.Settings;

/**
 * Player tweaks: the size of the player's play, previous, next, shuffle and repeat buttons. Each
 * grows from its own middle, so the row keeps its layout and none runs off the screen.
 */
final class ButtonSize {
    private static final float[] SCALES = {0.8f, 1f, 1.15f};
    /** The buttons this sized. */
    private static final Map<View, Boolean> sized = new WeakHashMap<>();

    private ButtonSize() {
    }

    /** The buttons' chosen size against YouTube Music's. */
    static float scale() {
        int choice = Settings.playerButtonSize();
        return choice >= 0 && choice < SCALES.length ? SCALES[choice] : 1f;
    }

    static void apply(View root) {
        float scale = scale();
        if (scale == 1f && sized.isEmpty()) return;
        boolean glass = LiquidGlassNavBarPatch.active();
        View row = AlbumArt.find(root, PlayerTweaksPatch.controlsId);
        if (!(row instanceof ViewGroup)) return;
        ViewGroup buttons = (ViewGroup) row;
        for (int i = 0; i < buttons.getChildCount(); i++) {
            View button = buttons.getChildAt(i);
            // The spacers between them have no id.
            if (button.getId() == View.NO_ID) continue;
            // Liquid Glass moves and swells the ones with a disc, and gives them this size with it.
            if (glass && button.getId() != PlayerTweaksPatch.shuffleId && button.getId() != PlayerTweaksPatch.loopId) continue;
            if (scale == 1f) {
                if (sized.remove(button) == null) continue;
            } else {
                sized.put(button, Boolean.TRUE);
            }
            if (button.getScaleX() != scale) button.setScaleX(scale);
            if (button.getScaleY() != scale) button.setScaleY(scale);
        }
    }
}
