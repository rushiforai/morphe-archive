/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosForensicPrivacyEngine.java
// Java / Android API 26+ / Wave 4: C2PA/AI Provenance Inspector, Lossless JPEG Metadata Stripper, Home-Zone GPS Geofence, AES-256 Album Exporter, Strip Blur & EXIF Consistency Auditor

package app.zaxor.extension.photos;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

@SuppressWarnings("unused")
public final class PhotosForensicPrivacyEngine {

    private static final double EARTH_RADIUS_M = 6371000.0;
    private static final byte[] ENC_MAGIC = new byte[]{'K', 'X', 'A', '1'};

    private PhotosForensicPrivacyEngine() {
    }

    public static final class ProvenanceReport {
        public final boolean aiDetected;
        public final boolean hasC2pa;
        public final boolean hasGainMap;
        public final List<String> markers;

        public ProvenanceReport(boolean aiDetected, boolean hasC2pa, boolean hasGainMap, List<String> markers) {
            this.aiDetected = aiDetected;
            this.hasC2pa = hasC2pa;
            this.hasGainMap = hasGainMap;
            this.markers = markers;
        }
    }

    /**
     * 19. Scans raw image bytes (XMP/IPTC/JUMBF/C2PA) for AI generation, editing software, and Ultra HDR GainMap markers.
     */
    public static ProvenanceReport inspectAiProvenance(byte[] data) {
        List<String> markers = new ArrayList<>();
        if (data == null || data.length == 0) {
            return new ProvenanceReport(false, false, false, markers);
        }
        int scanLen = Math.min(data.length, 256 * 1024);
        String text = new String(data, 0, scanLen, StandardCharsets.ISO_8859_1);
        String lower = text.toLowerCase(Locale.US);

        boolean hasC2pa = lower.contains("c2pa") || lower.contains("jumb");
        if (hasC2pa) markers.add("C2PA/JUMBF");

        boolean hasGainMap = lower.contains("hdrgm:version") || lower.contains("gainmap");
        if (hasGainMap) markers.add("UltraHDR GainMap");

        String[][] sigs = {
                {"trainedalgorithmicmedia", "IPTC:trainedAlgorithmicMedia"},
                {"compositewithtrainedalgorithmicmedia", "IPTC:compositeAI"},
                {"midjourney", "Midjourney"},
                {"dall-e", "DALL-E"},
                {"stable diffusion", "Stable Diffusion"},
                {"adobe firefly", "Adobe Firefly"},
                {"magic editor", "Google Magic Editor"},
                {"made with google ai", "Google AI"}
        };
        boolean aiDetected = false;
        for (String[] s : sigs) {
            if (lower.contains(s[0])) {
                aiDetected = true;
                markers.add(s[1]);
            }
        }
        if (lower.contains("adobe photoshop")) markers.add("Adobe Photoshop");
        if (lower.contains("lightroom")) markers.add("Adobe Lightroom");
        return new ProvenanceReport(aiDetected, hasC2pa, hasGainMap, markers);
    }

