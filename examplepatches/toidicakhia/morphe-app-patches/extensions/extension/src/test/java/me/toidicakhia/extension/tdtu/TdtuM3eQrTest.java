package me.toidicakhia.extension.tdtu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import me.toidicakhia.extension.tdtu.m3e.qr.M3eBarhopperDecoder;
import me.toidicakhia.extension.tdtu.m3e.qr.M3eBarhopperDecoder.DecodedCode;
import me.toidicakhia.extension.tdtu.m3e.qr.M3eQrActionRouter;
import me.toidicakhia.extension.tdtu.m3e.qr.M3eQrActionRouter.Kind;
import me.toidicakhia.extension.tdtu.m3e.qr.M3eQrActionRouter.ParsedQr;
import me.toidicakhia.extension.tdtu.m3e.screens.M3eScreenKit;

class TdtuM3eQrTest {

    // -------------------------------------------------------------------------
    // Protobuf test helpers
    // -------------------------------------------------------------------------

    private static void writeVarint(ByteArrayOutputStream out, long value) {
        long v = value;
        while (true) {
            if ((v & ~0x7FL) == 0L) {
                out.write((int) v);
                return;
            }
            out.write((int) ((v & 0x7FL) | 0x80L));
            v >>>= 7;
        }
    }

    private static void writeTag(ByteArrayOutputStream out, int fieldNumber, int wireType) {
        writeVarint(out, ((long) fieldNumber << 3) | (wireType & 0x7L));
    }

    private static void writeBytesField(ByteArrayOutputStream out, int fieldNumber, byte[] data) {
        writeTag(out, fieldNumber, 2);
        writeVarint(out, data.length);
        out.write(data, 0, data.length);
    }

    private static void writeStringField(ByteArrayOutputStream out, int fieldNumber, String value) {
        writeBytesField(out, fieldNumber, value.getBytes(StandardCharsets.UTF_8));
    }

    private static void writeVarintField(ByteArrayOutputStream out, int fieldNumber, long value) {
        writeTag(out, fieldNumber, 0);
        writeVarint(out, value);
    }

