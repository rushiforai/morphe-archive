/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import org.junit.Test;

import java.nio.charset.StandardCharsets;

import app.zaxor.extension.zalo.settings.SettingsBackup;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Pure JVM verification for {@link ZaloInlineCalculator}, {@link ZaloQrMatrixEncoder},
 * {@link ZaloVietQrCardRenderer} formatting, and {@link SettingsBackup} privacy exclusions.
 */
public final class ZaloInlineCalcAndQrTest {

    @Test
    public void evaluatesVietnameseMoneyShorthandAndPercentages() {
        ZaloInlineCalculator.EvalResult r1 = ZaloInlineCalculator.evaluateInput("=150k*3+30k");
        assertNotNull(r1);
        assertEquals(480_000L, r1.amountVnd);
        assertEquals("480.000\u0111", r1.formatted);
        assertEquals("480.000\u0111", r1.applyResultOnly("=150k*3+30k"));
        assertEquals("150k*3+30k = 480.000\u0111", r1.applyWithEquation("=150k*3+30k"));

        ZaloInlineCalculator.EvalResult r2 = ZaloInlineCalculator.evaluateInput("Ti\u1ec1n \u0103n =1tr5/4");
        assertNotNull(r2);
        assertEquals(375_000L, r2.amountVnd);
        assertEquals("Ti\u1ec1n \u0103n 375.000\u0111", r2.applyResultOnly("Ti\u1ec1n \u0103n =1tr5/4"));
        assertEquals("Ti\u1ec1n \u0103n 1tr5/4 = 375.000\u0111", r2.applyWithEquation("Ti\u1ec1n \u0103n =1tr5/4"));

        // Percentage discount and markup
        ZaloInlineCalculator.EvalResult r3 = ZaloInlineCalculator.evaluateInput("=500k-15%");
        assertNotNull(r3);
        assertEquals(425_000L, r3.amountVnd);
        assertEquals("425.000\u0111", r3.formatted);

        ZaloInlineCalculator.EvalResult r4 = ZaloInlineCalculator.evaluateInput("=200k+8%");
        assertNotNull(r4);
        assertEquals(216_000L, r4.amountVnd);

        // Infix shorthand: 3k5, 1cu2, 2xi5, and no-space 'x' multiply
        ZaloInlineCalculator.EvalResult r5 = ZaloInlineCalculator.evaluateInput("=3k5*2+2xi5");
        assertNotNull(r5);
        assertEquals(257_000L, r5.amountVnd);

        ZaloInlineCalculator.EvalResult r6 = ZaloInlineCalculator.evaluateInput("=1cu2+300k");
        assertNotNull(r6);
        assertEquals(1_500_000L, r6.amountVnd);

        ZaloInlineCalculator.EvalResult r7 = ZaloInlineCalculator.evaluateInput("=150kx3");
        assertNotNull(r7);
        assertEquals(450_000L, r7.amountVnd);

        // Parentheses & utility meter calculation
        ZaloInlineCalculator.EvalResult r8 = ZaloInlineCalculator.evaluateInput("=(1250-1180)*3.5k+100k");
        assertNotNull(r8);
        assertEquals(345_000L, r8.amountVnd);

        // Pure arithmetic (non-currency mode)
        ZaloInlineCalculator.EvalResult r9 = ZaloInlineCalculator.evaluateInput("=12*8");
        assertNotNull(r9);
        assertFalse(r9.currencyMode);
        assertEquals("96", r9.formatted);
        assertEquals(0L, r9.amountVnd);

        ZaloInlineCalculator.EvalResult r10 = ZaloInlineCalculator.evaluateInput("=10/4");
        assertNotNull(r10);
        assertEquals("2.5", r10.formatted);
    }

    @Test
    public void rejectsEmoticonsUrlsBareNumbersAndDivisionByZero() {
        assertNull(ZaloInlineCalculator.evaluateInput("=))"));
        assertNull(ZaloInlineCalculator.evaluateInput("haha =)))"));
        assertNull(ZaloInlineCalculator.evaluateInput("=D"));
        assertNull(ZaloInlineCalculator.evaluateInput("https://example.com/?a=100+200"));
        assertNull(ZaloInlineCalculator.evaluateInput("x=150k+50k"));
        assertNull(ZaloInlineCalculator.evaluateInput("=5"));
        assertNull(ZaloInlineCalculator.evaluateInput("=100/0"));
        assertNull(ZaloInlineCalculator.evaluateInput("=(10+5"));
        assertNull(ZaloInlineCalculator.evaluateInput(""));
    }

