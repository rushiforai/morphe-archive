package app.template.extension.niagara;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** "Hide promotions": the home screen tiles that advertise, announce or ask something. Unknown tiles stay. */
public final class HomeTiles {
    // The same names as HIDDEN_HOME_TILES of the patch, which checks that the app still has them.
    static final Set<String> HIDDEN = new HashSet<>(Arrays.asList(
            "PRO_PROMOTION",
            "CHANGELOG",
            "PRICE_CHANGES",
            "APP_USE_SURVEY",
            "WELLBEING_INITIATIVE_FIRST_SURVEY",
            "USAGE_BREAKER_SURVEY",
            "DISCOVERY_CHANNEL_SURVEY"));

    private HomeTiles() { }

    public static boolean isHidden(Enum<?> tile) {
        return tile != null && HIDDEN.contains(tile.name());
    }
}
