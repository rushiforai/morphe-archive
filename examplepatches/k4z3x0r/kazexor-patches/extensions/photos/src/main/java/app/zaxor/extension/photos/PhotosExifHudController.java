/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosExifHudController.java
// Java / Android API 26+ / Clean-room On-Demand Live EXIF & Camera Metadata HUD Chip for Full-Screen Photo Viewer

package app.zaxor.extension.photos;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.provider.MediaStore;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Clean-room KazeXor Live EXIF &amp; Camera Metadata HUD inside Google Photos full-screen viewer.
 *
 * <p>Attaches a tiny, non-intrusive translucent {@code EXIF} pill at the top-end corner of viewer
 * activities (zero background ViewGroup traversal, zero UI-thread disk I/O). On tap, resolves the
 * viewed JPEG (from viewer {@link Intent} data/stream or latest MediaStore photo), decodes full
 * ITU-T T.81 SOF dimensions + TIFF IFD0/ExifIFD/GPS tags via {@link PhotosExifScrubber}, and
 * presents a crisp camera &amp; GPS privacy summary with 1-tap Clean Share / EXIF Lab access.
 */
@SuppressWarnings("unused")
public final class PhotosExifHudController {

    private static final String HUD_CHIP_TAG = "zaxor_photos_exif_hud_chip";
    private static final int MAX_HUD_JPEG_BYTES = 24 * 1024 * 1024;
    private static final AtomicBoolean AUDIT_BUSY = new AtomicBoolean(false);

    public static final class HistogramStats {
        public final int[] red = new int[256];
        public final int[] green = new int[256];
        public final int[] blue = new int[256];
        public final int[] luma = new int[256];
        public final int pixelCount;
        public final double clippedHighlightPct;
        public final double crushedShadowPct;

        public HistogramStats(int pixelCount, double clippedHighlightPct, double crushedShadowPct) {
            this.pixelCount = pixelCount;
            this.clippedHighlightPct = clippedHighlightPct;
            this.crushedShadowPct = crushedShadowPct;
        }
    }

    /**
     * Pure deterministic 256-bin RGB + Luminance histogram &amp; highlight/shadow clipping calculator.
     */
    public static HistogramStats computeRgbLumaHistogram(int[] argbPixels) {
        if (argbPixels == null || argbPixels.length == 0) {
            return new HistogramStats(0, 0.0, 0.0);
        }
        int clipped = 0;
        int crushed = 0;
        int[] r = new int[256];
        int[] g = new int[256];
        int[] b = new int[256];
        int[] y = new int[256];
        for (int px : argbPixels) {
            int rv = (px >> 16) & 0xFF;
            int gv = (px >> 8) & 0xFF;
            int bv = px & 0xFF;
            int lv = (rv * 77 + gv * 150 + bv * 29) >> 8;
            r[rv]++;
            g[gv]++;
            b[bv]++;
            y[lv]++;
            if (lv >= 250 || rv >= 254 || gv >= 254 || bv >= 254) clipped++;
            if (lv <= 5) crushed++;
        }
        double hiPct = (clipped * 100.0) / argbPixels.length;
        double loPct = (crushed * 100.0) / argbPixels.length;
        HistogramStats stats = new HistogramStats(argbPixels.length, hiPct, loPct);
        System.arraycopy(r, 0, stats.red, 0, 256);
        System.arraycopy(g, 0, stats.green, 0, 256);
        System.arraycopy(b, 0, stats.blue, 0, 256);
        System.arraycopy(y, 0, stats.luma, 0, 256);
        return stats;
    }

