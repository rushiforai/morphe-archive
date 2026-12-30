package app.southstar21.extension.instagram.preview;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.view.View;

import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.shared.settings.Tr;

/**
 * Headers for the menu's pages that aren't a patch's: Report a bug and Crash logs.
 * Each one object, on a glow of its color, that moves now and then on its own.
 */
public final class PageHeroes {
    private PageHeroes() {
    }

    /** Performance: a gauge, its needle swinging smoothly between low and high. */
    public static View performance(Activity activity) {
        return new Gauge(activity);
    }

    /** Look: the user's color as a glossy tile, the things it colors circling it. */
    public static View look(Activity activity, int accent) {
        return new Look(activity, accent);
    }

    /** Health: a heartbeat line, green while all works, orange with how many parts stopped. */
    public static View health(Activity activity, int stopped) {
        return new HealthBeat(activity, stopped);
    }

    /** Changelog: the version, and its notes as a stack of cards turning over. */
    public static View changelog(Activity activity, String version) {
        return new Notes(activity, version);
    }

    public static View bugs(Activity activity) {
        return new Bugs(activity);
    }

    /** @param crashes how many crashes are kept; 0 shows that all is well */
    public static View crashes(Activity activity, int crashes) {
        return new Crashes(activity, crashes);
    }

    /** A hero that runs a step every {@code everyMs} while it's on screen. */
    private abstract static class Looping extends Hero {
        private final long everyMs;
        private final Runnable tick = new Runnable() {
            @Override
            public void run() {
                step();
                postDelayed(this, everyMs);
            }
        };

        Looping(Activity activity, long everyMs) {
            super(activity, null);
            this.everyMs = everyMs;
        }

        abstract void step();

        @Override
        protected void update(Setting setting) {
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if (animating()) postDelayed(tick, 1200);
        }

        @Override
        protected void onDetachedFromWindow() {
            removeCallbacks(tick);
            super.onDetachedFromWindow();
        }

    }

    /**
     * Report a bug: a report writing itself, sent off with a tick, then the tick fading as the card
     * settles back and its lines un-write, round and round with nothing jumping.
     */
    private static final class Bugs extends Looping {
        private final Spring typed = spring(0f, 34f, 1f), sent = spring(0f, 90f, 0.85f), tick = spring(0f, 220f, 0.6f);
        private int phase;

        Bugs(Activity activity) {
            super(activity, 1700);
        }

        @Override
        void step() {
            phase = (phase + 1) % 3;
            if (phase == 1) {
                typed.to(1f);
            } else if (phase == 2) {
                sent.to(1f);
                tick.to(1f);
            } else {
                tick.to(0f);
                sent.to(0f);
                typed.to(0f);
            }
        }

