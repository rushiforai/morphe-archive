package dev.jason.gboardpatches.extension.liquidglass;

import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.Choreographer;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Finger-tracked spring physics and SDF liquid-bridge merging for Liquid Glass keys.
 * Adapted from LiquidGboard's Goo engine: 120 Hz Choreographer substeps (4 ms),
 * volume-preserving stretch toward the fingertip, lens swell, and smooth-min neighbour fusion.
 */
final class GboardLiquidGlassGoo {
    private static final Map<View, GboardLiquidGlassGoo> INSTANCES = new WeakHashMap<>();
    private static final ArrayList<GboardLiquidGlassGoo> ACTIVE = new ArrayList<>();
    private static final ArrayList<WeakReference<View>> KEYS = new ArrayList<>();

    private static boolean ticking;
    private static long lastFrameNs;

    private final View key;
    private final Spring press = new Spring();
    private final Spring ox = new Spring();
    private final Spring oy = new Spring();
    private final Spring bridge = new Spring();

    private boolean down;
    private float lx;
    private float ly;
    private View root;
    private View partner;
    private View hidden;
    private boolean connected;
    private boolean bridgeShown;
    private float downLx;
    private float downLy;
    private float maxMoved;
    private long downAt;
    private long lastTouchAt;
    private long lastBridgeNs;
    private int bdirX;
    private int bdirY;

    private boolean lensEnabled = true;
    private float dispersionFactor = 1f;
    private float refractionFactor = 1f;
    private float squishFactor = 1f;

    private RectF lastN;
    private float lastK;
    private float lastRb;

    private GboardLiquidGlassGoo(View key) {
        this.key = key;
    }

    static void setKeys(List<View> ks) {
        KEYS.clear();
        if (ks == null) return;
        for (int i = 0; i < ks.size(); i++) {
            View k = ks.get(i);
            if (k != null) {
                KEYS.add(new WeakReference<>(k));
            }
        }
    }

    static GboardLiquidGlassGoo of(View key) {
        GboardLiquidGlassGoo g = INSTANCES.get(key);
        if (g == null) {
            g = new GboardLiquidGlassGoo(key);
            INSTANCES.put(key, g);
        }
        return g;
    }

    private static GboardLiquidGlassGoo peek(View key) {
        return key != null ? INSTANCES.get(key) : null;
    }

    static float pressOf(View key) {
        GboardLiquidGlassGoo g = peek(key);
        return g == null ? 0f : Math.max(0f, Math.min(1.2f, g.press.value));
    }

    static boolean owns(View key) {
        return peek(key) != null;
    }

    static boolean recentlyTouched(View key) {
        GboardLiquidGlassGoo g = peek(key);
        return g != null && (SystemClock.uptimeMillis() - g.downAt) < 2000L;
    }

    static void down(View root, View key, float rx, float ry, boolean lensEnabled, float dispersionFactor) {
        down(root, key, rx, ry, lensEnabled, dispersionFactor, 1f, 1f);
    }

    static void down(View root, View key, float rx, float ry, boolean lensEnabled,
            float dispersionFactor, float refractionFactor, float squishFactor) {
        if (root == null || key == null) return;
        GboardLiquidGlassGoo g = of(key);
        g.lensEnabled = lensEnabled;
        g.dispersionFactor = dispersionFactor;
        g.refractionFactor = refractionFactor;
        g.squishFactor = squishFactor;
        float[] p = local(root, key, rx, ry);
        long now = SystemClock.uptimeMillis();
        g.downAt = now;
        g.lastTouchAt = now;
        g.down = true;
        g.root = root;
        g.lx = p[0];
        g.ly = p[1];
        g.downLx = p[0];
        g.downLy = p[1];
        g.maxMoved = 0f;
        g.press.target = 1f;
        g.press.velocity += 7.5f;
        g.setOffsetTarget();
        unclip(key, root);
        g.start();
    }

    static void move(View root, View key, float rx, float ry, boolean lensEnabled, float dispersionFactor) {
        move(root, key, rx, ry, lensEnabled, dispersionFactor, 1f, 1f);
    }

    static void move(View root, View key, float rx, float ry, boolean lensEnabled,
            float dispersionFactor, float refractionFactor, float squishFactor) {
        GboardLiquidGlassGoo g = peek(key);
        if (g == null || !g.down || root == null) return;
        g.lensEnabled = lensEnabled;
        g.dispersionFactor = dispersionFactor;
        g.refractionFactor = refractionFactor;
        g.squishFactor = squishFactor;
        float[] p = local(root, key, rx, ry);
        g.lx = p[0];
        g.ly = p[1];
        g.maxMoved = Math.max(g.maxMoved, (float) Math.hypot(p[0] - g.downLx, p[1] - g.downLy));
        g.setOffsetTarget();
        g.lastTouchAt = SystemClock.uptimeMillis();
        g.start();
    }

