package dev.cliplink.extension.android;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import dev.cliplink.extension.core.QrLink;
import dev.cliplink.extension.core.QrLinkException;

import org.junit.Assert;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.EnumMap;
import java.util.Map;

/** Tests on-device ZXing QR decoding, frame throttling, duplicate suppression, and validation. */
public final class ClinkQrScannerTest {
    private static final byte[] SECRET = "0123456789abcdef".getBytes(StandardCharsets.US_ASCII);
    private static final String DESKTOP_ID = "mfrggzdfmztwq2lknnwg23tpoa";
    private static final String VALID_LINK = QrLink.build(SECRET, DESKTOP_ID, "Desk Lab", 2_000_000_000L);

    @Test
    public void decodesValidPairingQrFromTightAndStridedYuvPlanes() throws Exception {
        int size = 240;
        byte[] luminance = renderQrLuminance(VALID_LINK, size, false);

        String decoded = ClinkQrDecoder.decodeQr(luminance, size, size, false);
        Assert.assertEquals(VALID_LINK, decoded);

        // Padded rowStride and pixelStride=2 (as some Camera2 HALs emit).
        int rowStride = size * 2 + 16;
        byte[] strided = new byte[size * rowStride];
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                strided[row * rowStride + (col * 2)] = luminance[row * size + col];
                strided[row * rowStride + (col * 2) + 1] = 0x55;
            }
        }
        byte[] extracted = ClinkQrDecoder.extractLuminance(
                ByteBuffer.wrap(strided), size, size, rowStride, 2, null);
        Assert.assertNotNull(extracted);
        Assert.assertEquals(VALID_LINK, ClinkQrDecoder.decodeQr(extracted, size, size, false));
    }

    @Test
    public void decodesInvertedQrWhenTryInvertedIsEnabled() throws Exception {
        int size = 240;
        byte[] inverted = renderQrLuminance(VALID_LINK, size, true);

        Assert.assertNull(ClinkQrDecoder.decodeQr(inverted, size, size, false));
        Assert.assertEquals(VALID_LINK, ClinkQrDecoder.decodeQr(inverted, size, size, true));
    }

    @Test
    public void extractLuminanceRejectsMalformedDimensionsOrShortBuffers() {
        ByteBuffer tiny = ByteBuffer.allocate(8);
        Assert.assertNull(ClinkQrDecoder.extractLuminance(tiny, 4, 4, 4, 1, null));
        Assert.assertNull(ClinkQrDecoder.extractLuminance(tiny, 0, 4, 4, 1, null));
        Assert.assertNull(ClinkQrDecoder.extractLuminance(tiny, 4, 2, 2, 1, null));
        Assert.assertNull(ClinkQrDecoder.extractLuminance(null, 4, 4, 4, 1, null));
    }

    @Test
    public void sessionThrottlesFramesAndIgnoresDuplicatesAfterAcceptance() {
        ClinkQrScanSession session = new ClinkQrScanSession(200L, 2500L);

        Assert.assertTrue(session.shouldAttemptDecode(1000L));
        Assert.assertFalse(session.shouldAttemptDecode(1100L));
        Assert.assertFalse(session.shouldAttemptDecode(1199L));
        Assert.assertTrue(session.shouldAttemptDecode(1200L));

        ClinkQrScanSession.ScanOutcome accepted = session.onDecodedText(
                "  " + VALID_LINK + "\n", 1200L, 1_900_000_000L);
        Assert.assertEquals(ClinkQrScanSession.ScanOutcome.Kind.ACCEPTED, accepted.kind);
        Assert.assertEquals(VALID_LINK, accepted.uriText);
        Assert.assertEquals("Desk Lab", accepted.desktopName);
        Assert.assertTrue(session.isAccepted());

        // Subsequent frames and duplicate detections must do nothing.
        Assert.assertFalse(session.shouldAttemptDecode(5000L));
        ClinkQrScanSession.ScanOutcome duplicate = session.onDecodedText(
                VALID_LINK, 5000L, 1_900_000_000L);
        Assert.assertEquals(ClinkQrScanSession.ScanOutcome.Kind.IGNORED, duplicate.kind);
    }

    @Test
    public void sessionHandlesUnrelatedExpiredAndMalformedQrsWithCooldown() {
        ClinkQrScanSession session = new ClinkQrScanSession(200L, 2500L);

        // Unrelated QR code.
        ClinkQrScanSession.ScanOutcome unrelated = session.onDecodedText(
                "https://example.com/phish", 1000L, 1_900_000_000L);
        Assert.assertEquals(ClinkQrScanSession.ScanOutcome.Kind.REJECTED, unrelated.kind);
        Assert.assertEquals(QrLinkException.NOT_A_LINK, unrelated.errorCode);
        Assert.assertFalse(unrelated.message.contains("example.com"));

        // Same unrelated QR within cooldown is suppressed.
        Assert.assertEquals(
                ClinkQrScanSession.ScanOutcome.Kind.IGNORED,
                session.onDecodedText("https://example.com/phish", 2000L, 1_900_000_000L).kind);

        // Different QR (expired pairing link) alerts immediately without waiting for cooldown.
        String expiredLink = QrLink.build(SECRET, DESKTOP_ID, "Old PC", 1000L);
        ClinkQrScanSession.ScanOutcome expired = session.onDecodedText(
                expiredLink, 2100L, 1_900_000_000L);
        Assert.assertEquals(ClinkQrScanSession.ScanOutcome.Kind.REJECTED, expired.kind);
        Assert.assertEquals(QrLinkException.EXPIRED, expired.errorCode);
        Assert.assertTrue(expired.message.toLowerCase().contains("expired"));

        // After cooldown passes, same expired link can notify again.
        ClinkQrScanSession.ScanOutcome expiredAgain = session.onDecodedText(
                expiredLink, 4700L, 1_900_000_000L);
        Assert.assertEquals(ClinkQrScanSession.ScanOutcome.Kind.REJECTED, expiredAgain.kind);

        // Unsupported version link.
        ClinkQrScanSession.ScanOutcome badVersion = session.onDecodedText(
                VALID_LINK.replace("v=1", "v=9"), 4800L, 1_900_000_000L);
        Assert.assertEquals(ClinkQrScanSession.ScanOutcome.Kind.REJECTED, badVersion.kind);
        Assert.assertEquals(QrLinkException.VERSION, badVersion.errorCode);

        // Still not accepted so a valid QR afterward succeeds cleanly.
        Assert.assertFalse(session.isAccepted());
        ClinkQrScanSession.ScanOutcome valid = session.onDecodedText(
                VALID_LINK, 5000L, 1_900_000_000L);
        Assert.assertEquals(ClinkQrScanSession.ScanOutcome.Kind.ACCEPTED, valid.kind);
    }

    @Test
    public void scannerSourcesDoNotLogOrLaunchExternalLinks() throws Exception {
        Path androidDir = Paths.get("src/main/java/dev/cliplink/extension/android");
        String[] files = {
                "ClinkQrDecoder.java",
                "ClinkQrScanSession.java",
                "ClinkQrScanActivity.java"
        };
        for (String name : files) {
            String src = new String(Files.readAllBytes(androidDir.resolve(name)), StandardCharsets.UTF_8);
            Assert.assertFalse(name + " must not log", src.contains("android.util.Log"));
            Assert.assertFalse(name + " must not print to stdout", src.contains("System.out"));
            Assert.assertFalse(name + " must not print to stderr", src.contains("System.err"));
            Assert.assertFalse(name + " must not use ACTION_CHOOSER", src.contains("ACTION_CHOOSER"));
        }
        String activitySrc = new String(
                Files.readAllBytes(androidDir.resolve("ClinkQrScanActivity.java")),
                StandardCharsets.UTF_8);
        Assert.assertTrue(activitySrc.contains("new Intent(this, ClinkPairActivity.class)"));
    }

    private static byte[] renderQrLuminance(String text, int size, boolean inverted) throws Exception {
        Map<EncodeHintType, Object> hints = new EnumMap<EncodeHintType, Object>(EncodeHintType.class);
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.MARGIN, 4);
        BitMatrix matrix = new QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, size, size, hints);
        byte dark = inverted ? (byte) 0xEB : (byte) 0x10;
        byte light = inverted ? (byte) 0x10 : (byte) 0xEB;
        byte[] pixels = new byte[size * size];
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                pixels[y * size + x] = matrix.get(x, y) ? dark : light;
            }
        }
        return pixels;
    }
}
