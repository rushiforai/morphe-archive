/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-12-01.
 */
package app.morphe.extension.shared.settings.preference;

import static org.junit.Assert.assertEquals;

import android.graphics.Rect;
import android.graphics.RectF;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class SplashIconListPreferenceTest {
    private static final int TILE = 96;
    private static final float FILL = 0.5f;

    @Test
    public void artworkThatIsVisibleEverywhereFillsTheGivenShareOfTheTile() {
        Rect bounds = SplashIconListPreference.fitVisibleArea(TILE, FILL, 1f, new RectF(0f, 0f, 1f, 1f));

        assertEquals(new Rect(24, 24, 72, 72), bounds);
    }

    @Test
    public void artworkWithMarginsIsZoomedUntilItsVisiblePartFillsTheTile() {
        // The logo is the middle half of the artwork, so the artwork is drawn twice as large as the logo.
        Rect bounds = SplashIconListPreference.fitVisibleArea(TILE, FILL, 1f, new RectF(0.25f, 0.25f, 0.75f, 0.75f));

        assertEquals(new Rect(0, 0, 96, 96), bounds);
    }

    @Test
    public void artworkThatIsOffCenterIsMovedSoItsVisiblePartIsCentered() {
        // The logo is in the top left quarter: its center, 25% of the artwork, lands in the middle of the tile.
        Rect bounds = SplashIconListPreference.fitVisibleArea(TILE, FILL, 1f, new RectF(0f, 0f, 0.5f, 0.5f));

        assertEquals(new Rect(24, 24, 24 + 96, 24 + 96), bounds);
    }

    @Test
    public void wideArtworkKeepsItsShapeAndIsCenteredVertically() {
        Rect bounds = SplashIconListPreference.fitVisibleArea(TILE, FILL, 2f, new RectF(0f, 0f, 1f, 1f));

        assertEquals(new Rect(24, 36, 72, 60), bounds);
    }

    @Test
    public void tallArtworkKeepsItsShapeAndIsCenteredHorizontally() {
        Rect bounds = SplashIconListPreference.fitVisibleArea(TILE, FILL, 0.5f, new RectF(0f, 0f, 1f, 1f));

        assertEquals(new Rect(36, 24, 60, 72), bounds);
    }
}
