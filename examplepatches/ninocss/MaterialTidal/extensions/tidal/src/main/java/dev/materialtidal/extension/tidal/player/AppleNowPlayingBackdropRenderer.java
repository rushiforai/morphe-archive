package dev.materialtidal.extension.tidal.player;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RecordingCanvas;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.os.Build;

import dev.materialtidal.extension.tidal.theme.MaterialYouColorEngine;
import dev.materialtidal.extension.tidal.theme.MaterialYouConfig;

/**
 * Renders the Apple Music-inspired full-bleed Now Playing cover with a seamless
 * multi-tier GPU Gaussian progressive blur fading from razor-sharp artwork in the
 * upper half down into a lush frosted cover-tinted blur behind the track title,
 * waveform seekbar, transport pills, and bottom segmented bar.
 *
 * <p>Uses cached {@link RenderNode}s on API 31+ so idle frames perform zero
 * offscreen re-recording and zero per-frame allocations. Falls back gracefully
 * to a smoothstep-masked software progressive blend on API &lt; 31 or software canvases.
 */
final class AppleNowPlayingBackdropRenderer {

    private static final int TIER_COUNT = 4;
    private static final float CAPTURE_SCALE = 0.50f;

    private static final float[] RADII_SUBTLE_DP = {3.5f, 9.0f, 19.0f, 34.0f};
    private static final float[] RADII_BALANCED_DP = {5.5f, 14.0f, 28.0f, 50.0f};
    private static final float[] RADII_STRONG_DP = {8.0f, 20.0f, 38.0f, 66.0f};
    private static final float[] TIER_STARTS = {0.00f, 0.20f, 0.44f, 0.68f};

    private final Paint bitmapPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint featherMaskPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint topScrimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bottomScrimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint[] tierMaskPaints = new Paint[TIER_COUNT];
    private final Paint softwareBlurMaskPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Rect srcRect = new Rect();
    private final RectF dstRect = new RectF();

    private RenderNode sourceNode;
    private RenderNode[] tierNodes;

    // Mask & scrim caches
    private int cachedMaskW = -1;
    private int cachedMaskH = -1;
    private float cachedHeroH = -1f;
    private float cachedBlurStartFrac = -1f;
    private float cachedTopScrimEnd = -1f;
    private int cachedTintBaseColor = 0;
    private int cachedBottomScrimAlpha = -1;

    // Captured source cache key
    private boolean hasCapturedSource = false;
    private int capW = -1;
    private int capH = -1;
    private int capBlurStrength = -1;
    private float capBlurMult = -1f;
    private int capBaseColor = 0;
    private float capHeroH = -1f;
    private float capBlurFadeAlpha = -1f;
    private int capPrevXb = Integer.MIN_VALUE;
    private int capCurXb = Integer.MIN_VALUE;
    private int capPeekXb = Integer.MIN_VALUE;
    private int capPeekAlphaB = -1;
    private boolean capShowPrev = false;
    private int capPrevAlphaB = -1;
    private int capCurAlphaB = -1;
    private Bitmap capCurrentCover;
    private Bitmap capPrevCover;
    private Bitmap capCurrentBlur;
    private Bitmap capPrevBlur;
    private Bitmap capPeekCover;

    AppleNowPlayingBackdropRenderer() {
        PorterDuffXfermode dstIn = new PorterDuffXfermode(PorterDuff.Mode.DST_IN);
        featherMaskPaint.setXfermode(dstIn);
        softwareBlurMaskPaint.setXfermode(dstIn);
        for (int i = 0; i < TIER_COUNT; i++) {
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setXfermode(dstIn);
            tierMaskPaints[i] = p;
        }
        if (Build.VERSION.SDK_INT >= 31) {
            sourceNode = new RenderNode("mt_apple_np_src");
            sourceNode.setForceDarkAllowed(false);
            tierNodes = new RenderNode[TIER_COUNT];
            for (int i = 0; i < TIER_COUNT; i++) {
                tierNodes[i] = new RenderNode("mt_apple_np_t" + i);
                tierNodes[i].setForceDarkAllowed(false);
            }
        }
    }

    /**
     * Computes how far down the full-bleed cover extends before seamlessly feathering
     * into the full-screen blurred cover substrate.
     */
    static float computeHeroHeight(int w, int h, float titleTopPx, float density) {
        if (w <= 0 || h <= 0) {
            return 0f;
        }
        float minH = w * 1.04f;
        float maxH = h * 0.68f;
        float anchorH = titleTopPx + 78f * density;
        return Math.max(Math.min(minH, h * 0.72f), Math.min(maxH, anchorH));
    }

