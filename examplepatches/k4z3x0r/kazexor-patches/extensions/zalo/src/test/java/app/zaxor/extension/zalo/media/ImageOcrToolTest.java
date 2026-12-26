package app.zaxor.extension.zalo.media;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class ImageOcrToolTest {
    @org.junit.Test public void resultRequiresTheOriginalSignedInAccount() {
        org.junit.Assert.assertTrue(ImageOcrTool.sameOcrAccount("qa-one", "qa-one"));
        org.junit.Assert.assertFalse(ImageOcrTool.sameOcrAccount("qa-one", "qa-two"));
        org.junit.Assert.assertFalse(ImageOcrTool.sameOcrAccount(null, null));
        org.junit.Assert.assertFalse(ImageOcrTool.sameOcrAccount("default", "default"));
    }

    @Test
    public void computesPowerOfTwoInSampleSizeWithinBounds() {
        assertEquals(1, ImageOcrTool.computeInSampleSize(1080, 1920, 2048));
        assertEquals(2, ImageOcrTool.computeInSampleSize(4000, 3000, 2048));
        assertEquals(4, ImageOcrTool.computeInSampleSize(8000, 6000, 2048));
        assertEquals(1, ImageOcrTool.computeInSampleSize(0, 0, 2048));
    }

    @Test
    public void normalizesRawOcrTextCleanly() {
        String raw = "  \r\n  Ngân hàng   Vietcombank \t \r\n\r\n\r\n  STK: 0011004298765  \n\n\n  NGUYEN VAN A  \r\n";
        assertEquals("Ngân hàng Vietcombank\n\nSTK: 0011004298765\n\nNGUYEN VAN A",
            ImageOcrTool.normalizeOcrText(raw));
        assertEquals("", ImageOcrTool.normalizeOcrText(null));
    }

    @Test
    public void parsesStandardNapasVietQrEmvCoPayload() {
        // Construct valid EMVCo NAPAS VietQR TLV payload for Vietcombank (BIN 970436)
        String bene = "0006970436" + "01130011004298765";
        String napas = "0010A000000727" + String.format("01%02d%s", bene.length(), bene) + "0208QRIBFTTA";
        String addData = "0812Tra tien pho";
        String payload = "000201010212"
            + String.format("38%02d%s", napas.length(), napas)
            + "5303704"
            + "5406150000"
            + "5802VN"
            + String.format("62%02d%s", addData.length(), addData)
            + "6304ABCD";

        ImageOcrTool.VietQrInfo info = ImageOcrTool.parseVietQrPayload(payload);
        assertNotNull(info);
        assertEquals("970436", info.bankBin);
        assertEquals("Vietcombank (VCB)", info.bankName);
        assertEquals("0011004298765", info.accountNumber);
        assertEquals("150000", info.amount);
        assertEquals("Tra tien pho", info.description);
    }

    @Test
    public void ignoresNonVietQrPayloads() {
        assertNull(ImageOcrTool.parseVietQrPayload("https://zalo.me/g/abc"));
        assertNull(ImageOcrTool.parseVietQrPayload("00020199"));
        assertNull(ImageOcrTool.parseVietQrPayload(null));
    }
}
