package app.ayham.extension.music.automix;

/**
 * YT's volume on the next song's player, as the incoming deck should follow it. When YT moves on it
 * starts that player from silence and ramps it up (its own short crossfade, ~0.5 s). The deck is
 * already playing that song by then, so following the ramp dropped it to silence and back (phone,
 * 2026-11-19, every mix). The deck follows YT's volume only once the ramp is over: steady for
 * {@link #STEADY_MS} above silence, or {@link #MAX_MS} after the player came.
 *
 * <p>"Silence" is {@link #SILENT} of the outgoing song's YT level, not a fixed 0.05: with YT's player
 * at a low level (3 %) a fixed one held the deck at its old level for the whole {@link #MAX_MS}
 * (versions.md level-match rule 4: no floor of our own).
 */
final class YtFadeIn {
    static final long STEADY_MS = 200, MAX_MS = 3000;
    static final float SILENT = 0.05f;

    private long firstAt = Long.MIN_VALUE, changedAt;
    private float last = Float.NaN;
    private boolean over;

    /** YT's volume [v] at [now]: the level to follow, or NaN while YT's ramp runs. */
    float follow(long now, float v) {
        return follow(now, v, 1f);
    }

    /**
     * As {@link #follow(long, float)}, with silence counted against [ref], the outgoing song's YT level
     * (1 when unknown, 0 or not finite).
     */
    float follow(long now, float v, float ref) {
        if (firstAt == Long.MIN_VALUE) firstAt = now;
        if (v != last) {
            last = v;
            changedAt = now;
        }
        if (!over && ((v > silence(ref) && now - changedAt >= STEADY_MS) || now - firstAt >= MAX_MS)) over = true;
        return over ? v : Float.NaN;
    }

    /** The level under which YT's player counts as silent: {@link #SILENT} of [ref], ref held to (0, 1]. */
    static float silence(float ref) {
        float r = Float.isFinite(ref) && ref > 0 ? Math.min(1f, ref) : 1f;
        return SILENT * r;
    }
}
