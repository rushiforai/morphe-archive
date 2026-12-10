package app.template.extension.zalo.call;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;

import java.util.concurrent.CopyOnWriteArrayList;

import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.buglog.ZenLog;

/**
 * One shared audio player for call recordings, used by both the original call bubble in the chat
 * ({@link CallBubblePlayer}) and the recordings library ({@code RecordingLibrary.InlinePlayback}).
 *
 * <p>Previously each surface owned its own {@link MediaPlayer}, so starting a recording in the
 * library while the original bubble was playing produced two overlapping streams and the two play
 * buttons disagreed. Routing both through this singleton means there is exactly one stream, one
 * position and one play/pause state for a given recording; {@link Listener}s are told whenever that
 * state changes so every visible button can repaint.
 *
 * <p>All methods run on the main thread.
 */
public final class ZenCallPlayback {
    /** Notified on the main thread after any play/pause/stop/seek/completion transition. */
    public interface Listener {
        void onPlaybackChanged();
    }

    private static final String TAG = "ZenCallPlayback";

    private static volatile ZenCallPlayback instance;

    public static ZenCallPlayback get() {
        ZenCallPlayback local = instance;
        if (local == null) {
            synchronized (ZenCallPlayback.class) {
                if (instance == null) instance = new ZenCallPlayback();
                local = instance;
            }
        }
        return local;
    }

    private final CopyOnWriteArrayList<Listener> listeners = new CopyOnWriteArrayList<>();

    private MediaPlayer player;
    private Uri current;
    private boolean prepared;
    private boolean playing;
    private float pendingSeek = -1f;

    private ZenCallPlayback() { }

    public void addListener(Listener listener) {
        if (listener != null) listeners.addIfAbsent(listener);
    }

    public void removeListener(Listener listener) {
        if (listener != null) listeners.remove(listener);
    }

    public Uri currentUri() {
        return current;
    }

    public boolean isCurrent(Uri uri) {
        return uri != null && uri.equals(current);
    }

    public boolean isPlaying(Uri uri) {
        return isCurrent(uri) && playing;
    }

    public boolean isPaused(Uri uri) {
        return isCurrent(uri) && prepared && !playing;
    }

    public boolean isReady() {
        return prepared;
    }

    /** Play/pause the given recording; starts it when something else is playing. */
    public void toggle(Context context, Uri uri) {
        if (uri == null) return;
        if (!isCurrent(uri) || player == null || !prepared) {
            play(context, uri, -1f);
            return;
        }
        try {
            if (playing) {
                player.pause();
                playing = false;
            } else {
                player.start();
                playing = true;
            }
        } catch (IllegalStateException failure) {
            release();
        }
        notifyChanged();
    }

    /** Start (or resume) the given recording, optionally at {@code seekRatio} of its length. */
    public void play(Context context, Uri uri, float seekRatio) {
        if (uri == null) return;
        if (isCurrent(uri) && prepared && player != null) {
            if (seekRatio >= 0f) seek(uri, seekRatio);
            else if (!playing) toggle(context, uri);
            return;
        }
        release();
        current = uri;
        pendingSeek = seekRatio;
        try {
            MediaPlayer created = new MediaPlayer();
            created.setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build());
            if ("file".equals(uri.getScheme())) created.setDataSource(uri.getPath());
            else created.setDataSource(context, uri);
            created.setOnPreparedListener(ready -> {
                if (ready != player) return;
                prepared = true;
                try {
                    if (pendingSeek >= 0f) {
                        int duration = Math.max(1, ready.getDuration());
                        ready.seekTo(Math.round(pendingSeek * duration));
                    }
                    pendingSeek = -1f;
                    ready.start();
                    playing = true;
                } catch (IllegalStateException failure) {
                    ZenLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "Recording start failed", failure);
                    release();
                }
                notifyChanged();
            });
            created.setOnCompletionListener(done -> {
                if (done != player) return;
                release();
                notifyChanged();
            });
            created.setOnErrorListener((failed, what, extra) -> {
                if (failed == player) {
                    release();
                    notifyChanged();
                }
                return true;
            });
            player = created;
            created.prepareAsync();
        } catch (Exception failure) {
            ZenLog.w(Patch.CALL_RECORDING, TAG, "Cannot prepare the call recording", failure);
            release();
        }
        notifyChanged();
    }

    /** Jump to {@code ratio} of the current recording and keep playing. */
    public void seek(Uri uri, float ratio) {
        if (!isCurrent(uri) || player == null || !prepared) return;
        try {
            int duration = Math.max(1, player.getDuration());
            float clamped = Math.max(0f, Math.min(1f, ratio));
            player.seekTo(Math.round(clamped * duration));
            if (!playing) {
                player.start();
                playing = true;
            }
        } catch (IllegalStateException failure) {
            release();
        }
        notifyChanged();
    }

    /** Pause the current recording without dropping its position. */
    public void pause() {
        if (player == null || !prepared || !playing) return;
        try {
            player.pause();
            playing = false;
        } catch (IllegalStateException failure) {
            release();
        }
        notifyChanged();
    }

    /** Stop and forget the current recording. */
    public void stop() {
        release();
        notifyChanged();
    }

    /** 0..1 progress of {@code uri}, or 0 when it is not the current recording. */
    public float progress(Uri uri) {
        if (!isCurrent(uri) || player == null || !prepared) return 0f;
        try {
            int duration = Math.max(1, player.getDuration());
            return Math.max(0f, Math.min(1f, player.getCurrentPosition() / (float) duration));
        } catch (IllegalStateException failure) {
            return 0f;
        }
    }

    public int durationMs() {
        if (player == null || !prepared) return 0;
        try {
            return Math.max(0, player.getDuration());
        } catch (IllegalStateException failure) {
            return 0;
        }
    }

    public int positionMs() {
        if (player == null || !prepared) return 0;
        try {
            return Math.max(0, player.getCurrentPosition());
        } catch (IllegalStateException failure) {
            return 0;
        }
    }

    private void release() {
        MediaPlayer released = player;
        player = null;
        prepared = false;
        playing = false;
        current = null;
        pendingSeek = -1f;
        if (released == null) return;
        try {
            released.pause();
        } catch (RuntimeException ignored) { }
        try {
            released.stop();
        } catch (RuntimeException ignored) { }
        try {
            released.release();
        } catch (RuntimeException ignored) { }
    }

    private void notifyChanged() {
        for (Listener listener : listeners) {
            try {
                listener.onPlaybackChanged();
            } catch (RuntimeException failure) {
                ZenLog.swallowedOnce(Patch.CALL_RECORDING, TAG, "Playback listener failed", failure);
            }
        }
    }
}
