package app.southstar21.extension.instagram.mascot;

/**
 * Where the overlay's mascot is and how it gets somewhere: slides, hops, springs, drags,
 * throws and skids. Positions are its feet in window px. Plain math, stepped once per frame
 * by {@link MascotOverlay} with the frame's time step; nothing is allocated.
 */
final class MascotMotion {
    /** Standing still: nothing to step. */
    static final int REST = 0;
    /** Eased from where it was to the target (walks, rides back home, reduced motion moves). */
    static final int SLIDE = 1;
    /** Anticipation, then a parabola to the target. */
    static final int HOP = 2;
    /** A damped spring to the target (bubble snaps, gentle drifts). */
    static final int SPRING = 3;
    /** Following the finger with a slight lag. */
    static final int DRAG = 4;
    /** Flying: gravity, bounces off the walls, lands on the floor. */
    static final int THROW = 5;
    /** Sliding along the floor, slowing down. */
    static final int SKID = 6;

    // What happened during a step, as flags.
    static final int MOVED = 1;
    static final int TOOK_OFF = 2;
    static final int BOUNCED = 4;
    static final int LANDED = 8;
    static final int ARRIVED = 16;

    float x, y;
    float vx, vy;
    float targetX, targetY;
    int mode = REST;
    /** How hard the last bounce or landing was, 0..1. */
    float impact;

    // Limits for throws and skids (feet positions).
    float minX, maxX, minY, floorY;

    private final float density;
    private float fromX, fromY, arc;
    private float elapsed, anticipation, duration;
    private boolean flying, linear;
    private float stiffness, damping;

    MascotMotion(float density) {
        this.density = density;
    }

    /** Puts it somewhere at once and stops whatever it was doing. */
    void jumpTo(float x, float y) {
        this.x = x;
        this.y = y;
        vx = vy = 0;
        mode = REST;
    }

    void stop() {
        vx = vy = 0;
        mode = REST;
    }

    /** Eases to ({@code tx}, {@code ty}) over {@code seconds}. The target may move on the way. */
    void slideTo(float tx, float ty, float seconds) {
        fromX = x;
        fromY = y;
        targetX = tx;
        targetY = ty;
        elapsed = 0;
        duration = Math.max(0.05f, seconds);
        linear = false;
        mode = SLIDE;
    }

    /** Like {@link #slideTo} at an even pace, with only the first and last steps eased: a walk. */
    void walkTo(float tx, float ty, float seconds) {
        slideTo(tx, ty, seconds);
        linear = true;
    }

    /** A hop: crouches for {@code crouch} s, then flies for {@code seconds} along an arc {@code height} px high. */
    void hopTo(float tx, float ty, float crouch, float seconds, float height) {
        fromX = x;
        fromY = y;
        targetX = tx;
        targetY = ty;
        elapsed = 0;
        anticipation = crouch;
        duration = Math.max(0.05f, seconds);
        arc = height;
        flying = false;
        mode = HOP;
    }

    /** A spring to the target; {@code ratio} below 1 overshoots a little. */
    void springTo(float tx, float ty, float stiffness, float ratio) {
        targetX = tx;
        targetY = ty;
        this.stiffness = stiffness;
        damping = 2f * ratio * (float) Math.sqrt(stiffness);
        if (mode != SPRING && mode != THROW && mode != DRAG) vx = vy = 0;
        mode = SPRING;
    }

    /** Follows a finger at ({@code tx}, {@code ty}). */
    void drag(float tx, float ty) {
        if (mode != DRAG) vx = vy = 0;
        targetX = tx;
        targetY = ty;
        mode = DRAG;
    }

    /** Thrown with a velocity in px/s, inside the limits. */
    void throwWith(float vx, float vy) {
        float max = 4500 * density;
        this.vx = clamp(vx, -max, max);
        this.vy = clamp(vy, -max, max);
        elapsed = 0;
        mode = THROW;
    }

    /** Skids along {@code floorY} from a speed in px/s, inside minX..maxX. Set the limits first. */
    void skid(float vx) {
        this.vx = vx;
        vy = 0;
        mode = SKID;
    }

    /** Moves the target of a slide, hop or spring (the bar moved under it). */
    void retarget(float tx, float ty) {
        targetX = tx;
        targetY = ty;
    }

    /** A drag that has caught up with the finger needs no frames until it moves again. */
    boolean settled() {
        switch (mode) {
            case REST:
                return true;
            case DRAG:
                return Math.abs(targetX - x) < 0.3f && Math.abs(targetY - y) < 0.3f;
            default:
                return false;
        }
    }

