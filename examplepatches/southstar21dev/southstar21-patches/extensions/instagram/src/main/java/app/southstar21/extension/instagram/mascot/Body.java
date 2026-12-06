package app.southstar21.extension.instagram.mascot;

import android.os.SystemClock;

import java.util.Random;

/**
 * The mascot's life: breathing, blinking, glancing around, expressions that wear off,
 * springs for squash and stretch, and the short acts (pet, startle, yawn, catch a heart,
 * nap). It only animates the {@link #pose}; where the mascot is on screen is the
 * overlay's business.
 * <p>
 * Driven by {@link #step(long)} from whoever draws it. Once it's asleep and settled,
 * {@link #needsFrames()} is false and nothing new is drawn until something wakes it.
 * <p>
 * Frames and idle cost: while something moves (a squash, a hop, a blink, a glance, running,
 * hearts, a fade, a flip) it wants every frame, and {@link #nextFrameDelayMs(long)} is 0. While
 * it only breathes, it doesn't: a breath is slow (3.4 s) and small, so its outline moves well
 * under a pixel in {@link #IDLE_FRAME_MS}, and it asks for a frame that often instead, never
 * later than its next planned blink or glance. With reduced motion it doesn't breathe or hover
 * at all and only wants a frame for the next blink or glance. Asleep, the z's loop
 * {@link #ZZZ_LOOPS} times and then stay where they are, and it wants no frames at all.
 * Bitsy's breathing is a one-step pixel bob, so most of its idle frames come out identical and
 * {@link MascotView} doesn't redraw them.
 * <p>
 * Acts take their time from {@link SystemClock#uptimeMillis()}, the same clock as
 * {@link #step(long)}. After poking it from outside, ask the view for frames
 * ({@link MascotView#wakeFrames()}).
 * <p>
 * CONTRACT (owned by the art and body work): every public method below must keep this
 * signature; the overlay, the studio and the sheets call them.
 */
public final class Body {
    public final Pose pose = new Pose();

    /** How often to draw while it only breathes, ms. */
    public static final long IDLE_FRAME_MS = 100;
    /** How many times the z's drift up before they hold still. */
    public static final int ZZZ_LOOPS = 3;

    private static final float BREATH_S = 3.4f;
    private static final long ZZZ_MS = 2600;
    /** Where the z's rest once they stop: three of them on the way up. */
    private static final float ZZZ_REST = 0.25f;
    private static final long BLINK_MS = 150;
    private static final long HEART_MS = 1300;
    private static final long HOLD_IN_MS = 220, HOLD_MS = 1000, HOLD_OUT_MS = 300;
    private static final long GIGGLE_MS = 450;
    private static final long YAWN_MS = 1500;
    /** Gravity for hops, body sizes per second squared. */
    private static final float GRAVITY = 9f;
    private static final float SQUASH_MAX = 0.2f, STRETCH_MAX = 0.14f;

    private final Random random = new Random();

    // Settings.
    private float bounce = 0.5f, chattiness = 0.3f, size = 100f;
    private boolean reduced;

    // Clock.
    private long now = -1;
    /** Something changed from outside since the last step: draw at least once more. */
    private boolean changed = true;
    /** The last step found something moving. */
    private boolean moving = true;

    // Springs and easing.
    private float breathPhase;
    /** Squash and stretch: positive is taller and thinner, negative flatter and wider. */
    private float squash, squashV;
    private float rot, rotV;
    /** Hop height in body sizes, up is negative. */
    private float jump, jumpV;
    private boolean airborne;
    private float facing = 1f, facingTarget = 1f;
    private float alpha = 1f, alphaTarget = 1f;
    private float lookX, lookY, targetX = Float.NaN, targetY = Float.NaN;

    // Its own life.
    private long nextBlink, blinkStart = -1;
    private long nextGlance, glanceUntil;
    private float glanceX, glanceY;
    private boolean glanceBack;
    private long nextFidget;

    // Faces and acts.
    private Mascot.Expression timed;
    private long timedUntil;
    private boolean pondering;
    private boolean asleep;
    /** 0 awake, 1 settled into its sleeping shape. */
    private float sleepAmount;
    private long zzzStart = -1;
    private long wakeLookUntil;
    private long yawnStart = -1, giggleStart = -1, holdStart = -1;
    private final long[] heartStart = {-1, -1, -1};
    private int petStreak;
    private long lastPet;

