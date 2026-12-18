package dev.betteronenote.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Pan/zoom crop dialog for the custom top-bar banner. Shows the full source image with a
 * highlight band whose aspect ratio matches the real top bar, and bakes the selected region.
 */
@SuppressWarnings("deprecation")
public final class BannerCropDialog {
    private BannerCropDialog() {}

    public static void show(Activity act, Runnable onSaved) {
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        Bitmap cached = BetterTheme.getCachedBannerSource();
        if (cached != null) {
            showWithBitmap(act, cached, onSaved);
            return;
        }
        final Context appCtx = act.getApplicationContext();
        new Thread(() -> {
            final Bitmap loaded = BetterTheme.getBannerSourceBitmap(appCtx);
            act.runOnUiThread(() -> {
                if (act.isFinishing() || act.isDestroyed()) return;
                if (loaded == null) {
                    Toast.makeText(act, "Choose an image first", Toast.LENGTH_SHORT).show();
                } else {
                    showWithBitmap(act, loaded, onSaved);
                }
            });
        }, "BetterOneNote-BannerCropLoad").start();
    }

    private static void showWithBitmap(Activity act, final Bitmap source, Runnable onSaved) {
        boolean dark = BetterTheme.isDark(act);
        int fg = BetterTheme.textPrimary(dark);
        int muted = BetterTheme.textSecondary(dark);
        int chipBg = dark ? 0x26FFFFFF : 0x12000000;
        int chipBorder = dark ? 0x33FFFFFF : 0x22000000;
        int accent = BetterTheme.accent(dark);
        int onAccent = BetterTheme.onAccent(dark);
        int pad = TablePopups.dp(act, 18);

        LinearLayout root = new LinearLayout(act);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);
        root.setBackground(new LiquidGlassDrawable(act, dark, LiquidGlassDrawable.Variant.POPUP, 20f));

        TextView title = new TextView(act);
        title.setText("Crop Top Bar Image");
        title.setTextColor(fg);
        title.setTextSize(17.5f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        root.addView(title, TablePopups.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, TablePopups.dp(act, 4)));