    /** Advances by {@code dt} seconds; returns what happened as flags. */
    int step(float dt) {
        float px = x, py = y;
        int events = 0;
        switch (mode) {
            case SLIDE: {
                elapsed += dt;
                float p = Math.min(1f, elapsed / duration);
                float e = linear ? walkEase(p, duration) : p * p * (3f - 2f * p);
                x = fromX + (targetX - fromX) * e;
                y = fromY + (targetY - fromY) * e;
                if (p >= 1f) {
                    x = targetX;
                    y = targetY;
                    mode = REST;
                    events |= ARRIVED;
                }
                break;
            }
            case HOP: {
                elapsed += dt;
                if (elapsed < anticipation) break;
                if (!flying) {
                    flying = true;
                    events |= TOOK_OFF;
                }
                float p = Math.min(1f, (elapsed - anticipation) / duration);
                // Mostly even across, a touch of ease so the take-off and landing read.
                float across = 0.15f * (p * p * (3f - 2f * p)) + 0.85f * p;
                x = fromX + (targetX - fromX) * across;
                y = fromY + (targetY - fromY) * p - arc * 4f * p * (1f - p);
                if (p >= 1f) {
                    x = targetX;
                    y = targetY;
                    mode = REST;
                    impact = 0.6f;
                    events |= LANDED | ARRIVED;
                }
                break;
            }
            case SPRING: {
                // Small steps keep a stiff spring stable on a slow frame.
                int steps = Math.max(1, Math.min(4, (int) Math.ceil(dt / 0.008f)));
                float h = dt / steps;
                for (int i = 0; i < steps; i++) {
                    vx += (stiffness * (targetX - x) - damping * vx) * h;
                    vy += (stiffness * (targetY - y) - damping * vy) * h;
                    x += vx * h;
                    y += vy * h;
                }
                float still = 12 * density;
                if (Math.abs(targetX - x) < 0.5f && Math.abs(targetY - y) < 0.5f
                        && Math.abs(vx) < still && Math.abs(vy) < still) {
                    x = targetX;
                    y = targetY;
                    vx = vy = 0;
                    mode = REST;
                    events |= ARRIVED;
                }
                break;
            }
            case DRAG: {
                float k = 1f - (float) Math.exp(-dt * 20f);
                x += (targetX - x) * k;
                y += (targetY - y) * k;
                break;
            }
            case THROW:
                events |= stepThrow(dt);
                break;
            case SKID: {
                // On the floor the whole way, also while the bar under it moves.
                y = floorY;
                x += vx * dt;
                vx *= (float) Math.exp(-dt * 5f);
                if (x < minX || x > maxX) {
                    x = clamp(x, minX, maxX);
                    vx = 0;
                }
                if (Math.abs(vx) < 40 * density) {
                    vx = 0;
                    mode = REST;
                    events |= ARRIVED;
                }
                break;
            }
            default:
                break;
        }
        if (x != px || y != py) events |= MOVED;
        return events;
    }

    private int stepThrow(float dt) {
        int events = 0;
        elapsed += dt;
        float gravity = 2600 * density;
        vy += gravity * dt;
        vx *= 1f - Math.min(0.5f, 0.35f * dt);
        x += vx * dt;
        y += vy * dt;
        float full = 2400 * density;
        if (x < minX || x > maxX) {
            x = clamp(x, minX, maxX);
            impact = Math.min(1f, Math.abs(vx) / full);
            vx = -vx * 0.6f;
            if (impact > 0.05f) events |= BOUNCED;
        }
        if (y < minY) {
            y = minY;
            impact = Math.min(1f, Math.abs(vy) / full);
            vy = Math.abs(vy) * 0.5f;
            if (impact > 0.05f) events |= BOUNCED;
        }
        if (y >= floorY) {
            y = floorY;
            impact = Math.min(1f, Math.abs(vy) / full);
            if (vy > 420 * density && elapsed < 5f) {
                vy = -vy * 0.38f;
                vx *= 0.8f;
                events |= BOUNCED;
            } else {
                vx = vy = 0;
                mode = REST;
                events |= LANDED | ARRIVED;
            }
        }
        return events;
    }

    /** Even speed, easing in and out over about a sixth of a second at each end. */
    private static float walkEase(float p, float seconds) {
        float edge = Math.min(0.4f, 0.16f / seconds);
        if (p < edge) return p * p / (2f * edge * (1f - edge));
        if (p > 1f - edge) {
            float q = 1f - p;
            return 1f - q * q / (2f * edge * (1f - edge));
        }
        return (p - edge / 2f) / (1f - edge);
    }

    static float clamp(float v, float lo, float hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }
}
