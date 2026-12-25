package dev.materialtidal.extension.tidal.home;

import android.graphics.Canvas;
import android.graphics.RecordingCanvas;

import dev.materialtidal.extension.tidal.theme.ExpressiveBlurKit;
import dev.materialtidal.extension.tidal.theme.ExpressiveBlurKit.MultiTierProgressiveBlurRenderer;
import dev.materialtidal.extension.tidal.theme.MaterialYouColorEngine;

/**
 * Pure Android-SDK bridge adapter for a Jetpack Compose {@code Function1<ContentDrawScope, Unit>}
 * attached via {@code DrawModifierKt.drawWithContent} to Home's {@code LazyColumn}.
 *
 * <p>At patch time, {@code ExpressiveHomePatch} wires Tidal's exact obfuscated {@code Function1}
 * interface and populates {@link #invoke(Object)} to capture the top strip of the scrolling Home
 * feed (extending underneath the status bar and tracking the collapsing {@code TopAppBar}) into
 * {@link MultiTierProgressiveBlurRenderer} and composite the progressive blur above the feed and
 * behind the transparent {@code TopAppBar}.
 */
@SuppressWarnings("unused")
public final class ExpressiveHomeTopBlurDrawAdapter {

    private static final float[] TIER_RADII_DP = new float[]{4f, 12f, 24f, 42f};
    private static final float[] TIER_STARTS = new float[]{0.00f, 0.24f, 0.50f, 0.74f};

    public final Object lazyListState;

    private final MultiTierProgressiveBlurRenderer renderer =
            new MultiTierProgressiveBlurRenderer("homeTopBlur");
    private int lastBlurHeightPx;
    private float lastBlurFraction;

    public ExpressiveHomeTopBlurDrawAdapter(Object lazyListState) {
        this.lazyListState = lazyListState;
    }

    public Object invoke(Object contentDrawScope) {
        return null;
    }

    public RecordingCanvas beginTopBlurCapture(Canvas origCanvas, long sizePacked, float density) {
        // Always read live Compose snapshot states first so the draw scope subscribes to scroll
        // and TopAppBar collapse/expand invalidations even while unscrolled at y = 0.
        int firstIdx = ExpressiveHomeBridge.readLazyListFirstVisibleIndex(lazyListState);
        int firstOffset = ExpressiveHomeBridge.readLazyListFirstVisibleOffset(lazyListState);
        float heightOffset = ExpressiveHomeBridge.readActiveHomeTopBarHeightOffset();
        float heightOffsetLimit = ExpressiveHomeBridge.readActiveHomeTopBarHeightOffsetLimit();

        lastBlurFraction = 0f;
        lastBlurHeightPx = 0;

        if (!ExpressiveHomeBridge.isTopBlurActiveForState(lazyListState)
                || ExpressiveBlurKit.CAPTURING_BACKDROP
                || origCanvas == null
                || !origCanvas.isHardwareAccelerated()) {
            return null;
        }

        int w = Math.round(Float.intBitsToFloat((int) (sizePacked >>> 32)));
        int totalH = Math.round(Float.intBitsToFloat((int) (sizePacked & 0xFFFFFFFFL)));
        if (w <= 0 || totalH <= 0) {
            return null;
        }

        float safeDensity = density > 0f ? density : 3f;
        boolean lazyState = lazyListState != null
                && lazyListState.getClass().getName().startsWith("androidx.compose.foundation.lazy");
        float scrollPx = lazyState
                ? (firstIdx > 0 ? 10000f : Math.max(0f, (float) firstOffset))
                : ExpressiveHomeBridge.readComposeScrollStateValue(lazyListState);
        float blurFrac = smoothstep(0f, Math.max(1f, 24f * safeDensity), scrollPx);
        lastBlurFraction = blurFrac;
        if (blurFrac <= 0.01f) {
            return null;
        }

        int statusBarPx = MaterialYouColorEngine.getCurrentStatusBarInsetPx(safeDensity);
        float topBarFullPx;
        float visibleTopBarPx;
        float expandedFrac;
        if (lazyState) {
            topBarFullPx = heightOffsetLimit < -1f ? -heightOffsetLimit : (64f * safeDensity);
            visibleTopBarPx = Math.max(0f, topBarFullPx + heightOffset);
            expandedFrac = clamp01(visibleTopBarPx / Math.max(1f, topBarFullPx));
        } else {
            visibleTopBarPx = 64f * safeDensity;
            expandedFrac = 1f;
        }
        float featherPx = (32f - 8f * expandedFrac) * safeDensity;
        int blurH = Math.min(totalH, Math.max(1, Math.round(statusBarPx + visibleTopBarPx + featherPx)));
        lastBlurHeightPx = blurH;

        int surfaceBase = MaterialYouColorEngine.getSurfaceBase();
        boolean lightMode = MaterialYouColorEngine.isLightMode();
        renderer.configure(
                MultiTierProgressiveBlurRenderer.DIR_TOP_DOWN,
                0.02f,
                TIER_RADII_DP,
                TIER_STARTS,
                surfaceBase,
                0.16f,
                (lightMode ? 0.68f : 0.56f) * blurFrac
        );

        float bleedPx = 24f * safeDensity;
        RecordingCanvas rc = renderer.beginBackdropCapture(w, blurH, bleedPx, 0.5f, surfaceBase);
        if (rc == null) {
            return null;
        }
        rc.clipRect(-bleedPx, -bleedPx, w + bleedPx, blurH + bleedPx);
        ExpressiveBlurKit.CAPTURING_BACKDROP = true;
        return rc;
    }

    public void finishAndDrawTopBlur(Canvas origCanvas, long sizePacked, float density) {
        try {
            renderer.endBackdropCapture(density > 0f ? density : 3f);
        } finally {
            ExpressiveBlurKit.CAPTURING_BACKDROP = false;
        }
        int w = Math.round(Float.intBitsToFloat((int) (sizePacked >>> 32)));
        int blurH = lastBlurHeightPx;
        float blurFrac = lastBlurFraction;
        if (origCanvas != null && w > 0 && blurH > 0 && blurFrac > 0.01f) {
            float safeDensity = density > 0f ? density : 3f;
            float bleedPx = 24f * safeDensity;
            int layerAlpha = Math.max(0, Math.min(255, Math.round(255f * blurFrac)));
            int sc = origCanvas.saveLayerAlpha(0f, 0f, w, blurH, layerAlpha);
            try {
                renderer.draw(origCanvas, w, blurH, bleedPx);
            } finally {
                origCanvas.restoreToCount(sc);
            }
        }
    }

    private static float clamp01(float v) {
        return v < 0f ? 0f : (v > 1f ? 1f : v);
    }

    private static float smoothstep(float edge0, float edge1, float x) {
        float t = clamp01((x - edge0) / (edge1 - edge0));
        return t * t * (3f - 2f * t);
    }
}