    @Test
    public void reedSolomonAndBchConstantsMatchIso18004() {
        // Known ISO/IEC 18004 format bits for Level M (00) + mask 0..7
        assertEquals(0x5412, ZaloQrMatrixEncoder.computeFormatBitsLevelM(0));
        assertEquals(0x5125, ZaloQrMatrixEncoder.computeFormatBitsLevelM(1));
        assertEquals(0x5E7C, ZaloQrMatrixEncoder.computeFormatBitsLevelM(2));
        assertEquals(0x5B4B, ZaloQrMatrixEncoder.computeFormatBitsLevelM(3));
        // Known ISO/IEC 18004 Annex D version bits for V7..V10
        assertEquals(0x07C94, ZaloQrMatrixEncoder.computeVersionBits(7));
        assertEquals(0x085BC, ZaloQrMatrixEncoder.computeVersionBits(8));
        assertEquals(0x09A99, ZaloQrMatrixEncoder.computeVersionBits(9));
        assertEquals(0x0A4D3, ZaloQrMatrixEncoder.computeVersionBits(10));

        // Verify GF(256) Reed-Solomon zero-syndrome invariant across every EC codeword count used in V1..V10
        int[] ecCounts = { 10, 16, 18, 22, 24, 26 };
        byte[] sampleData = "00020101021238570010A0000007270127000697043601131012345678901".getBytes(StandardCharsets.UTF_8);
        for (int ec : ecCounts) {
            byte[] parity = ZaloQrMatrixEncoder.computeReedSolomon(sampleData, ec);
            assertEquals(ec, parity.length);
            assertTrue("RS syndrome must be zero for ecCount=" + ec,
                ZaloQrMatrixEncoder.verifyReedSolomonSyndrome(sampleData, parity));
            // Flipping one bit must break the syndrome
            byte[] tampered = sampleData.clone();
            tampered[0] ^= 0x01;
            assertFalse("Tampered payload must fail RS syndrome check",
                ZaloQrMatrixEncoder.verifyReedSolomonSyndrome(tampered, parity));
        }
    }

    @Test
    public void encodesRealVietQrPayloadsAcrossVersionsWithValidStructuralPatterns() {
        String shortQr = ZaloVietQrStudio.buildVietQrPayload("970436", "1012345678", 480000L, "An trua");
        assertTrue(ZaloVietQrStudio.parseAndVerifyVietQr(shortQr).crcValid);
        ZaloQrMatrixEncoder.QrMatrix m1 = ZaloQrMatrixEncoder.encode(shortQr);
        assertEquals(ZaloQrMatrixEncoder.pickVersion(shortQr.length()), m1.version);
        assertTrue("Expected V4..V8 for VietQR payload, got V" + m1.version, m1.version >= 4 && m1.version <= 8);
        assertEquals(17 + m1.version * 4, m1.size);
        assertFinderPatternsIntact(m1);
        assertFormatBitsMatchBothCopies(m1);
        if (m1.version >= 7) assertVersionBitsMatchBothCopies(m1);

        // Long VietQR payload pushing into V7+ (exercises version info BCH bits + multi-block RS interleaving)
        String longMemo = "Thanh toan tien an trua nhom van phong tang 12 Q1";
        String longQr = ZaloVietQrStudio.buildVietQrPayload("970422", "0987654321012345678", 12_500_000L, longMemo);
        assertTrue(ZaloVietQrStudio.parseAndVerifyVietQr(longQr).crcValid);
        ZaloQrMatrixEncoder.QrMatrix m2 = ZaloQrMatrixEncoder.encode(longQr);
        assertTrue("Expected V6+ for long VietQR payload, got V" + m2.version, m2.version >= 6);
        assertFinderPatternsIntact(m2);
        assertFormatBitsMatchBothCopies(m2);

        // Explicit V8 (150-byte) payload test covering 2-group RS interleaving (g1 + g2) and version BCH bits
        StringBuilder sb = new StringBuilder(150);
        while (sb.length() < 150) sb.append("0123456789ABCDEF");
        ZaloQrMatrixEncoder.QrMatrix m3 = ZaloQrMatrixEncoder.encode(sb.substring(0, 150));
        assertEquals(8, m3.version);
        assertEquals(49, m3.size);
        assertFinderPatternsIntact(m3);
        assertFormatBitsMatchBothCopies(m3);
        assertVersionBitsMatchBothCopies(m3);

        // Full independent ISO/IEC 18004 round-trip decode across EVERY version V1..V10 + real VietQR strings!
        assertEquals(shortQr, decodeRoundTripFromMatrix(m1));
        assertEquals(longQr, decodeRoundTripFromMatrix(m2));
        assertEquals(sb.substring(0, 150), decodeRoundTripFromMatrix(m3));

        int[] versionTargetLens = { 10, 22, 36, 55, 76, 98, 118, 145, 172, 205 };
        for (int vIdx = 0; vIdx < versionTargetLens.length; vIdx++) {
            int expectedV = vIdx + 1;
            int len = versionTargetLens[vIdx];
            StringBuilder payload = new StringBuilder(len);
            while (payload.length() < len) {
                payload.append("V").append(expectedV).append("_NAPAS247_970436_");
            }
            String exact = payload.substring(0, len);
            ZaloQrMatrixEncoder.QrMatrix qm = ZaloQrMatrixEncoder.encode(exact);
            assertEquals("Version mismatch for len=" + len, expectedV, qm.version);
            assertFinderPatternsIntact(qm);
            assertFormatBitsMatchBothCopies(qm);
            if (expectedV >= 7) assertVersionBitsMatchBothCopies(qm);
            assertEquals("Round-trip byte mismatch for V" + expectedV, exact, decodeRoundTripFromMatrix(qm));
        }
    }

