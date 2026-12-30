package app.southstar21.extension.shared.liquidglass;

import static app.southstar21.extension.shared.liquidglass.Melt.clamp;

/**
 * What a tab bar's drop leaves behind when it moves to another tab: a piece of itself on the old
 * tab, tied to it by a neck, that then snaps over to it. On a far jump the piece stays where it is
 * and sinks into the bar, so nothing trails across it. Also the drop's own stretch with speed and
 * the bar's nudge as it lands. Places are px along the bar.
 */
public final class TabTrail {
    /** Jumps longer than this many tabs leave nothing trailing. */
    private static final float FAR = 1.5f;

    private final float dp;
    /** Where the piece left behind is. */
    private final Spring at;
    /** How much of it there is, 0..1. */
    private final Spring mass = new Spring(500f, 1f, 0.004f);
    /** The drop's stretch along the bar. */
    private final Spring stretch = new Spring(420f, JellyFeel.DAMPING, 0.001f);
    /** The bar's nudge, px. */
    private final Spring nudge;
    private boolean on, far, arrived = true;
    private float wait;

    /** @param dp px in a dp */
    public TabTrail(float dp) {
        this.dp = dp;
        at = new Spring(330f, 0.95f, 0.05f * dp);
        nudge = new Spring(320f, JellyFeel.DAMPING, 0.03f * dp);
    }

    /**
     * The drop sets off from {@code from} to {@code to}. Mid-move, the piece already left behind
     * stays the one that follows.
     *
     * @param hold whether the piece lingers on the old tab first (a tap), rather than follow at
     *             once (a drag)
     */
    public void start(float from, float to, float tab, boolean hold) {
        boolean alive = on && mass.value > 0.05f;
        if (!alive) {
            at.snap(from);
            mass.snap(Math.abs(to - from) > 12f * dp ? 1f : 0f);
        }
        wait = hold && !alive ? JellyFeel.Tabs.HOLD : 0f;
        far = Math.abs(to - at.value) > tab * FAR;
        arrived = false;
        on = true;
    }

    /** Nothing left behind, nothing moving. */
    public void reset() {
        on = far = false;
        arrived = true;
        mass.snap(0f);
        stretch.snap(0f);
        nudge.snap(0f);
    }

    /**
     * @param x        where the drop is, {@code velocity} how fast it goes, {@code target} where to
     * @param dragging a finger holds it: it can't land yet
     */
    public void step(float dt, float x, float velocity, float target, float tab, boolean dragging) {
        if (!on) return;
        stretch.target = JellyFeel.Tabs.STRETCH * Math.min(1f, Math.abs(velocity) / (1300f * dp));
        float away = Math.abs(x - at.value);
        if (far) {
            mass.target = 0f;
            mass.tune(170f, 1f);
            at.target = at.value;
            if (mass.value < 0.05f) {
                far = false;
                at.snap(x);
            }
        } else {
            wait = Math.max(0f, wait - dt);
            if (wait <= 0f) at.target = x;
            mass.target = away > 12f * dp ? 1f : 0f;
            mass.tune(500f, 1f);
            at.tune(away > tab * 1.05f ? 700f : 330f, 0.95f);
        }
        if (!arrived && !dragging && Math.abs(x - target) < tab * 0.2f && Math.abs(velocity) > 40f * dp) {
            arrived = true;
            // Set, not added: one landing right after another pushes no harder.
            nudge.velocity = Math.signum(velocity) * JellyFeel.Tabs.NUDGE * dp;
            stretch.velocity = Math.max(stretch.velocity - JellyFeel.Tabs.SQUASH, -2f * JellyFeel.Tabs.SQUASH);
        }
        at.step(dt);
        mass.step(dt);
        stretch.step(dt);
        nudge.step(dt);
        if (!dragging && wait <= 0f && mass.isAtRest() && mass.target == 0f && !far && stretch.isAtRest()
                && stretch.target < 0.002f && nudge.isAtRest() && Math.abs(x - target) < 0.5f * dp) {
            reset();
        }
    }

    public boolean moving() {
        return on;
    }

    /** Whether the piece has (nearly) come home, so the drop can settle. */
    public boolean home(float x) {
        return !on || far || mass.value < 0.04f || Math.abs(x - at.value) < 26f * dp;
    }

    /** The drop's width and height, times these: what gets longer gets flatter. */
    public float stretchX() {
        return 1f + stretch.value;
    }

    public float stretchY() {
        return (float) Math.pow(Math.max(0.2f, 1f + stretch.value), -0.8);
    }

    /** How far the landing pushes the bar along, px. */
    public float nudge() {
        return nudge.value;
    }

    /** How much of the piece there is, 0..1. */
    public float mass() {
        return on ? clamp(mass.value, 0f, 1f) : 0f;
    }

    /**
     * Fills {@code goo} with the drop, the piece left behind and the neck between them. False, and
     * nothing filled, when there's only the drop: drawn as it always is.
     */
    public boolean shapes(Goo goo, float x, float cy, float width, float height, float tab) {
        return shapes(goo, 0f, cy, x, width, height, tab);
    }

    /** The same, drawn {@code origin} px to the right. */
    public boolean shapes(Goo goo, float origin, float cy, float x, float width, float height, float tab) {
        float m = mass();
        goo.clear();
        float away = Math.abs(x - at.value);
        // A speck smaller than this is nothing to see, and nothing the outline could follow.
        if (m < 0.12f || away < 8f * dp && m < 0.3f) return false;
        float dir = x < at.value ? -1f : 1f;
        float w = Math.max(tab * 0.6f * m, 4f * dp), h = 46f * dp * m;
        // Leaning back as it is pulled, so its far end stays put a moment longer.
        float left = at.value - dir * 14f * dp * m * clamp(away / (40f * dp), 0f, 1f);
        goo.add(origin + x, cy, width / 2f, height / 2f, 0f, 0f);
        goo.add(origin + left, cy, w / 2f, h / 2f, 16f * dp * clamp(away / (30f * dp), 0f, 1f) * clamp(m * 3f, 0f, 1f), 0f);
        float reach = tab * 1.12f;
        float q = away > reach ? Melt.PARTED * (1f - clamp((away - reach) / (tab * 0.35f), 0f, 1f))
                : clamp(1f - 0.62f * away / tab, 0.34f, 1f);
        float a = left + dir * w / 2f, b = x - dir * width / 2f;
        Melt.neck(goo, origin + Math.min(a, b), origin + Math.max(a, b), cy, q * clamp(m * 3f, 0f, 1f), height * 0.8f, 15f * dp,
                14f * dp, 17f * dp, 0.56f, false, 0f);
        return true;
    }
}