    /**
     * Computes the vertical Y fraction where progressive blur begins ramping from sharp.
     * Matches the concept layout where the subject remains crisp above the title area
     * and smoothly dissolves into mist right across the track title &amp; waveform.
     */
    static float computeBlurStartFrac(int h, float titleTopPx, float density) {
        if (h <= 0) {
            return 0.45f;
        }
        float startPx = titleTopPx - 112f * density;
        float clamped = Math.max(h * 0.36f, Math.min(h * 0.50f, startPx));
        return clamped / (float) h;
    }

    void draw(
            Canvas canvas,
            int w,
            int h,
            float density,
            float collapseBottomPx,
            float titleTopPx,
            Bitmap prevCover,
            Bitmap currentCover,
            boolean showPrev,
            float prevX,
            float currentX,
            float prevAlpha,
            float currentAlpha,
            Bitmap prevBlur,
            Bitmap currentBlur,
            float blurFadeAlpha,
            Bitmap peekCover,
            float peekX,
            float peekAlpha,
            int dominantTintColor,
            float coverAvgLuma,
            float lyricsReveal,
            float globalAlpha
    ) {
        float a = clamp01(globalAlpha);
        if (canvas == null || w <= 0 || h <= 0 || a <= 0.004f) {
            return;
        }

        float heroH = computeHeroHeight(w, h, titleTopPx, density);
        float blurStartFrac = computeBlurStartFrac(h, titleTopPx, density);
        float topScrimEnd = Math.max(80f * density, collapseBottomPx + 30f * density);
        int opaqueTint = dominantTintColor | 0xFF000000;
        boolean dimEnabled = MaterialYouConfig.isAppleBackdropDimEnabled();
        int maxBottomScrimA = dimEnabled
                ? Math.round(clamp(76f + coverAvgLuma * 62f, 72f, 134f))
                : 46;

        ensureShaders(w, h, heroH, blurStartFrac, topScrimEnd, opaqueTint, maxBottomScrimA);

        int saveAlpha = a < 0.996f
                ? canvas.saveLayerAlpha(0f, 0f, w, h, Math.round(255f * a))
                : -1;

        try {
            boolean canHardware = Build.VERSION.SDK_INT >= 31
                    && canvas.isHardwareAccelerated()
                    && sourceNode != null
                    && tierNodes != null;

            float safeBlurFade = clamp01(blurFadeAlpha);
            float safePeekAlpha = clamp01(peekAlpha);

            if (canHardware) {
                drawHardwareProgressive(
                        canvas, w, h, density, heroH, blurStartFrac,
                        prevCover, currentCover, showPrev, prevX, currentX, prevAlpha, currentAlpha,
                        prevBlur, currentBlur, safeBlurFade,
                        peekCover, peekX, safePeekAlpha,
                        opaqueTint
                );
            } else {
                drawSoftwareFallback(
                        canvas, w, h, heroH,
                        prevCover, currentCover, showPrev, prevX, currentX, prevAlpha, currentAlpha,
                        prevBlur, currentBlur, safeBlurFade,
                        peekCover, peekX, safePeekAlpha,
                        opaqueTint
                );
            }

            // Subtle top darkening scrim behind status bar & "Now Playing" header
            if (topScrimPaint.getShader() != null) {
                canvas.drawRect(0f, 0f, w, topScrimEnd, topScrimPaint);
            }

            // Gentle cover-tinted bottom scrim so white text & controls stay crisp over bright art
            if (bottomScrimPaint.getShader() != null) {
                canvas.drawRect(0f, 0f, w, h, bottomScrimPaint);
            }

            // Deepen smoothly when full-screen lyrics morph open
            float lr = clamp01(lyricsReveal);
            if (lr > 0.01f) {
                // First fade in full-screen blurred cover over sharp upper art
                if (currentBlur != null && !currentBlur.isRecycled()) {
                    bitmapPaint.setAlpha(Math.round(255f * lr));
                    drawCenterCrop(canvas, currentBlur, 0f, 0f, w, h, 1.08f, bitmapPaint);
                    bitmapPaint.setAlpha(255);
                }
                fillPaint.setStyle(Paint.Style.FILL);
                fillPaint.setColor(MaterialYouColorEngine.withAlpha(opaqueTint, Math.round(138f * lr)));
                canvas.drawRect(0f, 0f, w, h, fillPaint);
            }
        } finally {
            if (saveAlpha >= 0) {
                canvas.restoreToCount(saveAlpha);
            }
        }
    }

