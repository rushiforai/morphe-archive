package app.voidhack.extension.applemusic.tablet;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class SplitControlsPolicyTest {
    @Test
    public void setsAndClearsLyricsImmersiveFlagsMatchingStockAppleMusic() {
        int base = 0x0500; // layout flags without hide-navigation
        int hidden = SplitControlsPolicy.applySystemNavHidden(base, true);
        assertEquals(base | SplitControlsPolicy.FLAG_LYRICS_IMMERSIVE, hidden);

        // Idempotent when already hidden.
        assertEquals(hidden, SplitControlsPolicy.applySystemNavHidden(hidden, true));

        // Restoring clears both HIDE_NAVIGATION and IMMERSIVE_STICKY while preserving other flags.
        int restored = SplitControlsPolicy.applySystemNavHidden(hidden, false);
        assertEquals(base, restored);

        // Idempotent when already visible.
        assertEquals(base, SplitControlsPolicy.applySystemNavHidden(base, false));
    }

    @Test
    public void preservesUnrelatedImmersiveBitWhenNavNotHidden() {
        // Matches PlayerLyricsViewFragment.x2: only clears 0x1002 when HIDE_NAVIGATION bit is set.
        int withOtherSticky = 0x1500;
        assertEquals(withOtherSticky, SplitControlsPolicy.applySystemNavHidden(withOtherSticky, false));
    }

    @Test
    public void selectsLyricsTopInsetFractionByFormFactor() {
        assertEquals(SplitControlsPolicy.NATIVE_TOP_INSET,
                SplitControlsPolicy.lyricsTopInsetFraction(false, 800, 1280), 1e-6f);
        assertEquals(SplitControlsPolicy.TABLET_TOP_INSET,
                SplitControlsPolicy.lyricsTopInsetFraction(true, 600, 720), 1e-6f);
        assertEquals(SplitControlsPolicy.TABLET_TOP_INSET,
                SplitControlsPolicy.lyricsTopInsetFraction(true, 800, 1280), 1e-6f);
        assertEquals(SplitControlsPolicy.COMPACT_TOP_INSET,
                SplitControlsPolicy.lyricsTopInsetFraction(true, 392, 850), 1e-6f);
    }
}