        @Override
        protected void paintHero(Canvas c) {
            float cx = w / 2f, cy = 160f;
            glow(c, cx, cy, 150f, 0xFFFF453A, 1f);
            float up = sent.x;
            float cw = 220f, ch = 132f;
            c.save();
            c.translate(0f, -40f * up);
            float s = 1f - 0.08f * up;
            c.scale(s, s, cx, cy);
            rect.set(cx - cw / 2f, cy - ch / 2f, cx + cw / 2f, cy + ch / 2f);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(dark ? 0xFF2C2C2E : 0xFFFFFFFF);
            paint.setShadowLayer(22f, 0f, 10f, dark ? 0x99000000 : 0x33000000);
            c.drawRoundRect(rect, 20f, 20f, paint);
            paint.clearShadowLayer();
            // The bug's tile, and the report's lines filling in.
            rect.set(cx - cw / 2f + 16f, cy - ch / 2f + 16f, cx - cw / 2f + 52f, cy - ch / 2f + 52f);
            paint.setColor(0xFFFF453A);
            c.drawRoundRect(rect, 11f, 11f, paint);
            icon(c, "bug", rect.centerX(), rect.centerY(), 20f, 0xFFFFFFFF, 2f, 1f);
            float t = Math.max(0f, Math.min(1f, typed.x));
            float[] widths = {110f, 150f, 130f};
            for (int i = 0; i < 3; i++) {
                float f = Math.max(0f, Math.min(1f, t * 3f - i));
                float l = i == 0 ? cx - cw / 2f + 64f : cx - cw / 2f + 16f;
                float y = i == 0 ? cy - ch / 2f + 28f : cy - ch / 2f + 66f + (i - 1) * 18f;
                paint.setColor(withAlpha(ink, 0.12f));
                rect.set(l, y, l + widths[i], y + 8f);
                c.drawRoundRect(rect, 4f, 4f, paint);
                paint.setColor(withAlpha(ink, i == 0 ? 0.85f : 0.5f));
                rect.set(l, y, l + widths[i] * f, y + 8f);
                c.drawRoundRect(rect, 4f, 4f, paint);
            }
            c.restore();
            // Sent: a green tick springing in under it.
            float k = tick.x;
            if (k > 0.01f) {
                float tx = cx, ty = cy + 72f;
                c.save();
                c.scale(Math.max(0f, k), Math.max(0f, k), tx, ty);
                paint.setColor(0xFF30D158);
                c.drawCircle(tx, ty, 20f, paint);
                icon(c, "tick", tx, ty, 22f, 0xFFFFFFFF, 3f, 1f);
                c.restore();
            }
        }
    }

    /** Crash logs: the logs kept, as a small stack with their count; a green tick when there are none. */
    private static final class Crashes extends Looping {
        private final int count;
        private final Spring lift = spring(0f, 120f, 0.7f);

        Crashes(Activity activity, int count) {
            super(activity, 2400);
            this.count = count;
        }

        @Override
        void step() {
            lift.to(lift.target > 0.5f ? 0f : 1f);
        }

        @Override
        protected void paintHero(Canvas c) {
            float cx = w / 2f, cy = 158f;
            if (count == 0) {
                glow(c, cx, cy, 150f, 0xFF30D158, 1f);
                float s = 1f + 0.04f * lift.x;
                c.save();
                c.scale(s, s, cx, cy);
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(0xFF30D158);
                paint.setShadowLayer(24f, 0f, 10f, 0x6630D158);
                c.drawCircle(cx, cy, 58f, paint);
                paint.clearShadowLayer();
                icon(c, "tick", cx, cy, 60f, 0xFFFFFFFF, 2.8f, 1f);
                c.restore();
                return;
            }
            glow(c, cx, cy, 150f, 0xFFFF9F0A, 1f);
            int cards = Math.min(3, count);
            for (int i = cards - 1; i >= 0; i--) {
                float d = i - lift.x * (i == 0 ? 0f : 0.35f);
                float cw = 220f - 18f * d, ch = 96f;
                float top = cy - ch / 2f - 18f * d - (i == 0 ? 8f * lift.x : 0f);
                rect.set(cx - cw / 2f, top, cx + cw / 2f, top + ch);
                paint.setStyle(Paint.Style.FILL);
                int card = dark ? 0xFF2C2C2E : 0xFFFFFFFF;
                paint.setColor(i == 0 ? card : mix(card, page, 0.35f + 0.2f * i));
                paint.setShadowLayer(20f, 0f, 8f, dark ? 0x80000000 : 0x26000000);
                c.drawRoundRect(rect, 18f, 18f, paint);
                paint.clearShadowLayer();
                if (i == 0) {
                    rect.set(cx - cw / 2f + 16f, top + 16f, cx - cw / 2f + 52f, top + 52f);
                    paint.setColor(0xFFFF9F0A);
                    c.drawRoundRect(rect, 11f, 11f, paint);
                    icon(c, "warning", rect.centerX(), rect.centerY(), 20f, 0xFFFFFFFF, 2f, 1f);
                    text.setTextAlign(Paint.Align.LEFT);
                    text.setTextSize(15f);
                    text.setTypeface(MEDIUM);
                    text.setColor(ink);
                    c.drawText(Tr.t("Instagram closed"), rect.right + 12f, top + 32f, text);
                    paint.setColor(withAlpha(ink, 0.18f));
                    rect.set(cx - cw / 2f + 16f, top + 66f, cx + cw / 2f - 40f, top + 74f);
                    c.drawRoundRect(rect, 4f, 4f, paint);
                    text.setTextAlign(Paint.Align.CENTER);
                }
            }
            // The count, on a badge at the stack's corner.
            String n = count > 99 ? "99+" : String.valueOf(count);
            float bx = cx + 100f, by = cy - 60f;
            paint.setColor(0xFFFF453A);
            text.setTextSize(15f);
            text.setTypeface(MEDIUM);
            float bw = Math.max(32f, text.measureText(n) + 20f);
            rect.set(bx - bw / 2f, by - 16f, bx + bw / 2f, by + 16f);
            c.drawRoundRect(rect, 16f, 16f, paint);
            say(c, n, bx, by + 5.4f, 15f, 0xFFFFFFFF, true);
        }
    }

