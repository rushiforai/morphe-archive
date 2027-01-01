package app.template.extension.zalo.modernui;

/**
 * The springs of the reply card of {@link FloatingComposer}: it comes out of the pill on a neck, lets go with a
 * small overshoot and one highlight sweep, and its content fades in once the body is mostly open; closing, the
 * glass sinks back into the pill. Reversible at any moment, with value and velocity kept. No Android types.
 */
final class ReplyMotion {
    static final float NECK_STRENGTH = 28f;
    static final float SWEEP_S = 0.4f;

    private static final float STEP_S = 1f / 240f;
    private static final float OPEN_RATIO = 0.59f;
    private static final float KICK = 80f;

    final Spring rise = new Spring();
    final Spring wide = new Spring();
    /** The pill's give, in dp. */
    final Spring squash = new Spring();
    private final Spring content = new Spring();

    private boolean open;
    /** Seconds since the sweep began, negative when there is none. */
    private float sweep = -1f;
    private boolean revealed;
    private float lastGap = ComposerGeometry.gapAt(0f);

    boolean isOpen() {
        return open;
    }

    /** At rest at once. */
    void settle(boolean open) {
        this.open = open;
        float end = open ? 1f : 0f;
        rise.target = wide.target = content.target = end;
        rise.settle();
        wide.settle();
        content.settle();
        squash.settle();
        sweep = -1f;
        revealed = open;
        lastGap = ComposerGeometry.gapAt(end);
    }

    void setOpen(boolean open) {
        if (open == this.open) return;
        this.open = open;
        rise.target = wide.target = open ? 1f : 0f;
        revealed = open && rise.value > 0.82f;
        if (open) sweep = -1f;
    }

    boolean atRest() {
        float end = open ? 1f : 0f;
        return rise.atRest() && wide.atRest() && content.atRest() && content.target == end
            && Math.abs(squash.value) < 0.12f && Math.abs(squash.velocity) < 3f
            && (sweep < 0f || sweep >= SWEEP_S);
    }

    void step(float seconds) {
        for (float left = seconds; left > 1e-6f; left -= STEP_S) {
            float dt = Math.min(left, STEP_S);
            rise.step(dt, open ? 170f : 420f, open ? OPEN_RATIO : 1f);
            wide.step(dt, open ? 130f : 380f, open ? 0.75f : 1f);
            squash.step(dt, 600f, 0.35f);
            if (open && rise.value > 0.82f) revealed = true;
            content.target = open && revealed ? 1f : 0f;
            content.step(dt, open ? 408f : 900f, open ? 0.8f : 1f);
            float gap = ComposerGeometry.gapAt(rise.value);
            if (open && lastGap < 6.5f && gap >= 6.5f) squash.velocity += KICK; // The neck lets go.
            if (!open && lastGap >= -6f && gap < -6f) squash.velocity += KICK * 1.1f; // The pill takes the card back.
            if (open && sweep < 0f && gap > -10f) sweep = 0f;
            if (sweep >= 0f) sweep += dt;
            lastGap = gap;
            if (!open && rise.value < 0.012f && Math.abs(rise.velocity) < 0.4f) {
                rise.settle();
                wide.settle();
            }
        }
        if (atRest()) settle(open);
    }

    /** The opacity of Zalo's content; it hides at once on the way back. */
    float contentAlpha() {
        return open ? ComposerGeometry.clamp(content.value, 0f, 1f) : 0f;
    }

    /** How far the highlight sweep is, 0..1, or -1 without one. */
    float sweepProgress() {
        return !open || sweep < 0f || sweep >= SWEEP_S ? -1f : sweep / SWEEP_S;
    }

    /** 0..1: how hard things are moving, for a brighter rim. */
    float motion() {
        return ComposerGeometry.clamp(Math.abs(rise.velocity) / 3f + Math.abs(squash.velocity) / 90f, 0f, 1f);
    }
}
