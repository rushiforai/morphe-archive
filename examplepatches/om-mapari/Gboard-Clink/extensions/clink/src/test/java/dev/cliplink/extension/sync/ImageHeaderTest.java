package dev.cliplink.extension.sync;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import org.junit.Test;

public final class ImageHeaderTest {
    private static void assertHeader(byte[] data, String mime, int width, int height) throws Exception {
        ImageHeader header = ImageHeader.parse(data);
        assertEquals(mime, header.mime);
        assertEquals(width, header.width);
        assertEquals(height, header.height);
    }

    private static void assertRejected(byte[] data) {
        try {
            ImageHeader.parse(data);
            fail("The header must be rejected");
        } catch (ImageHeader.FormatException expected) {
            // Expected.
        }
    }

    @Test
    public void readsPng() throws Exception {
        assertHeader(TestImages.png(800, 600), "image/png", 800, 600);
    }

    @Test
    public void readsJpegAfterOtherSegments() throws Exception {
        assertHeader(TestImages.jpeg(1024, 768, 0xC0), "image/jpeg", 1024, 768);
    }

    @Test
    public void readsProgressiveJpeg() throws Exception {
        assertHeader(TestImages.jpeg(640, 480, 0xC2), "image/jpeg", 640, 480);
    }

    @Test
    public void readsGif() throws Exception {
        assertHeader(TestImages.gif(320, 200), "image/gif", 320, 200);
    }

    @Test
    public void readsAllThreeWebpKinds() throws Exception {
        assertHeader(TestImages.webpLossy(1000, 500), "image/webp", 1000, 500);
        assertHeader(TestImages.webpLossless(1234, 567), "image/webp", 1234, 567);
        assertHeader(TestImages.webpExtended(4000, 3000), "image/webp", 4000, 3000);
    }

    @Test
    public void acceptsTheLargestAllowedSide() throws Exception {
        assertHeader(TestImages.png(16384, 4096), "image/png", 16384, 4096); // 64 Mpixel exactly
    }

    @Test
    public void readsOnlyTheGivenLength() throws Exception {
        byte[] padded = TestImages.padTo(TestImages.png(10, 20), 100);
        assertEquals(10, ImageHeader.parse(padded, 100).width);
        try {
            ImageHeader.parse(padded, 20);
            fail("The first 20 bytes are not a full PNG header");
        } catch (ImageHeader.FormatException expected) {
            // Expected.
        }
    }

    @Test
    public void rejectsEveryTruncatedHeader() {
        byte[][] images = {
            TestImages.png(10, 10),
            TestImages.jpeg(10, 10, 0xC0),
            TestImages.gif(10, 10),
            TestImages.webpLossy(10, 10),
            TestImages.webpLossless(10, 10),
            TestImages.webpExtended(10, 10),
        };
        int[] minimumNeeded = {24, 0, 10, 30, 25, 30};
        for (int k = 0; k < images.length; k++) {
            byte[] image = images[k];
            if (k == 1) {
                // The JPEG frame header starts after the APP0 and DHT segments (2 + 18 + 6 = 26).
                minimumNeeded[k] = 26 + 9;
            }
            for (int length = 0; length < minimumNeeded[k]; length++) {
                assertRejected(TestImages.cut(image, length));
            }
        }
    }

    @Test
    public void rejectsUnknownFormats() {
        assertRejected(new byte[0]);
        assertRejected("hello world, this is text".getBytes());
        assertRejected(new byte[] {0x42, 0x4D, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0}); // BMP
    }

    @Test
    public void rejectsNull() {
        try {
            ImageHeader.parse(null);
            fail("null must be rejected");
        } catch (ImageHeader.FormatException expected) {
            // Expected.
        }
    }

    @Test
    public void rejectsZeroAndHugeSizes() {
        assertRejected(TestImages.png(0, 100));
        assertRejected(TestImages.png(100, 0));
        assertRejected(TestImages.png(16385, 10));
        assertRejected(TestImages.png(8192, 8193)); // 67 125 056 pixels is above 64 Mpixel.
        assertRejected(TestImages.png(-1, 10)); // 0xFFFFFFFF as an unsigned value
        assertRejected(TestImages.gif(0, 10));
        assertRejected(TestImages.webpExtended(16385, 10));
    }

    @Test
    public void rejectsBrokenInnerStructure() {
        byte[] png = TestImages.png(10, 10);
        png[12] = 'X'; // The first chunk is not IHDR.
        assertRejected(png);

        byte[] webp = TestImages.webpLossy(10, 10);
        webp[23] = 0; // Bad VP8 start code.
        assertRejected(webp);

        byte[] lossless = TestImages.webpLossless(10, 10);
        lossless[20] = 0; // Bad VP8L signature.
        assertRejected(lossless);
    }

    @Test
    public void rejectsJpegWithoutFrameHeader() {
        byte[] jpeg = {
            (byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0x00, 0x04, 0x00, 0x00,
            (byte) 0xFF, (byte) 0xDA, 0x00, 0x02, // Scan starts, but there was no frame header.
        };
        assertRejected(jpeg);
    }
}
