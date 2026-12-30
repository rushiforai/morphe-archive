package app.template.extension.niagara;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

public class HomeTilesTest {

    /** The tiles of Niagara 1.16.42 that are hidden, and a few that have to stay. */
    private enum Tile {
        PRO_PROMOTION, CHANGELOG, PRICE_CHANGES, APP_USE_SURVEY, WELLBEING_INITIATIVE_FIRST_SURVEY, USAGE_BREAKER_SURVEY,
        DISCOVERY_CHANNEL_SURVEY,
        NOTIFICATION_NO_PERMISSION, FLASHLIGHT_ON, PURCHASE_VERIFICATION_FAILED, PURCHASE_COMPLETE, NIAGARALD_PRO_ISSUE,
        SET_DEFAULT_LAUNCHER, UPDATE_LAUNCHER, NEW_UPDATE_AVAILABLE, ANDROID_VERSION_UNSUPPORTED, GRANT_CALENDAR_PERMISSION,
        WELLBEING_ANALYTICS_OPT_IN, TERMS_MIGRATION, DWI_STUDY
    }

    @Test
    public void hidesTheListedTilesOnly() {
        Set<String> hidden = new HashSet<>();
        for (Tile tile : Tile.values()) {
            if (HomeTiles.isHidden(tile)) hidden.add(tile.name());
        }
        assertEquals(HomeTiles.HIDDEN, hidden);
        assertEquals(7, hidden.size());
    }

    @Test
    public void noTileIsNotHidden() {
        assertFalse(HomeTiles.isHidden(null));
    }
}
