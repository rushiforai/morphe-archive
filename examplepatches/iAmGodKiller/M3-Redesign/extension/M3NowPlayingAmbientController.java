package app.morphe.extension.music.patches.miniplayer;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Manages the living multi-quadrant album-art ambient glow backdrop rendered behind
 * YouTube Music's Now Playing screen, including full-bleed nav-bar scrim suppression
 * and 2-pass box-blurred artwork sampling.
 */
final class M3NowPlayingAmbientController {

    private static final int AMBIENT_SAMPLE_SIZE = 32;

    private static WeakReference<NowPlayingAmbientView> ambientViewRef = new WeakReference<>(null);
    @Nullable private static Bitmap ambientScratchBitmap = null;
    @Nullable private static Canvas ambientScratchCanvas = null;
    private static final int[] ambientScratchPixels = new int[AMBIENT_SAMPLE_SIZE * AMBIENT_SAMPLE_SIZE];
    private static final int[] ambientBlurTemp = new int[AMBIENT_SAMPLE_SIZE * AMBIENT_SAMPLE_SIZE];
    private static final Rect ambientSavedBounds = new Rect();
    private static final Rect ambientDstRect = new Rect(0, 0, AMBIENT_SAMPLE_SIZE, AMBIENT_SAMPLE_SIZE);
    private static final Map<ViewGroup, boolean[]> origAmbientAncestorClips = new WeakHashMap<>();
    private static final Map<View, Float> suppressedNavScrims = new WeakHashMap<>();
    private static long lastNavScrimScanMs = 0L;
    private static long lastAmbientSampleMs = 0L;
    private static int lastAmbientDrawableSig = 0;
    private static String lastAmbientTrackKey = "";
    private static boolean ambientHasBitmapForTrack = false;

    private static final int[] tmpLoc = new int[2];
    private static final int[] tmpLoc2 = new int[2];

    private M3NowPlayingAmbientController() {}

    static boolean isAmbientView(@Nullable View view) {
        return view instanceof NowPlayingAmbientView;
    }

    static void onSettingsSynced(boolean ambientMode, int ambientIntensityPct) {
        Logger.printDebug(() -> "M3Ambient onSettingsSynced ambient=" + ambientMode
                + " intensity=" + ambientIntensityPct);
        if (!ambientMode || ambientIntensityPct <= 0) {
            NowPlayingAmbientView existingAmbient = ambientViewRef.get();
            if (existingAmbient != null) {
                existingAmbient.setVisibility(View.GONE);
                if (!ambientMode && existingAmbient.getParent() instanceof ViewGroup parent) {
                    parent.removeView(existingAmbient);
                    ambientViewRef = new WeakReference<>(null);
                }
            }
            restoreAmbientSystemAndClips();
        } else {
            NowPlayingAmbientView existingAmbient = ambientViewRef.get();
            if (existingAmbient != null) {
                existingAmbient.invalidate();
            }
        }
    }

    static void hideAndRestore() {
        restoreAmbientSystemAndClips();
        NowPlayingAmbientView ambientView = ambientViewRef.get();
        if (ambientView != null) {
            ambientView.setVisibility(View.GONE);
        }
    }

    static void updateNowPlayingAmbient(
            View decorView,
            View playerPage,
            @Nullable View artContainer,
            int overlayW,
            int overlayH,
            float collapseRatio,
            boolean isPlayerParkedEmpty,
            int fallbackColor
    ) {
        if (!M3NavigationFilter.prefAmbientMode
                || M3NavigationFilter.prefAmbientIntensityPct <= 0
                || isPlayerParkedEmpty
                || collapseRatio >= 0.85f) {
            NowPlayingAmbientView existing = ambientViewRef.get();
            if (existing != null && existing.getVisibility() != View.GONE) {
                existing.setVisibility(View.GONE);
            }
            restoreAmbientSystemAndClips();
            return;
        }

        if (!(playerPage instanceof ViewGroup ppVg)) return;

        NowPlayingAmbientView ambientView = ambientViewRef.get();
        ViewGroup currentParent = (ambientView != null && ambientView.getParent() instanceof ViewGroup vg && vg.isAttachedToWindow())
                ? vg : null;
        ViewGroup ambientHost = (currentParent != null && (currentParent == ppVg || M3NavigationFilter.isDescendantOf(currentParent, ppVg)))
                ? currentParent
                : resolveAmbientHost(ppVg, artContainer, overlayH);

        int targetIndex = resolveAmbientInsertIndex(ambientHost, artContainer);
        if (ambientView == null || ambientView.getParent() != ambientHost) {
            if (ambientView != null && ambientView.getParent() instanceof ViewGroup oldParent) {
                oldParent.removeView(ambientView);
            }
            ambientView = new NowPlayingAmbientView(ambientHost.getContext());
            ambientView.setElevation(0f);
            ambientView.setTranslationZ(-0.5f);
            ambientView.setClickable(false);
            ambientView.setFocusable(false);
            ambientView.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            ambientHost.addView(ambientView, targetIndex, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            ));
            ambientViewRef = new WeakReference<>(ambientView);
        }