    /**
     * Independent ISO/IEC 18004 Level-M decoder reading strictly from {@code m.isDark(x, y)}:
     * verifies format bits, unmasks, reads zig-zag bitstream, de-interleaves Group 1 + Group 2
     * codewords, checks GF(256) Reed-Solomon syndromes == 0 on every block, and decodes Byte mode UTF-8.
     */
    private static String decodeRoundTripFromMatrix(ZaloQrMatrixEncoder.QrMatrix m) {
        int v = m.version;
        int s = m.size;
        int[][] specTable = {
            null,
            { 16, 10, 1, 16, 0,  0 },
            { 28, 16, 1, 28, 0,  0 },
            { 44, 26, 1, 44, 0,  0 },
            { 64, 18, 2, 32, 0,  0 },
            { 86, 24, 2, 43, 0,  0 },
            { 108, 16, 4, 27, 0,  0 },
            { 124, 18, 4, 31, 0,  0 },
            { 154, 22, 2, 38, 2, 39 },
            { 182, 22, 3, 36, 2, 37 },
            { 216, 26, 4, 43, 1, 44 },
        };
        int[][] alignTable = {
            null, {}, { 6, 18 }, { 6, 22 }, { 6, 26 }, { 6, 30 }, { 6, 34 },
            { 6, 22, 38 }, { 6, 24, 42 }, { 6, 26, 46 }, { 6, 28, 50 }
        };
        int[] spec = specTable[v];
        int totalCodewords = spec[0] + (spec[2] + spec[4]) * spec[1];

        // Mark function modules independently
        boolean[][] fn = new boolean[s][s];
        for (int i = 0; i < s; i++) { fn[6][i] = true; fn[i][6] = true; }
        for (int y = 0; y < 9; y++) for (int x = 0; x < 9; x++) fn[y][x] = true;
        for (int y = 0; y < 9; y++) for (int x = s - 8; x < s; x++) fn[y][x] = true;
        for (int y = s - 8; y < s; y++) for (int x = 0; x < 9; x++) fn[y][x] = true;
        int[] centers = alignTable[v];
        for (int cy : centers) {
            for (int cx : centers) {
                if ((cx == 6 && cy == 6) || (cx == 6 && cy == centers[centers.length - 1])
                        || (cy == 6 && cx == centers[centers.length - 1])) continue;
                for (int dy = -2; dy <= 2; dy++) for (int dx = -2; dx <= 2; dx++) fn[cy + dy][cx + dx] = true;
            }
        }
        if (v >= 7) {
            for (int i = 0; i < 6; i++) {
                for (int j = 0; j < 3; j++) {
                    fn[i][s - 11 + j] = true;
                    fn[s - 11 + j][i] = true;
                }
            }
        }

        // Read format bits from Copy 1 and recover mask
        int fmt = 0;
        for (int i = 0; i <= 5; i++) if (m.isDark(8, i)) fmt |= (1 << i);
        if (m.isDark(8, 7)) fmt |= (1 << 6);
        if (m.isDark(8, 8)) fmt |= (1 << 7);
        if (m.isDark(7, 8)) fmt |= (1 << 8);
        for (int i = 9; i < 15; i++) if (m.isDark(14 - i, 8)) fmt |= (1 << i);
        int unmaskedFmt = fmt ^ 0x5412;
        int ecLevelBits = (unmaskedFmt >>> 13) & 0x03;
        assertEquals("Expected ECC Level M (00)", 0, ecLevelBits);
        int mask = (unmaskedFmt >>> 10) & 0x07;
        assertEquals(m.mask, mask);

        // Extract zig-zag bitstream and unmask
        byte[] raw = new byte[totalCodewords];
        int bitPos = 0;
        boolean up = true;
        for (int right = s - 1; right >= 1; right -= 2) {
            if (right == 6) right = 5;
            for (int step = 0; step < s; step++) {
                int y = up ? (s - 1 - step) : step;
                for (int j = 0; j < 2; j++) {
                    int x = right - j;
                    if (!fn[y][x] && bitPos < totalCodewords * 8) {
                        boolean dark = m.isDark(x, y);
                        boolean inv;
                        switch (mask) {
                            case 0: inv = ((x + y) % 2) == 0; break;
                            case 1: inv = (y % 2) == 0; break;
                            case 2: inv = (x % 3) == 0; break;
                            case 3: inv = ((x + y) % 3) == 0; break;
                            case 4: inv = (((y / 2) + (x / 3)) % 2) == 0; break;
                            case 5: inv = ((x * y) % 2 + (x * y) % 3) == 0; break;
                            case 6: inv = ((((x * y) % 2) + ((x * y) % 3)) % 2) == 0; break;
                            case 7: inv = ((((x + y) % 2) + ((x * y) % 3)) % 2) == 0; break;
                            default: inv = false; break;
                        }
                        if (inv) dark = !dark;
                        if (dark) {
                            raw[bitPos >>> 3] |= (byte) (1 << (7 - (bitPos & 7)));
                        }
                        bitPos++;
                    }
                }
            }
            up = !up;
        }
        assertEquals(totalCodewords * 8, bitPos);

        // De-interleave data & EC blocks and verify GF(256) RS syndrome == 0 on EVERY block
        int ecLen = spec[1];
        int g1 = spec[2], g1Data = spec[3], g2 = spec[4], g2Data = spec[5];
        int blocks = g1 + g2;
        byte[][] dBlocks = new byte[blocks][];
        byte[][] eBlocks = new byte[blocks][];
        for (int b = 0; b < blocks; b++) {
            dBlocks[b] = new byte[b < g1 ? g1Data : g2Data];
            eBlocks[b] = new byte[ecLen];
        }
        int rPos = 0;
        int maxData = Math.max(g1Data, g2Data);
        for (int col = 0; col < maxData; col++) {
            for (int b = 0; b < blocks; b++) {
                if (col < dBlocks[b].length) dBlocks[b][col] = raw[rPos++];
            }
        }
        for (int col = 0; col < ecLen; col++) {
            for (int b = 0; b < blocks; b++) {
                eBlocks[b][col] = raw[rPos++];
            }
        }
        assertEquals(totalCodewords, rPos);

        byte[] data = new byte[spec[0]];
        int dPos = 0;
        for (int b = 0; b < blocks; b++) {
            assertTrue("RS syndrome failed for V" + v + " block " + b,
                ZaloQrMatrixEncoder.verifyReedSolomonSyndrome(dBlocks[b], eBlocks[b]));
            System.arraycopy(dBlocks[b], 0, data, dPos, dBlocks[b].length);
            dPos += dBlocks[b].length;
        }

        // Parse Byte mode (0100) + character count + payload bytes
        int mode = (data[0] >>> 4) & 0x0F;
        assertEquals("Expected Byte mode 0100", 0x04, mode);
        int countBits = v <= 9 ? 8 : 16;
        int curBit = 4;
        int byteCount = 0;
        for (int i = 0; i < countBits; i++) {
            int bit = (data[curBit >>> 3] >>> (7 - (curBit & 7))) & 1;
            byteCount = (byteCount << 1) | bit;
            curBit++;
        }
        byte[] decoded = new byte[byteCount];
        for (int i = 0; i < byteCount; i++) {
            int val = 0;
            for (int bitIdx = 0; bitIdx < 8; bitIdx++) {
                int bit = (data[curBit >>> 3] >>> (7 - (curBit & 7))) & 1;
                val = (val << 1) | bit;
                curBit++;
            }
            decoded[i] = (byte) val;
        }
        return new String(decoded, StandardCharsets.UTF_8);
    }