    static void up(View key) {
        GboardLiquidGlassGoo g = peek(key);
        if (g == null || !g.down) return;
        g.down = false;
        float dp = key.getResources().getDisplayMetrics().density;
        if ((SystemClock.uptimeMillis() - g.downAt) < 120L
                && g.maxMoved < 6f * dp
                && g.press.value < 0.72f) {
            g.press.value = Math.max(g.press.value, 0.58f);
            g.press.velocity = Math.max(g.press.velocity, 3.2f);
        }
        g.press.target = 0f;
        g.ox.target = 0f;
        g.oy.target = 0f;
        g.start();
    }

    static void releaseAllDown() {
        for (int i = ACTIVE.size() - 1; i >= 0; i--) {
            GboardLiquidGlassGoo goo = ACTIVE.get(i);
            if (goo != null && goo.down) {
                up(goo.key);
            }
        }
    }

    static void cancel(View root) {
        for (int i = ACTIVE.size() - 1; i >= 0; i--) {
            GboardLiquidGlassGoo goo = ACTIVE.get(i);
            if (root != null && goo.root != root) continue;
            ACTIVE.remove(i);
            try {
                goo.reset();
            } catch (Throwable ignored) {
            }
        }
        if (ACTIVE.isEmpty() && ticking) {
            Choreographer.getInstance().removeFrameCallback(FRAME);
            ticking = false;
        }
    }

    static void restoreTransform(View key) {
        if (key == null) return;
        key.setScaleX(1f);
        key.setScaleY(1f);
        key.setTranslationX(0f);
        key.setTranslationY(0f);
        key.setTranslationZ(0f);
    }

    private void setOffsetTarget() {
        float w = Math.max(1f, key.getWidth());
        float h = Math.max(1f, key.getHeight());
        float nx = (lx - w * 0.5f) / (w * 0.5f);
        float ny = (ly - h * 0.5f) / (h * 0.5f);
        ox.target = band(nx);
        oy.target = band(ny);
    }

    private static float band(float v) {
        return v / (1f + Math.abs(v) * 0.6f);
    }

    private void reset() {
        down = false;
        connected = false;
        downAt = 0L;
        press.target = 0f;
        ox.target = 0f;
        oy.target = 0f;
        bridge.target = 0f;
        press.reset();
        ox.reset();
        oy.reset();
        bridge.reset();
        restoreTransform(key);
        if (bridgeShown || hidden != null) {
            restoreHidden();
        }
        universalShape(false);
        GboardLiquidGlassShader.clearPressLens(key);
        key.invalidate();
        bridgeShown = false;
        partner = null;
        root = null;
    }

    private void start() {
        if (!ACTIVE.contains(this)) {
            ACTIVE.add(this);
        }
        if (!ticking) {
            ticking = true;
            lastFrameNs = 0L;
            Choreographer.getInstance().postFrameCallback(FRAME);
        }
    }

    private static final Choreographer.FrameCallback FRAME = new Choreographer.FrameCallback() {
        @Override
        public void doFrame(long ns) {
            float dt = lastFrameNs == 0L ? (1f / 120f) : Math.min(0.05f, (ns - lastFrameNs) / 1e9f);
            lastFrameNs = ns;
            long now = SystemClock.uptimeMillis();
            for (int i = ACTIVE.size() - 1; i >= 0; i--) {
                GboardLiquidGlassGoo g = ACTIVE.get(i);
                try {
                    if (g.down && (now - g.lastTouchAt) > 1200L) {
                        up(g.key);
                    }
                    if (!g.step(dt)) {
                        ACTIVE.remove(i);
                    }
                } catch (Throwable ignored) {
                    try {
                        restoreTransform(g.key);
                        g.restoreHidden();
                        g.universalShape(false);
                        GboardLiquidGlassShader.clearPressLens(g.key);
                    } catch (Throwable ignoredInner) {
                    }
                    g.bridgeShown = false;
                    g.connected = false;
                    g.partner = null;
                    g.bridge.target = 0f;
                    g.bridge.reset();
                    ACTIVE.remove(i);
                }
            }
            if (ACTIVE.isEmpty()) {
                ticking = false;
            } else {
                Choreographer.getInstance().postFrameCallback(this);
            }
        }
    };

