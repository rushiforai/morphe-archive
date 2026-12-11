/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosCompareLoupeEngine.java
// Java / Android API 26+ / Offline A/B Split-Screen & Synchronized 8x Zoom Loupe Comparator for Burst / GCam

package app.zaxor.extension.photos;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Collections;
import java.util.Locale;

/**
 * Clean-room A/B Photo Comparator with synchronized 1x–8x zoom &amp; pan:
 * <ul>
 *   <li>Supports both <b>Side-by-Side Split</b> and <b>Before/After Swipe Curtain Divider</b>.</li>
 *   <li>Displays real-time Laplacian Sharpness Score, resolution, file size, and EXIF optics for both
 *       shots to pick the sharpest GCam / Burst keeper.</li>
 *   <li>One-tap Android API 30+ System Trash for the weaker shot.</li>
 * </ul>
 */
@SuppressWarnings("unused")
public final class PhotosCompareLoupeEngine {

    public static final float MIN_ZOOM = 1.0f;
    public static final float MAX_ZOOM = 8.0f;
    public static final int MODE_SIDE_BY_SIDE = 0;
    public static final int MODE_CURTAIN_SWIPE = 1;

    public static final class CompareMetrics {
        public final Uri uri;
        public final String label;
        public final int width;
        public final int height;
        public final long sizeBytes;
        public final double sharpness;
        public final String opticsSummary;

        public CompareMetrics(Uri uri, String label, int width, int height, long sizeBytes, double sharpness, String opticsSummary) {
            this.uri = uri;
            this.label = label != null ? label : "";
            this.width = width;
            this.height = height;
            this.sizeBytes = Math.max(0L, sizeBytes);
            this.sharpness = Math.max(0.0, sharpness);
            this.opticsSummary = opticsSummary != null ? opticsSummary : "";
        }
    }

    private PhotosCompareLoupeEngine() {
    }

