package app.template.extension.xswipe;

import android.app.Activity;
import android.app.Application;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Region;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Choreographer;
import android.view.PixelCopy;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;

import java.lang.ref.WeakReference;

/**
 * Ambient glow around the X video viewer (same look as Glass Player): a tiny frame is sampled from the
 * video ~7 times a second, smoothed, and drawn as a blurred, compressed mirror around the video edges.
 *
 * The overlay is one transparent view on top of the activity's decor. It only draws outside the video
 * rectangle and follows the video while the swipe patch drags it. When the video is zoomed the glow does NOT
 * follow it: it stays pinned to the edges of the un-zoomed video and the zoomed video simply covers it
 * (the glow is clipped out of the visible video area). It costs nothing while no viewer video is on screen
 * (it only polls twice a second). It only reacts to the full-screen viewer (see ViewerRules), not to inline
 * videos. Never throws into the app. Installed by its own patch ("Ambient mode"), independent of the swipe patch.
 */
public final class AmbientGlow extends View {

    private static final String TAG = "XSwipe";
    private static final int GW = 16, GH = 9;     // grid that is drawn
    private static final int SW = 80, SH = 45;    // size of the frame pulled from the video (5x5 px per cell)

    private static final float OVERALL_ALPHA = 0.90f;   // stronger glow (was 0.62)
    private static final float INTRO_MS = 750f;        // pop-in: the glow blooms out from the video edge
    private static final float INTRO_DEPTH_FROM = 0.45f; // depth at the start of the pop-in (fraction of full)
    private static final float DEPTH = 0.20f;           // default reach: glow depth = DEPTH * min(window width, height)
    private static final float BLUR = 90f;              // default blur radius in px

    // concave fade: strong at the video edge, bends and drops quickly outwards
    private static final float[] OUT_P = {0f, 0.12f, 0.35f, 0.65f, 1f};
    private static final float[] OUT_A = {1f, 0.86f, 0.52f, 0.20f, 0f};
    private static final float[] IN_P = {0f, 0.35f, 0.65f, 0.88f, 1f};
    private static final float[] IN_A = {0f, 0.20f, 0.52f, 0.86f, 1f};
    private static final int[] OUT_C = colors(OUT_A);
    private static final int[] IN_C = colors(IN_A);

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static WeakReference<AmbientGlow> current = new WeakReference<>(null);

    private static int[] colors(float[] alphas) {
        int[] c = new int[alphas.length];
        for (int i = 0; i < c.length; i++) c[i] = Color.argb((int) (alphas[i] * 255f), 0, 0, 0);
        return c;
    }

    // ---- installed from XApplication.onCreate by the "Ambient mode" patch ----

    private static boolean installed;