    private boolean step(float dt) {
        if (!key.isAttachedToWindow() || !key.isShown() || key.getWindowVisibility() != View.VISIBLE) {
            reset();
            return false;
        }
        float kP = down ? 680f : 420f;
        float zP = down ? 0.60f : 0.44f;
        float kO = down ? 520f : 320f;
        float zO = down ? 0.72f : 0.50f;
        float rem = dt;
        while (rem > 0f) {
            float h = Math.min(0.004f, rem);
            press.step(kP, zP, h);
            ox.step(kO, zO, h);
            oy.step(kO, zO, h);
            if (bridge.target > 0f) {
                bridge.step(900f, 0.85f, h);
            } else {
                bridge.step(140f, 0.90f, h);
            }
            rem -= h;
        }
        applyTransform();
        long nowNs = System.nanoTime();
        if (nowNs - lastBridgeNs > 15_000_000L) {
            lastBridgeNs = nowNs;
            updateBridge();
        }
        boolean settled = !down
                && press.settled()
                && ox.settled()
                && oy.settled()
                && !bridgeShown
                && bridge.value < 0.02f;
        if (settled) {
            press.reset();
            ox.reset();
            oy.reset();
            restoreTransform(key);
            GboardLiquidGlassShader.clearPressLens(key);
            if (key.getBackground() instanceof GboardLiquidGlassKeyDrawable kd) {
                kd.invalidateSelf();
            }
            return false;
        }
        return true;
    }

    private void applyTransform() {
        float w = key.getWidth();
        float h = key.getHeight();
        if (w <= 0f || h <= 0f) return;
        float p = press.value;
        if (key.getBackground() instanceof GboardLiquidGlassKeyDrawable kd) {
            kd.invalidateSelf();
        }
        float dp = key.getResources().getDisplayMetrics().density;
        boolean wideKey = w > h * 2.2f;
        if (lensEnabled && !bridgeShown && !wideKey) {
            float fx = Math.max(0f, Math.min(w, lx));
            float fy = Math.max(0f, Math.min(h, ly));
            GboardLiquidGlassShader.applyPressLens(key, Math.max(0f, Math.min(1f, p)) * refractionFactor, fx, fy, dispersionFactor);
        } else {
            GboardLiquidGlassShader.clearPressLens(key);
        }
        float ax = Math.abs(ox.value);
        float ay = Math.abs(oy.value);
        float swell = 1f + 0.14f * p * squishFactor;
        float sx = swell * (1f + (0.16f * ax - 0.07f * ay) * squishFactor);
        float sy = swell * (1f + (0.16f * ay - 0.07f * ax) * squishFactor);
        float tx = ox.value * w * 0.16f * squishFactor;
        float ty = (oy.value * h * 0.12f - p * h * 0.04f) * squishFactor;
        if (wideKey) {
            float maxScaleX = 1f + Math.min(0.06f, (8f * dp) / Math.max(1f, w));
            float maxScaleY = 1f + Math.min(0.08f, (6f * dp) / Math.max(1f, h));
            sx = Math.min(sx, maxScaleX);
            sy = Math.min(sy, maxScaleY);
            float maxTx = 8f * dp;
            tx = Math.max(-maxTx, Math.min(maxTx, tx));
            ty = Math.max(-4f * dp, Math.min(4f * dp, ty));
        }
        key.setPivotX(w * 0.5f);
        key.setPivotY(h * 0.5f);
        key.setScaleX(sx);
        key.setScaleY(sy);
        key.setTranslationX(tx);
        key.setTranslationY(ty);
        key.setTranslationZ((wideKey ? 2f : 4f) * dp * Math.max(0f, Math.min(1.2f, p)));
    }

