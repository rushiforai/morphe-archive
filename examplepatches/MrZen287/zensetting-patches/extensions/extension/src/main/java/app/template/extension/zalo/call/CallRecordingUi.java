package app.template.extension.zalo.call;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.ImageView;
import android.widget.FrameLayout;

/** Updates the native call watermark only while an audio recording is active. */
public final class CallRecordingUi {
    private static final java.util.WeakHashMap<View, Boolean> ATTACHED = new java.util.WeakHashMap<>();

    private static final android.os.Handler MAIN = new android.os.Handler(android.os.Looper.getMainLooper());

    private CallRecordingUi() {}

    public static void attach(View view) {
        if (!(view instanceof ImageView) || ATTACHED.put(view, true) != null) return;
        ImageView logo = (ImageView) view;
        View parent = logo.getParent() instanceof View ? (View) logo.getParent() : logo;
        ManualButton manual = new ManualButton(logo);
        GradientDrawable glow = new GradientDrawable();
        glow.setGradientType(GradientDrawable.RADIAL_GRADIENT);
        glow.setColors(new int[] {0x70FF3548, 0x00FF3548});
        Runnable tick = new Runnable() {
            private boolean active;
            private ColorFilter original;

            private void restore() {
                if (!active) return;
                parent.getOverlay().remove(glow);
                logo.setColorFilter(original);
                active = false;
            }

            @Override public void run() {
                if (!logo.isAttachedToWindow()) {
                    restore();
                    manual.remove();
                    return;
                }
                manual.update();
                if (logo.isShown() && logo.getWidth() > 0 && CallRecorder.isRecording()) {
                    if (!active) {
                        original = logo.getColorFilter();
                        parent.getOverlay().add(glow);
                        active = true;
                    }
                    float phase = CallRecorder.elapsedMs() % 1150 / 1150f;
                    float pulse = (1 - (float) Math.cos(phase * 2 * Math.PI)) / 2;
                    int tint = android.graphics.Color.rgb(255 - Math.round(pulse * 55), 35 - Math.round(pulse * 13), 62 - Math.round(pulse * 15));
                    logo.setColorFilter(tint);
                    int spread = Math.round((12 + 22 * phase) * logo.getResources().getDisplayMetrics().density);
                    int left = parent == logo ? 0 : logo.getLeft();
                    int top = parent == logo ? 0 : logo.getTop();
                    glow.setBounds(left - spread, top - spread,
                        left + logo.getWidth() + spread, top + logo.getHeight() + spread);
                    glow.setGradientRadius(Math.max(1, (logo.getWidth() + 2 * spread) / 2f));
                    glow.setAlpha(45 + Math.round(145 * (1 - phase)));
                } else {
                    restore();
                }
                logo.postDelayed(this, active ? 70 : 220);
            }
        };
        logo.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) { v.post(tick); }
            @Override public void onViewDetachedFromWindow(View v) {
                v.removeCallbacks(tick);
                // The frame is still dispatching detach to its children here.
                MAIN.post(() -> {
                    if (!v.isAttachedToWindow()) tick.run();
                });
            }
        });
        if (logo.isAttachedToWindow()) logo.post(tick);
    }
    private static final class ManualButton extends View {
        private final View logo;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float density;
        private final int size;
        private final int[] anchor = new int[2], origin = new int[2];
        private boolean recording;

        ManualButton(View logo) {
            super(logo.getContext());
            this.logo = logo;
            density = getResources().getDisplayMetrics().density;
            size = Math.round(48 * density);
            setElevation(8 * density);
            setFocusable(true);
            setContentDescription("Bắt đầu ghi âm cuộc gọi");
            setOnClickListener(v -> {
                if (CallRecorder.stopManually(v.getContext())) {
                    update();
                } else if (CallRecorder.startManually(v.getContext())) {
                    update();
                    playWaves(v);
                }
            });
        }

        void update() {
            if (!CallRecorder.isManualMode(getContext()) || !logo.isShown() || logo.getWidth() <= 0) {
                remove();
                return;
            }
            View content = logo.getRootView().findViewById(android.R.id.content);
            if (!(content instanceof FrameLayout) || content.getWidth() < size || content.getHeight() < size) return;
            FrameLayout frame = (FrameLayout) content;
            if (getParent() != frame) {
                remove();
                frame.addView(this, new FrameLayout.LayoutParams(size, size,
                    android.view.Gravity.TOP | android.view.Gravity.LEFT));
            }
            logo.getLocationInWindow(anchor);
            frame.getLocationInWindow(origin);
            float x = anchor[0] - origin[0] + (logo.getWidth() - size) / 2f;
            float y = anchor[1] - origin[1] + logo.getHeight() + 6 * density;
            setTranslationX(Math.max(0, Math.min(frame.getWidth() - size, x)));
            setTranslationY(Math.max(0, Math.min(frame.getHeight() - size, y)));
            boolean active = CallRecorder.isRecording();
            if (active != recording) {
                recording = active;
                setContentDescription(active ? "Dừng ghi âm cuộc gọi" : "Bắt đầu ghi âm cuộc gọi");
                invalidate();
            }
        }

        void remove() {
            if (getParent() instanceof FrameLayout) ((FrameLayout) getParent()).removeView(this);
        }

        @Override public CharSequence getAccessibilityClassName() { return android.widget.Button.class.getName(); }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float x = getWidth() / 2f, y = getHeight() / 2f;
            paint.setColor(recording ? 0xFFF32548 : 0xC9213044);
            canvas.drawCircle(x, y, 20 * density, paint);
            paint.setColor(recording ? 0xFFFFFFFF : 0xFFFF4961);
            if (recording) {
                canvas.drawRoundRect(x - 5 * density, y - 5 * density, x + 5 * density, y + 5 * density,
                    1.5f * density, 1.5f * density, paint);
            } else {
                canvas.drawCircle(x, y, 7 * density, paint);
            }
        }
    }

    private static void playWaves(View logo) {
        if (!ValueAnimator.areAnimatorsEnabled()) return;
        View host = logo.getRootView();
        if (!host.isAttachedToWindow()) return;
        Wave wave = new Wave(logo, host);
        wave.setBounds(0, 0, host.getWidth(), host.getHeight());
        host.getOverlay().add(wave);
        ValueAnimator animation = ValueAnimator.ofFloat(0f, 1f);
        animation.setDuration(3000);
        animation.setInterpolator(new android.view.animation.LinearInterpolator());
        View.OnAttachStateChangeListener cleanup = new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) {}
            @Override public void onViewDetachedFromWindow(View v) { MAIN.post(animation::cancel); }
        };
        logo.addOnAttachStateChangeListener(cleanup);
        animation.addUpdateListener(value -> {
            if (!logo.isShown() || !CallRecorder.isRecording()) {
                animation.cancel();
                return;
            }
            wave.progress = (Float) value.getAnimatedValue();
            wave.invalidateSelf();
        });
        animation.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(android.animation.Animator ignored) {
                logo.removeOnAttachStateChangeListener(cleanup);
                host.getOverlay().remove(wave);
            }
        });
        animation.start();
    }

    private static final class Wave extends Drawable {
        final View logo, host;
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final int[] logoPosition = new int[2], hostPosition = new int[2];
        float progress;

        Wave(View logo, View host) {
            this.logo = logo;
            this.host = host;
            paint.setStyle(Paint.Style.STROKE);
        }

        @Override public void draw(Canvas canvas) {
            logo.getLocationInWindow(logoPosition);
            host.getLocationInWindow(hostPosition);
            float x = logoPosition[0] - hostPosition[0] + logo.getWidth() / 2f;
            float y = logoPosition[1] - hostPosition[1] + logo.getHeight() / 2f;
            float density = logo.getResources().getDisplayMetrics().density;
            float start = Math.max(logo.getWidth(), logo.getHeight()) * .55f;
            for (int ring = 0; ring < 3; ring++) {
                float phase = (progress - ring * .17f) / .66f;
                if (phase < 0 || phase >= 1) continue;
                paint.setColor(0xFFFF2948);
                paint.setAlpha(Math.round(200 * (1 - phase)));
                paint.setStrokeWidth((2.8f - phase * 1.5f) * density);
                canvas.drawCircle(x, y, start + 76 * density * phase, paint);
            }
        }

        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter filter) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