    /** Keeps drawing every frame while on screen: for things that never stop moving. */
    private abstract static class Moving extends Looping {
        Moving(Activity activity) {
            super(activity, 60_000);
        }

        @Override
        void step() {
        }

        @Override
        protected boolean moves() {
            return true;
        }

        /** Seconds since it was made, for smooth endless loops. */
        float time() {
            return age() / 1000f;
        }
    }

    /**
     * Look: Instagram's icons scattered loosely around a palette badge in the user's color, some
     * in the looks' colors, the rest white, each floating, tilting and twinkling on its own slow
     * loop, all fading out toward the edges.
     */
    private static final class Look extends Moving {
        /** Where each icon floats: x and y in a 390 by 310 header, its size in dp and how near it is (0 far, 1 near). */
        private static final float[][] SPOTS = {
                {52, 92, 46, .7f}, {118, 70, 34, .35f}, {282, 74, 38, .45f}, {342, 108, 48, .75f}, {34, 178, 36, .4f},
                {96, 236, 50, .85f}, {300, 226, 42, .6f}, {356, 196, 32, .3f}, {150, 278, 30, .25f}, {246, 280, 34, .35f},
                {196, 58, 28, .2f}, {72, 150, 26, .2f}, {322, 160, 26, .2f}, {226, 128, 24, .15f}, {160, 176, 24, .15f},
                {20, 120, 22, .2f}, {372, 60, 22, .2f}, {200, 236, 30, .5f}, {260, 176, 28, .4f}, {130, 120, 30, .45f}};
        private static final String[] ICONS = {"heart", "comment", "send", "home", "reels", "search", "image", "create",
                "stories", "sparkle", "person", "message", "play", "share", "ring", "type", "heart", "send", "comment", "home"};
        /** The looks' colors, for the icons drawn in color. */
        private static final int[] LOOKS = {0xFF8B5CF6, 0xFFFF3B6B, 0xFFFF7A1A, 0xFF1FB27A, 0xFF18A0E8, 0xFFE0A32E};
        private final int accent;

        Look(Activity activity, int accent) {
            super(activity);
            this.accent = accent | 0xFF000000;
        }