    public static float clampZoom(float raw) {
        if (Float.isNaN(raw) || Float.isInfinite(raw)) return MIN_ZOOM;
        return Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, raw));
    }

    public static float clampDivider(float raw) {
        if (Float.isNaN(raw) || Float.isInfinite(raw)) return 0.5f;
        return Math.max(0.08f, Math.min(0.92f, raw));
    }

    /**
     * Returns {@code 0} if photo A is sharper/better, {@code 1} if photo B is sharper/better.
     */
    public static int pickSharperIndex(CompareMetrics a, CompareMetrics b) {
        if (a == null) return 1;
        if (b == null) return 0;
        if (Math.abs(a.sharpness - b.sharpness) > 1.0) {
            return a.sharpness >= b.sharpness ? 0 : 1;
        }
        return a.sizeBytes >= b.sizeBytes ? 0 : 1;
    }

    public static String formatVerdictBanner(CompareMetrics a, CompareMetrics b, boolean vi) {
        int winner = pickSharperIndex(a, b);
        String lineA = String.format(Locale.US, "A: %dx%d · %s · Sharp %.0f%s",
                a.width, a.height, PhotosStorageHygieneEngine.formatBytes(a.sizeBytes), a.sharpness,
                a.opticsSummary.isEmpty() ? "" : (" · " + a.opticsSummary));
        String lineB = String.format(Locale.US, "B: %dx%d · %s · Sharp %.0f%s",
                b.width, b.height, PhotosStorageHygieneEngine.formatBytes(b.sizeBytes), b.sharpness,
                b.opticsSummary.isEmpty() ? "" : (" · " + b.opticsSummary));
        String tag = winner == 0
                ? (vi ? "★ Ảnh A sắc nét hơn" : "★ Photo A is sharper")
                : (vi ? "★ Ảnh B sắc nét hơn" : "★ Photo B is sharper");
        return lineA + "\n" + lineB + "\n" + tag;
    }

    public static void openCompareStudio(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity instanceof PhotosSettingsActivity) {
            Toast.makeText(activity,
                    PhotosI18n.t("Select 2 photos to compare side-by-side at up to 8× zoom",
                            "Chọn 2 ảnh để so sánh song song zoom đồng bộ tới 8×"),
                    Toast.LENGTH_LONG).show();
            ((PhotosSettingsActivity) activity).launchSafPickComparePhotos();
        }
    }

    public static void launchCompareForUris(Activity activity, Uri uriA, Uri uriB) {
        if (activity == null || uriA == null || uriB == null || activity.isFinishing() || activity.isDestroyed()) return;
        final Context appCtx = activity.getApplicationContext() != null ? activity.getApplicationContext() : activity;
        Toast.makeText(activity,
                PhotosI18n.t("Loading A/B 8× Loupe comparator…", "Đang tải trình so sánh A/B zoom 8×…"),
                Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            Bitmap bmpA = PhotosPrivacyStudioEngine.decodeBoundedBitmap(appCtx, uriA, 1600);
            Bitmap bmpB = PhotosPrivacyStudioEngine.decodeBoundedBitmap(appCtx, uriB, 1600);
            CompareMetrics metA = buildMetrics(appCtx, uriA, "A", bmpA);
            CompareMetrics metB = buildMetrics(appCtx, uriB, "B", bmpB);
            PhotosHooks.recordHit("compare_ab_loupe_opened");
            activity.runOnUiThread(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) {
                    if (bmpA != null) bmpA.recycle();
                    if (bmpB != null) bmpB.recycle();
                    return;
                }
                if (bmpA == null || bmpB == null) {
                    if (bmpA != null) bmpA.recycle();
                    if (bmpB != null) bmpB.recycle();
                    Toast.makeText(activity, PhotosI18n.t("Unable to decode both images", "Không giải mã được đủ 2 ảnh"),
                            Toast.LENGTH_LONG).show();
                    return;
                }
                showCompareDialog(activity, bmpA, bmpB, metA, metB);
            });
        }, "PhotosX0R-CompareLoad").start();
    }

    private static CompareMetrics buildMetrics(Context ctx, Uri uri, String label, Bitmap bmp) {
        int w = bmp != null ? bmp.getWidth() : 0;
        int h = bmp != null ? bmp.getHeight() : 0;
        double sharp = computeBitmapSharpness(bmp);
        long size = 0L;
        String optics = "";
        try (InputStream in = ctx.getContentResolver().openInputStream(uri);
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            if (in != null) {
                byte[] buf = new byte[16384];
                int n;
                int cap = 24 * 1024 * 1024;
                while ((n = in.read(buf)) != -1) {
                    size += n;
                    if (bos.size() < cap) {
                        bos.write(buf, 0, Math.min(n, cap - bos.size()));
                    }
                }
                if (bos.size() > 32) {
                    PhotosExifScrubber.CameraMetadata m = PhotosExifScrubber.extractCameraMetadata(bos.toByteArray());
                    if (m != null && m.validJpeg) {
                        if (m.width > 0 && m.height > 0) {
                            w = m.width;
                            h = m.height;
                        }
                        optics = m.formatExposureSummary();
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return new CompareMetrics(uri, label, w, h, size, sharp, optics);
    }

    private static double computeBitmapSharpness(Bitmap bmp) {
        if (bmp == null || bmp.isRecycled()) return 0.0;
        Bitmap small = null;
        try {
            small = Bitmap.createScaledBitmap(bmp, 96, 96, true);
            int[] px = new int[96 * 96];
            small.getPixels(px, 0, 96, 0, 0, 96, 96);
            int[] gray = new int[px.length];
            for (int i = 0; i < px.length; i++) {
                int c = px[i];
                gray[i] = (((c >> 16) & 0xFF) * 77 + ((c >> 8) & 0xFF) * 150 + (c & 0xFF) * 29) >> 8;
            }
            return PhotosPerceptualHygieneEngine.computeLaplacianVariance(gray, 96, 96);
        } catch (Throwable ignored) {
            return 0.0;
        } finally {
            if (small != null && small != bmp) small.recycle();
        }
    }

    private static void showCompareDialog(Activity activity, Bitmap bmpA, Bitmap bmpB, CompareMetrics metA, CompareMetrics metB) {
        DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        int pad = Math.round(10 * dm.density);
        boolean vi = PhotosI18n.isVietnamese();

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);
        root.setBackgroundColor(0xFF0A0F1A);

        TextView stats = new TextView(activity);
        stats.setText(formatVerdictBanner(metA, metB, vi));
        stats.setTextColor(0xFFE2E8F0);
        stats.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        stats.setTypeface(Typeface.MONOSPACE);
        stats.setPadding(0, 0, 0, Math.round(6 * dm.density));
        root.addView(stats);

        final SyncCompareLoupeView loupeView = new SyncCompareLoupeView(activity, bmpA, bmpB);
        int h = Math.max(Math.round(280 * dm.density), Math.min(Math.round(440 * dm.density), dm.heightPixels / 2));
        root.addView(loupeView, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, h));

        LinearLayout controls = new LinearLayout(activity);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(Gravity.CENTER);
        controls.setPadding(0, Math.round(8 * dm.density), 0, 0);

        final TextView modeBtn = makeChipBtn(activity, PhotosI18n.t("Split A|B", "Chia A|B"), 0xFF2563EB);
        modeBtn.setOnClickListener(v -> {
            int next = loupeView.toggleMode();
            modeBtn.setText(next == MODE_SIDE_BY_SIDE
                    ? PhotosI18n.t("Split A|B", "Chia A|B")
                    : PhotosI18n.t("Curtain", "Màn Kéo"));
        });
        final TextView zoomBtn = makeChipBtn(activity, "1× -> 4× -> 8×", 0xFF334155);
        zoomBtn.setOnClickListener(v -> {
            float z = loupeView.cycleZoomPreset();
            zoomBtn.setText(String.format(Locale.US, "%.0f× Sync", z));
        });
        for (View b : new View[]{modeBtn, zoomBtn}) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMargins(Math.round(4 * dm.density), 0, Math.round(4 * dm.density), 0);
            controls.addView(b, lp);
        }
        root.addView(controls);

        final int weakerIdx = pickSharperIndex(metA, metB) == 0 ? 1 : 0;
        final Uri weakerUri = weakerIdx == 0 ? metA.uri : metB.uri;
        String trashLabel = weakerIdx == 0
                ? PhotosI18n.t("Trash Weaker (A)", "Xóa Ảnh Mờ Hơn (A)")
                : PhotosI18n.t("Trash Weaker (B)", "Xóa Ảnh Mờ Hơn (B)");

        final boolean canTrash = Build.VERSION.SDK_INT >= 30
                && weakerUri != null && "content".equalsIgnoreCase(weakerUri.getScheme());
        android.app.Dialog dlg = PhotosAuroraModal.showCustomView(activity,
                PhotosI18n.t("A/B 8\u00d7 Sync Loupe", "Soi A/B Zoom đồng bộ 8\u00d7"),
                PhotosI18n.t("Pinch to zoom & compare sharpness", "Phóng to đồng bộ để chọn ảnh nét nhất"),
                root,
                canTrash ? trashLabel : PhotosI18n.t("Close", "Đóng"),
                () -> {
                    if (!bmpA.isRecycled()) bmpA.recycle();
                    if (!bmpB.isRecycled()) bmpB.recycle();
                    if (canTrash) {
                        PhotosStorageHygieneEngine.requestSystemTrash(activity, Collections.singletonList(weakerUri));
                    }
                },
                canTrash ? PhotosI18n.t("Close", "Đóng") : null,
                () -> {
                    if (!bmpA.isRecycled()) bmpA.recycle();
                    if (!bmpB.isRecycled()) bmpB.recycle();
                }, null, null);
        if (dlg != null) {
            dlg.setOnCancelListener(d -> {
                if (!bmpA.isRecycled()) bmpA.recycle();
                if (!bmpB.isRecycled()) bmpB.recycle();
            });
        }
    }

    private static TextView makeChipBtn(Context ctx, String text, int bg) {
        DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.CENTER);
        android.graphics.drawable.GradientDrawable gd = new android.graphics.drawable.GradientDrawable();
        gd.setColor(bg);
        gd.setCornerRadius(12f * dm.density);
        tv.setBackground(gd);
        tv.setPadding(Math.round(8 * dm.density), Math.round(9 * dm.density),
                Math.round(8 * dm.density), Math.round(9 * dm.density));
        tv.setClickable(true);
        return tv;
    }

    private static final class SyncCompareLoupeView extends View {
        private final Bitmap bmpA;
        private final Bitmap bmpB;
        private final ScaleGestureDetector scaleDetector;
        private final Paint divPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint tagPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int mode = MODE_SIDE_BY_SIDE;
        private float zoom = 1.0f;
        private float panX = 0f;
        private float panY = 0f;
        private float curtainFrac = 0.5f;
        private float lastX;
        private float lastY;

        SyncCompareLoupeView(Context ctx, Bitmap bmpA, Bitmap bmpB) {
            super(ctx);
            this.bmpA = bmpA;
            this.bmpB = bmpB;
            divPaint.setColor(0xFF38BDF8);
            divPaint.setStrokeWidth(4f);
            tagPaint.setColor(Color.WHITE);
            tagPaint.setTypeface(Typeface.DEFAULT_BOLD);
            tagPaint.setTextSize(32f);
            scaleDetector = new ScaleGestureDetector(ctx, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                @Override
                public boolean onScale(ScaleGestureDetector detector) {
                    zoom = clampZoom(zoom * detector.getScaleFactor());
                    invalidate();
                    return true;
                }
            });
        }

        int toggleMode() {
            mode = (mode == MODE_SIDE_BY_SIDE) ? MODE_CURTAIN_SWIPE : MODE_SIDE_BY_SIDE;
            invalidate();
            return mode;
        }

        float cycleZoomPreset() {
            zoom = zoom < 1.8f ? 2.0f : (zoom < 3.8f ? 4.0f : (zoom < 7.5f ? 8.0f : 1.0f));
            if (zoom <= 1.01f) {
                panX = 0f;
                panY = 0f;
            }
            invalidate();
            return zoom;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            canvas.drawColor(0xFF000000);
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0 || bmpA == null || bmpB == null || bmpA.isRecycled() || bmpB.isRecycled()) return;

            if (mode == MODE_SIDE_BY_SIDE) {
                int half = w / 2;
                drawZoomedInBox(canvas, bmpA, new RectF(0f, 0f, half - 2f, h));
                drawZoomedInBox(canvas, bmpB, new RectF(half + 2f, 0f, w, h));
                canvas.drawLine(half, 0f, half, h, divPaint);
                canvas.drawText("A", 14f, 40f, tagPaint);
                canvas.drawText("B", half + 14f, 40f, tagPaint);
            } else {
                float splitX = w * curtainFrac;
                RectF full = new RectF(0f, 0f, w, h);
                canvas.save();
                canvas.clipRect(0f, 0f, splitX, h);
                drawZoomedInBox(canvas, bmpA, full);
                canvas.restore();

                canvas.save();
                canvas.clipRect(splitX, 0f, w, h);
                drawZoomedInBox(canvas, bmpB, full);
                canvas.restore();

                canvas.drawLine(splitX, 0f, splitX, h, divPaint);
                canvas.drawText("A", 14f, 40f, tagPaint);
                canvas.drawText("B", w - 44f, 40f, tagPaint);
            }
        }

        private void drawZoomedInBox(Canvas c, Bitmap b, RectF box) {
            c.save();
            c.clipRect(box);
            float baseScale = Math.min(box.width() / b.getWidth(), box.height() / b.getHeight());
            float s = baseScale * zoom;
            float dw = b.getWidth() * s;
            float dh = b.getHeight() * s;
            float maxOffX = Math.max(0f, (dw - box.width()) * 0.5f);
            float maxOffY = Math.max(0f, (dh - box.height()) * 0.5f);
            float cx = box.centerX() + Math.max(-maxOffX, Math.min(maxOffX, panX));
            float cy = box.centerY() + Math.max(-maxOffY, Math.min(maxOffY, panY));
            c.drawBitmap(b, null, new RectF(cx - dw * 0.5f, cy - dh * 0.5f, cx + dw * 0.5f, cy + dh * 0.5f), null);
            c.restore();
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            scaleDetector.onTouchEvent(ev);
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                    lastX = ev.getX();
                    lastY = ev.getY();
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (!scaleDetector.isInProgress()) {
                        float dx = ev.getX() - lastX;
                        float dy = ev.getY() - lastY;
                        if (mode == MODE_CURTAIN_SWIPE && zoom <= 1.05f && getWidth() > 0) {
                            curtainFrac = clampDivider(ev.getX() / (float) getWidth());
                        } else {
                            panX += dx;
                            panY += dy;
                        }
                        lastX = ev.getX();
                        lastY = ev.getY();
                        invalidate();
                    }
                    return true;
                default:
                    return true;
            }
        }
    }
}
