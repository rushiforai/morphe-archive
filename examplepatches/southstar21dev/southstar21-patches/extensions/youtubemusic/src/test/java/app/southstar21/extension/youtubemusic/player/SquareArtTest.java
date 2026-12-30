package app.southstar21.extension.youtubemusic.player;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class SquareArtTest {
    @Test
    public void onlyTheFullScreenCoversFlagIsSwapped() {
        assertEquals(SquareArt.NO_FLAG, SquareArt.swap(SquareArt.FULL_SCREEN_ART, true));
        assertEquals(45818042L, SquareArt.swap(45818042L, true));
        assertEquals(0L, SquareArt.swap(0L, true));
        assertEquals(-1L, SquareArt.swap(-1L, true));
    }

    @Test
    public void nothingIsSwappedWhileOff() {
        assertEquals(SquareArt.FULL_SCREEN_ART, SquareArt.swap(SquareArt.FULL_SCREEN_ART, false));
        assertEquals(45818042L, SquareArt.swap(45818042L, false));
    }

    @Test
    public void beforeTheSettingsLoadEveryFlagIsLeftAlone() {
        assertEquals(SquareArt.FULL_SCREEN_ART, SquareArt.flag(SquareArt.FULL_SCREEN_ART));
        assertEquals(45739191L, SquareArt.flag(45739191L));
    }
}