    // Running.
    private float runTarget, running, runPhase;
    private int runDir = 1;

    public Body() {
    }

    // region Settings

    /** Who it is and what it wears. Takes effect on the next frame. */
    public void setLook(Mascot.Character character, int hue, Mascot.Wear wear, boolean secret) {
        pose.character = character == null ? Mascot.Character.MOCHI : character;
        pose.hue = hue;
        pose.wear = wear == null ? Mascot.Wear.NOTHING : wear;
        pose.secret = secret;
        changed = true;
    }

    /** 0..1 from the Bounce setting: how springy squashes, hops and landings are. */
    public void setBounce(float bounce) {
        this.bounce = clamp01(bounce);
    }

    /** 0..1 from the Chattiness setting: how often it glances around and fidgets on its own. */
    public void setChattiness(float chattiness) {
        this.chattiness = clamp01(chattiness);
        long t = clock();
        nextGlance = t + glanceGap();
        nextFidget = t + fidgetGap();
    }

    /** Body width in px, for hops and hovering (the pose's lift is in px). */
    public void setSize(float px) {
        if (px > 0 && px != size) {
            size = px;
            changed = true;
        }
    }

    /**
     * Reduced motion (the system's animation scale is off): no breathing or hovering, no
     * springs, hops or rising hearts; changes of shape, look and fade happen at once.
     */
    public void setReducedMotion(boolean reduced) {
        if (this.reduced == reduced) return;
        this.reduced = reduced;
        changed = true;
    }

    // endregion

    // region Frames