        @Override
        protected void paintHero(Canvas c) {
            float cx = w / 2f, cy = 160f, t = time();
            glow(c, cx, cy, 140f, accent, 0.8f);
            // The pattern is laid out for a 390 dp wide header, kept that width on wider screens.
            float scale = Math.min(1f, w / 390f), left = cx - 195f * scale;
            for (int i = 0; i < SPOTS.length; i++) {
                float[] s = SPOTS[i];
                float depth = s[3];
                // Its own slow float and tilt, and a gentle twinkle.
                float period = 6f + (i % 4), phase = (i * 0.41f) % 3f;
                float f = (float) Math.sin((t + phase) / period * 2 * Math.PI);
                float x = left + s[0] * scale + f * (3 - (i % 3) * 3), y = 18f + s[1] + f * (-4 - (i % 4) * 2);
                float tilt = ((i * 11) % 24 - 12) * f;
                float twinkle = 0.78f + 0.22f * (float) Math.sin((t + (i * 0.3f) % 2) / (4 + (i % 3)) * 2 * Math.PI);
                // Fading out toward the edges: full inside an ellipse round the middle, nothing at its rim.
                float ex = (x - cx) / (w * 0.5f * 0.92f), ey = (y - cy) / 170f;
                float r = (float) Math.sqrt(ex * ex + ey * ey);
                float edge = Math.max(0f, Math.min(1f, (1f - r) / 0.42f));
                if (edge <= 0.01f) continue;
                boolean colored = i % 4 == 0;
                int color = colored ? LOOKS[(i * 2) % LOOKS.length] : 0xFFFFFFFF;
                float alpha = (colored ? 1f : 0.3f + 0.55f * depth) * twinkle * edge;
                if (!dark && !colored) color = 0xFF3A3A40;
                c.save();
                c.rotate(tilt, x, y);
                icon(c, ICONS[i % ICONS.length], x, y, s[2] * 0.9f * scale, color, colored ? 2.2f : 1.9f, alpha);
                c.restore();
            }
            // The palette badge in the middle, in the user's color, with two soft halos.
            float bob = animating() ? (float) Math.sin(t / 5f * 2 * Math.PI) * 4f : 0f;
            float by = cy + bob;
            paint.setShader(null);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(withAlpha(accent, 0.08f));
            c.drawCircle(cx, by, 39f + 22f, paint);
            paint.setColor(withAlpha(accent, 0.16f));
            c.drawCircle(cx, by, 39f + 10f, paint);
            paint.setColor(accent);
            paint.setShadowLayer(16f, 0f, 8f, 0x80000000);
            c.drawCircle(cx, by, 39f, paint);
            paint.clearShadowLayer();
            icon(c, "palette", cx, by, 40f, 0xFFFFFFFF, 2f, 1f);
        }
    }

    private static final class HealthBeat extends Moving {
        private final int stopped;
        private final android.graphics.Path line = new android.graphics.Path();
        /** The width {@link #line} was made for, and the fade along it, both made once. */
        private float lineW = -1f;
        private LinearGradient trail;
        private final android.graphics.Matrix slide = new android.graphics.Matrix();

        HealthBeat(Activity activity, int stopped) {
            super(activity);
            this.stopped = stopped;
        }

        /**
         * A heart monitor that never stops: the beats glide past from right to left, fading in
         * at one end and out at the other, so there is no start or end to see. The heart under it
         * beats as each one passes the middle.
         */
        @Override
        protected void paintHero(Canvas c) {
            int color = stopped == 0 ? 0xFF30D158 : 0xFFFF9F0A;
            float cx = w / 2f, cy = 150f, t = time();
            glow(c, cx, cy, 150f, color, 1f);
            float left = 16f, right = w - 16f, span = right - left, beatW = span / 3f;
            if (lineW != w) {
                lineW = w;
                int clear = withAlpha(color, 0f);
                trail = new LinearGradient(left, 0, right, 0, new int[]{clear, color, color, clear},
                        new float[]{0f, 0.28f, 0.72f, 1f}, Shader.TileMode.CLAMP);
                beat(cy, left, span + 2 * beatW, beatW);
            }
            // How far the beats have flowed, within one beat: the line repeats every beat.
            float offset = (t * beatW * 0.85f) % beatW;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(4f);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setShader(trail);
            paint.setColor(0xFF000000);
            c.save();
            c.clipRect(left, 0f, right, h);
            c.translate(-offset, 0f);
            // The fade stays where it is while the line moves under it.
            slide.setTranslate(offset, 0f);
            trail.setLocalMatrix(slide);
            c.drawPath(line, paint);
            c.restore();
            paint.setShader(null);
            // The heart, beating as a spike passes the middle; or how many parts stopped.
            float phase = ((cx + offset - left) / beatW) % 1f;
            float pulse = phase > 0.36f && phase < 0.62f ? (float) Math.sin((phase - 0.36f) / 0.26f * Math.PI) : 0f;
            if (stopped == 0) {
                float size = 30f * (1f + 0.16f * pulse);
                icon(c, "heart", cx, cy + 82f, size, color, 2.4f, 1f);
            } else {
                String n = Tr.n(stopped, "1 part stopped", "%s parts stopped");
                say(c, n, cx, cy + 92f, 15f, color, true);
            }
        }

