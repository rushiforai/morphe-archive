/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import static org.junit.Assert.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;

public class DrawerClutterHelperTest {
    @Test
    public void stripsGamesRedditProAndRecentlyVisitedItems() {
        List<String> items = new ArrayList<>(Arrays.asList(
            "Header(FAVORITES)",
            "Header(GAMES_ON_REDDIT)",
            "Header(REDDIT_PRO)",
            "Header(RECENTLY_VISITED)",
            "Header(COMMUNITIES)",
            "Resource(REDDIT_PREMIUM)"
        ));
        DrawerClutterHelper.filterDrawerItems(items);
        assertEquals(Arrays.asList("Header(FAVORITES)", "Header(COMMUNITIES)"), items);
    }
}
