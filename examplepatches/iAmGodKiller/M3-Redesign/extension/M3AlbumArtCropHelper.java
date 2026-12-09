package app.morphe.extension.music.patches.miniplayer;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Read-only album-art square crop, video surface lookup, and baked letterbox/pillarbox
 * black-bar detector used by M3NavigationFilter's miniplayer styling and ambient sampler.
 */
final class M3AlbumArtCropHelper {

    private static final int ART_BAR_SAMPLE_SIZE = 64;
    private static final int MAX_SEARCH_DEPTH = 7;
    private static final int MIN_ALBUM_ART_PX = 48;
    private static final int MIN_VIDEO_SURFACE_PX = 64;
    private static final int MIN_CROP_SIDE_PX = 32;
    private static final int MIN_OPAQUE_ALPHA = 160;
    private static final int MIN_OPAQUE_SAMPLE_PIXELS = 256;
    private static final int MAX_BAR_SCAN_ROWS = 24;
    private static final int BLACK_CHANNEL_THRESHOLD = 30;
    private static final int LIT_INTERIOR_CHANNEL_THRESHOLD = 36;
    private static final float BLACK_LINE_RATIO = 0.88f;
    private static final float MIN_LIT_INTERIOR_RATIO = 0.16f;
    private static final Map<Drawable, float[]> artBarBoundsCache = new WeakHashMap<>();
    private static final Map<Drawable, Integer> artBarSigCache = new WeakHashMap<>();
    @Nullable private static Bitmap artBarScratchBitmap = null;
    @Nullable private static Canvas artBarScratchCanvas = null;
    private static final int[] artBarScratchPixels = new int[ART_BAR_SAMPLE_SIZE * ART_BAR_SAMPLE_SIZE];
    private static final Rect artBarSavedBounds = new Rect();
    private static final Rect artBarDstRect = new Rect(0, 0, ART_BAR_SAMPLE_SIZE, ART_BAR_SAMPLE_SIZE);
    private static final RectF tmpArtRectF = new RectF();

    private M3AlbumArtCropHelper() {}

    static void clearCache() {
        artBarBoundsCache.clear();
        artBarSigCache.clear();
    }

