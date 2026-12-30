package app.southstar21.extension.youtubemusic.player;

/** The turning of the mini player's album art as a record: how fast, and how it starts and stops. */
final class CoverSpin {
    /** One turn in 12 seconds. */
    static final float DEGREES_PER_SECOND = 30f;
    /** It gets up to speed quickly, and runs out slowly. */
    static final float START_SECONDS = 0.5f, STOP_SECONDS = 1.6f;

    /** 0 to 360. */
    private float angle;
    /** How far it's up to speed, 0 to 1. */
    private float run;

    float angle() {
        return angle;
    }

    boolean moving() {
        return run > 0f;
    }

    /** {@code seconds} further on, with the song {@code playing} or paused. */
    void step(boolean playing, float seconds) {
        // After a hitch it goes on from where it was, rather than jumping ahead.
        float dt = Math.max(0f, Math.min(0.1f, seconds));
        float before = run;
        run = Math.max(0f, Math.min(1f, run + (playing ? dt / START_SECONDS : -dt / STOP_SECONDS)));
        angle = (angle + DEGREES_PER_SECOND * dt * (speed(before) + speed(run)) / 2f) % 360f;
    }

    /** Straight to a standstill, at the angle it has. */
    void halt() {
        run = 0f;
    }

    /** The speed, as a share of the full one: no jerk as it starts, or comes to rest. */
    private static float speed(float run) {
        return run * run * (3f - 2f * run);
    }

    /** The rotation to show with the art {@code amount} a record: upright again at 0, by the shorter way. */
    static float rotation(float angle, float amount) {
        float shorter = angle > 180f ? angle - 360f : angle;
        return amount >= 1f ? angle : shorter * Math.max(0f, amount);
    }

    /**
     * How much larger a {@code width} by {@code height} picture turned by {@code degrees} has to be to
     * cover its own upright shape, with corners rounded by {@code round}: 1 for as round as they get.
     */
    static float fill(float degrees, float round, float width, float height) {
        if (degrees == 0f || width <= 0f || height <= 0f) return 1f;
        double turn = Math.toRadians(degrees);
        float cos = (float) Math.abs(Math.cos(turn)), sin = (float) Math.abs(Math.sin(turn));
        float corner = Math.min(width, height) * Math.max(0f, Math.min(1f, round));
        // How far the shape reaches towards each of the turned picture's sides.
        float across = (width - corner) * cos + (height - corner) * sin + corner;
        float along = (width - corner) * sin + (height - corner) * cos + corner;
        return Math.max(1f, Math.max(across / width, along / height));
    }
}