        TextView hint = new TextView(act);
        hint.setText("Drag to position, pinch to zoom. The bright band is what the top bar shows.");
        hint.setTextColor(muted);
        hint.setTextSize(12.5f);
        root.addView(hint, TablePopups.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, TablePopups.dp(act, 12)));

        final BannerCropView cropView = new BannerCropView(act, source, BetterTheme.headerAspect(act), BetterSettings.bannerScrim());
        cropView.setContentDescription("Banner crop preview");
        cropView.setClipToOutline(true);
        cropView.setBackground(TablePopups.roundedBox(0xFF000000, chipBorder, TablePopups.dp(act, 12), TablePopups.dp(act, 1)));
        root.addView(cropView, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, TablePopups.dp(act, 190)));

        LinearLayout actions = new LinearLayout(act);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);

        Button resetBtn = TablePopups.chipButton(act, "Reset", fg, chipBg, chipBorder);
        actions.addView(resetBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, TablePopups.dp(act, 36)));

        View spacer = new View(act);
        actions.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));

        Button cancelBtn = TablePopups.chipButton(act, "Cancel", fg, chipBg, chipBorder);
        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, TablePopups.dp(act, 36));
        cancelLp.setMarginEnd(TablePopups.dp(act, 8));
        actions.addView(cancelBtn, cancelLp);

        Button useBtn = TablePopups.chipButton(act, "Use Image", onAccent, accent, accent);
        useBtn.setTypeface(Typeface.DEFAULT_BOLD);
        actions.addView(useBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, TablePopups.dp(act, 36)));

        root.addView(actions, TablePopups.lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, TablePopups.dp(act, 14), 0, 0));

        final AlertDialog dialog = new AlertDialog.Builder(act)
            .setView(root)
            .create();

        resetBtn.setOnClickListener(v -> cropView.resetTransform());
        cancelBtn.setOnClickListener(v -> dialog.dismiss());
        useBtn.setOnClickListener(v -> {
            final Rect crop = cropView.exportSourceRect();
            dialog.dismiss();
            if (crop.width() <= 0 || crop.height() <= 0) return;
            final Context appCtx = act.getApplicationContext();
            new Thread(() -> {
                boolean ok = false;
                try {
                    Bitmap cropped = Bitmap.createBitmap(source, crop.left, crop.top, crop.width(), crop.height());
                    ok = BetterTheme.saveBannerBitmap(appCtx, cropped);
                } catch (Throwable t) {
                    android.util.Log.w("BetterOneNote", "saving cropped banner failed", t);
                }
                final boolean saved = ok;
                act.runOnUiThread(() -> {
                    if (act.isFinishing() || act.isDestroyed()) return;
                    if (saved) {
                        if (onSaved != null) onSaved.run();
                    } else {
                        Toast.makeText(act, "Couldn't save cropped image", Toast.LENGTH_SHORT).show();
                    }
                });
            }, "BetterOneNote-BannerCrop").start();
        });

        dialog.show();
        Window w = dialog.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int maxW = Math.min(TablePopups.dp(act, 640), Math.round(act.getResources().getDisplayMetrics().widthPixels * 0.86f));
            w.setLayout(maxW, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private static final class BannerCropView extends View {
        private final Bitmap bitmap;
        private final float aspect;
        private final Paint bmpPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final Paint dimPaint = new Paint();
        private final Paint scrimPaint = new Paint();
        private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Matrix drawMatrix = new Matrix();
        private final Matrix inverseMatrix = new Matrix();
        private final RectF cropRect = new RectF();
        private final ScaleGestureDetector scaleDetector;

        private float scale = 1f;
        private float minScale = 1f;
        private float maxScale = 8f;
        private float transX = 0f;
        private float transY = 0f;
        private float lastX = 0f;
        private float lastY = 0f;
        private boolean dragging = false;

        BannerCropView(Context ctx, Bitmap bitmap, float aspect, int scrimPct) {
            super(ctx);
            this.bitmap = bitmap;
            this.aspect = Math.max(2f, aspect);
            float density = ctx.getResources().getDisplayMetrics().density;
            dimPaint.setColor(0x99000000);
            scrimPaint.setColor(Color.argb(Math.round(Math.max(0, Math.min(65, scrimPct)) * 2.55f), 0, 0, 0));
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(Math.max(1f, 1.5f * density));
            borderPaint.setColor(0xE6FFFFFF);
            scaleDetector = new ScaleGestureDetector(ctx, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                @Override
                public boolean onScale(ScaleGestureDetector detector) {
                    applyPinch(detector.getScaleFactor(), detector.getFocusX(), detector.getFocusY());
                    return true;
                }
            });
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            if (w <= 0 || h <= 0) return;
            float cw = w;
            float ch = cw / aspect;
            if (ch > h) {
                ch = h;
                cw = ch * aspect;
            }
            float left = (w - cw) / 2f;
            float top = (h - ch) / 2f;
            cropRect.set(left, top, left + cw, top + ch);
            resetTransform();
        }

        void resetTransform() {
            int bw = bitmap.getWidth();
            int bh = bitmap.getHeight();
            if (bw <= 0 || bh <= 0 || cropRect.isEmpty()) return;
            minScale = Math.max(cropRect.width() / bw, cropRect.height() / bh);
            maxScale = minScale * 8f;
            scale = minScale;
            transX = cropRect.centerX() - (bw * scale) / 2f;
            transY = cropRect.centerY() - (bh * scale) / 2f;
            clamp();
            invalidate();
        }

        private void applyPinch(float factor, float focusX, float focusY) {
            if (!Float.isFinite(factor)) return;
            float newScale = Math.max(minScale, Math.min(maxScale, scale * factor));
            if (newScale == scale) return;
            float wx = (focusX - transX) / scale;
            float wy = (focusY - transY) / scale;
            scale = newScale;
            transX = focusX - wx * scale;
            transY = focusY - wy * scale;
            clamp();
            invalidate();
        }

        private void clamp() {
            float dispW = bitmap.getWidth() * scale;
            float dispH = bitmap.getHeight() * scale;
            if (transX > cropRect.left) transX = cropRect.left;
            if (transX + dispW < cropRect.right) transX = cropRect.right - dispW;
            if (transY > cropRect.top) transY = cropRect.top;
            if (transY + dispH < cropRect.bottom) transY = cropRect.bottom - dispH;
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            scaleDetector.onTouchEvent(event);
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    lastX = event.getX();
                    lastY = event.getY();
                    dragging = true;
                    break;
                case MotionEvent.ACTION_POINTER_DOWN:
                    dragging = false;
                    break;
                case MotionEvent.ACTION_MOVE:
                    if (dragging && event.getPointerCount() == 1 && !scaleDetector.isInProgress()) {
                        float x = event.getX();
                        float y = event.getY();
                        transX += x - lastX;
                        transY += y - lastY;
                        lastX = x;
                        lastY = y;
                        clamp();
                        invalidate();
                    }
                    break;
                case MotionEvent.ACTION_POINTER_UP: {
                    int lifted = event.getActionIndex();
                    int keep = lifted == 0 ? 1 : 0;
                    lastX = event.getX(keep);
                    lastY = event.getY(keep);
                    dragging = true;
                    break;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    dragging = false;
                    break;
            }
            return true;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (bitmap == null || bitmap.isRecycled()) return;
            drawMatrix.reset();
            drawMatrix.postScale(scale, scale);
            drawMatrix.postTranslate(transX, transY);
            canvas.drawBitmap(bitmap, drawMatrix, bmpPaint);

            int w = getWidth();
            int h = getHeight();
            if (cropRect.top > 0f) canvas.drawRect(0, 0, w, cropRect.top, dimPaint);
            if (cropRect.bottom < h) canvas.drawRect(0, cropRect.bottom, w, h, dimPaint);
            if (cropRect.left > 0f) canvas.drawRect(0, cropRect.top, cropRect.left, cropRect.bottom, dimPaint);
            if (cropRect.right < w) canvas.drawRect(cropRect.right, cropRect.top, w, cropRect.bottom, dimPaint);
            if (scrimPaint.getAlpha() > 0) canvas.drawRect(cropRect, scrimPaint);
            canvas.drawRect(cropRect, borderPaint);
        }

        Rect exportSourceRect() {
            Rect out = new Rect();
            int bw = bitmap.getWidth();
            int bh = bitmap.getHeight();
            if (bw <= 0 || bh <= 0 || cropRect.isEmpty()) return out;
            drawMatrix.reset();
            drawMatrix.postScale(scale, scale);
            drawMatrix.postTranslate(transX, transY);
            if (!drawMatrix.invert(inverseMatrix)) return out;
            RectF mapped = new RectF(cropRect);
            inverseMatrix.mapRect(mapped);
            int l = Math.max(0, Math.round(mapped.left));
            int t = Math.max(0, Math.round(mapped.top));
            int r = Math.min(bw, Math.round(mapped.right));
            int b = Math.min(bh, Math.round(mapped.bottom));
            if (r > l && b > t) out.set(l, t, r, b);
            return out;
        }
    }
}
