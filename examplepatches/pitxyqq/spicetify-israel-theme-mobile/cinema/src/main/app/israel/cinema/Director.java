package app.israel.cinema;

import android.animation.ValueAnimator;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Choreographer;
import android.view.View;
import android.view.animation.Interpolator;
import android.view.animation.LinearInterpolator;
import android.view.animation.PathInterpolator;
import java.util.HashMap;
import java.util.Map;

/**
 * Turns a bass hit into the cinematic effects, with the desktop theme's strengths and timings, and
 * runs the clock they share. Main thread only. It draws at full rate only while an effect runs.
 */
final class Director implements Choreographer.FrameCallback {
    static final Interpolator EASE_OUT = new PathInterpolator(.16f, .84f, .24f, 1f);
    private static final Interpolator EASE_HIT = new PathInterpolator(.12f, .9f, .2f, 1f);
    private static final Interpolator EASE_BARS = new PathInterpolator(.7f, 0f, .2f, 1f);
    private static final Interpolator EASE_SWEEP = new PathInterpolator(.4f, 0f, .2f, 1f);
    /** Full-screen flashes stay under three a second. */
    private static final long FLASH_SPACING_MS = 350;

    private final Settings settings;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable idle = this::idleTick;
    private final Map<String, Track> tracks = new HashMap<>();
    private final float density;
    private final Stage stage;
    private final Stage edges;
    private final FxView view;
    private final View camera;
    private final View player;

    private float cameraSet = 1;
    private float playerSet;
    private boolean running;
    private boolean framePosted;
    private boolean playing;
    private float angle;
    private long lastFrame;
    private int ringFlip;
    private long lastRing;
    private long lastDrop;
    private long lastCinema;
    private long lastFlash;

    /** {@code stage} with its {@code edges}, {@code camera} and {@code player} may be null, on screens without them. */
    Director(Settings settings, FxView view, Stage stage, Stage edges, View camera, View player) {
        this.settings = settings;
        this.view = view;
        this.stage = stage;
        this.edges = edges;
        this.camera = camera;
        this.player = player;
        density = view.getResources().getDisplayMetrics().density;
    }

    void start() {
        if (running) return;
        running = true;
        lastFrame = SystemClock.uptimeMillis();
        idleTick();
    }

    void stop() {
        running = false;
        handler.removeCallbacksAndMessages(null);
        Choreographer.getInstance().removeFrameCallback(this);
        framePosted = false;
        tracks.clear();
        applyViews(SystemClock.uptimeMillis());
    }

    void setPlaying(boolean playing) {
        this.playing = playing;
        view.setPlaying(playing);
        wake();
    }

    /** Draws soon: a setting, the artwork or the player changed. */
    void wake() {
        if (!running) return;
        handler.removeCallbacks(idle);
        idleTick();
    }

    Track track(String name) {
        return tracks.get(name);
    }

    private void play(String name, Interpolator easing, float duration, long delay, float[]... frames) {
        tracks.put(name, new Track(SystemClock.uptimeMillis() + delay, duration, easing, frames));
        if (running && !framePosted) {
            framePosted = true;
            Choreographer.getInstance().postFrameCallback(this);
        }
    }

    private void play(String name, Interpolator easing, float duration, float[]... frames) {
        play(name, easing, duration, 0L, frames);
    }

    /** A keyframe: its offset, then its values. */
    private static float[] at(float... values) {
        return values;
    }

    @Override
    public void doFrame(long nanos) {
        framePosted = false;
        if (!running) return;
        advance();
        if (!tracks.isEmpty()) {
            framePosted = true;
            Choreographer.getInstance().postFrameCallback(this);
        }
    }

    /** The slow clock for the star's turn and the grain, when no effect is running. */
    private void idleTick() {
        if (!running) return;
        if (!framePosted) advance();
        boolean turning = (stage != null || view.withStar()) && settings.star && settings.spin && ValueAnimator.areAnimatorsEnabled();
        boolean fading = stage != null && stage.fading();
        if (fading || turning && playing) {
            handler.postDelayed(idle, 33);
        } else if (turning || playing && settings.grain && settings.hardHit) {
            handler.postDelayed(idle, 120);
        }
    }