        /** The line from {@code left}, {@code length} long: a beat every {@code beatW}. Made once. */
        private void beat(float cy, float left, float length, float beatW) {
            line.reset();
            int steps = Math.max(2, Math.round(length / 1.5f));
            for (int i = 0; i <= steps; i++) {
                float x = left + length * i / steps;
                float y = yAt(x - left, beatW, cy);
                if (i == 0) line.moveTo(x, y);
                else line.lineTo(x, y);
            }
        }

        /** Where the line is {@code along} from its start: flat, then a beat up and a smaller one down. */
        private float yAt(float along, float beatW, float cy) {
            float phase = (along / beatW) % 1f;
            if (phase < 0f) phase += 1f;
            if (phase > 0.36f && phase < 0.62f) {
                float p = (phase - 0.36f) / 0.26f;
                return cy - (float) (Math.sin(p * Math.PI * 2) * (p < 0.5f ? 46f : 22f)) * (stopped == 0 ? 1f : 0.6f);
            }
            return cy;
        }
    }

    /**
     * Changelog: the version on a badge, and release notes as cards that turn over in a loop. Time
     * drives it, not a spring, so a turn never overshoots: each one eases from rest to rest, and the
     * end of one is exactly the start of the next.
     */
    private static final class Notes extends Moving {
        private static final float HOLD = 1.5f, TURN = 1.1f;
        private final String version;

        Notes(Activity activity, String version) {
            super(activity);
            this.version = version == null ? "" : version;
        }

        @Override
        protected void paintHero(Canvas c) {
            float cx = w / 2f, cy = 158f;
            glow(c, cx, cy, 150f, 0xFF0A84FF, 1f);
            float into = time() % (HOLD + TURN) - HOLD;
            float frac = into <= 0f ? 0f : ease(into / TURN);
            // Four cards, back to front: the back one fades in as the front one lifts off and fades.
            for (int k = 3; k >= 0; k--) {
                float d = k - frac;
                if (d <= -1f || d >= 3f) continue;
                float a = d < 0f ? 1f + d : d > 2f ? (3f - d) * 0.44f : 1f - 0.28f * d;
                float back = Math.max(0f, d);
                float cw = 230f - 16f * back, ch = 104f;
                float top = cy - ch / 2f - 20f * back + (d < 0f ? 36f * d : 0f);
                float l = cx - cw / 2f;
                rect.set(l, top, l + cw, top + ch);
                paint.setShader(null);
                paint.setStyle(Paint.Style.FILL);
                int card = dark ? 0xFF2C2C2E : 0xFFFFFFFF;
                paint.setColor(withAlpha(mix(card, page, back * 0.3f), a));
                paint.setShadowLayer(20f, 0f, 8f, withAlpha(dark ? 0x80000000 : 0x26000000, a));
                c.drawRoundRect(rect, 18f, 18f, paint);
                paint.clearShadowLayer();
                // Its lines show as it comes to the front.
                float ia = a * Math.max(0f, Math.min(1f, 1f - 2f * back));
                if (ia <= 0.01f) continue;
                float x = l + 18f;
                for (int i = 0; i < 3; i++) {
                    float ly = top + 30f + i * 24f;
                    paint.setColor(withAlpha(0xFF0A84FF, ia));
                    c.drawCircle(x + 3f, ly, 3.5f, paint);
                    paint.setColor(withAlpha(ink, ia * (i == 0 ? 0.5f : 0.22f)));
                    rect.set(x + 14f, ly - 4f, x + 14f + (i == 0 ? 140f : 110f - i * 14f), ly + 4f);
                    c.drawRoundRect(rect, 4f, 4f, paint);
                }
            }
            // The version, on a pill over the stack.
            if (!version.isEmpty()) {
                text.setTextSize(14f);
                text.setTypeface(MEDIUM);
                float bw = text.measureText(version) + 28f;
                rect.set(cx - bw / 2f, cy + 62f, cx + bw / 2f, cy + 92f);
                paint.setColor(0xFF0A84FF);
                c.drawRoundRect(rect, 15f, 15f, paint);
                say(c, version, cx, cy + 82f, 14f, 0xFFFFFFFF, true);
            }
        }