    /** XApplication.onCreate start. */
    public static void install(Application app) {
        try {
            if (installed) return;
            installed = true;
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityResumed(Activity a) { onResume(a); }
                @Override public void onActivityPaused(Activity a) { onPause(a); }
                @Override public void onActivityCreated(Activity a, Bundle b) { }
                @Override public void onActivityStarted(Activity a) { }
                @Override public void onActivityStopped(Activity a) { }
                @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
                @Override public void onActivityDestroyed(Activity a) { }
            });
        } catch (Throwable t) {
            log("install failed: " + t);
        }
    }

    static void onResume(Activity a) {
        try {
            if (!SwipeSettings.enabled(SwipeSettings.AMBIENT)) {
                AmbientGlow off = current.get();
                if (off != null) off.stop();
                return;
            }
            AmbientGlow g = current.get();
            if (g == null || g.getContext() != a) {
                ViewGroup decor = (ViewGroup) a.getWindow().getDecorView();
                g = new AmbientGlow(a);
                ((FrameLayout) decor).addView(g, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                current = new WeakReference<>(g);
            } else {
                // back from Piko settings: pick up a changed reach / blur
                g.applySettings();
            }
            g.start();
        } catch (Throwable t) {
            log("onResume failed: " + t);
        }
    }

    static void onPause(Activity a) {
        try {
            AmbientGlow g = current.get();
            if (g != null && g.getContext() == a) g.stop();
        } catch (Throwable ignored) { }
    }

    private static void log(String m) {
        try { android.util.Log.d(TAG, "ambient: " + m); } catch (Throwable ignored) { }
    }

    // ---- instance ----

    private final Bitmap bmp = Bitmap.createBitmap(GW, GH, Bitmap.Config.ARGB_8888);
    private final Bitmap tmp = Bitmap.createBitmap(SW, SH, Bitmap.Config.ARGB_8888);
    private final float[] target = new float[GW * GH * 3];
    private final float[] cur = new float[GW * GH * 3];
    private final int[] raw = new int[SW * SH];
    private final int[] px = new int[GW * GH];
    private final int[] loc = new int[2];
    private final Rect srcR = new Rect(0, 0, GW, GH);
    private final RectF dstR = new RectF();
    private final Paint imgPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Paint fadePaint = new Paint();

    private WeakReference<View> surface = new WeakReference<>(null);
    private boolean running, active, have, copying;
    private long lastCheck, lastSample, lastNs;
    // video rectangle in window coordinates (already includes the drag transform)
    private float vx, vy, vw, vh, va = 1f;
    // zoom state: the glow stays on the un-zoomed rectangle; its colours keep following the video live
    private boolean zoomed;
    // un-zoomed video rectangle (x, y, w, h): `rest` is the live one, `settled` the last one that stayed put for
    // SETTLE_MS, so the first frames of a pinch (still under the zoom threshold) never leak into it
    private static final long SETTLE_MS = 150;
    private final float[] rest = new float[4], settled = new float[4];
    private long restSince;
    private boolean haveSettled;
    private final float[] corners = new float[8];
    // pop-in animation (0 -> 1) that starts when the first colours arrive after the glow turns on
    private long introStart;
    private float intro = 1f;
    private final Rect vis = new Rect(), lastVis = new Rect();
    private final int[] sloc = new int[2];
    private final float[] base = new float[8];
    // reach and blur, set in Piko settings > Swipe Patches > Video viewer (see applySettings)
    private float depth = DEPTH;
    private float blur;

    private AmbientGlow(Activity a) {
        super(a);
        setWillNotDraw(false);
        setClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setLayerType(LAYER_TYPE_HARDWARE, null);
        setVisibility(INVISIBLE);
        fadePaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
        applySettings();
    }

    /** Reach: how far the glow spreads, as a fraction of the window's short side. */
    private static float reachDepth(String v) {
        if ("short".equals(v)) return 0.12f;
        if ("long".equals(v)) return 0.30f;
        if ("xlong".equals(v)) return 0.40f;
        return DEPTH;
    }

    /** Blur: radius of the blur that softens the glow, in px. */
    private static float blurRadius(String v) {
        if ("low".equals(v)) return 45f;
        if ("high".equals(v)) return 150f;
        return BLUR;
    }

    /**
     * Reads reach and blur from Piko settings (defaults when they are not there) and applies them. Called when
     * the glow is created, when the activity resumes (e.g. back from settings) and every time a viewer video
     * shows up, so a change takes effect without restarting X.
     */
    private void applySettings() {
        try {
            depth = reachDepth(SwipeSettings.choice(SwipeSettings.AMBIENT_REACH, "medium"));
            float b = blurRadius(SwipeSettings.choice(SwipeSettings.AMBIENT_BLUR, "medium"));
            if (b != blur) {
                blur = b;
                applyBlur();
            }
            invalidate();
        } catch (Throwable t) {
            log("settings failed: " + t);
        }
    }

    private void applyBlur() {
        if (Build.VERSION.SDK_INT < 31) return;
        try {
            ColorMatrix cm = new ColorMatrix();
            cm.setSaturation(1.3f);
            RenderEffect sat = RenderEffect.createColorFilterEffect(new ColorMatrixColorFilter(cm));
            RenderEffect soft = RenderEffect.createBlurEffect(blur, blur, Shader.TileMode.DECAL);
            setRenderEffect(RenderEffect.createChainEffect(sat, soft));
        } catch (Throwable t) {
            log("blur unavailable: " + t);
        }
    }

    private void start() {
        if (running) return;
        running = true;
        MAIN.removeCallbacks(poll);
        MAIN.post(poll);
    }

    private void stop() {
        running = false;
        MAIN.removeCallbacks(poll);
        Choreographer.getInstance().removeFrameCallback(frame);
        active = false;
        have = false;
        setVisibility(INVISIBLE);
    }

    @Override protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        stop();
    }

    // idle: look for a big video twice a second
    private final Runnable poll = new Runnable() {
        @Override public void run() {
            if (!running) return;
            try {
                // No viewer open: skip the whole view-tree walk (it ran twice a
                // second on the main thread and janked open/close transitions).
                // Only when the swipe patch maintains the viewer flag: ambient
                // alone (no swipe patch) keeps polling as before.
                if (SwipeFullscreenPatch.isViewerTrackingInstalled() && !SwipeFullscreenPatch.isViewerOpen()) {
                    MAIN.postDelayed(this, 500);
                    return;
                }
                View s = findSurface();
                if (s != null) { activate(s); return; }
            } catch (Throwable ignored) { }
            MAIN.postDelayed(this, 500);
        }
    };

    private void activate(View s) {
        surface = new WeakReference<>(s);
        active = true;
        have = false;
        lastCheck = 0;
        lastSample = 0;
        lastNs = 0;
        introStart = 0;
        intro = 0f;
        haveSettled = false;
        restSince = 0;
        zoomed = false;
        applySettings();
        setVisibility(VISIBLE);
        log("on surface=" + s.getClass().getSimpleName() + " " + s.getWidth() + "x" + s.getHeight()
                + " activity=" + getContext().getClass().getName());
        Choreographer.getInstance().postFrameCallback(frame);
    }

    private void deactivate() {
        active = false;
        have = false;
        setVisibility(INVISIBLE);
        Choreographer.getInstance().removeFrameCallback(frame);
        if (running) {
            MAIN.removeCallbacks(poll);
            MAIN.postDelayed(poll, 500);
        }
    }

    private final Choreographer.FrameCallback frame = new Choreographer.FrameCallback() {
        @Override public void doFrame(long ns) {
            if (!running || !active) return;
            boolean again;
            try { again = step(ns); } catch (Throwable t) { again = false; }
            if (again) Choreographer.getInstance().postFrameCallback(this);
            else deactivate();
        }
    };

    /** One display frame. Returns false when the video is gone. */
    private boolean step(long ns) {
        long ms = ns / 1000000L;
        if (ms - lastCheck >= 500) {
            lastCheck = ms;
            View f = findSurface();
            if (f == null) return false;
            surface = new WeakReference<>(f);
        }
        View s = surface.get();
        if (s == null || !s.isShown() || s.getWidth() <= 0 || s.getHeight() <= 0) return false;

        // Rectangle of the video as it really is on screen: layout position + every transform of the view and
        // its parents (zoom, pan, the swipe patch's drag). The glow is glued to these edges, so it follows
        // the video whatever the zoom is.
        layoutRect(s);
        boolean patch = ViewerRules.patchMoving();
        screenRect(s);
        float nx = base[4], ny = base[5], nw = base[6] - base[4], nh = base[7] - base[5];
        float na = s.getAlpha();

        // zoom detection (only used for the colour sampling below)
        boolean z = false;
        vis.setEmpty();
        if (!patch) {
            try {
                if (s.getGlobalVisibleRect(vis)) {
                    s.getLocationOnScreen(sloc);
                    s.getLocationInWindow(loc);
                    vis.offset(loc[0] - sloc[0], loc[1] - sloc[1]);
                    float tx = base[2] * 0.03f + 2f, ty = base[3] * 0.03f + 2f;
                    z = Math.abs(vis.left - base[0]) > tx || Math.abs(vis.right - (base[0] + base[2])) > tx
                            || Math.abs(vis.top - base[1]) > ty || Math.abs(vis.bottom - (base[1] + base[3])) > ty;
                }
            } catch (Throwable ignored) { z = false; }
        }
        if (z) {
            // Zoomed: do not follow the zoomed video. The glow stays on the edges of the un-zoomed video
            // and the zoomed video covers it (onDraw clips the glow out of the visible video area).
            if (haveSettled) {
                nx = settled[0]; ny = settled[1]; nw = settled[2]; nh = settled[3];
            } else if (!vis.isEmpty()) {
                // no un-zoomed rectangle known yet: fall back to the visible part of the video
                float l = Math.max(nx, vis.left), t = Math.max(ny, vis.top);
                float r = Math.min(nx + nw, vis.right), b = Math.min(ny + nh, vis.bottom);
                if (r - l > 1f && b - t > 1f) { nx = l; ny = t; nw = r - l; nh = b - t; }
            }
        } else {
            // remember the un-zoomed rectangle once it has stayed put for SETTLE_MS
            if (Math.abs(nx - rest[0]) > 0.5f || Math.abs(ny - rest[1]) > 0.5f
                    || Math.abs(nw - rest[2]) > 0.5f || Math.abs(nh - rest[3]) > 0.5f) {
                restSince = ms;
            }
            rest[0] = nx; rest[1] = ny; rest[2] = nw; rest[3] = nh;
            if (ms - restSince >= SETTLE_MS) {
                System.arraycopy(rest, 0, settled, 0, 4);
                haveSettled = true;
            }
        }
        if (z != zoomed) {
            log("zoomed=" + z + " layout=" + base[0] + "," + base[1] + " " + base[2] + "x" + base[3]
                    + " screen=" + nx + "," + ny + " " + nw + "x" + nh);
        }
        boolean moved = Math.abs(nx - vx) > 0.5f || Math.abs(ny - vy) > 0.5f
                || Math.abs(nw - vw) > 0.5f || Math.abs(nh - vh) > 0.5f || Math.abs(na - va) > 0.01f
                || z != zoomed || (z && !vis.equals(lastVis));
        zoomed = z;
        lastVis.set(vis);
        vx = nx; vy = ny; vw = nw; vh = nh; va = na;

        // live: colours are read from the video every ~33 ms, also while it is zoomed
        if (ms - lastSample >= 33) {
            lastSample = ms;
            sample(s);
        }

        // ~60 fps: move the shown colours towards the sampled ones (time constant 0.05 s, in sync with the video)
        boolean changed = false;
        float dt = lastNs == 0 ? 1f : (ns - lastNs) / 1e9f;
        if (have && dt >= 0.016f) {
            lastNs = ns;
            float k = 1f - (float) Math.exp(-dt / 0.05f);
            for (int i = 0; i < GW * GH; i++) {
                int o = i * 3;
                cur[o] += (target[o] - cur[o]) * k;
                cur[o + 1] += (target[o + 1] - cur[o + 1]) * k;
                cur[o + 2] += (target[o + 2] - cur[o + 2]) * k;
                // dark cells fade out instead of being drawn: no visible blocks in dark scenes
                float l = 0.2126f * cur[o] + 0.7152f * cur[o + 1] + 0.0722f * cur[o + 2];
                float tt = Math.max(0f, Math.min(1f, (l - 8f) / 26f));
                int al = (int) (tt * tt * (3f - 2f * tt) * 255f);
                px[i] = (al << 24) | ((int) cur[o] << 16) | ((int) cur[o + 1] << 8) | (int) cur[o + 2];
            }
            bmp.setPixels(px, 0, GW, 0, 0, GW, GH);
            changed = true;
        } else if (lastNs == 0) {
            lastNs = ns;
        }
        // pop-in: once there is something to draw, bloom it in instead of showing it all at once
        boolean introRunning = false;
        if (have && intro < 1f) {
            if (introStart == 0) introStart = ms;
            float t = Math.min(1f, (ms - introStart) / INTRO_MS);
            float inv = 1f - t;
            intro = 1f - inv * inv * inv;          // ease-out cubic
            if (t >= 1f) intro = 1f;
            introRunning = intro < 1f;
        }
        if (moved || changed || introRunning) invalidate();
        return true;
    }

    /** Layout rectangle of the view in window coordinates: sums left/top/scroll, ignores every transform. */
    private void layoutRect(View s) {
        float x = 0f, y = 0f;
        View v = s;
        while (true) {
            x += v.getLeft(); y += v.getTop();
            ViewParent p = v.getParent();
            if (!(p instanceof View)) break;
            View pv = (View) p;
            x -= pv.getScrollX(); y -= pv.getScrollY();
            v = pv;
        }
        base[0] = x; base[1] = y; base[2] = s.getWidth(); base[3] = s.getHeight();
    }

    /** On-screen bounds of the view in window coordinates, transforms included, stored in base[4..7]. */
    private void screenRect(View s) {
        float w = s.getWidth(), h = s.getHeight();
        corners[0] = 0f; corners[1] = 0f; corners[2] = w; corners[3] = 0f;
        corners[4] = 0f; corners[5] = h; corners[6] = w; corners[7] = h;
        View v = s;
        while (true) {
            if (!v.getMatrix().isIdentity()) v.getMatrix().mapPoints(corners);
            for (int i = 0; i < 8; i += 2) { corners[i] += v.getLeft(); corners[i + 1] += v.getTop(); }
            ViewParent p = v.getParent();
            if (!(p instanceof View)) break;
            View pv = (View) p;
            for (int i = 0; i < 8; i += 2) { corners[i] -= pv.getScrollX(); corners[i + 1] -= pv.getScrollY(); }
            v = pv;
        }
        float l = corners[0], t = corners[1], r = corners[0], b = corners[1];
        for (int i = 2; i < 8; i += 2) {
            l = Math.min(l, corners[i]); r = Math.max(r, corners[i]);
            t = Math.min(t, corners[i + 1]); b = Math.max(b, corners[i + 1]);
        }
        base[4] = l; base[5] = t; base[6] = r; base[7] = b;
    }

    // ---- reading colours from the video ----

    private void sample(View s) {
        try {
            if (s instanceof TextureView) {
                TextureView tv = (TextureView) s;
                if (!tv.isAvailable()) return;
                tv.getBitmap(tmp);
                consume();
            } else if (s instanceof SurfaceView) {
                if (copying || !s.isAttachedToWindow() || !((SurfaceView) s).getHolder().getSurface().isValid()) return;
                copying = true;
                PixelCopy.request((SurfaceView) s, tmp, new PixelCopy.OnPixelCopyFinishedListener() {
                    @Override public void onPixelCopyFinished(int result) {
                        copying = false;
                        if (result == PixelCopy.SUCCESS && active) {
                            try { consume(); } catch (Throwable ignored) { }
                        }
                    }
                }, MAIN);
            }
        } catch (Throwable t) {
            copying = false;
        }
    }

    /** tmp (80x45) -> average of every 5x5 block -> target colours. */
    private void consume() {
        tmp.getPixels(raw, 0, SW, 0, 0, SW, SH);
        int bw = SW / GW, bh = SH / GH;
        for (int gy = 0; gy < GH; gy++) {
            for (int gx = 0; gx < GW; gx++) {
                float r = 0f, g = 0f, b = 0f;
                for (int yy = 0; yy < bh; yy++) {
                    for (int xx = 0; xx < bw; xx++) {
                        int c = raw[(gy * bh + yy) * SW + gx * bw + xx];
                        r += (c >> 16) & 255; g += (c >> 8) & 255; b += c & 255;
                    }
                }
                float n = bw * bh;
                int o = (gy * GW + gx) * 3;
                target[o] = r / n; target[o + 1] = g / n; target[o + 2] = b / n;
            }
        }
        if (!have) {
            System.arraycopy(target, 0, cur, 0, cur.length);
            have = true;
        }
    }

    // ---- finding the video (same rule as the swipe patch: ViewerRules) ----

    private View findSurface() {
        View decor = ((Activity) getContext()).getWindow().getDecorView();
        int dw = decor.getWidth(), dh = decor.getHeight();
        if (dw <= 0 || dh <= 0) return null;
        View[] best = new View[1];
        collect(decor, dw, dh, best, new int[]{4000});
        return best[0];
    }

    private static void collect(View v, int dw, int dh, View[] best, int[] budget) {
        if (v == null || budget[0]-- <= 0 || v.getVisibility() != View.VISIBLE) return;
        if (ViewerRules.isViewerSurface(v, dw, dh)) {
            if (best[0] == null
                    || (long) v.getWidth() * v.getHeight() >= (long) best[0].getWidth() * best[0].getHeight()) {
                best[0] = v;
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) collect(g.getChildAt(i), dw, dh, best, budget);
        }
    }

    // ---- drawing ----

    @Override protected void onDraw(Canvas c) {
        if (!active || !have || vw <= 0f || vh <= 0f) return;
        float w = getWidth(), h = getHeight();
        // the video already covers the whole window (e.g. a 9:16 video): nothing to show around it
        if (vx <= 0f && vy <= 0f && vx + vw >= w && vy + vh >= h) return;

        // zoomed: the video covers part of the pinned glow, so the glow is not drawn over it
        boolean clipVideo = zoomed && !vis.isEmpty();
        if (clipVideo) {
            c.save();
            if (Build.VERSION.SDK_INT >= 26) c.clipOutRect(vis);
            else c.clipRect(vis, Region.Op.DIFFERENCE);
        }

        float e = depth * Math.min(w, h) * (INTRO_DEPTH_FROM + (1f - INTRO_DEPTH_FROM) * intro);
        float x0 = vx, y0 = vy, rw = vw, rh = vh;
        float[] xs = {x0 - e, x0, x0 + rw, x0 + rw + e};
        float[] ys = {y0 - e, y0, y0 + rh, y0 + rh + e};

        // 1) mirrored copy of the frame in every tile around the video (not on top of the video itself)
        imgPaint.setAlpha((int) (255f * OVERALL_ALPHA * intro * Math.max(0f, Math.min(1f, va))));
        for (int iy = 0; iy < 3; iy++) {
            for (int ix = 0; ix < 3; ix++) {
                if (ix == 1 && iy == 1) continue;
                float dx = xs[ix], dy = ys[iy];
                float dw = xs[ix + 1] - xs[ix], dh = ys[iy + 1] - ys[iy];
                float sx = ix == 1 ? 1f : -1f;
                float sy = iy == 1 ? 1f : -1f;
                c.save();
                c.scale(sx, sy, dx + dw / 2f, dy + dh / 2f);
                dstR.set(dx, dy, dx + dw, dy + dh);
                c.drawBitmap(bmp, srcR, dstR, imgPaint);
                c.restore();
            }
        }

        // 2) concave fade: strong at the video edge, quickly gone outwards (DST_IN keeps only the faded part)
        float r = x0 + rw, bt = y0 + rh;
        fade(c, x0 - e, y0, x0, y0 + rh, new LinearGradient(x0 - e, 0f, x0, 0f, IN_C, IN_P, Shader.TileMode.CLAMP));
        fade(c, r, y0, r + e, y0 + rh, new LinearGradient(r, 0f, r + e, 0f, OUT_C, OUT_P, Shader.TileMode.CLAMP));
        fade(c, x0, y0 - e, x0 + rw, y0, new LinearGradient(0f, y0 - e, 0f, y0, IN_C, IN_P, Shader.TileMode.CLAMP));
        fade(c, x0, bt, x0 + rw, bt + e, new LinearGradient(0f, bt, 0f, bt + e, OUT_C, OUT_P, Shader.TileMode.CLAMP));
        // corners: circular fade from the video corner, so the glow corners are rounded like glass
        fade(c, x0 - e, y0 - e, x0, y0, new RadialGradient(x0, y0, e, OUT_C, OUT_P, Shader.TileMode.CLAMP));
        fade(c, r, y0 - e, r + e, y0, new RadialGradient(r, y0, e, OUT_C, OUT_P, Shader.TileMode.CLAMP));
        fade(c, x0 - e, bt, x0, bt + e, new RadialGradient(x0, bt, e, OUT_C, OUT_P, Shader.TileMode.CLAMP));
        fade(c, r, bt, r + e, bt + e, new RadialGradient(r, bt, e, OUT_C, OUT_P, Shader.TileMode.CLAMP));
        if (clipVideo) c.restore();
    }

    private void fade(Canvas c, float l, float t, float r, float b, Shader shader) {
        fadePaint.setShader(shader);
        c.drawRect(l, t, r, b, fadePaint);
    }
}
