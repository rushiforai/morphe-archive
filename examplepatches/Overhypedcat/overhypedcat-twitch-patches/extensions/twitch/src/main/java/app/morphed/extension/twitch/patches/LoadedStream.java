package app.morphed.extension.twitch.patches;

import com.amazonaws.ivs.player.Player;

import java.lang.ref.WeakReference;

/** What a player last loaded: kept by its HTTP client, read through the player ({@link PlayerRefresher#loadedUrl}). */
public final class LoadedStream {
    /** A preview's playlist list, for when its player goes on as the stream watched ({@link PreviewHandover}). */
    static final class Preview {
        final String url;
        final String list;
        /** It was taken as the stream watched, and its player wasn't muted since (main thread only). */
        boolean watched;
        /** The quality unlock couldn't load it again (paused, say): asked again once it plays (main thread only). */
        boolean unlockPending;

        Preview(String url, String list) {
            this.url = url;
            this.list = list;
        }
    }

    /** The address of the stream's playlist list (a live stream's, a preview's or a past broadcast's); null: none yet. */
    private volatile String url;
    private volatile Preview preview;
    private volatile WeakReference<Player> player = new WeakReference<>(null);

    /** The player asks for a stream's playlist list. */
    public void asked(String url) {
        preview = null;
        this.url = url;
    }

    /** The playlist list of a preview came in. */
    public void previewCame(String url, String list) {
        if (url.equals(this.url)) preview = new Preview(url, list); // (else: another stream was asked for meanwhile)
    }

    void playedBy(Player player) {
        this.player = new WeakReference<>(player);
    }

    String url() {
        return url;
    }

    Preview preview() {
        return preview;
    }

    Player player() {
        return player.get();
    }
}