    /**
     * Advances to {@code nowMs} (SystemClock.uptimeMillis()).
     * @return whether anything is still moving, i.e. whether to draw another frame
     */
    public boolean step(long nowMs) {
        if (now < 0) {
            now = nowMs;
            nextBlink = nowMs + blinkGap();
            nextGlance = nowMs + glanceGap();
            nextFidget = nowMs + fidgetGap();
        }
        // A long gap (frames were paused) must not make it jump.
        float elapsed = Math.max(0, (nowMs - now) / 1000f);
        float dt = Math.min(0.05f, elapsed);
        // Breathing only moves on idle ticks, IDLE_FRAME_MS apart: a 50 ms cap would halve its pace.
        float breathDt = Math.min(0.25f, elapsed);
        now = nowMs;
        boolean busy = changed;
        changed = false;

        // Falling asleep and waking.
        if (asleep && sleepAmount < 1) {
            sleepAmount = reduced ? 1 : Math.min(1, sleepAmount + dt / 0.9f);
            busy = true;
        } else if (!asleep && sleepAmount > 0) {
            sleepAmount = reduced ? 0 : Math.max(0, sleepAmount - dt / 0.25f);
            busy = true;
        }
        if (!asleep && !reduced) breathPhase = (breathPhase + breathDt / BREATH_S) % 1f;

        // Running.
        if (Math.abs(running - runTarget) > 0.005f && !reduced) {
            running += (runTarget - running) * approach(dt, 0.15f);
            busy = true;
        } else {
            running = runTarget;
        }
        if (running > 0 && !reduced) {
            runPhase = (runPhase + dt * (1.6f + 3.4f * running)) % 1f;
            busy = true;
        }

        // Turning around: a quick flip through 0.
        if (facing != facingTarget) {
            float d = dt * 12.5f;
            facing = reduced || Math.abs(facingTarget - facing) <= d ? facingTarget
                    : facing + Math.signum(facingTarget - facing) * d;
            busy = true;
        }

        if (alpha != alphaTarget) {
            alpha += (alphaTarget - alpha) * (reduced ? 1 : approach(dt, 0.18f));
            if (Math.abs(alphaTarget - alpha) < 0.004f) alpha = alphaTarget;
            busy = true;
        }

        boolean free = !asleep && !pondering && Float.isNaN(targetX) && nowMs >= wakeLookUntil;

        // Blinks, now and then two in a row.
        if (!asleep && nowMs >= nextBlink) {
            blinkStart = nowMs;
            nextBlink = nowMs + (random.nextFloat() < 0.2f ? 230 : blinkGap());
        }
        float blink = 0;
        if (blinkStart >= 0) {
            long t = nowMs - blinkStart;
            if (t < BLINK_MS) {
                blink = t < 60 ? t / 60f : 1 - (t - 60) / 90f;
                busy = true;
            } else {
                blinkStart = -1;
            }
        }

        // Glancing around on its own, sometimes one way and then the other.
        if (free && nowMs >= nextGlance) {
            if (glanceBack) {
                glanceX = -glanceX;
                glanceY = random.nextFloat() * 0.4f - 0.2f;
                glanceBack = false;
            } else {
                glanceX = (random.nextFloat() * 0.6f + 0.4f) * (random.nextBoolean() ? 1 : -1);
                glanceY = random.nextFloat() * 1.0f - 0.65f;
                glanceBack = random.nextFloat() < 0.4f;
            }
            glanceUntil = nowMs + 600 + random.nextInt(800);
            nextGlance = glanceBack ? glanceUntil + 120 : glanceUntil + glanceGap();
        }

        // A fidget now and then: a little hop, a wiggle, a happy squint or a stretch.
        if (free && nowMs >= nextFidget) {
            nextFidget = nowMs + fidgetGap();
            if (chattiness > 0.02f && timed == null && running == 0) fidget(nowMs);
        }

        // Where the eyes go.
        float wantX, wantY;
        if (asleep) {
            wantX = 0;
            wantY = 0;
        } else if (nowMs < wakeLookUntil) {
            wantX = 0;
            wantY = -0.8f;
        } else if (pondering) {
            wantX = 0.25f;
            wantY = -0.9f;
        } else if (!Float.isNaN(targetX)) {
            wantX = targetX;
            wantY = targetY;
        } else if (nowMs < glanceUntil) {
            wantX = glanceX;
            wantY = glanceY;
        } else {
            wantX = 0;
            wantY = 0;
        }
        if (Math.abs(wantX - lookX) > 0.01f || Math.abs(wantY - lookY) > 0.01f) {
            float f = reduced ? 1 : approach(dt, 0.07f);
            lookX += (wantX - lookX) * f;
            lookY += (wantY - lookY) * f;
            busy = true;
        } else {
            lookX = wantX;
            lookY = wantY;
        }

        // Springs: squash and stretch back to rest, the tilt towards its lean.
        float omega = 22f, zeta = 1f - 0.8f * bounce;
        if (squash != 0 || squashV != 0) {
            for (float left = dt; left > 0; left -= 0.004f) {
                float h = Math.min(0.004f, left);
                squashV += (-omega * omega * squash - 2 * zeta * omega * squashV) * h;
                squash += squashV * h;
            }
            if (Math.abs(squash) < 0.002f && Math.abs(squashV) < 0.02f) {
                squash = 0;
                squashV = 0;
            }
            busy = true;
        }
        int side = facingTarget < 0 ? -1 : 1;
        float rotTarget = runDir * 10f * running + (pondering && !asleep ? -9f * side : 0);
        if (rot != rotTarget || rotV != 0) {
            if (reduced) {
                rot = rotTarget;
                rotV = 0;
            } else {
                float w = 16f, z = 1f - 0.65f * bounce;
                for (float left = dt; left > 0; left -= 0.004f) {
                    float h = Math.min(0.004f, left);
                    rotV += (-w * w * (rot - rotTarget) - 2 * z * w * rotV) * h;
                    rot += rotV * h;
                }
                if (Math.abs(rot - rotTarget) < 0.05f && Math.abs(rotV) < 0.5f) {
                    rot = rotTarget;
                    rotV = 0;
                }
            }
            busy = true;
        }

        // Hops: up, then down onto a squash.
        if (airborne) {
            jumpV += GRAVITY * dt;
            jump += jumpV * dt;
            // Only on the way down: a step with no time passed (dt 0) must not land it before it leaves.
            if (jump >= 0 && jumpV > 0) {
                float impact = jumpV / (float) Math.sqrt(2 * GRAVITY * 0.2f);
                jump = 0;
                jumpV = 0;
                airborne = false;
                squash(Math.min(1f, impact) * 0.7f);
            }
            busy = true;
        }

        // Short acts that run on their own clocks.
        float wiggle = 0;
        if (giggleStart >= 0) {
            long t = nowMs - giggleStart;
            if (t < GIGGLE_MS && !reduced) {
                float f = t / (float) GIGGLE_MS;
                wiggle = (float) Math.sin(f * 3 * Math.PI * 2) * 6 * (1 - f);
                busy = true;
            } else {
                giggleStart = -1;
            }
        }
        float yawn = 0;
        if (yawnStart >= 0) {
            long t = nowMs - yawnStart;
            if (t < YAWN_MS) {
                if (!reduced) yawn = (float) Math.sin(Math.PI * t / YAWN_MS);
                busy = true;
            } else {
                yawnStart = -1;
            }
        }
        for (int i = 0; i < 3; i++) {
            float progress = -1;
            if (heartStart[i] >= 0) {
                long t = nowMs - heartStart[i];
                if (t < HEART_MS) {
                    progress = t / (float) HEART_MS;
                    busy = true;
                } else {
                    heartStart[i] = -1;
                }
            }
            pose.hearts[i] = progress;
        }
        float holding = -1;
        if (holdStart >= 0) {
            long t = nowMs - holdStart;
            if (t < HOLD_IN_MS) holding = reduced ? 1 : t / (float) HOLD_IN_MS;
            else if (t < HOLD_IN_MS + HOLD_MS) holding = 1;
            else if (t < HOLD_IN_MS + HOLD_MS + HOLD_OUT_MS) holding = reduced ? 1 : 1 - (t - HOLD_IN_MS - HOLD_MS) / (float) HOLD_OUT_MS;
            else holdStart = -1;
            // Holding still only needs frames while it pops in and out.
            if (holdStart >= 0 && (holding < 1 || t >= HOLD_IN_MS + HOLD_MS)) busy = true;
        }

        // The z's: a few loops once it has settled, then they hold still.
        float zzz = -1;
        if (asleep && sleepAmount >= 1) {
            if (zzzStart < 0) zzzStart = nowMs;
            long t = nowMs - zzzStart;
            long total = ZZZ_LOOPS * ZZZ_MS + (long) (ZZZ_REST * ZZZ_MS);
            if (reduced || t >= total) {
                zzz = ZZZ_REST;
            } else {
                zzz = (t % ZZZ_MS) / (float) ZZZ_MS;
                busy = true;
            }
        }

        // Its face.
        Mascot.Expression expression;
        if (timed != null && nowMs < timedUntil) {
            expression = timed;
        } else {
            timed = null;
            expression = asleep ? Mascot.Expression.ASLEEP
                    : pondering ? Mascot.Expression.PONDER : Mascot.Expression.IDLE;
        }

        // Its shape: sleeping shape, breathing, springs and the yawn's stretch.
        float sx = 1, sy = 1;
        float a = sleepAmount * sleepAmount * (3 - 2 * sleepAmount);
        switch (pose.character) {
            case MOCHI:
                // Melts flat.
                sx *= 1 + 0.18f * a;
                sy *= 1 - 0.26f * a;
                break;
            case BOO:
                sx *= 1 + 0.03f * a;
                sy *= 1 - 0.05f * a;
                break;
            default:
                // Curls up.
                sx *= 1 + 0.06f * a;
                sy *= 1 - 0.1f * a;
                break;
        }
        float breath = reduced ? 0 : (1 - (float) Math.cos(breathPhase * Math.PI * 2)) / 2 * (1 - a);
        float lift = jump;
        if (pose.character == Mascot.Character.BOO) {
            // Boo floats instead of breathing, a little lower while it sleeps.
            lift -= 0.08f - 0.05f * a + 0.035f * breath;
        } else {
            sx *= 1 + 0.035f * breath;
            sy *= 1 - 0.035f * breath;
        }
        sy *= 1 + squash;
        sx *= 1 - 0.8f * squash;
        sy *= 1 + 0.07f * yawn;
        sx *= 1 - 0.035f * yawn;

        Pose p = pose;
        p.expression = expression;
        p.lookX = lookX;
        p.lookY = lookY;
        p.blink = blink;
        p.scaleX = sx;
        p.scaleY = sy;
        p.rotation = rot + wiggle;
        p.facing = facing;
        p.lift = lift * size;
        p.running = running;
        p.runPhase = runPhase;
        p.alpha = alpha;
        p.zzz = zzz;
        p.holding = holding;
        if (p.character == Mascot.Character.BITSY) {
            // Crisp steps: half a grid square for shape and height, a few degrees for tilts.
            float q = 1 / 18f;
            p.scaleX = Math.round(p.scaleX / q) * q;
            p.scaleY = Math.round(p.scaleY / q) * q;
            float cell = size / 16;
            p.lift = Math.round(p.lift / cell) * cell;
            p.rotation = Math.round(p.rotation / 3) * 3;
            p.lookX = Math.round(p.lookX * 2) / 2f;
            p.lookY = Math.round(p.lookY * 2) / 2f;
        }

        moving = busy;
        return needsFrames();
    }