    private void updateBridge() {
        Drawable bg = key.getBackground();
        if (!(bg instanceof GboardLiquidGlassKeyDrawable kd)) {
            if (bridgeShown) {
                restoreHidden();
                bridgeShown = false;
                connected = false;
                partner = null;
                bridge.target = 0f;
                bridge.reset();
            }
            return;
        }
        RectF cap = kd.getCapRect();
        if (root == null || cap == null || !GboardLiquidGlassShader.isShaderAvailable()) {
            if (connected) {
                connected = false;
                partner = null;
                bridge.target = 0f;
            }
            return;
        }
        float dp = key.getResources().getDisplayMetrics().density;

        if (down) {
            float mx = Math.abs(ox.value);
            float my = Math.abs(oy.value);
            int dx = 0;
            int dy = 0;
            if (Math.max(mx, my) > 0.22f) {
                if (mx >= my) {
                    dx = ox.value > 0f ? 1 : -1;
                } else {
                    dy = oy.value > 0f ? 1 : -1;
                }
            }
            boolean wideKey = key.getWidth() > key.getHeight() * 2.2f;
            boolean dragging = !wideKey
                    && maxMoved > 8.5f * dp
                    && (SystemClock.uptimeMillis() - downAt) > 85L
                    && Math.max(mx, my) > 0.28f;
            if (!connected && dragging) {
                View n = (dx != 0 || dy != 0) ? neighbour(dx, dy) : null;
                if (n != null) {
                    float gap = gap(n, dx, dy) + swellReach(cap, dx != 0);
                    float rest = restGap(n, dx, dy);
                    if (gap < rest * 0.35f) {
                        partner = n;
                        bdirX = dx;
                        bdirY = dy;
                        connected = true;
                        bridge.target = 1f;
                        bridge.velocity += 4f;
                    }
                }
            } else if (partner != null) {
                float gap = gap(partner, bdirX, bdirY);
                float rest = restGap(partner, bdirX, bdirY);
                if (gap > rest + 5f * dp) {
                    snap();
                }
            }
        } else if (connected) {
            snap();
        }

        boolean want = partner != null && bridge.value > 0.02f && computeFusedGeometry(cap, dp);
        if (want) {
            universalShape(true);
            if (!bridgeShown || hidden != partner) {
                if (hidden != null && hidden != partner) {
                    restoreHidden();
                }
                universalHide(partner, true);
                hidden = partner;
            }
            bridgeShown = true;
        } else if (bridgeShown) {
            universalShape(false);
            restoreHidden();
            bridgeShown = false;
            if (connected) snap();
            pinch();
            partner = null;
        }
    }

    private boolean computeFusedGeometry(RectF cap, float dp) {
        RectF pr = layoutCap(partner);
        if (pr == null || !(partner.getBackground() instanceof GboardLiquidGlassKeyDrawable pkd)) {
            return false;
        }
        float[] a = toLocal(pr.left, pr.top);
        float[] b = toLocal(pr.right, pr.bottom);
        RectF n = new RectF(
                Math.min(a[0], b[0]),
                Math.min(a[1], b[1]),
                Math.max(a[0], b[0]),
                Math.max(a[1], b[1]));
        float rest = Math.max(1f, restGap(partner, bdirX, bdirY));
        float k = (rest * 3f + 4f * dp) * Math.max(0f, Math.min(1.15f, bridge.value));
        lastN = n;
        lastK = k;
        lastRb = pkd.getCornerRadius();
        return k > 0.5f;
    }

    private void universalShape(boolean fused) {
        if (!(key.getBackground() instanceof GboardLiquidGlassKeyDrawable kd)) return;
        RectF cap = kd.getCapRect();
        if (fused && lastN != null && cap != null) {
            kd.merge(lastN, -cap.left, -cap.top, lastK, lastRb);
        } else {
            kd.merge(null, 0f, 0f, 0f, 0f);
        }
    }

    private static void universalHide(View v, boolean hide) {
        if (v != null && v.getBackground() instanceof GboardLiquidGlassKeyDrawable kd) {
            kd.hide(hide);
        }
    }

    private void restoreHidden() {
        if (hidden == null) return;
        universalHide(hidden, false);
        hidden = null;
    }

    private float swellReach(RectF cap, boolean hor) {
        float half = hor ? cap.width() * 0.5f : cap.height() * 0.5f;
        return half * 0.10f * press.value;
    }

    private void snap() {
        connected = false;
        bridge.target = 0f;
    }

    private void pinch() {
        if (partner != null) {
            GboardLiquidGlassGoo n = of(partner);
            n.root = root;
            n.lensEnabled = lensEnabled;
            n.dispersionFactor = dispersionFactor;
            n.ox.velocity += -bdirX * 3.5f;
            n.oy.velocity += -bdirY * 3.5f;
            n.start();
        }
    }

    private View neighbour(int dx, int dy) {
        RectF me = visualCap(key);
        if (me == null) return null;
        View best = null;
        float bestGap = Float.MAX_VALUE;
        float dp0 = key.getResources().getDisplayMetrics().density;
        for (int i = 0; i < KEYS.size(); i++) {
            View k = KEYS.get(i).get();
            if (k == null || k == key || k.getVisibility() != View.VISIBLE || !k.isAttachedToWindow() || k.getWidth() > k.getHeight() * 2.2f) {
                continue;
            }
            RectF r = layoutCap(k);
            if (r == null) continue;
            if ((dx > 0 && r.centerX() <= me.centerX()) || (dx < 0 && r.centerX() >= me.centerX())) continue;
            if ((dy > 0 && r.centerY() <= me.centerY()) || (dy < 0 && r.centerY() >= me.centerY())) continue;
            float g;
            if (dx != 0) {
                float ov = Math.min(me.bottom, r.bottom) - Math.max(me.top, r.top);
                if (ov < Math.min(me.height(), r.height()) * 0.4f) continue;
                g = dx > 0 ? r.left - me.right : me.left - r.right;
            } else {
                float ov = Math.min(me.right, r.right) - Math.max(me.left, r.left);
                if (ov < Math.min(me.width(), r.width()) * 0.3f) continue;
                g = dy > 0 ? r.top - me.bottom : me.top - r.bottom;
            }
            if (g < -16f * dp0 || g > 40f * dp0) continue;
            if (g < bestGap) {
                bestGap = g;
                best = k;
            }
        }
        return best;
    }

