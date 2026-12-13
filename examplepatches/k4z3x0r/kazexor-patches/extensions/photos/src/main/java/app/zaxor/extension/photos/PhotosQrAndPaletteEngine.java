/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosQrAndPaletteEngine.java
// Java / Android API 26+ / Pure-Java Offline QR + VietQR EMVCo + Phishing Decoder & Median-Cut 6-Color Palette Studio

package app.zaxor.extension.photos;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 100% clean-room offline QR / VietQR / Phishing decoder and Median-Cut color palette extractor
 * (zero ML Kit, zero ZXing, zero network calls):
 * <ul>
 *   <li><b>#6 Offline QR / VietQR EMVCo &amp; Phishing Decoder:</b> Integral-image adaptive
 *       binarizer, {@code 1:1:3:1:1} finder pattern detector, 3-point affine / 4-point homography
 *       grid sampler (Versions 1–10), BCH(15,5) format decoding, GF(256) Reed-Solomon
 *       (Berlekamp-Massey + Chien + Forney) error correction, ISO/IEC 18004 Numeric / Alphanumeric
 *       / Byte / ECI bit-stream decoding, full EMVCo TLV + CRC-16/CCITT-FALSE VietQR parser with
 *       45+ Vietnamese Bank BIN mappings, Wi-Fi credential parser, and URL phishing audit.</li>
 *   <li><b>#8 Offline 6-Color Median-Cut Palette &amp; Card Exporter:</b> 3D RGB Median-Cut
 *       quantization producing 6 dominant {@code #RRGGBB} swatches with dominance percentages,
 *       1-tap HEX copy, and EXIF-free editorial Palette Card export.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class PhotosQrAndPaletteEngine {

    private static final int MAX_DECODE_SIDE = 960;

    // -------------------------------------------------------------------------
    // Public data models
    // -------------------------------------------------------------------------

    public static final class VietQrInfo {
        public final boolean validCrc;
        public final String bankBin;
        public final String bankName;
        public final String accountNumber;
        public final String amountVnd;
        public final String transferMemo;
        public final String merchantName;
        public final String merchantCity;

        public VietQrInfo(boolean validCrc, String bankBin, String bankName, String accountNumber,
                String amountVnd, String transferMemo, String merchantName, String merchantCity) {
            this.validCrc = validCrc;
            this.bankBin = bankBin != null ? bankBin : "";
            this.bankName = bankName != null ? bankName : "";
            this.accountNumber = accountNumber != null ? accountNumber : "";
            this.amountVnd = amountVnd != null ? amountVnd : "";
            this.transferMemo = transferMemo != null ? transferMemo : "";
            this.merchantName = merchantName != null ? merchantName : "";
            this.merchantCity = merchantCity != null ? merchantCity : "";
        }
    }

    public static final class WifiQrInfo {
        public final String ssid;
        public final String password;
        public final String security;
        public final boolean hidden;

        public WifiQrInfo(String ssid, String password, String security, boolean hidden) {
            this.ssid = ssid != null ? ssid : "";
            this.password = password != null ? password : "";
            this.security = security != null ? security : "WPA";
            this.hidden = hidden;
        }
    }

    public static final class QrAnalysis {
        public final String rawPayload;
        public final String kind; // "VIETQR", "WIFI", "URL", "TEXT"
        public final VietQrInfo vietQr;
        public final WifiQrInfo wifi;
        public final List<String> phishingWarnings;

        public QrAnalysis(String rawPayload, String kind, VietQrInfo vietQr,
                WifiQrInfo wifi, List<String> phishingWarnings) {
            this.rawPayload = rawPayload != null ? rawPayload : "";
            this.kind = kind != null ? kind : "TEXT";
            this.vietQr = vietQr;
            this.wifi = wifi;
            this.phishingWarnings = phishingWarnings != null ? phishingWarnings : Collections.emptyList();
        }
    }

    public static final class PaletteSwatch {
        public final int rgb;
        public final String hex;
        public final float percent;
        public final boolean lightText;

        public PaletteSwatch(int rgb, float percent) {
            this.rgb = rgb | 0xFF000000;
            this.hex = String.format(Locale.US, "#%06X", rgb & 0xFFFFFF);
            this.percent = percent;
            int r = (rgb >> 16) & 0xFF;
            int g = (rgb >> 8) & 0xFF;
            int b = rgb & 0xFF;
            double luma = 0.299 * r + 0.587 * g + 0.114 * b;
            this.lightText = luma < 145.0;
        }
    }

    private PhotosQrAndPaletteEngine() {
    }

    // -------------------------------------------------------------------------
    // 45+ Vietnamese Bank BIN Directory (NAPAS 24/7 VietQR)
    // -------------------------------------------------------------------------

    private static final Map<String, String> VIETNAM_BANK_BINS = buildBankBins();

    private static Map<String, String> buildBankBins() {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("970436", "Vietcombank (VCB)");
        m.put("970407", "Techcombank (TCB)");
        m.put("970422", "MBBank (MB)");
        m.put("970418", "BIDV");
        m.put("970415", "VietinBank (CTG)");
        m.put("970405", "Agribank");
        m.put("970432", "VPBank");
        m.put("970416", "ACB");
        m.put("970423", "TPBank");
        m.put("970403", "Sacombank (STB)");
        m.put("970441", "VIB");
        m.put("970443", "SHB");
        m.put("970437", "HDBank");
        m.put("970448", "OCB");
        m.put("970426", "MSB (Maritime)");
        m.put("970440", "SeABank");
        m.put("970431", "Eximbank");
        m.put("970449", "LPBank (LienViet)");
        m.put("970428", "NamABank");
        m.put("970425", "ABBank");
        m.put("970409", "BacABank");
        m.put("970454", "BVBank (VietCapital)");
        m.put("970412", "PVcomBank");
        m.put("970419", "NCB");
        m.put("970452", "KienlongBank");
        m.put("970427", "VietABank");
        m.put("970438", "BaoVietBank");
        m.put("970430", "PGBank");
        m.put("970400", "SaigonBank");
        m.put("970433", "VietBank");
        m.put("970408", "GPBank");
        m.put("970444", "CBBank");
        m.put("970414", "OceanBank / MBV");
        m.put("970406", "DongABank / Vikki");
        m.put("970424", "Shinhan Bank VN");
        m.put("970457", "Woori Bank VN");
        m.put("458761", "HSBC Vietnam");
        m.put("970410", "Standard Chartered VN");
        m.put("970458", "UOB Vietnam");
        m.put("422589", "CIMB Vietnam");
        m.put("970439", "Public Bank VN");
        m.put("970434", "Indovina Bank");
        m.put("546034", "Cake by VPBank");
        m.put("546035", "Ubank by VPBank");
        m.put("963388", "Timo Digital Bank");
        m.put("971005", "Viettel Money");
        m.put("971011", "VNPT Money");
        return Collections.unmodifiableMap(m);
    }

    public static String lookupVietnamBankName(String bin) {
        if (bin == null) return "";
        String hit = VIETNAM_BANK_BINS.get(bin.trim());
        return hit != null ? hit : ("BIN " + bin.trim());
    }

    // -------------------------------------------------------------------------
    // EMVCo / VietQR TLV Parser + CRC-16/CCITT-FALSE + Wi-Fi + Phishing Audit
    // -------------------------------------------------------------------------

    /** Computes standard EMVCo CRC-16/CCITT-FALSE (poly 0x1021, init 0xFFFF). */
    public static int computeCrc16CcittFalse(byte[] bytes, int offset, int length) {
        int crc = 0xFFFF;
        if (bytes == null || offset < 0 || length <= 0 || offset + length > bytes.length) return crc;
        for (int i = offset; i < offset + length; i++) {
            crc ^= (bytes[i] & 0xFF) << 8;
            for (int bit = 0; bit < 8; bit++) {
                if ((crc & 0x8000) != 0) {
                    crc = ((crc << 1) ^ 0x1021) & 0xFFFF;
                } else {
                    crc = (crc << 1) & 0xFFFF;
                }
            }
        }
        return crc & 0xFFFF;
    }

    /** Parses a flat EMVCo Tag(2)+Len(2)+Val sequence into an ordered map. */
    public static Map<String, String> parseEmvTlv(String raw) {
        Map<String, String> out = new LinkedHashMap<>();
        if (raw == null || raw.length() < 4) return out;
        int pos = 0;
        int n = raw.length();
        while (pos + 4 <= n) {
            String tag = raw.substring(pos, pos + 2);
            String lenStr = raw.substring(pos + 2, pos + 4);
            if (!isTwoDigits(tag) || !isTwoDigits(lenStr)) break;
            int len = Integer.parseInt(lenStr);
            if (len < 0 || pos + 4 + len > n) break;
            String val = raw.substring(pos + 4, pos + 4 + len);
            out.put(tag, val);
            pos += 4 + len;
        }
        return out;
    }

    private static boolean isTwoDigits(String s) {
        return s.length() == 2
                && s.charAt(0) >= '0' && s.charAt(0) <= '9'
                && s.charAt(1) >= '0' && s.charAt(1) <= '9';
    }

    /** Parses a VietQR / EMVCo payload (returns null if not an EMVCo QR string). */
    public static VietQrInfo parseVietQr(String payload) {
        if (payload == null) return null;
        String s = payload.trim();
        if (!s.startsWith("000201") || s.length() < 24) return null;
        Map<String, String> root = parseEmvTlv(s);
        String tag38 = root.get("38");
        if (tag38 == null || tag38.isEmpty()) return null;

        boolean crcOk = false;
        int crcIdx = s.lastIndexOf("6304");
        if (crcIdx >= 0 && crcIdx + 8 == s.length()) {
            String expectedHex = s.substring(crcIdx + 4, crcIdx + 8).toUpperCase(Locale.US);
            byte[] prefixBytes = s.substring(0, crcIdx + 4).getBytes(StandardCharsets.UTF_8);
            String actualHex = String.format(Locale.US, "%04X",
                    computeCrc16CcittFalse(prefixBytes, 0, prefixBytes.length));
            crcOk = expectedHex.equals(actualHex);
        }

        Map<String, String> sub38 = parseEmvTlv(tag38);
        String guid = sub38.get("00");
        String beneficiaryRaw = sub38.get("01");
        if (guid == null || !guid.toUpperCase(Locale.US).contains("A000000727")) {
            if (beneficiaryRaw == null) return null;
        }

        String bin = "";
        String account = "";
        if (beneficiaryRaw != null && !beneficiaryRaw.isEmpty()) {
            Map<String, String> ben = parseEmvTlv(beneficiaryRaw);
            bin = ben.get("00") != null ? ben.get("00") : "";
            account = ben.get("01") != null ? ben.get("01") : "";
        }

        String amount = root.get("54") != null ? root.get("54") : "";
        String merchant = root.get("59") != null ? root.get("59") : "";
        String city = root.get("60") != null ? root.get("60") : "";
        String memo = "";
        String tag62 = root.get("62");
        if (tag62 != null && !tag62.isEmpty()) {
            Map<String, String> sub62 = parseEmvTlv(tag62);
            if (sub62.get("08") != null) memo = sub62.get("08");
            else if (sub62.get("01") != null) memo = sub62.get("01");
        }

        return new VietQrInfo(crcOk, bin, lookupVietnamBankName(bin), account, amount, memo, merchant, city);
    }

    public static WifiQrInfo parseWifiQr(String payload) {
        if (payload == null) return null;
        String s = payload.trim();
        if (!s.regionMatches(true, 0, "WIFI:", 0, 5)) return null;
        String body = s.substring(5);
        String ssid = "";
        String pass = "";
        String sec = "NOPASS";
        boolean hidden = false;
        for (String part : splitUnescaped(body, ';')) {
            if (part.startsWith("S:")) ssid = unescapeWifi(part.substring(2));
            else if (part.startsWith("P:")) pass = unescapeWifi(part.substring(2));
            else if (part.startsWith("T:")) sec = part.substring(2).trim().toUpperCase(Locale.US);
            else if (part.startsWith("H:")) hidden = "true".equalsIgnoreCase(part.substring(2).trim());
        }
        return new WifiQrInfo(ssid, pass, sec, hidden);
    }

    private static List<String> splitUnescaped(String s, char delim) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean esc = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (esc) {
                cur.append('\\').append(c);
                esc = false;
            } else if (c == '\\') {
                esc = true;
            } else if (c == delim) {
                if (cur.length() > 0) out.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
        }
        if (cur.length() > 0) out.add(cur.toString());
        return out;
    }

    private static String unescapeWifi(String s) {
        StringBuilder out = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                out.append(s.charAt(++i));
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    /** Audits a URL payload for common QR phishing / quishing red flags offline. */
    public static List<String> auditUrlPhishing(String payload) {
        List<String> warnings = new ArrayList<>();
        if (payload == null) return warnings;
        String s = payload.trim();
        String lower = s.toLowerCase(Locale.ROOT);
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) {
            return warnings;
        }
        if (lower.startsWith("http://")) {
            warnings.add("Unencrypted HTTP link (not HTTPS)");
        }
        int schemeEnd = lower.indexOf("://") + 3;
        int pathStart = s.indexOf('/', schemeEnd);
        String authority = pathStart >= 0 ? s.substring(schemeEnd, pathStart) : s.substring(schemeEnd);
        String path = pathStart >= 0 ? lower.substring(pathStart) : "";

        if (authority.contains("@")) {
            warnings.add("Contains '@' authority spoof — real host is after '@'");
        }
        String host = authority;
        int atIdx = host.lastIndexOf('@');
        if (atIdx >= 0) host = host.substring(atIdx + 1);
        int portIdx = host.indexOf(':');
        if (portIdx >= 0) host = host.substring(0, portIdx);
        String lowerHost = host.toLowerCase(Locale.ROOT);

        if (lowerHost.contains("xn--")) {
            warnings.add("Punycode/IDN homograph domain (" + lowerHost + ")");
        }
        if (lowerHost.matches("^\\d{1,3}(\\.\\d{1,3}){3}$")) {
            warnings.add("Raw IPv4 host instead of domain (" + lowerHost + ")");
        }
        if (path.endsWith(".apk") || path.endsWith(".exe") || path.endsWith(".scr") || path.endsWith(".bat")) {
            warnings.add("Direct executable / APK download path");
        }
        return warnings;
    }

    /** Classifies any decoded QR payload into VietQR, Wi-Fi, URL (+ phishing check), or Text. */
    public static QrAnalysis analyzePayload(String rawPayload) {
        if (rawPayload == null || rawPayload.trim().isEmpty()) return null;
        String s = rawPayload.trim();
        VietQrInfo viet = parseVietQr(s);
        if (viet != null) {
            List<String> warn = new ArrayList<>();
            if (!viet.validCrc) warn.add("Invalid EMVCo CRC-16 checksum (possible tampering)");
            return new QrAnalysis(s, "VIETQR", viet, null, warn);
        }
        WifiQrInfo wifi = parseWifiQr(s);
        if (wifi != null) {
            return new QrAnalysis(s, "WIFI", null, wifi, Collections.emptyList());
        }
        String lower = s.toLowerCase(Locale.ROOT);
        if (lower.startsWith("http://") || lower.startsWith("https://")) {
            return new QrAnalysis(s, "URL", null, null, auditUrlPhishing(s));
        }
        return new QrAnalysis(s, "TEXT", null, null, Collections.emptyList());
    }

    // -------------------------------------------------------------------------
    // Pure-Java ISO/IEC 18004 QR Decoder (Versions 1..10, L/M/Q/H, GF(256) RS)
    // -------------------------------------------------------------------------

    private static final int[] GF_EXP = new int[512];
    private static final int[] GF_LOG = new int[256];

    static {
        int x = 1;
        for (int i = 0; i < 255; i++) {
            GF_EXP[i] = x;
            GF_LOG[x] = i;
            x <<= 1;
            if ((x & 0x100) != 0) x ^= 0x11D;
        }
        for (int i = 255; i < 512; i++) {
            GF_EXP[i] = GF_EXP[i - 255];
        }
    }

    // Format info BCH(15,5) valid 15-bit codewords masked with 0x5412 -> index = (ecBits<<3)|mask
    // ecBits: 0=M (00), 1=L (01), 2=H (10), 3=Q (11)
    private static final int[] FORMAT_CODEWORDS = buildFormatCodewords();

    private static int[] buildFormatCodewords() {
        int[] tbl = new int[32];
        for (int data = 0; data < 32; data++) {
            int d = data << 10;
            int rem = d;
            for (int bit = 14; bit >= 10; bit--) {
                if (((rem >>> bit) & 1) != 0) {
                    rem ^= (0x537 << (bit - 10));
                }
            }
            tbl[data] = (d | rem) ^ 0x5412;
        }
        return tbl;
    }

    // Alignment pattern center positions per version (V1..V10)
    private static final int[][] ALIGNMENT_CENTERS = {
            {},                 // V0 unused
            {},                 // V1
            {6, 18},            // V2
            {6, 22},            // V3
            {6, 26},            // V4
            {6, 30},            // V5
            {6, 34},            // V6
            {6, 22, 38},        // V7
            {6, 24, 42},        // V8
            {6, 26, 46},        // V9
            {6, 28, 50}         // V10
    };

    // Block geometry: [version 1..10][ecIdx 0=L,1=M,2=Q,3=H] = {ecPerBlock, g1Blocks, g1Data, g2Blocks, g2Data}
    private static final int[][][] RS_BLOCKS = {
            {}, // V0
            {{7, 1, 19, 0, 0}, {10, 1, 16, 0, 0}, {13, 1, 13, 0, 0}, {17, 1, 9, 0, 0}},              // V1
            {{10, 1, 34, 0, 0}, {16, 1, 28, 0, 0}, {22, 1, 22, 0, 0}, {28, 1, 16, 0, 0}},             // V2
            {{15, 1, 55, 0, 0}, {26, 1, 44, 0, 0}, {18, 2, 17, 0, 0}, {22, 2, 13, 0, 0}},             // V3
            {{20, 1, 80, 0, 0}, {18, 2, 32, 0, 0}, {26, 2, 24, 0, 0}, {16, 4, 9, 0, 0}},              // V4
            {{26, 1, 108, 0, 0}, {24, 2, 43, 0, 0}, {18, 2, 15, 2, 16}, {22, 2, 11, 2, 12}},          // V5
            {{18, 2, 68, 0, 0}, {16, 4, 27, 0, 0}, {24, 4, 19, 0, 0}, {28, 4, 15, 0, 0}},             // V6
            {{20, 2, 78, 0, 0}, {18, 4, 31, 0, 0}, {18, 2, 14, 4, 15}, {26, 4, 13, 1, 14}},           // V7
            {{24, 2, 97, 0, 0}, {22, 2, 38, 2, 39}, {22, 4, 18, 2, 19}, {26, 4, 14, 2, 15}},          // V8
            {{30, 2, 116, 0, 0}, {22, 3, 36, 2, 37}, {20, 4, 16, 4, 17}, {24, 4, 12, 4, 13}},         // V9
            {{18, 2, 68, 2, 69}, {26, 4, 43, 1, 44}, {24, 6, 19, 2, 20}, {28, 6, 15, 2, 16}}          // V10
    };

    private static final String ALPHANUMERIC_CHARS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ $%*+-./:";

    /**
     * Decodes a QR code directly from an ARGB pixel buffer (pure Java, works in JVM tests &amp; Android).
     * Returns {@code null} if no decodable Version 1–10 QR code is present.
     */
    public static String decodeQrFromArgb(int[] argb, int width, int height) {
        if (argb == null || width < 21 || height < 21 || argb.length < width * height) return null;
        byte[] gray = toGrayscale(argb, width, height);

        // Try adaptive integral-image binarization first, then global Otsu threshold.
        boolean[] binAdaptive = binarizeAdaptive(gray, width, height);
        String decoded = tryDecodeBinaryImage(binAdaptive, width, height);
        if (decoded != null) return decoded;

        boolean[] binOtsu = binarizeOtsu(gray, width, height);
        return tryDecodeBinaryImage(binOtsu, width, height);
    }

    /**
     * Directly decodes a pre-sampled {@code dim x dim} boolean QR module matrix
     * ({@code true} = dark module, {@code false} = light module) across Versions 1–10.
     */
    public static String decodeQrMatrix(boolean[][] modules) {
        if (modules == null || modules.length < 21) return null;
        int dim = modules.length;
        if ((dim - 17) % 4 != 0) return null;
        int version = (dim - 17) / 4;
        if (version < 1 || version > 10) return null;

        // Try all 4 orientations just in case finder ordering was rotated
        boolean[][] cur = modules;
        for (int rot = 0; rot < 4; rot++) {
            String res = decodeOrientedMatrix(cur, version);
            if (res != null) return res;
            cur = rotateMatrixCw90(cur);
        }
        return null;
    }

    private static boolean[][] rotateMatrixCw90(boolean[][] m) {
        int n = m.length;
        boolean[][] out = new boolean[n][n];
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                out[c][n - 1 - r] = m[r][c];
            }
        }
        return out;
    }

    private static String decodeOrientedMatrix(boolean[][] m, int version) {
        int dim = version * 4 + 17;
        // Read primary format info (top-left) and secondary copy (bottom-left + top-right)
        int fmt1 = readFormatInfoPrimary(m);
        int fmt2 = readFormatInfoSecondary(m, dim);
        int decodedFmt = decodeFormatBits(fmt1, fmt2);
        if (decodedFmt < 0) return null;

        int ecBits = (decodedFmt >>> 3) & 3;
        int maskId = decodedFmt & 7;
        // ISO/IEC 18004: 01->L(0), 00->M(1), 11->Q(2), 10->H(3)
        int ecIdx;
        if (ecBits == 1) ecIdx = 0;
        else if (ecBits == 0) ecIdx = 1;
        else if (ecBits == 3) ecIdx = 2;
        else ecIdx = 3;

        boolean[][] funcMask = buildFunctionMask(version);
        byte[] rawCodewords = extractCodewords(m, funcMask, maskId, dim);
        int[] spec = RS_BLOCKS[version][ecIdx];
        int ecPerBlock = spec[0];
        int g1Blocks = spec[1];
        int g1Data = spec[2];
        int g2Blocks = spec[3];
        int g2Data = spec[4];
        int totalBlocks = g1Blocks + g2Blocks;
        int expectedCodewords = g1Blocks * (g1Data + ecPerBlock) + g2Blocks * (g2Data + ecPerBlock);
        if (rawCodewords.length < expectedCodewords) return null;

        byte[][] dataBlocks = new byte[totalBlocks][];
        byte[][] ecBlocks = new byte[totalBlocks][ecPerBlock];
        for (int b = 0; b < totalBlocks; b++) {
            dataBlocks[b] = new byte[b < g1Blocks ? g1Data : g2Data];
        }

        int pos = 0;
        int maxDataLen = Math.max(g1Data, g2Data);
        for (int col = 0; col < maxDataLen; col++) {
            for (int b = 0; b < totalBlocks; b++) {
                if (col < dataBlocks[b].length) {
                    dataBlocks[b][col] = rawCodewords[pos++];
                }
            }
        }
        for (int col = 0; col < ecPerBlock; col++) {
            for (int b = 0; b < totalBlocks; b++) {
                ecBlocks[b][col] = rawCodewords[pos++];
            }
        }

        int totalDataBytes = g1Blocks * g1Data + g2Blocks * g2Data;
        byte[] finalData = new byte[totalDataBytes];
        int outPos = 0;
        for (int b = 0; b < totalBlocks; b++) {
            int dLen = dataBlocks[b].length;
            int[] codewordBlock = new int[dLen + ecPerBlock];
            for (int i = 0; i < dLen; i++) codewordBlock[i] = dataBlocks[b][i] & 0xFF;
            for (int i = 0; i < ecPerBlock; i++) codewordBlock[dLen + i] = ecBlocks[b][i] & 0xFF;
            if (!reedSolomonCorrect(codewordBlock, ecPerBlock)) {
                return null;
            }
            for (int i = 0; i < dLen; i++) {
                finalData[outPos++] = (byte) codewordBlock[i];
            }
        }

        return decodeBitStream(finalData, version);
    }

    private static int readFormatInfoPrimary(boolean[][] m) {
        int bits = 0;
        int[] r1 = {8, 8, 8, 8, 8, 8, 8, 8, 7, 5, 4, 3, 2, 1, 0};
        int[] c1 = {0, 1, 2, 3, 4, 5, 7, 8, 8, 8, 8, 8, 8, 8, 8};
        for (int i = 0; i < 15; i++) {
            bits = (bits << 1) | (m[r1[i]][c1[i]] ? 1 : 0);
        }
        return bits;
    }

    private static int readFormatInfoSecondary(boolean[][] m, int dim) {
        int bits = 0;
        for (int i = 0; i < 7; i++) {
            bits = (bits << 1) | (m[dim - 1 - i][8] ? 1 : 0);
        }
        for (int i = 0; i < 8; i++) {
            bits = (bits << 1) | (m[8][dim - 8 + i] ? 1 : 0);
        }
        return bits;
    }

    private static int decodeFormatBits(int fmt1, int fmt2) {
        int bestIdx = -1;
        int bestDist = 4; // max 3 bit errors tolerated by BCH(15,5)
        for (int i = 0; i < 32; i++) {
            int cw = FORMAT_CODEWORDS[i];
            int d1 = Integer.bitCount(fmt1 ^ cw);
            if (d1 < bestDist) {
                bestDist = d1;
                bestIdx = i;
            }
            int d2 = Integer.bitCount(fmt2 ^ cw);
            if (d2 < bestDist) {
                bestDist = d2;
                bestIdx = i;
            }
        }
        return bestIdx;
    }

    private static boolean[][] buildFunctionMask(int version) {
        int dim = version * 4 + 17;
        boolean[][] f = new boolean[dim][dim];
        // Finder patterns + separators + format info areas
        markRect(f, 0, 0, 9, 9);
        markRect(f, 0, dim - 8, 9, 8);
        markRect(f, dim - 8, 0, 8, 9);
        // Timing lines
        for (int i = 0; i < dim; i++) {
            f[6][i] = true;
            f[i][6] = true;
        }
        // Dark module
        f[version * 4 + 9][8] = true;
        // Alignment patterns
        int[] centers = ALIGNMENT_CENTERS[version];
        for (int r : centers) {
            for (int c : centers) {
                if ((r == 6 && c == 6) || (r == 6 && c == dim - 7) || (r == dim - 7 && c == 6)) {
                    continue;
                }
                markRect(f, r - 2, c - 2, 5, 5);
            }
        }
        // Version info blocks (V >= 7)
        if (version >= 7) {
            markRect(f, 0, dim - 11, 6, 3);
            markRect(f, dim - 11, 0, 3, 6);
        }
        return f;
    }

    private static void markRect(boolean[][] m, int r0, int c0, int h, int w) {
        int dim = m.length;
        for (int r = Math.max(0, r0); r < Math.min(dim, r0 + h); r++) {
            for (int c = Math.max(0, c0); c < Math.min(dim, c0 + w); c++) {
                m[r][c] = true;
            }
        }
    }

    private static boolean maskBit(int maskId, int r, int c) {
        switch (maskId) {
            case 0: return ((r + c) & 1) == 0;
            case 1: return (r & 1) == 0;
            case 2: return (c % 3) == 0;
            case 3: return ((r + c) % 3) == 0;
            case 4: return (((r / 2) + (c / 3)) & 1) == 0;
            case 5: return ((r * c) % 2 + (r * c) % 3) == 0;
            case 6: return ((((r * c) % 2) + ((r * c) % 3)) & 1) == 0;
            case 7: return ((((r + c) % 2) + ((r * c) % 3)) & 1) == 0;
            default: return false;
        }
    }

    private static byte[] extractCodewords(boolean[][] m, boolean[][] funcMask, int maskId, int dim) {
        byte[] buf = new byte[(dim * dim) / 8 + 4];
        int byteIdx = 0;
        int curByte = 0;
        int bitCount = 0;
        boolean up = true;

        for (int right = dim - 1; right >= 1; right -= 2) {
            if (right == 6) right = 5; // skip vertical timing column
            for (int step = 0; step < dim; step++) {
                int r = up ? (dim - 1 - step) : step;
                for (int dx = 0; dx < 2; dx++) {
                    int c = right - dx;
                    if (funcMask[r][c]) continue;
                    boolean dark = m[r][c] ^ maskBit(maskId, r, c);
                    curByte = (curByte << 1) | (dark ? 1 : 0);
                    bitCount++;
                    if (bitCount == 8) {
                        buf[byteIdx++] = (byte) curByte;
                        curByte = 0;
                        bitCount = 0;
                    }
                }
            }
            up = !up;
        }
        return Arrays.copyOf(buf, byteIdx);
    }

    /**
     * Corrects errors in-place over {@code GF(256)} (QR primitive polynomial {@code 0x11D})
     * using Berlekamp-Massey + Chien search + Forney error evaluator.
     */
    static boolean reedSolomonCorrect(int[] received, int ecLen) {
        int n = received.length;
        int[] syn = new int[ecLen];
        boolean hasError = false;
        for (int i = 0; i < ecLen; i++) {
            int eval = 0;
            int alphaI = GF_EXP[i];
            for (int j = 0; j < n; j++) {
                eval = gfMul(eval, alphaI) ^ received[j];
            }
            syn[i] = eval;
            if (eval != 0) hasError = true;
        }
        if (!hasError) return true;

        // Berlekamp-Massey error locator polynomial C(x)
        int[] C = new int[ecLen + 1];
        int[] B = new int[ecLen + 1];
        C[0] = 1;
        B[0] = 1;
        int L = 0;
        int m = 1;
        int b = 1;

        for (int step = 0; step < ecLen; step++) {
            int d = syn[step];
            for (int i = 1; i <= L; i++) {
                d ^= gfMul(C[i], syn[step - i]);
            }
            if (d == 0) {
                m++;
            } else {
                int[] T = C.clone();
                int coef = gfMul(d, gfInv(b));
                for (int i = 0; i <= ecLen - m; i++) {
                    if (B[i] != 0) C[i + m] ^= gfMul(coef, B[i]);
                }
                if (2 * L <= step) {
                    L = step + 1 - L;
                    B = T;
                    b = d;
                    m = 1;
                } else {
                    m++;
                }
            }
        }
        if (L > ecLen / 2) return false;

        // Chien search for error roots X_k^-1 = alpha^(255 - p) where p is degree position from right
        int[] errPos = new int[L];
        int[] errXInv = new int[L];
        int found = 0;
        for (int i = 0; i < n; i++) {
            // Position i corresponds to x^(n - 1 - i), so X = alpha^(n - 1 - i), X^-1 = alpha^(255 - (n - 1 - i))
            int p = n - 1 - i;
            int xInv = GF_EXP[(255 - (p % 255)) % 255];
            int eval = C[0];
            int pow = xInv;
            for (int j = 1; j <= L; j++) {
                eval ^= gfMul(C[j], pow);
                pow = gfMul(pow, xInv);
            }
            if (eval == 0) {
                if (found >= L) return false;
                errPos[found] = i;
                errXInv[found] = xInv;
                found++;
            }
        }
        if (found != L) return false;

        // Error evaluator Omega(x) = S(x) * C(x) mod x^ecLen
        int[] omega = new int[ecLen];
        for (int i = 0; i < ecLen; i++) {
            int sum = 0;
            for (int j = 0; j <= Math.min(i, L); j++) {
                sum ^= gfMul(syn[i - j], C[j]);
            }
            omega[i] = sum;
        }

        // Forney formula (FCR = 0): e_k = X_k * Omega(X_k^-1) / C'(X_k^-1)
        for (int k = 0; k < L; k++) {
            int xInv = errXInv[k];
            int x = gfInv(xInv);
            int num = 0;
            int pow = 1;
            for (int i = 0; i < ecLen; i++) {
                num ^= gfMul(omega[i], pow);
                pow = gfMul(pow, xInv);
            }
            int den = 0;
            int powOdd = 1;
            for (int i = 1; i <= L; i += 2) {
                den ^= gfMul(C[i], powOdd);
                powOdd = gfMul(powOdd, gfMul(xInv, xInv));
            }
            if (den == 0) return false;
            int mag = gfMul(x, gfMul(num, gfInv(den)));
            received[errPos[k]] ^= mag;
        }

        // Re-verify all syndromes == 0
        for (int i = 0; i < ecLen; i++) {
            int eval = 0;
            int alphaI = GF_EXP[i];
            for (int j = 0; j < n; j++) {
                eval = gfMul(eval, alphaI) ^ received[j];
            }
            if (eval != 0) return false;
        }
        return true;
    }

    private static int gfMul(int a, int b) {
        if (a == 0 || b == 0) return 0;
        return GF_EXP[GF_LOG[a] + GF_LOG[b]];
    }

    private static int gfInv(int a) {
        if (a == 0) return 0;
        return GF_EXP[255 - GF_LOG[a]];
    }

    private static String decodeBitStream(byte[] data, int version) {
        BitReader br = new BitReader(data);
        StringBuilder sb = new StringBuilder();
        boolean decodedAny = false;

        while (br.remaining() >= 4) {
            int mode = br.readBits(4);
            if (mode == 0) break; // Terminator
            if (mode == 7) {
                // ECI assignment — skip header cleanly
                int first = br.readBits(8);
                if ((first & 0x80) != 0) {
                    if ((first & 0xC0) == 0x80) br.readBits(8);
                    else br.readBits(16);
                }
                continue;
            }
            if (mode == 1) {
                // Numeric
                int countBits = version <= 9 ? 10 : 12;
                if (br.remaining() < countBits) return null;
                int count = br.readBits(countBits);
                while (count >= 3) {
                    if (br.remaining() < 10) return null;
                    int v = br.readBits(10);
                    if (v >= 1000) return null;
                    sb.append((char) ('0' + v / 100));
                    sb.append((char) ('0' + (v / 10) % 10));
                    sb.append((char) ('0' + v % 10));
                    count -= 3;
                }
                if (count == 2) {
                    if (br.remaining() < 7) return null;
                    int v = br.readBits(7);
                    if (v >= 100) return null;
                    sb.append((char) ('0' + v / 10));
                    sb.append((char) ('0' + v % 10));
                } else if (count == 1) {
                    if (br.remaining() < 4) return null;
                    int v = br.readBits(4);
                    if (v >= 10) return null;
                    sb.append((char) ('0' + v));
                }
                decodedAny = true;
            } else if (mode == 2) {
                // Alphanumeric
                int countBits = version <= 9 ? 9 : 11;
                if (br.remaining() < countBits) return null;
                int count = br.readBits(countBits);
                while (count >= 2) {
                    if (br.remaining() < 11) return null;
                    int v = br.readBits(11);
                    if (v >= 45 * 45) return null;
                    sb.append(ALPHANUMERIC_CHARS.charAt(v / 45));
                    sb.append(ALPHANUMERIC_CHARS.charAt(v % 45));
                    count -= 2;
                }
                if (count == 1) {
                    if (br.remaining() < 6) return null;
                    int v = br.readBits(6);
                    if (v >= 45) return null;
                    sb.append(ALPHANUMERIC_CHARS.charAt(v));
                }
                decodedAny = true;
            } else if (mode == 4) {
                // Byte mode (UTF-8)
                int countBits = version <= 9 ? 8 : 16;
                if (br.remaining() < countBits) return null;
                int count = br.readBits(countBits);
                if (br.remaining() < count * 8) return null;
                byte[] bytes = new byte[count];
                for (int i = 0; i < count; i++) {
                    bytes[i] = (byte) br.readBits(8);
                }
                sb.append(new String(bytes, StandardCharsets.UTF_8));
                decodedAny = true;
            } else {
                return null; // Unsupported mode
            }
        }
        return decodedAny ? sb.toString() : null;
    }

    private static final class BitReader {
        private final byte[] bytes;
        private int bitPos;

        BitReader(byte[] bytes) {
            this.bytes = bytes;
        }

        int remaining() {
            return bytes.length * 8 - bitPos;
        }

        int readBits(int n) {
            int v = 0;
            for (int i = 0; i < n; i++) {
                int bIdx = bitPos >>> 3;
                int shift = 7 - (bitPos & 7);
                v = (v << 1) | ((bytes[bIdx] >>> shift) & 1);
                bitPos++;
            }
            return v;
        }
    }

    // -------------------------------------------------------------------------
    // Image Binarization + 1:1:3:1:1 Finder Pattern Detection + Grid Sampling
    // -------------------------------------------------------------------------

    private static byte[] toGrayscale(int[] argb, int w, int h) {
        byte[] g = new byte[w * h];
        for (int i = 0; i < w * h; i++) {
            int p = argb[i];
            int r = (p >> 16) & 0xFF;
            int gr = (p >> 8) & 0xFF;
            int b = p & 0xFF;
            g[i] = (byte) ((77 * r + 150 * gr + 29 * b) >> 8);
        }
        return g;
    }

    private static boolean[] binarizeAdaptive(byte[] gray, int w, int h) {
        long[] integral = new long[(w + 1) * (h + 1)];
        int stride = w + 1;
        for (int y = 0; y < h; y++) {
            long rowSum = 0;
            int gOff = y * w;
            int iOff = (y + 1) * stride;
            int pOff = y * stride;
            for (int x = 0; x < w; x++) {
                rowSum += gray[gOff + x] & 0xFF;
                integral[iOff + x + 1] = integral[pOff + x + 1] + rowSum;
            }
        }
        int rad = Math.max(8, Math.min(w, h) / 16);
        boolean[] dark = new boolean[w * h];
        for (int y = 0; y < h; y++) {
            int y0 = Math.max(0, y - rad);
            int y1 = Math.min(h - 1, y + rad);
            for (int x = 0; x < w; x++) {
                int x0 = Math.max(0, x - rad);
                int x1 = Math.min(w - 1, x + rad);
                long sum = integral[(y1 + 1) * stride + (x1 + 1)]
                        - integral[y0 * stride + (x1 + 1)]
                        - integral[(y1 + 1) * stride + x0]
                        + integral[y0 * stride + x0];
                int area = (x1 - x0 + 1) * (y1 - y0 + 1);
                int lum = gray[y * w + x] & 0xFF;
                dark[y * w + x] = (lum < 28) || ((lum * area) < (sum * 92L / 100L));
            }
        }
        return dark;
    }

    private static boolean[] binarizeOtsu(byte[] gray, int w, int h) {
        int[] hist = new int[256];
        for (byte b : gray) hist[b & 0xFF]++;
        int total = gray.length;
        long sumAll = 0;
        for (int i = 0; i < 256; i++) sumAll += (long) i * hist[i];
        long sumB = 0;
        int wB = 0;
        double maxVar = -1.0;
        int thresh = 128;
        for (int t = 0; t < 256; t++) {
            wB += hist[t];
            if (wB == 0) continue;
            int wF = total - wB;
            if (wF == 0) break;
            sumB += (long) t * hist[t];
            double mB = (double) sumB / wB;
            double mF = (double) (sumAll - sumB) / wF;
            double between = (double) wB * wF * (mB - mF) * (mB - mF);
            if (between > maxVar) {
                maxVar = between;
                thresh = t;
            }
        }
        boolean[] dark = new boolean[total];
        for (int i = 0; i < total; i++) {
            dark[i] = (gray[i] & 0xFF) <= thresh;
        }
        return dark;
    }

    private static final class FinderCenter {
        double x;
        double y;
        double moduleSize;
        int count;

        FinderCenter(double x, double y, double moduleSize) {
            this.x = x;
            this.y = y;
            this.moduleSize = moduleSize;
            this.count = 1;
        }
    }

    private static String tryDecodeBinaryImage(boolean[] dark, int w, int h) {
        List<FinderCenter> centers = findFinderPatterns(dark, w, h);
        if (centers.size() < 3) return null;

        // Pick top-scoring candidate clusters (at most 6) and evaluate triangles
        Collections.sort(centers, (a, b) -> Integer.compare(b.count, a.count));
        int limit = Math.min(centers.size(), 6);
        for (int i = 0; i < limit; i++) {
            for (int j = i + 1; j < limit; j++) {
                for (int k = j + 1; k < limit; k++) {
                    String decoded = tryDecodeFromTriple(dark, w, h, centers.get(i), centers.get(j), centers.get(k));
                    if (decoded != null) return decoded;
                }
            }
        }
        return null;
    }

    private static List<FinderCenter> findFinderPatterns(boolean[] dark, int w, int h) {
        List<FinderCenter> clusters = new ArrayList<>();
        int rowStep = Math.max(1, h / 180);
        int[] state = new int[5];

        for (int y = 0; y < h; y += rowStep) {
            Arrays.fill(state, 0);
            int curState = 0;
            int rowOff = y * w;
            for (int x = 0; x < w; x++) {
                boolean isDark = dark[rowOff + x];
                if (isDark) {
                    if ((curState & 1) == 1) curState++;
                    state[curState]++;
                } else {
                    if (curState == 0 && state[0] == 0) {
                        continue; // Ignore leading white quiet zone before first dark bar
                    }
                    if ((curState & 1) == 0) {
                        if (curState == 4) {
                            if (matchesFinderRatio(state)) {
                                verifyAndRecordCenter(dark, w, h, state, x, y, clusters);
                            }
                            state[0] = state[2];
                            state[1] = state[3];
                            state[2] = state[4];
                            state[3] = 1;
                            state[4] = 0;
                            curState = 3;
                        } else {
                            curState++;
                            state[curState]++;
                        }
                    } else {
                        state[curState]++;
                    }
                }
            }
            if (curState == 4 && matchesFinderRatio(state)) {
                verifyAndRecordCenter(dark, w, h, state, w, y, clusters);
            }
        }
        return clusters;
    }

    private static boolean matchesFinderRatio(int[] s) {
        int total = s[0] + s[1] + s[2] + s[3] + s[4];
        if (total < 7) return false;
        double mod = total / 7.0;
        double tol = mod * 0.58;
        return Math.abs(mod - s[0]) <= tol
                && Math.abs(mod - s[1]) <= tol
                && Math.abs(3.0 * mod - s[2]) <= 3.0 * tol
                && Math.abs(mod - s[3]) <= tol
                && Math.abs(mod - s[4]) <= tol;
    }

    private static void verifyAndRecordCenter(boolean[] dark, int w, int h, int[] hState, int endX, int y,
            List<FinderCenter> clusters) {
        double cx = (endX - hState[4] - hState[3]) - hState[2] / 2.0;
        int ix = Math.max(0, Math.min(w - 1, (int) Math.round(cx)));
        int maxRun = hState[2] * 2 + 4;
        double cy = crossCheckVertical(dark, w, h, ix, y, maxRun, hState[0] + hState[1] + hState[2] + hState[3] + hState[4]);
        if (Double.isNaN(cy)) return;
        int iy = Math.max(0, Math.min(h - 1, (int) Math.round(cy)));
        double refinedX = crossCheckHorizontal(dark, w, h, ix, iy, maxRun, hState[0] + hState[1] + hState[2] + hState[3] + hState[4]);
        if (Double.isNaN(refinedX)) return;

        double mod = (hState[0] + hState[1] + hState[2] + hState[3] + hState[4]) / 7.0;
        for (FinderCenter fc : clusters) {
            if (Math.hypot(fc.x - refinedX, fc.y - cy) <= Math.max(6.0, mod * 2.6)) {
                int nc = fc.count + 1;
                fc.x = (fc.x * fc.count + refinedX) / nc;
                fc.y = (fc.y * fc.count + cy) / nc;
                fc.moduleSize = (fc.moduleSize * fc.count + mod) / nc;
                fc.count = nc;
                return;
            }
        }
        clusters.add(new FinderCenter(refinedX, cy, mod));
    }

    private static double crossCheckVertical(boolean[] dark, int w, int h, int x, int startY, int maxRun, int origTotal) {
        int[] s = new int[5];
        int y = startY;
        while (y >= 0 && dark[y * w + x]) { s[2]++; y--; }
        if (y < 0) return Double.NaN;
        while (y >= 0 && !dark[y * w + x] && s[1] <= maxRun) { s[1]++; y--; }
        if (y < 0 || s[1] > maxRun) return Double.NaN;
        while (y >= 0 && dark[y * w + x] && s[0] <= maxRun) { s[0]++; y--; }
        if (s[0] > maxRun) return Double.NaN;

        y = startY + 1;
        while (y < h && dark[y * w + x]) { s[2]++; y++; }
        if (y >= h) return Double.NaN;
        while (y < h && !dark[y * w + x] && s[3] <= maxRun) { s[3]++; y++; }
        if (y >= h || s[3] > maxRun) return Double.NaN;
        while (y < h && dark[y * w + x] && s[4] <= maxRun) { s[4]++; y++; }
        if (s[4] > maxRun) return Double.NaN;

        int total = s[0] + s[1] + s[2] + s[3] + s[4];
        if (5 * Math.abs(total - origTotal) >= 2 * origTotal) return Double.NaN;
        if (!matchesFinderRatio(s)) return Double.NaN;
        return (y - s[4] - s[3]) - s[2] / 2.0;
    }

    private static double crossCheckHorizontal(boolean[] dark, int w, int h, int startX, int y, int maxRun, int origTotal) {
        int[] s = new int[5];
        int row = y * w;
        int x = startX;
        while (x >= 0 && dark[row + x]) { s[2]++; x--; }
        if (x < 0) return Double.NaN;
        while (x >= 0 && !dark[row + x] && s[1] <= maxRun) { s[1]++; x--; }
        if (x < 0 || s[1] > maxRun) return Double.NaN;
        while (x >= 0 && dark[row + x] && s[0] <= maxRun) { s[0]++; x--; }
        if (s[0] > maxRun) return Double.NaN;

        x = startX + 1;
        while (x < w && dark[row + x]) { s[2]++; x++; }
        if (x >= w) return Double.NaN;
        while (x < w && !dark[row + x] && s[3] <= maxRun) { s[3]++; x++; }
        if (x >= w || s[3] > maxRun) return Double.NaN;
        while (x < w && dark[row + x] && s[4] <= maxRun) { s[4]++; x++; }
        if (s[4] > maxRun) return Double.NaN;

        int total = s[0] + s[1] + s[2] + s[3] + s[4];
        if (5 * Math.abs(total - origTotal) >= 2 * origTotal) return Double.NaN;
        if (!matchesFinderRatio(s)) return Double.NaN;
        return (x - s[4] - s[3]) - s[2] / 2.0;
    }

    private static String tryDecodeFromTriple(boolean[] dark, int w, int h,
            FinderCenter a, FinderCenter b, FinderCenter c) {
        double dab = Math.hypot(a.x - b.x, a.y - b.y);
        double dbc = Math.hypot(b.x - c.x, b.y - c.y);
        double dca = Math.hypot(c.x - a.x, c.y - a.y);

        FinderCenter tl;
        FinderCenter p1;
        FinderCenter p2;
        if (dbc >= dab && dbc >= dca) {
            tl = a; p1 = b; p2 = c;
        } else if (dca >= dab && dca >= dbc) {
            tl = b; p1 = a; p2 = c;
        } else {
            tl = c; p1 = a; p2 = b;
        }

        // Cross product (p1 - tl) x (p2 - tl): positive in screen coords (+X right, +Y down) means p1=TR, p2=BL
        double cross = (p1.x - tl.x) * (p2.y - tl.y) - (p1.y - tl.y) * (p2.x - tl.x);
        FinderCenter tr = cross > 0 ? p1 : p2;
        FinderCenter bl = cross > 0 ? p2 : p1;

        double mod = (tl.moduleSize + tr.moduleSize + bl.moduleSize) / 3.0;
        if (mod < 0.8) return null;
        double spanX = Math.hypot(tr.x - tl.x, tr.y - tl.y);
        double spanY = Math.hypot(bl.x - tl.x, bl.y - tl.y);
        double estDim = ((spanX + spanY) * 0.5 / mod) + 7.0;
        int estVersion = Math.max(1, Math.min(10, (int) Math.round((estDim - 17.0) / 4.0)));

        int[] versionCandidates = {estVersion, estVersion - 1, estVersion + 1};
        for (int ver : versionCandidates) {
            if (ver < 1 || ver > 10) continue;
            int dim = ver * 4 + 17;
            boolean[][] matrix = sampleGridAffine(dark, w, h, tl, tr, bl, dim);
            String res = decodeOrientedMatrix(matrix, ver);
            if (res != null) return res;
        }
        return null;
    }

    private static boolean[][] sampleGridAffine(boolean[] dark, int w, int h,
            FinderCenter tl, FinderCenter tr, FinderCenter bl, int dim) {
        // Finder centers sit at module coordinates (3.5, 3.5), (dim - 3.5, 3.5), (3.5, dim - 3.5)
        double span = dim - 7.0;
        double ux = (tr.x - tl.x) / span;
        double uy = (tr.y - tl.y) / span;
        double vx = (bl.x - tl.x) / span;
        double vy = (bl.y - tl.y) / span;

        boolean[][] m = new boolean[dim][dim];
        for (int r = 0; r < dim; r++) {
            double dr = (r + 0.5) - 3.5;
            for (int c = 0; c < dim; c++) {
                double dc = (c + 0.5) - 3.5;
                double px = tl.x + dc * ux + dr * vx;
                double py = tl.y + dc * uy + dr * vy;
                int ix = (int) Math.round(px);
                int iy = (int) Math.round(py);
                if (ix >= 0 && ix < w && iy >= 0 && iy < h) {
                    m[r][c] = dark[iy * w + ix];
                }
            }
        }
        return m;
    }

    // -------------------------------------------------------------------------
    // #8 Pure-Java Median-Cut 6-Color Palette Extractor & Card Renderer
    // -------------------------------------------------------------------------

    private static final class ColorBox {
        final int[] pixels;
        final int start;
        final int end; // exclusive
        int minR = 255, maxR = 0, minG = 255, maxG = 0, minB = 255, maxB = 0;

        ColorBox(int[] pixels, int start, int end) {
            this.pixels = pixels;
            this.start = start;
            this.end = end;
            for (int i = start; i < end; i++) {
                int p = pixels[i];
                int r = (p >> 16) & 0xFF;
                int g = (p >> 8) & 0xFF;
                int b = p & 0xFF;
                if (r < minR) minR = r;
                if (r > maxR) maxR = r;
                if (g < minG) minG = g;
                if (g > maxG) maxG = g;
                if (b < minB) minB = b;
                if (b > maxB) maxB = b;
            }
        }

        int count() {
            return end - start;
        }

        int longestChannel() {
            int dr = maxR - minR;
            int dg = maxG - minG;
            int db = maxB - minB;
            if (dr >= dg && dr >= db) return 0;
            if (dg >= dr && dg >= db) return 1;
            return 2;
        }

        int maxRange() {
            return Math.max(maxR - minR, Math.max(maxG - minG, maxB - minB));
        }

        double splitPriority() {
            if (count() < 2 || maxRange() <= 4) return -1.0;
            return maxRange() * Math.sqrt(count());
        }

        int averageRgb() {
            long sr = 0, sg = 0, sb = 0;
            int cnt = Math.max(1, count());
            for (int i = start; i < end; i++) {
                int p = pixels[i];
                sr += (p >> 16) & 0xFF;
                sg += (p >> 8) & 0xFF;
                sb += p & 0xFF;
            }
            return 0xFF000000
                    | (((int) (sr / cnt)) << 16)
                    | (((int) (sg / cnt)) << 8)
                    | ((int) (sb / cnt));
        }
    }

    /**
     * Pure deterministic 3D RGB Median-Cut palette extraction returning up to {@code targetColors}
     * dominant swatches sorted by pixel share descending.
     */
    public static List<PaletteSwatch> extractMedianCutPalette(int[] argb, int width, int height, int targetColors) {
        if (argb == null || width <= 0 || height <= 0 || argb.length < width * height) {
            return Collections.emptyList();
        }
        int k = Math.max(1, Math.min(12, targetColors));
        int totalPx = width * height;
        int stride = Math.max(1, (int) Math.sqrt(totalPx / 8192.0));
        int estCap = (totalPx / (stride * stride)) + 16;
        int[] samples = new int[estCap];
        int count = 0;
        for (int y = 0; y < height; y += stride) {
            int row = y * width;
            for (int x = 0; x < width; x += stride) {
                int p = argb[row + x];
                if (((p >>> 24) & 0xFF) < 128) continue;
                if (count >= samples.length) samples = Arrays.copyOf(samples, samples.length * 2);
                samples[count++] = p | 0xFF000000;
            }
        }
        if (count == 0) return Collections.emptyList();

        List<ColorBox> boxes = new ArrayList<>();
        boxes.add(new ColorBox(samples, 0, count));

        while (boxes.size() < k) {
            int bestIdx = -1;
            double bestScore = -1.0;
            for (int i = 0; i < boxes.size(); i++) {
                double sc = boxes.get(i).splitPriority();
                if (sc > bestScore) {
                    bestScore = sc;
                    bestIdx = i;
                }
            }
            if (bestIdx < 0) break;
            ColorBox box = boxes.remove(bestIdx);
            int ch = box.longestChannel();
            sortRangeByChannel(samples, box.start, box.end, ch);
            int mid = findChannelMidpointSplit(samples, box, ch);
            if (mid <= box.start || mid >= box.end) {
                boxes.add(box);
                break;
            }
            boxes.add(new ColorBox(samples, box.start, mid));
            boxes.add(new ColorBox(samples, mid, box.end));
        }

        Collections.sort(boxes, (a, b) -> Integer.compare(b.count(), a.count()));
        List<PaletteSwatch> swatches = new ArrayList<>(boxes.size());
        for (ColorBox box : boxes) {
            float pct = (box.count() * 100f) / (float) count;
            swatches.add(new PaletteSwatch(box.averageRgb(), pct));
        }
        PhotosHooks.recordHit("palette_mediancut_extracted");
        return swatches;
    }

    private static int findChannelMidpointSplit(int[] arr, ColorBox box, int ch) {
        final int shift = ch == 0 ? 16 : (ch == 1 ? 8 : 0);
        int minV = ch == 0 ? box.minR : (ch == 1 ? box.minG : box.minB);
        int maxV = ch == 0 ? box.maxR : (ch == 1 ? box.maxG : box.maxB);
        int midVal = (minV + maxV) >>> 1;
        // Split at the first element strictly greater than midVal so uniform color runs stay intact
        int lo = box.start;
        int hi = box.end;
        while (lo < hi) {
            int m = (lo + hi) >>> 1;
            if (((arr[m] >>> shift) & 0xFF) <= midVal) {
                lo = m + 1;
            } else {
                hi = m;
            }
        }
        if (lo > box.start && lo < box.end) return lo;
        // Fallback: find any value boundary
        int firstV = (arr[box.start] >>> shift) & 0xFF;
        for (int i = box.start + 1; i < box.end; i++) {
            if (((arr[i] >>> shift) & 0xFF) != firstV) return i;
        }
        return (box.start + box.end) >>> 1;
    }

    private static void sortRangeByChannel(int[] arr, int start, int end, int channel) {
        final int shift = channel == 0 ? 16 : (channel == 1 ? 8 : 0);
        // Counting sort by 8-bit channel value — O(N), zero boxing allocations!
        int[] counts = new int[256];
        for (int i = start; i < end; i++) {
            counts[(arr[i] >>> shift) & 0xFF]++;
        }
        int[] offsets = new int[256];
        int sum = 0;
        for (int i = 0; i < 256; i++) {
            offsets[i] = sum;
            sum += counts[i];
        }
        int[] tmp = new int[end - start];
        for (int i = start; i < end; i++) {
            int v = (arr[i] >>> shift) & 0xFF;
            tmp[offsets[v]++] = arr[i];
        }
        System.arraycopy(tmp, 0, arr, start, tmp.length);
    }

    /** Renders a crisp EXIF-free photography Palette Card (photo + 6-swatch HEX footer strip). */
    public static Bitmap renderPaletteCardBitmap(Bitmap src, List<PaletteSwatch> swatches, String label) {
        if (src == null || src.isRecycled() || swatches == null || swatches.isEmpty()) return null;
        int maxW = 1440;
        int photoW = Math.min(maxW, src.getWidth());
        int photoH = Math.max(200, Math.round(src.getHeight() * ((float) photoW / src.getWidth())));
        int pad = Math.max(24, photoW / 32);
        int swatchH = Math.max(128, photoW / 8);
        int footerH = pad + swatchH + pad + 44;
        int outW = photoW + pad * 2;
        int outH = photoH + pad + footerH;

        Bitmap out = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        c.drawColor(0xFF0E1117);

        Paint bmpPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        c.drawBitmap(src, null, new Rect(pad, pad, pad + photoW, pad + photoH), bmpPaint);

        int n = Math.min(6, swatches.size());
        float gap = pad * 0.45f;
        float swW = (photoW - gap * (n - 1)) / n;
        float topY = pad + photoH + pad * 0.85f;

        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        Paint hexPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        hexPaint.setTypeface(Typeface.MONOSPACE);
        hexPaint.setTextAlign(Paint.Align.CENTER);
        hexPaint.setTextSize(Math.max(18f, swW * 0.145f));

        Paint pctPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        pctPaint.setTypeface(Typeface.SANS_SERIF);
        pctPaint.setTextAlign(Paint.Align.CENTER);
        pctPaint.setTextSize(Math.max(15f, swW * 0.115f));

        for (int i = 0; i < n; i++) {
            PaletteSwatch sw = swatches.get(i);
            float l = pad + i * (swW + gap);
            RectF r = new RectF(l, topY, l + swW, topY + swatchH);
            fill.setColor(sw.rgb);
            c.drawRoundRect(r, 16f, 16f, fill);

            int txtColor = sw.lightText ? 0xFFF8FAFC : 0xFF0F172A;
            hexPaint.setColor(txtColor);
            pctPaint.setColor(sw.lightText ? 0xCCF8FAFC : 0xCC0F172A);
            c.drawText(sw.hex, r.centerX(), r.centerY() + hexPaint.getTextSize() * 0.15f, hexPaint);
            c.drawText(String.format(Locale.US, "%.0f%%", sw.percent),
                    r.centerX(), r.centerY() + hexPaint.getTextSize() * 1.25f, pctPaint);
        }

        Paint brand = new Paint(Paint.ANTI_ALIAS_FLAG);
        brand.setColor(0x99CBD5E1);
        brand.setTextSize(22f);
        brand.setTypeface(Typeface.SANS_SERIF);
        String cap = (label != null && !label.trim().isEmpty())
                ? (label.trim() + "  •  Photos Aurora Palette")
                : "Photos Aurora Offline 6-Color Palette";
        c.drawText(cap, pad, outH - pad * 0.45f, brand);
        return out;
    }

    // -------------------------------------------------------------------------
    // Aurora Glass UI Entrypoints
    // -------------------------------------------------------------------------

    public static void openStudioMenu(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        String[] actions = {
                PhotosI18n.t("1. Pick Photo to Scan QR / VietQR & Extract 6-Color Palette",
                        "1. Chọn ảnh quét mã QR / VietQR & Trích 6 màu #HEX"),
                PhotosI18n.t("2. Verify Raw VietQR / URL Text Manually (Offline Audit)",
                        "2. Dán chuỗi VietQR / Link kiểm tra lừa đảo ngoại tuyến")
        };
        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("QR / VietQR & Color Palette", "Quét VietQR & Bảng màu 6 sắc"),
                PhotosI18n.t("100% offline ISO QR decoder, 45+ VN Bank BINs & Median-Cut HEX card",
                        "Giải mã QR ngoại tuyến 100%, nhận diện 45+ ngân hàng VN & xuất thẻ màu #HEX"),
                actions, which -> {
                    if (which == 0) {
                        if (activity instanceof PhotosSettingsActivity) {
                            ((PhotosSettingsActivity) activity).launchSafPickQrOrPalettePhoto();
                        }
                    } else {
                        PhotosAuroraModal.showInput(activity,
                                PhotosI18n.t("Audit QR Payload / Link", "Kiểm tra chuỗi QR / Link"),
                                PhotosI18n.t("Paste raw VietQR, Wi-Fi string, or URL",
                                        "Dán chuỗi VietQR, Wi-Fi hoặc đường dẫn cần kiểm tra"),
                                "000201010212... / https://...",
                                "",
                                android.text.InputType.TYPE_CLASS_TEXT,
                                512,
                                PhotosI18n.t("Analyze", "Phân tích"),
                                raw -> {
                                    QrAnalysis analysis = analyzePayload(raw);
                                    if (analysis == null) {
                                        Toast.makeText(activity,
                                                PhotosI18n.t("Empty payload", "Chuỗi trống"),
                                                Toast.LENGTH_SHORT).show();
                                        return;
                                    }
                                    showInspectionSheet(activity, null, null, "Manual Audit", analysis, Collections.emptyList());
                                });
                    }
                });
    }

    /**
     * Scans a photo URI asynchronously for both QR/VietQR/Phishing payloads and its 6-color
     * Median-Cut palette, then opens the interactive Aurora result sheet.
     */
    public static void inspectUriForQrAndPaletteAsync(Activity activity, Uri uri, String displayName) {
        if (activity == null || uri == null) return;
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Scanning QR / VietQR & extracting 6-color palette…",
                        "Đang quét mã QR / VietQR & trích 6 màu chủ đạo…"),
                Toast.LENGTH_SHORT).show();

        new Thread(() -> {
            Bitmap bmp = PhotosPrivacyStudioEngine.decodeBoundedBitmap(appCtx, uri, MAX_DECODE_SIDE);
            if (bmp == null) {
                activity.runOnUiThread(() -> Toast.makeText(activity,
                        PhotosI18n.t("Could not decode image", "Không thể đọc ảnh đã chọn"),
                        Toast.LENGTH_SHORT).show());
                return;
            }
            int w = bmp.getWidth();
            int h = bmp.getHeight();
            int[] pixels = new int[w * h];
            bmp.getPixels(pixels, 0, w, 0, 0, w, h);

            String qrText = decodeQrFromArgb(pixels, w, h);
            QrAnalysis analysis = qrText != null ? analyzePayload(qrText) : null;
            if (analysis != null) {
                PhotosHooks.recordHit("qr_offline_decoded");
            }
            List<PaletteSwatch> swatches = extractMedianCutPalette(pixels, w, h, 6);

            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) {
                    bmp.recycle();
                    return;
                }
                showInspectionSheet(activity, uri, bmp, displayName, analysis, swatches);
            });
        }, "PhotosX0R-QrPalette").start();
    }

    private static void showInspectionSheet(Activity activity, Uri sourceUri, Bitmap previewBmp,
            String displayName, QrAnalysis qr, List<PaletteSwatch> swatches) {
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(activity, 4);
        body.setPadding(pad, pad, pad, pad);

        // QR / VietQR Section
        TextView qrHeader = new TextView(activity);
        qrHeader.setText(qr != null
                ? ("QR [" + qr.kind + "]")
                : PhotosI18n.t("QR Code: Not detected in image", "Mã QR: Không thấy mã QR rõ nét trong ảnh"));
        qrHeader.setTextColor(qr != null ? 0xFF38BDF8 : 0xFF94A3B8);
        qrHeader.setTypeface(Typeface.DEFAULT_BOLD);
        qrHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        body.addView(qrHeader);

        if (qr != null) {
            TextView qrDetail = new TextView(activity);
            qrDetail.setText(formatQrAnalysisText(qr));
            qrDetail.setTextColor(0xFFF1F5F9);
            qrDetail.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            qrDetail.setPadding(0, dp(activity, 4), 0, dp(activity, 10));
            body.addView(qrDetail);
        }

        // 6-Color Palette Strip
        if (swatches != null && !swatches.isEmpty()) {
            TextView palHeader = new TextView(activity);
            palHeader.setText(PhotosI18n.t("Dominant 6-Color Palette (tap swatch to copy #HEX)",
                    "Bảng 6 màu chủ đạo (chạm từng ô để sao chép #HEX)"));
            palHeader.setTextColor(0xFFE2E8F0);
            palHeader.setTypeface(Typeface.DEFAULT_BOLD);
            palHeader.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            palHeader.setPadding(0, dp(activity, 6), 0, dp(activity, 6));
            body.addView(palHeader);

            LinearLayout row1 = new LinearLayout(activity);
            row1.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout row2 = new LinearLayout(activity);
            row2.setOrientation(LinearLayout.HORIZONTAL);
            row2.setPadding(0, dp(activity, 6), 0, dp(activity, 8));

            for (int i = 0; i < Math.min(6, swatches.size()); i++) {
                final PaletteSwatch sw = swatches.get(i);
                TextView chip = new TextView(activity);
                chip.setText(sw.hex + "\n" + String.format(Locale.US, "%.0f%%", sw.percent));
                chip.setGravity(Gravity.CENTER);
                chip.setTextColor(sw.lightText ? 0xFFF8FAFC : 0xFF0F172A);
                chip.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
                chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
                chip.setPadding(dp(activity, 6), dp(activity, 10), dp(activity, 6), dp(activity, 10));
                GradientDrawable bg = new GradientDrawable();
                bg.setColor(sw.rgb);
                bg.setCornerRadius(dp(activity, 10));
                chip.setBackground(bg);
                chip.setOnClickListener(v -> copyText(activity, sw.hex));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (i % 3 != 2) lp.setMarginEnd(dp(activity, 6));
                (i < 3 ? row1 : row2).addView(chip, lp);
            }
            body.addView(row1);
            if (swatches.size() > 3) body.addView(row2);
        }

        String primaryLbl;
        Runnable primaryAct;
        if (qr != null && qr.vietQr != null && !qr.vietQr.accountNumber.isEmpty()) {
            primaryLbl = PhotosI18n.t("Copy STK", "Chép số TK");
            primaryAct = () -> copyText(activity, qr.vietQr.accountNumber);
        } else if (qr != null) {
            primaryLbl = PhotosI18n.t("Copy QR", "Chép mã QR");
            primaryAct = () -> copyText(activity, qr.rawPayload);
        } else {
            primaryLbl = PhotosI18n.t("Copy 6 #HEX", "Chép 6 #HEX");
            primaryAct = () -> copyText(activity, joinPaletteHex(swatches));
        }

        String secondaryLbl = (previewBmp != null && swatches != null && !swatches.isEmpty())
                ? PhotosI18n.t("Export Card", "Xuất thẻ màu")
                : null;
        Runnable secondaryAct = (previewBmp != null && swatches != null && !swatches.isEmpty())
                ? () -> exportPaletteCardAsync(activity, sourceUri, displayName, swatches)
                : null;

        String neutralLbl = (qr != null && "URL".equals(qr.kind) && qr.phishingWarnings.isEmpty())
                ? PhotosI18n.t("Open Link", "Mở link")
                : (qr != null && swatches != null && !swatches.isEmpty()
                        ? PhotosI18n.t("Copy #HEX", "Chép #HEX")
                        : null);
        Runnable neutralAct = (qr != null && "URL".equals(qr.kind) && qr.phishingWarnings.isEmpty())
                ? () -> {
                    try {
                        Intent view = new Intent(Intent.ACTION_VIEW, Uri.parse(qr.rawPayload));
                        view.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        activity.startActivity(view);
                    } catch (Throwable ignored) {
                    }
                }
                : (qr != null && swatches != null && !swatches.isEmpty()
                        ? () -> copyText(activity, joinPaletteHex(swatches))
                        : null);

        PhotosAuroraModal.showCustomView(activity,
                PhotosI18n.t("QR / VietQR & Palette", "Kết quả QR / VietQR & Màu"),
                displayName != null ? displayName : "Photos Aurora",
                body,
                primaryLbl, () -> {
                    primaryAct.run();
                    if (previewBmp != null && !previewBmp.isRecycled()) previewBmp.recycle();
                },
                secondaryLbl, () -> {
                    if (secondaryAct != null) secondaryAct.run();
                    if (previewBmp != null && !previewBmp.isRecycled()) previewBmp.recycle();
                },
                neutralLbl, () -> {
                    if (neutralAct != null) neutralAct.run();
                    if (previewBmp != null && !previewBmp.isRecycled()) previewBmp.recycle();
                });
    }

    private static void exportPaletteCardAsync(Activity activity, Uri sourceUri,
            String displayName, List<PaletteSwatch> swatches) {
        if (sourceUri == null) return;
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        new Thread(() -> {
            Bitmap src = PhotosPrivacyStudioEngine.decodeBoundedBitmap(appCtx, sourceUri, 1600);
            Bitmap card = null;
            try {
                card = renderPaletteCardBitmap(src, swatches, displayName);
                byte[] clean = PhotosPrivacyStudioEngine.compressAndScrubCleanJpeg(card, 93);
                String name = "PhotosX0R_Palette_" + System.currentTimeMillis() + ".jpg";
                Uri saved = clean != null
                        ? PhotosMotionPhotoEngine.saveToPublicMediaStore(appCtx, clean, "image/jpeg", name, false)
                        : null;
                activity.runOnUiThread(() -> Toast.makeText(activity,
                        saved != null
                                ? PhotosI18n.t("Saved Palette Card: " + name, "Đã xuất thẻ bảng màu: " + name)
                                : PhotosI18n.t("Palette export failed", "Xuất thẻ màu thất bại"),
                        Toast.LENGTH_LONG).show());
            } finally {
                if (card != null && !card.isRecycled()) card.recycle();
                if (src != null && !src.isRecycled()) src.recycle();
            }
        }, "PhotosX0R-PaletteCard").start();
    }

    public static String formatQrAnalysisText(QrAnalysis qr) {
        if (qr == null) return "";
        StringBuilder sb = new StringBuilder();
        if ("VIETQR".equals(qr.kind) && qr.vietQr != null) {
            VietQrInfo v = qr.vietQr;
            sb.append(PhotosI18n.t("Bank: ", "Ngân hàng: ")).append(v.bankName).append('\n');
            if (!v.accountNumber.isEmpty()) {
                sb.append(PhotosI18n.t("Account: ", "Số tài khoản: ")).append(v.accountNumber).append('\n');
            }
            if (!v.amountVnd.isEmpty()) {
                sb.append(PhotosI18n.t("Amount: ", "Số tiền: ")).append(v.amountVnd).append(" VND\n");
            }
            if (!v.transferMemo.isEmpty()) {
                sb.append(PhotosI18n.t("Memo: ", "Nội dung CK: ")).append(v.transferMemo).append('\n');
            }
            sb.append("CRC-16/EMVCo: ").append(v.validCrc ? "VALID ✓" : "INVALID ⚠");
        } else if ("WIFI".equals(qr.kind) && qr.wifi != null) {
            sb.append("SSID: ").append(qr.wifi.ssid).append('\n');
            sb.append(PhotosI18n.t("Password: ", "Mật khẩu: ")).append(qr.wifi.password).append('\n');
            sb.append(PhotosI18n.t("Security: ", "Bảo mật: ")).append(qr.wifi.security);
        } else {
            sb.append(qr.rawPayload);
        }
        if (!qr.phishingWarnings.isEmpty()) {
            sb.append('\n').append(PhotosI18n.t("⚠ SECURITY WARNINGS:", "⚠ CẢNH BÁO BẢO MẬT:"));
            for (String w : qr.phishingWarnings) {
                sb.append("\n • ").append(w);
            }
        }
        return sb.toString();
    }

    public static String joinPaletteHex(List<PaletteSwatch> swatches) {
        if (swatches == null || swatches.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < swatches.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(swatches.get(i).hex);
        }
        return sb.toString();
    }

    private static void copyText(Activity activity, String text) {
        if (activity == null || text == null || text.isEmpty()) return;
        try {
            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("Photos Aurora", text));
                Toast.makeText(activity,
                        PhotosI18n.t("Copied: " + text, "Đã chép: " + text),
                        Toast.LENGTH_SHORT).show();
            }
        } catch (Throwable ignored) {
        }
    }

    private static int dp(Context ctx, int v) {
        return Math.round(v * ctx.getResources().getDisplayMetrics().density);
    }
}
