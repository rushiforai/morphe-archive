package app.voidhack.extension.applemusic.lyrics;

final class LyricsFrameRatePolicy {
    private long nextFrame;

    static int limit(int fps) {
        return fps == 60 || fps == 90 ? fps : 0;
    }

    static float preferredRate(int fps, float[] supported, boolean allowDivisors) {
        boolean multiple = false;
        for (float rate : supported) {
            if (Math.abs(rate - fps) < 0.5f) return rate;
            if (rate > fps && Math.abs(rate - Math.round(rate / fps) * fps) < 0.5f) multiple = true;
        }
        // An unsupported 90 Hz vote can make Android select 60 fps on a 120 Hz panel.
        // In that case leave the window alone and pace draws in the app.
        return allowDivisors && multiple ? fps : 0f;
    }

    void reset() {
        nextFrame = 0L;
    }

    boolean allowDraw(long frameMillis, int fps) {
        // Keep fractional milliseconds across vsyncs, including 90 fps on a 120 Hz display.
        // Allow one millisecond for the animation clock's rounding.
        long now = frameMillis * fps;
        if (now + fps < nextFrame) return false;
        if (nextFrame == 0L || now - nextFrame >= 1000L) nextFrame = now;
        nextFrame += 1000L;
        return true;
    }
}