    private void advance() {
        long now = SystemClock.uptimeMillis();
        float elapsed = Math.min(200, now - lastFrame);
        lastFrame = now;
        tracks.values().removeIf(track -> track.done(now));
        if (settings.spin && ValueAnimator.areAnimatorsEnabled()) {
            angle = (angle + elapsed / (settings.spinTime * 1000) * 360 * (playing ? 1 : 0.2f)) % 360;
        }
        Track star = tracks.get("star");
        float rest = settings.starOpacity;
        float opacity = star == null ? rest : star.value(0, now, rest);
        float scale = star == null ? 1 : star.value(1, now, 1);
        view.setStar(angle, opacity, scale);
        if (stage != null) {
            stage.setStar(angle, opacity, scale);
            stage.invalidateSelf();
            if (edges.fading()) edges.invalidateSelf();
        }
        applyViews(now);
        view.invalidate();
    }

    /** Moves Spotify's own views, and lets go of one that Spotify has started moving itself. */
    private void applyViews(long now) {
        if (camera != null) {
            Track track = tracks.get("camera");
            float scale = track == null ? 1 : track.value(0, now, 1);
            if (scale != cameraSet && camera.getScaleX() == cameraSet) {
                camera.setScaleX(scale);
                camera.setScaleY(scale);
                cameraSet = scale;
            }
        }
        if (player != null) {
            Track track = tracks.get("capsule");
            float shift = track == null ? 0 : track.value(0, now, 0);
            if (shift != playerSet && player.getTranslationY() == playerSet) {
                player.setTranslationY(shift);
                playerSet = shift;
            }
        }
    }

    private static float clamp(float value, float low, float high) {
        return Math.max(low, Math.min(high, value));
    }

    void hit(BassDetector.Hit hit) {
        hit(hit.energy, hit.level, hit.drop, hit.cinema, hit.cinemaRank, false);
    }

    /** light, kick, heavy, massive. */
    void previewLadder() {
        float[] energies = {0.15f, 0.5f, 0.8f, 0.97f};
        for (int i = 0; i < energies.length; i++) {
            int level = i;
            handler.postDelayed(() -> hit(energies[level], level, false, level >= 2, level == 3 ? 1 : 0.2f, true), i * 600L);
        }
    }

    void previewDrop() {
        hit(1, 3, true, true, 1, true);
    }

    /** A new song opens with a light sweep and one shockwave. */
    void songChange() {
        if (!settings.hardHit) return;
        sweep(clamp(0.7f * settings.fxIntensity, 0, 1));
        ring(0.5f * settings.fxIntensity, 2.1f, 24, 900, 0);
    }

