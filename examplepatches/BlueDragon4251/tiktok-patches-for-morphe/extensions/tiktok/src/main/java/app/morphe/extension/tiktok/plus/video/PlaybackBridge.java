package app.morphe.extension.tiktok.plus.video;

import java.lang.reflect.Method;

import app.morphe.extension.tiktok.plus.BlueTools;

/** TikTok's feed player seeks by percentage. Its duration and clock are in milliseconds. */
final class PlaybackBridge {
    private PlaybackBridge() { }

    static Object post(Object panel) {
        if (panel == null) return null;
        Object current = Model.read(panel, "currentAweme");
        return current != null ? current : BlueTools.panelAweme(panel);
    }

    static Object player(Object panel, String aid) {
        if (aid == null || aid.isEmpty() || !aid.equals(Model.string(post(panel), "aid"))) return null;
        return Model.read(panel, "playerManager");
    }

    static boolean seek(Object player, long millis) {
        long duration = Model.number(player, "duration");
        if (duration <= 0 || millis < 0 || millis >= duration) return false;
        try {
            Method seek = player.getClass().getMethod("seek", float.class);
            seek.setAccessible(true);
            float percent = (float) (100.0 * millis / duration);
            Object ok = seek.invoke(player, percent);
            return !Boolean.FALSE.equals(ok);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
            return false;
        }
    }

    // Only loop after seeing the requested point. This prevents a stale pre-seek
    // position, a manual scrub or a transition to another video forcing a jump.
    static final class Replay {
        private final long start;
        private final long end;
        private boolean entered;
        private boolean done;

        Replay(Transcript.Cue cue) { start = cue.jumpTo(); end = cue.end; }

        boolean due(long position, long elapsedMs) {
            // A failed seek must not arm a replay when playback eventually reaches the cue.
            if (!entered && elapsedMs >= 3000) done = true;
            if (done || position < 0) return false;
            if (position >= Math.max(0, start - 500) && position <= start + 2000 && position < end) entered = true;
            if (!entered) return false;
            if (position < start - 500 || position > end + 1000) done = true;
            if (done || position < end) return false;
            done = true;
            return true;
        }

        boolean finished() { return done; }
    }
}
