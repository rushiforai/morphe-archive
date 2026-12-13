/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosReceiptAndForensicEngine.java
// Java / Android API 26+ / Offline Receipt & Warranty Ledger (+ PDF Export) & JPEG DQT Quality + ELA Forensic Auditor

package app.zaxor.extension.photos;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.provider.MediaStore;
import android.text.InputType;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 100% clean-room offline utility engines:
 * <ul>
 *   <li><b>#3 Offline Receipt, Bank Transfer &amp; Warranty Vault:</b> Isolates banking transfer
 *       screenshots, invoices, VietQR bills, and warranty cards into a searchable local ledger with
 *       amount, merchant, warranty expiry alerts (&lt;= 30 days / expired), and 1-tap A4 PDF summary
 *       export via Android {@link PdfDocument}.</li>
 *   <li><b>#4 JPEG DQT Quantization Quality &amp; Error Level Analysis (ELA) Forensic Auditor:</b>
 *       Parses ITU-T T.81 {@code DQT (0xFFDB)} luminance tables to estimate original JPEG quality
 *       (1–100%), detects messenger/social recompression &amp; edit software tags, and generates a
 *       visual Error Level Analysis (ELA) heatmap highlighting resaved/edited regions offline.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class PhotosReceiptAndForensicEngine {

    public static final int REQ_PICK_FORENSIC_PHOTO = 7436;
    public static final int REQ_PICK_RECEIPT_PHOTO = 7437;

    // Standard IJG Annex K luminance quantization table (Q=50 baseline)
    private static final int[] IJG_LUMA_50 = {
            16, 11, 10, 16, 24, 40, 51, 61,
            12, 12, 14, 19, 26, 58, 60, 55,
            14, 13, 16, 24, 40, 57, 69, 56,
            14, 17, 22, 29, 51, 87, 80, 62,
            18, 22, 37, 56, 68, 109, 103, 77,
            24, 35, 55, 64, 81, 104, 113, 92,
            49, 64, 78, 87, 103, 121, 120, 101,
            72, 92, 95, 98, 112, 100, 103, 99
    };

    public static final class ReceiptEntry {
        public final String mediaName;
        public final String merchant;
        public final String amountText;
        public final String warrantyExpiryYmd; // yyyy-MM-dd or ""
        public final long addedEpochMs;

        public ReceiptEntry(String mediaName, String merchant, String amountText,
                String warrantyExpiryYmd, long addedEpochMs) {
            this.mediaName = mediaName != null ? mediaName.trim() : "";
            this.merchant = merchant != null ? merchant.trim() : "";
            this.amountText = amountText != null ? amountText.trim() : "";
            this.warrantyExpiryYmd = warrantyExpiryYmd != null ? warrantyExpiryYmd.trim() : "";
            this.addedEpochMs = addedEpochMs > 0L ? addedEpochMs : System.currentTimeMillis();
        }
    }

    public static final class DqtForensicReport {
        public final boolean validJpeg;
        public final int estimatedQuality; // 1..100 or -1
        public final int dqtTableCount;
        public final boolean likelySocialRecompressed;
        public final String editSoftwareTag;
        public final double elaMeanDelta;
        public final double elaMaxDelta;

        public DqtForensicReport(boolean validJpeg, int estimatedQuality, int dqtTableCount,
                boolean likelySocialRecompressed, String editSoftwareTag,
                double elaMeanDelta, double elaMaxDelta) {
            this.validJpeg = validJpeg;
            this.estimatedQuality = estimatedQuality;
            this.dqtTableCount = dqtTableCount;
            this.likelySocialRecompressed = likelySocialRecompressed;
            this.editSoftwareTag = editSoftwareTag != null ? editSoftwareTag : "";
            this.elaMeanDelta = elaMeanDelta;
            this.elaMaxDelta = elaMaxDelta;
        }
    }

    public static final class ElaResult {
        public final Bitmap heatmap;
        public final double meanDelta;
        public final double maxDelta;

        public ElaResult(Bitmap heatmap, double meanDelta, double maxDelta) {
            this.heatmap = heatmap;
            this.meanDelta = meanDelta;
            this.maxDelta = maxDelta;
        }
    }

    private PhotosReceiptAndForensicEngine() {
    }

    // -------------------------------------------------------------------------
    // 1. Pure Deterministic DQT Quality Estimator, ELA Math & Receipt Ledger
    // -------------------------------------------------------------------------

    /**
     * Parses ITU-T T.81 {@code DQT (0xFFDB)} segments inside a JPEG byte stream and estimates the
     * effective IJG compression quality ({@code 1..100}) directly from the luminance quantization
     * table (Table ID 0).
     */
    public static DqtForensicReport analyzeJpegDqt(byte[] jpeg) {
        if (jpeg == null || jpeg.length < 16 || (jpeg[0] & 0xFF) != 0xFF || (jpeg[1] & 0xFF) != 0xD8) {
            return new DqtForensicReport(false, -1, 0, false, "", 0.0, 0.0);
        }
        int pos = 2;
        int len = jpeg.length;
        int tableCount = 0;
        int[] lumaTable = null;
        String software = "";

        while (pos < len - 1) {
            if ((jpeg[pos] & 0xFF) != 0xFF) break;
            while (pos < len && (jpeg[pos] & 0xFF) == 0xFF) pos++;
            if (pos >= len) break;
            int marker = jpeg[pos++] & 0xFF;
            if (marker == 0xDA || marker == 0xD9) break;
            if (marker == 0x01 || (marker >= 0xD0 && marker <= 0xD8)) continue;
            if (pos + 2 > len) break;
            int segLen = ((jpeg[pos] & 0xFF) << 8) | (jpeg[pos + 1] & 0xFF);
            if (segLen < 2 || pos + segLen > len) break;

            if (marker == 0xDB) {
                int p = pos + 2;
                int segEnd = pos + segLen;
                while (p < segEnd) {
                    int pqTq = jpeg[p++] & 0xFF;
                    int precision = (pqTq >>> 4) & 0x0F; // 0 = 8-bit, 1 = 16-bit
                    int tableId = pqTq & 0x0F;
                    int entryBytes = (precision == 0) ? 64 : 128;
                    if (p + entryBytes > segEnd) break;
                    tableCount++;
                    if (tableId == 0 && lumaTable == null) {
                        lumaTable = new int[64];
                        for (int i = 0; i < 64; i++) {
                            if (precision == 0) {
                                lumaTable[i] = jpeg[p + i] & 0xFF;
                            } else {
                                lumaTable[i] = ((jpeg[p + i * 2] & 0xFF) << 8) | (jpeg[p + i * 2 + 1] & 0xFF);
                            }
                        }
                    }
                    p += entryBytes;
                }
            } else if (marker == 0xE1 && software.isEmpty()) {
                String slice = new String(jpeg, pos + 2, Math.min(segLen - 2, 4096), StandardCharsets.ISO_8859_1);
                software = detectKnownEditorSoftware(slice);
            }
            pos += segLen;
        }

        int estQ = estimateQualityFromLumaTable(lumaTable);
        boolean likelyRecompressed = estQ > 0 && estQ <= 82;
        return new DqtForensicReport(true, estQ, tableCount, likelyRecompressed, software, 0.0, 0.0);
    }

    /** Estimates IJG quality (1..100) by comparing luminance DQT entries against IJG Annex K baseline. */
    public static int estimateQualityFromLumaTable(int[] luma64) {
        if (luma64 == null || luma64.length < 64) return -1;
        // Find best-fit IJG quality Q in 1..100 minimizing L1 distance over non-DC coefficients
        int bestQ = 85;
        long bestErr = Long.MAX_VALUE;
        for (int q = 1; q <= 100; q++) {
            int scale = (q < 50) ? (5000 / q) : (200 - 2 * q);
            long err = 0L;
            for (int i = 1; i < 64; i++) {
                int expected = (IJG_LUMA_50[i] * scale + 50) / 100;
                if (expected < 1) expected = 1;
                if (expected > 255) expected = 255;
                err += Math.abs(luma64[i] - expected);
            }
            if (err < bestErr) {
                bestErr = err;
                bestQ = q;
            }
        }
        return bestQ;
    }

    private static String detectKnownEditorSoftware(String ascii) {
        if (ascii == null || ascii.isEmpty()) return "";
        String[] markers = {
                "Adobe Photoshop", "Lightroom", "Snapseed", "GIMP", "Canva",
                "PicsArt", "Meitu", "CapCut", "Polarr", "VSCO", "KazeXor", "Google"
        };
        for (String m : markers) {
            if (ascii.contains(m)) return m;
        }
        return "";
    }

    /**
     * Pure deterministic Error Level Analysis pixel diff calculator between original and reference
     * recompressed ARGB arrays. Returns {@code [meanDelta, maxDelta]} and writes amplified heatmap
     * pixels into {@code outHeatmapArgb}.
     */
    public static double[] computeElaMetricsAndPixels(int[] origArgb, int[] recompArgb, int[] outHeatmapArgb, int gain) {
        if (origArgb == null || recompArgb == null || outHeatmapArgb == null) return new double[]{0.0, 0.0};
        int n = Math.min(origArgb.length, Math.min(recompArgb.length, outHeatmapArgb.length));
        if (n <= 0) return new double[]{0.0, 0.0};
        int mult = Math.max(1, Math.min(30, gain));
        double sum = 0.0;
        double max = 0.0;
        for (int i = 0; i < n; i++) {
            int a = origArgb[i];
            int b = recompArgb[i];
            int dr = Math.abs(((a >> 16) & 0xFF) - ((b >> 16) & 0xFF));
            int dg = Math.abs(((a >> 8) & 0xFF) - ((b >> 8) & 0xFF));
            int db = Math.abs((a & 0xFF) - (b & 0xFF));
            double d = (dr + dg + db) / 3.0;
            sum += d;
            if (d > max) max = d;
            int hr = Math.min(255, dr * mult);
            int hg = Math.min(255, dg * mult);
            int hb = Math.min(255, db * mult);
            outHeatmapArgb[i] = 0xFF000000 | (hr << 16) | (hg << 8) | hb;
        }
        return new double[]{sum / n, max};
    }

    /** Heuristic classifier detecting banking receipts, VietQR bills, invoices &amp; warranty screenshots. */
    public static boolean isLikelyReceiptOrBillCandidate(String displayName, String folderName, int width, int height) {
        String lower = ((displayName != null ? displayName : "") + " " + (folderName != null ? folderName : ""))
                .toLowerCase(Locale.ROOT);
        if (lower.contains("bill") || lower.contains("receipt") || lower.contains("invoice")
                || lower.contains("hoadon") || lower.contains("chuyenkhoan") || lower.contains("vietqr")
                || lower.contains("baohanh") || lower.contains("vcb") || lower.contains("mbbank")
                || lower.contains("techcombank") || lower.contains("momo") || lower.contains("zalopay")
                || lower.contains("bidv") || lower.contains("acb") || lower.contains("tpbank")) {
            return true;
        }
        boolean isScreenshot = PhotosStorageHygieneEngine.isScreenshotMatch(folderName, displayName);
        if (isScreenshot && width > 0 && height > 0) {
            float aspect = (float) height / Math.max(1, width);
            return aspect >= 1.65f; // Tall portrait banking/receipt screenshot
        }
        return false;
    }

    /** Computes days remaining until a {@code yyyy-MM-dd} warranty expiry date ({@code Integer.MIN_VALUE} if unset/invalid). */
    public static int daysUntilWarrantyExpiry(String ymd, long nowMs) {
        if (ymd == null || !ymd.trim().matches("\\d{4}-\\d{2}-\\d{2}")) return Integer.MIN_VALUE;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            sdf.setLenient(false);
            Date d = sdf.parse(ymd.trim());
            if (d == null) return Integer.MIN_VALUE;
            return (int) Math.floor((d.getTime() - nowMs) / 86_400_000.0);
        } catch (Throwable ignored) {
            return Integer.MIN_VALUE;
        }
    }

    public static List<ReceiptEntry> parseReceiptLedgerJson(String json) {
        List<ReceiptEntry> out = new ArrayList<>();
        if (json == null || json.trim().isEmpty()) return out;
        try {
            JSONArray arr = new JSONArray(json.trim());
            for (int i = 0; i < arr.length() && i < 200; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                out.add(new ReceiptEntry(
                        o.optString("media", ""),
                        o.optString("merchant", ""),
                        o.optString("amount", ""),
                        o.optString("expiry", ""),
                        o.optLong("ts", 0L)
                ));
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    public static String serializeReceiptLedgerJson(List<ReceiptEntry> entries) {
        try {
            JSONArray arr = new JSONArray();
            if (entries != null) {
                for (int i = 0; i < entries.size() && i < 200; i++) {
                    ReceiptEntry e = entries.get(i);
                    if (e == null) continue;
                    JSONObject o = new JSONObject();
                    o.put("media", e.mediaName);
                    o.put("merchant", e.merchant);
                    o.put("amount", e.amountText);
                    o.put("expiry", e.warrantyExpiryYmd);
                    o.put("ts", e.addedEpochMs);
                    arr.put(o);
                }
            }
            return arr.toString();
        } catch (Throwable ignored) {
            return "[]";
        }
    }

    // -------------------------------------------------------------------------
    // 2. Interactive Receipt Vault & ELA Forensic Studios
    // -------------------------------------------------------------------------

    public static void openReceiptAndForensicStudio(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        List<ReceiptEntry> ledger = parseReceiptLedgerJson(PhotosSettings.getReceiptLedgerJson());
        int expiring = countExpiringWarranties(ledger, System.currentTimeMillis());

        String[] items = {
                PhotosI18n.t("1. JPEG DQT Quality & ELA Tamper Forensic Auditor (Pick Photo)",
                        "1. Soi Pháp Y Ảnh (Chất lượng DQT % & Bản đồ nhiệt ELA chỉnh sửa)"),
                PhotosI18n.t("2. Scan Local Receipts, Bank Transfers & Bills",
                        "2. Quét gom Hóa Đơn, Bill Chuyển Khoản & Phiếu Bảo Hành"),
                PhotosI18n.t("3. Add Receipt / Warranty Entry to Vault (" + ledger.size() + " saved)",
                        "3. Ghi sổ Hóa Đơn / Hạn Bảo Hành mới (" + ledger.size() + " mục đã lưu)"),
                PhotosI18n.t("4. View Saved Receipts & Warranty Alerts" + (expiring > 0 ? (" (" + expiring + " expiring!)") : ""),
                        "4. Xem Sổ Hóa Đơn & Cảnh Báo Hết Bảo Hành" + (expiring > 0 ? (" (" + expiring + " sắp hết!)") : "")),
                PhotosI18n.t("5. Export Expense & Warranty Summary Report (.PDF)",
                        "5. Xuất Báo Cáo Chi Tiêu & Bảo Hành (.PDF)")
        };

        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("Receipt Vault & ELA Forensics", "Ví Hóa Đơn & Soi Pháp Y ELA"),
                PhotosI18n.t("Offline DQT/ELA edit detector + personal receipt & warranty tracker",
                        "Phát hiện ảnh nén/chỉnh sửa ngoại tuyến + sổ theo dõi hóa đơn & bảo hành"),
                items, which -> {
                    if (which == 0 && activity instanceof PhotosSettingsActivity) {
                        ((PhotosSettingsActivity) activity).launchSafPickForensicPhoto();
                    } else if (which == 1) {
                        scanReceiptCandidatesAsync(activity);
                    } else if (which == 2 && activity instanceof PhotosSettingsActivity) {
                        ((PhotosSettingsActivity) activity).launchSafPickReceiptPhoto();
                    } else if (which == 3) {
                        showReceiptLedgerDialog(activity);
                    } else if (which == 4) {
                        exportReceiptLedgerPdfAsync(activity);
                    }
                });
    }

    public static int countExpiringWarranties(List<ReceiptEntry> entries, long nowMs) {
        int cnt = 0;
        for (ReceiptEntry e : entries) {
            int days = daysUntilWarrantyExpiry(e.warrantyExpiryYmd, nowMs);
            if (days != Integer.MIN_VALUE && days <= 30) cnt++;
        }
        return cnt;
    }

    public static void runForensicAuditForUriAsync(Activity activity, Uri uri, String displayName) {
        if (activity == null || uri == null) return;
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Running DQT quantization & ELA forensic heatmap…",
                        "Đang soi bảng DQT & vẽ bản đồ nhiệt pháp y ELA…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            Bitmap origBmp = null;
            Bitmap recompBmp = null;
            Bitmap heatmap = null;
            try {
                byte[] raw = readBounded(appCtx.getContentResolver(), uri, PhotosExifScrubber.MAX_JPEG_BYTES);
                if (raw == null || raw.length < 32) {
                    activity.runOnUiThread(() -> Toast.makeText(activity,
                            PhotosI18n.t("Unable to read image", "Không đọc được ảnh"), Toast.LENGTH_LONG).show());
                    return;
                }
                DqtForensicReport dqt = analyzeJpegDqt(raw);
                BitmapFactory.Options bounds = new BitmapFactory.Options();
                bounds.inJustDecodeBounds = true;
                BitmapFactory.decodeByteArray(raw, 0, raw.length, bounds);
                int sample = 1;
                int maxDim = Math.max(bounds.outWidth, bounds.outHeight);
                while ((maxDim / (sample * 2)) >= 480) sample *= 2;
                BitmapFactory.Options opts = new BitmapFactory.Options();
                opts.inSampleSize = sample;
                opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
                origBmp = BitmapFactory.decodeByteArray(raw, 0, raw.length, opts);
                if (origBmp == null) return;

                ByteArrayOutputStream bos = new ByteArrayOutputStream(raw.length / 2);
                origBmp.compress(Bitmap.CompressFormat.JPEG, 95, bos);
                byte[] recompBytes = bos.toByteArray();
                recompBmp = BitmapFactory.decodeByteArray(recompBytes, 0, recompBytes.length);
                if (recompBmp == null) return;

                int w = Math.min(origBmp.getWidth(), recompBmp.getWidth());
                int h = Math.min(origBmp.getHeight(), recompBmp.getHeight());
                int[] pA = new int[w * h];
                int[] pB = new int[w * h];
                int[] pOut = new int[w * h];
                origBmp.getPixels(pA, 0, w, 0, 0, w, h);
                recompBmp.getPixels(pB, 0, w, 0, 0, w, h);
                double[] metrics = computeElaMetricsAndPixels(pA, pB, pOut, 14);
                heatmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
                heatmap.setPixels(pOut, 0, w, 0, 0, w, h);

                final DqtForensicReport finalReport = new DqtForensicReport(
                        dqt.validJpeg, dqt.estimatedQuality, dqt.dqtTableCount,
                        dqt.likelySocialRecompressed, dqt.editSoftwareTag, metrics[0], metrics[1]);
                final Bitmap finalHeatmap = heatmap;
                heatmap = null; // transfer ownership to UI dialog
                PhotosHooks.recordHit("ela_forensic_audited");
                activity.runOnUiThread(() -> showForensicModal(activity, displayName, finalReport, finalHeatmap));
            } catch (Throwable e) {
                PhotosLogger.warn("Forensic audit failed", e);
            } finally {
                if (origBmp != null && !origBmp.isRecycled()) origBmp.recycle();
                if (recompBmp != null && !recompBmp.isRecycled()) recompBmp.recycle();
                if (heatmap != null && !heatmap.isRecycled()) heatmap.recycle();
            }
        }, "PhotosX0R-ForensicEla").start();
    }

    private static void showForensicModal(Activity activity, String name, DqtForensicReport r, Bitmap heatmap) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (heatmap != null && !heatmap.isRecycled()) heatmap.recycle();
            return;
        }
        boolean vi = PhotosI18n.isVietnamese();
        DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);

        if (heatmap != null) {
            ImageView iv = new ImageView(activity);
            iv.setImageBitmap(heatmap);
            iv.setAdjustViewBounds(true);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, Math.round(210 * dm.density));
            ilp.bottomMargin = Math.round(10 * dm.density);
            root.addView(iv, ilp);
        }

        String qText = r.estimatedQuality > 0 ? (r.estimatedQuality + "%") : "N/A (Non-JPEG)";
        String verdict;
        if (!r.editSoftwareTag.isEmpty()) {
            verdict = vi ? ("⚠️ Phát hiện dấu vết phần mềm chỉnh sửa: " + r.editSoftwareTag)
                    : ("⚠️ Edit software signature detected: " + r.editSoftwareTag);
        } else if (r.likelySocialRecompressed) {
            verdict = vi ? "⚠️ Ảnh khả năng cao đã bị nén lại qua Zalo / Messenger / Mạng xã hội"
                    : "⚠️ Likely recompressed by Messenger / Social app / Storage Saver";
        } else {
            verdict = vi ? "✓ Chất lượng nén cao (Gần sát ảnh gốc từ camera)"
                    : "✓ High quantization quality (Consistent with original camera capture)";
        }

        TextView tv = new TextView(activity);
        tv.setTextColor(0xFFF1F5F9);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tv.setText(String.format(Locale.US,
                vi ? "Chất lượng DQT ước tính: %s (%d bảng DQT)\nĐộ lệch ELA trung bình: %.2f · Cực đại: %.1f\nNhận định: %s\n\n(Vùng sáng rực trên bản đồ nhiệt ELA cho thấy vùng có mức nén khác biệt so với nền ảnh)"
                        : "Estimated DQT Quality: %s (%d DQT tables)\nELA Mean Delta: %.2f · Peak Delta: %.1f\nVerdict: %s\n\n(Brighter regions on the ELA heatmap indicate areas with distinct compression history)",
                qText, r.dqtTableCount, r.elaMeanDelta, r.elaMaxDelta, verdict));
        root.addView(tv);

        PhotosAuroraModal.showCustomView(activity,
                PhotosI18n.t("DQT & ELA Forensic Report", "Báo Cáo Pháp Y Ảnh (DQT & ELA)"),
                name != null ? name : "",
                root,
                PhotosI18n.t("Close", "Đóng"),
                () -> {
                    if (heatmap != null && !heatmap.isRecycled()) heatmap.recycle();
                },
                null, null, null, null);
    }

    public static void promptAddReceiptForMedia(Activity activity, String mediaName) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        PhotosAuroraModal.showInput(activity,
                PhotosI18n.t("Save Receipt / Warranty", "Lưu Sổ Hóa Đơn / Bảo Hành"),
                PhotosI18n.t("Format: Merchant | Amount | Expiry(yyyy-MM-dd)",
                        "Nhập dạng: Cửa hàng | Số tiền | Hạn BH (yyyy-MM-dd)"),
                "CellphoneS | 12,500,000d | 2027-12-11",
                "",
                InputType.TYPE_CLASS_TEXT,
                140,
                PhotosI18n.t("Save Entry", "Lưu vào ví"),
                raw -> {
                    String[] parts = raw.split("\\|");
                    String merchant = parts.length > 0 ? parts[0].trim() : raw.trim();
                    String amount = parts.length > 1 ? parts[1].trim() : "";
                    String expiry = parts.length > 2 ? parts[2].trim() : "";
                    if (merchant.isEmpty()) return;
                    List<ReceiptEntry> list = parseReceiptLedgerJson(PhotosSettings.getReceiptLedgerJson());
                    list.add(0, new ReceiptEntry(mediaName, merchant, amount, expiry, System.currentTimeMillis()));
                    PhotosSettings.setReceiptLedgerJson(serializeReceiptLedgerJson(list));
                    PhotosHooks.recordHit("receipt_vault_entry_saved");
                    Toast.makeText(activity,
                            PhotosI18n.t("Saved receipt: " + merchant, "Đã lưu sổ hóa đơn: " + merchant),
                            Toast.LENGTH_LONG).show();
                });
    }

    private static void showReceiptLedgerDialog(Activity activity) {
        List<ReceiptEntry> list = parseReceiptLedgerJson(PhotosSettings.getReceiptLedgerJson());
        if (list.isEmpty()) {
            PhotosAuroraModal.showMessage(activity,
                    PhotosI18n.t("Receipt & Warranty Vault", "Ví Hóa Đơn & Bảo Hành"),
                    PhotosI18n.t("0 saved entries", "Chưa có mục nào"),
                    PhotosI18n.t("Tap 'Add Receipt / Warranty Entry' to log bank transfers, bills, and warranty expiration dates.",
                            "Hãy chọn 'Ghi sổ Hóa Đơn / Hạn Bảo Hành mới' để lưu bill chuyển khoản và nhắc ngày hết bảo hành."),
                    false, PhotosI18n.t("Close", "Đóng"), null, null, null, null, null);
            return;
        }
        long now = System.currentTimeMillis();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(list.size(), 25); i++) {
            ReceiptEntry e = list.get(i);
            int days = daysUntilWarrantyExpiry(e.warrantyExpiryYmd, now);
            String badge = "";
            if (days != Integer.MIN_VALUE) {
                if (days < 0) badge = PhotosI18n.t(" [EXPIRED]", " [HẾT HẠN]");
                else if (days <= 30) badge = PhotosI18n.t(" [" + days + "d left!]", " [Còn " + days + " ngày!]");
                else badge = " [" + e.warrantyExpiryYmd + "]";
            }
            sb.append(i + 1).append(". ").append(e.merchant);
            if (!e.amountText.isEmpty()) sb.append(" — ").append(e.amountText);
            sb.append(badge);
            if (!e.mediaName.isEmpty()) sb.append("\n   📎 ").append(e.mediaName);
            sb.append('\n');
        }
        PhotosAuroraModal.showMessage(activity,
                PhotosI18n.t("Saved Receipts & Warranties (" + list.size() + ")",
                        "Sổ Hóa Đơn & Bảo Hành (" + list.size() + " mục)"),
                PhotosI18n.t("Stored locally & included in JSON backup", "Lưu ngoại tuyến & đồng bộ trong sao lưu JSON"),
                sb.toString().trim(), false,
                PhotosI18n.t("Export PDF", "Xuất .PDF"), () -> exportReceiptLedgerPdfAsync(activity),
                PhotosI18n.t("Close", "Đóng"), null, null, null);
    }

    private static void scanReceiptCandidatesAsync(Activity activity) {
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Scanning Screenshots & Downloads for bills/receipts…",
                        "Đang quét ảnh chụp bill chuyển khoản & hóa đơn…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            List<String> foundNames = new ArrayList<>();
            ContentResolver cr = appCtx.getContentResolver();
            String[] proj = {
                    MediaStore.Images.Media.DISPLAY_NAME,
                    MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
                    MediaStore.Images.Media.WIDTH,
                    MediaStore.Images.Media.HEIGHT
            };
            try (Cursor c = cr.query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, proj, null, null,
                    MediaStore.Images.Media.DATE_MODIFIED + " DESC")) {
                if (c != null) {
                    int nC = c.getColumnIndex(MediaStore.Images.Media.DISPLAY_NAME);
                    int bC = c.getColumnIndex(MediaStore.Images.Media.BUCKET_DISPLAY_NAME);
                    int wC = c.getColumnIndex(MediaStore.Images.Media.WIDTH);
                    int hC = c.getColumnIndex(MediaStore.Images.Media.HEIGHT);
                    int scanned = 0;
                    while (c.moveToNext() && scanned < 800 && foundNames.size() < 25) {
                        scanned++;
                        String n = nC >= 0 ? c.getString(nC) : "";
                        String b = bC >= 0 ? c.getString(bC) : "";
                        int w = wC >= 0 ? c.getInt(wC) : 0;
                        int h = hC >= 0 ? c.getInt(hC) : 0;
                        if (isLikelyReceiptOrBillCandidate(n, b, w, h)) {
                            foundNames.add(n + " (" + b + ")");
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
            activity.runOnUiThread(() -> {
                if (foundNames.isEmpty()) {
                    Toast.makeText(activity,
                            PhotosI18n.t("No bill/receipt screenshots detected", "Không phát hiện ảnh chụp bill/hóa đơn"),
                            Toast.LENGTH_LONG).show();
                    return;
                }
                String[] arr = foundNames.toArray(new String[0]);
                PhotosAuroraModal.showActions(activity,
                        PhotosI18n.t("Detected Bills & Receipts (" + arr.length + ")",
                                "Bill & Hóa Đơn Phát Hiện (" + arr.length + ")"),
                        PhotosI18n.t("Tap any bill to log Amount & Warranty Expiry into Vault",
                                "Chạm vào bill bất kỳ để ghi số tiền & hạn bảo hành vào sổ"),
                        arr, which -> promptAddReceiptForMedia(activity, arr[which]));
            });
        }, "PhotosX0R-ReceiptScan").start();
    }

    private static void exportReceiptLedgerPdfAsync(Activity activity) {
        final List<ReceiptEntry> list = parseReceiptLedgerJson(PhotosSettings.getReceiptLedgerJson());
        if (list.isEmpty()) {
            Toast.makeText(activity, PhotosI18n.t("Vault is empty", "Sổ hóa đơn đang trống"), Toast.LENGTH_SHORT).show();
            return;
        }
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        new Thread(() -> {
            PdfDocument pdf = new PdfDocument();
            try {
                PdfDocument.PageInfo info = new PdfDocument.PageInfo.Builder(595, 842, 1).create();
                PdfDocument.Page page = pdf.startPage(info);
                Canvas canvas = page.getCanvas();
                canvas.drawColor(Color.WHITE);
                Paint titleP = new Paint(Paint.ANTI_ALIAS_FLAG);
                titleP.setColor(0xFF0F172A);
                titleP.setTypeface(Typeface.DEFAULT_BOLD);
                titleP.setTextSize(18f);
                canvas.drawText("Photos Aurora — Offline Receipt & Warranty Ledger", 36f, 52f, titleP);

                Paint bodyP = new Paint(Paint.ANTI_ALIAS_FLAG);
                bodyP.setColor(0xFF1E293B);
                bodyP.setTextSize(11.5f);
                float y = 88f;
                for (int i = 0; i < Math.min(list.size(), 34); i++) {
                    ReceiptEntry e = list.get(i);
                    String line = String.format(Locale.US, "%02d. %s  |  %s  |  Exp: %s  (%s)",
                            i + 1, e.merchant, e.amountText,
                            e.warrantyExpiryYmd.isEmpty() ? "—" : e.warrantyExpiryYmd, e.mediaName);
                    canvas.drawText(line.length() > 92 ? line.substring(0, 92) : line, 36f, y, bodyP);
                    y += 21f;
                }
                pdf.finishPage(page);
                ByteArrayOutputStream bos = new ByteArrayOutputStream(8192);
                pdf.writeTo(bos);
                String name = "PhotosX0R_Receipts_" + System.currentTimeMillis() + ".pdf";
                Uri saved = PhotosDocumentPdfEngine.saveDocumentToDownloads(
                        appCtx, bos.toByteArray(), "application/pdf", name);
                activity.runOnUiThread(() -> Toast.makeText(activity,
                        saved != null
                                ? PhotosI18n.t("Exported PDF -> Downloads/PhotosX0R/" + name,
                                        "Đã xuất PDF -> Downloads/PhotosX0R/" + name)
                                : PhotosI18n.t("PDF export failed", "Xuất PDF thất bại"),
                        Toast.LENGTH_LONG).show());
            } catch (Throwable e) {
                PhotosLogger.warn("Receipt PDF export failed", e);
            } finally {
                pdf.close();
            }
        }, "PhotosX0R-ReceiptPdf").start();
    }

    private static byte[] readBounded(ContentResolver cr, Uri uri, int maxBytes) {
        try (InputStream in = cr.openInputStream(uri);
             ByteArrayOutputStream bos = new ByteArrayOutputStream(32768)) {
            if (in == null) return null;
            byte[] buf = new byte[16384];
            int total = 0;
            int n;
            while ((n = in.read(buf)) != -1) {
                total += n;
                if (total > maxBytes) return null;
                bos.write(buf, 0, n);
            }
            return bos.toByteArray();
        } catch (Throwable ignored) {
            return null;
        }
    }
}