    @Nullable
    static ImageView findLargestAlbumImageView(View view, @Nullable ImageView best, int depth) {
        if (view == null || depth > MAX_SEARCH_DEPTH || view.getVisibility() != View.VISIBLE) return best;
        if (view instanceof ImageView iv) {
            Drawable d = iv.getDrawable();
            if (d != null) {
                int iw = Math.max(iv.getWidth(), d.getIntrinsicWidth());
                int ih = Math.max(iv.getHeight(), d.getIntrinsicHeight());
                if (iw >= MIN_ALBUM_ART_PX && ih >= MIN_ALBUM_ART_PX) {
                    long area = (long) iw * (long) ih;
                    long bestArea = 0L;
                    if (best != null && best.getDrawable() != null) {
                        int bw = Math.max(best.getWidth(), best.getDrawable().getIntrinsicWidth());
                        int bh = Math.max(best.getHeight(), best.getDrawable().getIntrinsicHeight());
                        bestArea = (long) bw * (long) bh;
                    }
                    if (best == null || area > bestArea) {
                        best = iv;
                    }
                }
            }
            return best;
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                best = findLargestAlbumImageView(vg.getChildAt(i), best, depth + 1);
            }
        }
        return best;
    }

    @Nullable
    static View findLargestVideoSurface(@Nullable View view, @Nullable View best, int depth) {
        if (view == null || depth > MAX_SEARCH_DEPTH || view.getVisibility() != View.VISIBLE || view.getAlpha() <= 0.05f) {
            return best;
        }
        if (view instanceof SurfaceView || view instanceof TextureView) {
            int w = view.getWidth();
            int h = view.getHeight();
            if (w >= MIN_VIDEO_SURFACE_PX && h >= MIN_VIDEO_SURFACE_PX) {
                long area = (long) w * (long) h;
                long bestArea = (best != null) ? ((long) best.getWidth() * (long) best.getHeight()) : 0L;
                if (best == null || area > bestArea) {
                    best = view;
                }
            }
            return best;
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                best = findLargestVideoSurface(vg.getChildAt(i), best, depth + 1);
            }
        }
        return best;
    }

    // Computes the largest centered non-black square crop in artContainer coords for the miniplayer (read-only)
    static int[] computeMiniplayerArtSquareCrop(
            View artContainer, int defaultL, int defaultT, int defaultSide
    ) {
        int cropL = defaultL;
        int cropT = defaultT;
        int side = defaultSide;

        ImageView primaryArtIv = findLargestAlbumImageView(artContainer, null, 0);
        boolean isShowingAlbumArt = primaryArtIv != null
                && primaryArtIv.isShown()
                && primaryArtIv.getAlpha() > 0.1f
                && primaryArtIv.getWidth() > 0
                && primaryArtIv.getHeight() > 0
                && primaryArtIv.getDrawable() != null;

        if (isShowingAlbumArt) {
            int[] relBounds = M3NavigationFilter.computeRelativeBounds(primaryArtIv, artContainer);
            if (relBounds != null) {
                float ivL = relBounds[0] + primaryArtIv.getPaddingLeft();
                float ivT = relBounds[1] + primaryArtIv.getPaddingTop();
                float ivR = relBounds[2] - primaryArtIv.getPaddingRight();
                float ivB = relBounds[3] - primaryArtIv.getPaddingBottom();
                float cw = ivR - ivL;
                float ch = ivB - ivT;
                if (cw >= MIN_CROP_SIDE_PX && ch >= MIN_CROP_SIDE_PX) {
                    Drawable d = primaryArtIv.getDrawable();
                    int dw = resolveDrawableIntrinsicWidth(d);
                    int dh = resolveDrawableIntrinsicHeight(d);

                    float drawL = 0f, drawT = 0f, drawR = cw, drawB = ch;
                    if (dw > 0 && dh > 0) {
                        ImageView.ScaleType st = primaryArtIv.getScaleType();
                        if (st == ImageView.ScaleType.FIT_XY) {
                            drawL = 0f; drawT = 0f; drawR = cw; drawB = ch;
                        } else if (st == ImageView.ScaleType.CENTER_CROP) {
                            float s = Math.max(cw / (float) dw, ch / (float) dh);
                            float w = dw * s, h = dh * s;
                            drawL = (cw - w) * 0.5f;
                            drawT = (ch - h) * 0.5f;
                            drawR = drawL + w;
                            drawB = drawT + h;
                        } else if (st == ImageView.ScaleType.CENTER_INSIDE) {
                            float s = (dw <= cw && dh <= ch) ? 1f : Math.min(cw / (float) dw, ch / (float) dh);
                            float w = dw * s, h = dh * s;
                            drawL = (cw - w) * 0.5f;
                            drawT = (ch - h) * 0.5f;
                            drawR = drawL + w;
                            drawB = drawT + h;
                        } else if (st == ImageView.ScaleType.CENTER) {
                            drawL = (cw - dw) * 0.5f;
                            drawT = (ch - dh) * 0.5f;
                            drawR = drawL + dw;
                            drawB = drawT + dh;
                        } else if (st == ImageView.ScaleType.FIT_START) {
                            float s = Math.min(cw / (float) dw, ch / (float) dh);
                            drawL = 0f; drawT = 0f; drawR = dw * s; drawB = dh * s;
                        } else if (st == ImageView.ScaleType.FIT_END) {
                            float s = Math.min(cw / (float) dw, ch / (float) dh);
                            float w = dw * s, h = dh * s;
                            drawL = cw - w; drawT = ch - h; drawR = cw; drawB = ch;
                        } else if (st == ImageView.ScaleType.MATRIX) {
                            tmpArtRectF.set(0f, 0f, dw, dh);
                            primaryArtIv.getImageMatrix().mapRect(tmpArtRectF);
                            drawL = tmpArtRectF.left;
                            drawT = tmpArtRectF.top;
                            drawR = tmpArtRectF.right;
                            drawB = tmpArtRectF.bottom;
                        } else {
                            // FIT_CENTER (default)
                            float s = Math.min(cw / (float) dw, ch / (float) dh);
                            float w = dw * s, h = dh * s;
                            drawL = (cw - w) * 0.5f;
                            drawT = (ch - h) * 0.5f;
                            drawR = drawL + w;
                            drawB = drawT + h;
                        }
                    }

                    // Exclude any baked-in black letterbox/pillarbox bars from the active artwork region
                    float[] active = getCachedActiveArtBounds(d);
                    float drawW = Math.max(1f, drawR - drawL);
                    float drawH = Math.max(1f, drawB - drawT);
                    float visL = Math.max(0f, drawL + active[0] * drawW);
                    float visT = Math.max(0f, drawT + active[1] * drawH);
                    float visR = Math.min(cw, drawL + active[2] * drawW);
                    float visB = Math.min(ch, drawT + active[3] * drawH);

                    float visW = visR - visL;
                    float visH = visB - visT;
                    float sq = Math.min(visW, visH);
                    if (sq >= MIN_CROP_SIDE_PX) {
                        side = Math.round(sq);
                        cropL = Math.round(ivL + (visL + visR) * 0.5f - side * 0.5f);
                        cropT = Math.round(ivT + (visT + visB) * 0.5f - side * 0.5f);
                        return new int[]{cropL, cropT, cropL + side, cropT + side};
                    }
                }
            }
            return new int[]{cropL, cropT, cropL + side, cropT + side};
        }

        // Video mode: crop centered square directly inside the visible video surface
        View videoSurface = findLargestVideoSurface(artContainer, null, 0);
        if (videoSurface != null) {
            int[] vBounds = M3NavigationFilter.computeRelativeBounds(videoSurface, artContainer);
            if (vBounds != null) {
                int vw = vBounds[2] - vBounds[0];
                int vh = vBounds[3] - vBounds[1];
                int vSide = Math.min(vw, vh);
                if (vSide >= MIN_CROP_SIDE_PX) {
                    cropL = vBounds[0] + (vw - vSide) / 2;
                    cropT = vBounds[1] + (vh - vSide) / 2;
                    return new int[]{cropL, cropT, cropL + vSide, cropT + vSide};
                }
            }
        }
        return new int[]{cropL, cropT, cropL + side, cropT + side};
    }

    static Drawable unwrapTopDrawable(Drawable drawable) {
        Drawable cur = drawable;
        int guard = 0;
        while (cur instanceof LayerDrawable ld && ld.getNumberOfLayers() > 0 && guard < 4) {
            Drawable top = ld.getDrawable(ld.getNumberOfLayers() - 1);
            if (top == null || top == cur) break;
            cur = top;
            guard++;
        }
        return cur;
    }

    private static int resolveDrawableIntrinsicWidth(Drawable drawable) {
        int w = drawable.getIntrinsicWidth();
        if (w > 0) return w;
        Drawable top = unwrapTopDrawable(drawable);
        return top.getIntrinsicWidth();
    }

    private static int resolveDrawableIntrinsicHeight(Drawable drawable) {
        int h = drawable.getIntrinsicHeight();
        if (h > 0) return h;
        Drawable top = unwrapTopDrawable(drawable);
        return top.getIntrinsicHeight();
    }

    private static int computeDrawableContentSignature(Drawable drawable) {
        Drawable top = unwrapTopDrawable(drawable);
        int sig = System.identityHashCode(drawable) * 31
                + System.identityHashCode(top) * 17
                + top.getIntrinsicWidth() * 13
                + top.getIntrinsicHeight() * 7;
        if (top instanceof BitmapDrawable bd && bd.getBitmap() != null && !bd.getBitmap().isRecycled()) {
            Bitmap bmp = bd.getBitmap();
            sig = sig * 31 + System.identityHashCode(bmp) + bmp.getGenerationId();
        }
        return sig;
    }

    // Safely renders a Drawable (including Android 8+ Glide HARDWARE bitmaps) into a software scratch Canvas
    static boolean drawDrawableToSoftwareCanvas(
            Drawable drawable, Canvas dstCanvas, Rect dstRect, Rect savedBounds
    ) {
        Drawable sampleTarget = unwrapTopDrawable(drawable);
        if (sampleTarget.getIntrinsicWidth() <= 0 || sampleTarget.getIntrinsicHeight() <= 0) {
            sampleTarget = drawable;
        }
        Bitmap directBmp = (sampleTarget instanceof BitmapDrawable bd) ? bd.getBitmap() : null;
        if (directBmp != null && !directBmp.isRecycled() && directBmp.getWidth() > 0 && directBmp.getHeight() > 0) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && directBmp.getConfig() == Bitmap.Config.HARDWARE) {
                Bitmap swCopy = null;
                try {
                    swCopy = directBmp.copy(Bitmap.Config.ARGB_8888, false);
                    if (swCopy != null) {
                        dstCanvas.drawBitmap(swCopy, null, dstRect, null);
                        return true;
                    }
                } catch (Exception ex) {
                    Logger.printException(() -> "Hardware bitmap software copy failure", ex);
                    return false;
                } finally {
                    if (swCopy != null && !swCopy.isRecycled()) {
                        swCopy.recycle();
                    }
                }
                return false;
            }
            dstCanvas.drawBitmap(directBmp, null, dstRect, null);
            return true;
        }
        boolean boundsMutated = false;
        try {
            savedBounds.set(sampleTarget.getBounds());
            boundsMutated = true;
            sampleTarget.setBounds(dstRect.left, dstRect.top, dstRect.right, dstRect.bottom);
            sampleTarget.draw(dstCanvas);
            sampleTarget.setBounds(savedBounds);
            boundsMutated = false;
            return true;
        } catch (Exception ex) {
            Logger.printException(() -> "drawDrawableToSoftwareCanvas failure", ex);
            if (boundsMutated) {
                try {
                    sampleTarget.setBounds(savedBounds);
                } catch (Exception restoreEx) {
                    Logger.printException(() -> "Drawable bounds restore failure", restoreEx);
                }
            }
            return false;
        }
    }

    private static float[] getCachedActiveArtBounds(Drawable drawable) {
        int sig = computeDrawableContentSignature(drawable);
        Integer cachedSig = artBarSigCache.get(drawable);
        float[] cachedBounds = artBarBoundsCache.get(drawable);
        if (cachedSig != null && cachedSig == sig && cachedBounds != null) {
            return cachedBounds;
        }
        float[] detected = analyzeBakedBlackBars(drawable);
        if (detected != null) {
            artBarSigCache.put(drawable, sig);
            artBarBoundsCache.put(drawable, detected);
            return detected;
        }
        return new float[]{0f, 0f, 1f, 1f};
    }

    // Returns [activeL, activeT, activeR, activeB] in [0..1] normalized drawable coords, or null if drawable not yet decoded
    @Nullable
    private static float[] analyzeBakedBlackBars(Drawable drawable) {
        try {
            if (artBarScratchBitmap == null || artBarScratchCanvas == null) {
                artBarScratchBitmap = Bitmap.createBitmap(
                        ART_BAR_SAMPLE_SIZE, ART_BAR_SAMPLE_SIZE, Bitmap.Config.ARGB_8888);
                artBarScratchCanvas = new Canvas(artBarScratchBitmap);
            }
            artBarScratchBitmap.eraseColor(Color.TRANSPARENT);
            if (!drawDrawableToSoftwareCanvas(drawable, artBarScratchCanvas, artBarDstRect, artBarSavedBounds)) {
                return null;
            }

            artBarScratchBitmap.getPixels(
                    artBarScratchPixels, 0, ART_BAR_SAMPLE_SIZE,
                    0, 0, ART_BAR_SAMPLE_SIZE, ART_BAR_SAMPLE_SIZE);

            final int n = ART_BAR_SAMPLE_SIZE;
            int opaqueCount = 0;
            for (int px : artBarScratchPixels) {
                if (Color.alpha(px) >= MIN_OPAQUE_ALPHA) opaqueCount++;
            }
            if (opaqueCount < MIN_OPAQUE_SAMPLE_PIXELS) {
                // Drawable not decoded yet; do not cache
                return null;
            }

            int maxScan = MAX_BAR_SCAN_ROWS; // up to ~37.5% per side (handles 4:3, 16:9, and 21:9 letterboxed inside 1:1!)
            int topBars = 0;
            for (int y = 0; y < maxScan; y++) {
                if (isSampleRowBlack(artBarScratchPixels, y, n)) topBars++;
                else break;
            }
            int bottomBars = 0;
            for (int y = n - 1; y >= n - maxScan; y--) {
                if (isSampleRowBlack(artBarScratchPixels, y, n)) bottomBars++;
                else break;
            }
            int leftBars = 0;
            for (int x = 0; x < maxScan; x++) {
                if (isSampleColBlack(artBarScratchPixels, x, n)) leftBars++;
                else break;
            }
            int rightBars = 0;
            for (int x = n - 1; x >= n - maxScan; x--) {
                if (isSampleColBlack(artBarScratchPixels, x, n)) rightBars++;
                else break;
            }

            int vMin = Math.min(topBars, bottomBars);
            int hMin = Math.min(leftBars, rightBars);

            // Detect symmetric letterbox (top+bottom) OR pillarbox (left+right), never 4-sided framed covers or all-black art
            boolean hasLetterbox = vMin >= 3 && Math.abs(topBars - bottomBars) <= 4
                    && (topBars + bottomBars) <= 42 && hMin <= 1;
            boolean hasPillarbox = hMin >= 3 && Math.abs(leftBars - rightBars) <= 4
                    && (leftBars + rightBars) <= 42 && vMin <= 1;

            if (hasLetterbox) {
                // Trim 1 extra row per side to clear JPEG/scaling edge bleed
                int yStart = Math.min(n / 2 - 4, topBars + 1);
                int yEnd = Math.max(n / 2 + 4, n - bottomBars - 1);
                if (hasNonBlackInterior(artBarScratchPixels, 0, yStart, n, yEnd, n)) {
                    return new float[]{0f, yStart / (float) n, 1f, yEnd / (float) n};
                }
            } else if (hasPillarbox) {
                int xStart = Math.min(n / 2 - 4, leftBars + 1);
                int xEnd = Math.max(n / 2 + 4, n - rightBars - 1);
                if (hasNonBlackInterior(artBarScratchPixels, xStart, 0, xEnd, n, n)) {
                    return new float[]{xStart / (float) n, 0f, xEnd / (float) n, 1f};
                }
            }
            return new float[]{0f, 0f, 1f, 1f};
        } catch (Exception ex) {
            Logger.printException(() -> "analyzeBakedBlackBars failure", ex);
            return new float[]{0f, 0f, 1f, 1f};
        }
    }

    private static boolean isSampleRowBlack(int[] pixels, int y, int n) {
        int black = 0;
        int total = n - 4;
        int row = y * n;
        for (int x = 2; x < n - 2; x++) {
            int px = pixels[row + x];
            if (Color.alpha(px) >= MIN_OPAQUE_ALPHA
                    && Color.red(px) <= BLACK_CHANNEL_THRESHOLD
                    && Color.green(px) <= BLACK_CHANNEL_THRESHOLD
                    && Color.blue(px) <= BLACK_CHANNEL_THRESHOLD) {
                black++;
            }
        }
        return black >= Math.round(total * BLACK_LINE_RATIO);
    }

    private static boolean isSampleColBlack(int[] pixels, int x, int n) {
        int black = 0;
        int total = n - 4;
        for (int y = 2; y < n - 2; y++) {
            int px = pixels[y * n + x];
            if (Color.alpha(px) >= MIN_OPAQUE_ALPHA
                    && Color.red(px) <= BLACK_CHANNEL_THRESHOLD
                    && Color.green(px) <= BLACK_CHANNEL_THRESHOLD
                    && Color.blue(px) <= BLACK_CHANNEL_THRESHOLD) {
                black++;
            }
        }
        return black >= Math.round(total * BLACK_LINE_RATIO);
    }

    private static boolean hasNonBlackInterior(int[] pixels, int x0, int y0, int x1, int y1, int n) {
        int lit = 0;
        int total = 0;
        for (int y = y0; y < y1; y++) {
            int row = y * n;
            for (int x = x0; x < x1; x++) {
                int px = pixels[row + x];
                total++;
                if (Color.red(px) > LIT_INTERIOR_CHANNEL_THRESHOLD
                        || Color.green(px) > LIT_INTERIOR_CHANNEL_THRESHOLD
                        || Color.blue(px) > LIT_INTERIOR_CHANNEL_THRESHOLD) {
                    lit++;
                }
            }
        }
        return total > 0 && (lit / (float) total) >= MIN_LIT_INTERIOR_RATIO;
    }
}
