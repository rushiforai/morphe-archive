package app.aqua.extension.glass;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

/**
 * Reusable inline live Liquid Glass preview + transparency slider panel for Aqua Settings
 * across Facebook, Zalo, and Messenger. Uses real AGSL {@link LensEffect} on Android 13+.
 */
public final class GlassPreviewPanel {
    private GlassPreviewPanel() { }

    public interface OnTransparencyChangedListener {
        void onChanged(int percent);
    }

    public interface Controller {
        void update(boolean isLiquidStyle);
    }

    public static Controller add(
        LinearLayout parent,
        Context context,
        boolean dark,
        boolean vi,
        int accentColor,
        boolean initialLiquidStyle,
        int initialTransparency,
        OnTransparencyChangedListener listener
    ) {
        float density = context.getResources().getDisplayMetrics().density;
        int padH = Math.round(16 * density);
        int padTop = Math.round(12 * density);
        int padBottom = Math.round(14 * density);

        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(padH, padTop, padH, padBottom);

        float cornerPx = 14f * density;
        FrameLayout previewBox = new FrameLayout(context);
        previewBox.setClipToOutline(true);
        previewBox.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), cornerPx);
            }
        });

        View previewBackdrop = new View(context) {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final RectF rf = new RectF();

            @Override
            protected void onDraw(Canvas canvas) {
                int w = getWidth();
                int h = getHeight();
                if (w <= 0 || h <= 0) return;

                paint.setShader(null);
                paint.setColor(dark ? 0xFF18191A : 0xFFF0F2F5);
                canvas.drawRect(0, 0, w, h, paint);

                float pad = 8f * density;
                float mid = w * 0.52f;
                paint.setShader(new LinearGradient(
                    pad, pad, mid - pad * 0.5f, h - pad,
                    new int[]{0xFF0866FF, 0xFF00C6FF, 0xFF38EF7D},
                    null,
                    Shader.TileMode.CLAMP
                ));
                rf.set(pad, pad, mid - pad * 0.5f, h - pad);
                canvas.drawRoundRect(rf, 10f * density, 10f * density, paint);

                paint.setShader(new LinearGradient(
                    mid + pad * 0.5f, pad, w - pad, h - pad,
                    new int[]{0xFFFF5F6D, 0xFFFFC371, 0xFF7F00FF},
                    null,
                    Shader.TileMode.CLAMP
                ));
                rf.set(mid + pad * 0.5f, pad, w - pad, h - pad);
                canvas.drawRoundRect(rf, 10f * density, 10f * density, paint);

                paint.setShader(null);
                paint.setColor(dark ? 0xCC242526 : 0xDDFFFFFF);
                rf.set(pad * 2f, pad * 1.8f, w - pad * 2f, pad * 3.8f);
                canvas.drawRoundRect(rf, 6f * density, 6f * density, paint);
            }
        };
        previewBox.addView(previewBackdrop, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        ));

        View previewPill = new View(context) {
            private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Path path = new Path();
            private final RectF rf = new RectF();

            @Override
            protected void onDraw(Canvas canvas) {
                super.onDraw(canvas);
                int w = getWidth();
                int h = getHeight();
                if (w <= 0 || h <= 0) return;

                int tabs = 5;
                float padX = 6f * density;
                float tabW = (w - padX * 2f) / tabs;
                float cy = h * 0.5f;

                float capH = h * 0.78f;
                float capL = padX + 2f * density;
                float capR = padX + tabW - 2f * density;
                p.setStyle(Paint.Style.FILL);
                int capAlpha = dark ? 0x2E : 0x1A;
                p.setColor((accentColor & 0x00FFFFFF) | (capAlpha << 24));
                rf.set(capL, cy - capH * 0.5f, capR, cy + capH * 0.5f);
                canvas.drawRoundRect(rf, capH * 0.5f, capH * 0.5f, p);

                int idleColor = dark ? 0xFFB0B3B8 : 0xFF1C1E21;
                float r = 9.5f * density;

                for (int i = 0; i < tabs; i++) {
                    float cx = padX + tabW * i + tabW * 0.5f;
                    p.setColor(i == 0 ? accentColor : idleColor);
                    p.setStrokeWidth(1.8f * density);
                    p.setStrokeCap(Paint.Cap.ROUND);
                    p.setStrokeJoin(Paint.Join.ROUND);

                    if (i == 0) {
                        p.setStyle(Paint.Style.FILL);
                        path.reset();
                        path.moveTo(cx, cy - r);
                        path.lineTo(cx + r, cy);
                        path.lineTo(cx + r * 0.72f, cy);
                        path.lineTo(cx + r * 0.72f, cy + r);
                        path.lineTo(cx - r * 0.72f, cy + r);
                        path.lineTo(cx - r * 0.72f, cy);
                        path.lineTo(cx - r, cy);
                        path.close();
                        canvas.drawPath(path, p);
                    } else if (i == 1) {
                        p.setStyle(Paint.Style.STROKE);
                        rf.set(cx - r * 0.9f, cy - r * 0.75f, cx + r * 0.9f, cy + r * 0.75f);
                        canvas.drawRoundRect(rf, 3.5f * density, 3.5f * density, p);
                    } else if (i == 2) {
                        p.setStyle(Paint.Style.STROKE);
                        canvas.drawCircle(cx, cy, r * 0.85f, p);
                        canvas.drawLine(cx - r * 0.38f, cy, cx + r * 0.38f, cy, p);
                        canvas.drawLine(cx, cy - r * 0.38f, cx, cy + r * 0.38f, p);
                    } else if (i == 3) {
                        p.setStyle(Paint.Style.STROKE);
                        canvas.drawCircle(cx, cy - r * 0.1f, r * 0.65f, p);
                        canvas.drawLine(cx - r * 0.8f, cy + r * 0.55f, cx + r * 0.8f, cy + r * 0.55f, p);
                    } else {
                        p.setStyle(Paint.Style.STROKE);
                        canvas.drawCircle(cx, cy, r * 0.85f, p);
                    }
                }
            }
        };
        FrameLayout.LayoutParams pillLp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            Math.round(50 * density),
            Gravity.CENTER
        );
        pillLp.leftMargin = Math.round(18 * density);
        pillLp.rightMargin = Math.round(18 * density);
        previewBox.addView(previewPill, pillLp);

        container.addView(previewBox, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            Math.round(102 * density)
        ));

        LinearLayout sliderHeader = new LinearLayout(context);
        sliderHeader.setOrientation(LinearLayout.HORIZONTAL);
        sliderHeader.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams shLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        shLp.topMargin = Math.round(12 * density);

        TextView sliderTitle = new TextView(context);
        sliderTitle.setText(vi ? "Độ trong suốt kính" : "Glass transparency");
        sliderTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        sliderTitle.setTextColor(dark ? 0xFFE4E6EB : 0xFF050505);
        sliderHeader.addView(sliderTitle, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        ));

        int clampedInit = Math.max(0, Math.min(100, initialTransparency));
        TextView percentLabel = new TextView(context);
        percentLabel.setText(clampedInit + "%");
        percentLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        percentLabel.setTextColor(accentColor);
        percentLabel.setTypeface(Typeface.DEFAULT_BOLD);
        sliderHeader.addView(percentLabel);
        container.addView(sliderHeader, shLp);

        SeekBar slider = new SeekBar(context);
        slider.setMax(100);
        slider.setProgress(clampedInit);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            ColorStateList accentList = ColorStateList.valueOf(accentColor);
            slider.setThumbTintList(accentList);
            slider.setProgressTintList(accentList);
        }
        LinearLayout.LayoutParams seekLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        seekLp.topMargin = Math.round(4 * density);
        container.addView(slider, seekLp);

        final LensEffect[] lensHolder = new LensEffect[1];
        if (Build.VERSION.SDK_INT >= 33) {
            try {
                lensHolder[0] = new LensEffect(previewBackdrop, true);
            } catch (Throwable ignored) {
                lensHolder[0] = null;
            }
        }

        final boolean[] liquidState = new boolean[]{initialLiquidStyle};
        Runnable render = () -> {
            boolean isLiquid = liquidState[0];
            int pct = slider.getProgress();
            float tint = (100 - pct) / 100f;
            percentLabel.setText(pct + "%");
            slider.setEnabled(isLiquid);
            slider.setAlpha(isLiquid ? 1f : 0.45f);
            sliderTitle.setAlpha(isLiquid ? 1f : 0.55f);
            percentLabel.setAlpha(isLiquid ? 1f : 0.55f);

            LensEffect lens = lensHolder[0];
            if (!isLiquid) {
                if (lens != null) lens.clear();
                GradientDrawable solidBg = new GradientDrawable();
                solidBg.setShape(GradientDrawable.RECTANGLE);
                solidBg.setCornerRadius(100f * density);
                solidBg.setColor(dark ? 0xFF242526 : 0xFFFFFFFF);
                solidBg.setStroke(
                    Math.max(1, Math.round(density)),
                    dark ? 0x2BFFFFFF : 0x1A000000
                );
                previewPill.setBackground(solidBg);
            } else if (lens != null && previewPill.getWidth() > 0 && previewPill.getHeight() > 0) {
                previewPill.setBackground(null);
                lens.setOpticalAppearance(dark, density, tint);
                float l = previewPill.getLeft();
                float t = previewPill.getTop();
                float r = previewPill.getRight();
                float b = previewPill.getBottom();
                lens.setSlot(2, l, t, r, b, (b - t) * 0.5f, 0f, 1f, 0f);
                lens.apply();
            } else {
                int alpha = Math.round(70 + tint * 155f);
                GradientDrawable frostBg = new GradientDrawable();
                frostBg.setShape(GradientDrawable.RECTANGLE);
                frostBg.setCornerRadius(100f * density);
                frostBg.setColor(dark
                    ? Color.argb(alpha, 27, 30, 38)
                    : Color.argb(alpha, 248, 249, 251));
                frostBg.setStroke(
                    Math.max(1, Math.round(density)),
                    dark ? 0x55FFFFFF : 0x44FFFFFF
                );
                previewPill.setBackground(frostBg);
            }
            previewPill.invalidate();
            previewBackdrop.invalidate();
        };

        previewPill.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> render.run());
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                render.run();
                if (fromUser && listener != null) {
                    listener.onChanged(progress);
                }
            }

            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        parent.addView(container);
        render.run();

        return isLiquid -> {
            liquidState[0] = isLiquid;
            render.run();
        };
    }
}
