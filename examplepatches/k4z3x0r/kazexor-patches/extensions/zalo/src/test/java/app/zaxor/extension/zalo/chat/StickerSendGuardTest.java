package app.zaxor.extension.zalo.chat;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

public class StickerSendGuardTest {
    @Before
    public void setUp() {
        StickerSendGuard.reset();
    }

    @Test
    public void allowsSecondTapOnSameStickerWithinWindow() {
        assertFalse(StickerSendGuard.evaluate(101, 7, 1000L));
        assertTrue(StickerSendGuard.evaluate(101, 7, 2500L));
        // After confirmation clears state, next tap requires fresh double-tap.
        assertFalse(StickerSendGuard.evaluate(101, 7, 2600L));
    }

    @Test
    public void blocksWhenWindowExpiresOrStickerDiffers() {
        assertFalse(StickerSendGuard.evaluate(101, 7, 1000L));
        // Window expired (> 2500ms) -> treated as new first tap.
        assertFalse(StickerSendGuard.evaluate(101, 7, 1000L + StickerSendGuard.CONFIRM_WINDOW_MS + 1L));
        // Switching sticker resets confirmation target.
        assertFalse(StickerSendGuard.evaluate(202, 7, 4000L));
        assertFalse(StickerSendGuard.evaluate(202, 8, 4500L));
        assertTrue(StickerSendGuard.evaluate(202, 8, 5000L));
    }
}