    private static void assertFormatBitsMatchBothCopies(ZaloQrMatrixEncoder.QrMatrix m) {
        int s = m.size;
        int expected = ZaloQrMatrixEncoder.computeFormatBitsLevelM(m.mask);
        int copy1 = 0;
        for (int i = 0; i <= 5; i++) if (m.isDark(8, i)) copy1 |= (1 << i);
        if (m.isDark(8, 7)) copy1 |= (1 << 6);
        if (m.isDark(8, 8)) copy1 |= (1 << 7);
        if (m.isDark(7, 8)) copy1 |= (1 << 8);
        for (int i = 9; i < 15; i++) if (m.isDark(14 - i, 8)) copy1 |= (1 << i);
        assertEquals("Format copy 1 mismatch", expected, copy1);

        int copy2 = 0;
        for (int i = 0; i < 8; i++) if (m.isDark(s - 1 - i, 8)) copy2 |= (1 << i);
        for (int i = 8; i < 15; i++) if (m.isDark(8, s - 15 + i)) copy2 |= (1 << i);
        assertEquals("Format copy 2 mismatch", expected, copy2);
    }

    private static void assertVersionBitsMatchBothCopies(ZaloQrMatrixEncoder.QrMatrix m) {
        int s = m.size;
        int expected = ZaloQrMatrixEncoder.computeVersionBits(m.version);
        int topRight = 0;
        int bottomLeft = 0;
        for (int i = 0; i < 18; i++) {
            int a = s - 11 + (i % 3);
            int b = i / 3;
            if (m.isDark(a, b)) topRight |= (1 << i);
            if (m.isDark(b, a)) bottomLeft |= (1 << i);
        }
        assertEquals("Top-right version bits mismatch", expected, topRight);
        assertEquals("Bottom-left version bits mismatch", expected, bottomLeft);
    }

