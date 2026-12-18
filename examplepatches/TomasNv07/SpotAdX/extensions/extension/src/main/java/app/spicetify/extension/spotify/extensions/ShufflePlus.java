package app.spicetify.extension.spotify.extensions;

import android.content.Context;
import android.util.Log;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.BiConsumer;

/**
 * Shuffle+, after Spicetify's desktop {@code shuffle+.js}: lists every song of the playlist, album or
 * Liked Songs that's playing, or of the playlist its menu asks for, shuffles them with Fisher-Yates,
 * and plays that exact order with Spotify's own shuffle off. Weighted Playlists runs the same listing
 * and playing, with an order of its own.
 * <p>
 * Threading: a run starts on the main thread, from Now Playing's shuffle button, a playlist's menu or
 * its sheet's button, and returns at once: it only posts its first step to the bridge thread. Each
 * later step runs there too, in the last one's callback, and none of them waits: a retry for a list
 * still loading is put off with postDelayed. Toasts are posted back to the main thread.
 */
public final class ShufflePlus {
    /** A playlist or Liked Songs is listed this many songs at a time. */
    private static final int PAGE = 500;
    private static final String TITLE = "Shuffle+";
    /**
     * The bridge streams the player state only while something listens, so this listens and does
     * nothing else: while Shuffle+ is on, {@link PlayerBridge#lastState()} knows what's playing even
     * with Trash Bin off.
     */
    private static final PlayerBridge.StateListener KEEP_ALIVE = state -> {};
    /** Not a 64-bit generator, which can reach only a sliver of the orders of a list past 20 songs. */
    static final Random RANDOM = new SecureRandom();

    private ShufflePlus() {}

    static void register() {
        Extensions.onSwitch(Extensions.SHUFFLE_PLUS, ShufflePlus::onSwitch);
    }

    /**
     * Adds the keep-alive listener when Shuffle+ turns on, and removes it when it turns off. The
     * bridge closes the stream only when its last listener goes, so Trash Bin's keeps it open.
     * Synchronized, so an on from Spotify's start can't add the listener after an off from the
     * switch has removed it.
     */
    private static synchronized void onSwitch(Context context, boolean on) {
        if (!on) {
            PlayerBridge.removeStateListener(KEEP_ALIVE);
        } else if (Extensions.isOn(context, Extensions.SHUFFLE_PLUS)) {
            PlayerBridge.addStateListener(KEEP_ALIVE);
        }
    }

    /**
     * Fisher-Yates, the textbook descending-index swap: each index from the last down to 1 swaps with
     * a uniformly chosen index at or below it. {@link Collections#shuffle(List, Random)} is documented
     * to do exactly that.
     */
    static <T> void fisherYates(List<T> list, Random random) {
        Collections.shuffle(list, random);
    }

    /** Now Playing's long-press and its sheet's button: shuffles what's playing. It only posts the run. */
    public static void shuffleWhatsPlaying(Context context) {
        shuffleWhatsPlaying(context, RandomSong.LOADING_RETRY_MILLIS, RANDOM);
    }

    static void shuffleWhatsPlaying(Context context, long loadingRetryMillis, Random random) {
        shuffle(context, null, loadingRetryMillis, random);
    }

    /**
     * A playlist's menu: shuffles and plays the list {@code contextUri}, whatever is playing, even
     * nothing. On the main thread, it only posts the run.
     */
    static void shuffle(Context context, String contextUri) {
        shuffle(context, contextUri, RandomSong.LOADING_RETRY_MILLIS, RANDOM);
    }

    /** Shuffles {@code contextUri}, or what's playing when it's null. */
    static void shuffle(Context context, String contextUri, long loadingRetryMillis, Random random) {
        shuffle(context, contextUri, loadingRetryMillis, random, Extensions.SHUFFLE_PLUS, TITLE, ShufflePlus::fisherYates);
    }

    /**
     * The same run for extension {@code id}, named {@code title} in what it tells, which plays the list in
     * the order {@code order} puts it in.
     */
    static void shuffle(Context context, String contextUri, long loadingRetryMillis, Random random, String id,
            String title, BiConsumer<List<String>, Random> order) {
        try {
            PlayerBridge.post(new Run(context.getApplicationContext(), contextUri, loadingRetryMillis, random, id,
                    title, order)::start);
        } catch (Throwable e) {
            Log.w("Spicetify", "Couldn't start " + title, e);
        }
    }