    private void hit(float energy, int level, boolean drop, boolean cinema, float cinemaRank, boolean preview) {
        if (!running) return;
        long now = SystemClock.uptimeMillis();
        boolean calm = !ValueAnimator.areAnimatorsEnabled();
        boolean cinematic = settings.hardHit || preview;
        float gain = clamp(settings.hitGain, 0.25f, 4);
        float fx = clamp(settings.fxIntensity, 0.2f, 2);
        if (drop && !preview && now - lastDrop < 6000) drop = false;

        float amount = clamp((0.12f + 0.88f * (float) Math.pow(energy, 1.5)) * gain * 1.1f, 0.05f, 5);
        float reachScale = 0.75f + 0.25f * gain;
        float duration = clamp(260 * (0.8f + 0.5f * energy) * (0.9f + 0.12f * gain), 160, 700);

        // Every hit: the star breathes and the flag stripes flare.
        if (settings.star) {
            float rest = settings.starOpacity;
            float peak = clamp(rest + (cinematic ? 0.4f : 0.24f) * amount, 0, 1);
            float scale = Math.min(1.55f, 1 + (cinematic ? 0.1f : 0.055f) * amount * (drop ? 1.8f : 1));
            play("star", EASE_OUT, duration * (drop ? 2.2f : 1.2f + 0.4f * energy), at(0, rest, 1), at(.14f, peak, scale),
                    at(.55f, rest + (peak - rest) * 0.2f, 1 + (scale - 1) * 0.15f), at(1, rest, 1));
        }
        play("stripe", EASE_OUT, duration, at(0, clamp(0.85f + 0.15f * amount, 0, 1), Math.min(10, 1 + 2 * amount)), at(1, 0.85f, 1));

        if (!cinematic) return;
        if (settings.graded && !preview) {
            // Every kick and up, sized by strength.
            if (level < 1) return;
            if (cinema) level = 3;
            else if (level == 3) level = 2;
            if (level == 1 && now - lastCinema < 180) return;
            if (level == 3) amount = Math.max(amount, clamp(0.85f * gain * 1.1f, 0.05f, 5));
            else if (level == 1) amount *= 0.85f;
        } else {
            // Only the song's biggest hits and its drops.
            if (!cinema || !preview && !drop && now - lastCinema < 300) return;
            level = drop || cinemaRank >= 0.5f ? 3 : 2;
            amount = Math.max(amount, clamp((0.7f + 0.3f * cinemaRank) * gain * 1.1f, 0.05f, 5));
        }
        lastCinema = now;

        float base = settings.hardHit ? 0.35f * fx : 0;
        play("vignette", EASE_OUT, duration * 1.3f, at(0, base), at(.12f, clamp(base + 0.5f * amount * fx, 0, 1)), at(1, base));

        float reach = 0.35f + 0.65f * Math.min(1.5f, amount);
        play("flare", EASE_OUT, duration * (1.2f + 0.6f * energy), at(0, 0, reach * 0.35f, 0.6f),
                at(.1f, clamp((0.25f + 0.7f * amount) * fx, 0, 1), reach, Math.min(6, 0.7f + 1.1f * amount)),
                at(1, 0, reach * 1.15f, 0.4f));

        if (!calm) {
            float kick = Math.min(10, (0.6f + 3.2f * amount) * (drop ? 1.3f : 1)) * density;
            play("capsule", EASE_HIT, 200 + 80 * energy, at(0, 0), at(.16f, -kick), at(.45f, kick * 0.25f), at(1, 0));
        }
        if (level < 2) return;

        if (now - lastFlash >= FLASH_SPACING_MS) {
            lastFlash = now;
            float flash = (drop ? 0.75f : level == 3 ? 0.45f : 0.18f + 0.15f * Math.min(1, amount)) * fx * (0.6f + 0.4f * gain);
            play("flash", EASE_OUT, duration * (drop ? 2 : level == 3 ? 1.4f : 1.1f), at(0, 0), at(.08f, clamp(flash, 0, .95f)), at(1, 0));
        }

        if (now - lastRing > 320 || level == 3) {
            lastRing = now;
            float size = Math.min(4.2f, (drop ? 2.6f : level == 3 ? 2.1f : 1.4f + 0.3f * Math.min(1, amount)) * reachScale);
            ring((0.55f + 0.35f * amount) * fx, size, drop ? 40 : level == 3 ? 28 : 16, drop ? 1100 : level == 3 ? 900 : 650, 0);
            play("core", EASE_OUT, 420 + 200 * energy, at(0, 0, 0.4f),
                    at(.1f, clamp((0.5f + 0.4f * amount) * fx, 0, 1), Math.min(2.2f, 0.8f + 0.3f * amount)), at(1, 0, 1.6f));
            // Massive hits and drops ring twice.
            if (level == 3) {
                ring((drop ? 0.7f : 0.5f) * fx, Math.min(drop ? 4.2f : 3.4f, (drop ? 2.1f : 1.7f) * reachScale),
                        drop ? 30 : 20, drop ? 1000 : 800, drop ? 140 : 110);
            }
        }

        if (settings.camera && !calm) {
            float push = Math.min(0.08f, (drop ? 0.03f : level == 3 ? 0.018f : 0.009f) * (0.5f + 0.5f * gain) * fx);
            play("camera", EASE_HIT, drop ? 620 : level == 3 ? 420 : 280, at(0, 1), at(.12f, 1 + push),
                    at(.45f, 1 - push * 0.12f), at(1, 1));
        }

        if (drop) {
            lastDrop = now;
            play("bars", EASE_BARS, 900 * Math.min(1.2f, fx) + 600, at(0, 0), at(.12f, 1), at(.7f, 1), at(1, 0));
            sweep(clamp(0.95f * fx, 0, 1));
        }
    }

    private void sweep(float strength) {
        play("sweep", EASE_SWEEP, 900, at(0, 0, -0.9f), at(.35f, strength, -0.2f), at(1, 0, 0.9f));
    }

    private void ring(float strength, float reach, float spin, float duration, long delay) {
        ringFlip ^= 1;
        play("ring" + ringFlip, EASE_OUT, duration, delay, at(0, clamp(strength, 0, 1), 0.35f, 0),
                at(1, 0, reach, ringFlip == 1 ? spin : -spin));
    }

    /** The opening titles: the star draws itself, then the name. */
    void intro() {
        play("intro", new LinearInterpolator(), 2600, at(0, 0), at(1, 1));
    }
}
