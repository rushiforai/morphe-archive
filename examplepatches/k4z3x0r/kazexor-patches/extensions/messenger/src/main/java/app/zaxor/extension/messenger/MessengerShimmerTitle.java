/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import android.graphics.Color;
import android.graphics.ComposeShader;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.PorterDuff;
import android.graphics.Shader;
import android.text.Layout;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Drifting Messenger-blue gradient + soft white sheen sweep for Messenger X0R titles.
 * Uses a self-throttling frame loop via postOnAnimationDelayed so it stays silky smooth
 * regardless of system animator duration scale and stops immediately on detach/hide.
 */
final class MessengerShimmerTitle implements Runnable, View.OnAttachStateChangeListener, View.OnLayoutChangeListener {
    private static final long PERIOD_MS = 6000L;
    private static final long SWEEP_MS = 1400L;
    private static final long DRIFT_MS = 8000L;
    private static final long FRAME_MS = 16L;
    private static final long HIDDEN_CHECK_MS = 450L;

    // Bright Titanium Platinum -> Electric Cobalt -> Indigo shimmer stops for crisp contrast
    private static final int[] DARK_STOPS = {0xFFEDF4FF, 0xFF9AC0FF, 0xFF7A8BFF};
    private static final int[] LIGHT_STOPS = {0xFF1E3A8A, 0xFF2563EB, 0xFF4F46E5};
    private static final int[] SHEEN_STOPS = {0x00FFFFFF, 0xB3FFFFFF, 0x00FFFFFF};

    private static final Map<TextView, WeakReference<MessengerShimmerTitle>> ATTACHED = new WeakHashMap<>();

    private final TextView title;
    private final int[] stops;
    private final Matrix driftMatrix = new Matrix();
    private final Matrix sheenMatrix = new Matrix();
    private LinearGradient colorGrad;
    private LinearGradient sheenGrad;
    private float lastW = -1f;
    private float lastH = -1f;
    private long startedAt = -1L;
    private boolean running;

    private MessengerShimmerTitle(TextView title, int[] stops) {
        this.title = title;
        this.stops = stops;
    }

    static void apply(TextView title, boolean light) {
        if (title == null) return;
        WeakReference<MessengerShimmerTitle> existing = ATTACHED.get(title);
        if (existing != null && existing.get() != null) return;
        MessengerShimmerTitle shimmer = new MessengerShimmerTitle(title, light ? LIGHT_STOPS : DARK_STOPS);
        ATTACHED.put(title, new WeakReference<>(shimmer));
        title.setTextColor(Color.WHITE);
        title.addOnAttachStateChangeListener(shimmer);
        title.addOnLayoutChangeListener(shimmer);
        if (title.isAttachedToWindow()) {
            shimmer.onViewAttachedToWindow(title);
        }
    }

    @Override
    public void onViewAttachedToWindow(View v) {
        startedAt = -1L;
        if (!running) {
            running = true;
            title.postOnAnimationDelayed(this, FRAME_MS);
        }
    }

    @Override
    public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
        long elapsed = startedAt < 0L ? 0L : Math.max(0L, AnimationUtils.currentAnimationTimeMillis() - startedAt);
        paintFrame(elapsed);
    }

    @Override
    public void onViewDetachedFromWindow(View v) {
        running = false;
        title.removeCallbacks(this);
    }

    @Override
    public void run() {
        if (!running || !title.isAttachedToWindow()) {
            running = false;
            return;
        }
        if (!title.isShown() || title.getAlpha() <= 0.01f) {
            startedAt = -1L;
            title.postDelayed(this, HIDDEN_CHECK_MS);
            return;
        }
        long now = AnimationUtils.currentAnimationTimeMillis();
        if (startedAt < 0L) startedAt = now;
        paintFrame(now - startedAt);
        title.postOnAnimationDelayed(this, FRAME_MS);
    }

    private void paintFrame(long elapsed) {
        Shader s = buildShader(elapsed);
        if (s != null) {
            title.getPaint().setShader(s);
            title.invalidate();
        }
    }

    private Shader buildShader(long elapsed) {
        Layout layout = title.getLayout();
        if (layout == null || layout.getLineCount() == 0) return null;
        float left = Float.MAX_VALUE;
        float right = -Float.MAX_VALUE;
        for (int i = 0; i < layout.getLineCount(); i++) {
            left = Math.min(left, layout.getLineLeft(i));
            right = Math.max(right, layout.getLineRight(i));
        }
        float width = Math.max(1f, right - left);
        float height = Math.max(1f, layout.getHeight());
        float band = height * 1.6f;
        if (colorGrad == null || width != lastW || height != lastH) {
            colorGrad = new LinearGradient(0f, 0f, width, 0f, stops, null, Shader.TileMode.MIRROR);
            sheenGrad = new LinearGradient(0f, 0f, band, band * 0.35f, SHEEN_STOPS, null, Shader.TileMode.CLAMP);
            lastW = width;
            lastH = height;
        }
        float drift = elapsed <= 0L ? 0f : (elapsed % DRIFT_MS) / (float) DRIFT_MS;
        driftMatrix.setTranslate(left + drift * 2f * width, 0f);
        colorGrad.setLocalMatrix(driftMatrix);

        long into = elapsed < 0L ? PERIOD_MS : (elapsed % PERIOD_MS);
        if (into >= SWEEP_MS) {
            return colorGrad;
        }
        float sweep = into / (float) SWEEP_MS;
        sheenMatrix.setTranslate(left - band + sweep * (width + band), 0f);
        sheenGrad.setLocalMatrix(sheenMatrix);
        return new ComposeShader(colorGrad, sheenGrad, PorterDuff.Mode.SRC_OVER);
    }
}
