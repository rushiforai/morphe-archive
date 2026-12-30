package app.southstar21.extension.shared.liquidglass;

/**
 * Two pieces of glass melting apart or into one, as one number: 0 one drop, 1 apart. While they
 * hold together it moves at a steady pace; at {@link #LET} they let go and it springs the rest.
 * And what a neck between them looks like on the way ({@link #thin}, {@link #neck}).
 */
public final class Melt {
    /** Where the pieces let go of each other. */
    public static final float LET = 0.8f;
    /** A neck thinner than this has parted: two stubs drawing back into their own pieces. */
    public static final float PARTED = 0.3f;

    public final Spring spring = new Spring(JellyFeel.Melting.STIFFNESS, JellyFeel.Melting.DAMPING, 0.001f);
    /** The most it moves in a second while joined. */
    private final float pace;

    public Melt() {
        this(JellyFeel.Melting.JOINED);
    }

    /** @param joined how long the pieces hold on to each other, seconds */
    public Melt(float joined) {
        pace = LET / joined;
    }

    public void step(float dt) {
        while (dt > 0f) {
            float h = Math.min(dt, 1f / 240f);
            spring.step(h);
            if (spring.value < LET) spring.velocity = clamp(spring.velocity, -pace, pace);
            dt -= h;
        }
    }

    public float value() {
        return spring.value;
    }

    /**
     * Follows a finger to {@code limit} instead of its own target: quickly, but never in a jump;
     * {@code hurry} for a page that's gone in a moment.
     */
    public void drag(float limit, float dt, boolean hurry) {
        drag(limit, dt, hurry ? 120f : 40f, Float.MAX_VALUE);
    }

    /** Follows {@code limit}, never faster than its own pace: something that slides by in no time still melts. */
    public void trail(float limit, float dt) {
        drag(limit, dt, 40f, pace * dt);
    }

    private void drag(float limit, float dt, float rate, float most) {
        float to = clamp(limit, 0f, 1f);
        spring.target = to;
        spring.velocity = 0f;
        spring.value += clamp((to - spring.value) * (1f - (float) Math.exp(-rate * dt)), -most, most);
        if (Math.abs(to - spring.value) < 0.002f) spring.value = to;
    }

    /** How thick the neck is on the way from joined (p 0) to apart (p 1): 1 thick, 0 none. */
    public static float thin(float p, float from) {
        return p < LET ? lerp(1f, PARTED, smooth((p - from) / (LET - from)))
                : PARTED * (1f - clamp((p - LET) / (0.985f - LET), 0f, 1f));
    }

    /** How much of its way a piece has made: {@code gone} of it once it lets go, the rest after. */
    public static float way(float p, float gone) {
        return p < LET ? gone * (float) Math.pow(Math.max(0f, p) / LET, 0.85)
                : p == 1f ? 1f : lerp(gone, 1f, (p - LET) / (1f - LET));
    }

    /**
     * Adds the neck between two pieces to {@code goo}: one shape while it holds, then two stubs.
     *
     * @param e1    the first piece's edge facing the other (the smaller coordinate), px
     * @param e2    the second piece's edge
     * @param mid   the neck's middle on the other axis
     * @param q     how thick: {@link #thin}
     * @param thick its height when thickest, px
     * @param min   its height when about to part
     * @param over  how far it reaches into each piece
     * @param reach how far it flows into them
     * @param bias  where it parts, from the first piece (0) to the second (1)
     * @param upright the pieces lie above each other rather than side by side
     */
    public static void neck(Goo goo, float e1, float e2, float mid, float q, float thick, float min, float over,
                            float reach, float bias, boolean upright, float fill) {
        if (!(q > 0.01f)) return;
        float k = reach * clamp(q / 0.16f, 0f, 1f);
        if (q >= PARTED) {
            float h = lerp(min, thick, (float) Math.pow(clamp((q - PARTED) / (1f - PARTED), 0f, 1f), 1.15));
            put(goo, e1 - over, Math.max(e1, e2) + over, mid, h, k, upright, fill);
            return;
        }
        float s = q / PARTED, gap = Math.max(0f, e2 - e1), h = min * lerp(0.75f, 1f, s);
        put(goo, e1 - over, e1 + gap * bias * s, mid, h, k, upright, fill);
        put(goo, e2 - gap * (1f - bias) * s, e2 + over, mid, h, k, upright, fill);
    }

    private static void put(Goo goo, float a, float b, float mid, float h, float k, boolean upright, float fill) {
        if (b - a < 2f || h < 1f) return;
        float c = (a + b) / 2f, along = (b - a) / 2f;
        if (upright) goo.add(mid, c, h / 2f, along, k, fill);
        else goo.add(c, mid, along, h / 2f, k, fill);
    }

    public static float clamp(float v, float min, float max) {
        return v < min ? min : v > max ? max : v;
    }

    public static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    /** 0 to 1 with soft ends. */
    public static float smooth(float t) {
        t = clamp(t, 0f, 1f);
        return t * t * (3f - 2f * t);
    }

    /** From 0 at {@code from} to 1 at {@code to}, straight. */
    public static float ramp(float v, float from, float to) {
        return clamp((v - from) / (to - from), 0f, 1f);
    }
}