    private void drawHardwareProgressive(
            Canvas canvas,
            int w,
            int h,
            float density,
            float heroH,
            float blurStartFrac,
            Bitmap prevCover,
            Bitmap currentCover,
            boolean showPrev,
            float prevX,
            float currentX,
            float prevAlpha,
            float currentAlpha,
            Bitmap prevBlur,
            Bitmap currentBlur,
            float blurFadeAlpha,
            Bitmap peekCover,
            float peekX,
            float peekAlpha,
            int baseColor
    ) {
        if (Build.VERSION.SDK_INT < 31) {
            return;
        }
        int blurStrength = MaterialYouConfig.getAppleBlurStrength();
        float blurMult = Math.max(0.65f, Math.min(1.45f, MaterialYouConfig.getBlurIntensityMultiplier()));
        int blurFadeBucket = Math.round(blurFadeAlpha * 255f);
        int prevXb = Math.round(prevX);
        int curXb = Math.round(currentX);
        int peekXb = Math.round(peekX);
        int peekAlphaB = Math.round(peekAlpha * 255f);
        int prevAlphaB = Math.round(clamp01(prevAlpha) * 255f);
        int curAlphaB = Math.round(clamp01(currentAlpha) * 255f);

        boolean staleBitmap = isRecycledBitmap(capCurrentCover) || isRecycledBitmap(capPrevCover)
                || isRecycledBitmap(capCurrentBlur) || isRecycledBitmap(capPrevBlur)
                || isRecycledBitmap(capPeekCover);
        boolean needsRecapture = !hasCapturedSource
                || staleBitmap
                || capW != w
                || capH != h
                || Math.abs(capHeroH - heroH) > 0.75f
                || capBaseColor != baseColor
                || capCurrentCover != currentCover
                || capPrevCover != prevCover
                || capCurrentBlur != currentBlur
                || capPrevBlur != prevBlur
                || capPeekCover != peekCover
                || capShowPrev != showPrev
                || capPrevXb != prevXb
                || capCurXb != curXb
                || capPeekXb != peekXb
                || capPeekAlphaB != peekAlphaB
                || capPrevAlphaB != prevAlphaB
                || capCurAlphaB != curAlphaB
                || Math.round(capBlurFadeAlpha * 255f) != blurFadeBucket;

        boolean needsEffectUpdate = !hasCapturedSource
                || capW != w
                || capH != h
                || capBlurStrength != blurStrength
                || Math.abs(capBlurMult - blurMult) > 0.01f;

        if (needsRecapture || needsEffectUpdate) {
            float scale = CAPTURE_SCALE;
            int nodeW = Math.max(1, Math.round(w * scale));
            int nodeH = Math.max(1, Math.round(h * scale));

            if (needsRecapture) {
                boolean recording = false;
                try {
                    sourceNode.setPosition(0, 0, nodeW, nodeH);
                    RecordingCanvas rc = sourceNode.beginRecording(nodeW, nodeH);
                    recording = true;
                    rc.scale(scale, scale);
                    drawCompositeCoverScene(
                            rc, w, h, heroH,
                            prevCover, currentCover, showPrev, prevX, currentX, prevAlpha, currentAlpha,
                            prevBlur, currentBlur, blurFadeAlpha,
                            peekCover, peekX, peekAlpha,
                            baseColor
                    );
                } catch (Throwable ignored) {
                    hasCapturedSource = false;
                    drawSoftwareFallback(
                            canvas, w, h, heroH,
                            prevCover, currentCover, showPrev, prevX, currentX, prevAlpha, currentAlpha,
                            prevBlur, currentBlur, blurFadeAlpha,
                            peekCover, peekX, peekAlpha,
                            baseColor
                    );
                    return;
                } finally {
                    if (recording) {
                        try {
                            sourceNode.endRecording();
                        } catch (Throwable ignored) {
                            hasCapturedSource = false;
                        }
                    }
                }
            }

            float[] radiiDp = resolveRadiiDp(blurStrength);
            for (int i = 0; i < TIER_COUNT; i++) {
                RenderNode tier = tierNodes[i];
                tier.setPosition(0, 0, nodeW, nodeH);
                if (needsEffectUpdate) {
                    float radiusPx = Math.max(0.75f, radiiDp[i] * density * blurMult * scale);
                    tier.setRenderEffect(RenderEffect.createBlurEffect(
                            radiusPx, radiusPx, Shader.TileMode.CLAMP));
                }
                if (needsRecapture || needsEffectUpdate) {
                    boolean tierRec = false;
                    try {
                        RecordingCanvas tc = tier.beginRecording(nodeW, nodeH);
                        tierRec = true;
                        tc.drawRenderNode(sourceNode);
                    } catch (Throwable ignored) {
                        hasCapturedSource = false;
                        drawSoftwareFallback(
                                canvas, w, h, heroH,
                                prevCover, currentCover, showPrev, prevX, currentX, prevAlpha, currentAlpha,
                                prevBlur, currentBlur, blurFadeAlpha,
                                peekCover, peekX, peekAlpha,
                                baseColor
                        );
                        return;
                    } finally {
                        if (tierRec) {
                            try {
                                tier.endRecording();
                            } catch (Throwable ignored) {
                            }
                        }
                    }
                }
            }

            capW = w;
            capH = h;
            capHeroH = heroH;
            capBaseColor = baseColor;
            capBlurStrength = blurStrength;
            capBlurMult = blurMult;
            capCurrentCover = currentCover;
            capPrevCover = prevCover;
            capCurrentBlur = currentBlur;
            capPrevBlur = prevBlur;
            capPeekCover = peekCover;
            capShowPrev = showPrev;
            capPrevXb = prevXb;
            capCurXb = curXb;
            capPeekXb = peekXb;
            capPeekAlphaB = peekAlphaB;
            capPrevAlphaB = prevAlphaB;
            capCurAlphaB = curAlphaB;
            capBlurFadeAlpha = blurFadeAlpha;
            hasCapturedSource = true;
        }

        // 1. Sharp base composite drawn directly (always visible, never depends on RenderNodes)
        drawCompositeCoverScene(
                canvas, w, h, heroH,
                prevCover, currentCover, showPrev, prevX, currentX, prevAlpha, currentAlpha,
                prevBlur, currentBlur, blurFadeAlpha,
                peekCover, peekX, peekAlpha,
                baseColor
        );
        float invScale = 1f / CAPTURE_SCALE;

        // 2. Cascaded GPU Gaussian progressive blur tiers with smoothstep DST_IN masks
        for (int i = 0; i < TIER_COUNT; i++) {
            float bandStart = remapBandFrac(blurStartFrac, TIER_STARTS[i]);
            int bandTop = Math.max(0, (int) Math.floor(h * bandStart));
            if (bandTop >= h) {
                continue;
            }
            int sc = canvas.saveLayer(0f, bandTop, w, h, null);
            canvas.save();
            canvas.scale(invScale, invScale);
            canvas.drawRenderNode(tierNodes[i]);
            canvas.restore();
            canvas.drawRect(0f, bandTop, w, h, tierMaskPaints[i]);
            canvas.restoreToCount(sc);
        }
    }