    private float gap(View n, int dx, int dy) {
        RectF me = visualCap(key);
        RectF r = layoutCap(n);
        if (me == null || r == null) return Float.MAX_VALUE;
        if (dx > 0) return r.left - me.right;
        if (dx < 0) return me.left - r.right;
        if (dy > 0) return r.top - me.bottom;
        return me.top - r.bottom;
    }

    private float restGap(View n, int dx, int dy) {
        RectF me = layoutCap(key);
        RectF r = layoutCap(n);
        if (me == null || r == null) return 0f;
        if (dx > 0) return r.left - me.right;
        if (dx < 0) return me.left - r.right;
        if (dy > 0) return r.top - me.bottom;
        return me.top - r.bottom;
    }

    private RectF layoutCap(View k) {
        if (k == null || root == null) return null;
        if (!(k.getBackground() instanceof GboardLiquidGlassKeyDrawable kd)) return null;
        RectF cap = kd.getCapRect();
        if (cap == null) return null;
        float[] o = local(root, k, 0f, 0f);
        RectF r = new RectF(cap);
        r.offset(-o[0], -o[1]);
        return r;
    }

    private RectF visualCap(View k) {
        if (k == null || root == null) return null;
        if (!(k.getBackground() instanceof GboardLiquidGlassKeyDrawable kd)) return null;
        RectF cap = kd.getCapRect();
        if (cap == null) return null;
        float[] o = local(root, k, 0f, 0f);
        float ox0 = -o[0];
        float oy0 = -o[1];
        float px = k.getPivotX();
        float py = k.getPivotY();
        float sx = k.getScaleX();
        float sy = k.getScaleY();
        float tx = k.getTranslationX();
        float ty = k.getTranslationY();
        return new RectF(
                ox0 + px + (cap.left - px) * sx + tx,
                oy0 + py + (cap.top - py) * sy + ty,
                ox0 + px + (cap.right - px) * sx + tx,
                oy0 + py + (cap.bottom - py) * sy + ty);
    }

    private float[] toLocal(float rx, float ry) {
        float[] o = local(root, key, 0f, 0f);
        float ox0 = -o[0];
        float oy0 = -o[1];
        float px = key.getPivotX();
        float py = key.getPivotY();
        return new float[]{
                px + (rx - ox0 - px - key.getTranslationX()) / Math.max(0.1f, key.getScaleX()),
                py + (ry - oy0 - py - key.getTranslationY()) / Math.max(0.1f, key.getScaleY())
        };
    }

    static float[] local(View root, View key, float rx, float ry) {
        float ox = 0f;
        float oy = 0f;
        View v = key;
        while (v != null && v != root) {
            ViewParent p = v.getParent();
            int scrollX = p instanceof View ? ((View) p).getScrollX() : 0;
            int scrollY = p instanceof View ? ((View) p).getScrollY() : 0;
            ox += v.getLeft() - scrollX;
            oy += v.getTop() - scrollY;
            if (v != key) {
                ox += v.getTranslationX();
                oy += v.getTranslationY();
            }
            v = p instanceof View ? (View) p : null;
        }
        return new float[]{rx - ox, ry - oy};
    }

    private static void unclip(View key, View root) {
        ViewParent p = key.getParent();
        while (p instanceof ViewGroup g && p != root) {
            if (g.getClipChildren()) g.setClipChildren(false);
            if (g.getClipToPadding()) g.setClipToPadding(false);
            p = g.getParent();
        }
    }

    private static final class Spring {
        float value;
        float velocity;
        float target;

        void step(float k, float zeta, float h) {
            float c = 2f * zeta * (float) Math.sqrt(k);
            float a = k * (target - value) - c * velocity;
            velocity += a * h;
            value += velocity * h;
        }

        boolean settled() {
            return Math.abs(target - value) < 0.002f && Math.abs(velocity) < 0.02f;
        }

        void reset() {
            value = target;
            velocity = 0f;
        }
    }
}