    /** Whether another frame is needed (false once asleep and settled, or faded out and settled). */
    public boolean needsFrames() {
        if (changed || moving) return true;
        // Faded out all the way: nothing to show until it's poked again.
        if (alpha == 0 && alphaTarget == 0) return false;
        // Asleep, a face shown from outside still has to wear off.
        return !asleep || timed != null;
    }

    /**
     * How long to wait before the next {@link #step(long)}, ms: 0 for the next frame while
     * something moves, else up to {@link #IDLE_FRAME_MS} while it breathes, or until its next
     * blink or glance (see the class doc). Only meaningful while {@link #needsFrames()}.
     */
    public long nextFrameDelayMs(long nowMs) {
        if (changed || moving) return 0;
        if (asleep) return timed != null ? Math.max(0, timedUntil - nowMs) : 0;
        long next = Math.min(nextBlink, timed != null ? timedUntil : Long.MAX_VALUE);
        if (wakeLookUntil > nowMs) next = Math.min(next, wakeLookUntil);
        else if (!pondering && Float.isNaN(targetX)) next = Math.min(next, Math.min(nextGlance, nextFidget));
        if (glanceUntil > nowMs) next = Math.min(next, glanceUntil);
        if (holdStart >= 0) next = Math.min(next, holdStart + HOLD_IN_MS + HOLD_MS);
        long wait = Math.max(0, next - nowMs);
        return reduced ? wait : Math.min(wait, IDLE_FRAME_MS);
    }