    private static byte[] buildBarcode(int format, String rawValue, String displayValue) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        if (format != 0) {
            writeVarintField(out, 1, format);
        }
        if (rawValue != null) {
            writeStringField(out, 2, rawValue);
        }
        if (displayValue != null) {
            writeStringField(out, 3, displayValue);
        }
        return out.toByteArray();
    }

    private static byte[] buildResponse(byte[]... barcodes) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (byte[] barcode : barcodes) {
            writeBytesField(out, 1, barcode);
        }
        return out.toByteArray();
    }

    // -------------------------------------------------------------------------
    // M3eBarhopperDecoder.parseBarhopperResponse tests
    // -------------------------------------------------------------------------

    @Test
    void parseBarhopperResponseDecodesMultiBarcodeProtobuf() {
        byte[] qr = buildBarcode(256, "https://student.tdtu.edu.vn/?c=123", "TDTU Portal");
        byte[] code128 = buildBarcode(1, "TDTU2026", "TDTU 2026");
        byte[] proto = buildResponse(qr, code128);

        List<DecodedCode> decoded = M3eBarhopperDecoder.parseBarhopperResponse(proto);
        assertEquals(2, decoded.size());

        assertEquals(256, decoded.get(0).format);
        assertEquals("https://student.tdtu.edu.vn/?c=123", decoded.get(0).rawValue);
        assertEquals("TDTU Portal", decoded.get(0).displayValue);

        assertEquals(1, decoded.get(1).format);
        assertEquals("TDTU2026", decoded.get(1).rawValue);
        assertEquals("TDTU 2026", decoded.get(1).displayValue);
    }

    @Test
    void parseBarhopperResponseHandlesRawDisplayFallbacksAndSkipsEmpty() {
        byte[] rawOnly = buildBarcode(256, "RAW_ONLY", null);
        byte[] displayOnly = buildBarcode(1, null, "DISPLAY_ONLY");
        byte[] bothEmpty = buildBarcode(256, "", "");
        byte[] proto = buildResponse(rawOnly, bothEmpty, displayOnly);

        List<DecodedCode> decoded = M3eBarhopperDecoder.parseBarhopperResponse(proto);
        assertEquals(2, decoded.size());

        assertEquals("RAW_ONLY", decoded.get(0).rawValue);
        assertEquals("RAW_ONLY", decoded.get(0).displayValue);

        assertEquals("DISPLAY_ONLY", decoded.get(1).rawValue);
        assertEquals("DISPLAY_ONLY", decoded.get(1).displayValue);
    }

    @Test
    void parseBarhopperResponseHandlesNullEmptyAndUtf8() {
        assertTrue(M3eBarhopperDecoder.parseBarhopperResponse(null).isEmpty());
        assertTrue(M3eBarhopperDecoder.parseBarhopperResponse(new byte[0]).isEmpty());

        byte[] utf8 = buildBarcode(256, "Điểm danh lớp Đại học Tôn Đức Thắng", null);
        List<DecodedCode> decoded = M3eBarhopperDecoder.parseBarhopperResponse(buildResponse(utf8));
        assertEquals(1, decoded.size());
        assertEquals("Điểm danh lớp Đại học Tôn Đức Thắng", decoded.get(0).rawValue);
    }

    @Test
    void barhopperFormatsBitmaskIncludesAllStandardFormats() {
        int expected = 1 | 2 | 4 | 8 | 16 | 32 | 64 | 128 | 256 | 512 | 1024 | 2048 | 4096;
        assertEquals(0x1FFF, expected);
        assertEquals(expected, M3eBarhopperDecoder.BARCODE_FORMATS_ALL);
    }

    @Test
    void buildClientOptionsProtoEncodesModelsAndScaledAnchorsMatchingHostSchema() {
        // Null/empty models fail safely
        assertTrue(M3eBarhopperDecoder.buildClientOptionsProto(null, new byte[]{1}, new byte[]{2}) == null);
        assertTrue(M3eBarhopperDecoder.buildClientOptionsProto(new byte[]{1}, new byte[0], new byte[]{2}) == null);
        assertTrue(M3eBarhopperDecoder.buildClientOptionsProto(new byte[]{1}, new byte[]{2}, null) == null);

        byte[] det = new byte[]{0x11, 0x22, 0x33};
        byte[] autoReg = new byte[]{0x44, 0x55};
        byte[] featExt = new byte[]{0x66, 0x77, (byte) 0x88, (byte) 0x99};
        byte[] proto = M3eBarhopperDecoder.buildClientOptionsProto(det, autoReg, featExt);
        assertNotNull(proto);

        java.util.Map<Integer, java.util.List<byte[]>> rootFields = readProtoLenFields(proto);
        assertEquals(1, rootFields.get(1).size()); // LF3/i detection config
        assertEquals(1, rootFields.get(2).size()); // LF3/c oned config

        // Detection config: field 2 = SSD bytes, field 6 = anchor config
        java.util.Map<Integer, java.util.List<byte[]>> detFields = readProtoLenFields(rootFields.get(1).get(0));
        assertTrue(java.util.Arrays.equals(det, detFields.get(2).get(0)));
        assertEquals(1, detFields.get(6).size());

        // 1D config: field 2 = feature extractor, field 4 = auto regressor (verified in LQ4/a.e)
        java.util.Map<Integer, java.util.List<byte[]>> onedFields = readProtoLenFields(rootFields.get(2).get(0));
        assertTrue(java.util.Arrays.equals(featExt, onedFields.get(2).get(0)));
        assertTrue(java.util.Arrays.equals(autoReg, onedFields.get(4).get(0)));

        // Anchor config: 6 layers with strides 16..512 and counts 5,7,7,7,5,5
        java.util.Map<Integer, java.util.List<byte[]>> anchorCfg = readProtoLenFields(detFields.get(6).get(0));
        java.util.List<byte[]> layers = anchorCfg.get(1);
        assertEquals(6, layers.size());
        int[] expectedCounts = {5, 7, 7, 7, 5, 5};
        int[] expectedStrides = {16, 32, 64, 128, 256, 512};
        for (int i = 0; i < 6; i++) {
            java.util.List<Integer> f3 = new java.util.ArrayList<>();
            java.util.List<Integer> f4 = new java.util.ArrayList<>();
            java.util.List<Float> f1 = new java.util.ArrayList<>();
            java.util.List<Float> f2 = new java.util.ArrayList<>();
            byte[] lb = layers.get(i);
            int p = 0;
            while (p < lb.length) {
                long[] tr = readTestVarint(lb, p);
                p = (int) tr[1];
                int fn = (int) (tr[0] >>> 3);
                int wt = (int) (tr[0] & 7);
                if (wt == 0) {
                    long[] vr = readTestVarint(lb, p);
                    p = (int) vr[1];
                    if (fn == 3) f3.add((int) vr[0]);
                    if (fn == 4) f4.add((int) vr[0]);
                } else if (wt == 5) {
                    int bits = (lb[p] & 0xFF) | ((lb[p + 1] & 0xFF) << 8)
                            | ((lb[p + 2] & 0xFF) << 16) | ((lb[p + 3] & 0xFF) << 24);
                    p += 4;
                    float fv = Float.intBitsToFloat(bits);
                    if (fn == 1) f1.add(fv);
                    if (fn == 2) f2.add(fv);
                } else {
                    throw new AssertionError("Unexpected wire type " + wt);
                }
            }
            assertEquals(1, f3.size());
            assertEquals(1, f4.size());
            assertEquals(expectedStrides[i], f3.get(0));
            assertEquals(expectedStrides[i], f4.get(0));
            assertEquals(expectedCounts[i], f1.size());
            assertEquals(expectedCounts[i], f2.size());
            if (i == 0) {
                // Layer 0 anchor 0: (0.075, 1.0) * 320.0 = 24.0
                assertEquals(24.0f, f1.get(0), 0.001f);
                assertEquals(24.0f, f2.get(0), 0.001f);
                // Layer 0 anchor 3: (0.2, 2.0) * 320.0 = 64.0, aspect sqrt(2)
                assertEquals(64.0f / (float) Math.sqrt(2.0), f1.get(3), 0.001f);
                assertEquals(64.0f * (float) Math.sqrt(2.0), f2.get(3), 0.001f);
            }
        }
    }

    private static long[] readTestVarint(byte[] buf, int pos) {
        long res = 0L;
        int shift = 0;
        while (true) {
            int b = buf[pos++] & 0xFF;
            res |= (long) (b & 0x7F) << shift;
            if ((b & 0x80) == 0) return new long[]{res, pos};
            shift += 7;
        }
    }

    private static java.util.Map<Integer, java.util.List<byte[]>> readProtoLenFields(byte[] buf) {
        java.util.Map<Integer, java.util.List<byte[]>> map = new java.util.HashMap<>();
        int p = 0;
        while (p < buf.length) {
            long[] tr = readTestVarint(buf, p);
            p = (int) tr[1];
            int fn = (int) (tr[0] >>> 3);
            int wt = (int) (tr[0] & 7);
            assertEquals(2, wt, "Expected len-delim field " + fn);
            long[] lr = readTestVarint(buf, p);
            p = (int) lr[1];
            int len = (int) lr[0];
            byte[] slice = java.util.Arrays.copyOfRange(buf, p, p + len);
            p += len;
            map.computeIfAbsent(fn, k -> new java.util.ArrayList<>()).add(slice);
        }
        return map;
    }

    @Test
    void parseBarhopperResponseRejectsTruncatedAndCorruptVarints() {
        // Truncated outer length-delimited payload
        byte[] truncatedPayload = new byte[]{0x0A, 0x10, 0x08, (byte) 0x80, 0x02};
        assertTrue(M3eBarhopperDecoder.parseBarhopperResponse(truncatedPayload).isEmpty());

        // Truncated varint (continuation bit set at EOF)
        byte[] truncatedVarint = new byte[]{0x0A, 0x02, 0x08, (byte) 0x80};
        assertTrue(M3eBarhopperDecoder.parseBarhopperResponse(truncatedVarint).isEmpty());

        // Corrupt >10-byte varint tag (11 bytes with 0x80)
        byte[] overlongTag = new byte[11];
        for (int i = 0; i < overlongTag.length; i++) {
            overlongTag[i] = (byte) 0x80;
        }
        assertTrue(M3eBarhopperDecoder.parseBarhopperResponse(overlongTag).isEmpty());

        // Corrupt 10th-byte varint overflow (bit 1 set on 10th byte => > uint64 max)
        byte[] overflowVarint = new byte[]{
                0x0A,
                (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF,
                (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, 0x02
        };
        assertTrue(M3eBarhopperDecoder.parseBarhopperResponse(overflowVarint).isEmpty());
    }

    @Test
    void parseBarhopperResponseRejectsNegativeAndOverflowLengths() {
        // 10-byte varint encoding -1L (0xFFFFFFFFFFFFFFFF) as length
        ByteArrayOutputStream negLen = new ByteArrayOutputStream();
        writeTag(negLen, 1, 2);
        writeVarint(negLen, -1L);
        assertTrue(M3eBarhopperDecoder.parseBarhopperResponse(negLen.toByteArray()).isEmpty());

        // Length > Integer.MAX_VALUE
        ByteArrayOutputStream hugeLen = new ByteArrayOutputStream();
        writeTag(hugeLen, 1, 2);
        writeVarint(hugeLen, (long) Integer.MAX_VALUE + 100L);
        assertTrue(M3eBarhopperDecoder.parseBarhopperResponse(hugeLen.toByteArray()).isEmpty());

        // Length > remaining bytes
        ByteArrayOutputStream overBuf = new ByteArrayOutputStream();
        writeTag(overBuf, 1, 2);
        writeVarint(overBuf, 500L);
        overBuf.write(1);
        overBuf.write(2);
        assertTrue(M3eBarhopperDecoder.parseBarhopperResponse(overBuf.toByteArray()).isEmpty());
    }

    @Test
    void parseBarhopperResponseSkipsValidUnknownWireTypesAndBailsOnInvalidOnes() {
        // Build outer message containing unknown wire types 0, 1, 2, 5 before & inside barcode.
        ByteArrayOutputStream barcode = new ByteArrayOutputStream();
        writeVarintField(barcode, 10, 42L);                  // wire 0 unknown
        writeTag(barcode, 11, 1);                            // wire 1 (64-bit) unknown
        barcode.write(new byte[8], 0, 8);
        writeStringField(barcode, 12, "extra-field");        // wire 2 unknown
        writeTag(barcode, 13, 5);                            // wire 5 (32-bit) unknown
        barcode.write(new byte[4], 0, 4);
        writeVarintField(barcode, 1, 256);
        writeStringField(barcode, 2, "OK_QR");

        ByteArrayOutputStream outer = new ByteArrayOutputStream();
        writeVarintField(outer, 2, 999L);                    // wire 0 unknown
        writeTag(outer, 3, 1);                               // wire 1 unknown
        outer.write(new byte[]{1, 2, 3, 4, 5, 6, 7, 8}, 0, 8);
        writeStringField(outer, 4, "skip-me");               // wire 2 unknown
        writeTag(outer, 5, 5);                               // wire 5 unknown
        outer.write(new byte[]{9, 10, 11, 12}, 0, 4);
        writeBytesField(outer, 1, barcode.toByteArray());

        List<DecodedCode> decoded = M3eBarhopperDecoder.parseBarhopperResponse(outer.toByteArray());
        assertEquals(1, decoded.size());
        assertEquals(256, decoded.get(0).format);
        assertEquals("OK_QR", decoded.get(0).rawValue);
        assertEquals("OK_QR", decoded.get(0).displayValue);

        // Invalid wire types 3, 4, 6, 7 must safely bail and return empty list.
        int[] invalidWireTypes = {3, 4, 6, 7};
        for (int wt : invalidWireTypes) {
            ByteArrayOutputStream bad = new ByteArrayOutputStream();
            writeTag(bad, 2, wt);
            writeBytesField(bad, 1, buildBarcode(256, "SHOULD_NOT_PARSE", null));
            List<DecodedCode> res = M3eBarhopperDecoder.parseBarhopperResponse(bad.toByteArray());
            assertNotNull(res);
            assertTrue(res.isEmpty(), "Expected empty result for invalid wire type " + wt);
        }
    }

    // -------------------------------------------------------------------------
    // M3eQrActionRouter.classify tests
    // -------------------------------------------------------------------------

    @Test
    void classifyRecognizesTdtuPortalUrlsAndExtractsCode() {
        ParsedQr plainPortal = M3eQrActionRouter.classify("https://student.tdtu.edu.vn/");
        assertEquals(Kind.TDTU_PORTAL_URL, plainPortal.kind);
        assertEquals("", plainPortal.codeOrToken);

        ParsedQr apex = M3eQrActionRouter.classify("https://tdtu.edu.vn/tin-tuc");
        assertEquals(Kind.TDTU_PORTAL_URL, apex.kind);

        ParsedQr withShortCode = M3eQrActionRouter.classify(
                "https://attendance.tdtu.edu.vn/checkin?c=123");
        assertEquals(Kind.TDTU_PORTAL_URL, withShortCode.kind);
        assertEquals("123", withShortCode.codeOrToken);

        ParsedQr withLongCode = M3eQrActionRouter.classify(
                "https://attendance.tdtu.edu.vn/checkin?c=ignored&code=ABC%20456");
        assertEquals(Kind.TDTU_PORTAL_URL, withLongCode.kind);
        assertEquals("ABC 456", withLongCode.codeOrToken);
    }

    @Test
    void classifyParsesWebLoginJsonWithEscapesAndCaseInsensitiveKeys() {
        String json = "{\"ThietBi\":\"Chrome \\\"Windows\\\"\",\"DiaDiem\":\"TP.HCM\\u0020Q7\","
                + "\"ThoiGian\":\"13:40\",\"Token\":\"abc123\",\"meta\":{\"nested\":true}}";
        ParsedQr parsed = M3eQrActionRouter.classify(json);

        assertEquals(Kind.TDTU_WEB_LOGIN, parsed.kind);
        assertEquals("Chrome \"Windows\"", parsed.device);
        assertEquals("TP.HCM Q7", parsed.location);
        assertEquals("13:40", parsed.time);
        assertEquals("abc123", parsed.codeOrToken);
        assertFalse(parsed.primaryText.isEmpty());

        String enJson = "{\"device\":\"Edge\",\"location\":\"Campus\",\"time\":\"09:00\",\"code\":\"XYZ\"}";
        ParsedQr enParsed = M3eQrActionRouter.classify(enJson);
        assertEquals(Kind.TDTU_WEB_LOGIN, enParsed.kind);
        assertEquals("Edge", enParsed.device);
        assertEquals("Campus", enParsed.location);
        assertEquals("09:00", enParsed.time);
        assertEquals("XYZ", enParsed.codeOrToken);

        // Unrelated, metadata-only, or malformed JSON falls back to PLAIN_TEXT
        assertEquals(Kind.PLAIN_TEXT, M3eQrActionRouter.classify("{\"foo\":\"bar\"}").kind);
        assertEquals(Kind.PLAIN_TEXT, M3eQrActionRouter.classify("{\"time\":\"12:00\"}").kind);
        assertEquals(Kind.PLAIN_TEXT, M3eQrActionRouter.classify("{\"location\":\"Lobby\"}").kind);
        assertEquals(Kind.PLAIN_TEXT, M3eQrActionRouter.classify("{\"device\":\"iPhone\"}").kind);
        assertEquals(Kind.PLAIN_TEXT, M3eQrActionRouter.classify("{\"ThietBi\":\"broken").kind);

        // JSON with Token/code/action still classifies as TDTU_WEB_LOGIN
        ParsedQr minimalLogin = M3eQrActionRouter.classify("{\"Token\":\"abc\",\"ThietBi\":\"Chrome\"}");
        assertEquals(Kind.TDTU_WEB_LOGIN, minimalLogin.kind);
        assertEquals("abc", minimalLogin.codeOrToken);
        assertEquals("Chrome", minimalLogin.device);
    }

    @Test
    void packYuvPlanesToNv21HandlesPlanarI420AndSemiPlanarWithRowPadding() {
        // 4x4 frame: Y=16 bytes, UV=8 bytes (V,U interleaved for 2x2 chroma) -> total 24 bytes
        int w = 4;
        int h = 4;

        // Planar I420 (pixelStride=1) with row padding: yRowStride=6, uRowStride=4, vRowStride=4
        byte[] yPadded = {
                1, 2, 3, 4, (byte) 0xAA, (byte) 0xAA,
                5, 6, 7, 8, (byte) 0xAA, (byte) 0xAA,
                9, 10, 11, 12, (byte) 0xAA, (byte) 0xAA,
                13, 14, 15, 16, (byte) 0xAA, (byte) 0xAA
        };
        byte[] uPlanar = {
                21, 22, (byte) 0xBB, (byte) 0xBB,
                23, 24, (byte) 0xBB, (byte) 0xBB
        };
        byte[] vPlanar = {
                31, 32, (byte) 0xCC, (byte) 0xCC,
                33, 34, (byte) 0xCC, (byte) 0xCC
        };
        byte[] expected = {
                1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16,
                31, 21, 32, 22,
                33, 23, 34, 24
        };
        byte[] packedI420 = M3eBarhopperDecoder.packYuvPlanesToNv21(
                yPadded, 6, 1,
                uPlanar, 4, 1,
                vPlanar, 4, 1,
                w, h
        );
        assertNotNull(packedI420);
        assertTrue(java.util.Arrays.equals(expected, packedI420), "Planar I420 packing mismatch");

        // Semi-planar NV12 (U,V,U,V with pixelStride=2) with row padding: uvRowStride=6
        byte[] uvInterleaved = {
                21, 31, 22, 32, (byte) 0xDD, (byte) 0xDD,
                23, 33, 24, 34, (byte) 0xDD, (byte) 0xDD
        };
        byte[] uSemi = uvInterleaved;
        byte[] vSemi = java.util.Arrays.copyOfRange(uvInterleaved, 1, uvInterleaved.length);
        byte[] packedNv12 = M3eBarhopperDecoder.packYuvPlanesToNv21(
                yPadded, 6, 1,
                uSemi, 6, 2,
                vSemi, 6, 2,
                w, h
        );
        assertNotNull(packedNv12);
        assertTrue(java.util.Arrays.equals(expected, packedNv12), "Semi-planar NV12 packing mismatch");

        // Semi-planar NV21 (V,U,V,U with pixelStride=2) with row padding: uvRowStride=6
        byte[] vuInterleaved = {
                31, 21, 32, 22, (byte) 0xEE, (byte) 0xEE,
                33, 23, 34, 24, (byte) 0xEE, (byte) 0xEE
        };
        byte[] vSemi21 = vuInterleaved;
        byte[] uSemi21 = java.util.Arrays.copyOfRange(vuInterleaved, 1, vuInterleaved.length);
        byte[] packedNv21 = M3eBarhopperDecoder.packYuvPlanesToNv21(
                yPadded, 6, 1,
                uSemi21, 6, 2,
                vSemi21, 6, 2,
                w, h
        );
        assertNotNull(packedNv21);
        assertTrue(java.util.Arrays.equals(expected, packedNv21), "Semi-planar NV21 packing mismatch");

        // Invalid dimensions, strides, or truncated buffers return null safely
        assertTrue(M3eBarhopperDecoder.packYuvPlanesToNv21(null, 4, 1, uPlanar, 4, 1, vPlanar, 4, 1, w, h) == null);
        assertTrue(M3eBarhopperDecoder.packYuvPlanesToNv21(yPadded, 0, 1, uPlanar, 4, 1, vPlanar, 4, 1, w, h) == null);
        assertTrue(M3eBarhopperDecoder.packYuvPlanesToNv21(new byte[4], 4, 1, uPlanar, 4, 1, vPlanar, 4, 1, w, h) == null);
    }

    @Test
    void classifyHandlesAttendancePinExternalUrlAndPlainText() {
        ParsedQr pin = M3eQrActionRouter.classify("TDTU2026");
        assertEquals(Kind.ATTENDANCE_CODE, pin.kind);
        assertEquals("TDTU2026", pin.codeOrToken);

        assertEquals(Kind.ATTENDANCE_CODE, M3eQrActionRouter.classify("A_1-").kind);
        assertEquals(Kind.PLAIN_TEXT, M3eQrActionRouter.classify("abc").kind);
        assertEquals(Kind.PLAIN_TEXT, M3eQrActionRouter.classify("12345678901234567").kind);

        ParsedQr ext = M3eQrActionRouter.classify("https://example.com/info");
        assertEquals(Kind.EXTERNAL_HTTP_URL, ext.kind);
        assertEquals("https://example.com/info", ext.rawValue);
    }

    @Test
    void classifyBlocksUnsafeSchemesAndLookalikeDomains() {
        String[] unsafe = {
                "javascript:alert(1)",
                "JavaScript:alert(1)",
                "file:///etc/passwd",
                "intent://scan/#Intent;end",
                "content://media/external/images/1",
                "data:text/html,<script>alert(1)</script>",
                "vbscript:msgbox(1)"
        };
        for (String payload : unsafe) {
            ParsedQr parsed = M3eQrActionRouter.classify(payload);
            assertEquals(Kind.PLAIN_TEXT, parsed.kind, "Unsafe payload must be PLAIN_TEXT: " + payload);
        }

        // Lookalike / phishing / non-HTTPS domains MUST NOT be trusted as TDTU_PORTAL_URL
        String[] untrusted = {
                "https://evil-tdtu.edu.vn/phish",
                "https://tdtu.edu.vn.evil.com/login",
                "http://student.tdtu.edu.vn/",
                "https://user:pass@student.tdtu.edu.vn/"
        };
        for (String url : untrusted) {
            ParsedQr parsed = M3eQrActionRouter.classify(url);
            assertNotEquals(Kind.TDTU_PORTAL_URL, parsed.kind, "Must not trust as TDTU portal: " + url);
        }
        assertEquals(
                Kind.EXTERNAL_HTTP_URL,
                M3eQrActionRouter.classify("https://evil-tdtu.edu.vn/phish").kind
        );
    }

    @Test
    void classifyHandlesBlankNullAndOver4096Truncation() {
        ParsedQr nullRes = M3eQrActionRouter.classify(null);
        assertEquals(Kind.PLAIN_TEXT, nullRes.kind);
        assertEquals("", nullRes.rawValue);

        ParsedQr blankRes = M3eQrActionRouter.classify("   \n\t  ");
        assertEquals(Kind.PLAIN_TEXT, blankRes.kind);
        assertEquals("", blankRes.rawValue);

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            sb.append('x');
        }
        ParsedQr truncated = M3eQrActionRouter.classify(sb.toString());
        assertEquals(Kind.PLAIN_TEXT, truncated.kind);
        assertEquals(M3eQrActionRouter.MAX_PAYLOAD_LENGTH, truncated.rawValue.length());
        assertEquals(M3eQrActionRouter.MAX_PAYLOAD_LENGTH, truncated.primaryText.length());
    }

    @Test
    void classifyRejectsConcatenatedAndMalformedCommaJson() {
        assertEquals(Kind.PLAIN_TEXT,
                M3eQrActionRouter.classify("{\"token\":\"abc\"}{\"x\":\"y\"}").kind);
        assertEquals(Kind.PLAIN_TEXT,
                M3eQrActionRouter.classify("{\"token\":\"abc\"} trailing").kind);
        assertEquals(Kind.PLAIN_TEXT,
                M3eQrActionRouter.classify("{\"token\":\"abc\" \"device\":\"Chrome\"}").kind);
        assertEquals(Kind.PLAIN_TEXT,
                M3eQrActionRouter.classify("{\"token\":\"abc\",,\"device\":\"Chrome\"}").kind);
        assertEquals(Kind.PLAIN_TEXT,
                M3eQrActionRouter.classify("{,\"token\":\"abc\"}").kind);
        assertEquals(Kind.PLAIN_TEXT,
                M3eQrActionRouter.classify("{\"token\":\"abc\",}").kind);
        assertEquals(Kind.TDTU_WEB_LOGIN,
                M3eQrActionRouter.classify("{\"token\":\"abc\",\"device\":\"Chrome\"}").kind);
    }

    @Test
    void classifyReturnsPlainTextForOver4096Urls() {
        StringBuilder portalUrl = new StringBuilder("https://student.tdtu.edu.vn/checkin?p=");
        while (portalUrl.length() <= M3eQrActionRouter.MAX_PAYLOAD_LENGTH) {
            portalUrl.append('a');
        }
        ParsedQr portalRes = M3eQrActionRouter.classify(portalUrl.toString());
        assertEquals(Kind.PLAIN_TEXT, portalRes.kind);
        assertEquals(M3eQrActionRouter.MAX_PAYLOAD_LENGTH, portalRes.rawValue.length());

        StringBuilder extUrl = new StringBuilder("https://example.com/");
        while (extUrl.length() <= M3eQrActionRouter.MAX_PAYLOAD_LENGTH) {
            extUrl.append('b');
        }
        ParsedQr extRes = M3eQrActionRouter.classify(extUrl.toString());
        assertEquals(Kind.PLAIN_TEXT, extRes.kind);
        assertEquals(M3eQrActionRouter.MAX_PAYLOAD_LENGTH, extRes.rawValue.length());
    }

    @Test
    void isSafeHttpUrlRejectsUserinfo() {
        assertFalse(M3eScreenKit.isSafeHttpUrl("https://user:pass@example.com/"));
        assertFalse(M3eScreenKit.isSafeHttpUrl("https://user@student.tdtu.edu.vn/"));
        assertFalse(M3eScreenKit.isSafeHttpUrl("http://admin:1234@example.com/path"));
        assertTrue(M3eScreenKit.isSafeHttpUrl("https://example.com/ok"));
    }
}
