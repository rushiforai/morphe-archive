package me.toidicakhia.extension.tdtu.m3e.screens;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;

/** View helpers and the custom viewfinder overlay for the QR scanner. */
final class M3eQrScannerUi {
    private final M3eQrScannerScreen self;

    M3eQrScannerUi(M3eQrScannerScreen self) {
        this.self = self;
    }

    // -------------------------------------------------------------------------
    // UI Helpers
    // -------------------------------------------------------------------------

    void applyInsetsToViews() {
        int hPad = M3eComponents.dp(self.activity, 16);
        self.topBar.setPadding(hPad, self.topInsetPx + M3eComponents.dp(self.activity, 12), hPad, M3eComponents.dp(self.activity, 10));
        self.dockWrap.setPadding(hPad, M3eComponents.dp(self.activity, 8), hPad, self.bottomInsetPx + M3eComponents.dp(self.activity, 16));
    }

    void positionGuideline(float cutoutBottomPx) {
        if (cutoutBottomPx <= 0f) {
            return;
        }
        int h = self.rootView.getHeight();
        int w = self.rootView.getWidth();
        boolean isLandscape = w > h && h > 0;
        if (isLandscape) {
            self.guidelinePill.setVisibility(View.GONE);
            return;
        }
        if (self.open && !self.permissionCardShown && !self.cameraErrorShown) {
            self.guidelinePill.setVisibility(View.VISIBLE);
        }
        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) self.guidelinePill.getLayoutParams();
        int desiredTop = Math.round(cutoutBottomPx) + M3eComponents.dp(self.activity, 18);
        int maxTop = h - self.bottomInsetPx - M3eComponents.dp(self.activity, 138);
        if (maxTop > 0 && desiredTop > maxTop) {
            desiredTop = maxTop;
        }
        if (lp != null && lp.topMargin != desiredTop) {
            lp.topMargin = Math.max(self.topInsetPx + M3eComponents.dp(self.activity, 72), desiredTop);
            self.guidelinePill.setLayoutParams(lp);
        }
    }

    void setTorchButtonVisible(boolean visible) {
        if (self.torchBtn == null) {
            return;
        }
        self.torchBtn.setVisibility(visible ? View.VISIBLE : View.INVISIBLE);
        self.torchBtn.setClickable(visible);
        self.torchBtn.setFocusable(visible);
        self.torchBtn.setImportantForAccessibility(visible
                ? View.IMPORTANT_FOR_ACCESSIBILITY_YES
                : View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    void updateTorchButtonUi() {
        if (self.torchBtn == null || self.torchIcon == null) {
            return;
        }
        if (self.torchEnabled) {
            self.torchBtn.setContentDescription(TdtuM3eStrings.get("qr_scanner_torch_on"));
            self.torchBtn.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(M3eColorScheme.withAlpha(self.scheme.onPrimary, 40)),
                    M3eShapes.pill(self.scheme.primary),
                    M3eShapes.pill(Color.WHITE)
            ));
            self.torchIcon.setImageDrawable(createScannerIcon(self.activity, M3eQrScannerScreen.LOCAL_ICON_TORCH_ON, 22f, self.scheme.onPrimary));
        } else {
            self.torchBtn.setContentDescription(TdtuM3eStrings.get("qr_scanner_torch"));
            self.torchBtn.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(M3eColorScheme.withAlpha(M3eQrScannerScreen.CHROME_FG, 36)),
                    M3eShapes.pillWithStroke(self.activity, M3eQrScannerScreen.CHROME_PILL_BG, M3eQrScannerScreen.CHROME_STROKE, 1f),
                    M3eShapes.pill(Color.WHITE)
            ));
            self.torchIcon.setImageDrawable(createScannerIcon(self.activity, M3eQrScannerScreen.LOCAL_ICON_TORCH_OFF, 22f, M3eQrScannerScreen.CHROME_FG));
        }
    }

    void refreshLocalizedStrings() {
        self.titlePill.setText(TdtuM3eStrings.get("qr_scanner_title"));
        self.guidelinePill.setText(TdtuM3eStrings.get("qr_scanner_guideline"));
        self.backBtn.setContentDescription(TdtuM3eStrings.get("back"));
        if (self.galleryLabel != null) {
            self.galleryLabel.setText(TdtuM3eStrings.get("qr_scanner_gallery"));
        }
        if (self.myIdLabel != null) {
            self.myIdLabel.setText(TdtuM3eStrings.get("qr_scanner_my_id"));
        }
        if (self.enterCodeLabel != null) {
            self.enterCodeLabel.setText(TdtuM3eStrings.get("qr_scanner_enter_code"));
        }
        if (self.classicLabel != null) {
            self.classicLabel.setText(TdtuM3eStrings.get("qr_scanner_classic"));
        }
    }

    FrameLayout buildChromeCircleButton(Drawable icon, String contentDesc, View.OnClickListener onClick) {
        FrameLayout fl = new FrameLayout(self.activity);
        int sz = M3eComponents.dp(self.activity, 48);
        fl.setMinimumWidth(sz);
        fl.setMinimumHeight(sz);
        fl.setClickable(true);
        fl.setFocusable(true);
        fl.setContentDescription(contentDesc);
        fl.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(M3eQrScannerScreen.CHROME_FG, 36)),
                M3eShapes.pillWithStroke(self.activity, M3eQrScannerScreen.CHROME_PILL_BG, M3eQrScannerScreen.CHROME_STROKE, 1f),
                M3eShapes.pill(Color.WHITE)
        ));
        ImageView iv = new ImageView(self.activity);
        iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        iv.setImageDrawable(icon);
        fl.addView(iv, new FrameLayout.LayoutParams(
                M3eComponents.dp(self.activity, 22), M3eComponents.dp(self.activity, 22), Gravity.CENTER));
        M3eMotion.attachSpringPress(fl, 0.90f);
        fl.setOnClickListener(onClick);
        return fl;
    }

    interface LabelSink {
        void accept(TextView label);
    }

    View buildDockAction(
            Drawable icon,
            String labelText,
            LabelSink labelSink,
            View.OnClickListener onClick
    ) {
        LinearLayout slot = M3eComponents.col(self.activity);
        slot.setGravity(Gravity.CENTER);
        slot.setMinimumHeight(M3eComponents.dp(self.activity, 60));
        slot.setPadding(
                M3eComponents.dp(self.activity, 4),
                M3eComponents.dp(self.activity, 8),
                M3eComponents.dp(self.activity, 4),
                M3eComponents.dp(self.activity, 8)
        );
        slot.setClickable(true);
        slot.setFocusable(true);
        slot.setContentDescription(labelText);
        slot.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(M3eQrScannerScreen.CHROME_FG, 30)),
                null,
                M3eShapes.roundedRect(self.activity, Color.WHITE, 22f)
        ));

        ImageView iv = new ImageView(self.activity);
        iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        iv.setImageDrawable(icon);
        slot.addView(iv, new LinearLayout.LayoutParams(
                M3eComponents.dp(self.activity, 22), M3eComponents.dp(self.activity, 22)));

        TextView tv = M3eTypography.text(self.activity, labelText, M3eTypography.Role.LABEL_SMALL, M3eQrScannerScreen.CHROME_FG_MUTED);
        tv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        tv.setMaxLines(2);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setGravity(Gravity.CENTER);
        slot.addView(tv, M3eComponents.marginLp(
                M3eQrScannerScreen.MATCH, M3eQrScannerScreen.WRAP, 0, M3eComponents.dp(self.activity, 5), 0, 0));
        if (labelSink != null) {
            labelSink.accept(tv);
        }

        M3eMotion.attachSpringPress(slot, 0.92f);
        slot.setOnClickListener(onClick);
        return slot;
    }

    void showToast(String message) {
        if (self.bridge != null && !TextUtils.isEmpty(message)) {
            self.bridge.onShowToast(message);
        }
    }

    boolean isActivityDead() {
        return self.activity == null || self.activity.isFinishing() || self.activity.isDestroyed();
    }

    static int resolveViewfinderAccent(M3eColorScheme cs) {
        int raw = cs != null ? cs.primary : 0xFF9AC2FF;
        return M3eColorScheme.ensureContrast(raw, 0xFF10141C, 4.5);
    }

    /**
     * Local 24x24 geometric stroke icons matching {@link M3eIcons} weight and cap style for
     * scanner-only actions absent from the shared icon enum.
     */
    static Drawable createScannerIcon(Context ctx, int kind, float sizeDp, int color) {
        float density = ctx != null && ctx.getResources() != null
                ? ctx.getResources().getDisplayMetrics().density
                : 1f;
        int sizePx = Math.max(1, Math.round(sizeDp * density));
        Bitmap bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        float scale = sizePx / 24f;
        c.save();
        c.scale(scale, scale);

        Paint s = new Paint(Paint.ANTI_ALIAS_FLAG);
        s.setColor(color);
        s.setStyle(Paint.Style.STROKE);
        s.setStrokeWidth(2.0f);
        s.setStrokeCap(Paint.Cap.ROUND);
        s.setStrokeJoin(Paint.Join.ROUND);

        Paint f = new Paint(Paint.ANTI_ALIAS_FLAG);
        f.setColor(color);
        f.setStyle(Paint.Style.FILL);

        Path p = new Path();
        switch (kind) {
            case M3eQrScannerScreen.LOCAL_ICON_TORCH_ON: {
                p.moveTo(13.2f, 2.8f);
                p.lineTo(5.8f, 13.0f);
                p.lineTo(11.6f, 13.0f);
                p.lineTo(10.8f, 21.2f);
                p.lineTo(18.2f, 11.0f);
                p.lineTo(12.4f, 11.0f);
                p.close();
                c.drawPath(p, f);
                break;
            }
            case M3eQrScannerScreen.LOCAL_ICON_TORCH_OFF: {
                p.moveTo(13.2f, 2.8f);
                p.lineTo(5.8f, 13.0f);
                p.lineTo(11.6f, 13.0f);
                p.lineTo(10.8f, 21.2f);
                p.lineTo(18.2f, 11.0f);
                p.lineTo(12.4f, 11.0f);
                p.close();
                c.drawPath(p, s);
                break;
            }
            case M3eQrScannerScreen.LOCAL_ICON_GALLERY: {
                c.drawRoundRect(new RectF(3.5f, 4.5f, 20.5f, 19.5f), 2.5f, 2.5f, s);
                c.drawCircle(9.0f, 9.5f, 1.5f, f);
                p.moveTo(4.2f, 17.5f);
                p.lineTo(9.2f, 12.8f);
                p.lineTo(12.6f, 16.0f);
                p.lineTo(16.0f, 12.2f);
                p.lineTo(19.8f, 16.8f);
                c.drawPath(p, s);
                break;
            }
            case M3eQrScannerScreen.LOCAL_ICON_KEYBOARD:
            default: {
                c.drawRoundRect(new RectF(3f, 6f, 21f, 18f), 2.4f, 2.4f, s);
                c.drawCircle(7f, 10f, 0.9f, f);
                c.drawCircle(10.3f, 10f, 0.9f, f);
                c.drawCircle(13.7f, 10f, 0.9f, f);
                c.drawCircle(17f, 10f, 0.9f, f);
                c.drawLine(7.5f, 14.3f, 16.5f, 14.3f, s);
                break;
            }
        }
        c.restore();
        return new BitmapDrawable(ctx != null ? ctx.getResources() : null, bmp);
    }

    // -------------------------------------------------------------------------
    // Custom Viewfinder Overlay View
    // -------------------------------------------------------------------------

    static final class ScannerOverlayView extends View {

        interface OnCutoutChangedListener {
            void onCutoutBottomChanged(float cutoutBottomPx);
        }

        private final Paint scrimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint frameOutlinePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bracketPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sweepPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sweepGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path scrimPath = new Path();
        private final RectF cutoutRect = new RectF();
        private final float cornerRadiusPx;
        private final float desiredCutoutPx;
        private final float bracketLengthPx;

        private int accentColor = 0xFF9AC2FF;
        private int cachedShaderColor = 0;
        private float cachedShaderHeight = -1f;
        private LinearGradient cachedGlowShader;
        private int safeTopPx = 0;
        private int safeBottomPx = 0;
        private float sweepFraction = 0.5f;
        private boolean sweepVisible = false;
        private ValueAnimator sweepAnimator;
        private OnCutoutChangedListener cutoutListener;
        private float lastReportedBottom = -1f;

        ScannerOverlayView(Context context) {
            super(context);
            scrimPaint.setColor(0x9E000000);
            scrimPaint.setStyle(Paint.Style.FILL);
            scrimPath.setFillType(Path.FillType.EVEN_ODD);

            frameOutlinePaint.setColor(0x40FFFFFF);
            frameOutlinePaint.setStyle(Paint.Style.STROKE);
            frameOutlinePaint.setStrokeWidth(M3eComponents.dpF(context, 1.2f));

            bracketPaint.setColor(accentColor);
            bracketPaint.setStyle(Paint.Style.STROKE);
            bracketPaint.setStrokeWidth(M3eComponents.dpF(context, 4f));
            bracketPaint.setStrokeCap(Paint.Cap.ROUND);
            bracketPaint.setStrokeJoin(Paint.Join.ROUND);

            sweepPaint.setColor(accentColor);
            sweepPaint.setStyle(Paint.Style.STROKE);
            sweepPaint.setStrokeWidth(M3eComponents.dpF(context, 2.5f));
            sweepPaint.setStrokeCap(Paint.Cap.ROUND);

            sweepGlowPaint.setStyle(Paint.Style.FILL);

            cornerRadiusPx = M3eComponents.dpF(context, 28f);
            desiredCutoutPx = M3eComponents.dpF(context, 256f);
            bracketLengthPx = M3eComponents.dpF(context, 34f);
        }

        void setOnCutoutChangedListener(OnCutoutChangedListener listener) {
            this.cutoutListener = listener;
        }

        void setVerticalSafeOffsets(int topPx, int bottomPx) {
            this.safeTopPx = Math.max(0, topPx);
            this.safeBottomPx = Math.max(0, bottomPx);
            invalidate();
        }

        void setAccentColor(int color) {
            this.accentColor = color;
            bracketPaint.setColor(color);
            sweepPaint.setColor(color);
            invalidate();
        }

        void startSweep() {
            if (!M3eMotion.areAnimationsEnabled()) {
                stopSweep();
                return;
            }
            if (sweepAnimator != null && sweepAnimator.isRunning()) {
                sweepVisible = true;
                return;
            }
            stopSweep();
            sweepVisible = true;
            sweepAnimator = ValueAnimator.ofFloat(0.08f, 0.92f);
            sweepAnimator.setDuration(2200L);
            sweepAnimator.setRepeatCount(ValueAnimator.INFINITE);
            sweepAnimator.setRepeatMode(ValueAnimator.REVERSE);
            sweepAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
            sweepAnimator.addUpdateListener(a -> {
                sweepFraction = (float) a.getAnimatedValue();
                invalidate();
            });
            sweepAnimator.start();
        }

        void stopSweep() {
            sweepVisible = false;
            if (sweepAnimator != null) {
                sweepAnimator.cancel();
                sweepAnimator = null;
            }
            invalidate();
        }

        @Override
        protected void onDetachedFromWindow() {
            stopSweep();
            super.onDetachedFromWindow();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            if (w <= 0f || h <= 0f) {
                return;
            }

            float availH = Math.max(120f, h - safeTopPx - safeBottomPx - M3eComponents.dpF(getContext(), 48f));
            float availW = Math.max(120f, w - M3eComponents.dpF(getContext(), 48f));
            float side = Math.min(desiredCutoutPx, Math.min(availW, availH));
            float cx = w * 0.5f;
            float usableTop = safeTopPx;
            float usableBottom = Math.max(usableTop + side, h - safeBottomPx - M3eComponents.dpF(getContext(), 40f));
            float cy = (usableTop + usableBottom) * 0.5f;

            cutoutRect.set(cx - side * 0.5f, cy - side * 0.5f, cx + side * 0.5f, cy + side * 0.5f);
            float radius = Math.min(cornerRadiusPx, side * 0.25f);

            // Dimmed scrim with transparent rounded-squircle cutout via EVEN_ODD fill.
            scrimPath.reset();
            scrimPath.addRect(0f, 0f, w, h, Path.Direction.CW);
            scrimPath.addRoundRect(cutoutRect, radius, radius, Path.Direction.CW);
            canvas.drawPath(scrimPath, scrimPaint);

            // Subtle inner guide stroke
            canvas.drawRoundRect(cutoutRect, radius, radius, frameOutlinePaint);

            // Expressive 4dp corner brackets matching cutout curvature
            drawCornerBrackets(canvas, cutoutRect, radius);

            // Animated sweep line + subtle vertical glow
            if (sweepVisible && M3eMotion.areAnimationsEnabled()) {
                float pad = M3eComponents.dpF(getContext(), 16f);
                float lineY = cutoutRect.top + pad + (cutoutRect.height() - pad * 2f) * sweepFraction;
                float glowH = M3eComponents.dpF(getContext(), 28f);
                float left = cutoutRect.left + M3eComponents.dpF(getContext(), 18f);
                float right = cutoutRect.right - M3eComponents.dpF(getContext(), 18f);

                if (cachedGlowShader == null || cachedShaderColor != accentColor
                        || Math.abs(cachedShaderHeight - glowH) > 0.5f) {
                    cachedShaderColor = accentColor;
                    cachedShaderHeight = glowH;
                    cachedGlowShader = new LinearGradient(
                            0f, 0f, 0f, glowH,
                            M3eColorScheme.withAlpha(accentColor, 0),
                            M3eColorScheme.withAlpha(accentColor, 72),
                            Shader.TileMode.CLAMP
                    );
                    sweepGlowPaint.setShader(cachedGlowShader);
                }
                float glowTop = Math.max(cutoutRect.top + 4f, lineY - glowH);
                canvas.save();
                canvas.translate(0f, lineY - glowH);
                canvas.drawRect(left, glowTop - (lineY - glowH), right, glowH, sweepGlowPaint);
                canvas.restore();
                canvas.drawLine(left, lineY, right, lineY, sweepPaint);
            }

            if (cutoutListener != null && Math.abs(cutoutRect.bottom - lastReportedBottom) > 1f) {
                lastReportedBottom = cutoutRect.bottom;
                final float bottom = cutoutRect.bottom;
                post(() -> {
                    if (cutoutListener != null) {
                        cutoutListener.onCutoutBottomChanged(bottom);
                    }
                });
            }
        }

        private void drawCornerBrackets(Canvas c, RectF r, float radius) {
            float d = radius * 2f;
            float arm = Math.max(0f, bracketLengthPx - radius);

            // Top-left
            c.drawArc(r.left, r.top, r.left + d, r.top + d, 180f, 90f, false, bracketPaint);
            c.drawLine(r.left + radius, r.top, r.left + radius + arm, r.top, bracketPaint);
            c.drawLine(r.left, r.top + radius, r.left, r.top + radius + arm, bracketPaint);

            // Top-right
            c.drawArc(r.right - d, r.top, r.right, r.top + d, 270f, 90f, false, bracketPaint);
            c.drawLine(r.right - radius - arm, r.top, r.right - radius, r.top, bracketPaint);
            c.drawLine(r.right, r.top + radius, r.right, r.top + radius + arm, bracketPaint);

            // Bottom-left
            c.drawArc(r.left, r.bottom - d, r.left + d, r.bottom, 90f, 90f, false, bracketPaint);
            c.drawLine(r.left + radius, r.bottom, r.left + radius + arm, r.bottom, bracketPaint);
            c.drawLine(r.left, r.bottom - radius - arm, r.left, r.bottom - radius, bracketPaint);

            // Bottom-right
            c.drawArc(r.right - d, r.bottom - d, r.right, r.bottom, 0f, 90f, false, bracketPaint);
            c.drawLine(r.right - radius - arm, r.bottom, r.right - radius, r.bottom, bracketPaint);
            c.drawLine(r.right, r.bottom - radius - arm, r.right, r.bottom - radius, bracketPaint);
        }
    }
}