    private static HistogramStats computeHistogramFromJpegBytes(byte[] jpegBytes) {
        if (jpegBytes == null || jpegBytes.length < 32) return null;
        Bitmap bmp = null;
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(jpegBytes, 0, jpegBytes.length, bounds);
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;
            int sample = 1;
            int maxDim = Math.max(bounds.outWidth, bounds.outHeight);
            while ((maxDim / (sample * 2)) >= 160) sample *= 2;
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
            bmp = BitmapFactory.decodeByteArray(jpegBytes, 0, jpegBytes.length, opts);
            if (bmp == null) return null;
            int w = bmp.getWidth();
            int h = bmp.getHeight();
            int[] px = new int[w * h];
            bmp.getPixels(px, 0, w, 0, 0, w, h);
            return computeRgbLumaHistogram(px);
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (bmp != null && !bmp.isRecycled()) bmp.recycle();
        }
    }

    private PhotosExifHudController() {
    }

    public static void syncViewerHudChip(Activity activity, boolean isViewer) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Window w = activity.getWindow();
        if (w == null) return;
        View decor = w.getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup vg = (ViewGroup) decor;
        View existing = vg.findViewWithTag(HUD_CHIP_TAG);

        boolean want = isViewer && PhotosSettings.isFeatureActive(PhotosPatchFeature.LIVE_EXIF_HUD);
        if (!want) {
            if (existing != null) vg.removeView(existing);
            return;
        }
        if (existing != null) return;

        DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        float d = dm.density;
        TextView chip = new TextView(activity);
        chip.setTag(HUD_CHIP_TAG);
        chip.setText("EXIF");
        chip.setTextColor(Color.WHITE);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        chip.setTypeface(Typeface.DEFAULT_BOLD);
        chip.setGravity(Gravity.CENTER);
        chip.setPadding(Math.round(10 * d), Math.round(6 * d), Math.round(10 * d), Math.round(6 * d));
        chip.setContentDescription(PhotosI18n.t("Inspect Photo EXIF & GPS HUD", "Xem thông số EXIF & GPS ảnh"));

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xB80E1525);
        bg.setCornerRadius(16 * d);
        bg.setStroke(Math.max(1, Math.round(d)), 0x66FFFFFF);
        chip.setBackground(bg);
        chip.setElevation(12 * d);

        chip.setOnClickListener(v -> openLiveExifHudForActivity(activity));

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END
        );
        lp.topMargin = Math.round(92 * d);
        lp.rightMargin = Math.round(12 * d);
        vg.addView(chip, lp);
    }

    public static void openLiveExifHudForActivity(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!AUDIT_BUSY.compareAndSet(false, true)) return;

        final Uri directUri = resolveIntentPhotoUri(activity.getIntent());
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        PhotosHooks.recordHit("live_exif_hud_open");

        Thread worker = new Thread(() -> {
            String displayName = "";
            Uri targetUri = directUri;
            byte[] jpegBytes = null;
            String err = "";
            try {
                ContentResolver cr = appCtx.getContentResolver();
                if (targetUri != null && "content".equalsIgnoreCase(targetUri.getScheme())) {
                    jpegBytes = readBounded(cr, targetUri, MAX_HUD_JPEG_BYTES);
                    displayName = targetUri.getLastPathSegment() != null ? targetUri.getLastPathSegment() : "photo.jpg";
                }
                if (jpegBytes == null) {
                    LatestPhoto lookup = findLatestGalleryJpeg(cr);
                    if (lookup != null) {
                        targetUri = lookup.uri;
                        displayName = lookup.name;
                        jpegBytes = readBounded(cr, lookup.uri, MAX_HUD_JPEG_BYTES);
                    } else {
                        err = PhotosI18n.t("No readable JPEG found for EXIF inspection.",
                                "Không tìm thấy ảnh JPEG đọc được để soi EXIF.");
                    }
                }
            } catch (Throwable e) {
                err = e.getMessage() != null ? e.getMessage() : "EXIF read error";
            } finally {
                AUDIT_BUSY.set(false);
            }

            final PhotosExifScrubber.CameraMetadata meta =
                    jpegBytes != null ? PhotosExifScrubber.extractCameraMetadata(jpegBytes) : null;
            final PhotosUniversalMetadataEngine.ExtractedMetadata geoMeta =
                    jpegBytes != null ? PhotosUniversalMetadataEngine.extractMetadata(jpegBytes) : null;
            final PhotosMotionPhotoEngine.MotionAnalysis motion =
                    jpegBytes != null ? PhotosMotionPhotoEngine.analyze(jpegBytes) : null;
            final HistogramStats hist =
                    jpegBytes != null ? computeHistogramFromJpegBytes(jpegBytes) : null;
            final String finalName = displayName;
            final Uri finalUri = targetUri;
            final String finalErr = err;

            activity.runOnUiThread(() -> showHudDialog(activity, finalName, finalUri, meta, geoMeta, motion, hist, finalErr));
        }, "PhotosX0R-ExifHud");
        worker.setDaemon(true);
        worker.start();
    }

    private static void showHudDialog(
            Activity activity,
            String displayName,
            Uri sourceUri,
            PhotosExifScrubber.CameraMetadata meta,
            PhotosUniversalMetadataEngine.ExtractedMetadata geoMeta,
            PhotosMotionPhotoEngine.MotionAnalysis motion,
            HistogramStats hist,
            String errorMsg
    ) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean vi = PhotosI18n.isVietnamese();
        String msg;
        if (meta != null && meta.validJpeg) {
            msg = formatCameraHudDetails(displayName, meta, motion, vi);
            if (geoMeta != null && geoMeta.hasGps) {
                msg += String.format(Locale.US,
                        vi ? "\n📍 Tọa độ lưu Cloud: %.5f, %.5f%s"
                                : "\n📍 Cloud GPS Coords: %.5f, %.5f%s",
                        geoMeta.latitude, geoMeta.longitude,
                        !geoMeta.placeLabel.isEmpty() ? (" (" + geoMeta.placeLabel + ")") : "");
            }
            if (hist != null && hist.pixelCount > 0) {
                msg += String.format(Locale.US,
                        vi ? "\nCháy sáng (Highlight >=250): %.1f%%  ·  Bệt tối (<=5): %.1f%%"
                                : "\nHighlight Clip (>=250): %.1f%%  ·  Shadow Crush (<=5): %.1f%%",
                        hist.clippedHighlightPct, hist.crushedShadowPct);
            }
        } else {
            msg = !errorMsg.isEmpty()
                    ? errorMsg
                    : PhotosI18n.t("Unable to decode JPEG EXIF metadata.", "Không thể giải mã siêu dữ liệu EXIF của ảnh JPEG.");
        }

        DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        int pad = Math.round(14 * dm.density);
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(pad, Math.round(8 * dm.density), pad, Math.round(8 * dm.density));

        if (hist != null && hist.pixelCount > 0) {
            RgbHistogramView hv = new RgbHistogramView(activity, hist);
            LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, Math.round(92 * dm.density));
            hlp.bottomMargin = Math.round(10 * dm.density);
            content.addView(hv, hlp);
        }
        TextView infoTv = new TextView(activity);
        infoTv.setText(msg);
        infoTv.setTextColor(0xFFF1F5F9);
        infoTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        content.addView(infoTv);

        final String finalMsg = msg;
        boolean canShareClean = (sourceUri != null && meta != null && meta.validJpeg);
        PhotosAuroraModal.showCustomView(activity,
                PhotosI18n.t("Live EXIF & RGB Histogram", "Thông số EXIF & Biểu đồ RGB"),
                displayName != null ? displayName : "",
                content,
                canShareClean ? PhotosI18n.t("Clean Share", "Chia sẻ sạch") : PhotosI18n.t("Close", "Đóng"),
                canShareClean ? () -> shareScrubbedFromHud(activity, sourceUri) : null,
                canShareClean ? PhotosI18n.t("Close", "Đóng") : null, null,
                sourceUri != null
                        ? PhotosI18n.t("Quick Tools", "Công cụ")
                        : PhotosI18n.t("Copy Info", "Chép"),
                () -> {
                    if (sourceUri != null) {
                        showHudQuickActionsBridge(activity, sourceUri, displayName, motion, finalMsg);
                    } else {
                        PhotosRuntime.copySensitiveToClipboard(activity, "Photos Aurora EXIF", finalMsg);
                        Toast.makeText(activity, PhotosI18n.t("EXIF info copied", "Đã sao chép thông số EXIF"),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private static void showHudQuickActionsBridge(
            Activity activity,
            Uri sourceUri,
            String displayName,
            PhotosMotionPhotoEngine.MotionAnalysis motion,
            String infoText
    ) {
        String[] ops = {
                PhotosI18n.t("1. Stamp Live Capture Location & Address (Cloud Ready)", "1. Gắn vị trí chụp & địa chỉ hiện tại (Lên Google Photos)"),
                PhotosI18n.t("2. Quick Move Folder In-Place (CongViec / HoaDon / DuLich…)", "2. Chuyển thư mục nhanh trực tiếp (CongViec / HoaDon…)"),
                PhotosI18n.t("3. DQT Quality % & ELA Forensic Edit Detector", "3. Soi pháp y DQT % & Bản đồ nhiệt ELA chỉnh sửa"),
                PhotosI18n.t("4. Apply 8 Offline Film Color-Grade Presets (Keeps GPS)", "4. Chỉnh màu phim ngoại tuyến (8 Preset · Giữ GPS)"),
                PhotosI18n.t("5. Privacy Mosaic, Blackout & CCCD Watermark", "5. Che mờ Mosaic / Tô đen / Đóng dấu CCCD"),
                PhotosI18n.t("6. Scan QR / VietQR & 6-Color Palette (#HEX)", "6. Quét mã QR / VietQR & Trích bảng 6 màu #HEX"),
                PhotosI18n.t("7. Quick Crop (1:1 / 4:5 / 16:9), Rotate & Flip", "7. Cắt khung nhanh, xoay 90° & lật gương"),
                PhotosI18n.t("8. Attach Offline #Tags & Notes (JSON + JPEG COM)", "8. Gắn thẻ #Tag & Ghi chú ngoại tuyến"),
                PhotosI18n.t("9. Motion Photo MP4 / Ultra HDR Lab", "9. Tách Motion Photo MP4 / Ultra HDR"),
                PhotosI18n.t("10. Render EXIF Camera Frame (Leica / AMOLED)", "10. Đóng khung thông số máy ảnh (Leica / AMOLED)"),
                PhotosI18n.t("11. Encrypt & Lock into AES-256 Vault (.kxv)", "11. Mã hóa & cất vào két AES-256 (.kxv)"),
                PhotosI18n.t("12. Copy Full EXIF & Histogram Report", "12. Sao chép toàn bộ EXIF & biểu đồ")
        };
        PhotosAuroraModal.showActions(activity,
                PhotosI18n.t("Viewer Quick-Action Bridge", "Cầu nối Studio trực tiếp"),
                displayName != null ? displayName : "",
                ops, which -> {
                    PhotosHooks.recordHit("exif_hud_quick_bridge");
                    if (which == 0) {
                        PhotosGeoCaptureGuardian.stampSingleUriWithLiveOrPinnedAsync(activity, sourceUri);
                    } else if (which == 1) {
                        PhotosViewerMoverAndWatchdogEngine.openQuickFolderMover(activity, sourceUri, displayName);
                    } else if (which == 2) {
                        PhotosReceiptAndForensicEngine.runForensicAuditForUriAsync(activity, sourceUri, displayName);
                    } else if (which == 3) {
                        PhotosCreativeCollageAndMergerEngine.openFilmColorGradePicker(activity, sourceUri);
                    } else if (which == 4) {
                        PhotosPrivacyStudioEngine.launchEditorForUri(activity, sourceUri, false);
                    } else if (which == 5) {
                        PhotosQrAndPaletteEngine.inspectUriForQrAndPaletteAsync(activity, sourceUri, displayName);
                    } else if (which == 6) {
                        PhotosQuickEditStudioEngine.openEditorForUriAsync(activity, sourceUri);
                    } else if (which == 7) {
                        PhotosTagsAndNotesEngine.promptTagMedia(activity,
                                displayName != null && !displayName.isEmpty() ? displayName : "photo.jpg",
                                sourceUri);
                    } else if (which == 8) {
                        PhotosMotionPhotoEngine.inspectAndShowActionsForUri(activity, sourceUri, displayName);
                    } else if (which == 9) {
                        PhotosTimestampAndFrameEngine.generateExifFrameFromUri(activity, sourceUri, PhotosTimestampAndFrameEngine.STYLE_AMOLED_BLACK);
                    } else if (which == 10) {
                        PhotosLocalVaultEngine.encryptUriIntoLocalVault(activity, sourceUri, displayName, "image/jpeg");
                    } else if (which == 11) {
                        PhotosRuntime.copySensitiveToClipboard(activity, "Photos Aurora EXIF", infoText);
                        Toast.makeText(activity, PhotosI18n.t("EXIF info copied", "Đã sao chép thông số EXIF"),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private static final class RgbHistogramView extends View {
        private final HistogramStats stats;
        private final Paint pR = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint pG = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint pB = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint pY = new Paint(Paint.ANTI_ALIAS_FLAG);

        RgbHistogramView(Context ctx, HistogramStats stats) {
            super(ctx);
            this.stats = stats;
            pR.setColor(0x99EF4444);
            pG.setColor(0x9922C55E);
            pB.setColor(0x993B82F6);
            pY.setColor(0x66FFFFFF);
            pR.setStrokeWidth(2f);
            pG.setStrokeWidth(2f);
            pB.setStrokeWidth(2f);
            pY.setStrokeWidth(2f);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            canvas.drawColor(0xFF0A0F1A);
            int w = getWidth();
            int h = getHeight();
            if (w <= 4 || h <= 4 || stats == null) return;
            int maxBin = 1;
            for (int i = 2; i < 254; i++) {
                maxBin = Math.max(maxBin, stats.red[i]);
                maxBin = Math.max(maxBin, stats.green[i]);
                maxBin = Math.max(maxBin, stats.blue[i]);
                maxBin = Math.max(maxBin, stats.luma[i]);
            }
            float dx = (float) w / 256f;
            for (int i = 0; i < 256; i++) {
                float x = i * dx;
                float hr = Math.min(1f, (float) stats.red[i] / maxBin) * (h - 6f);
                float hg = Math.min(1f, (float) stats.green[i] / maxBin) * (h - 6f);
                float hb = Math.min(1f, (float) stats.blue[i] / maxBin) * (h - 6f);
                float hy = Math.min(1f, (float) stats.luma[i] / maxBin) * (h - 6f);
                canvas.drawLine(x, h, x, h - hy, pY);
                canvas.drawLine(x, h, x, h - hr, pR);
                canvas.drawLine(x, h, x, h - hg, pG);
                canvas.drawLine(x, h, x, h - hb, pB);
            }
        }
    }

    private static void shareScrubbedFromHud(Activity activity, Uri sourceUri) {
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        new Thread(() -> {
            final Uri cleanUri = PhotosCleanShareProvider.scrubUriToCleanProvider(appCtx, sourceUri);
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                Uri toSend = cleanUri != null ? cleanUri : sourceUri;
                Intent share = new Intent(Intent.ACTION_SEND);
                share.setType("image/jpeg");
                share.putExtra(Intent.EXTRA_STREAM, toSend);
                share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                try {
                    activity.startActivity(Intent.createChooser(share,
                            PhotosI18n.t("Share Clean Photo (No EXIF/GPS)", "Chia sẻ ảnh sạch (Không EXIF/GPS)")));
                } catch (Throwable e) {
                    PhotosLogger.warn("Clean HUD share failed", e);
                }
            });
        }, "PhotosX0R-HudCleanShare").start();
    }

    public static String formatCameraHudDetails(String displayName, PhotosExifScrubber.CameraMetadata m, boolean vi) {
        return formatCameraHudDetails(displayName, m, null, vi);
    }

    public static String formatCameraHudDetails(
            String displayName,
            PhotosExifScrubber.CameraMetadata m,
            PhotosMotionPhotoEngine.MotionAnalysis motion,
            boolean vi
    ) {
        if (m == null || !m.validJpeg) return "";
        StringBuilder sb = new StringBuilder();
        if (displayName != null && !displayName.isEmpty()) {
            sb.append(vi ? "Tệp: " : "File: ").append(displayName).append('\n');
        }
        sb.append(vi ? "Độ phân giải: " : "Resolution: ");
        if (m.width > 0 && m.height > 0) {
            sb.append(m.width).append("×").append(m.height)
                    .append(" (").append(m.formatMegapixels()).append(")\n");
        } else {
            sb.append("—\n");
        }
        sb.append(vi ? "Dung lượng: " : "Size: ")
                .append(PhotosStorageHygieneEngine.formatBytes(m.fileBytes)).append('\n');
        if (!m.cameraLabel().isEmpty()) {
            sb.append(vi ? "Thiết bị: " : "Camera: ").append(m.cameraLabel()).append('\n');
        }
        String exposureLine = m.formatExposureSummary();
        if (!exposureLine.isEmpty()) {
            sb.append(vi ? "Thông số chụp: " : "Optics: ").append(exposureLine).append('\n');
        }
        if (!m.dateTimeOriginal.isEmpty()) {
            sb.append(vi ? "Thời gian chụp: " : "Captured: ").append(m.dateTimeOriginal).append('\n');
        }
        sb.append('\n');
        sb.append(vi ? "Tọa độ GPS: " : "GPS Location: ")
                .append(m.hasGps
                        ? (vi ? "⚠️ CÓ RỦI RO RIÊNG TƯ" : "⚠️ PRESENT (Privacy risk)")
                        : (vi ? "✓ Sạch (Không có GPS)" : "✓ Clean (No GPS)")).append('\n');
        sb.append("EXIF: ").append(m.hasExif ? "YES" : "NO")
                .append("  ·  XMP: ").append(m.hasXmp ? "YES" : "NO");
        if (motion != null) {
            sb.append("\nMotion MP4: ").append(motion.hasMotionVideo
                    ? ("YES (" + PhotosStorageHygieneEngine.formatBytes(motion.mp4Length) + ")")
                    : "NO");
            sb.append("  ·  Ultra HDR: ").append(motion.hasUltraHdrGainmap ? "YES (10-bit)" : "NO");
        } else {
            sb.append("  ·  Motion/HDR: ").append(m.hasPostEoiTrailer ? "YES" : "NO");
        }
        return sb.toString().trim();
    }

    @SuppressWarnings("deprecation")
    private static Uri resolveIntentPhotoUri(Intent intent) {
        if (intent == null) return null;
        Uri data = intent.getData();
        if (data != null && "content".equalsIgnoreCase(data.getScheme())) {
            return data;
        }
        try {
            Object stream = intent.getParcelableExtra(Intent.EXTRA_STREAM);
            if (stream instanceof Uri) return (Uri) stream;
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static final class LatestPhoto {
        final Uri uri;
        final String name;
        LatestPhoto(Uri uri, String name) {
            this.uri = uri;
            this.name = name;
        }
    }

    private static LatestPhoto findLatestGalleryJpeg(ContentResolver cr) {
        if (cr == null) return null;
        String[] proj = {
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME
        };
        try (Cursor c = cr.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                proj,
                MediaStore.Images.Media.MIME_TYPE + "=?",
                new String[]{"image/jpeg"},
                MediaStore.Images.Media.DATE_MODIFIED + " DESC"
        )) {
            if (c != null && c.moveToFirst()) {
                int idCol = c.getColumnIndex(MediaStore.Images.Media._ID);
                int nameCol = c.getColumnIndex(MediaStore.Images.Media.DISPLAY_NAME);
                long id = idCol >= 0 ? c.getLong(idCol) : -1L;
                if (id >= 0L) {
                    String name = nameCol >= 0 ? c.getString(nameCol) : ("IMG_" + id + ".jpg");
                    return new LatestPhoto(
                            ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id),
                            name
                    );
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static byte[] readBounded(ContentResolver cr, Uri uri, int maxBytes) {
        if (cr == null || uri == null) return null;
        try (InputStream in = cr.openInputStream(uri);
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            if (in == null) return null;
            byte[] buf = new byte[16384];
            int total = 0;
            int n;
            while ((n = in.read(buf)) != -1) {
                if (n == 0) continue;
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
