package app.turboready.extension;

import android.app.Activity;
import android.app.Application;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * The engine panel in YouTube Music's own player screen.
 *
 * The song picture of the full player is the view with the resource id "player_thumbnail" (resource
 * names are not obfuscated; Morphe's own patches use the same id). Nothing is added to the app's
 * layouts: a drawable is put into that view's overlay, so it moves, scales, fades and clips (rounded
 * corners) together with the picture, and hides with it in video mode. It draws:
 *  - the engine panel over the whole picture, while the panel is chosen (same choice as in the car);
 *  - at the top a small "Song | Engine" switch, like the app's own Song / Video switch.
 * A touch listener on the picture takes only touches on the switch, everything else goes on.
 * Without fresh TurboReady data nothing is drawn.
 */
final class TurboPlayerUi implements Application.ActivityLifecycleCallbacks {
    private static final String TAG = "TurboStatus";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final long TICK_MS = 1_000L;
    /** Panel-only changes (boost...) redraw the big bitmap at most this often. */
    private static final long MIN_RENDER_MS = 700L;

    private static boolean installed;
    private static WeakReference<Activity> resumed = new WeakReference<>(null);
    private static WeakReference<View> target = new WeakReference<>(null);
    private static final Overlay OVERLAY = new Overlay();
    private static int thumbnailId;

    private TurboPlayerUi() {
    }

    static void install(Application app) {
        if (installed) return;
        installed = true;
        thumbnailId = app.getResources().getIdentifier("player_thumbnail", "id", app.getPackageName());
        if (thumbnailId == 0) {
            Log.w(TAG, "player_thumbnail not found: no panel in the app's player");
            return;
        }
        app.registerActivityLifecycleCallbacks(new TurboPlayerUi());
    }