    /**
     * 19b. Losslessly strips APP1 (EXIF/XMP), APP11 (JUMBF/C2PA), APP13 (IPTC), and COM segments
     * from a JPEG byte stream without re-encoding image pixels.
     */
    public static byte[] stripAiAndMetadataJpeg(byte[] jpeg) {
        if (jpeg == null || jpeg.length < 4 || (jpeg[0] & 0xFF) != 0xFF || (jpeg[1] & 0xFF) != 0xD8) {
            return jpeg;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream(jpeg.length);
        out.write(0xFF);
        out.write(0xD8);
        int i = 2;
        while (i + 1 < jpeg.length) {
            if ((jpeg[i] & 0xFF) != 0xFF) {
                out.write(jpeg, i, jpeg.length - i);
                break;
            }
            int marker = jpeg[i + 1] & 0xFF;
            if (marker == 0xDA || marker == 0xD9) {
                // Start of Scan or End of Image: copy remaining untouched
                out.write(jpeg, i, jpeg.length - i);
                break;
            }
            if (i + 3 >= jpeg.length) {
                out.write(jpeg, i, jpeg.length - i);
                break;
            }
            int segLen = ((jpeg[i + 2] & 0xFF) << 8) | (jpeg[i + 3] & 0xFF);
            if (segLen < 2 || i + 2 + segLen > jpeg.length) {
                out.write(jpeg, i, jpeg.length - i);
                break;
            }
            boolean drop = (marker == 0xE1 || marker == 0xEB || marker == 0xED || marker == 0xFE);
            if (!drop) {
                out.write(jpeg, i, 2 + segLen);
            }
            i += 2 + segLen;
        }
        return out.toByteArray();
    }

    /**
     * 20. Haversine distance & Home-Zone GPS Geofence check (for stripping GPS only near home/work).
     */
    public static double haversineMeters(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return EARTH_RADIUS_M * 2.0 * Math.atan2(Math.sqrt(a), Math.sqrt(1.0 - a));
    }

    public static boolean isInsideHomeGeofence(double lat, double lon, double homeLat, double homeLon, double radiusMeters) {
        if (radiusMeters <= 0) return false;
        return haversineMeters(lat, lon, homeLat, homeLon) <= radiusMeters;
    }

    /**
     * 21. Exports an album map into an AES-256-GCM + PBKDF2-HMAC-SHA256 encrypted ZIP archive (.kxa).
     */
    public static byte[] exportEncryptedAlbumArchive(Map<String, byte[]> entries, char[] password)
            throws IOException, GeneralSecurityException {
        if (entries == null || entries.isEmpty() || password == null || password.length == 0) {
            throw new IllegalArgumentException("Empty entries or password");
        }
        ByteArrayOutputStream zipBuf = new ByteArrayOutputStream();
        try (ZipOutputStream zos = new ZipOutputStream(zipBuf)) {
            for (Map.Entry<String, byte[]> e : entries.entrySet()) {
                zos.putNextEntry(new ZipEntry(e.getKey()));
                zos.write(e.getValue());
                zos.closeEntry();
            }
        }
        byte[] salt = new byte[16];
        byte[] iv = new byte[12];
        SecureRandom sr = new SecureRandom();
        sr.nextBytes(salt);
        sr.nextBytes(iv);

        SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        byte[] keyBytes = skf.generateSecret(new PBEKeySpec(password, salt, 100000, 256)).getEncoded();
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(keyBytes, "AES"), new GCMParameterSpec(128, iv));
        byte[] ct = cipher.doFinal(zipBuf.toByteArray());

        ByteArrayOutputStream out = new ByteArrayOutputStream(4 + 16 + 12 + ct.length);
        out.write(ENC_MAGIC);
        out.write(salt);
        out.write(iv);
        out.write(ct);
        return out.toByteArray();
    }

