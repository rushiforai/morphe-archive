/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.patches.utils;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.widget.PopupWindow;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class ShortsPopupShowsTest {
    @Test
    public void pendingPlayerShowDoesNotAuthorizeNestedCommentPopup() {
        var shows = new FlyoutUtils.ShortsPopupShows();
        var player = popup();
        var comment = popup();
        shows.begin(player, true);
        var playerShow = shows.get(player);
        shows.begin(comment, false);

        assertNull(shows.get(comment));
        assertFalse(shows.take(comment, playerShow));
        assertTrue(shows.take(player, playerShow));
    }

    @Test
    public void oldCallbackCannotClaimReusedPopupOrConsumeItsNewShow() {
        var shows = new FlyoutUtils.ShortsPopupShows();
        var popup = popup();
        shows.begin(popup, true);
        var firstShow = shows.get(popup);

        shows.begin(popup, false);
        assertFalse(shows.take(popup, firstShow));

        shows.begin(popup, true);
        var latestShow = shows.get(popup);
        assertFalse(shows.take(popup, firstShow));
        assertTrue(shows.take(popup, latestShow));
        assertFalse(shows.take(popup, latestShow));
    }

    private static PopupWindow popup() {
        return new PopupWindow(RuntimeEnvironment.getApplication());
    }
}