        // Extend ambient view edge-to-edge past any paddingBottom, inner host bounds, or gesture-bar inset
        int fullW = Math.max(decorView.getWidth(), Math.max(overlayW, ppVg.getWidth()));
        int fullH = Math.max(decorView.getHeight(), Math.max(overlayH, ppVg.getHeight()));
        decorView.getLocationOnScreen(tmpLoc);
        ambientHost.getLocationOnScreen(tmpLoc2);
        int needL = Math.min(0, tmpLoc[0] - tmpLoc2[0]);
        int needT = Math.min(0, tmpLoc[1] - tmpLoc2[1]);
        int needR = Math.max(ambientHost.getWidth(), (tmpLoc[0] + fullW) - tmpLoc2[0]);
        int needB = Math.max(ambientHost.getHeight(), (tmpLoc[1] + fullH) - tmpLoc2[1]);

        if (needR > needL && needB > needT) {
            ambientView.setFullBleedBounds(needL, needT, needR, needB);
        }

        // Unclip ambientHost and any ancestor up to playerPage (and WatchWhileLayout if playerPage stops above decorBottom)
        unclipAmbientAncestor(ambientHost);
        ViewParent p = ambientHost.getParent();
        int hops = 0;
        while (p instanceof ViewGroup vg && hops < 8) {
            if (vg == ppVg) {
                unclipAmbientAncestor(vg);
                if (collapseRatio < 0.02f && vg.getParent() instanceof ViewGroup wwlParent) {
                    int decorBottom = tmpLoc[1] + fullH;
                    vg.getLocationOnScreen(tmpLoc2);
                    if (tmpLoc2[1] + vg.getHeight() < decorBottom - 1) {
                        unclipAmbientAncestor(wwlParent);
                    }
                }
                break;
            }
            unclipAmbientAncestor(vg);
            p = vg.getParent();
            hops++;
        }

        // Prevent Android / One UI / YT Music translucent navigation bar scrim from painting a 54px dark strip over Now Playing
        if (collapseRatio < 0.25f) {
            Activity act = M3NavigationFilter.resolveActivity(playerPage.getContext());
            if (act != null && act.getWindow() != null) {
                Window w = act.getWindow();
                WindowManager.LayoutParams wlp = w.getAttributes();
                if (wlp != null && (wlp.flags & WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION) != 0) {
                    w.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
                }
                if (wlp != null && (wlp.flags & WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS) == 0) {
                    w.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
                }
                if (w.getNavigationBarColor() != Color.TRANSPARENT) {
                    w.setNavigationBarColor(Color.TRANSPARENT);
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && w.isNavigationBarContrastEnforced()) {
                    w.setNavigationBarContrastEnforced(false);
                }
            }
            View sysNavBg = decorView.findViewById(android.R.id.navigationBarBackground);
            if (sysNavBg != null) {
                suppressNavScrimView(sysNavBg);
            }
            if (!suppressedNavScrims.isEmpty()) {
                for (View v : suppressedNavScrims.keySet()) {
                    if (v != null && v.getAlpha() != 0f) {
                        v.setAlpha(0f);
                    }
                }
            }
            if (collapseRatio < 0.02f) {
                long nowScan = SystemClock.uptimeMillis();
                if (suppressedNavScrims.isEmpty() || (nowScan - lastNavScrimScanMs) >= 250L) {
                    lastNavScrimScanMs = nowScan;
                    suppressBottomNavBarScrims(decorView, fullW, fullH);
                }
            }
        } else {
            restoreSuppressedNavScrims();
        }

        float ambientAlpha = Math.max(0f, Math.min(1f, (0.85f - collapseRatio) / 0.85f));
        if (ambientView.getVisibility() != View.VISIBLE) {
            ambientView.setVisibility(View.VISIBLE);
        }
        ambientView.setAlpha(ambientAlpha);

