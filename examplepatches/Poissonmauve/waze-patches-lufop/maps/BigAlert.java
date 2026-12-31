package org.ungoogled.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.media.AudioManager;
import android.os.SystemClock;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import java.util.Locale;

/**
 * The alert over the map, in the place of the project's card, for a phone on a handlebar: read in one glance, in full
 * sun. Amber while the speed is right, red above the limit, and a frame of the same colour round the whole screen, seen
 * from the corner of the eye. The same colours and beeps as in our Waze.
 */
final class BigAlert {
    private static final int AMBER = 0xFFFFB300, RED = 0xFFC62828, GREEN = 0xFF1B7F3B, YELLOW = 0xFFFFEB3B, WHITE = 0xFFFFFFFF, BLACK = 0xFF000000;
    private static final Paint FILL = new Paint(Paint.ANTI_ALIAS_FLAG), RING = new Paint(Paint.ANTI_ALIAS_FLAG),
            TEXT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF BOX = new RectF();
    private static String quiet = "";
    private static long quietAt;
    private static Frame frame;
    private static boolean tooFast, behind;

    private BigAlert() {
    }

    /** Of the card, in dp. */
    static float height(boolean landscape) {
        return landscape ? 124f : 156f;
    }

    /** On a route: in landscape the directions are at the left and Maps' buttons at the right, so between them. */
    static void place(FrameLayout.LayoutParams lp, boolean landscape, float d, int rightInset) {
        lp.gravity = Gravity.TOP | (landscape ? Gravity.RIGHT : Gravity.CENTER_HORIZONTAL);
        lp.rightMargin = landscape ? rightInset + Math.round(76 * d) : 0;
    }

    /** False if it failed: the project's own card is drawn then. */
    static boolean draw(Canvas canvas, View card, float d, MobileSpeedCameras.MobileCamera cam, double metres, double scale,
                        float speedMs, boolean route, boolean passed, boolean night) {
        try {
            paint(canvas, card, d, cam, metres, scale, speedMs, route, passed, night);
            return true;
        } catch (Throwable t) {
            Log.w("UA", "big alert", t);
            return false;
        }
    }

    private static void paint(Canvas canvas, View card, float d, MobileSpeedCameras.MobileCamera cam, double metres,
                              double scale, float speedMs, boolean route, boolean passed, boolean night) {
        float w = card.getWidth(), h = card.getHeight();
        int limit = OverLimit.limit(cam), speed = Math.round(speedMs * 3.6f);
        boolean over = !passed && limit > 0 && speed > limit;
        tooFast = over;
        behind = passed;
        // by day a black card would mirror the sun, at night an amber one would dazzle
        int back = passed ? GREEN : over ? RED : night ? BLACK : AMBER, ink = passed || over ? WHITE : night ? AMBER : BLACK;
        if (!passed) surround(card);
        float k = h / (156 * d); // everything shrinks with the card in landscape

        BOX.set(2 * d, 2 * d, w - 2 * d, h - 2 * d);
        FILL.setStyle(Paint.Style.FILL);
        FILL.setColor(back);
        canvas.drawRoundRect(BOX, 20 * d, 20 * d, FILL);
        RING.setStyle(Paint.Style.STROKE);
        RING.setStrokeWidth(4 * d);
        RING.setColor(ink);
        BOX.inset(2 * d, 2 * d);
        canvas.drawRoundRect(BOX, 18 * d, 18 * d, RING);

        // the limit, as on the road sign
        float r = 50 * d * k, cx = 16 * d + r, cy = 12 * d * k + r + 4 * d * k;
        FILL.setColor(WHITE);
        canvas.drawCircle(cx, cy, r, FILL);
        RING.setStrokeWidth(11 * d * k);
        RING.setColor(passed ? GREEN : RED);
        canvas.drawCircle(cx, cy, r - 8 * d * k, RING);
        String sign = passed ? "\u2713" : limit > 0 ? String.valueOf(limit) : "!";
        text(canvas, sign, cx, cy + (sign.length() > 2 ? 14 : 18) * d * k, (sign.length() > 2 ? 40 : 52) * d * k,
                r * 1.45f, BLACK, Paint.Align.CENTER);

        float left = cx + r + 14 * d, room = w - 16 * d - left;
        text(canvas, MoreCameras.what(cam).toUpperCase(Locale.getDefault()), left, 36 * d * k, 23 * d * k, room, ink, Paint.Align.LEFT);
        text(canvas, passed ? MoreCameras.text("Passed", "Passé") : MoreCameras.distance(metres), left, 98 * d * k, 70 * d * k, room, ink,
                Paint.Align.LEFT);
        String quiet = passed ? "" : quiet(card.getContext(), route);
        text(canvas, !quiet.isEmpty() ? quiet : over ? MoreCameras.text("Slow down: ", "Ralentis : ") + speed + " km/h" : detail(cam),
                left, 124 * d * k, 20 * d * k, room, ink, Paint.Align.LEFT);

        // what is left of the way
        float top = h - 22 * d * k, end = w - 16 * d, start = 16 * d, thick = 11 * d * k;
        BOX.set(start, top, end, top + thick);
        FILL.setColor((ink & 0xFFFFFF) | 0x40000000);
        canvas.drawRoundRect(BOX, thick / 2, thick / 2, FILL);
        BOX.right = start + (end - start) * (float) Math.max(0, Math.min(1, metres / Math.max(1, scale)));
        FILL.setColor(ink);
        if (!passed && BOX.right > start) canvas.drawRoundRect(BOX, thick / 2, thick / 2, FILL);
    }