    private void drawCompositeCoverScene(
            Canvas canvas,
            int w,
            int h,
            float heroH,
            Bitmap prevCover,
            Bitmap currentCover,
            boolean showPrev,
            float prevX,
            float currentX,
            float prevAlpha,
            float currentAlpha,
            Bitmap prevBlur,
            Bitmap currentBlur,
            float blurFadeAlpha,
            Bitmap peekCover,
            float peekX,
            float peekAlpha,
            int baseColor
    ) {
        // Substrate fill
        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setColor(baseColor);
        canvas.drawRect(0f, 0f, w, h, fillPaint);

        // Full-screen blurred substrate ensures seamless rich color all the way to nav bar
        if (prevBlur != null && !prevBlur.isRecycled()) {
            bitmapPaint.setAlpha(255);
            drawCenterCrop(canvas, prevBlur, 0f, 0f, w, h, 1.06f, bitmapPaint);
        }
        if (currentBlur != null && !currentBlur.isRecycled()) {
            bitmapPaint.setAlpha(Math.round(255f * blurFadeAlpha));
            drawCenterCrop(canvas, currentBlur, 0f, 0f, w, h, 1.06f, bitmapPaint);
        }
        bitmapPaint.setAlpha(255);

        // Full-bleed sharp hero cover feathered seamlessly into the blurred substrate
        int heroSave = canvas.saveLayer(0f, 0f, w, heroH, null);
        // Filmstrip: outgoing, incoming and peeking covers slide as one continuous strip.
        // Covers away from the center soften (blur-like) and fade.
        if (showPrev && prevCover != null && !prevCover.isRecycled()) {
            drawStripCover(canvas, prevCover, prevX, w, heroH, prevAlpha);
        }
        if (currentCover != null && !currentCover.isRecycled()) {
            drawStripCover(canvas, currentCover, currentX, w, heroH, currentAlpha);
        } else if (!showPrev && prevCover != null && !prevCover.isRecycled()) {
            drawStripCover(canvas, prevCover, currentX, w, heroH, 1f);
        }
        if (peekCover != null && !peekCover.isRecycled() && peekAlpha > 0.01f) {
            drawStripCover(canvas, peekCover, peekX, w, heroH, peekAlpha);
        }
        bitmapPaint.setAlpha(255);
        if (featherMaskPaint.getShader() != null) {
            canvas.drawRect(0f, 0f, w, heroH, featherMaskPaint);
        }
        canvas.restoreToCount(heroSave);
    }

