package app.southstar21.extension.instagram.mascot;

/**
 * Everything needed to draw the mascot for one frame. {@link Body} animates it,
 * {@link MascotArt} draws it. Plain fields, no allocation per frame.
 */
public final class Pose {
    // Who and what.
    public Mascot.Character character = Mascot.Character.MOCHI;
    /** Index into {@link Mascot#HUES}. */
    public int hue;
    public Mascot.Wear wear = Mascot.Wear.NOTHING;
    /** The secret form (gold sparkle and a crown, whatever it wears), for the rest of the day. */
    public boolean secret;

    // Face.
    public Mascot.Expression expression = Mascot.Expression.IDLE;
    /** Where the eyes look, -1..1 on each axis (0, 0 is straight ahead). */
    public float lookX, lookY;
    /** 0 eyes open, 1 shut. */
    public float blink;

    // Body.
    /** Scale around the feet: 1 is rest; x and y move opposite for squash and stretch. */
    public float scaleX = 1f, scaleY = 1f;
    /** Tilt in degrees around the feet (lean while running, head tilt while pondering). */
    public float rotation;
    /** 1 faces right, -1 faces left (mirrored). */
    public float facing = 1f;
    /** Legs or wobble while running: phase in turns, and how much 0..1. */
    public float runPhase, running;
    /** Vertical offset in px, up is negative (hops, breathing). Drawn, not a layout move. */
    public float lift;
    /** 0..1, for dimming in Reels and fading away. */
    public float alpha = 1f;

    // Extras around it.
    /** Sleep "z"s: -1 for none, else 0..1 looping phase. */
    public float zzz = -1f;
    /** Up to 3 floating hearts: -1 for none, else 0..1 progress (rising and fading). */
    public final float[] hearts = {-1f, -1f, -1f};
    /** A caught heart held in front of it: -1 none, else 0..1 (1 fully shown). */
    public float holding = -1f;
}
