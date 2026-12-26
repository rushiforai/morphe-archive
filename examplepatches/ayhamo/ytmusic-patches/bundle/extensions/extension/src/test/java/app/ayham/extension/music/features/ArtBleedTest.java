package app.ayham.extension.music.features;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ArtBleedTest {

    @Test
    public void coverZoomsToSixtyPercentOfTheHeightWithinItsLimits() {
        assertEquals(1404, ArtBleed.containerWidth(1080, 2340, 1f));  // the S21 FE: x1.3
        assertEquals(1536, ArtBleed.containerWidth(1440, 2560, 1f));  // the emulator: x1.067
        assertEquals(1000, ArtBleed.containerWidth(1000, 1000, 1f));  // never smaller than the width
        assertEquals(1600, ArtBleed.containerWidth(1000, 4000, 1f));  // at most x1.6
    }
}