    /**
     * One shuffle of a list. Its steps run one at a time on the bridge thread: the first is posted
     * there, a retry is posted there after its delay, and every other step runs in the last one's
     * bridge callback. So the fields need no lock.
     */
    private static final class Run {
        private final Context context;
        private final long loadingRetryMillis;
        private final Random random;
        private final String id;
        private final String title;
        private final BiConsumer<List<String>, Random> order;
        private final List<String> uris = new ArrayList<>();
        private String contextUri;
        private int retries;

        /** A run of the list {@code contextUri}, or of what's playing when it's null. */
        Run(Context context, String contextUri, long loadingRetryMillis, Random random, String id, String title,
                BiConsumer<List<String>, Random> order) {
            this.context = context;
            this.contextUri = contextUri;
            this.loadingRetryMillis = loadingRetryMillis;
            this.random = random;
            this.id = id;
            this.title = title;
            this.order = order;
        }

        /**
         * Lists the playlist, Liked Songs or album asked for, or else the one playing; anything else is
         * only told. While the extension is off nothing shuffles, even when Trash Bin's stream says what's playing.
         */
        void start() {
            if (!Extensions.isOn(context, id)) return;
            String asked = contextUri;
            if (asked == null) {
                Esperanto.PlayerState state = PlayerBridge.lastState();
                if (state == null) {
                    // ponytail: no stream is opened for one run. It's open while Shuffle+ is on, and the
                    // bridge opens again one that ended.
                    fail("Spotify hasn't said what's playing yet; try again in a moment", null);
                    return;
                }
                asked = state.contextUri == null ? "" : state.contextUri;
            }
            // Spotify plays any of Liked Songs' uris as the list's own, so the listing and Play both use that one.
            contextUri = Esperanto.isLikedSongs(asked) ? Esperanto.LIKED_SONGS : asked;
            if (contextUri.startsWith("spotify:playlist:")) {
                list();
            } else if (contextUri.startsWith("spotify:album:")) {
                call(Esperanto.METADATA, "GetEntity", Esperanto.getEntity(contextUri), body -> {
                    uris.addAll(Esperanto.parseAlbumTracks(body));
                    play();
                });
            } else {
                RandomSong.tell(context, id, title + " works on playlists, albums and Liked Songs");
            }
        }

        /**
         * Lists the page after the songs read so far, until the list's length. A page still loading is
         * asked again later, and an empty page ends the listing, so a length that's off can't loop.
         */
        private void list() {
            call(Esperanto.PLAYLIST, "Get", Esperanto.playlistGet(contextUri, uris.size(), PAGE), body -> {
                Esperanto.PlaylistPage page = Esperanto.parsePlaylistGet(body);
                if (page.loading) {
                    if (retries++ == RandomSong.LOADING_RETRIES) throw new IOException("the playlist is still loading");
                    PlayerBridge.postDelayed(this::list, loadingRetryMillis);
                    return;
                }
                uris.addAll(page.uris);
                if (!page.uris.isEmpty() && uris.size() < page.length) {
                    list();
                } else {
                    play();
                }
            });
        }

        /** Orders the list and plays it in that order. A refusal is told as one, and any other error ends the run. */
        private void play() {
            if (uris.isEmpty()) {
                RandomSong.tell(context, id, "Found no songs to shuffle");
                return;
            }
            order.accept(uris, random);
            call(Esperanto.CONTEXT_PLAYER, "Play", Esperanto.playOrder(contextUri, uris), body -> {
                int error = Esperanto.parseResult(body);
                if (error == Esperanto.FORBIDDEN) {
                    RandomSong.tell(context, id, "Spotify refused " + title + " (free accounts can't choose the order)");
                } else if (error != Esperanto.OK) {
                    throw new IOException("Spotify answered error " + error);
                } else {
                    Extensions.status(id, "Shuffled " + uris.size() + " songs");
                }
            });
        }

        private void call(String service, String method, byte[] request, RandomSong.Step next) {
            PlayerBridge.call(service, method, request, RandomSong.step(next, this::fail));
        }

        private void fail(String reason, Throwable e) {
            Log.w("Spicetify", title + " failed: " + reason, e);
            RandomSong.tell(context, id, "Couldn't shuffle: " + reason);
        }
    }
}