    private final java.util.LinkedHashMap<Bitmap, Bitmap> tinyCache = new java.util.LinkedHashMap<>();

    private Bitmap getTiny(Bitmap src) {
        Bitmap tiny = tinyCache.get(src);
        if (tiny != null && !tiny.isRecycled()) {
            return tiny;
        }
        try {
            int sw = Math.max(1, src.getWidth());
            int sh = Math.max(1, src.getHeight());
            int tw = 48;
            int th = Math.max(1, Math.round(48f * sh / sw));
            Bitmap scaled = Bitmap.createScaledBitmap(src, tw, th, true);
            int[] pixels = new int[tw * th];
            int[] temp = new int[tw * th];
            int[] blurred = new int[tw * th];
            scaled.getPixels(pixels, 0, tw, 0, 0, tw, th);
            boxBlurTiny(pixels, temp, tw, th, 2, true);
            boxBlurTiny(temp, blurred, tw, th, 2, false);
            tiny = Bitmap.createBitmap(tw, th, Bitmap.Config.ARGB_8888);
            tiny.setPixels(blurred, 0, tw, 0, 0, tw, th);
            if (scaled != src) {
                scaled.recycle();
            }
        } catch (Throwable ignored) {
            return null;
        }
        tinyCache.put(src, tiny);
        while (tinyCache.size() > 8) {
            Bitmap eldest = tinyCache.keySet().iterator().next();
            tinyCache.remove(eldest);
        }
        return tiny;
    }