    /** TurboReady sent something or the choice changed (main thread). */
    static void changed() {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN.post(TICK_ONCE);
            return;
        }
        update(false);
    }

    private static final Runnable TICK_ONCE = new Runnable() {
        @Override
        public void run() {
            update(false);
        }
    };

    /** While an activity is in front: find the picture (it is recreated when the player opens) and redraw. */
    private static final Runnable TICK = new Runnable() {
        @Override
        public void run() {
            if (resumed.get() == null) return;
            update(true);
            MAIN.postDelayed(this, TICK_MS);
        }
    };

    // ------------------------------------------------------------------ lifecycle

    @Override
    public void onActivityCreated(Activity a, Bundle b) {
        TurboStatus.start();
    }

    @Override
    public void onActivityResumed(Activity a) {
        resumed = new WeakReference<>(a);
        MAIN.removeCallbacks(TICK);
        MAIN.post(TICK);
    }

    @Override
    public void onActivityPaused(Activity a) {
        if (resumed.get() == a) {
            resumed = new WeakReference<>(null);
            MAIN.removeCallbacks(TICK);
        }
    }

    @Override public void onActivityStarted(Activity a) { }
    @Override public void onActivityStopped(Activity a) { }
    @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
    @Override public void onActivityDestroyed(Activity a) { }

    // ------------------------------------------------------------------ drawing

    private static void update(boolean rescan) {
        try {
            Activity a = resumed.get();
            if (a == null) return;
            View thumb = target.get();
            if (rescan || thumb == null || !thumb.isAttachedToWindow()) {
                View found = find(a.getWindow().getDecorView());
                if (found != thumb) {
                    if (thumb != null) thumb.getOverlay().remove(OVERLAY);
                    if (found != null) attach(found);
                    target = new WeakReference<>(found);
                    thumb = found;
                }
            }
            if (thumb == null) return;
            OVERLAY.setBounds(0, 0, thumb.getWidth(), thumb.getHeight());
            OVERLAY.show(thumb, TurboStatus.uiPayload(), TurboStatus.uiPanel());
        } catch (Throwable t) {
            Log.w(TAG, "player UI update failed", t);
        }
    }

    /** The full player's picture: the biggest shown view with the id, at least half the screen wide. */
    private static View find(View root) {
        List<View> all = new ArrayList<>();
        collect(root, all);
        View best = null;
        int min = root.getWidth() / 2;
        for (View v : all) {
            if (!v.isShown() || v.getWidth() < min || v.getAlpha() < 0.1f) continue;
            if (best == null || v.getWidth() * v.getHeight() > best.getWidth() * best.getHeight()) best = v;
        }
        return best;
    }

    private static void collect(View v, List<View> out) {
        if (v.getId() == thumbnailId) out.add(v);
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) collect(g.getChildAt(i), out);
        }
    }

    private static void attach(final View thumb) {
        thumb.getOverlay().add(OVERLAY);
        if (thumb.getTag(TAG_ID()) != null) return;
        thumb.setTag(TAG_ID(), Boolean.TRUE);
        final View.OnTouchListener previous = existingTouchListener(thumb);
        thumb.setOnTouchListener(new View.OnTouchListener() {
            private boolean mine;

            @Override
            public boolean onTouch(View v, MotionEvent e) {
                if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
                    mine = OVERLAY.chipHit(e.getX(), e.getY()) != null;
                }
                if (mine) {
                    if (e.getActionMasked() == MotionEvent.ACTION_UP) {
                        Boolean panel = OVERLAY.chipHit(e.getX(), e.getY());
                        if (panel != null) {
                            v.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY);
                            TurboStatus.select(panel);
                        }
                        mine = false;
                    } else if (e.getActionMasked() == MotionEvent.ACTION_CANCEL) {
                        mine = false;
                    }
                    return true;
                }
                return previous != null && previous.onTouch(v, e);
            }
        });
    }

    /** View tag key: any id of this app works, the picture's own id is used. */
    private static int TAG_ID() {
        return thumbnailId;
    }

    /** The app's own touch listener on the picture, if it set one, so it keeps working. */
    private static View.OnTouchListener existingTouchListener(View v) {
        try {
            Field info = View.class.getDeclaredField("mListenerInfo");
            info.setAccessible(true);
            Object li = info.get(v);
            if (li == null) return null;
            Field touch = li.getClass().getDeclaredField("mOnTouchListener");
            touch.setAccessible(true);
            return (View.OnTouchListener) touch.get(li);
        } catch (Throwable t) {
            return null;
        }
    }

    // ------------------------------------------------------------------ overlay

    /** Panel + switch, drawn over the picture. */
    private static final class Overlay extends Drawable {
        private Bitmap panel;
        private String panelKey;
        private long renderedAt;
        private boolean showPanel;
        private boolean chip;
        private boolean ownCorners;   // the picture is not clipped by its outline: round the panel here
        private float density = 3f;
        private final RectF chipRect = new RectF();
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final Path clip = new Path();

        void show(View host, TurboText.Payload p, boolean wantPanel) {
            density = host.getResources().getDisplayMetrics().density;
            ownCorners = !host.getClipToOutline();
            boolean newChip = p != null;
            boolean newPanel = p != null && wantPanel;
            boolean dirty = false;
            if (newPanel) {
                // Ready before a flip starts, so the back side is drawn at once.
                int px = Math.max(1, Math.min(getBounds().width(), getBounds().height()));
                String key = keyOf(p) + '@' + px;
                long now = SystemClock.elapsedRealtime();
                boolean stateChange = panelKey == null || !panelKey.startsWith(p.state + '|' + p.cooldownSec + '|');
                if (!key.equals(panelKey) && (stateChange || now - renderedAt >= MIN_RENDER_MS || newPanel != showPanel)) {
                    panel = TurboPanel.render(p, Math.min(px, 1440), false);
                    panelKey = key;
                    renderedAt = now;
                    dirty = true;
                }
            }
            // The flip picks up the newest choice when it lands. A flip cut short (view removed,
            // animation cancelled) never lands: after 1 s it no longer counts.
            if (flipping && SystemClock.elapsedRealtime() - flipStartedAt < 1_000L) return;
            flipping = false;
            if (newPanel != showPanel && chip && newChip && host.isShown()) {
                flip(host, newPanel);
                return;
            }
            dirty |= newChip != chip || newPanel != showPanel;
            chip = newChip;
            showPanel = newPanel;
            if (dirty) invalidateSelf();
        }

        private boolean flipping;
        private long flipStartedAt;

        /**
         * Coin flip between song picture and engine panel: the picture turns to its edge, the other
         * side is put in place, and it turns back flat. The switch on top turns with it.
         */
        private void flip(final View host, final boolean toPanel) {
            flipping = true;
            flipStartedAt = SystemClock.elapsedRealtime();
            final float startRotation = host.getRotationY();
            host.setCameraDistance(12000 * density);
            final float dir = toPanel ? 1f : -1f;
            host.animate().cancel();
            host.animate()
                    .rotationY(startRotation + 90f * dir)
                    .scaleX(0.94f).scaleY(0.94f)
                    .setDuration(170)
                    .setInterpolator(new android.view.animation.AccelerateInterpolator(1.4f))
                    .withEndAction(new Runnable() {
                        @Override
                        public void run() {
                            showPanel = toPanel;
                            invalidateSelf();
                            host.setRotationY(startRotation - 90f * dir);
                            host.animate()
                                    .rotationY(startRotation)
                                    .scaleX(1f).scaleY(1f)
                                    .setDuration(230)
                                    .setInterpolator(new android.view.animation.DecelerateInterpolator(1.6f))
                                    .withEndAction(new Runnable() {
                                        @Override
                                        public void run() {
                                            flipping = false;
                                            changed();   // a change during the flip
                                        }
                                    })
                                    .start();
                        }
                    })
                    .start();
        }

        private static String keyOf(TurboText.Payload p) {
            return p.state + '|' + p.cooldownSec + '|' + p.temp + '|' + p.color + '|' + p.label + '|' + p.oil + '|'
                    + p.coolant + '|' + p.boostCbar + '|' + p.boostPeakCbar + '|' + p.source + '|' + p.readyAt;
        }

        /** null = not on the switch, else true for "Engine", false for "Song". */
        Boolean chipHit(float x, float y) {
            if (!chip) return null;
            RectF r = new RectF(chipRect);
            r.inset(-6 * density, -8 * density);   // a little more room for the finger
            if (!r.contains(x, y)) return null;
            return x >= chipRect.centerX();
        }

        @Override
        public void draw(Canvas c) {
            Rect b = getBounds();
            if (b.isEmpty() || !chip) return;
            if (showPanel && panel != null) {
                // The panel fills the picture; slight rounding in case the app rounds the picture itself.
                float side = Math.min(b.width(), b.height());
                RectF dst = new RectF(b.centerX() - side / 2f, b.centerY() - side / 2f,
                        b.centerX() + side / 2f, b.centerY() + side / 2f);
                c.save();
                if (ownCorners) {
                    clip.reset();
                    clip.addRoundRect(new RectF(b), side * 0.03f, side * 0.03f, Path.Direction.CW);
                    c.clipPath(clip);
                }
                c.drawColor(0xFF101114);
                c.drawBitmap(panel, null, dst, paint);
                c.restore();
            }
            drawChip(c, b);
        }

        /** "Song | Engine" pill, top centre. */
        private void drawChip(Canvas c, Rect b) {
            float d = density;
            Paint text = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
            text.setTextSize(13 * d);
            text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            text.setTextAlign(Paint.Align.CENTER);
            String left = "Song", right = "Engine";
            float seg = Math.max(text.measureText(left), text.measureText(right)) + 28 * d;
            float h = 30 * d, w = seg * 2 + 4 * d, top = 12 * d;
            chipRect.set(b.centerX() - w / 2f, b.top + top, b.centerX() + w / 2f, b.top + top + h);

            Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
            bg.setColor(0xB3101114);
            c.drawRoundRect(chipRect, h / 2f, h / 2f, bg);
            bg.setStyle(Paint.Style.STROKE);
            bg.setStrokeWidth(Math.max(1f, d * 0.75f));
            bg.setColor(0x33FFFFFF);
            c.drawRoundRect(chipRect, h / 2f, h / 2f, bg);

            // Selected segment: a white pill inside.
            float inset = 2 * d;
            RectF sel = showPanel
                    ? new RectF(chipRect.centerX(), chipRect.top + inset, chipRect.right - inset, chipRect.bottom - inset)
                    : new RectF(chipRect.left + inset, chipRect.top + inset, chipRect.centerX(), chipRect.bottom - inset);
            Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
            fill.setColor(0xFFF4F4F5);
            c.drawRoundRect(sel, sel.height() / 2f, sel.height() / 2f, fill);

            float baseline = chipRect.centerY() - (text.descent() + text.ascent()) / 2f;
            text.setColor(showPanel ? 0xD9FFFFFF : 0xFF101114);
            c.drawText(left, (chipRect.left + chipRect.centerX()) / 2f, baseline, text);
            text.setColor(showPanel ? 0xFF101114 : 0xD9FFFFFF);
            c.drawText(right, (chipRect.centerX() + chipRect.right) / 2f, baseline, text);
        }

        @Override public void setAlpha(int alpha) { }
        @Override public void setColorFilter(ColorFilter cf) { }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