    // endregion

    // region Looking and faces

    /** Looks towards a point given relative to itself, -1..1 per axis; NaN lets it look around on its own. */
    public void lookAt(float x, float y) {
        if (Float.isNaN(x) || Float.isNaN(y)) {
            if (!Float.isNaN(targetX)) nextGlance = clock() + glanceGap();
            targetX = Float.NaN;
            targetY = Float.NaN;
        } else {
            targetX = clamp(x, -1, 1);
            targetY = clamp(y, -1, 1);
        }
        if (!asleep) changed = true;
    }

    /** Shows {@code expression} for {@code forMs}, then goes back to idle. */
    public void express(Mascot.Expression expression, long forMs) {
        timed = expression;
        timedUntil = clock() + Math.max(0, forMs);
        changed = true;
    }

    // endregion

    // region Acts

    /** Tapped: squish and giggle; several in a row send hearts up. */
    public void pet() {
        long t = clock();
        if (asleep) {
            wake();
            return;
        }
        petStreak = t - lastPet < 650 ? petStreak + 1 : 1;
        lastPet = t;
        squash(pose.character == Mascot.Character.MOCHI ? 1f : 0.7f);
        giggleStart = t;
        express(Mascot.Expression.HAPPY, 700);
        if (petStreak >= 3) addHeart(t);
        changed = true;
    }

    /** Taps in the current run of quick pets (each within 650 ms of the last), e.g. to unlock the secret form. */
    public int petStreak() {
        return clock() - lastPet < 650 ? petStreak : 0;
    }

    /** Heart eyes and a squish; {@code holding} shows a caught heart for a moment. */
    public void love(boolean holding) {
        if (asleep) wake();
        express(Mascot.Expression.LOVE, 1400);
        squash(0.6f);
        if (holding) holdStart = clock();
        changed = true;
    }

    /** A little jump of surprise (a fling, a sudden wake). */
    public void startle() {
        if (asleep) {
            wake();
            return;
        }
        express(Mascot.Expression.SURPRISED, 600);
        hop(0.14f);
    }

    /** One yawn, then back to idle. */
    public void yawn() {
        if (asleep) return;
        yawnStart = clock();
        express(Mascot.Expression.YAWN, YAWN_MS);
    }

    /** Head tilt while something loads, until {@code false}. */
    public void ponder(boolean pondering) {
        if (this.pondering == pondering) return;
        this.pondering = pondering;
        // Perks up when the wait is over.
        if (!pondering && !asleep) stretch(0.5f);
        changed = true;
    }

