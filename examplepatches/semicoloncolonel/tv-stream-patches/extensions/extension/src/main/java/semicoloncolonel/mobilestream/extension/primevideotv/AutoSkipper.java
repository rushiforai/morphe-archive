package semicoloncolonel.mobilestream.extension.primevideotv;

import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * Skips recaps and intros in Prime Video for Android TV, as the patch options
 * chose.
 *
 * The app's interface and player run in its native engine. The player reports
 * the recap and intro times of each title it loads in a message that
 * libpvhook.so keeps (SkipTimes reads it), and the app publishes its position
 * through an Android media session. The app updates the session only when
 * something changes, such as a pause or a seek, so the position is read from the
 * session twice a second during playback. When it enters a chosen part, the
 * session is asked to seek to the end of it, the same way a voice command would.
 *
 * Seeking back into a part plays it.
 */
@SuppressWarnings("unused")
public final class AutoSkipper {
    private static final String TAG = "MSP-PV-SKIP";
    // A part with less than this left is not worth a seek.
    private static final long MIN_SKIP_MS = 1000;

    private static final long CHECK_MS = 500;
    // The session's position runs on by the clock, so a small step back is only
    // the app correcting it, not a rewind.
    private static final long REWIND_MS = 1500;

    // The app reports a stop for a moment during each seek. A longer one means
    // that the title was closed.
    private static final long REOPENED_MS = 5000;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Runnable CHECK = AutoSkipper::check;
    private static MediaSession playing;
    private static long stoppedAt;

    private static Map<String, List<SkipTimes.Part>> titles = java.util.Collections.emptyMap();
    private static String currentTitle;
    private static long lastPosition = -1;
    // The part that the position is in, which was already skipped or left alone.
    private static SkipTimes.Part currentPart;

    private AutoSkipper() {
    }

    // Overwritten by the patch options, so R8 must not fold these answers.
    public static boolean skipIntros() {
        return true;
    }

    public static boolean skipRecaps() {
        return true;
    }

    /** Called before each MediaSession.setPlaybackState in the app. */
    public static synchronized void onPlaybackState(MediaSession session, PlaybackState state) {
        if (session == null || state == null) return;
        if (state.getState() == PlaybackState.STATE_STOPPED || state.getState() == PlaybackState.STATE_NONE) {
            if (stoppedAt == 0) stoppedAt = SystemClock.elapsedRealtime();
        } else {
            // A title opened again starts over.
            if (stoppedAt != 0 && SystemClock.elapsedRealtime() - stoppedAt > REOPENED_MS) currentTitle = null;
            stoppedAt = 0;
        }
        boolean isPlaying = state.getState() == PlaybackState.STATE_PLAYING;
        if (!isPlaying) {
            MAIN.removeCallbacks(CHECK);
        } else if (playing == null) {
            MAIN.postDelayed(CHECK, CHECK_MS);
        }
        playing = isPlaying ? session : null;
    }

    private static synchronized void check() {
        MediaSession session = playing;
        if (session == null) return;
        MAIN.postDelayed(CHECK, CHECK_MS);
        try {
            readTimeline();
            MediaController controller = session.getController();
            PlaybackState state = controller.getPlaybackState();
            if (state == null || state.getState() != PlaybackState.STATE_PLAYING) return;
            // The app takes away the seek action during an ad.
            if ((state.getActions() & PlaybackState.ACTION_SEEK_TO) == 0) return;
            MediaMetadata metadata = controller.getMetadata();
            String title = metadata == null ? null : metadata.getString(MediaMetadata.METADATA_KEY_MEDIA_ID);
            if (title == null) return;
            if (!title.equals(currentTitle)) {
                currentTitle = title;
                lastPosition = -1;
                currentPart = null;
            }

            List<SkipTimes.Part> parts = titles.get(title);
            if (parts == null) return;
            long position = state.getPosition();
            boolean wentBack = position < lastPosition - REWIND_MS;
            lastPosition = position;

            SkipTimes.Part part = SkipTimes.at(parts, position);
            boolean entered = part != null && !part.sameAs(currentPart);
            currentPart = part;
            if (!entered || wentBack) return;
            if (!(part.recap ? skipRecaps() : skipIntros())) return;
            if (part.end - position < MIN_SKIP_MS) return;

            Log.i(TAG, "skipping " + (part.recap ? "recap" : "intro") + " from " + position + " to " + part.end);
            controller.getTransportControls().seekTo(part.end);
        } catch (Throwable t) {
            Log.w(TAG, "auto-skip failed", t);
        }
    }

    private static void readTimeline() throws org.json.JSONException {
        byte[] message = PrimeVideoHookLoader.nextTimeline();
        if (message == null) return;
        Map<String, List<SkipTimes.Part>> read = SkipTimes.parse(new String(message, StandardCharsets.UTF_8));
        List<SkipTimes.Part> known = titles.get(currentTitle);
        List<SkipTimes.Part> reported = read.get(currentTitle);
        if (known != null && reported == null) {
            // A message about the next title only.
            read.put(currentTitle, known);
        } else if (reported != null && currentPart != null) {
            // The title's times can change while it plays. A part that was
            // already skipped or left alone stays so under its new times.
            currentPart = SkipTimes.at(reported, lastPosition);
        }
        titles = read;
        for (Map.Entry<String, List<SkipTimes.Part>> title : read.entrySet()) {
            StringBuilder times = new StringBuilder();
            for (SkipTimes.Part part : title.getValue()) {
                times.append(part.recap ? " recap " : " intro ").append(part.start).append('-').append(part.end);
            }
            Log.i(TAG, title.getKey() + ":" + (times.length() == 0 ? " nothing to skip" : times));
        }
    }
}