    /** As large as asked for, smaller only if the words would not fit. */
    private static void text(Canvas canvas, String words, float x, float y, float size, float room, int color, Paint.Align align) {
        TEXT.setTypeface(Typeface.DEFAULT_BOLD);
        TEXT.setTextAlign(align);
        TEXT.setColor(color);
        TEXT.setTextSize(size);
        float wide = TEXT.measureText(words);
        if (wide > room) TEXT.setTextSize(size * room / wide);
        canvas.drawText(words, x, y, TEXT);
    }

    private static String detail(MobileSpeedCameras.MobileCamera cam) {
        return MoreCameras.ours(cam) ? MoreCameras.name(cam) : cam.street.isEmpty() ? "Blitzer.de" : cam.street;
    }

    /** Why the driver would not hear the beeps, if so: read again every second, the card is drawn far more often. */
    private static String quiet(Context c, boolean route) {
        long now = SystemClock.elapsedRealtime();
        if (now - quietAt < 1000 && now >= quietAt) return quiet;
        quietAt = now;
        quiet = "";
        try {
            AudioManager am = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
            int volume = am.getStreamVolume(AudioManager.STREAM_MUSIC), max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            if (MobileSpeedCameras.MOBILE_SOUND == Chime.SOUND_SILENT) quiet = "";
            else if (volume == 0) quiet = MoreCameras.text("No sound: volume 0", "Pas de son : volume à 0");
            else if (route && NavMute.muted()) quiet = MoreCameras.text("No sound: navigation muted", "Pas de son : guidage muet");
            else if (volume * 2 <= max) quiet = MoreCameras.text("Volume is low", "Volume faible");
        } catch (Throwable ignored) {
        }
        return quiet;
    }

    // --- the frame round the screen ---

    static boolean isFrame(View v) {
        return v != null && v == frame;
    }

    private static void surround(View card) {
        if (frame != null && frame.card == card || !(card.getParent() instanceof ViewGroup)) return;
        frame = new Frame(card);
        card.post(frame); // not while the views are being drawn
    }

    /** Touches go through it. It leaves with the card. */
    private static final class Frame extends View implements Runnable {
        private final View card;
        private final Paint line = new Paint();

        Frame(View card) {
            super(card.getContext());
            this.card = card;
            line.setStyle(Paint.Style.STROKE);
            line.setStrokeWidth(24 * card.getResources().getDisplayMetrics().density); // half of it is off the screen
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        @Override
        public void run() {
            ViewGroup parent = (ViewGroup) getParent();
            if (frame != this || !card.isAttachedToWindow()) {
                if (parent != null) parent.removeView(this);
                if (frame == this) frame = null;
                return;
            }
            if (parent == null) ((ViewGroup) card.getParent()).addView(this, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            invalidate();
            postDelayed(this, 250);
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent e) {
            return false;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (behind) return; // the camera is passed: only the green card stays a moment
            line.setColor(!tooFast ? AMBER : SystemClock.elapsedRealtime() % 1000 < 500 ? RED : YELLOW);
            canvas.drawRect(0, 0, getWidth(), getHeight(), line);
        }
    }
}
