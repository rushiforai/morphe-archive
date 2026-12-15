package me.toidicakhia.extension.locket.camera;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import org.junit.jupiter.api.Test;

class LocketNoCropPhotoTest {

    @Test void portraitFitsCentered() {
        assertArrayEquals(new int[]{180, 0, 900, 1080}, LocketNoCropPhoto.foregroundRect(720, 1080, 1080));
    }

    @Test void landscapeFitsHorizontallyCentered() {
        assertArrayEquals(new int[]{0, 270, 1440, 1170}, LocketNoCropPhoto.foregroundRect(1600, 1000, 1440));
    }

    @Test void squareFillsCanvas() {
        assertArrayEquals(new int[]{0, 0, 900, 900}, LocketNoCropPhoto.foregroundRect(900, 900, 900));
    }
}
