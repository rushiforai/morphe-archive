package app.morphed.extension.twitch.patches;

import com.amazonaws.ivs.player.Player;

import app.morphed.extension.twitch.App;
import app.morphed.extension.twitch.musicfilter.SongRemoval;
import app.morphed.extension.twitch.unlock.QualityUnlock;

/**
 * A stream preview that becomes the stream watched: Twitch loads a muted preview of Home's top channel as it starts,
 * and a tap on that channel goes on in the preview's player, with nothing asked for anew. Previews are left alone by
 * the ad blocker and song removal, so such a stream is handed to them here, as it plays (no reload): looked at with
 * each playlist its player asks for, about every 2 seconds. Muted again, it's a preview again. The quality unlock, when
 * on, loads it again if that brings a higher quality.
 */
public final class PreviewHandover {
    enum Step { NONE, TAKE, LEAVE }

    private PreviewHandover() {
    }

    /** A player asks for a playlist of what it loaded. */
    public static void look(LoadedStream loaded) {
        if (loaded.preview() == null) return;
        App.onMain(() -> { // (the app uses its players there)
            LoadedStream.Preview preview = loaded.preview();
            Player player = loaded.player();
            if (preview == null || player == null) return;
            boolean muted;
            Player.State state;
            try {
                muted = player.isMuted();
                state = player.getState();
            } catch (Throwable released) {
                return; // (a released player plays nothing)
            }
            boolean plays = state == Player.State.PLAYING || state == Player.State.BUFFERING;
            Step step = step(preview.watched, muted, plays, Watching.active());
            boolean unlock = unlockNow(step, preview.unlockPending, muted, plays);
            if (step == Step.NONE) {
                if (unlock) unlock(preview);
                return;
            }
            preview.watched = step == Step.TAKE;
            if (step == Step.LEAVE) {
                StreamAdsPatch.previewLeft(preview.url);
                return;
            }
            String channel = QualityUnlock.channelOf(preview.url);
            DebugLog.log("The preview of " + channel + " goes on as the stream watched");
            StreamAdsPatch.previewWatched(preview.url, preview.list);
            Watching.opened(preview.url, preview.list);
            if (channel != null) SongRemoval.stream("channel:" + channel);
            if (unlock) unlock(preview);
        });
    }

    private static void unlock(LoadedStream.Preview preview) {
        preview.unlockPending = false;
        QualityUnlock.previewWatched(preview.url, preview.list, () -> preview.unlockPending = true);
    }

    /** Whether the quality unlock is asked now: as the preview is taken, or later when it couldn't load it then. */
    static boolean unlockNow(Step step, boolean pending, boolean muted, boolean plays) {
        return step == Step.TAKE || (pending && plays && !muted);
    }

    /**
     * What to do with a preview: taken once it plays with sound (again when it was taken before, but another stream
     * was watched since and no longer is), left once it's muted. Paused, it stays what it was.
     */
    static Step step(boolean watched, boolean muted, boolean plays, boolean anotherActive) {
        if (muted) return watched ? Step.LEAVE : Step.NONE;
        return plays && (!watched || !anotherActive) ? Step.TAKE : Step.NONE;
    }
}
