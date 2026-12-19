package app.tweakbox.extension.reddit;

/** Timelines for the two transitions between global results and a chat. */
final class ChatRoomMotion {
    // ChatScreen's NavStack transition uses the same critically damped spring for both pages.
    // Stiffness 400, unit mass. Scale moves 0.1 with threshold 0.001, alpha moves 1 with threshold 0.01.
    private static final double FREQUENCY = 20.0;
    private static final float ZOOM = 0.1f;
    static final int ZOOM_MS = springDuration();
    static final int EXIT_MS = 175;
    static final float EXIT_WIDTH = 0.32f;

    private ChatRoomMotion() {}

    private static float remaining(double millis) {
        final double t = millis * FREQUENCY / 1000;
        return (float) ((1 + t) * Math.exp(-t));
    }

    private static int springDuration() {
        int ms = 0;
        while (remaining(ms) > 0.01f) ms++;
        return ms;
    }

    /** Visibility of the chat. Both pages use the same sample, including on a missed frame. */
    static float visibility(float fraction, boolean opening) {
        final float remaining = fraction >= 1f ? 0f : remaining(fraction * ZOOM_MS);
        return opening ? 1f - remaining : remaining;
    }

    static float chatScale(float visibility) { return 1f - ZOOM * (1f - visibility); }
    static float resultsScale(float visibility) { return 1f + ZOOM * visibility; }

    // Leave immediately, then slow down as the chat disappears. No delay or sharp fade breakpoint.
    static float exitDistance(float t) { return t + t * t * (1f - t); }
    static float exitAlpha(float t) { return (1f - t) * (1f - t) * (1f + 2f * t); }
}
