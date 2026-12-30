package app.southstar21.extension.youtubemusic.player;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class TitleTouchTest {
    private static final long HOLD = 400;

    private final TitleTouch touch = new TitleTouch();

    @Test
    public void aTapOpensTheAlbum() {
        touch.down(1000, 200, 1440);
        touch.move(206, 1444, 1);
        assertFalse(touch.up(1090, HOLD));
        assertFalse(touch.standsBack());
    }

    @Test
    public void aSwipeStandsBackForItsOwnClickOnly() {
        touch.down(1000, 500, 1440);
        touch.move(300, 1440, 1);
        // Back where it started, it's still a swipe.
        touch.move(500, 1440, 1);
        assertTrue(touch.up(1100, HOLD));
        assertTrue(touch.standsBack());
        // The title is drawn for the next song right after.
        touch.clicked(touch.gesture());
        assertFalse(touch.standsBack());
    }

    @Test
    public void aHoldAndTwoFingersStandBack() {
        touch.down(1000, 200, 1440);
        assertTrue(touch.up(1400, HOLD));
        assertTrue(touch.standsBack());
        touch.down(2000, 200, 1440);
        touch.move(200, 1440, 2);
        assertTrue(touch.up(2050, HOLD));
    }

    @Test
    public void theNextTapIsItsOwn() {
        touch.down(1000, 500, 1440);
        touch.move(300, 1440, 1);
        touch.up(1100, HOLD);
        int swipe = touch.gesture();
        touch.down(1110, 200, 1440);
        assertFalse(touch.standsBack());
        // A swipe's late end doesn't end the hold that came after it.
        assertTrue(touch.up(1600, HOLD));
        touch.clicked(swipe);
        assertTrue(touch.standsBack());
    }

    @Test
    public void nothingStandsBackBeforeTheFingerIsUp() {
        touch.down(1000, 500, 1440);
        touch.move(300, 1440, 1);
        assertFalse(touch.standsBack());
    }
}
