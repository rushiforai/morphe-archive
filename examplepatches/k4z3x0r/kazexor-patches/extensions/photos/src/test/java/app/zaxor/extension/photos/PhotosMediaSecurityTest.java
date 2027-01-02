/* Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.photos;

import java.io.*;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class PhotosMediaSecurityTest {
    private static byte[] clean(byte[] data) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PhotosExifScrubber.streamPrivateJpeg(new ByteArrayInputStream(data), out);
        return out.toByteArray();
    }

    @Test public void stripsAllApplicationSegmentsBetweenScansAndStopsAtFirstEoi() throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bytes);
        out.writeShort(0xffd8);
        out.write(new byte[]{-1,-62,0,11,8,0,1,0,1,1,1,17,0});
        for (int i = 0; i < 2; i++) {
            for (int marker = 224; marker <= 240; marker++) {
                out.writeShort(marker == 240 ? 0xfffe : 0xff00 | marker);
                out.writeShort(12);
                out.writeBytes("GPSXMPIPTC");
            }
            out.write(new byte[]{-1,-38,0,8,1,1,0,0,0,0,10,-1,0,-39,-1,-48,42});
        }
        out.writeShort(0xffd9);
        int end = bytes.size();
        out.writeBytes("ftypMotionPhotoGPS");
        byte[] result = clean(bytes.toByteArray());
        assertEquals(51, result.length);
        assertArrayEquals(result, clean(result));
        assertFalse(new String(result, "ISO-8859-1").contains("GPS"));
        assertThrows(IOException.class, () -> clean(Arrays.copyOf(bytes.toByteArray(), end - 1)));
        assertThrows(IOException.class, () -> clean(new byte[]{-1,-40,-1,-31,0,1}));
    }

    @Test public void profileAndFormatPolicy() {
        for (String profile : new String[]{"original", "privacy_scrub", "compact_2mb", "copyright_stamp"}) {
            boolean protect = PhotosWave26SignatureEngine.requiresCleanCopy(profile);
            assertEquals(!profile.equals("original"), protect);
            for (String mime : new String[]{"jpeg", "png", "webp", "heic", "heif", "avif", "gif"}) {
                assertTrue(PhotosExifScrubber.supportedStill("image/" + mime));
            }
        }
        for (String mime : new String[]{null, "video/mp4", "image/dng", "image/svg+xml", "application/octet-stream"}) {
            assertFalse(PhotosExifScrubber.supportedStill(mime));
        }
        assertTrue(PhotosMicroGMddBridge.isPhotosPhenotypeUri("app.morphe.android.gms.phenotype", "com.google.android.apps.photos"));
        assertFalse(PhotosMicroGMddBridge.isPhotosPhenotypeUri("other.gms.phenotype", "com.google.android.apps.photos"));
        assertEquals("app.morphe.android.gms", PhotosMicroGNotice.MICROG_RE_PACKAGE);
        assertEquals("https://morphe.software/microg", PhotosMicroGNotice.MICROG_DOWNLOAD_URL);
    }

    private static final char[] PASS = "vault-test-only".toCharArray();
    private static byte[] seal(byte[] media) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PhotosLocalVaultEngine.encryptStream(new ByteArrayInputStream(media), out, "a.mp4", "video/mp4", PASS);
        return out.toByteArray();
    }
    private static byte[] open(byte[] input, char[] pass) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PhotosLocalVaultEngine.VaultPayload info = PhotosLocalVaultEngine.decryptStream(new ByteArrayInputStream(input), out, pass);
        assertEquals("a.mp4", info.fileName);
        return out.toByteArray();
    }
    @Test public void authenticatedStreamingAndLegacy() throws Exception {
        byte[] media = new byte[524301];
        media[262144] = 42;
        byte[] data = seal(media);
        assertArrayEquals(media, open(data, PASS));
        assertFalse(Arrays.equals(Arrays.copyOfRange(data, 21, 33), Arrays.copyOfRange(seal(media), 21, 33)));
        assertArrayEquals(media, open(PhotosLocalVaultEngine.encryptToKxv(media, "a.mp4", "video/mp4", PASS), PASS));
        assertThrows(Exception.class, () -> open(data, "wrong".toCharArray()));
        assertThrows(IOException.class, () -> open(Arrays.copyOf(data, data.length - 20), PASS));
        assertThrows(IOException.class, () -> open(Arrays.copyOf(data, data.length + 1), PASS));
        for (int offset : new int[]{21, 100, data.length - 1}) {
            byte[] damaged = data.clone();
            damaged[offset] ^= 1;
            assertThrows(javax.crypto.AEADBadTagException.class, () -> open(damaged, PASS));
        }
    }
    @Test public void largeMediaUsesBoundedBuffers() throws Exception {
        File file = File.createTempFile("vault-test", ".kxv");
        final int size = 40 * 1024 * 1024 + 7;
        try {
            try (OutputStream out = new FileOutputStream(file)) {
                PhotosLocalVaultEngine.encryptStream(new InputStream() {
                    int remaining = size;
                    public int read() { throw new AssertionError(); }
                    public int read(byte[] b, int off, int len) {
                        if (remaining == 0) return -1;
                        int n = Math.min(remaining, Math.min(8191, len));
                        Arrays.fill(b, off, off + n, (byte) 17);
                        remaining -= n;
                        return n;
                    }
                }, out, "a.mp4", "video/mp4", PASS);
            }
            int[] count = {0};
            try (InputStream in = new FileInputStream(file)) {
                PhotosLocalVaultEngine.decryptStream(in, new OutputStream() {
                    public void write(int b) { throw new AssertionError(); }
                    public void write(byte[] b, int off, int n) {
                        assertTrue(n <= 262144);
                        for (int i = off; i < off + n; i++) assertEquals(17, b[i]);
                        count[0] += n;
                    }
                }, PASS);
            }
            assertEquals(size, count[0]);
        } finally { file.delete(); }
    }
    @Test public void duplicateCheckIncludesUnsampledBytes() throws Exception {
        byte[] data = new byte[100000];
        String first = PhotosStorageHygieneEngine.exactStreamHash(new ByteArrayInputStream(data), data.length);
        data[9000] = 1;
        assertNotEquals(first, PhotosStorageHygieneEngine.exactStreamHash(new ByteArrayInputStream(data), data.length));
        assertEquals("", PhotosStorageHygieneEngine.exactStreamHash(new ByteArrayInputStream(data), data.length + 1));
        assertTrue(PhotosLocalMediaReview.rotated(270));
        assertFalse(PhotosLocalMediaReview.rotated(0));
    }
}
