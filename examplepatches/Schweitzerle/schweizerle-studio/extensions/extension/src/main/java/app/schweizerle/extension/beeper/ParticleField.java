package app.schweizerle.extension.beeper;

import java.util.Random;

/**
 * Things in the air between the glass and the list, in dp. Everything has a depth: what is near is
 * larger, moves faster and follows the scrolling list further. A finger pushes it aside.
 */
final class ParticleField {
    /** How something moves by itself and how willingly it returns after a push. */
    enum Air {
        STAR(0, 9, .5f, 2, 14, 5.4f), PETAL(17, 15, .9f, 13, 9, 3.6f), BUBBLE(-19, 6, 1.5f, 3, 12, 4.6f),
        SPARK(-27, 9, 1.9f, 6, 10, 3.4f), SNOW(15, 11, .6f, 9, 9, 3.8f), FIREFLY(0, 42, .33f, 1, 2.2f, 2.3f);

        final float fall, sway, rate, wind, spring, drag;

        Air(float fall, float sway, float rate, float wind, float spring, float drag) {
            this.fall = fall;
            this.sway = sway;
            this.rate = rate;
            this.wind = wind;
            this.spring = spring;
            this.drag = drag;
        }
    }

    static final class Speck {
        final float u, v, phase, speed, size, depth;
        final int variant;
        float x, y, dx, dy, vx, vy;

        Speck(Random r, int index) {
            u = r.nextFloat();
            v = r.nextFloat();
            phase = r.nextFloat() * 6.283f;
            speed = .62f + r.nextFloat() * .66f;
            size = .72f + r.nextFloat() * .56f;
            // Spread evenly, so that a thin field also has something near and something far.
            depth = (index * 7 % 17) / 16f;
            variant = index % Sprites.VARIANTS;
        }
    }

    private static final float MARGIN = 26f, REACH = 96f, LURE = 230f, TOP_SPEED = 520f, AREA = 2600f;

    final Speck[] points = new Speck[136];
    int count;
    private float time, shiftX, shiftY, glide, lureX, lureY, lure;
    private boolean held;

    ParticleField() {
        Random random = new Random(75013);
        for (int i = 0; i < points.length; i++) points[i] = new Speck(random, i);
    }

    void advance(float dt, float width, float height, float density, Air air) {
        dt = Math.min(.05f, Math.max(0, dt));
        time += dt;
        if (!held) {
            glide *= (float) Math.exp(-2.4f * dt);
            shiftY += glide * dt;
            lure *= (float) Math.exp(-1.6f * dt);
        }
        // Gusts: the air never moves evenly.
        float wind = air.wind * (time + 2.1f * (float) Math.sin(time * .31f) + 1.1f * (float) Math.sin(time * .83f + 1));
        count = Math.min(points.length, Math.round(width * height * density / AREA));
        float drag = (float) Math.exp(-air.drag * dt), wide = width + 2 * MARGIN, tall = height + 2 * MARGIN;
        for (int i = 0; i < count; i++) {
            Speck s = points[i];
            s.vx = (s.vx - air.spring * s.dx * dt) * drag;
            s.vy = (s.vy - air.spring * s.dy * dt) * drag;
            if (air == Air.FIREFLY && lure > .02f) attract(s, dt);
            s.dx += s.vx * dt;
            s.dy += s.vy * dt;
            float t = time * s.speed * air.rate * 2 + s.phase, pace = .55f + .8f * s.depth, follow = .10f + .38f * s.depth;
            float x = s.u * wide + wind * pace + shiftX * follow + air.sway * (float) (Math.sin(t) + .4 * Math.sin(t * 2.3 + s.phase));
            float y = s.v * tall + air.fall * time * s.speed * pace + shiftY * follow + .5f * air.sway * (float) Math.cos(t * .83f);
            s.x = wrap(x, wide) - MARGIN + s.dx;
            s.y = wrap(y, tall) - MARGIN + s.dy;
        }
    }

    private static float wrap(float value, float size) {
        return value - (float) Math.floor(value / size) * size;
    }

    /** Fireflies gather around a finger and circle it. */
    private void attract(Speck s, float dt) {
        float a = lureX - s.x, b = lureY - s.y, d = (float) Math.sqrt(a * a + b * b) + .01f;
        if (d > LURE) return;
        float pull = lure * (d < 30 ? (d - 30) * 14 : 330 * (1 - d / LURE)), turn = lure * 90 * (s.variant % 2 == 0 ? 1 : -1);
        s.vx += (a * pull - b * turn) / d * dt;
        s.vy += (b * pull + a * turn) / d * dt;
    }

    /** The finger moved by mx, my within some seconds. The list and the air follow it. */
    void drag(float x, float y, float mx, float my, float seconds, float force) {
        held = true;
        shiftX += .4f * mx;
        shiftY += my;
        if (seconds > .001f) glide += .5f * (Math.max(-2600, Math.min(2600, my / seconds)) - glide);
        lureX = x;
        lureY = y;
        lure = force;
        push(x, y, mx, my, force);
    }

    void touch(float x, float y, float force) {
        held = true;
        glide = 0;
        lureX = x;
        lureY = y;
        lure = force;
    }

    void release() {
        held = false;
    }

    /** True while something still moves because of a finger. */
    boolean isStirred() {
        return held || Math.abs(glide) > 6 || lure > .05f;
    }

    void push(float x, float y, float mx, float my, float force) {
        float distance = (float) Math.hypot(mx, my);
        if (force <= 0 || distance < .01f) return;
        // Test the entire swept segment, including quick flicks between two frames.
        for (int i = 0; i < count; i++) {
            Speck s = points[i];
            float a = s.x - x, b = s.y - y;
            float f = Math.max(0, Math.min(1, -(a * mx + b * my) / (distance * distance)));
            a += mx * f;
            b += my * f;
            float d = (float) Math.sqrt(a * a + b * b);
            if (d >= REACH) continue;
            float falloff = 1 - d / REACH;
            float impulse = force * falloff * falloff * Math.min(64, distance) * (7 + 6 * s.depth);
            float spin = i % 2 == 0 ? .4f : -.4f;
            float nx = d < 1 ? (i % 2 == 0 ? 1 : -1) : a / d;
            float ny = d < 1 ? 0 : b / d;
            s.vx += impulse * (nx - spin * ny + .24f * mx / distance);
            s.vy += impulse * (ny + spin * nx + .24f * my / distance);
            float limit = TOP_SPEED / Math.max(TOP_SPEED, (float) Math.hypot(s.vx, s.vy));
            s.vx *= limit;
            s.vy *= limit;
        }
    }

    float time() {
        return time;
    }
}