    @Test
    public void bankAccountDefaultsExcludedFromBackupWhileCalcPrefIsPortable() {
        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.INLINE_CHAT_CALC));
        assertFalse("Personal default bank must stay device-local",
            SettingsBackup.isBackupableKey(ZaxorPrefs.VIETQR_DEFAULT_BANK));
        assertFalse("Personal default account must stay device-local",
            SettingsBackup.isBackupableKey(ZaxorPrefs.VIETQR_DEFAULT_ACCOUNT));
        assertEquals("1012 3456 78", ZaloVietQrCardRenderer.formatAccountGrouped("1012345678"));
    }

    private static void assertFinderPatternsIntact(ZaloQrMatrixEncoder.QrMatrix m) {
        int s = m.size;
        int[][] corners = { { 0, 0 }, { s - 7, 0 }, { 0, s - 7 } };
        for (int[] c : corners) {
            int ox = c[0], oy = c[1];
            for (int dy = 0; dy < 7; dy++) {
                for (int dx = 0; dx < 7; dx++) {
                    boolean border = dx == 0 || dx == 6 || dy == 0 || dy == 6;
                    boolean center = dx >= 2 && dx <= 4 && dy >= 2 && dy <= 4;
                    assertEquals("Finder mismatch at (" + (ox + dx) + "," + (oy + dy) + ")",
                        border || center, m.isDark(ox + dx, oy + dy));
                }
            }
        }
        // Fixed dark module at (8, size - 8)
        assertTrue("Dark module missing", m.isDark(8, s - 8));
    }
}