    private static void boxBlurTiny(int[] input, int[] output, int w, int h, int radius, boolean horizontal) {
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int count = 0;
                int a = 0;
                int r = 0;
                int g = 0;
                int b = 0;
                for (int d = -radius; d <= radius; d++) {
                    int sx = horizontal ? x + d : x;
                    int sy = horizontal ? y : y + d;
                    if (sx < 0 || sx >= w || sy < 0 || sy >= h) {
                        continue;
                    }
                    int color = input[sy * w + sx];
                    a += Color.alpha(color);
                    r += Color.red(color);
                    g += Color.green(color);
                    b += Color.blue(color);
                    count++;
                }
                output[y * w + x] = Color.argb(a / count, r / count, g / count, b / count);
            }
        }
    }

    /**
     * Draws one cover of the filmstrip. The further it is from the center the more it
     * dissolves into a soft low-res (blur-like) version, slightly scales up, and fades.
     */
    private void drawStripCover(Canvas canvas, Bitmap bmp, float x, int w, float heroH, float alpha) {
        float baseA = clamp01(alpha);
        if (baseA <= 0.004f) {
            return;
        }
        float bf = smoothstep01(Math.abs(x) / (0.85f * Math.max(1, w)));
        float scale = 1f + 0.06f * bf;
        Bitmap tiny = bf > 0.02f ? getTiny(bmp) : null;
        if (tiny != null) {
            bitmapPaint.setAlpha(Math.round(255f * baseA * bf));
            drawCenterCrop(canvas, tiny, x, 0f, w, heroH, scale, bitmapPaint);
        }
        float sharpA = baseA * (1f - bf);
        if (sharpA > 0.004f) {
            bitmapPaint.setAlpha(Math.round(255f * sharpA));
            drawCenterCrop(canvas, bmp, x, 0f, w, heroH, scale, bitmapPaint);
        }
        bitmapPaint.setAlpha(255);
    }

    private void drawSoftwareFallback(
            Canvas canvas,
            int w,
            int h,
            float heroH,
            Bitmap prevCover,
            Bitmap currentCover,
            boolean showPrev,
            float prevX,
            float currentX,
            float prevAlpha,
            float currentAlpha,
            Bitmap prevBlur,
            Bitmap currentBlur,
            float blurFadeAlpha,
            Bitmap peekCover,
            float peekX,
            float peekAlpha,
            int baseColor
    ) {
        drawCompositeCoverScene(
                canvas, w, h, heroH,
                prevCover, currentCover, showPrev, prevX, currentX, prevAlpha, currentAlpha,
                prevBlur, currentBlur, blurFadeAlpha,
                peekCover, peekX, peekAlpha,
                baseColor
        );
        // Smooth progressive blend of the pre-blurred cover bitmap over the sharp artwork
        if (currentBlur != null && !currentBlur.isRecycled() && softwareBlurMaskPaint.getShader() != null) {
            int sc = canvas.saveLayer(0f, 0f, w, h, null);
            bitmapPaint.setAlpha(255);
            drawCenterCrop(canvas, currentBlur, 0f, 0f, w, h, 1.06f, bitmapPaint);
            canvas.drawRect(0f, 0f, w, h, softwareBlurMaskPaint);
            canvas.restoreToCount(sc);
        }
    }

    private void drawCenterCrop(
            Canvas canvas,
            Bitmap bmp,
            float leftOffset,
            float topOffset,
            float targetW,
            float targetH,
            float extraScale,
            Paint paint
    ) {
        int bw = bmp.getWidth();
        int bh = bmp.getHeight();
        if (bw <= 0 || bh <= 0 || targetW <= 0f || targetH <= 0f) {
            return;
        }
        float scale = Math.max(targetW / bw, targetH / bh) * extraScale;
        float drawW = bw * scale;
        float drawH = bh * scale;
        float left = leftOffset + (targetW - drawW) * 0.5f;
        // Favor top framing slightly (0.30 instead of 0.50) so portraits/faces never get cropped!
        float top = topOffset + (targetH - drawH) * 0.30f;
        srcRect.set(0, 0, bw, bh);
        dstRect.set(left, top, left + drawW, top + drawH);
        canvas.drawBitmap(bmp, srcRect, dstRect, paint);
    }

    private void ensureShaders(
            int w,
            int h,
            float heroH,
            float blurStartFrac,
            float topScrimEnd,
            int tintBaseColor,
            int bottomScrimAlpha
    ) {
        if (cachedMaskW == w
                && cachedMaskH == h
                && Math.abs(cachedHeroH - heroH) < 0.75f
                && Math.abs(cachedBlurStartFrac - blurStartFrac) < 0.002f
                && Math.abs(cachedTopScrimEnd - topScrimEnd) < 0.75f
                && cachedTintBaseColor == tintBaseColor
                && cachedBottomScrimAlpha == bottomScrimAlpha) {
            return;
        }
        cachedMaskW = w;
        cachedMaskH = h;
        cachedHeroH = heroH;
        cachedBlurStartFrac = blurStartFrac;
        cachedTopScrimEnd = topScrimEnd;
        cachedTintBaseColor = tintBaseColor;
        cachedBottomScrimAlpha = bottomScrimAlpha;

        // 1. Hero bottom feather mask (smoothly fades bottom 24% of sharp hero into blurred substrate)
        final int steps = 16;
        int[] featherColors = new int[steps];
        float[] featherPos = new float[steps];
        for (int s = 0; s < steps; s++) {
            float pos = s / (float) (steps - 1);
            featherPos[s] = pos;
            float u = clamp01((pos - 0.74f) / 0.26f);
            float alpha = 1f - smoothstep01(u);
            featherColors[s] = Color.argb(Math.round(alpha * 255f), 255, 255, 255);
        }
        featherMaskPaint.setShader(new LinearGradient(
                0f, 0f, 0f, Math.max(1f, heroH), featherColors, featherPos, Shader.TileMode.CLAMP));

        // 2. Multi-tier progressive blur DST_IN masks (overlapping smoothsteps -> zero halos)
        for (int t = 0; t < TIER_COUNT; t++) {
            float startNorm = TIER_STARTS[t];
            float endNorm = (t + 1 < TIER_COUNT) ? Math.min(1f, TIER_STARTS[t + 1] + 0.16f) : 1f;
            float bandStart = remapBandFrac(blurStartFrac, startNorm);
            float bandFull = remapBandFrac(blurStartFrac, endNorm);

            int[] colors = new int[steps];
            float[] pos = new float[steps];
            for (int s = 0; s < steps; s++) {
                float p = s / (float) (steps - 1);
                pos[s] = p;
                float u = clamp01((p - bandStart) / Math.max(0.001f, bandFull - bandStart));
                colors[s] = Color.argb(Math.round(smoothstep01(u) * 255f), 255, 255, 255);
            }
            tierMaskPaints[t].setShader(new LinearGradient(
                    0f, 0f, 0f, h, colors, pos, Shader.TileMode.CLAMP));
        }

        // 3. Software fallback mask (fades blurred cover in from blurStartFrac -> ~heroH/h)
        float swEnd = Math.min(0.86f, Math.max(blurStartFrac + 0.22f, heroH / (float) h));
        int[] swColors = new int[steps];
        float[] swPos = new float[steps];
        for (int s = 0; s < steps; s++) {
            float p = s / (float) (steps - 1);
            swPos[s] = p;
            float u = clamp01((p - blurStartFrac) / Math.max(0.001f, swEnd - blurStartFrac));
            swColors[s] = Color.argb(Math.round(smoothstep01(u) * 255f), 255, 255, 255);
        }
        softwareBlurMaskPaint.setShader(new LinearGradient(
                0f, 0f, 0f, h, swColors, swPos, Shader.TileMode.CLAMP));

        // 4. Subtle top scrim behind status bar & "Now Playing" header
        topScrimPaint.setShader(new LinearGradient(
                0f, 0f, 0f, topScrimEnd,
                new int[]{0x5C000000, 0x2A000000, 0x00000000},
                new float[]{0f, 0.48f, 1f},
                Shader.TileMode.CLAMP));

        // 5. Gentle cover-tinted bottom scrim (preserves the milky glow through the blur while keeping white text sharp)
        float scrimStart = Math.max(0.32f, blurStartFrac + 0.04f);
        int[] botColors = new int[steps];
        float[] botPos = new float[steps];
        for (int s = 0; s < steps; s++) {
            float p = s / (float) (steps - 1);
            botPos[s] = p;
            float u = clamp01((p - scrimStart) / Math.max(0.001f, 1f - scrimStart));
            // Slightly gentler ramp around the title so the cover's bright tones radiate softly through
            float shaped = smoothstep01(u) * (0.42f + 0.58f * u);
            botColors[s] = MaterialYouColorEngine.withAlpha(
                    tintBaseColor, Math.round(bottomScrimAlpha * shaped));
        }
        bottomScrimPaint.setShader(new LinearGradient(
                0f, 0f, 0f, h, botColors, botPos, Shader.TileMode.CLAMP));
    }

    private static boolean isRecycledBitmap(Bitmap b) {
        return b != null && b.isRecycled();
    }

    private static float[] resolveRadiiDp(int strength) {
        if (strength == MaterialYouConfig.APPLE_BLUR_SUBTLE) {
            return RADII_SUBTLE_DP;
        }
        if (strength == MaterialYouConfig.APPLE_BLUR_STRONG) {
            return RADII_STRONG_DP;
        }
        return RADII_BALANCED_DP;
    }

    private static float remapBandFrac(float blurStartFrac, float normPos) {
        return blurStartFrac + clamp01(normPos) * (1f - blurStartFrac);
    }

    private static float smoothstep01(float x) {
        float c = clamp01(x);
        return c * c * (3f - 2f * c);
    }

    private static float clamp01(float v) {
        return v < 0f ? 0f : (v > 1f ? 1f : v);
    }

    private static float clamp(float v, float min, float max) {
        return v < min ? min : (v > max ? max : v);
    }

    void release() {
        hasCapturedSource = false;
        capCurrentCover = null;
        capPrevCover = null;
        capCurrentBlur = null;
        capPrevBlur = null;
        capPeekCover = null;
    }
}
