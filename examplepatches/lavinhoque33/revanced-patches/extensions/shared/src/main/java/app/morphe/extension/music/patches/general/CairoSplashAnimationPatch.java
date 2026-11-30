package app.morphe.extension.music.patches.general;

import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.shared.patches.CustomBrandingPatch;
import app.morphe.extension.shared.utils.Utils;

@SuppressWarnings("unused")
public class CairoSplashAnimationPatch {

    public static boolean disableCairoSplashAnimation(boolean original) {
        return original
                && !Settings.DISABLE_CAIRO_SPLASH_ANIMATION.get()
                && !CustomBrandingPatch.isCustomSplashSelected(Utils.getContext());
    }
}