    /** Curls up and sleeps (z's), until {@link #wake()}. */
    public void sleep() {
        if (asleep) return;
        asleep = true;
        timed = null;
        zzzStart = -1;
        runTarget = 0;
        glanceUntil = 0;
        yawnStart = -1;
        changed = true;
    }

    /** Wakes with a small start and looks up. */
    public void wake() {
        if (!asleep) return;
        asleep = false;
        zzzStart = -1;
        long t = clock();
        nextBlink = t + blinkGap();
        nextGlance = t + glanceGap();
        nextFidget = t + fidgetGap();
        express(Mascot.Expression.SURPRISED, 450);
        wakeLookUntil = t + 450 + 1300;
        hop(0.08f);
        changed = true;
    }

    public boolean isAsleep() {
        return asleep;
    }

    /** A landing or a bump: squash by {@code amount} 0..1, springing back with the bounce. */
    public void squash(float amount) {
        if (reduced) return;
        float d = -SQUASH_MAX * clamp01(amount);
        if (d < squash) {
            squash = d;
            squashV = 0;
        }
        changed = true;
    }

    /** Stretch for a jump about to take off, 0..1. */
    public void stretch(float amount) {
        if (reduced) return;
        float d = STRETCH_MAX * clamp01(amount);
        if (d > squash) {
            squash = d;
            squashV = 0;
        }
        changed = true;
    }

    /**
     * A hop in place, {@code height} in body sizes (0.1 is a small one): it stretches up, falls
     * back and squashes on landing.
     */
    public void hop(float height) {
        if (reduced || height <= 0) return;
        jumpV = -(float) Math.sqrt(2 * GRAVITY * height);
        airborne = true;
        stretch(0.6f);
        changed = true;
    }

    /** Running in place: 0 stopped, 1 flat out (legs or wobble faster, leaning in {@code direction} -1 or 1). */
    public void run(float speed, int direction) {
        runTarget = asleep ? 0 : clamp01(speed);
        if (direction != 0) runDir = direction < 0 ? -1 : 1;
        changed = true;
    }

    /** Which way it faces, 1 right or -1 left; turns with a quick flip. */
    public void face(int direction) {
        if (direction == 0) return;
        float target = direction < 0 ? -1f : 1f;
        if (target == facingTarget) return;
        facingTarget = target;
        if (reduced) facing = target;
        changed = true;
    }

    /** Target opacity 0..1, eased (dim in Reels, fade out when hiding). */
    public void fadeTo(float alpha) {
        alphaTarget = clamp01(alpha);
        if (reduced) this.alpha = alphaTarget;
        changed = true;
    }

    // endregion

    // region Inside

    private void fidget(long t) {
        switch (random.nextInt(4)) {
            case 0:
                hop(0.06f);
                break;
            case 1:
                giggleStart = t;
                break;
            case 2:
                express(Mascot.Expression.HAPPY, 900);
                break;
            default:
                stretch(0.8f);
                break;
        }
    }

    private void addHeart(long t) {
        if (reduced) return;
        int slot = 0;
        for (int i = 0; i < 3; i++) {
            if (heartStart[i] < 0) {
                slot = i;
                break;
            }
            if (heartStart[i] < heartStart[slot]) slot = i;
        }
        heartStart[slot] = t;
    }

    private long blinkGap() {
        return 2600 + random.nextInt(3900);
    }

    /** Glances: every 16 s or so when quiet, every 2.5 s when chatty, give or take. */
    private long glanceGap() {
        float base = 16000 + (2500 - 16000) * chattiness;
        return (long) (base * (0.6f + 0.8f * random.nextFloat()));
    }

    /** Fidgets: about once a minute when quiet, every 7 s when chatty. */
    private long fidgetGap() {
        float base = 60000 + (7000 - 60000) * chattiness;
        return (long) (base * (0.6f + 0.8f * random.nextFloat()));
    }

    private static long clock() {
        return SystemClock.uptimeMillis();
    }

    private static float approach(float dt, float tau) {
        return 1 - (float) Math.exp(-dt / tau);
    }

    /** Also turns NaN into 0, so a bad setting can't leave a spring or a fade moving forever. */
    private static float clamp01(float v) {
        return v > 0 ? Math.min(v, 1) : 0;
    }

    private static float clamp(float v, float min, float max) {
        return v < min ? min : Math.min(v, max);
    }

    // endregion
}