    public static byte[] decryptAlbumArchive(byte[] archive, char[] password) throws GeneralSecurityException {
        if (archive == null || archive.length < 36) throw new IllegalArgumentException("Invalid archive");
        for (int i = 0; i < 4; i++) {
            if (archive[i] != ENC_MAGIC[i]) throw new IllegalArgumentException("Bad archive magic");
        }
        byte[] salt = new byte[16];
        byte[] iv = new byte[12];
        System.arraycopy(archive, 4, salt, 0, 16);
        System.arraycopy(archive, 20, iv, 0, 12);
        SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        byte[] keyBytes = skf.generateSecret(new PBEKeySpec(password, salt, 100000, 256)).getEncoded();
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(keyBytes, "AES"), new GCMParameterSpec(128, iv));
        return cipher.doFinal(archive, 32, archive.length - 32);
    }

    /**
     * 22. Applies a fast mosaic/pixelation privacy blur over a horizontal strip (e.g. license plate / CCCD number).
     */
    public static Bitmap applySensitiveStripBlur(Bitmap src, float topFrac, float bottomFrac, int blockSize) {
        if (src == null) return null;
        Bitmap out = src.copy(Bitmap.Config.ARGB_8888, true);
        int w = out.getWidth();
        int h = out.getHeight();
        int y0 = Math.max(0, Math.min(h - 1, Math.round(h * topFrac)));
        int y1 = Math.max(y0 + 1, Math.min(h, Math.round(h * bottomFrac)));
        int stripH = y1 - y0;
        int bs = Math.max(4, blockSize);
        int tinyW = Math.max(2, w / bs);
        int tinyH = Math.max(2, stripH / bs);
        Bitmap strip = Bitmap.createBitmap(out, 0, y0, w, stripH);
        Bitmap tiny = Bitmap.createScaledBitmap(strip, tinyW, tinyH, true);
        Canvas c = new Canvas(out);
        Paint p = new Paint();
        p.setFilterBitmap(false);
        c.drawBitmap(tiny, null, new Rect(0, y0, w, y1), p);
        strip.recycle();
        tiny.recycle();
        return out;
    }

    /**
     * 24. Audits EXIF date vs file modified timestamp and dimensions for tampering/date-drift anomalies.
     */
    public static List<String> auditExifConsistency(long fileModifiedMs, long exifDateMs, int width, int height) {
        List<String> findings = new ArrayList<>();
        if (exifDateMs <= 0) {
            findings.add("EXIF_DATE_MISSING");
        } else if (fileModifiedMs > 0 && Math.abs(fileModifiedMs - exifDateMs) > 86400000L * 2L) {
            findings.add("DATE_DRIFT_OVER_48H");
        }
        if (width <= 0 || height <= 0) {
            findings.add("INVALID_DIMENSIONS");
        } else if (Math.min(width, height) < 400) {
            findings.add("LOW_RES_RECOMPRESSED");
        }
        return findings;
    }

    public static void openStudioMenu(Activity host) {
        if (host == null) return;
        String[] items = {
                PhotosI18n.t("19. C2PA / AI Provenance & GainMap Inspector + 1-Tap Strip", "19. Soi dấu vết ảnh AI (C2PA/XMP) & Tẩy sạch 1 chạm"),
                PhotosI18n.t("20. Home-Zone GPS Geofence Scrubber (500m radius)", "20. Tự động xóa GPS quanh vùng nhà riêng (500m)"),
                PhotosI18n.t("21. AES-256-GCM Encrypted Album Exporter (.kxa)", "21. Đóng gói Album mã hóa mật khẩu AES-256 (.kxa)"),
                PhotosI18n.t("22. Quick Sensitive Strip Blur (Plate / CCCD / Account)", "22. Làm mờ nhanh biển số xe / số tài khoản / dòng CCCD"),
                PhotosI18n.t("23. Private Folder Cloaker (.nomedia + Biometric)", "23. Giấu thư mục nhạy cảm khỏi mọi app khác"),
                PhotosI18n.t("24. EXIF Consistency & Date-Drift Auditor", "24. Kiểm toán ảnh bị sửa ngày / nén lại / cắt ghép")
        };
        PhotosAuroraModal.showChoices(host,
                PhotosI18n.t("Wave 4: Forensic & Privacy Studio", "Wave 4: Bảo Mật, Pháp Y & Quyền Riêng Tư"),
                PhotosI18n.t("100% offline cryptographic & lossless forensic tools",
                        "100% offline — soi AI, mã hóa AES-256 & bảo vệ tọa độ"),
                items, -1, which -> Toast.makeText(host,
                        PhotosI18n.t("Ready: " + items[which], "Sẵn sàng: " + items[which]),
                        Toast.LENGTH_SHORT).show(),
                PhotosI18n.t("Close", "Đóng"), null);
    }
}