        /** Slow out, slow in. */
        private static float ease(float f) {
            f = Math.max(0f, Math.min(1f, f));
            return f * f * (3f - 2f * f);
        }
    }

    private static final class Gauge extends Moving {
        private static final int GREEN = 0xFF30D158, YELLOW = 0xFFFFD60A, RED = 0xFFFF453A;
        private android.graphics.SweepGradient scale;
        private final android.graphics.Matrix turn = new android.graphics.Matrix();

        Gauge(Activity activity) {
            super(activity);
        }

        @Override
        protected void paintHero(Canvas c) {
            float cx = w / 2f, cy = 176f, r = 104f, t = time();
            glow(c, cx, 150f, 150f, GREEN, 0.8f);
            // The dial: an arc from lower left to lower right, green into yellow into red.
            if (scale == null) {
                // Back to green after the dial's end, so the round cap at its start stays green.
                scale = new android.graphics.SweepGradient(0f, 0f, new int[]{GREEN, GREEN, YELLOW, RED, RED, GREEN},
                        new float[]{0f, 0.15f, 0.42f, 0.62f, 0.8f, 0.95f});
            }
            turn.setRotate(150f);
            turn.postTranslate(cx, cy);
            scale.setLocalMatrix(turn);
            rect.set(cx - r, cy - r, cx + r, cy + r);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeWidth(14f);
            paint.setShader(null);
            paint.setColor(dark ? 0x1FFFFFFF : 0x14000000);
            c.drawArc(rect, 150f, 240f, false, paint);
            // How far the needle is: it eases up and back down, slowly, over and over.
            float f = 0.5f - 0.5f * (float) Math.cos(t * 2 * Math.PI / 4.2);
            float at = 0.12f + 0.62f * f;
            paint.setShader(scale);
            paint.setColor(0xFF000000);
            c.drawArc(rect, 150f, 240f * at, false, paint);
            paint.setShader(null);
            // Ticks.
            paint.setStrokeWidth(2f);
            paint.setColor(dark ? 0x40FFFFFF : 0x33000000);
            for (int i = 0; i <= 8; i++) {
                double a = Math.toRadians(150 + 30 * i);
                float x1 = cx + (float) Math.cos(a) * (r - 22f), y1 = cy + (float) Math.sin(a) * (r - 22f);
                float x2 = cx + (float) Math.cos(a) * (r - 30f), y2 = cy + (float) Math.sin(a) * (r - 30f);
                c.drawLine(x1, y1, x2, y2, paint);
            }
            // The needle and its hub.
            double a = Math.toRadians(150 + 240 * at);
            paint.setStrokeWidth(5f);
            paint.setColor(ink);
            paint.setShadowLayer(8f, 0f, 3f, 0x59000000);
            c.drawLine(cx, cy, cx + (float) Math.cos(a) * (r - 34f), cy + (float) Math.sin(a) * (r - 34f), paint);
            paint.clearShadowLayer();
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(dark ? 0xFF2C2C2E : 0xFFFFFFFF);
            paint.setShadowLayer(10f, 0f, 3f, 0x59000000);
            c.drawCircle(cx, cy, 16f, paint);
            paint.clearShadowLayer();
            icon(c, "bolt", cx, cy, 18f, GREEN, 2.2f, 1f);
        }
    }
}
