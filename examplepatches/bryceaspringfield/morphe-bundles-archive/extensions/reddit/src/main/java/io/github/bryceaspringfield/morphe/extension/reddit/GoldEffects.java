package io.github.bryceaspringfield.morphe.extension.reddit;

import static io.github.bryceaspringfield.morphe.extension.reddit.FilterSettings.NO_GOLD_EFFECTS;
import static io.github.bryceaspringfield.morphe.extension.reddit.FilterSettings.getBoolean;

final class GoldEffects {

    private GoldEffects() {
    }

    static boolean goldFlashEnabled(boolean gilded) {
        return gilded && !getBoolean(NO_GOLD_EFFECTS);
    }
}
