// extensions/locket/src/test/java/app/zaxor/extension/locket/LocketWave15NativeEngineTest.java
// Java / JUnit 4 / Unit tests for LocketMotionPhotoExtractor & LocketWave15NativeEngine

package app.zaxor.extension.locket;

import org.junit.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class LocketWave15NativeEngineTest {

    @Test
    public void motionPhotoExtractorFindsXmpOffsetAndFtypFallback() {
        byte[] mp4Tail = new byte[1200];
        // Box size = 24
        mp4Tail[3] = 24;
        mp4Tail[4] = 'f';
        mp4Tail[5] = 't';
        mp4Tail[6] = 'y';
        mp4Tail[7] = 'p';
        mp4Tail[8] = 'm';
        mp4Tail[9] = 'p';
        mp4Tail[10] = '4';
        mp4Tail[11] = '2';

        String xmpHeader = "<x:xmpmeta GCamera:MicroVideoOffset=\"" + mp4Tail.length + "\"/>";
        byte[] xmpBytes = xmpHeader.getBytes(StandardCharsets.ISO_8859_1);
        byte[] jpegPrefix = new byte[4 + xmpBytes.length + 2];
        jpegPrefix[0] = (byte) 0xFF;
        jpegPrefix[1] = (byte) 0xD8;
        jpegPrefix[2] = (byte) 0xFF;
        jpegPrefix[3] = (byte) 0xE1;
        System.arraycopy(xmpBytes, 0, jpegPrefix, 4, xmpBytes.length);
        jpegPrefix[jpegPrefix.length - 2] = (byte) 0xFF;
        jpegPrefix[jpegPrefix.length - 1] = (byte) 0xD9;

        byte[] combined = new byte[jpegPrefix.length + mp4Tail.length];
        System.arraycopy(jpegPrefix, 0, combined, 0, jpegPrefix.length);
        System.arraycopy(mp4Tail, 0, combined, jpegPrefix.length, mp4Tail.length);

        assertEquals(jpegPrefix.length, LocketMotionPhotoExtractor.findEmbeddedMp4Offset(combined));

        // Still JPEG without embedded MP4 must return -1.
        assertEquals(-1, LocketMotionPhotoExtractor.findEmbeddedMp4Offset(jpegPrefix));
    }

    @Test
    public void privacyMaskerMasksEmailAndPhoneWithoutBreakingRegularText() {
        assertEquals("k••••@gmail.com", LocketWave15NativeEngine.maskEmail("kazexor@gmail.com"));
        assertEquals("User: a••••@example.org", LocketWave15NativeEngine.maskEmail("User: alice@example.org"));
        assertEquals("Hello World", LocketWave15NativeEngine.maskEmail("Hello World"));

        String maskedPhone = LocketWave15NativeEngine.maskPhone("+84 912 345 678");
        assertTrue(maskedPhone.endsWith("78"));
        assertFalse(maskedPhone.contains("912"));
        assertEquals("No digits here", LocketWave15NativeEngine.maskPhone("No digits here"));
    }

    @Test
    public void streakConfigJsonContainsLocalOverrideCount() {
        String json = LocketWave15NativeEngine.buildSpoofedStreakConfigJson();
        assertTrue(json.contains("\"enabled\":true"));
        assertTrue(json.contains("\"local_override_count\":"));
    }

    @Test
    public void compactMetricsDetectsCoverScreenAndMultiWindow() {
        assertTrue(LocketWave15NativeEngine.isCompactMetrics(320, 420, false));
        assertTrue(LocketWave15NativeEngine.isCompactMetrics(412, 430, false));
        assertTrue(LocketWave15NativeEngine.isCompactMetrics(412, 915, true));
        assertFalse(LocketWave15NativeEngine.isCompactMetrics(412, 915, false));
    }

    @Test
    public void spoofHelpersReturnRealValuesWhenFeatureInactiveInUnitTest() {
        assertEquals(42.0, LocketWave15NativeEngine.resolveSpoofedStreakDouble(42.0), 0.001);
        assertEquals(1700000000000L, LocketWave15NativeEngine.resolveNowMillis(1700000000000L));
    }
}