        long nowMs = SystemClock.uptimeMillis();
        if (!TextUtils.equals(M3NavigationFilter.lastSampledTrackKey, lastAmbientTrackKey)) {
            lastAmbientTrackKey = M3NavigationFilter.lastSampledTrackKey;
            ambientHasBitmapForTrack = false;
            lastAmbientDrawableSig = 0;
            lastAmbientSampleMs = 0L;
        }

        Drawable artDrawable = findPrimaryAlbumArtDrawable(artContainer);
        int drawableSig = 0;
        if (artDrawable != null) {
            drawableSig = System.identityHashCode(artDrawable) * 31
                    + artDrawable.getIntrinsicWidth() * 17
                    + artDrawable.getIntrinsicHeight();
        }

        boolean shouldSample = false;
        if (artDrawable != null) {
            if (drawableSig != lastAmbientDrawableSig) {
                shouldSample = true;
            } else if (!ambientHasBitmapForTrack && (nowMs - lastAmbientSampleMs) >= 350L) {
                shouldSample = true;
            } else if ((nowMs - M3NavigationFilter.newTrackStartTimeMs) <= 2500L && (nowMs - lastAmbientSampleMs) >= 500L) {
                shouldSample = true;
            }
        }

        if (shouldSample && artDrawable != null) {
            lastAmbientSampleMs = nowMs;
            if (sampleAlbumArtIntoAmbient(artDrawable, ambientView, fallbackColor)) {
                lastAmbientDrawableSig = drawableSig;
                ambientHasBitmapForTrack = true;
            } else if (!ambientHasBitmapForTrack) {
                ambientView.updateFallbackFromColor(fallbackColor);
            }
        } else if (!ambientHasBitmapForTrack) {
            ambientView.updateFallbackFromColor(fallbackColor);
        }
    }

    private static ViewGroup resolveAmbientHost(ViewGroup playerPage, @Nullable View artContainer, int overlayH) {
        if (artContainer == null) return playerPage;
        int minH = Math.max(Math.round(overlayH * 0.90f), Math.round(playerPage.getHeight() * 0.90f));
        int minW = Math.round(playerPage.getWidth() * 0.90f);
        ViewParent p = artContainer.getParent();
        int hops = 0;
        while (p instanceof ViewGroup vg && hops < 6) {
            if (vg == playerPage) break;
            // Only attach to safe full-screen FrameLayout/RelativeLayout hosts (never LinearLayout/ConstraintLayout or partial-height containers)
            if ((vg instanceof FrameLayout || vg instanceof RelativeLayout)
                    && vg.getHeight() >= minH && vg.getWidth() >= minW) {
                Drawable bg = vg.getBackground();
                if ((bg instanceof ColorDrawable || bg instanceof GradientDrawable) && bg.getAlpha() > 20) {
                    return vg;
                }
            }
            p = vg.getParent();
            hops++;
        }
        return playerPage;
    }

    private static int resolveAmbientInsertIndex(ViewGroup host, @Nullable View artContainer) {
        int minIdx = 0;
        if (host.getChildCount() > 0 && host.getChildAt(0) instanceof M3NavigationViews.MiniBlurBackdropView) {
            minIdx = 1;
        }
        if (artContainer != null) {
            for (int i = minIdx; i < host.getChildCount(); i++) {
                View child = host.getChildAt(i);
                if (child == artContainer || M3NavigationFilter.isDescendantOf(artContainer, child)) {
                    return i;
                }
            }
        }
        return Math.min(minIdx, host.getChildCount());
    }

    @Nullable
    private static Drawable findPrimaryAlbumArtDrawable(@Nullable View artContainer) {
        if (artContainer == null) return null;
        ImageView best = M3AlbumArtCropHelper.findLargestAlbumImageView(artContainer, null, 0);
        return (best != null) ? best.getDrawable() : null;
    }

    private static void unclipAmbientAncestor(ViewGroup vg) {
        if (!origAmbientAncestorClips.containsKey(vg)) {
            origAmbientAncestorClips.put(vg, new boolean[]{vg.getClipChildren(), vg.getClipToPadding()});
        }
        if (vg.getClipChildren()) vg.setClipChildren(false);
        if (vg.getClipToPadding()) vg.setClipToPadding(false);
    }

    private static void suppressNavScrimView(View v) {
        if (!suppressedNavScrims.containsKey(v)) {
            suppressedNavScrims.put(v, v.getAlpha());
        }
        if (v.getAlpha() != 0f) {
            v.setAlpha(0f);
        }
    }

    private static void suppressBottomNavBarScrims(View decorView, int fullW, int fullH) {
        if (fullW <= 0 || fullH <= 0) return;
        decorView.getLocationOnScreen(tmpLoc);
        int decorBottom = tmpLoc[1] + fullH;
        int navInset = M3NavigationFilter.getSystemBottomRoom(decorView);
        int minH = (navInset > 0)
                ? Math.max(8, Math.round(navInset - M3NavigationFilter.dpToPx(8f)))
                : Math.round(M3NavigationFilter.dpToPx(10f));
        int maxH = (navInset > 0)
                ? Math.round(navInset + M3NavigationFilter.dpToPx(12f))
                : Math.round(M3NavigationFilter.dpToPx(32f));
        int bottomTol = Math.round(M3NavigationFilter.dpToPx(4f));
        int topTol = Math.round(M3NavigationFilter.dpToPx(6f));
        suppressBottomNavBarScrimsRecursive(decorView, fullW, decorBottom, minH, maxH, bottomTol, topTol, 0);
    }

    private static void suppressBottomNavBarScrimsRecursive(
            View view, int fullW, int decorBottom, int minH, int maxH, int bottomTol, int topTol, int depth
    ) {
        if (view == null || depth > 8 || view.getVisibility() != View.VISIBLE) return;
        if (view instanceof NowPlayingAmbientView
                || view instanceof M3NavigationViews.MiniBlurBackdropView
                || view instanceof M3NavigationViews.M3NavCapsulesView
                || view instanceof M3NavigationViews.MiniWaveSeekBarView) {
            return;
        }
        boolean isLeafScrimCandidate = !(view instanceof ViewGroup)
                || (((ViewGroup) view).getChildCount() == 0);
        if (isLeafScrimCandidate
                && !(view instanceof TextView)
                && !(view instanceof ImageView)
                && !(view instanceof ProgressBar)
                && !(view instanceof SurfaceView)
                && !(view instanceof TextureView)
                && !view.isClickable()
                && !view.isFocusable()
                && view.getBackground() != null
                && view.getAlpha() > 0.01f) {
            int w = view.getWidth();
            int h = view.getHeight();
            if (w >= fullW * 0.90f && h >= minH && h <= maxH) {
                view.getLocationOnScreen(tmpLoc2);
                int vTop = tmpLoc2[1];
                int vBottom = vTop + h;
                if (vBottom >= decorBottom - bottomTol && vTop >= decorBottom - maxH - topTol) {
                    suppressNavScrimView(view);
                    return;
                }
            }
        }
        if (view instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                suppressBottomNavBarScrimsRecursive(
                        vg.getChildAt(i), fullW, decorBottom, minH, maxH, bottomTol, topTol, depth + 1);
            }
        }
    }

    private static void restoreSuppressedNavScrims() {
        if (suppressedNavScrims.isEmpty()) return;
        for (Map.Entry<View, Float> e : suppressedNavScrims.entrySet()) {
            View v = e.getKey();
            Float orig = e.getValue();
            if (v != null && orig != null) {
                v.setAlpha(orig);
            }
        }
        suppressedNavScrims.clear();
        lastNavScrimScanMs = 0L;
    }

    static void restoreAmbientSystemAndClips() {
        restoreSuppressedNavScrims();
        if (!origAmbientAncestorClips.isEmpty()) {
            for (Map.Entry<ViewGroup, boolean[]> e : origAmbientAncestorClips.entrySet()) {
                ViewGroup vg = e.getKey();
                boolean[] clips = e.getValue();
                if (vg != null && clips != null && clips.length >= 2) {
                    vg.setClipChildren(clips[0]);
                    vg.setClipToPadding(clips[1]);
                }
            }
            origAmbientAncestorClips.clear();
        }
    }

    private static boolean sampleAlbumArtIntoAmbient(
            Drawable drawable,
            NowPlayingAmbientView ambientView,
            int fallbackColor
    ) {
        try {
            if (ambientScratchBitmap == null || ambientScratchCanvas == null) {
                ambientScratchBitmap = Bitmap.createBitmap(
                        AMBIENT_SAMPLE_SIZE, AMBIENT_SAMPLE_SIZE, Bitmap.Config.ARGB_8888);
                ambientScratchCanvas = new Canvas(ambientScratchBitmap);
            }
            ambientScratchBitmap.eraseColor(Color.TRANSPARENT);
            if (!M3AlbumArtCropHelper.drawDrawableToSoftwareCanvas(
                    drawable, ambientScratchCanvas, ambientDstRect, ambientSavedBounds)) {
                return false;
            }

            ambientScratchBitmap.getPixels(
                    ambientScratchPixels, 0, AMBIENT_SAMPLE_SIZE,
                    0, 0, AMBIENT_SAMPLE_SIZE, AMBIENT_SAMPLE_SIZE);

            int opaqueCount = 0;
            int nonBlackCount = 0;
            for (int px : ambientScratchPixels) {
                if (Color.alpha(px) > 120) {
                    opaqueCount++;
                    if (Color.red(px) > 8 || Color.green(px) > 8 || Color.blue(px) > 8) {
                        nonBlackCount++;
                    }
                }
            }
            if (opaqueCount < 64 || nonBlackCount < 16) return false;

            int half = AMBIENT_SAMPLE_SIZE / 2;
            int cTL = extractQuadrantAmbientColor(ambientScratchPixels, 0, 0, half, half, fallbackColor);
            int cTR = extractQuadrantAmbientColor(ambientScratchPixels, half, 0, AMBIENT_SAMPLE_SIZE, half, fallbackColor);
            int cBL = extractQuadrantAmbientColor(ambientScratchPixels, 0, half, half, AMBIENT_SAMPLE_SIZE, fallbackColor);
            int cBR = extractQuadrantAmbientColor(ambientScratchPixels, half, half, AMBIENT_SAMPLE_SIZE, AMBIENT_SAMPLE_SIZE, fallbackColor);
            int dominant = extractQuadrantAmbientColor(ambientScratchPixels, 0, 0, AMBIENT_SAMPLE_SIZE, AMBIENT_SAMPLE_SIZE, fallbackColor);

            // Fast 2-pass separable box blur on 32x32 sample for an ultra-soft ambient mesh
            boxBlurPixels(ambientScratchPixels, ambientBlurTemp, AMBIENT_SAMPLE_SIZE, AMBIENT_SAMPLE_SIZE, 3);
            boxBlurPixels(ambientScratchPixels, ambientBlurTemp, AMBIENT_SAMPLE_SIZE, AMBIENT_SAMPLE_SIZE, 2);

            Bitmap blurredCopy = Bitmap.createBitmap(
                    AMBIENT_SAMPLE_SIZE, AMBIENT_SAMPLE_SIZE, Bitmap.Config.ARGB_8888);
            blurredCopy.setPixels(
                    ambientScratchPixels, 0, AMBIENT_SAMPLE_SIZE,
                    0, 0, AMBIENT_SAMPLE_SIZE, AMBIENT_SAMPLE_SIZE);

            ambientView.updateFromAlbumArt(blurredCopy, dominant, cTL, cTR, cBL, cBR);
            return true;
        } catch (Exception ex) {
            Logger.printException(() -> "sampleAlbumArtIntoAmbient failure", ex);
            return false;
        }
    }

    private static int extractQuadrantAmbientColor(
            int[] pixels, int x0, int y0, int x1, int y1, int fallbackColor
    ) {
        double sumR = 0, sumG = 0, sumB = 0, sumW = 0;
        double rawR = 0, rawG = 0, rawB = 0;
        int count = 0;
        float[] hsv = new float[3];

        for (int y = y0; y < y1; y++) {
            int row = y * AMBIENT_SAMPLE_SIZE;
            for (int x = x0; x < x1; x++) {
                int px = pixels[row + x];
                if (Color.alpha(px) < 100) continue;
                int r = Color.red(px), g = Color.green(px), b = Color.blue(px);
                rawR += r; rawG += g; rawB += b; count++;
                Color.RGBToHSV(r, g, b, hsv);
                float sat = hsv[1];
                float val = hsv[2];
                // Strongly favor saturated, mid-to-bright tones while avoiding pure black/white borders
                if (val < 0.08f) continue;
                double w = 0.25 + (sat * sat * 3.5) + (val * (1.15 - Math.abs(val - 0.62)) * 0.6);
                sumR += r * w;
                sumG += g * w;
                sumB += b * w;
                sumW += w;
            }
        }
        int base;
        if (sumW > 0.01) {
            base = Color.rgb(
                    Math.min(255, (int) Math.round(sumR / sumW)),
                    Math.min(255, (int) Math.round(sumG / sumW)),
                    Math.min(255, (int) Math.round(sumB / sumW))
            );
        } else if (count > 0) {
            base = Color.rgb(
                    Math.min(255, (int) Math.round(rawR / count)),
                    Math.min(255, (int) Math.round(rawG / count)),
                    Math.min(255, (int) Math.round(rawB / count))
            );
        } else {
            base = fallbackColor | 0xFF000000;
        }
        return tuneAmbientOrbColor(base);
    }

    private static int tuneAmbientOrbColor(int color) {
        float[] hsv = new float[3];
        Color.colorToHSV(color | 0xFF000000, hsv);
        if (hsv[1] > 0.05f) {
            hsv[1] = Math.min(0.86f, Math.max(0.24f, hsv[1] * 1.22f));
        }
        hsv[2] = Math.max(0.30f, Math.min(0.76f, hsv[2] < 0.30f ? hsv[2] + 0.22f : hsv[2] * 0.92f));
        return Color.HSVToColor(hsv) | 0xFF000000;
    }

    private static int tuneAmbientBaseColor(int color) {
        float[] hsv = new float[3];
        Color.colorToHSV(color | 0xFF000000, hsv);
        hsv[1] = Math.min(0.60f, hsv[1] * 0.85f);
        hsv[2] = Math.max(0.06f, Math.min(0.14f, hsv[2] * 0.22f));
        return Color.HSVToColor(hsv) | 0xFF000000;
    }

    private static int shiftHueAmbientColor(int color, float hueDeltaDeg, float valScale) {
        float[] hsv = new float[3];
        Color.colorToHSV(color | 0xFF000000, hsv);
        hsv[0] = (hsv[0] + hueDeltaDeg + 360f) % 360f;
        hsv[1] = Math.min(0.82f, Math.max(0.26f, hsv[1] * 1.15f));
        hsv[2] = Math.max(0.28f, Math.min(0.72f, hsv[2] * valScale));
        return Color.HSVToColor(hsv) | 0xFF000000;
    }

    private static void boxBlurPixels(int[] pixels, int[] temp, int w, int h, int radius) {
        int span = radius * 2 + 1;
        // Horizontal pass
        for (int y = 0; y < h; y++) {
            int row = y * w;
            for (int x = 0; x < w; x++) {
                int r = 0, g = 0, b = 0;
                for (int dx = -radius; dx <= radius; dx++) {
                    int sx = Math.max(0, Math.min(w - 1, x + dx));
                    int px = pixels[row + sx];
                    r += Color.red(px);
                    g += Color.green(px);
                    b += Color.blue(px);
                }
                temp[row + x] = Color.rgb(r / span, g / span, b / span);
            }
        }
        // Vertical pass
        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                int r = 0, g = 0, b = 0;
                for (int dy = -radius; dy <= radius; dy++) {
                    int sy = Math.max(0, Math.min(h - 1, y + dy));
                    int px = temp[sy * w + x];
                    r += Color.red(px);
                    g += Color.green(px);
                    b += Color.blue(px);
                }
                pixels[y * w + x] = Color.rgb(r / span, g / span, b / span);
            }
        }
    }

    // Living album-art ambient glow backdrop rendered behind Now Playing content
    static final class NowPlayingAmbientView extends View {
        private static final long CROSSFADE_MS = 650L;

        private final Paint basePaint = new Paint();
        private final Paint meshPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final Paint orbPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        private final Paint scrimPaint = new Paint(Paint.DITHER_FLAG);
        private final Matrix orbMatrix = new Matrix();
        private final RectF meshRect = new RectF();

        @Nullable private Bitmap currBitmap = null;
        @Nullable private Bitmap prevBitmap = null;
        private long bitmapChangeMs = 0L;

        private int currBaseColor = 0xFF100E16;
        private int targetBaseColor = 0xFF100E16;
        private final int[] currOrbColors = new int[]{0xFF4A3B76, 0xFF6B3E68, 0xFF28486B, 0xFF5A4562};
        private final int[] targetOrbColors = new int[]{0xFF4A3B76, 0xFF6B3E68, 0xFF28486B, 0xFF5A4562};

        private final RadialGradient[] orbShaders = new RadialGradient[4];
        private final int[] shaderColors = new int[4];
        private final float[] orbX = new float[4];
        private final float[] orbY = new float[4];
        private float cachedOrbRadius = -1f;
        @Nullable private LinearGradient scrimShader = null;
        private int cachedScrimH = -1;
        private int lastFallbackColor = 0;
        private boolean hasFullBleedBounds = false;
        private int fullBleedL = 0, fullBleedT = 0, fullBleedR = 0, fullBleedB = 0;

        NowPlayingAmbientView(Context context) {
            super(context);
            setWillNotDraw(false);
            basePaint.setStyle(Paint.Style.FILL);
            orbPaint.setStyle(Paint.Style.FILL);
            scrimPaint.setStyle(Paint.Style.FILL);
        }

        void setFullBleedBounds(int l, int t, int r, int b) {
            boolean changed = !hasFullBleedBounds
                    || fullBleedL != l || fullBleedT != t || fullBleedR != r || fullBleedB != b;
            hasFullBleedBounds = true;
            fullBleedL = l;
            fullBleedT = t;
            fullBleedR = r;
            fullBleedB = b;
            if (changed || getLeft() != l || getTop() != t || getRight() != r || getBottom() != b) {
                super.layout(l, t, r, b);
            }
        }

        @Override
        public void layout(int l, int t, int r, int b) {
            if (hasFullBleedBounds) {
                super.layout(
                        Math.min(l, fullBleedL),
                        Math.min(t, fullBleedT),
                        Math.max(r, fullBleedR),
                        Math.max(b, fullBleedB)
                );
            } else {
                super.layout(l, t, r, b);
            }
        }

        void updateFromAlbumArt(Bitmap blurredMesh, int dominant, int cTL, int cTR, int cBL, int cBR) {
            if (prevBitmap != null && prevBitmap != currBitmap && !prevBitmap.isRecycled()) {
                prevBitmap.recycle();
            }
            prevBitmap = currBitmap;
            currBitmap = blurredMesh;
            bitmapChangeMs = SystemClock.uptimeMillis();
            targetBaseColor = tuneAmbientBaseColor(dominant);
            targetOrbColors[0] = cTL;
            targetOrbColors[1] = cTR;
            targetOrbColors[2] = cBL;
            targetOrbColors[3] = cBR;
            invalidate();
        }

        void updateFallbackFromColor(int baseColor) {
            int opaque = baseColor | 0xFF000000;
            if (opaque == lastFallbackColor && currBitmap == null) return;
            lastFallbackColor = opaque;
            targetBaseColor = tuneAmbientBaseColor(opaque);
            targetOrbColors[0] = tuneAmbientOrbColor(opaque);
            targetOrbColors[1] = shiftHueAmbientColor(opaque, 28f, 1.08f);
            targetOrbColors[2] = shiftHueAmbientColor(opaque, -32f, 0.92f);
            targetOrbColors[3] = shiftHueAmbientColor(opaque, 14f, 1.15f);
            invalidate();
        }

        private void ensureOrbShader(int idx, int color, float radius) {
            if (orbShaders[idx] != null && shaderColors[idx] == color && Math.abs(cachedOrbRadius - radius) < 1f) {
                return;
            }
            shaderColors[idx] = color;
            orbShaders[idx] = new RadialGradient(
                    0f, 0f, Math.max(1f, radius),
                    new int[]{
                            M3NavigationFilter.withAlpha(color, 185),
                            M3NavigationFilter.withAlpha(color, 82),
                            M3NavigationFilter.withAlpha(color, 0)
                    },
                    new float[]{0f, 0.52f, 1f},
                    Shader.TileMode.CLAMP
            );
        }

        @Override
        protected void onDraw(@NonNull Canvas canvas) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            // Smoothly converge colors toward the active album art palette
            currBaseColor = M3NavigationFilter.blendArgb(currBaseColor, targetBaseColor, 0.08f);
            for (int i = 0; i < 4; i++) {
                currOrbColors[i] = M3NavigationFilter.blendArgb(currOrbColors[i], targetOrbColors[i], 0.08f);
            }

            float intensity = Math.max(0f, Math.min(1.0f, M3NavigationFilter.prefAmbientIntensityPct / 100f));
            if (intensity <= 0.001f) return;

            long now = SystemClock.uptimeMillis();
            double t = now / 1000.0;

            // 1. Deep tonal base canvas (smoothly fades in from 0% so low glow stays subtle)
            float baseFade = Math.min(1f, intensity * 1.45f);
            basePaint.setColor(M3NavigationFilter.withAlpha(currBaseColor, Math.round(255f * baseFade)));
            canvas.drawRect(0f, 0f, w, h, basePaint);

            // 2. Softly blurred album art mesh centered and oversized to screen diagonal so rotated edges never enter the viewport
            float fadeT = Math.max(0f, Math.min(1f, (now - bitmapChangeMs) / (float) CROSSFADE_MS));
            float meshScale = 1.65f + 0.08f * (float) Math.sin(t * 0.24);
            float meshSize = (float) Math.hypot(w, h) * meshScale;
            float driftX = w * 0.045f * (float) Math.sin(t * 0.19);
            float driftY = h * 0.035f * (float) Math.cos(t * 0.15);
            float cx = w * 0.5f + driftX;
            float cy = h * 0.5f + driftY;
            meshRect.set(cx - meshSize * 0.5f, cy - meshSize * 0.5f, cx + meshSize * 0.5f, cy + meshSize * 0.5f);
            float rotDeg = 5.5f * (float) Math.sin(t * 0.13);
            int maxMeshAlpha = Math.round(160f * intensity);

            if (prevBitmap != null && !prevBitmap.isRecycled() && fadeT < 0.99f) {
                int save = canvas.save();
                canvas.rotate(rotDeg, w * 0.5f, h * 0.5f);
                meshPaint.setAlpha(Math.round(maxMeshAlpha * (1f - fadeT)));
                canvas.drawBitmap(prevBitmap, null, meshRect, meshPaint);
                canvas.restoreToCount(save);
            }
            if (currBitmap != null && !currBitmap.isRecycled()) {
                int save = canvas.save();
                canvas.rotate(rotDeg, w * 0.5f, h * 0.5f);
                meshPaint.setAlpha(Math.round(maxMeshAlpha * fadeT));
                canvas.drawBitmap(currBitmap, null, meshRect, meshPaint);
                canvas.restoreToCount(save);
            }

            // 3. Four slowly drifting multi-quadrant ambient glow orbs (zero per-frame allocations)
            float orbRadius = Math.max(w, h) * 0.58f;
            if (Math.abs(cachedOrbRadius - orbRadius) >= 1f) {
                for (int i = 0; i < 4; i++) orbShaders[i] = null;
                cachedOrbRadius = orbRadius;
            }
            int orbAlpha = Math.round(225f * intensity);
            orbPaint.setAlpha(orbAlpha);

            orbX[0] = w * (0.20f + 0.14f * (float) Math.sin(t * 0.31));
            orbY[0] = h * (0.18f + 0.10f * (float) Math.cos(t * 0.25));
            orbX[1] = w * (0.82f + 0.14f * (float) Math.cos(t * 0.27));
            orbY[1] = h * (0.24f + 0.11f * (float) Math.sin(t * 0.29));
            orbX[2] = w * (0.24f + 0.15f * (float) Math.cos(t * 0.22 + 1.2));
            orbY[2] = h * (0.62f + 0.12f * (float) Math.sin(t * 0.26 + 0.8));
            orbX[3] = w * (0.78f + 0.13f * (float) Math.sin(t * 0.24 + 2.1));
            orbY[3] = h * (0.58f + 0.12f * (float) Math.cos(t * 0.21 + 1.7));

            for (int i = 0; i < 4; i++) {
                ensureOrbShader(i, currOrbColors[i], orbRadius);
                orbMatrix.setTranslate(orbX[i], orbY[i]);
                orbShaders[i].setLocalMatrix(orbMatrix);
                orbPaint.setShader(orbShaders[i]);
                canvas.drawCircle(orbX[i], orbY[i], orbRadius, orbPaint);
            }

            // 4. Legibility vignette scrim so white controls, title & lyrics tabs remain crisp
            if (scrimShader == null || cachedScrimH != h) {
                cachedScrimH = h;
                scrimShader = new LinearGradient(
                        0f, 0f, 0f, h,
                        new int[]{0x55000000, 0x18000000, 0x44000000, 0xA8000000},
                        new float[]{0f, 0.28f, 0.64f, 1f},
                        Shader.TileMode.CLAMP
                );
                scrimPaint.setShader(scrimShader);
            }
            scrimPaint.setAlpha(Math.round(255f * baseFade));
            canvas.drawRect(0f, 0f, w, h, scrimPaint);

            if (getVisibility() == VISIBLE && getAlpha() > 0.02f) {
                postInvalidateDelayed(33L);
            }
        }
    }
}
